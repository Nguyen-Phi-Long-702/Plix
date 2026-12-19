"""Bộ phân tích câu nhập nhanh tiếng Việt (rule-based)"""
import csv
import re
from functools import lru_cache
from typing import Dict, List, NamedTuple, Optional, Tuple

import asyncpg

from app.services.ai.tfidf import CSV_PATH, TokenIndex, tokenize

THOUSAND_MULTIPLIER = 1000
MILLION_MULTIPLIER = 1000000
# Cùng giới hạn VNĐ với FormValidator.MAX_AMOUNT của Android.
MAX_AMOUNT = 999_999_999_999

# Ưu tiên dấu phân cách rõ ràng trước khi tìm các khoản viết liền trong từng phần.
# Dấu phẩy nằm giữa hai chữ số (ví dụ "35,000đ", "12,5k") là một phần của số, không tách.
_SPLIT_PATTERN = re.compile(r"(?<!\d),|,(?!\d)|[+;\r\n]|\b(?:và|rồi)\b", re.IGNORECASE)

_THOUSANDS = r"k|nghìn|nghin|ngàn|ngan"
_MILLIONS = r"triệu|trieu|tr"
_DONG = r"đồng|dong|đ|vnd"
_UNITS = rf"{_THOUSANDS}|{_MILLIONS}|{_DONG}"

# Che ngày và các mốc lịch đơn lẻ nhưng giữ tiền trong "mỗi tháng 12 triệu".
_DATE_PATTERN = re.compile(
    r"(?<!\d)\d{1,2}\s*/\s*\d{1,2}(?:\s*/\s*\d{2,4})?(?!\d)"
    r"|(?<!\d)\d{1,2}-\d{1,2}-\d{4}(?!\d)"
    r"|\b(?:ngày|ngay|tháng|thang)\s+\d{1,2}(?:\s*/\s*\d{4})?"
    rf"(?!\d|[.,]\d|\s*[/\-]\s*\d|\s*(?:{_UNITS}|tr\d+)\b)"
    r"|\b(?:năm|nam)\s+(?:19|20)\d{2}\b",
    re.IGNORECASE,
)

# Giữ toàn bộ cụm tiền trong một match để khi bỏ tiền khỏi ghi chú không còn lẻ phần nghìn.
_NUMBER_PATTERN = re.compile(
    r"(?P<negative>[-−]\s*)?(?P<number>\d+(?:[.,]\d+)*)"
    rf"(?:\s*(?P<unit>{_UNITS})"
    rf"(?:(?P<compact>\d+)|\b(?:\s+(?P<thousands>\d+)\s*(?:{_THOUSANDS})\b)?)"
    rf"(?:\s+(?:{_DONG})\b)?(?!\w))?",
    re.IGNORECASE,
)

# Ký tự chữ (không phải chữ số, gạch dưới) đứng ngay sau số (bỏ qua khoảng trắng).
_LETTER_AFTER_PATTERN = re.compile(r"\s*[^\W\d_]")

_UNIT_MULTIPLIER = {
    "k": THOUSAND_MULTIPLIER,
    "nghìn": THOUSAND_MULTIPLIER,
    "ngàn": THOUSAND_MULTIPLIER,
    "nghin": THOUSAND_MULTIPLIER,
    "ngan": THOUSAND_MULTIPLIER,
    "triệu": MILLION_MULTIPLIER,
    "trieu": MILLION_MULTIPLIER,
    "tr": MILLION_MULTIPLIER,
}


# Không tách giảm giá, tổng kết hoặc phần còn lại của cùng một khoản thành giao dịch mới.
_ADJUSTMENT = re.compile(
    r"^(?:giảm|giam|bớt|bot|còn|con|tổng|tong|hết|het|trả lại|tra lai|"
    r"thối|thoi|tiền thừa|tien thua|chiết khấu|chiet khau|hoàn|hoan|"
    r"thành tiền|thanh tien|thanh toán|thanh toan|từ|tu|đến|den|cộng|cong)\b",
    re.IGNORECASE,
)


def _split_adjacent_payments(part: str) -> List[str]:
    # Chỉ suy ra ranh giới khi cả hai khoản đều có đơn vị và có mô tả ở giữa.
    start = 0
    previous = None
    segments = []
    for match in _NUMBER_PATTERN.finditer(part):
        if not match.group("unit") or _matched_amount(match) is None:
            continue
        if previous is not None:
            note = part[previous.end():match.start()].strip()
            if any(c.isalpha() for c in note) and not _ADJUSTMENT.match(note):
                segments.append(part[start:previous.end()].strip())
                start = previous.end()
        previous = match
    segments.append(part[start:].strip())
    return segments


def split_sentences(text: str) -> List[str]:
    """Giữ nguyên nội dung gốc của mỗi giao dịch để trả về cho ứng dụng."""
    parts = (part.strip() for part in _SPLIT_PATTERN.split(text))
    return [segment for part in parts if part for segment in _split_adjacent_payments(part)]


def _number_to_amount(number: str, unit: Optional[str]) -> Optional[int]:
    """Đổi số + đơn vị thành VNĐ nguyên. Định dạng không rõ nghĩa: trả None (cần nhập tay).
    - Không đơn vị hoặc "đ"/"vnd": số nguyên, hoặc nhóm nghìn đúng 3 chữ số ("35.000", "1,500,000").
    - Đơn vị k/nghìn/ngàn/triệu/tr: số nguyên hoặc thập phân 1-2 chữ số ("12,5k", "1.5tr")."""
    # Chặn chuỗi chữ số rất dài trước khi gọi int().
    if len(number) > len(f"{MAX_AMOUNT:,}"):
        return None
    groups = re.split(r"[.,]", number)
    multiplier = _UNIT_MULTIPLIER.get(unit.lower()) if unit else None
    if len(groups) == 1:
        return int(groups[0]) * (multiplier or 1)
    if multiplier is None:
        is_thousand_grouping = 1 <= len(groups[0]) <= 3 and all(len(group) == 3 for group in groups[1:])
        return int("".join(groups)) if is_thousand_grouping else None
    if len(groups) == 2 and len(groups[1]) <= 2:
        return int(groups[0]) * multiplier + int(groups[1]) * multiplier // 10 ** len(groups[1])
    return None


def _matched_amount(match: "re.Match[str]") -> Optional[int]:
    if match.group("negative"):
        return None
    number, unit, compact, thousands = match.group("number", "unit", "compact", "thousands")
    amount = _number_to_amount(number, unit)
    if amount is None:
        return None
    if compact or thousands:
        # 1tr5 = 1,5 triệu, trong khi 1 triệu 5 nghìn = 1.005.000đ.
        if not number.isdigit() or _UNIT_MULTIPLIER.get(unit.lower()) != MILLION_MULTIPLIER:
            return None
        if compact and (unit.lower() != "tr" or len(compact) > 3):
            return None
        if thousands and len(thousands) > 3:
            return None
        amount += int(compact.ljust(3, "0") if compact else thousands) * THOUSAND_MULTIPLIER
    return amount if 1 <= amount <= MAX_AMOUNT else None


def _find_money(text: str) -> Optional[Tuple[Optional[int], "re.Match[str]"]]:
    """Chọn số tiền của `text`. Trả (số tiền hoặc None nếu không rõ nghĩa, match của số đó),
    hoặc None nếu không có số nào là ứng viên.
    Quy tắc: bỏ các số nằm trong ngày (16/12); nếu có số kèm đơn vị thì lấy số kèm đơn vị đầu tiên
    (số lượng như "2 tô" bị bỏ qua); nếu không thì chỉ chấp nhận đúng 1 số trần đứng riêng
    (không có chữ ngay sau), còn lại là mơ hồ -> số tiền None."""
    # Giữ nguyên vị trí để remove_money vẫn cắt đúng đoạn trong câu gốc.
    masked = _DATE_PATTERN.sub(lambda date: " " * len(date[0]), text)
    candidates = list(_NUMBER_PATTERN.finditer(masked))
    if not candidates:
        return None
    with_unit = [match for match in candidates if match.group("unit")]
    chosen = (with_unit or candidates)[0]
    if not with_unit and (len(candidates) > 1 or _LETTER_AFTER_PATTERN.match(text, chosen.end())):
        return None, chosen
    return _matched_amount(chosen), chosen


def extract_money(text: str) -> Optional[int]:
    """Tìm số tiền trong `text`, trả về VNĐ nguyên (ví dụ "50k" -> 50000, "3 triệu" -> 3000000).
    Không có số tiền nào hoặc có nhưng mơ hồ (nhiều số trần, số trần dính chữ, định dạng lạ): trả None."""
    found = _find_money(text)
    return None if found is None else found[0]


def needs_manual_amount(text: str) -> bool:
    """Khi chưa đọc được tiền, vẫn cho Gemini xử lý số lượng như '2 ly hết ba chục'."""
    if _DATE_PATTERN.search(text):
        return True
    for match in _NUMBER_PATTERN.finditer(text):
        if match.group("negative") or match.group("unit"):
            return True
        amount = _number_to_amount(match.group("number"), None)
        if amount is None or not 1 <= amount <= MAX_AMOUNT:
            return True
    return False


def remove_money(text: str) -> str:
    """Bỏ số tiền (đúng cái extract_money chọn) khỏi `text`, giữ phần còn lại.
    Không có số tiền rõ nghĩa: giữ nguyên `text` (chỉ gọn khoảng trắng)."""
    found = _find_money(text)
    if found is None or found[0] is None:
        return " ".join(text.split())
    match = found[1]
    return " ".join((text[: match.start()] + " " + text[match.end():]).split())


@lru_cache(maxsize=1)
def _load_keyword_dictionary() -> Tuple[Dict[str, Dict[str, int]], TokenIndex]:
    """Từ điển từ khoá xây từ seed_categorization.csv (dùng chung với seed của TF-IDF/Naive Bayes):
    {từ: {tên category: số note của category đó có chứa từ này}}."""
    dictionary: Dict[str, Dict[str, int]] = {}
    with open(CSV_PATH, encoding="utf-8") as csv_file:
        for row in csv.DictReader(csv_file):
            for token in set(tokenize(row["note"])):
                counts = dictionary.setdefault(token, {})
                counts[row["category"]] = counts.get(row["category"], 0) + 1
    return dictionary, TokenIndex(dictionary)


def match_category(text: str) -> Tuple[Optional[str], float]:
    """Khớp từ khoá của `text` (đã bỏ số tiền) với từ điển; trả (tên category, confidence).
    Mỗi từ khớp chia 1 điểm cho các category theo tỷ lệ số note của category đó chứa từ này.
    Category có tổng điểm cao nhất thắng (bằng điểm: category xuất hiện trước trong từ điển).
    Chia cho cả số từ chưa biết để một từ khớp lẻ tẻ không tạo confidence 100%."""
    dictionary, index = _load_keyword_dictionary()
    scores: Dict[str, float] = {}
    words = tokenize(_DATE_PATTERN.sub(" ", text))
    tokens = list(dict.fromkeys(t for t in words if not t.isdigit()))
    for variants in index.match(tokens):
        total = sum(sum(dictionary[word].values()) for word in variants)
        for word in variants:
            for category_name, count in dictionary[word].items():
                scores[category_name] = scores.get(category_name, 0.0) + count / total
    if not scores:
        return None, 0.0
    best = max(scores, key=scores.get)
    return best, scores[best] / len(tokens)


class ParsedPart(NamedTuple):
    amount: Optional[int]
    category_name: Optional[str]
    confidence: float


def parse_text(text: str) -> List[ParsedPart]:
    """Tách câu thành các phần; mỗi phần ra 1 ParsedPart. Phần không có số tiền hợp lệ:
    (None, None, 0.0) = cần nhập tay, không đoán."""
    parts = []
    for part in split_sentences(text):
        amount = extract_money(part)
        if amount is None:
            parts.append(ParsedPart(None, None, 0.0))
            continue
        category_name, confidence = match_category(remove_money(part))
        parts.append(ParsedPart(amount, category_name, confidence))
    return parts


# Nguồn của item trong response /parse-nl: parser tự viết (rule-based).
SOURCE_RULE = "rule"


async def load_category_id_by_name(
    pool: asyncpg.Pool, user_id: str, transaction_type: Optional[str] = None
) -> Dict[str, str]:
    """Whitelist category của user (category hệ thống + category của chính user, chưa xoá):
    {tên category: category_id}. Trùng tên: lấy category hệ thống (query xếp user_id NULL lên trước)."""
    query = """
        SELECT id, name FROM categories
        WHERE is_deleted = false
          AND (user_id IS NULL OR user_id = $1)
    """
    args = [user_id]
    if transaction_type is not None:
        query += " AND type = $2"
        args.append(transaction_type)
    rows = await pool.fetch(query + " ORDER BY user_id NULLS FIRST", *args)
    category_id_by_name: Dict[str, str] = {}
    for row in rows:
        category_id_by_name.setdefault(row["name"], row["id"])
    return category_id_by_name


async def parse_quick_add(
    pool: asyncpg.Pool, user_id: str, text: str, transaction_type: Optional[str] = None
) -> List[Tuple[Optional[int], Optional[str], float]]:
    """Parse câu nhập nhanh, đổi tên category sang category_id theo whitelist của user
    (category hệ thống + category của chính user, chưa xoá). Tên không có trong whitelist: None."""
    parts = parse_text(text)
    category_id_by_name = await load_category_id_by_name(pool, user_id, transaction_type)
    items = []
    for part in parts:
        category_id = category_id_by_name.get(part.category_name)
        items.append((part.amount, category_id, part.confidence if category_id else 0.0))
    return items
