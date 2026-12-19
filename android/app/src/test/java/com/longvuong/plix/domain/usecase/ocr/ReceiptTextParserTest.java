package com.longvuong.plix.domain.usecase.ocr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.longvuong.plix.domain.usecase.ocr.ReceiptParseResult.TotalSource;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ReceiptTextParserTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 8);

    //4 hoá đơn cố định, đúng như DP_02 mục 2.7
    private static final List<String> HD1 = Arrays.asList(
            "HIGHLANDS COFFEE",
            "DC: 12 Le Loi, Q1",
            "08/11/2026 09:15",
            "Ca phe sua da 45.000",
            "Banh mi 30.000",
            "Tam tinh 75.000",
            "Phi dich vu 60.000",
            "Tong cong 135.000",
            "Thanh toan 135.000");

    private static final List<String> HD2 = Arrays.asList(
            "CIRCLE K",
            "07/11/2026 18:40",
            "Sua chua 18.000",
            "Tong tien 18.000",
            "Tien khach dua 20.000",
            "Tien thua 2.000");

    private static final List<String> HD3 = Arrays.asList(
            "BACH HOA XANH",
            "08.11.2026",
            "Sua tuoi 62.000",
            "Rau cai 85.000",
            "TONG CONG",
            "147.000");

    private static final List<String> HD4 = Arrays.asList(
            "QUAN COM TAM",
            "Com suon 45.000",
            "Tra da 5.000",
            "Cam on quy khach");

    private final ReceiptTextParser parser = new ReceiptTextParser();

    private ReceiptParseResult parse(String... lines) {
        return parser.parse(Arrays.asList(lines), TODAY);
    }

    /**
     * TN2-U01
     * HD1 (có THANH TOÁN và TỔNG CỘNG): lấy dòng 'Thanh toan' (P1 cao hơn P2) = 135000, ngày 2026-11-08, tên 'HIGHLANDS COFFEE'.
     */
    @Test
    public void parse_hd1WithPaymentAndTotalLines_prefersPaymentLine() {
        ReceiptParseResult result = parser.parse(HD1, TODAY);

        assertEquals(Long.valueOf(135_000L), result.totalAmount);
        assertEquals(TotalSource.KEYWORD, result.totalSource);
        assertEquals(LocalDate.of(2026, 11, 8), result.date);
        assertEquals("HIGHLANDS COFFEE", result.storeName);
    }

    /**
     * TN2-U02
     * HD2 (Tong tien + tiền khách đưa + tiền thừa): total = 18000, ngày 2026-11-07, tên 'CIRCLE K'; hai dòng tiền khách đưa và tiền thừa không được chọn.
     */
    @Test
    public void parse_hd2WithChangeLines_ignoresCashGivenAndChange() {
        ReceiptParseResult result = parser.parse(HD2, TODAY);

        assertEquals(Long.valueOf(18_000L), result.totalAmount);
        assertEquals(TotalSource.KEYWORD, result.totalSource);
        assertEquals(LocalDate.of(2026, 11, 7), result.date);
        assertEquals("CIRCLE K", result.storeName);
    }

    /**
     * TN2-U03
     * HD3 (nhãn 'TONG CONG' và số tiền nằm ở 2 dòng): lấy dòng kế tiếp = 147000, ngày 2026-11-08 từ '08.11.2026', tên 'BACH HOA XANH'.
     */
    @Test
    public void parse_hd3WithLabelAndAmountOnSeparateLines_takesNextLine() {
        ReceiptParseResult result = parser.parse(HD3, TODAY);

        assertEquals(Long.valueOf(147_000L), result.totalAmount);
        assertEquals(TotalSource.KEYWORD, result.totalSource);
        assertEquals(LocalDate.of(2026, 11, 8), result.date);
        assertEquals("BACH HOA XANH", result.storeName);
    }

    /**
     * TN2-U04
     * HD4 (không có từ khoá tổng): dự phòng lấy số lớn nhất = 45000, totalSource = FALLBACK_MAX, không có ngày, tên 'QUAN COM TAM'.
     */
    @Test
    public void parse_hd4WithoutTotalKeyword_fallsBackToLargestAmount() {
        ReceiptParseResult result = parser.parse(HD4, TODAY);

        assertEquals(Long.valueOf(45_000L), result.totalAmount);
        assertEquals(TotalSource.FALLBACK_MAX, result.totalSource);
        assertNull(result.date);
        assertEquals("QUAN COM TAM", result.storeName);
    }

    /**
     * TN2-U05
     * ['CUA HANG ABC', 'Cam on quy khach'] không có số tiền: total = null (NONE), date = null, tên 'CUA HANG ABC'.
     */
    @Test
    public void parse_withoutAnyAmount_returnsNullTotalAndNoneSource() {
        ReceiptParseResult result = parse("CUA HANG ABC", "Cam on quy khach");

        assertNull(result.totalAmount);
        assertEquals(TotalSource.NONE, result.totalSource);
        assertNull(result.date);
        assertEquals("CUA HANG ABC", result.storeName);
    }

    /**
     * TN2-U06
     * ['Tam tinh 100.000', 'Giam gia 10.000', 'Tong cong 90.000']: tạm tính và giảm giá không phải tổng, total = 90000.
     */
    @Test
    public void parse_withSubtotalAndDiscount_returnsTotalLine() {
        ReceiptParseResult result = parse("Tam tinh 100.000", "Giam gia 10.000", "Tong cong 90.000");

        assertEquals(Long.valueOf(90_000L), result.totalAmount);
    }

    /**
     * TN2-U07
     * ['Tong tien giam gia 10.000', 'Thanh toan 90.000']: dòng 'Tong tien giam gia' bị loại dù có 'tong tien', total = 90000.
     */
    @Test
    public void parse_totalLineContainingDiscountWord_isExcluded() {
        ReceiptParseResult result = parse("Tong tien giam gia 10.000", "Thanh toan 90.000");

        assertEquals(Long.valueOf(90_000L), result.totalAmount);
        //nếu chỉ có dòng giảm giá thì dòng đó không được nhận làm tổng, cũng không lọt vào bước dự phòng
        assertNull(parse("Tong tien giam gia 10.000").totalAmount);
    }

    /**
     * TN2-U08
     * ['Tổng cộng 125.000'] (có dấu) và ['Tong cong 125.000'] (không dấu) đều cho total = 125000.
     */
    @Test
    public void parse_accentedAndUnaccentedKeyword_giveSameTotal() {
        ReceiptParseResult accented = parse("Tổng cộng 125.000");
        ReceiptParseResult unaccented = parse("Tong cong 125.000");

        assertEquals(Long.valueOf(125_000L), accented.totalAmount);
        assertEquals(TotalSource.KEYWORD, accented.totalSource); //khớp từ khoá, không phải dự phòng số lớn nhất
        assertEquals(Long.valueOf(125_000L), unaccented.totalAmount);
        assertEquals(TotalSource.KEYWORD, unaccented.totalSource);
    }

    /**
     * TN2-U09
     * ['TONG CÔNG 125.000'] (Ô thay cho Ộ do OCR nhận sai dấu): chuẩn hoá bỏ dấu ra 'tong cong' nên total = 125000.
     */
    @Test
    public void parse_misrecognizedAccent_stillMatchesKeyword() {
        ReceiptParseResult result = parse("TONG CÔNG 125.000");

        assertEquals(Long.valueOf(125_000L), result.totalAmount);
        assertEquals(TotalSource.KEYWORD, result.totalSource); //khớp từ khoá, không phải dự phòng số lớn nhất
    }

    /**
     * TN2-U10
     * Các định dạng số tiền (mỗi chuỗi là một dòng hoá đơn): '45,000', '45.000', '45.000đ', '45.000 VND', '1.250.000', '45000đ'
     * cho 45000, 45000, 45000, 45000, 1250000, 45000.
     */
    @Test
    public void parse_variousAmountFormats_areReadCorrectly() {
        assertEquals(Long.valueOf(45_000L), parse("45,000").totalAmount);
        assertEquals(Long.valueOf(45_000L), parse("45.000").totalAmount);
        assertEquals(Long.valueOf(45_000L), parse("45.000đ").totalAmount);
        assertEquals(Long.valueOf(45_000L), parse("45.000 VND").totalAmount);
        assertEquals(Long.valueOf(1_250_000L), parse("1.250.000").totalAmount);
        assertEquals(Long.valueOf(45_000L), parse("45000đ").totalAmount);
    }

    /**
     * TN2-U11
     * ['Tong cong 1.000.000.000.000'] lớn hơn FormValidator.MAX_AMOUNT (999.999.999.999): total = null.
     */
    @Test
    public void parse_amountAboveMaxAmount_returnsNullTotal() {
        ReceiptParseResult result = parse("Tong cong 1.000.000.000.000");

        assertNull(result.totalAmount);
        assertEquals(TotalSource.NONE, result.totalSource);
    }

    /**
     * TN2-U12
     * Các định dạng ngày '08/11/2026', '08-11-2026', '08.11.2026', '08/11/26' đều cho 2026-11-08.
     */
    @Test
    public void parse_variousDateFormats_allGive20261108() {
        LocalDate expected = LocalDate.of(2026, 11, 8);

        assertEquals(expected, parse("08/11/2026").date);
        assertEquals(expected, parse("08-11-2026").date);
        assertEquals(expected, parse("08.11.2026").date);
        assertEquals(expected, parse("08/11/26").date);
    }

    /**
     * TN2-U13
     * '01/01/2027' với today = 2026-11-08: vượt hết năm hiện tại (31/12/2026) nên date = null.
     */
    @Test
    public void parse_dateBeyondEndOfCurrentYear_returnsNullDate() {
        assertNull(parse("01/01/2027").date);
    }

    /**
     * TN2-U14
     * '08/11/2020' với today = 2026-11-08: trước giới hạn dưới 2021-11-08 nên date = null.
     */
    @Test
    public void parse_dateMoreThanFiveYearsAgo_returnsNullDate() {
        assertNull(parse("08/11/2020").date);
    }

    /**
     * TN2-U15
     * '31/02/2026' là ngày không tồn tại: date = null.
     */
    @Test
    public void parse_nonexistentDate_returnsNullDate() {
        assertNull(parse("31/02/2026").date);
    }

    /**
     * TN2-U16
     * ['HOA DON BAN HANG', 'SIEU THI COOPMART', 'DC: 12 Le Loi']: bỏ qua dòng tiêu đề, tên = 'SIEU THI COOPMART'.
     */
    @Test
    public void parse_storeName_skipsTitleLine() {
        ReceiptParseResult result = parse("HOA DON BAN HANG", "SIEU THI COOPMART", "DC: 12 Le Loi");

        assertEquals("SIEU THI COOPMART", result.storeName);
    }

    /**
     * TN2-U17
     * ['0909123456', '08/11/2026', 'GS25']: bỏ qua dòng toàn số, dòng ngày và số điện thoại, tên = 'GS25'.
     */
    @Test
    public void parse_storeName_skipsNumericDateAndPhoneLines() {
        ReceiptParseResult result = parse("0909123456", "08/11/2026", "GS25");

        assertEquals("GS25", result.storeName);
    }

    /**
     * TN2-U18
     * Danh sách rỗng: total = null, date = null, store = null.
     */
    @Test
    public void parse_emptyList_returnsAllNull() {
        ReceiptParseResult result = parser.parse(Collections.<String>emptyList(), TODAY);

        assertNull(result.totalAmount);
        assertEquals(TotalSource.NONE, result.totalSource);
        assertNull(result.date);
        assertNull(result.storeName);
    }

    /**
     * TN2-U19
     * ['Thanh toan 100.000', 'Thanh toan 90.000']: nhiều dòng THANH TOÁN thì lấy dòng cuối, total = 90000.
     */
    @Test
    public void parse_multiplePaymentLines_takesLastOne() {
        ReceiptParseResult result = parse("Thanh toan 100.000", "Thanh toan 90.000");

        assertEquals(Long.valueOf(90_000L), result.totalAmount);
    }

    @Test
    public void spacedGroupsOnTotalLineOrFollowingLineAreOneAmount() {
        ReceiptParseResult receipt = parse("99 000", "Tiền chiết khấu", "29 700",
                "Tíên Thanh Toán :", "69 300", "Khách đưa", "99 000");
        assertEquals(Long.valueOf(69_300), receipt.totalAmount);
        assertEquals(TotalSource.KEYWORD, receipt.totalSource);
        assertEquals(Long.valueOf(69_300), parse("Tổng tiền 69 300 đ").totalAmount);
        assertEquals(Long.valueOf(32_757_000), parse("TONG CỘNG: UND32,757, 000").totalAmount);
        assertEquals(Long.valueOf(1_234_567), parse("Tổng cộng: 1\u00a0234\u202f567 VND").totalAmount);
        assertEquals(Long.valueOf(32_757_000), parse("Tổng cộng", "VND32,757,000").totalAmount);
    }

    @Test
    public void spacedNumbersWithoutReliableContextAreNotJoined() {
        assertNull(parse("ĐT 090 123 456").totalAmount);
        assertNull(parse("Tổng cộng", "090 123 456").totalAmount);
        assertNull(parse("Tổng cộng", "69 30").totalAmount);
        assertNull(parse("Tổng cộng", "2023 06 28 18:15").totalAmount);
        assertEquals(Long.valueOf(350_000), parse("1 350.000").totalAmount);
    }

    @Test
    public void damagedTotalDoesNotFallBackToAnUnrelatedPrice() {
        for (String line : Arrays.asList("TONG CÔNG: UND32,75?,000", "TỔNG CỘNG 32,7?7,000")) {
            ReceiptParseResult result = parse("99.000 VND", line);
            assertNull(result.totalAmount);
            assertEquals(TotalSource.NONE, result.totalSource);
        }
        assertNull(parse("99.000 VND", "Tổng cộng", "32,75?,000").totalAmount);
        assertEquals(Long.valueOf(32_757_000),
                parse("99.000 VND", "TONG CÔNG: VND32,757,000").totalAmount);
    }

    @Test
    public void secondReadingMustMatchAllVisibleDigitsOnTotalLine() {
        String first = "TONG CÔNG: UND32,75?,000";
        ReceiptParseResult result = parse("99.000 VND", first, "", "TỔNG CỘNG: VND32,757, 000");
        assertEquals(Long.valueOf(32_757_000), result.totalAmount);
        assertEquals(TotalSource.RECHECKED, result.totalSource);
        assertNull(parse(first, "TỔNG CỘNG: 32.657.000").totalAmount);
        assertNull(parse(first, "TỔNG CỘNG: 32.757").totalAmount);
        assertNull(parse(first, "Hàng 32.757.000").totalAmount);
        assertNull(parse("Tổng cộng: 32,7??,000", "TỔNG CỘNG: 32.757.000").totalAmount);
    }

    @Test
    public void yearFirstDateSupportsPrintedSpacesAndKeepsTransactionLimits() {
        for (String date : Arrays.asList("2023 06 28 18:15", "2023-06-28", "2023/06/28", "2023.06.28")) {
            ReceiptParseResult result = parse(date, "Tổng thanh toán", "3,150,000");
            assertEquals(LocalDate.of(2023, 6, 28), result.date);
            assertEquals(Long.valueOf(3_150_000), result.totalAmount);
        }
        assertNull(parse("2020 06 28").date);
        assertNull(parse("2027-01-01").date);
        assertNull(parse("2023 02 29").date);
        assertNull(parse("Tổng cộng 2023 06 28").totalAmount);
    }

    @Test
    public void pointOfSaleNameWinsOverBankLogoEvenAfterFiveLines() {
        assertEquals("ZARA", parse("Vietcombank", "Biên lai", "99.000 VND", "Số lô", "123",
                "ZARA", "TÊN ĐẠI LÝ:", "VINCOM CENTER 72LETHANH", "ĐỊA CHỈ ĐẠI LÝ:").storeName);
        assertEquals("Quán Mộc", parse("NGÂN HÀNG", "Tên cửa hàng: Quán Mộc", "Tổng 50.000").storeName);
        assertEquals("Market 24", parse("ABC Bank", "Merchant name:", "Market 24", "Địa chỉ: Hà Nội").storeName);
        assertNull(parse("ABC Bank", "Tên đại lý:", "0934567899", "Tổng cộng 12.000").storeName);
    }

    @Test
    public void onlyUseFooterWhenHeaderIsMissing() {
        assertEquals("Fahasa", parse("HÓA ĐƠN BÁN LẺ", "Tổng tiền 69.000",
                "Cảm ơn quý khách đã mua hàng tại Fahasa").storeName);
        assertEquals("SHOP MỘC", parse("SHOP MỘC", "Mua hàng tại Cửa hàng khác").storeName);
    }

    @Test
    public void brandCorrectionNeedsIndependentEvidence() {
        assertEquals("Manwah Hoang Van Thu", parse("Kanvah Hoang Van Thu", "Web: http://manwah.com.vn",
                "Khăn lạnh Manwah").storeName);
        assertEquals("Kanvah Hoang Van Thu", parse("Kanvah Hoang Van Thu", "Web: http://manwah.com.vn").storeName);
        assertEquals("Quang Minh", parse("Quang Minh", "Web: https://www.store.vn", "Store").storeName);
    }

    //OCR01
    @Test
    public void parse_paymentCodeLine_isNotTreatedAsTotal() {
        ReceiptParseResult result = parse("Tong cong 167.000", "Ma thanh toan 123456789");

        assertEquals(Long.valueOf(167_000L), result.totalAmount);
        assertEquals(TotalSource.KEYWORD, result.totalSource);
    }

    //OCR02
    @Test
    public void parse_customerPaidLine_isNotTreatedAsTotal() {
        ReceiptParseResult result = parse("Tong cong 167.000", "Khach thanh toan 200.000", "Tien thua 33.000");

        assertEquals(Long.valueOf(167_000L), result.totalAmount);
    }

    //OCR03
    @Test
    public void parse_paymentMethodLabelWithoutAmount_doesNotHideRealTotal() {
        ReceiptParseResult result = parse("Thanh toan 167.000", "Phuong thuc thanh toan", "Mat hang 250.000");

        assertEquals(Long.valueOf(167_000L), result.totalAmount);
        assertEquals(TotalSource.KEYWORD, result.totalSource);
    }

    //OCR04
    @Test
    public void parse_bareDigitsOnNextLine_areAcceptedButPhoneNumbersAreNot() {
        assertEquals(Long.valueOf(167_000L), parse("Tong cong", "167000").totalAmount);
        assertNull(parse("Tong cong", "0901234567").totalAmount);
        assertNull(parse("Tong cong", "1234567890123").totalAmount);
    }

    //OCR04
    @Test
    public void parse_zeroDecimals_areIgnored() {
        assertEquals(Long.valueOf(167_000L), parse("Tong cong 167.000,00 VND").totalAmount);
        assertEquals(Long.valueOf(167_000L), parse("Tong cong 167,000.00").totalAmount);
        assertEquals(Long.valueOf(1_000L), parse("Tong cong 1.000").totalAmount); //"1.000" vẫn là một nghìn
    }

    //OCR05
    @Test
    public void parse_storeName_skipsDateLabelAndFaxLines() {
        assertEquals("SONOCO", parse("Ngay tao 28/06/2023", "SONOCO", "Tong cong 10.000").storeName);
        assertEquals("CUA HANG ABC", parse("EAX 028 3822 1234", "CUA HANG ABC").storeName);
    }

    //OCR05
    @Test
    public void parse_storeName_noReliableLine_returnsNull() {
        assertNull(parse("Ngay tao 28/06/2023", "028 3822 1234", "Tong cong 10.000").storeName);
    }

    //OCR07
    @Test
    public void parse_largerAmountOnReceipt_setsHasLargerAmount() {
        assertTrue(parse("Tong cong 99.000", "Hang 32.757.000").hasLargerAmount);
        assertFalse(parse("Ca phe 45.000", "Tong cong 135.000", "Thanh toan 135.000").hasLargerAmount);
    }
}