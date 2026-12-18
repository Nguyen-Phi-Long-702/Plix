"""Bộ phân tích câu nhập nhanh tiếng Việt (rule-based)"""
import csv
import re
from functools import lru_cache
from typing import Dict, List, NamedTuple, Optional, Tuple

import asyncpg

from app.services.ai.tfidf import CSV_PATH, tokenize

THOUSAND_MULTIPLIER = 1000
MILLION_MULTIPLIER = 1000000

# Tách theo dấu phẩy, dấu cộng và các liên từ phổ biến "và", "rồi" (chỉ khi đứng riêng thành 1 từ).
# Dấu phẩy nằm giữa hai chữ số (ví dụ "35,000đ", "12,5k") là một phần của số, không tách.
_SPLIT_PATTERN = re.compile(r"(?<!\d),|,(?!\d)|\+|\b(?:và|rồi)\b", re.IGNORECASE)

# Ngày dạng "16/12" hoặc "16/12/2026": các số bên trong không phải số tiền.
_DATE_PATTERN = re.compile(r"(?<!\d)\d{1,2}/\d{1,2}(?:/\d{2,4})?(?!\d)")

# Một số (có thể có dấu chấm/phẩy bên trong) và đơn vị đi kèm (nếu có).
# Đơn vị: "k"/"nghìn"/"ngàn" (nhân 1.000), "triệu"/"trieu"/"tr" (nhân 1.000.000), "đ"/"vnd" (VNĐ nguyên).
# (?!\w) ở cuối đơn vị: đơn vị phải đứng riêng, không dính vào chữ phía sau
# (ví dụ "2 kem" không được hiểu là "2k" + "em").
_NUMBER_PATTERN = re.compile(
    r"(?P<number>\d+(?:[.,]\d+)*)"
    r"(?:\s*(?P<unit>k|nghìn|ngàn|triệu|trieu|tr|đ|vnd)(?!\w))?",
    re.IGNORECASE,
)

# Ký tự chữ (không phải chữ số, gạch dưới) đứng ngay sau số (bỏ qua khoảng trắng).
_LETTER_AFTER_PATTERN = re.compile(r"\s*[^\W\d_]")

_UNIT_MULTIPLIER = {
    "k": THOUSAND_MULTIPLIER,
    "nghìn": THOUSAND_MULTIPLIER,
    "ngàn": THOUSAND_MULTIPLIER,
    "triệu": MILLION_MULTIPLIER,
    "trieu": MILLION_MULTIPLIER,
    "tr": MILLION_MULTIPLIER,
}


def split_sentences(text: str) -> List[str]:
    """Tách câu nhập nhanh thành các phần; mỗi phần là 1 giao dịch ứng viên.
    Tách theo dấu phẩy (trừ dấu phẩy nằm giữa hai chữ số), dấu cộng và liên từ "và", "rồi";
    bỏ khoảng trắng thừa và phần rỗng."""
    parts = (part.strip() for part in _SPLIT_PATTERN.split(text))
    return [part for part in parts if part]


def _number_to_amount(number: str, unit: Optional[str]) -> Optional[int]:
    """Đổi số + đơn vị thành VNĐ nguyên. Định dạng không rõ nghĩa: trả None (cần nhập tay).
    - Không đơn vị hoặc "đ"/"vnd": số nguyên, hoặc nhóm nghìn đúng 3 chữ số ("35.000", "1,500,000").
    - Đơn vị k/nghìn/ngàn/triệu/tr: số nguyên hoặc thập phân 1-2 chữ số ("12,5k", "1.5tr")."""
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


def _find_money(text: str) -> Optional[Tuple[Optional[int], "re.Match[str]"]]:
    """Chọn số tiền của `text`. Trả (số tiền hoặc None nếu không rõ nghĩa, match của số đó),
    hoặc None nếu không có số nào là ứng viên.
    Quy tắc: bỏ các số nằm trong ngày (16/12); nếu có số kèm đơn vị thì lấy số kèm đơn vị đầu tiên
    (số lượng như "2 tô" bị bỏ qua); nếu không thì chỉ chấp nhận đúng 1 số trần đứng riêng
    (không có chữ ngay sau), còn lại là mơ hồ -> số tiền None."""
    date_spans = [match.span() for match in _DATE_PATTERN.finditer(text)]
    candidates = [
        match
        for match in _NUMBER_PATTERN.finditer(text)
        if not any(start <= match.start() < end for start, end in date_spans)
    ]
    if not candidates:
        return None
    with_unit = [match for match in candidates if match.group("unit")]
    if with_unit:
        chosen = with_unit[0]
        return _number_to_amount(chosen.group("number"), chosen.group("unit")), chosen
    chosen = candidates[0]
    if len(candidates) > 1 or _LETTER_AFTER_PATTERN.match(text, chosen.end()):
        return None, chosen
    return _number_to_amount(chosen.group("number"), None), chosen


def extract_money(text: str) -> Optional[int]:
    """Tìm số tiền trong `text`, trả về VNĐ nguyên (ví dụ "50k" -> 50000, "3 triệu" -> 3000000).
    Không có số tiền nào hoặc có nhưng mơ hồ (nhiều số trần, số trần dính chữ, định dạng lạ): trả None."""
    found = _find_money(text)
    return None if found is None else found[0]


def remove_money(text: str) -> str:
    """Bỏ số tiền (đúng cái extract_money chọn) khỏi `text`, giữ phần còn lại.
    Không có số tiền rõ nghĩa: giữ nguyên `text` (chỉ gọn khoảng trắng)."""
    found = _find_money(text)
    if found is None or found[0] is None:
        return " ".join(text.split())
    match = found[1]
    return " ".join((text[: match.start()] + " " + text[match.end():]).split())


@lru_cache(maxsize=1)
def _load_keyword_dictionary() -> Dict[str, Dict[str, int]]:
    """Từ điển từ khoá xây từ seed_categorization.csv (dùng chung với seed của TF-IDF/Naive Bayes):
    {từ: {tên category: số note của category đó có chứa từ này}}."""
    dictionary: Dict[str, Dict[str, int]] = {}
    with open(CSV_PATH, encoding="utf-8") as csv_file:
        for row in csv.DictReader(csv_file):
            for token in set(tokenize(row["note"])):
                counts = dictionary.setdefault(token, {})
                counts[row["category"]] = counts.get(row["category"], 0) + 1
    return dictionary


def match_category(text: str) -> Tuple[Optional[str], float]:
    """Khớp từ khoá của `text` (đã bỏ số tiền) với từ điển; trả (tên category, confidence).
    Mỗi từ khớp chia 1 điểm cho các category theo tỷ lệ số note của category đó chứa từ này.
    Category có tổng điểm cao nhất thắng (bằng điểm: category xuất hiện trước trong từ điển).
    confidence = điểm của category thắng / số từ khớp, nằm trong [0, 1]: từ khoá chỉ thuộc 1
    category -> 1.0; từ khoá lẫn nhiều category -> thấp hơn. Không từ nào khớp: (None, 0.0)."""
    dictionary = _load_keyword_dictionary()
    scores: Dict[str, float] = {}
    matched_tokens = 0
    for token in dict.fromkeys(tokenize(text)):
        counts = dictionary.get(token)
        if counts is None:
            continue
        matched_tokens += 1
        total = sum(counts.values())
        for category_name, count in counts.items():
            scores[category_name] = scores.get(category_name, 0.0) + count / total
    if matched_tokens == 0:
        return None, 0.0
    best = max(scores, key=scores.get)
    return best, scores[best] / matched_tokens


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


async def load_category_id_by_name(pool: asyncpg.Pool, user_id: str) -> Dict[str, str]:
    """Whitelist category của user (category hệ thống + category của chính user, chưa xoá):
    {tên category: category_id}. Trùng tên: lấy category hệ thống (query xếp user_id NULL lên trước)."""
    rows = await pool.fetch(
        """
        SELECT id, name FROM categories
        WHERE is_deleted = false
          AND (user_id IS NULL OR user_id = $1)
        ORDER BY user_id NULLS FIRST
        """,
        user_id,
    )
    category_id_by_name: Dict[str, str] = {}
    for row in rows:
        category_id_by_name.setdefault(row["name"], row["id"])
    return category_id_by_name


async def parse_quick_add(
    pool: asyncpg.Pool, user_id: str, text: str
) -> List[Tuple[Optional[int], Optional[str], float]]:
    """Parse câu nhập nhanh, đổi tên category sang category_id theo whitelist của user
    (category hệ thống + category của chính user, chưa xoá). Tên không có trong whitelist: None."""
    parts = parse_text(text)
    category_id_by_name = await load_category_id_by_name(pool, user_id)
    return [
        (part.amount, category_id_by_name.get(part.category_name), part.confidence)
        for part in parts
    ]