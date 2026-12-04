# Sơ đồ kiến trúc hệ thống — Plix

**Người thực hiện:** Nguyễn Phi Long
**Nguồn đối chiếu:** mã nguồn trong `android/` và `backend/`.

```mermaid
flowchart TB
    subgraph APP["Ứng dụng Android (Java, MVVM, offline-first)"]
        VIEW["View<br/>Fragment + XML layout<br/>Navigation Component, thanh điều hướng dưới 4 tab"]
        VM["ViewModel (24 lớp)<br/>LiveData + UiState"]
        UC["UseCase (domain)<br/>nghiệp vụ: giao dịch, danh mục, ngân sách,<br/>mục tiêu, thống kê, đăng xuất,<br/>nhắc nhở, trích số tiền từ hoá đơn"]
        REPO["Repository (interface + Impl)<br/>Transaction, Category, Budget,<br/>Goal, Ai, Sync, Logout, Receipt"]
        LOCAL[("Room - AppDatabase<br/>5 DAO, 5 bảng<br/>nguồn dữ liệu chính khi chạy")]
        REMOTE["Retrofit ApiService<br/>Sync, Ai, Health"]
        AUTH["AuthManager<br/>+ EncryptedTokenStore<br/>AuthInterceptor, AuthAuthenticator"]
        WORK["WorkManager<br/>SyncWorker (15 phút + debounce 3 giây)<br/>SyncPusher, SyncPuller<br/>RecurringTransactionWorker (15 phút)"]
        OCR["Quét hoá đơn (chạy trên thiết bị, ảnh không rời thiết bị)<br/>ReceiptOcrEngine → MlKitReceiptOcrEngine<br/>ML Kit Text Recognition, mô hình qua Google Play services<br/>ReceiptImageStore: ảnh tạm ở cacheDir/receipts, xoá sau khi dùng"]
        REMIND["Nhắc nhở (thông báo cục bộ, không gọi mạng)<br/>ReminderScheduler → ReminderSchedulerImpl (WorkManager)<br/>DailyReminderWorker, DueReminderWorker<br/>ReminderPreferences (cấu hình theo user_id), NotificationHelper"]
        FGS["ForegroundSyncObserver<br/>ProcessLifecycleOwner, cách nhau tối thiểu 60 giây"]
        CLEAN["UserSessionCleaner (tập đăng ký qua SessionCleanerModule)<br/>UserSessionCleaners.clearAll khi đăng xuất"]
        CORE["Core: Hilt (DataModule), AppExecutors,<br/>NetworkObserver, Result, ErrorMapper,<br/>GlobalExceptionHandler"]

        VIEW -->|"observe, gọi hàm"| VM
        VM --> UC
        VM --> REPO
        UC --> REPO
        VM --> AUTH
        REPO --> LOCAL
        REPO --> REMOTE
        REPO -.->|"requestSync"| WORK
        WORK --> LOCAL
        WORK --> REMOTE
        REPO -->|"đọc chữ hoá đơn"| OCR
        VM -->|"lưu cấu hình, xếp lịch"| REMIND
        REMIND -->|"đọc giao dịch định kỳ, mục tiêu"| LOCAL
        FGS -->|"requestSync"| REPO
        REPO -->|"đăng xuất"| CLEAN
        CLEAN -.->|"ReminderPreferences.clearForUser<br/>huỷ lịch nhắc"| REMIND
    end

    subgraph BE["Backend FastAPI (Render free)"]
        MW["MaxBodySizeMiddleware<br/>giới hạn 1 MB"]
        JWT["verify_jwt (mọi route trừ /health)<br/>ES256, lấy user_id từ claim sub"]
        ROUTERS["Routers (/api/v1)<br/>/sync/{table}/push, pull<br/>/categorize, /correction, /retrain<br/>/anomaly, /forecast, /parse-nl<br/>/categories (GET), /whoami, /health"]
        SERVICES["Services<br/>sync_service, category_service, validation_service<br/>services/ai: tfidf, naive_bayes, categorize_service,<br/>correction_service, retrain_service, model_store,<br/>anomaly_stats, forecast, nl_parser, gemini_fallback"]
        POOL["asyncpg connection pool"]

        MW --> JWT
        JWT --> ROUTERS
        ROUTERS --> SERVICES
        SERVICES --> POOL
    end

    subgraph SB["Supabase (free tier)"]
        SBAUTH["Auth<br/>tài khoản, mật khẩu băm, JWT"]
        PG[("Postgres<br/>5 bảng đồng bộ: transactions, categories,<br/>budgets, goals, corrections<br/>ai_model_params<br/>anomaly_stats (chưa dùng ở MVP)")]
    end

    GEMINI["Gemini API<br/>(nhánh dự phòng của /parse-nl)"]

    AUTH -->|"HTTPS REST: auth/v1/signup, token"| SBAUTH
    REMOTE ==>|"HTTPS + JWT Bearer<br/>/api/v1/..."| MW
    JWT -.->|"lấy khoá công khai JWKS"| SBAUTH
    POOL --> PG
    SERVICES -.->|"httpx"| GEMINI
```

## Chú giải

- **MVVM trong ứng dụng:** View chỉ hiển thị và bắt sự kiện; ViewModel giữ trạng thái màn hình; UseCase chứa nghiệp vụ (không dùng `Context`, `View`, `LiveData`); Repository quyết định đọc/ghi Room hay gọi Retrofit. Tầng `presentation` và `domain` không gọi trực tiếp DAO hay ApiService.
- **Ghi dữ liệu (offline-first):** mọi thay đổi ghi vào Room trước với `sync_status = pending`; `SyncWorker` đẩy lên máy chủ sau.
- **Đồng bộ:** `SyncWorker` đẩy lần lượt 5 bảng theo thứ tự `categories → transactions → budgets → goals → corrections` (mỗi lô 50 bản ghi), rồi kéo về theo cùng thứ tự (mỗi lô tối đa 500 bản ghi).
- **Xác thực:** ứng dụng đăng nhập qua Supabase Auth (REST) để nhận JWT; mọi request tới backend gắn JWT; backend xác minh chữ ký bằng khoá công khai JWKS của Supabase và lấy `user_id` từ claim `sub`, không tin `user_id` do client gửi.
- **AI:** chạy ở backend (phân loại, sửa gợi ý, huấn luyện lại, bất thường, dự báo, phân tích câu nhập nhanh). Gemini chỉ là nhánh dự phòng của `/parse-nl`.
- **Quét hoá đơn (AI-08, SEC-10):** ML Kit Text Recognition chạy ngay trên thiết bị (không phải mô hình của backend); mô hình đọc chữ do Google Play services tải về máy. Ảnh chụp chỉ nằm ở `cacheDir/receipts` (`ReceiptImageStore`), bị xoá khi đọc xong, khi huỷ chụp và khi `ReceiptScanViewModel` bị huỷ; tệp còn sót được dọn mỗi lần ứng dụng khởi động (`PlixApplication.onCreate`). Ảnh hoá đơn không rời thiết bị: chỉ tên cửa hàng được điền vào ghi chú và, khi có mạng, đi qua `/categorize` như một ghi chú bình thường.
- **Nhắc nhở (FIN-10 đến FIN-13):** `DailyReminderWorker` và `DueReminderWorker` là Worker của WorkManager, mỗi lượt tự xếp lượt kế tiếp; `DailyReminderWorker` chỉ phát thông báo, `DueReminderWorker` đọc Room (giao dịch định kỳ, mục tiêu) rồi phát thông báo cục bộ qua `NotificationHelper`; không Worker nào gọi mạng. Không dùng báo thức chính xác nên giờ nhắc có thể trễ vài phút.
- **Đồng bộ khi về foreground (SYNC-11):** `ForegroundSyncObserver` gắn vào `ProcessLifecycleOwner` trong `PlixApplication`; khi app quay lại foreground và đã đăng nhập thì gọi `SyncRepository.requestSync()`, cách lần gọi trước ít nhất 60 giây.
- **Dọn cấu hình khi đăng xuất (NF-11):** `LogoutRepositoryImpl.clearLocalSession` gọi `UserSessionCleaners.clearAll` trên tập `UserSessionCleaner` khai báo ở `SessionCleanerModule`; mỗi tính năng tự đăng ký bộ dọn của mình bằng `@IntoSet` (ví dụ `ReminderPreferences` trong `ReminderModule`: xoá cấu hình nhắc nhở và huỷ lịch).
- **Cơ sở dữ liệu cloud:** chỉ backend truy cập Postgres (qua `asyncpg`); ứng dụng Android chỉ gọi Supabase cho phần Auth.