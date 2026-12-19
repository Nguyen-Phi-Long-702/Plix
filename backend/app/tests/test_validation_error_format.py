import pytest
from fastapi.testclient import TestClient

from app.core.security import verify_jwt
from app.main import app


@pytest.fixture
def client(monkeypatch):
    monkeypatch.setitem(app.dependency_overrides, verify_jwt, lambda: "user-1")
    # Không chạy lifespan tạo kết nối DB.
    return TestClient(app)


def test_missing_field_returns_shared_error_response_format(client):
    response = client.post("/api/v1/parse-nl", json={"wrong_field": 123})

    assert response.status_code == 422
    data = response.json()
    assert set(data.keys()) == {"error_code", "message"}
    assert data["error_code"] == "VALIDATION_ERROR"
    assert "thiếu" in data["message"].lower()
    assert not any(s in data["message"] for s in ("wrong_field", "123", "input", "loc", "{", "["))


@pytest.mark.parametrize("body", ['{"text":{"private":"xyz"}}', '{"text":"xyz"'])
def test_invalid_body_does_not_echo_input_or_parser_details(client, body):
    response = client.post("/api/v1/parse-nl", content=body, headers={"Content-Type": "application/json"})
    assert response.status_code == 422
    data = response.json()
    assert data["error_code"] == "VALIDATION_ERROR"
    assert "không hợp lệ" in data["message"]
    assert not any(s in data["message"] for s in ("private", "xyz", "input", "loc", "{", "["))


def test_invalid_query_does_not_echo_input(client):
    response = client.get("/api/v1/forecast", params={"month": "private"})
    assert response.status_code == 422
    assert "private" not in response.text
