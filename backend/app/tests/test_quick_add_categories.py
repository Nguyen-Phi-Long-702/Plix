"""Kiểm thử API với mô hình seed, truy vấn danh mục và SQLite trong bộ nhớ."""
import csv
import json
import sqlite3

import pytest
from fastapi.testclient import TestClient

from app.core.security import verify_jwt
from app.main import app
from app.services.ai import gemini_fallback
from app.services.ai.naive_bayes import NaiveBayesClassifier
from app.services.ai.tfidf import CSV_PATH, TfidfVectorizer
from app.services.ai.train_seed_model import SEED_USER_ID
from scripts.smoke_quick_add import check_quick_add


class CategoryPool:
    def __init__(self, db, seed):
        self.db = db
        self.seed = seed

    def _execute(self, query, args):
        return self.db.execute(query, {str(i): arg for i, arg in enumerate(args, 1)})

    async def fetchrow(self, query, *args):
        if "FROM ai_model_params" in query:
            return self.seed if args == (SEED_USER_ID,) else None
        return self._execute(query, args).fetchone()

    async def fetch(self, query, *args):
        return self._execute(query, args).fetchall()


@pytest.fixture(scope="module")
def client():
    with CSV_PATH.open(encoding="utf-8") as stream:
        rows = list(csv.DictReader(stream))
    notes = [row["note"] for row in rows]
    labels = [row["category"] for row in rows]
    vectorizer = TfidfVectorizer()
    vectorizer.fit(notes)
    classifier = NaiveBayesClassifier()
    classifier.fit(notes, labels)
    seed = {
        "idf": json.dumps(vectorizer._idf),
        "class_priors": json.dumps(classifier._log_prior),
        "likelihoods": json.dumps(classifier._log_likelihood),
        "trained_at": None, "training_sample_count": 0, "is_training": False,
    }
    db = sqlite3.connect(":memory:", check_same_thread=False)
    db.row_factory = sqlite3.Row
    db.execute("CREATE TABLE categories (id, name, type, user_id, is_deleted, updated_at)")
    db.executemany("INSERT INTO categories VALUES (?, ?, ?, NULL, false, 0)", [
        (label, label, "income" if label == "Lương" else "expense") for label in set(labels)
    ])
    db.execute("INSERT INTO categories VALUES ('other', 'Lương', 'expense', 'other-user', false, 0)")
    db.execute("INSERT INTO categories VALUES ('deleted', 'Lương', 'expense', 'user', true, 0)")
    try:
        with pytest.MonkeyPatch.context() as patch:
            patch.setitem(app.dependency_overrides, verify_jwt, lambda: "user")
            patch.setattr(app.state, "db_pool", CategoryPool(db, seed), raising=False)
            yield TestClient(app)  # không khởi động lifespan kết nối Postgres
    finally:
        db.close()


@pytest.mark.parametrize("note, expected", [
    ("an sang", "Ăn uống"), ("ăn sáng", "Ăn uống"),
    ("pho bo", "Ăn uống"), ("phở bò", "Ăn uống"),
    ("do xang", "Di chuyển"), ("ĐỔ XĂNG", "Di chuyển"),
    ("tra sua", "Ăn uống"), ("trà sữa", "Ăn uống"),
    ("tien nha", "Nhà ở/Thuê nhà"), ("tiền nhà", "Nhà ở/Thuê nhà"),
    ("mua thuoc", "Sức khoẻ"), ("mua thuốc", "Sức khoẻ"),
    ("cafe", "Ăn uống"), ("ca phe", "Ăn uống"), ("cà phê", "Ăn uống"),
    ("grab", "Di chuyển"), ("mua sách", "Giáo dục"),
    ("nhan luong", "Lương"), ("nhận lương", "Lương"),
])
def test_vietnamese_with_and_without_accents(client, note, expected):
    kind = "income" if expected == "Lương" else "expense"
    result = client.post("/api/v1/categorize", json={"note": note, "type": kind}).json()
    assert result["category_id"] == expected
    assert 0 < result["confidence"] <= 1
    text = f"{note} 150k"
    item, = client.post("/api/v1/parse-nl", json={"text": text}).json()["items"]
    assert (item["text"], item["amount"], item["category_id"]) == (text, 150000, expected)
    if note == "an sang":
        assert 0.4 <= item["confidence"] < 1
    if note == "tra sua":
        assert result["confidence"] >= 0.4
        assert item["confidence"] >= 0.4


@pytest.mark.parametrize("note", ["", "  \t ", "qwxzj"])
def test_no_suggestion_without_evidence(client, note):
    for body in [{"note": note}, {"note": note, "type": "expense"}]:
        response = client.post("/api/v1/categorize", json=body)
        assert response.json() == {"category_id": None, "confidence": 0.0}


@pytest.mark.parametrize("note, kind", [("nhận lương", "expense"), ("ăn sáng", "income")])
def test_type_mismatch_returns_no_suggestion(client, note, kind):
    response = client.post("/api/v1/categorize", json={"note": note, "type": kind})
    assert response.json() == {"category_id": None, "confidence": 0.0}
    item, = client.post("/api/v1/parse-nl", json={"text": f"{note} 10tr", "type": kind}).json()["items"]
    assert (item["amount"], item["category_id"], item["confidence"]) == (10000000, None, 0.0)


def test_gemini_respects_category_type(client, monkeypatch):
    async def fake_call(*args):
        return '{"items":[{"amount":50000,"category":"Lương","confidence":0.8,"text":"xyz 50k"}]}'

    monkeypatch.setattr(gemini_fallback, "call_gemini", fake_call)
    item, = client.post("/api/v1/parse-nl", json={
        "text": "xyz 50k", "type": "expense", "allow_gemini": True,
    }).json()["items"]
    assert (item["category_id"], item["confidence"]) == (None, 0.0)


def test_quick_add_smoke(client):
    check_quick_add(client)
