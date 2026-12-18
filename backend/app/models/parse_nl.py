from typing import List, Optional

from pydantic import BaseModel


class ParseNlRequest(BaseModel):
    text: str
    # true = người dùng đang bật "Cho phép dùng Gemini dự phòng" trong Cài đặt Android.
    # Thiếu trường này (app cũ) = false: không được gọi Gemini.
    allow_gemini: bool = False


class ParseNlItem(BaseModel):
    amount: Optional[int] = None
    category_id: Optional[str] = None
    # Điểm tin cậy của việc chọn category, KHÔNG phải độ chắc chắn của số tiền.
    confidence: float
    source: str
    # Đoạn câu gốc (đã tách) của khoản này, để app hiển thị đối chiếu. Chỉ có khi source = "rule";
    # Gemini không trả đoạn gốc nên là null.
    text: Optional[str] = None


class ParseNlResponse(BaseModel):
    items: List[ParseNlItem]