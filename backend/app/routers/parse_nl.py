from typing import Union

from fastapi import APIRouter, Depends, Request
from fastapi.responses import JSONResponse

from app.core.security import verify_jwt
from app.models.error_response import ErrorResponse
from app.models.parse_nl import ParseNlItem, ParseNlRequest, ParseNlResponse
from app.services.ai.gemini_fallback import (
    AI_BUSY_ERROR_CODE,
    AI_BUSY_MESSAGE,
    SOURCE_GEMINI,
    GeminiUnavailableError,
    parse_with_gemini,
    should_call_gemini,
)
from app.services.ai.nl_parser import SOURCE_RULE, needs_manual_amount, parse_quick_add, split_sentences

router = APIRouter()


@router.post("/parse-nl", response_model=ParseNlResponse)
async def parse_nl(
    body: ParseNlRequest,
    request: Request,
    user_id: str = Depends(verify_jwt),
) -> Union[ParseNlResponse, JSONResponse]:
    pool = request.app.state.db_pool
    segments = split_sentences(body.text)
    parsed = await parse_quick_add(pool, user_id, body.text, body.type)
    # Không để Gemini biến ngày hoặc số bị từ chối thành một khoản hợp lệ.
    if body.allow_gemini and should_call_gemini(parsed) and not any(
        amount is None and needs_manual_amount(segment)
        for (amount, _, _), segment in zip(parsed, segments)
    ):
        try:
            gemini_items = await parse_with_gemini(pool, user_id, body.text, body.type)
        except GeminiUnavailableError:
            error = ErrorResponse(error_code=AI_BUSY_ERROR_CODE, message=AI_BUSY_MESSAGE)
            return JSONResponse(status_code=503, content=error.model_dump())
        # Giữ kết quả rule nếu Gemini đổi số tiền đã biết hoặc tách ngày thành khoản mới.
        aligned = len(gemini_items) == len(segments)
        amounts_agree = all(
            amount is None or (aligned and amount == gemini_items[i].amount)
            for i, (amount, _, _) in enumerate(parsed)
        )
        if gemini_items and amounts_agree:
            # Không ghép theo vị trí nếu Gemini tách khác hoặc một mục đã bị loại.
            return ParseNlResponse(
                items=[
                    ParseNlItem(
                        amount=item.amount,
                        category_id=item.category_id,
                        confidence=item.confidence,
                        source=SOURCE_GEMINI,
                        text=(
                            item.text if item.text and item.text in body.text
                            else segments[i] if aligned else body.text.strip()
                        ),
                    )
                    for i, item in enumerate(gemini_items)
                ]
            )
    # parse_quick_add trả đúng 1 kết quả cho mỗi phần của split_sentences, cùng thứ tự.
    return ParseNlResponse(
        items=[
            ParseNlItem(
                amount=amount,
                category_id=category_id,
                confidence=confidence,
                source=SOURCE_RULE,
                text=segment,
            )
            for (amount, category_id, confidence), segment in zip(parsed, segments)
        ]
    )
