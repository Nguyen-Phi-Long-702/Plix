from typing import List, Literal, Optional

from pydantic import BaseModel


class ParseNlRequest(BaseModel):
    text: str
    type: Optional[Literal["expense", "income"]] = None
    # true = người dùng đang bật "Cho phép dùng Gemini dự phòng" trong Cài đặt Android.
    # Thiếu trường này (app cũ) = false: không được gọi Gemini.
    allow_gemini: bool = False


class ParseNlItem(BaseModel):
    amount: Optional[int] = None
    category_id: Optional[str] = None
    # Điểm tin cậy của việc chọn category, KHÔNG phải độ chắc chắn của số tiền.
    confidence: float
    source: str
    # Đoạn câu gốc để app đối chiếu, dùng cho cả rule và Gemini.
    text: Optional[str] = None


class ParseNlResponse(BaseModel):
    items: List[ParseNlItem]
