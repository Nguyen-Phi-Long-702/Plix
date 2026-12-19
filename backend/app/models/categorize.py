from typing import Literal, Optional
from pydantic import BaseModel


class CategorizeRequest(BaseModel):
    note: str
    type: Optional[Literal["expense", "income"]] = None


class CategorizeResponse(BaseModel):
    category_id: Optional[str] = None
    confidence: float
