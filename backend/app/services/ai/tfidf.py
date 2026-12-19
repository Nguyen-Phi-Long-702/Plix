"""
- TF(từ, note) = số lần từ xuất hiện trong note / tổng số từ trong note
- IDF(từ) = log(tổng số note trong tập training / số note chứa từ đó)
- TF-IDF(từ, note) = TF(từ, note) * IDF(từ)
"""
import csv
import math
import re
import unicodedata
from pathlib import Path
from typing import Dict, Iterable, List, Set

CSV_PATH = Path(__file__).resolve().parents[3] / "data" / "seed_categorization.csv"


def tokenize(text: str) -> List[str]:
    """Giữ dấu để phân biệt các từ như 'đồ' và 'đổ' khi người dùng có gõ dấu."""
    text = unicodedata.normalize("NFC", text.lower())
    text = re.sub(r"\b(?:cafe|café|coffee)\b", "cà phê", text)
    # Nhận diện cả cụm trước khi khớp từ đơn (trà/trả, sữa/sửa).
    text = re.sub(r"\btra\s+sua\b", "trà sữa", text)
    return re.findall(r"\w+", text)


def fold_token(token: str) -> str:
    decomposed = unicodedata.normalize("NFKD", token.lower().replace("đ", "d"))
    return "".join(char for char in decomposed if not unicodedata.combining(char))


class TokenIndex:
    """Chỉ mục phụ dùng cả khi fit và khi nạp từ vựng cũ từ DB, không đổi khóa JSON."""

    def __init__(self, vocabulary: Iterable[str]):
        self._variants: Dict[str, List[str]] = {}
        self._accented: Set[str] = set()
        for word in sorted(vocabulary):
            key = fold_token(word)
            self._variants.setdefault(key, []).append(word)
            if word != key:
                self._accented.add(word)

    def match(self, tokens: List[str]) -> List[List[str]]:
        """Mỗi từ đầu vào ứng với một nhóm cách viết có trong tập huấn luyện."""
        # Nếu câu đã khớp từ có dấu, tránh đổi từ lạ sang từ khác (vd. thấy -> thay).
        preserve_accents = not self._accented.isdisjoint(tokens)
        groups = []
        for token in tokens:
            key = fold_token(token)
            words = self._variants.get(key, [])
            if token == key:
                # 'nha' có thể là 'nhà' hoặc 'nha' (nha khoa).
                groups.append(words)
            elif token in words:
                groups.append([token])
            elif not preserve_accents and key in words:
                groups.append([key])
            else:
                groups.append([])
        return groups


class TfidfVectorizer:
    """Vector hoá note thành dict {từ: trọng số TF-IDF}, theo vocabulary
    xây dựng từ tập training truyền vào fit()."""

    def __init__(self):
        self._idf: Dict[str, float] = {}
        self._vocabulary: Set[str] = set()
        self._index = TokenIndex([])

    def fit(self, documents: List[str]) -> None:
        """Xây vocabulary + tính idf cho từng từ dựa trên tập documents
        (mỗi document là 1 note). Gọi lại fit() sẽ ghi đè state cũ."""
        total_docs = len(documents)
        if total_docs == 0:
            raise ValueError("documents rỗng — không thể fit TF-IDF")

        document_frequency: Dict[str, int] = {}
        for document in documents:
            tokens_in_document = set(tokenize(document))
            for token in tokens_in_document:
                document_frequency[token] = document_frequency.get(token, 0) + 1

        self._vocabulary = set(document_frequency.keys())
        self._index = TokenIndex(self._vocabulary)
        self._idf = {
            token: math.log(total_docs / df)
            for token, df in document_frequency.items()
        }

    def transform(self, text: str) -> Dict[str, float]:
        """Vector hoá 1 note thành dict {từ: trọng số TF-IDF}. Từ không có
        trong vocabulary (chưa gặp lúc fit) bị bỏ qua."""
        tokens = tokenize(text)
        if not tokens:
            return {}

        vector: Dict[str, float] = {}
        for variants in self._index.match(tokens):
            for word in variants:
                weight = self._idf[word] / len(tokens) / len(variants)
                vector[word] = vector.get(word, 0.0) + weight
        return vector


if __name__ == "__main__":
    with open(CSV_PATH, encoding="utf-8") as csv_file:
        training_notes = [row["note"] for row in csv.DictReader(csv_file)]

    vectorizer = TfidfVectorizer()
    vectorizer.fit(training_notes)

    example_notes = [
        "đi grab về nhà",
        "khám bệnh viện phí",
        "lương tháng này",
        "mua đồ gì đó lạ chưa từng thấy",
    ]
    for note in example_notes:
        print(note, "->", vectorizer.transform(note))
