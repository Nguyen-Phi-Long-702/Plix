from typing import Optional, Tuple

import asyncpg

from app.services.ai.model_store import load_model_params
from app.services.ai.train_seed_model import SEED_USER_ID

MIN_TRAINING_SAMPLES_FOR_OWN_MODEL = 10


class NoModelAvailableError(Exception):
    pass


async def classify_note(
    pool: asyncpg.Pool,
    user_id: str,
    note: str,
    transaction_type: Optional[str] = None,
    *,
    require_match: bool = False,
) -> Tuple[Optional[str], float]:
    if not note.strip():
        return None, 0.0
    model_params = await load_model_params(pool, user_id)
    if (
        model_params is None
        or model_params.training_sample_count < MIN_TRAINING_SAMPLES_FOR_OWN_MODEL
    ):
        model_params = await load_model_params(pool, SEED_USER_ID)
    if model_params is None:
        raise NoModelAvailableError(user_id)

    # API không gợi ý chỉ dựa trên tần suất danh mục nếu không nhận ra từ nào.
    if require_match and not model_params.vectorizer.transform(note):
        return None, 0.0
    predicted_category_name, confidence = model_params.classifier.predict(note)

    query = """
        SELECT id FROM categories
        WHERE is_deleted = false
          AND (user_id IS NULL OR user_id = $1)
          AND name = $2
    """
    args = [user_id, predicted_category_name]
    if transaction_type is not None:
        query += " AND type = $3"
        args.append(transaction_type)
    row = await pool.fetchrow(query + " ORDER BY user_id NULLS FIRST LIMIT 1", *args)
    if row is None and transaction_type is not None:
        return None, 0.0
    category_id = row["id"] if row is not None else None
    return category_id, confidence
