from contextlib import asynccontextmanager

import asyncpg
from fastapi import Depends, FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.core.config import DATABASE_URL
from app.core.middleware import MaxBodySizeMiddleware
from app.core.security import verify_jwt
from app.models.error_response import ErrorResponse
from app.routers import anomaly, categories, categorize, correction, export, forecast, health, parse_nl, retrain, sync


API_PREFIX = "/api/v1"

_ERROR_CODE_BY_STATUS = {
    400: "BAD_REQUEST",
    401: "UNAUTHORIZED",
    403: "FORBIDDEN",
    404: "NOT_FOUND",
    405: "METHOD_NOT_ALLOWED",
    409: "CONFLICT",
    413: "PAYLOAD_TOO_LARGE",
    429: "TOO_MANY_REQUESTS",
    422: "VALIDATION_ERROR",
    500: "INTERNAL_ERROR",
}


@asynccontextmanager
async def lifespan(app: FastAPI):
    app.state.db_pool = await asyncpg.create_pool(
        dsn=DATABASE_URL, ssl="require", min_size=1, max_size=3
    )
    yield
    await app.state.db_pool.close()


app = FastAPI(title="Plix API", lifespan=lifespan)
app.add_middleware(MaxBodySizeMiddleware)

@app.exception_handler(StarletteHTTPException)
async def http_exception_handler(request: Request, exc: StarletteHTTPException):
    error_code = _ERROR_CODE_BY_STATUS.get(exc.status_code, "HTTP_ERROR")
    body = ErrorResponse(error_code=error_code, message=str(exc.detail))
    return JSONResponse(status_code=exc.status_code, content=body.model_dump())

@app.exception_handler(RequestValidationError)
async def validation_exception_handler(request: Request, exc: RequestValidationError):
    missing = any(error.get("type") == "missing" for error in exc.errors())
    message = "Thiếu thông tin bắt buộc." if missing else "Dữ liệu không hợp lệ."
    body = ErrorResponse(error_code="VALIDATION_ERROR", message=message)
    return JSONResponse(status_code=422, content=body.model_dump())

app.include_router(anomaly.router, prefix=API_PREFIX)
app.include_router(categories.router, prefix=API_PREFIX)
app.include_router(categorize.router, prefix=API_PREFIX)
app.include_router(correction.router, prefix=API_PREFIX)
app.include_router(export.router, prefix=API_PREFIX)
app.include_router(forecast.router, prefix=API_PREFIX)
app.include_router(health.router, prefix=API_PREFIX)
app.include_router(parse_nl.router, prefix=API_PREFIX)
app.include_router(retrain.router, prefix=API_PREFIX)
app.include_router(sync.router, prefix=API_PREFIX)

@app.get(f"{API_PREFIX}/whoami")
def whoami(user_id: str = Depends(verify_jwt)):
    return {"user_id": user_id}
