package com.longvuong.plix.domain.usecase.ocr;

import com.longvuong.plix.domain.usecase.ocr.ReceiptParseResult.TotalSource;
import com.longvuong.plix.domain.validation.FormValidator;

import java.text.Normalizer;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.inject.Inject;

//Trích tổng tiền, ngày và tên cửa hàng từ các dòng chữ OCR của hoá đơn (AI-13). Java thuần, không phụ thuộc Android
public class ReceiptTextParser {

    //Mọi từ khoá bên dưới đã ở dạng chuẩn hoá: không dấu, chữ thường
    private static final String[] TOTAL_KEYWORDS_P1 = {
            "thanh toan", "tong thanh toan", "phai tra", "grand total", "amount due"};
    private static final String[] TOTAL_KEYWORDS_P2 = {
            "tong cong", "tong tien", "tong so tien", "total"};
    private static final String[] TITLE_WORDS = {"hoa don", "phieu", "receipt", "invoice"};
    private static final String[] ADDRESS_WORDS = {"dc:", "dia chi"};
    private static final String[] EXCLUDED_KEYWORDS = {
            "giam gia", "chiet khau", "khuyen mai", "tien thua", "khach dua", "tam tinh", "subtotal",
            "sub total", "change", "diem", "chua vat", "chua thue", "truoc thue",
            "khach thanh toan", "khach tra", "tien khach", //OCR02: tiền khách đưa/trả không phải tổng hoá đơn
            "ma thanh toan", "ma giao dich", "ma tham chieu", "so tham chieu", //OCR01: mã và số tham chiếu
            "phuong thuc", "hinh thuc"}; //OCR03: dòng mô tả phương thức/hình thức thanh toán

    private static final int STORE_NAME_SCAN_LINES = 5;
    private static final Pattern MERCHANT_LABEL = Pattern.compile(
            "^(?:ten (?:dai ly|cua hang|don vi chap nhan the)|merchant(?: name)?)\\s*(?::|$)");
    private static final Pattern SHOP_FOOTER = Pattern.compile(
            "(?:mua h[àa]ng|mua s[ắa]m) t[ạa]i\\s+([\\p{L} ]{2,50})[.!]*$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern SHOP_DOMAIN = Pattern.compile(
            "https?://(?:www\\.)?([a-z]{5,})\\.");
    private static final Pattern ADDRESS_NUMBER = Pattern.compile("\\d+[a-z]{2,}");
    private static final int MIN_STORE_NAME_LETTERS = 2;
    private static final int MIN_BARE_DIGITS = 4;
    private static final int MAX_BARE_DIGITS = 12;
    private static final int MAX_AMOUNT_DIGITS = 15; //dài hơn thì chắc chắn vượt MAX_AMOUNT, bỏ qua để không tràn kiểu long
    private static final int MAX_NEXT_LINE_BARE_DIGITS = 9; //số trần ở dòng kế tiếp dài hơn mức này giống mã/số điện thoại hơn là tiền
    private static final int MAX_STORE_NAME_DIGITS = 6;     //dòng có từng này chữ số trở lên là số điện thoại/fax/mã, không phải tên cửa hàng

    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    // Dấu cách giữa nhóm nghìn chỉ có nghĩa khi ở dòng tổng hoặc ngay sau nhãn tổng.
    private static final Pattern SPACED_MONEY = Pattern.compile(
            "(?<![\\d.,])([1-9]\\d{0,2}(?: \\d{3})+)(?: *(?:vnd|d|dong))?$");
    private static final Pattern CURRENCY_PREFIX = Pattern.compile("^vnd\\s*");
    private static final Pattern GROUP_SPACING = Pattern.compile("(?<=\\d)([.,]) +(?=\\d{3}(?!\\d))");
    private static final Pattern DAMAGED_MONEY = Pattern.compile("[\\d?\\uFFFD]+(?:[., ]+[\\d?\\uFFFD]+)*");

    // Nhóm 1–3 theo thứ tự ngày, tháng, năm. Nhóm 4–6 dành cho ngày in năm trước.
    private static final Pattern DATE_PATTERN = Pattern.compile(
            "(?<!\\d)(?:(\\d{1,2})[/.\\-](\\d{1,2})[/.\\-](\\d{4}|\\d{2})"
                    + "|(20\\d{2})[ /.\\-](\\d{1,2})[ /.\\-](\\d{1,2}))(?!\\d)");

    //Phần thập phân bằng 0 ở cuối ("167.000,00"): bỏ đi để còn "167.000". "1.000" (ba chữ số 0) không bị ảnh hưởng
    private static final Pattern ZERO_DECIMALS = Pattern.compile("(?<=\\d)[.,]00(?!\\d)");

    //Nhãn không thể là tên cửa hàng (ngày, giờ, điện thoại, fax, website, mã số thuế, thu ngân); khớp theo từ nguyên vẹn
    private static final Pattern NON_STORE_NAME_WORDS = Pattern.compile(
            "(?<![a-z])(ngay|gio|fax|tel|sdt|hotline|www|mst|thu ngan|dien thoai)(?![a-z])");

    //nhóm 1: số (có nhóm nghìn hoặc chữ số trần); nhóm 2: hậu tố tiền tệ vnd hoặc d (chữ đ sau chuẩn hoá)
    private static final Pattern MONEY_TOKEN = Pattern.compile(
            "(?<![\\d.,])(\\d{1,3}(?:[.,]\\d{3})+|\\d+)(?![.,]?\\d)(?:\\s*(vnd|d)(?![a-z0-9]))?");

    @Inject
    public ReceiptTextParser() {
    }

    public ReceiptParseResult parse(List<String> lines, LocalDate today) {
        List<String> normalized = new ArrayList<>();
        for (String line : lines) {
            normalized.add(normalize(line));
        }

        // Không thay tổng bị khuyết chữ số bằng giá hàng hoặc số tiền ở nền ảnh.
        int damaged = damagedTotalLine(normalized);
        Long total = findKeywordTotal(normalized);
        TotalSource source = TotalSource.KEYWORD;
        if (damaged >= 0) {
            // Chỉ tin dòng tổng đọc lại khi khớp toàn bộ chữ số đã nhìn rõ ở lượt đầu.
            if (total == null || !agreesWithMask(damageMask(normalized.get(damaged)), total)) {
                return new ReceiptParseResult(null, TotalSource.NONE, findDate(normalized, today),
                        findStoreName(lines, normalized), false);
            }
            source = TotalSource.RECHECKED;
        }
        if (total == null) {
            total = findFallbackMax(normalized);
            source = total != null ? TotalSource.FALLBACK_MAX : TotalSource.NONE;
        }
        return new ReceiptParseResult(total, source, findDate(normalized, today), findStoreName(lines, normalized),
                hasLargerAmount(normalized, total));
    }

    //NFD, bỏ dấu, đ thành d, chữ thường, gộp khoảng trắng. Ví dụ 'TỔNG CỘNG' và 'TONG CÔNG' đều thành 'tong cong'
    private static String normalize(String line) {
        String decomposed = Normalizer.normalize(line.replace('\u00a0', ' ').replace('\u202f', ' '), Normalizer.Form.NFD);
        String withoutMarks = MARKS.matcher(decomposed).replaceAll("");
        String withoutD = withoutMarks.replace('đ', 'd').replace('Đ', 'D'); //đ không tách dấu được bằng NFD
        return WHITESPACE.matcher(withoutD.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
    }

    private static boolean containsAny(String line, String[] keywords) {
        for (String keyword : keywords) {
            if (line.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTotalKeyword(String line) {
        return containsAny(line, TOTAL_KEYWORDS_P1) || containsAny(line, TOTAL_KEYWORDS_P2);
    }

    // Giữ vị trí dấu hỏi để đối chiếu với kết quả đọc lại, không tự đoán chữ số.
    public static int damagedTotalLine(List<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.indexOf('?') < 0 && line.indexOf('\uFFFD') < 0) {
                continue;
            }
            if ((isTotalLabel(line) || (i > 0 && isTotalLabel(lines.get(i - 1)))) && damageMask(line) != null) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isTotalLabel(String line) {
        String normalized = normalize(line);
        return hasTotalKeyword(normalized) && !containsAny(normalized, EXCLUDED_KEYWORDS);
    }

    private static String damageMask(String line) {
        Matcher matcher = DAMAGED_MONEY.matcher(normalize(line));
        while (matcher.find()) {
            String token = matcher.group().replace('\uFFFD', '?').replaceAll("[., ]", "");
            if (token.length() >= MIN_BARE_DIGITS && token.contains("?")) {
                return token;
            }
        }
        return null;
    }

    private static boolean agreesWithMask(String mask, long total) {
        String digits = Long.toString(total);
        if (digits.length() != mask.length() || mask.indexOf('?') != mask.lastIndexOf('?')) {
            return false;
        }
        for (int i = 0; i < digits.length(); i++) {
            if (mask.charAt(i) != '?' && mask.charAt(i) != digits.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    //Tổng tiền theo từ khoá: thử mức ưu tiên 1 trước, không ra mới thử mức 2
    private Long findKeywordTotal(List<String> normalized) {
        for (int priority = 1; priority <= 2; priority++) {
            Long amount = findTotalAtPriority(normalized, priority);
            if (amount != null) {
                return amount;
            }
        }
        return null;
    }

    //Duyệt từ dưới lên, lấy dòng đầu tiên của mức ưu tiên này mà THỰC SỰ có số tiền (cùng dòng hoặc dòng kế tiếp).
    //Dòng nhãn không có tiền (vd "Phuong thuc thanh toan") không còn che mất dòng tổng rõ ràng ở phía trên (OCR03)
    private Long findTotalAtPriority(List<String> normalized, int priority) {
        for (int i = normalized.size() - 1; i >= 0; i--) {
            String line = normalized.get(i);
            if (containsAny(line, EXCLUDED_KEYWORDS)) {
                continue;
            }
            int linePriority = containsAny(line, TOTAL_KEYWORDS_P1) ? 1 : (containsAny(line, TOTAL_KEYWORDS_P2) ? 2 : 0);
            if (linePriority != priority || damageMask(line) != null) {
                continue;
            }
            List<Long> sameLine = extractAmounts(joinSpacedTotal(line), true);
            if (!sameLine.isEmpty()) {
                return sameLine.get(sameLine.size() - 1); //token tiền cuối cùng trên dòng
            }
            if (i + 1 < normalized.size()) {
                Long nextLine = amountOfWholeLine(normalized.get(i + 1)); //nhãn và số nằm ở 2 dòng: chỉ xét đúng một dòng kế tiếp
                if (nextLine != null) {
                    return nextLine;
                }
            }
        }
        return null;
    }

    //Dự phòng: số tiền lớn nhất trong các token tiền hợp lệ của các dòng không bị loại
    private Long findFallbackMax(List<String> normalized) {
        Long max = null;
        for (String line : normalized) {
            if (containsAny(line, EXCLUDED_KEYWORDS)) {
                continue;
            }
            for (Long amount : extractAmounts(line, hasTotalKeyword(line))) {
                if (max == null || amount > max) {
                    max = amount;
                }
            }
        }
        return max;
    }

    //Có số tiền hợp lệ nào (ở dòng không bị loại) lớn hơn tổng đã chọn không: nếu có, các số trên hoá đơn xung đột nhau nên người dùng phải đối chiếu
    private boolean hasLargerAmount(List<String> normalized, Long total) {
        if (total == null) {
            return false;
        }
        for (String line : normalized) {
            if (containsAny(line, EXCLUDED_KEYWORDS)) {
                continue;
            }
            for (Long amount : extractAmounts(line, hasTotalKeyword(line))) {
                if (amount > total) {
                    return true;
                }
            }
        }
        return false;
    }

    //Các số tiền hợp lệ trên một dòng theo thứ tự xuất hiện; chữ số trần chỉ nhận khi allowBare (dòng có từ khoá tổng)
    private List<Long> extractAmounts(String line, boolean allowBare) {
        List<Long> amounts = new ArrayList<>();
        Matcher matcher = MONEY_TOKEN.matcher(prepare(line));
        while (matcher.find()) {
            Long amount = toAmount(matcher, allowBare);
            if (amount != null) {
                amounts.add(amount);
            }
        }
        return amounts;
    }

    //Dòng kế tiếp chỉ được nhận khi cả dòng là một token tiền. Số trần (vd "167000") được nhận nếu không giống mã:
    //không bắt đầu bằng 0 (số điện thoại) và không quá MAX_NEXT_LINE_BARE_DIGITS chữ số
    private Long amountOfWholeLine(String line) {
        String amount = CURRENCY_PREFIX.matcher(prepare(line).trim()).replaceFirst("");
        Matcher matcher = MONEY_TOKEN.matcher(joinSpacedTotal(amount));
        if (!matcher.matches()) {
            return null;
        }
        String number = matcher.group(1);
        boolean bare = number.indexOf('.') < 0 && number.indexOf(',') < 0 && matcher.group(2) == null;
        if (bare && (number.startsWith("0") || number.length() > MAX_NEXT_LINE_BARE_DIGITS)) {
            return null;
        }
        return toAmount(matcher, true);
    }

    private static String joinSpacedTotal(String line) {
        Matcher match = SPACED_MONEY.matcher(line);
        if (!match.find()) {
            return line;
        }
        return line.substring(0, match.start()) + match.group().replace(" ", "");
    }

    //Bỏ ngày khỏi dòng trước khi tìm số tiền để '2026' hay '11.202' trong ngày không bị hiểu là tiền,
    //rồi bỏ phần thập phân ",00" để "167.000,00" còn "167.000"
    private static String prepare(String line) {
        String withoutDates = DATE_PATTERN.matcher(line).replaceAll(" ");
        String grouped = GROUP_SPACING.matcher(withoutDates).replaceAll("$1");
        return ZERO_DECIMALS.matcher(grouped).replaceAll("");
    }

    private Long toAmount(Matcher matcher, boolean allowBare) {
        String number = matcher.group(1);
        boolean grouped = number.indexOf('.') >= 0 || number.indexOf(',') >= 0;
        boolean hasSuffix = matcher.group(2) != null;
        String digits = number.replace(".", "").replace(",", "");
        boolean bareAccepted = allowBare && digits.length() >= MIN_BARE_DIGITS && digits.length() <= MAX_BARE_DIGITS;
        if (!grouped && !hasSuffix && !bareAccepted) {
            return null;
        }
        if (digits.length() > MAX_AMOUNT_DIGITS) {
            return null;
        }
        long amount = Long.parseLong(digits);
        if (amount < 1 || amount > FormValidator.MAX_AMOUNT) {
            return null; //ngoài khoảng của FormValidator thì coi như không có
        }
        return amount;
    }

    //Ngày hợp lệ đầu tiên nằm trong khoảng của FormValidator.validateOccurredAt: từ today trừ MAX_PAST_YEARS năm đến hết năm của today
    private LocalDate findDate(List<String> normalized, LocalDate today) {
        LocalDate min = today.minusYears(FormValidator.MAX_PAST_YEARS);
        LocalDate max = LocalDate.of(today.getYear(), 12, 31);
        for (String line : normalized) {
            Matcher matcher = DATE_PATTERN.matcher(line);
            while (matcher.find()) {
                LocalDate date = matcher.group(4) == null
                        ? toDate(matcher.group(1), matcher.group(2), matcher.group(3))
                        : toDate(matcher.group(6), matcher.group(5), matcher.group(4));
                if (date != null && !date.isBefore(min) && !date.isAfter(max)) {
                    return date;
                }
            }
        }
        return null;
    }

    private LocalDate toDate(String day, String month, String year) {
        int yearValue = Integer.parseInt(year);
        if (year.length() == 2) {
            yearValue += 2000; //năm hai chữ số hiểu là 20yy
        }
        try {
            return LocalDate.of(yearValue, Integer.parseInt(month), Integer.parseInt(day));
        } catch (DateTimeException e) {
            return null; //ngày không tồn tại như 31/02
        }
    }

    // Trên biên lai thẻ, tên đại lý có thể nằm dưới logo ngân hàng và ngoài năm dòng đầu.
    private String findStoreName(List<String> originalLines, List<String> normalized) {
        for (int i = 0; i < normalized.size(); i++) {
            Matcher label = MERCHANT_LABEL.matcher(normalized.get(i));
            if (!label.find()) {
                continue;
            }
            String raw = originalLines.get(i);
            int colon = raw.indexOf(':');
            if (colon >= 0 && !raw.substring(colon + 1).trim().isEmpty()) {
                String value = raw.substring(colon + 1).trim();
                if (isStoreName(normalize(value))) {
                    return value;
                }
            }
            // ML Kit sắp xếp theo chiều cao. Giá trị bên phải có thể đứng trước nhãn.
            for (int pos : new int[]{i + 1, i - 1}) {
                if (pos >= 0 && pos < normalized.size() && isStoreName(normalized.get(pos))
                        && !ADDRESS_NUMBER.matcher(normalized.get(pos)).find()) {
                    return originalLines.get(pos).trim();
                }
            }
        }
        int scan = Math.min(STORE_NAME_SCAN_LINES, normalized.size());
        for (int i = 0; i < scan; i++) {
            if (isStoreName(normalized.get(i)) && !SHOP_FOOTER.matcher(originalLines.get(i)).find()) {
                return reconcileBrand(originalLines.get(i).trim(), originalLines);
            }
        }
        // Chỉ lấy tên ngắn trong câu cảm ơn khi không đọc được tiêu đề.
        for (String line : originalLines) {
            Matcher footer = SHOP_FOOTER.matcher(line.trim());
            if (footer.find() && isStoreName(normalize(footer.group(1)))) {
                return footer.group(1).trim();
            }
        }
        return null;
    }

    private static boolean isStoreName(String line) {
        int digits = countDigits(line);
        return countLetters(line) >= MIN_STORE_NAME_LETTERS
                && digits < MAX_STORE_NAME_DIGITS && digits <= countLetters(line)
                && !containsAny(line, TITLE_WORDS) && !containsAny(line, ADDRESS_WORDS)
                && !hasTotalKeyword(line) && !MERCHANT_LABEL.matcher(line).find()
                && !DATE_PATTERN.matcher(line).find() && !NON_STORE_NAME_WORDS.matcher(line).find()
                && !line.startsWith("cam on") && !line.startsWith("thank you")
                && !line.contains("://") && !line.endsWith("bank") && !line.startsWith("ngan hang");
    }

    // Chỉ hiệu chỉnh chữ đầu bị đọc sai khi cả địa chỉ web lẫn một dòng khác xác nhận tên.
    private static String reconcileBrand(String header, List<String> lines) {
        int space = header.indexOf(' ');
        if (space < 5) {
            return header;
        }
        String first = header.substring(0, space).toLowerCase(Locale.ROOT);
        for (int i = 0; i < Math.min(STORE_NAME_SCAN_LINES, lines.size()); i++) {
            Matcher domain = SHOP_DOMAIN.matcher(lines.get(i).toLowerCase(Locale.ROOT));
            if (!domain.find() || domain.group(1).length() != first.length()) {
                continue;
            }
            String brand = domain.group(1);
            int differences = 0;
            for (int j = 0; j < first.length(); j++) {
                if (first.charAt(j) != brand.charAt(j)) {
                    differences++;
                }
            }
            if (differences == 0 || differences > 2) {
                continue;
            }
            Pattern word = Pattern.compile("\\b" + Pattern.quote(brand) + "\\b", Pattern.CASE_INSENSITIVE);
            for (String line : lines) {
                Matcher match = word.matcher(line);
                if (!line.contains("://") && match.find()) {
                    return match.group() + header.substring(space);
                }
            }
        }
        return header;
    }

    private static int countLetters(String line) {
        int count = 0;
        for (int i = 0; i < line.length(); i++) {
            if (Character.isLetter(line.charAt(i))) {
                count++;
            }
        }
        return count;
    }

    private static int countDigits(String line) {
        int count = 0;
        for (int i = 0; i < line.length(); i++) {
            if (Character.isDigit(line.charAt(i))) {
                count++;
            }
        }
        return count;
    }
}