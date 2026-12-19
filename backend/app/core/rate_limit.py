import time
from contextlib import contextmanager
from math import ceil
from typing import Iterator

import asyncpg

from app.core.config import EXPORT_COOLDOWN_SECONDS, RETRAIN_COOLDOWN_SECONDS

class RetrainRateLimitedError(Exception):
    def __init__(self, retry_after_seconds: int):
        self.retry_after_seconds = retry_after_seconds
        super().__init__(
            f"Còn phải đợi {retry_after_seconds} giây trước khi được huấn luyện lại"
        )

async def check_retrain_cooldown(pool: asyncpg.Pool, user_id: str) -> None:
    row = await pool.fetchrow(
        """
        SELECT EXTRACT(EPOCH FROM (now() - trained_at))::int AS elapsed_seconds
        FROM ai_model_params
        WHERE user_id = $1
        """,
        user_id,
    )
    if row is None:
        return

    elapsed_seconds = row["elapsed_seconds"]
    if elapsed_seconds < RETRAIN_COOLDOWN_SECONDS:
        raise RetrainRateLimitedError(RETRAIN_COOLDOWN_SECONDS - elapsed_seconds)


class ExportRateLimitedError(Exception):
    def __init__(self, retry_after_seconds: int):
        self.retry_after_seconds = retry_after_seconds
        super().__init__(
            f"Còn phải đợi {retry_after_seconds} giây trước khi được xuất dữ liệu lại"
        )

# Giới hạn tạm thời trong từng tiến trình. Các worker không chia sẻ bộ nhớ,
# thời gian chờ mất khi tiến trình khởi động lại.
_last_export_at: dict[str, float] = {}


def check_export_cooldown(user_id: str) -> float:
    now = time.monotonic()
    last_export_at = _last_export_at.get(user_id)
    if last_export_at is not None:
        elapsed_seconds = now - last_export_at
        if elapsed_seconds < EXPORT_COOLDOWN_SECONDS:
            raise ExportRateLimitedError(ceil(EXPORT_COOLDOWN_SECONDS - elapsed_seconds))
    _last_export_at[user_id] = now
    return now


@contextmanager
def export_cooldown(user_id: str) -> Iterator[None]:
    """Giữ lượt trước khi truy vấn, trả lại nếu xuất lỗi hoặc bị hủy."""
    started_at = check_export_cooldown(user_id)
    try:
        yield
    except BaseException:
        # Truy vấn chậm có thể kết thúc sau khi người dùng đã bắt đầu lượt mới.
        if _last_export_at.get(user_id) == started_at:
            del _last_export_at[user_id]
        raise
