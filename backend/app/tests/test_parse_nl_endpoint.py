import json

import pytest
from fastapi import FastAPI
from fastapi.testclient import TestClient

from app.core.security import verify_jwt
from app.routers import parse_nl
from app.services.ai import gemini_fallback
from app.services.ai.gemini_fallback import GeminiUnavailableError
from app.services.validation_service import ValidatedItem

class FakeCategoryPool:
    def __init__(self, rows):
        self._rows = rows
        self.fetch_args = None

    async def fetch(self, query, *args):
        assert "FROM categories" in query
        self.fetch_args = args
        return self._rows


WHITELIST = [
    {"id": "sys_an_uong", "name": "Ăn uống"},
    {"id": "sys_di_chuyen", "name": "Di chuyển"},
]


def _build_test_app(pool: FakeCategoryPool) -> FastAPI:
    test_app = FastAPI()
    test_app.state.db_pool = pool
    test_app.include_router(parse_nl.router, prefix="/api/v1")
    test_app.dependency_overrides[verify_jwt] = lambda: "user-1"
    return test_app


def test_parse_nl_keeps_each_note_with_its_own_amount_and_category():
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))
    text = "ăn trưa 35k cà phê 15k; đổ xăng 50.000 đồng"
    items = client.post("/api/v1/parse-nl", json={"text": text}).json()["items"]
    assert [(i["text"], i["amount"], i["category_id"]) for i in items] == [
        ("ăn trưa 35k", 35000, "sys_an_uong"),
        ("cà phê 15k", 15000, "sys_an_uong"),
        ("đổ xăng 50.000 đồng", 50000, "sys_di_chuyen"),
    ]


def test_parse_nl_example_sentence_returns_two_items():
    pool = FakeCategoryPool(WHITELIST)
    client = TestClient(_build_test_app(pool))

    response = client.post("/api/v1/parse-nl", json={"text": "phở 50k, grab 35k"})

    assert response.status_code == 200
    items = response.json()["items"]
    assert len(items) == 2
    assert (items[0]["amount"], items[0]["category_id"], items[0]["source"]) == (
        50000,
        "sys_an_uong",
        "rule",
    )
    assert items[0]["confidence"] == pytest.approx(1.0)
    assert (items[1]["amount"], items[1]["category_id"], items[1]["source"]) == (
        35000,
        "sys_di_chuyen",
        "rule",
    )
    assert items[1]["confidence"] == pytest.approx(0.75)
    assert [item["text"] for item in items] == ["phở 50k", "grab 35k"]
    assert pool.fetch_args == ("user-1",)


def test_parse_nl_part_without_money_is_marked_with_null_amount():
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": "xin chào, phở 50k"})

    assert response.status_code == 200
    assert response.json()["items"][0] == {
        "amount": None,
        "category_id": None,
        "confidence": 0.0,
        "source": "rule",
        "text": "xin chào",
    }
    assert response.json()["items"][1]["amount"] == 50000


def test_parse_nl_empty_text_returns_no_items():
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": "   "})

    assert response.status_code == 200
    assert response.json() == {"items": []}


def test_parse_nl_requires_text():
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={})

    assert response.status_code == 422


# Câu không có chữ số nào -> parser rule-based không tìm được số tiền -> toàn bộ câu confidence 0.0
COMPLEX_SENTENCE = "tuần trước mình tặng quà sinh nhật bạn hết hai triệu"


def test_parse_nl_calls_gemini_when_whole_sentence_has_low_confidence(monkeypatch):
    async def fake_parse_with_gemini(pool, user_id, text, transaction_type=None):
        assert (user_id, text) == ("user-1", COMPLEX_SENTENCE)
        return [ValidatedItem(2000000, "sys_an_uong", 0.8)]

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fake_parse_with_gemini)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": COMPLEX_SENTENCE, "allow_gemini": True}
    )
    assert response.status_code == 200
    assert response.json() == {
        "items": [
            {
                "amount": 2000000,
                "category_id": "sys_an_uong",
                "confidence": 0.8,
                "source": "gemini",
                "text": COMPLEX_SENTENCE,
            }
        ]
    }


def test_parse_nl_does_not_call_gemini_when_rule_parser_is_confident(monkeypatch):
    async def fail_if_called(pool, user_id, text):
        raise AssertionError("không được gọi Gemini khi parser tự viết đã đủ tin cậy")

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fail_if_called)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": "phở 50k, grab 35k"})

    assert response.status_code == 200
    assert [item["source"] for item in response.json()["items"]] == ["rule", "rule"]


def test_parse_nl_returns_ai_busy_when_gemini_is_unavailable(monkeypatch):
    async def fake_parse_with_gemini(pool, user_id, text, transaction_type=None):
        raise GeminiUnavailableError("http_429")

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fake_parse_with_gemini)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": COMPLEX_SENTENCE, "allow_gemini": True})

    assert response.status_code == 503
    assert response.json() == {"error_code": "AI_BUSY", "message": "AI đang bận, vui lòng nhập tay"}


def test_parse_nl_keeps_rule_result_when_gemini_returns_no_valid_item(monkeypatch):
    async def fake_parse_with_gemini(pool, user_id, text, transaction_type=None):
        return []

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fake_parse_with_gemini)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": COMPLEX_SENTENCE, "allow_gemini": True})

    assert response.status_code == 200
    assert response.json() == {
        "items": [
            {
                "amount": None,
                "category_id": None,
                "confidence": 0.0,
                "source": "rule",
                "text": COMPLEX_SENTENCE,
            }
        ]
    }




def test_parse_nl_does_not_call_gemini_when_allow_gemini_is_false(monkeypatch):
    async def fail_if_called(pool, user_id, text):
        raise AssertionError("không được gọi Gemini khi người dùng đã tắt allow_gemini")

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fail_if_called)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post(
        "/api/v1/parse-nl", json={"text": COMPLEX_SENTENCE, "allow_gemini": False}
    )

    assert response.status_code == 200
    assert response.json() == {
        "items": [
            {
                "amount": None,
                "category_id": None,
                "confidence": 0.0,
                "source": "rule",
                "text": COMPLEX_SENTENCE,
            }
        ]
    }


def test_parse_nl_does_not_call_gemini_when_allow_gemini_is_omitted(monkeypatch):
    async def fail_if_called(pool, user_id, text):
        raise AssertionError("không được gọi Gemini khi app không gửi allow_gemini")

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fail_if_called)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": COMPLEX_SENTENCE})

    assert response.status_code == 200
    assert response.json() == {
        "items": [
            {
                "amount": None,
                "category_id": None,
                "confidence": 0.0,
                "source": "rule",
                "text": COMPLEX_SENTENCE,
            }
        ]
    }



def test_parse_nl_ambiguous_amount_is_null_and_keeps_original_text():
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post("/api/v1/parse-nl", json={"text": "ăn sáng 16/12, phở 50k"})

    assert response.status_code == 200
    items = response.json()["items"]
    assert (items[0]["amount"], items[0]["text"]) == (None, "ăn sáng 16/12")
    assert (items[1]["amount"], items[1]["text"]) == (50000, "phở 50k")



def test_parse_nl_quick_add_hint_sentence_returns_right_amounts():
    # Câu gợi ý trong ô nhập nhanh của app (có dấu): số tiền phải là 30.000, 50.000 và 12.000.000
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))

    response = client.post(
        "/api/v1/parse-nl",
        json={"text": "ăn sáng 30k, đổ xăng 50 nghìn, lương tháng này 12 triệu"},
    )

    assert response.status_code == 200
    items = response.json()["items"]
    assert [item["amount"] for item in items] == [30000, 50000, 12000000]
    assert [item["text"] for item in items] == ["ăn sáng 30k", "đổ xăng 50 nghìn", "lương tháng này 12 triệu"]


@pytest.mark.parametrize("date", ["16/12", "16/12/2026", "5/1", "5 / 1 / 2026"])
def test_parse_nl_keeps_original_text_and_excludes_dates(date):
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))
    text = f"{date} ăn trưa 45k"
    items = client.post("/api/v1/parse-nl", json={"text": f"{text}, {date}"}).json()["items"]
    assert [(i["text"], i["amount"]) for i in items] == [(text, 45000), (date, None)]
    assert items[0]["category_id"] == "sys_an_uong"


@pytest.mark.parametrize("text", [
    "-50k", "ăn - 50.000đ", "0đ", "1500000000000k", "5/1", "tiền nhà tháng 12", "1tr5000"
])
def test_invalid_amount_or_date_cannot_be_reinterpreted_by_gemini(monkeypatch, text):
    async def fake_gemini(*args, **kwargs):
        return [ValidatedItem(50000, "sys_an_uong", 0.8)]

    monkeypatch.setattr(parse_nl, "parse_with_gemini", fake_gemini)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))
    response = client.post("/api/v1/parse-nl", json={"text": text, "allow_gemini": True})
    assert response.json()["items"] == [
        {"amount": None, "category_id": None, "confidence": 0.0, "source": "rule", "text": text}
    ]


@pytest.mark.parametrize("amounts", [[16], [16, 45000], [45000, 12]])
def test_gemini_cannot_turn_day_or_month_into_a_transaction(monkeypatch, amounts):
    async def fake_call(*args):
        return json.dumps({"items": [
            {"amount": amount, "category": "Ăn uống", "confidence": 0.9, "text": "16/12 xyz 45k"}
            for amount in amounts
        ]})

    monkeypatch.setattr(gemini_fallback, "call_gemini", fake_call)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))
    response = client.post("/api/v1/parse-nl", json={"text": "16/12 xyz 45k", "allow_gemini": True})
    item, = response.json()["items"]
    assert (item["amount"], item["text"]) == (45000, "16/12 xyz 45k")


def test_gemini_can_still_handle_quantity_with_amount_in_words(monkeypatch):
    async def fake_call(*args):
        return '{"items":[{"amount":30000,"category":"Ăn uống","confidence":0.9,"text":"2 ly hết ba chục"}]}'

    monkeypatch.setattr(gemini_fallback, "call_gemini", fake_call)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))
    response = client.post("/api/v1/parse-nl", json={"text": "2 ly hết ba chục", "allow_gemini": True})
    item, = response.json()["items"]
    assert (item["amount"], item["source"]) == (30000, "gemini")


@pytest.mark.parametrize(
    "text, snippets, expected",
    [
        ("một ly, hai tô", ["hai tô"], ["hai tô"]),
        ("một ly hai tô", ["một ly", "hai tô"], ["một ly", "hai tô"]),
        ("một ly, hai tô", ["bịa", None], ["một ly", "hai tô"]),
        ("một ly, hai tô", [None], ["một ly, hai tô"]),
    ],
)
def test_gemini_uses_only_original_text_even_if_item_counts_differ(monkeypatch, text, snippets, expected):
    async def fake_call(*args):
        return json.dumps({"items": [
            {"amount": 50000, "category": "Ăn uống", "confidence": 0.8, "text": snippet}
            for snippet in snippets
        ]})

    monkeypatch.setattr(gemini_fallback, "call_gemini", fake_call)
    client = TestClient(_build_test_app(FakeCategoryPool(WHITELIST)))
    response = client.post("/api/v1/parse-nl", json={"text": text, "allow_gemini": True})
    assert [(i["source"], i["text"]) for i in response.json()["items"]] == [
        ("gemini", snippet) for snippet in expected
    ]
