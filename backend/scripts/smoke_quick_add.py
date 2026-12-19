"""Kiểm tra Render với tài khoản QA dùng mô hình seed. Không ghi dữ liệu."""
import os
import sys
from getpass import getpass

import httpx


def check_quick_add(client: httpx.Client) -> None:
    categories = client.get("/api/v1/categories")
    categories.raise_for_status()
    names = {row["id"]: row["name"] for row in categories.json()}

    def post(path, body, status=200):
        response = client.post(f"/api/v1/{path}", json=body)
        if response.status_code != status:
            raise AssertionError(f"{path} trả HTTP {response.status_code}, cần {status}")
        return response.json()

    for text, expected in [
        ("an sang 30k, grab 35k", [(30000, "Ăn uống"), (35000, "Di chuyển")]),
        ("ăn sáng 30k, grab 35k", [(30000, "Ăn uống"), (35000, "Di chuyển")]),
        ("cafe 45k, mua sách 120k, nhận lương 10tr",
         [(45000, "Ăn uống"), (120000, "Giáo dục"), (10000000, "Lương")]),
        ("16/12 ăn trưa 45k", [(45000, "Ăn uống")]),
        ("-50k", [(None, None)]),
        ("0đ", [(None, None)]),
        ("1500000000000k", [(None, None)]),
    ]:
        items = post("parse-nl", {"text": text})["items"]
        if [i.get("text") for i in items] != text.split(", "):
            raise AssertionError(f"Sai đoạn gốc cho {text!r}")
        if [(i["amount"], names.get(i["category_id"])) for i in items] != expected:
            raise AssertionError(f"Sai tiền hoặc danh mục cho {text!r}")
        print("PASS parse-nl", text, expected)

    for note, expected in [
        ("pho bo", "Ăn uống"), ("do xang", "Di chuyển"), ("tra sua", "Ăn uống"),
        ("tien nha", "Nhà ở/Thuê nhà"), ("nhan luong", None), ("", None),
    ]:
        result = post("categorize", {"note": note, "type": "expense"})
        if expected is None:
            if result["category_id"] is not None or result["confidence"] != 0:
                raise AssertionError(f"Gợi ý không phù hợp cho {note!r}")
        elif names.get(result["category_id"]) != expected:
            raise AssertionError(f"Sai danh mục cho {note!r}")
        print("PASS categorize", repr(note), expected)

    error = post("parse-nl", {"wrong_field": 123}, 422)
    if error != {"error_code": "VALIDATION_ERROR", "message": "Thiếu thông tin bắt buộc."}:
        raise AssertionError("Sai định dạng lỗi 422")
    print("PASS 422", error["message"])


if __name__ == "__main__":
    token = os.getenv("PLIX_TEST_JWT")
    if not token and sys.stdin.isatty():
        token = getpass("JWT tài khoản QA (nhập ẩn): ").strip()
    if not token:
        sys.exit("Cần PLIX_TEST_JWT hoặc chạy từ terminal để nhập JWT ẩn.")
    try:
        with httpx.Client(
            base_url="https://plix-7jfp.onrender.com",
            headers={"Authorization": f"Bearer {token}"},
            timeout=90,
        ) as client:
            check_quick_add(client)
    except httpx.HTTPStatusError as error:
        sys.exit(f"Không đọc được danh mục, HTTP {error.response.status_code}.")
    except (httpx.HTTPError, ValueError, KeyError) as error:
        sys.exit(f"Không kiểm tra được API ({type(error).__name__}).")
    except AssertionError as error:
        sys.exit(f"FAIL {error}")
