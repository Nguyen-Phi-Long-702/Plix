# Sơ đồ trình tự (Sequence Diagram)

Tài liệu mô tả các luồng chính của Plix theo đúng code hiện tại: Android Java (MVVM) và Backend FastAPI. Sơ đồ viết bằng Mermaid, GitHub tự hiển thị.

Quy ước chung: Fragment gọi ViewModel, ViewModel gọi UseCase, UseCase gọi Repository, Repository đọc ghi Room hoặc gọi API. Mũi tên liền là lời gọi, mũi tên đứt là kết quả trả về.

## 1. Đăng nhập

### 1.1 Đăng nhập bằng Supabase Auth

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant LF as LoginFragment
    participant VM as AuthViewModel
    participant AM as AuthManager
    participant SA as Supabase Auth
    participant TS as EncryptedTokenStore
    participant SR as SyncRepository

    U->>LF: Nhập email, mật khẩu, bấm Đăng nhập
    LF->>VM: login(email, password)
    VM-->>LF: UiState.Loading (khoá nút, hiện vòng xoay)
    VM->>AM: login(email, password, callback)
    AM->>SA: POST auth/v1/token?grant_type=password
    alt Đăng nhập thành công
        SA-->>AM: 200 access_token + refresh_token
        AM->>AM: saveSession: giữ token trong bộ nhớ
        AM->>TS: saveTokens(access, refresh)
        AM-->>VM: onSuccess
        VM->>SR: requestSync()
        Note right of SR: Lên lịch SyncWorker để kéo dữ liệu tài khoản về (xem mục 2.2)
        VM-->>LF: UiState.Success
        LF->>LF: Điều hướng sang mainGraph (màn Home)
    else Sai thông tin hoặc lỗi máy chủ
        SA-->>AM: Mã lỗi HTTP
        AM->>AM: ErrorMapper.mapAuthHttpCode
        AM-->>VM: onError(message)
        VM-->>LF: UiState.Error (hiện textError)
    else Mất mạng
        AM->>AM: ErrorMapper.mapThrowable
        AM-->>VM: onError(message)
        VM-->>LF: UiState.Error (hiện textError)
    end
```

Nguồn code: `LoginFragment`, `AuthViewModel`, `AuthManager`, `EncryptedTokenStore`, `ErrorMapper`, `SyncRepository`.

### 1.2 Dùng JWT khi gọi backend và tự làm mới token

```mermaid
sequenceDiagram
    autonumber
    participant C as OkHttp (AuthInterceptor, AuthAuthenticator)
    participant BE as Backend FastAPI
    participant AM as AuthManager
    participant SA as Supabase Auth
    participant MA as MainActivity

    C->>BE: Request kèm Authorization: Bearer access_token
    BE->>BE: verify_jwt: kiểm tra chữ ký ES256 bằng khoá công khai JWKS, audience authenticated, hạn dùng
    alt Token hợp lệ
        BE-->>C: 2xx (user_id lấy từ claim sub)
    else Token hết hạn hoặc không hợp lệ
        BE-->>C: 401
        C->>AM: refreshSync() (chỉ retry 1 lần)
        AM->>SA: POST auth/v1/token?grant_type=refresh_token
        alt Làm mới thành công
            SA-->>AM: 200 token mới
            AM->>AM: saveSession (lưu token mới)
            C->>BE: Gửi lại request với token mới
        else Làm mới thất bại
            AM->>AM: notifySessionExpired()
            AM-->>MA: sessionExpired
            MA->>MA: Điều hướng về authGraph (màn Đăng nhập)
        end
    end
    Note over C,MA: Nếu request gửi lại vẫn bị 401 thì cũng gọi notifySessionExpired()
```

Nguồn code: `AuthInterceptor`, `AuthAuthenticator`, `AuthManager`, `MainActivity`, `backend/app/core/security.py` (`verify_jwt`).

## 2. Thêm giao dịch và đồng bộ

### 2.1 Thêm giao dịch (lưu cục bộ trước)

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant AF as AddEditTransactionFragment
    participant VM as AddEditTransactionViewModel
    participant UC as AddTransactionUseCase
    participant TR as TransactionRepositoryImpl
    participant DB as Room (TransactionDao)
    participant SS as SyncScheduler (WorkManager)
    participant BT as CheckBudgetThresholdUseCase

    U->>AF: Nhập số tiền, danh mục, ngày, ghi chú, bấm Lưu
    AF->>VM: save()
    VM->>VM: Tạo TransactionEntity (id = UUID, userId lấy từ JWT, syncStatus = pending, updatedAt = now)
    VM-->>AF: saveState = Loading
    VM->>UC: execute(entity, callback)
    UC->>UC: FormValidator.validateTransaction(amount, note, occurredAt)
    alt Dữ liệu không hợp lệ
        UC-->>VM: Result.Error
        VM-->>AF: saveState = Error (hiện thông báo lỗi)
    else Dữ liệu hợp lệ
        UC->>TR: insert(entity, callback)
        TR->>DB: transactionDao.insert(entity) (luồng diskIO)
        TR->>SS: requestSync()
        Note right of SS: Work duy nhất (REPLACE), trễ 3 giây, cần có mạng
        TR-->>UC: Result.Success
        UC-->>VM: Result.Success
        VM-->>AF: saveState = Success
        AF-->>U: Snackbar "Đã lưu giao dịch"
        UC->>BT: checkAfterAdd(entity) (chỉ với giao dịch chi tiêu)
        Note right of BT: Kiểm tra ngưỡng ngân sách, thông báo cục bộ nếu vượt ngưỡng
    end
    Note over DB,SS: Giao dịch đã nằm trong Room với trạng thái pending nên hiện ngay trong danh sách, kể cả khi đang offline. Phần đồng bộ lên máy chủ xem mục 2.2
```

Nguồn code: `AddEditTransactionFragment`, `AddEditTransactionViewModel`, `AddTransactionUseCase`, `FormValidator`, `TransactionRepositoryImpl`, `SyncScheduler`, `CheckBudgetThresholdUseCase`. Bước kiểm tra chi tiêu bất thường (AI) sau khi lưu không thuộc luồng này nên không vẽ.

### 2.2 Đồng bộ lên máy chủ (đẩy rồi kéo)

```mermaid
sequenceDiagram
    autonumber
    participant SS as SyncScheduler (WorkManager)
    participant SW as SyncWorker
    participant DB as Room
    participant BE as Backend FastAPI (/api/v1/sync)
    participant PG as Postgres (Supabase)

    SS->>SW: doWork() sau 3 giây khi có mạng (hoặc định kỳ mỗi 15 phút)
    SW->>SW: syncLock.lock(), lấy userId từ token
    opt Lần gọi /health gần nhất đã quá 10 phút
        SW->>BE: GET /api/v1/health (warm-up)
    end
    Note over SW,PG: Bước 1 - ĐẨY cả 5 bảng theo thứ tự: categories, transactions, budgets, goals, corrections
    loop Mỗi bảng
        SW->>DB: getPendingSync(userId)
        loop Mỗi lô tối đa 50 bản ghi pending
            SW->>BE: POST /api/v1/sync/{bảng}/push {records}
            BE->>BE: verify_jwt, user_id lấy từ JWT
            loop Mỗi bản ghi trong lô
                BE->>PG: INSERT ... ON CONFLICT (id) DO UPDATE ... WHERE cùng user_id AND updated_at cũ < updated_at mới
            end
            BE-->>SW: 200 {upserted_ids, rejected}
            SW->>DB: markSynced(id, updatedAt) cho các id trong upserted_ids (chỉ khi updated_at chưa đổi)
        end
    end
    Note over SW,PG: Bước 2 - KÉO cả 5 bảng theo cùng thứ tự
    loop Mỗi bảng
        loop Đến khi has_more = false
            SW->>BE: GET /api/v1/sync/{bảng}/pull?since=con_trỏ&limit=500
            BE->>PG: SELECT ... WHERE user_id AND updated_at >= since ORDER BY updated_at, id LIMIT 500
            BE-->>SW: 200 {records, has_more}
            SW->>DB: Trong 1 transaction Room: thêm bản ghi mới, ghi đè nếu updated_at lớn hơn, lưu con trỏ = max(updated_at)
        end
    end
    SW->>SW: checkBudgetThresholdAfterPull và deletedCategoryNotice.checkAfterPull
    alt Đồng bộ xong
        SW->>SW: clearLastError(), Result.success()
    else Máy chủ trả 5xx, 429 hoặc 408, hoặc mất mạng
        SW->>SW: Lưu lastError, Result.retry() (WorkManager thử lại sau)
    else Máy chủ trả mã lỗi HTTP khác hoặc lỗi không xác định
        SW->>SW: Lưu lastError, Result.failure()
    end
```

Nguồn code: `SyncScheduler`, `SyncWorker`, `SyncPusher`, `SyncPuller`, `SyncTables`, `backend/app/routers/sync.py`, `backend/app/services/sync_service.py`.

## 3. Phân loại, sửa gợi ý và huấn luyện lại

### 3.1 Gợi ý danh mục khi gõ ghi chú

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant AF as AddEditTransactionFragment
    participant VM as AddEditTransactionViewModel
    participant AR as AiRepositoryImpl
    participant BE as Backend FastAPI (/api/v1/categorize)
    participant PG as Postgres (Supabase)
    participant DB as Room (CategoryDao)

    U->>AF: Gõ ghi chú giao dịch
    AF->>VM: setNote(note)
    VM->>VM: scheduleCategorize: huỷ lượt chờ và request cũ
    alt Ghi chú rỗng
        VM-->>AF: UiState.Empty (ẩn thẻ gợi ý)
    else Đang mất mạng
        VM-->>AF: UiState.Empty (ẩn thẻ gợi ý, không gọi AI)
    else Có ghi chú và có mạng
        VM->>VM: Chờ 500 ms không gõ thêm (debounce)
        VM-->>AF: UiState.Loading
        VM->>AR: categorize(note)
        AR->>BE: POST /api/v1/categorize {note}
        BE->>BE: verify_jwt, user_id lấy từ JWT
        BE->>PG: load_model_params(user_id)
        opt Chưa có model riêng hoặc training_sample_count nhỏ hơn 10
            BE->>PG: load_model_params(seed) để dùng model seed
        end
        BE->>BE: NaiveBayesClassifier.predict(note) trả về tên danh mục và confidence
        BE->>PG: SELECT id FROM categories WHERE chưa xoá AND (hệ thống hoặc của user) AND name khớp
        alt Gọi thành công
            BE-->>AR: 200 {category_id, confidence}
            AR->>DB: categoryDao.getById(category_id)
            AR-->>VM: Result.Success(CategorySuggestion)
        else Lỗi máy chủ hoặc mất mạng
            BE-->>AR: Mã lỗi HTTP hoặc IOException
            AR-->>VM: Result.Error
        end
        alt Ghi chú đã đổi trong lúc chờ phản hồi
            VM->>VM: Bỏ kết quả cũ
        else Kết quả là lỗi
            VM-->>AF: UiState.Error "Không lấy được gợi ý, nhập tay"
        else confidence nhỏ hơn 0.4
            VM-->>AF: Success: nhãn "Độ tin cậy thấp" kèm phần trăm, không tự điền danh mục
        else confidence từ 0.4 trở lên
            VM-->>AF: Success: thẻ "Tên danh mục" kèm phần trăm
        end
    end
    opt Thẻ gợi ý có độ tin cậy đủ
        U->>AF: Bấm thẻ gợi ý
        AF->>VM: applySuggestedCategory() (điền danh mục nếu cùng loại thu/chi)
    end
```

Nguồn code: `AddEditTransactionViewModel` (`setNote`, `scheduleCategorize`, `requestCategorize`), `AiRepositoryImpl.categorize`, `backend/app/routers/categorize.py`, `backend/app/services/ai/categorize_service.py`.

### 3.2 Sửa gợi ý (correction)

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant AF as AddEditTransactionFragment
    participant VM as AddEditTransactionViewModel
    participant AR as AiRepositoryImpl
    participant BE as Backend FastAPI (/api/v1/correction)
    participant PG as Postgres (Supabase)

    U->>AF: Chọn danh mục khác với gợi ý của AI, bấm Lưu
    AF->>VM: save()
    VM->>VM: Chụp lại suggestedCategoryId (danh mục AI gợi ý) trước khi lưu
    VM->>VM: Lưu giao dịch vào Room (thêm mới như mục 2.1, hoặc cập nhật nếu đang sửa)
    Note over VM: Chỉ khi lưu cục bộ thành công mới chạy tiếp
    VM->>VM: reportCorrectionIfNeeded(transactionId, predicted, corrected)
    alt Không có gợi ý AI hoặc danh mục cuối trùng gợi ý
        VM->>VM: Không gửi correction
    else Danh mục cuối khác gợi ý
        VM->>AR: submitCorrection(transactionId, predicted, corrected)
        AR->>BE: POST /api/v1/correction {transaction_id, predicted_category_id, corrected_category_id}
        BE->>BE: verify_jwt, user_id lấy từ JWT
        BE->>PG: SELECT user_id FROM transactions WHERE id AND is_deleted = false
        alt Giao dịch đã có trên Postgres và thuộc về user
            BE->>PG: INSERT INTO corrections
            BE-->>AR: 201 {id}
            AR->>AR: Tăng số correction mới (SharedPreferences) cho huy hiệu ở Cài đặt
        else Giao dịch chưa có trên Postgres hoặc không thuộc user
            BE-->>AR: 403
            AR->>AR: ErrorMapper.mapHttpCode(403)
        end
        AR-->>VM: Result
        Note over VM: ViewModel bỏ qua kết quả (best-effort), không ảnh hưởng giao dịch đã lưu
    end
    Note over AR,PG: Giao dịch vừa tạo mới chỉ lên Postgres sau khi SyncWorker đẩy xong (mục 2.2), nên request correction gửi trước thời điểm đó rơi vào nhánh 403
```

Nguồn code: `AddEditTransactionViewModel` (`save`, `reportCorrectionIfNeeded`), `AiRepositoryImpl.submitCorrection`, `backend/app/routers/correction.py`, `backend/app/services/ai/correction_service.py`.

### 3.3 Huấn luyện lại mô hình

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant SF as SettingsFragment
    participant VM as SettingsViewModel
    participant AR as AiRepositoryImpl
    participant BE as Backend FastAPI (/api/v1/retrain)
    participant PG as Postgres (Supabase)

    U->>SF: Bấm dòng "Cải thiện gợi ý AI"
    SF->>VM: retrain()
    VM-->>SF: retrainState = Loading (khoá dòng, hiện ProgressBar)
    VM->>AR: retrain(callback)
    AR->>BE: POST /api/v1/retrain
    BE->>BE: verify_jwt, user_id lấy từ JWT
    BE->>PG: check_retrain_cooldown: đọc trained_at trong ai_model_params
    alt Chưa hết thời gian chờ (mặc định 3600 giây) kể từ lần huấn luyện trước
        BE-->>AR: 429 "Vui lòng đợi thêm khoảng N phút trước khi huấn luyện lại"
    else Hết thời gian chờ
        BE->>PG: Giành khoá: ai_model_params.is_training = true (chỉ khi đang false)
        alt Đang có lượt huấn luyện khác
            BE-->>AR: 409 "Đang huấn luyện mô hình, vui lòng thử lại sau"
        else Giành được khoá
            BE->>PG: SELECT note, tên danh mục FROM transactions JOIN categories (cả hai chưa xoá)
            alt Không có dòng nào
                BE->>PG: Xoá hàng ai_model_params tạm
                BE-->>AR: 400 "Chưa có giao dịch nào có danh mục trên máy chủ..."
            else Có dữ liệu
                BE->>BE: TfidfVectorizer.fit và NaiveBayesClassifier.fit
                BE->>PG: COUNT corrections chưa xoá, làm training_sample_count
                BE->>PG: save_model_params (lưu tham số model, trained_at)
                BE->>PG: load_model_params
                BE-->>AR: 200 {trained_at, training_sample_count}
            end
        end
    end
    alt Thành công
        AR->>AR: Đặt lại số correction mới về 0
        AR-->>VM: Result.Success
        VM-->>SF: retrainState = Success
        SF-->>U: Snackbar "Đã cập nhật mô hình gợi ý AI", ẩn huy hiệu số mới
    else Lỗi
        AR->>AR: ErrorMapper.mapHttpCode(code, body)
        AR-->>VM: Result.Error(message)
        VM-->>SF: retrainState = Error
        SF-->>U: Snackbar hiện message lỗi
    end
```

Nguồn code: `SettingsFragment`, `SettingsViewModel.retrain`, `AiRepositoryImpl.retrain`, `backend/app/routers/retrain.py`, `backend/app/core/rate_limit.py`, `backend/app/services/ai/retrain_service.py`.

## 4. Quản lý danh mục

### 4.1 Thêm, sửa, xoá danh mục (lưu cục bộ trước)

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant CF as CategoryManagementFragment
    participant VM as CategoryManagementViewModel
    participant UC as CategoryUseCase
    participant CR as CategoryRepositoryImpl
    participant DB as Room (CategoryDao)
    participant SS as SyncScheduler (WorkManager)

    Note over CF,DB: Xem danh sách: ViewModel quan sát getActiveCategories() (Room, is_deleted = 0), CategoryGrouper chia nhóm Chi tiêu và Thu nhập
    alt Thêm danh mục
        U->>CF: Bấm dấu + trên thanh tiêu đề, nhập tên, chọn loại, bấm Lưu
        CF->>VM: validateNameField(name) (sai thì báo lỗi ngay trong hộp thoại)
        CF->>VM: addCategory(name, type)
        VM->>VM: Tạo CategoryEntity (id = UUID, userId lấy từ JWT, syncStatus = pending, isDeleted = false)
        VM->>UC: addCategory(entity, callback)
        UC->>UC: validateCategoryName
        UC->>CR: findSystemCategoryByNameAndType(name, type)
        CR->>DB: Truy vấn danh mục hệ thống cùng tên và loại
        alt Trùng danh mục hệ thống
            UC-->>VM: Result.Error "Tên danh mục đã tồn tại trong danh mục hệ thống..."
        else Không trùng
            UC->>CR: insert(entity)
            CR->>DB: categoryDao.insert(entity) (luồng diskIO)
            CR->>SS: requestSync()
            CR-->>UC: Result.Success
        end
    else Sửa danh mục (chỉ danh mục của chính mình)
        U->>CF: Bấm nút sửa, đổi tên hoặc loại, bấm Lưu
        CF->>VM: updateCategory(existing, newName, newType)
        VM->>VM: Cập nhật name, type, updatedAt = now, syncStatus = pending
        VM->>UC: updateCategory(entity, userId, callback)
        UC->>UC: validateCategoryName và validateOwnership (danh mục hệ thống hoặc của người khác bị từ chối)
        UC->>CR: findSystemCategoryByNameAndType(name, type)
        alt Trùng danh mục hệ thống
            UC-->>VM: Result.Error "Tên danh mục đã tồn tại trong danh mục hệ thống..."
        else Không trùng
            UC->>CR: update(entity)
            CR->>DB: categoryDao.update(entity)
            CR->>SS: requestSync()
            CR-->>UC: Result.Success
        end
    else Xoá danh mục (chỉ danh mục của chính mình)
        U->>CF: Bấm nút xoá
        CF-->>U: Hộp thoại xác nhận (giao dịch đang dùng sẽ hiện "Danh mục không xác định")
        U->>CF: Bấm Xoá
        CF->>VM: deleteCategory(existing)
        VM->>UC: deleteCategory(entity, userId, callback)
        UC->>UC: validateOwnership, rồi isDeleted = true, updatedAt = now, syncStatus = pending
        UC->>CR: update(entity) (xoá mềm, không xoá hàng khỏi Room)
        CR->>DB: categoryDao.update(entity)
        CR->>SS: requestSync()
        CR-->>UC: Result.Success
    end
    UC-->>VM: callback(Result)
    VM-->>CF: formState = Success hoặc Error
    CF-->>U: Snackbar "Đã lưu danh mục" hoặc thông báo lỗi
    DB-->>CF: LiveData phát danh sách mới, danh mục đã xoá biến khỏi danh sách
```

Nguồn code: `CategoryManagementFragment`, `CategoryManagementViewModel`, `CategoryUseCase`, `FormValidator`, `CategoryRepositoryImpl`, `CategoryGrouper`.

### 4.2 Đồng bộ danh mục

```mermaid
sequenceDiagram
    autonumber
    participant SS as SyncScheduler (WorkManager)
    participant SW as SyncWorker
    participant DB as Room (CategoryDao)
    participant BE as Backend FastAPI (/api/v1/sync/categories)
    participant PG as Postgres (Supabase)
    participant MA as MainActivity

    SS->>SW: doWork() sau 3 giây khi có mạng
    Note over SW: categories là bảng đầu tiên trong thứ tự đồng bộ (chi tiết chung xem mục 2.2)
    SW->>DB: getPendingSync(userId) lấy danh mục pending (kể cả bản ghi đã xoá mềm)
    SW->>BE: POST /api/v1/sync/categories/push {records}
    BE->>BE: verify_jwt, user_id lấy từ JWT
    loop Mỗi danh mục trong lô
        BE->>PG: SELECT user_id FROM categories WHERE id (chủ sở hữu)
        alt Danh mục hệ thống hoặc của user khác
            BE->>BE: _can_write_category = false, thêm vào rejected (forbidden)
        else Danh mục mới hoặc của chính user
            BE->>PG: INSERT ... ON CONFLICT (id) DO UPDATE ... WHERE cùng user_id AND updated_at cũ < updated_at mới
        end
    end
    BE-->>SW: 200 {upserted_ids, rejected}
    SW->>DB: markSynced(id, updatedAt) cho các id trong upserted_ids
    Note over SW,PG: Sau khi đẩy xong cả 5 bảng, SyncWorker kéo categories về từ máy chủ (mục 2.2)
    SW->>SW: deletedCategoryNotice.checkAfterPull(danh mục vừa kéo về)
    opt Danh mục vừa bị xoá trên thiết bị khác mà giao dịch trên máy vẫn dùng
        SW-->>MA: Đặt cờ shouldShow, MainActivity hiện 1 thông báo ngắn
    end
```

Nguồn code: `SyncWorker`, `SyncPusher`, `DeletedCategoryNotice`, `MainActivity`, `backend/app/services/sync_service.py` (`_can_write_category`).

## 5. Quét hoá đơn

### 5.1 Quét hoá đơn và điền sẵn form Thêm giao dịch

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant SF as ReceiptScanFragment
    participant VM as ReceiptScanViewModel
    participant RR as ReceiptRepositoryImpl
    participant OE as MlKitReceiptOcrEngine
    participant TP as ReceiptTextParser
    participant AF as AddEditTransactionFragment
    participant AV as AddEditTransactionViewModel
    participant AI as AiRepositoryImpl (/categorize)

    alt Chụp ảnh
        U->>SF: Chạm Quét hoá đơn, chọn Chụp ảnh
        SF->>VM: onCaptureRequested()
        VM->>RR: createCapture()
        RR-->>VM: uri + token (tệp trong cache/receipts)
        SF->>SF: TakePicture(uri) mở camera hệ thống
        SF->>VM: onImageCaptured(token, uri)
    else Chọn từ thư viện
        U->>SF: Chạm Quét hoá đơn, chọn Chọn từ thư viện
        SF->>VM: onImagePicked(uri)
    end
    VM-->>SF: UiState.Loading
    VM->>RR: recognize(uri)
    RR->>OE: recognize(uri) trên diskIO
    OE-->>RR: danh sách dòng chữ (không rời thiết bị)
    RR-->>VM: lines
    opt Ảnh vừa chụp (có token)
        VM->>RR: deleteCapture(token)
    end
    VM->>TP: parse(lines, today)
    TP-->>VM: ReceiptParseResult
    alt Có tổng tiền
        VM-->>SF: UiState.Success(ReceiptPrefill)
        SF->>AF: điều hướng kèm prefillAmount, prefillType, prefillOccurredAt, prefillNote
        AF->>AV: đọc prefill, setNote(tên cửa hàng)
        opt Đang online
            AV->>AI: categorize(note) sau 500 ms
            AI-->>AV: gợi ý danh mục
        end
        U->>AF: Kiểm tra, sửa, bấm Lưu giao dịch
        Note right of AF: Chỉ lúc này mới ghi Room (AI-11)
    else Không có tổng tiền hoặc lỗi engine
        VM-->>SF: UiState.Error (Nhập tay)
    end
```

Nguồn code: `ReceiptScanFragment`, `ReceiptScanViewModel`, `ReceiptRepositoryImpl`, `MlKitReceiptOcrEngine`, `ReceiptTextParser`, `AddEditTransactionFragment`, `AddEditTransactionViewModel`, `AiRepositoryImpl` (phần `/categorize` xem mục 3.1).

## 6. Nhắc nhở

### 6.1 Nhắc ghi chép hằng ngày

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant SF as SettingsFragment
    participant VM as ReminderSettingsViewModel
    participant RP as ReminderPreferences
    participant RS as ReminderSchedulerImpl
    participant WM as WorkManager
    participant DW as DailyReminderWorker
    participant NH as NotificationHelper

    U->>SF: Bật công tắc, chọn giờ 20:00
    SF->>VM: setDailyEnabled(true), setDailyTime(20, 0)
    VM->>RP: lưu theo user_id
    VM->>RS: applyForCurrentUser()
    RS->>WM: enqueueUniqueWork(reminder_daily hoặc reminder_daily_alt, initialDelay tới 20:00 kế tiếp)
    WM-->>DW: chạy (có thể trễ vài phút tuỳ hệ thống)
    DW->>RP: đọc công tắc của người dùng hiện tại
    alt Đã đăng nhập và công tắc bật
        DW->>NH: notifyReminder(7001, Nhắc ghi chép, Hôm nay bạn đã ghi chi tiêu chưa?)
        DW->>RS: scheduleNextDaily() (trong finally, luôn chạy sau khi phát thông báo)
    else Chưa đăng nhập hoặc công tắc tắt
        DW->>RS: cancelDaily()
    end
    Note over U,NH: Đăng xuất: ReminderPreferences.clearForUser -> ReminderScheduler.cancelAll()
```

Nguồn code: `SettingsFragment`, `ReminderSettingsViewModel`, `ReminderPreferences`, `ReminderSchedulerImpl`, `DailyReminderWorker`, `NotificationHelper`, `LogoutRepositoryImpl`.

## 7. Kéo để làm mới

### 7.1 Kéo để làm mới và tự đồng bộ khi về foreground

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant F as Fragment (Home/Giao dịch/Ngân sách/Mục tiêu)
    participant VM as SyncRefreshViewModel
    participant SR as SyncRepositoryImpl
    participant SS as SyncScheduler
    participant SW as SyncWorker
    participant SP as SyncPreferences

    U->>F: Kéo xuống
    F->>VM: requestRefresh()
    VM->>SR: requestSyncNow()
    SR->>SS: requestSyncNow() (KEEP, CONNECTED, không trễ)
    VM->>SR: isOnline()
    alt Offline
        VM-->>F: event OFFLINE (không quay)
    else Online
        SS-->>SW: chạy lượt đồng bộ
        SR-->>VM: SyncStatus SYNCING (suy ra từ WorkInfo của WorkManager)
        SW->>SP: setLastSuccessAt(userId, now) khi đẩy và kéo thành công
        SR-->>VM: SyncStatus IDLE hoặc ERROR
        VM-->>F: refreshing=false, event SUCCESS hoặc ERROR
    end
    F-->>U: Snackbar kết quả
```

Về foreground: `ProcessLifecycleOwner` -> `ForegroundSyncObserver.onStart` -> `onForeground(now)` -> (đã đăng nhập và cách lần trước từ 60 giây) -> `SyncRepository.requestSync()` -> `SyncScheduler.requestSync()` (debounce 3 giây).

Nguồn code: `SyncRefreshViewModel`, `SyncRepositoryImpl`, `SyncScheduler`, `SyncWorker`, `SyncPreferences`, `ForegroundSyncObserver` (luồng đồng bộ đầy đủ xem mục 2.2).

## 8. Quên mật khẩu và đổi mật khẩu

### 8.1 Quên mật khẩu bằng mã 6 chữ số (chưa đăng nhập)

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant FF as ForgotPasswordFragment
    participant VM as ForgotPasswordViewModel
    participant FV as FormValidator
    participant AM as AuthManager
    participant SA as Supabase Auth
    participant EM as Hộp thư

    U->>FF: Nhập email, bấm Gửi mã
    FF->>VM: requestCode(email)
    VM->>FV: validateRecoveryEmail(email)
    alt Email rỗng
        VM-->>FF: UiState.Error (Vui lòng nhập email)
    else Hợp lệ
        VM-->>FF: UiState.Loading
        VM->>AM: requestPasswordRecovery(email, callback)
        AM->>SA: POST auth/v1/recover
        SA-->>AM: 200 (kể cả email chưa đăng ký)
        SA-)EM: Email chứa mã 6 chữ số
        AM-->>VM: onSuccess
        VM-->>FF: step = ENTER_CODE, ghi lastSentAt
    end
    U->>EM: Đọc mã
    U->>FF: Nhập mã, mật khẩu mới, bấm Đặt lại mật khẩu
    FF->>VM: resetPassword(code, newPassword, confirm)
    VM->>FV: validateRecoveryCode, validateNewPassword
    VM->>AM: resetPasswordWithCode(email, code, newPassword, callback)
    AM->>SA: POST auth/v1/verify (type recovery)
    alt Mã đúng
        SA-->>AM: 200 access_token (chỉ dùng trong bộ nhớ)
        AM->>SA: PUT auth/v1/user (Bearer access_token, password mới)
        SA-->>AM: 200
        Note right of AM: Không gọi saveSession, không ghi EncryptedTokenStore
        AM-->>VM: onSuccess
        VM-->>FF: UiState.Success
        FF->>FF: Snackbar và điều hướng về loginFragment
    else Mã sai hoặc hết hạn, mật khẩu yếu hoặc trùng
        SA-->>AM: 4xx kèm error_code
        AM->>AM: ErrorMapper.mapAuthHttpCode
        AM-->>VM: onError(message)
        VM-->>FF: UiState.Error (textRecoveryError)
    else Mất mạng
        AM->>AM: ErrorMapper.mapThrowable
        AM-->>VM: onError(Không có kết nối mạng)
        VM-->>FF: UiState.Error
    end
```

Nguồn code: `ForgotPasswordFragment`, `ForgotPasswordViewModel`, `FormValidator`, `AuthManager`, `ErrorMapper`, `AuthApiService`. Đăng nhập sau khi đặt lại xem mục 1.1.

Lưu ý: luồng này cần mẫu email "Reset password" của Supabase chứa `{{ .Token }}` (xem `docs/HUONG_DAN_TRIEN_KHAI.md` mục 2.3). Với SMTP mặc định của Supabase không sửa được mẫu nên email chỉ có liên kết (xem `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md` mục 1).

### 8.2 Đổi mật khẩu (đã đăng nhập)

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant CF as ChangePasswordFragment
    participant VM as ChangePasswordViewModel
    participant AM as AuthManager
    participant SA as Supabase Auth

    U->>CF: Nhập mật khẩu hiện tại, mật khẩu mới, bấm Đổi mật khẩu
    CF->>VM: changePassword(current, newPassword, confirm)
    VM->>VM: Kiểm tra rỗng, khớp, mới khác cũ (không gọi mạng nếu sai)
    VM->>AM: verifyCurrentPassword(current, callback)
    AM->>SA: POST auth/v1/token?grant_type=password
    alt Mật khẩu hiện tại đúng
        SA-->>AM: 200 access_token mới
        AM->>AM: Giữ verifiedAccessToken trong RAM, không saveSession
        AM-->>VM: onSuccess
        VM->>AM: changePassword(newPassword, callback)
        AM->>SA: PUT auth/v1/user (Bearer verifiedAccessToken)
        SA-->>AM: 200
        AM-->>VM: onSuccess
        VM-->>CF: UiState.Success
        CF->>CF: Snackbar Đã đổi mật khẩu, popBackStack
    else Sai mật khẩu hiện tại hoặc lỗi khác
        SA-->>AM: invalid_credentials hoặc lỗi khác
        AM->>AM: ErrorMapper.mapAuthHttpCode
        AM-->>VM: onError(message)
        VM-->>CF: UiState.Error (textChangePasswordError)
    end
```

Nguồn code: `ChangePasswordFragment`, `ChangePasswordViewModel`, `AuthManager`, `ErrorMapper`.

## 9. So sánh chi tiêu

### 9.1 So sánh chi tiêu tháng này với cùng kỳ tháng trước

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant AF as AnalyticsFragment
    participant VM as MonthComparisonViewModel
    participant TR as TransactionRepository
    participant UC as CompareMonthlyExpenseUseCase
    participant AG as AggregateAnalyticsUseCase

    U->>AF: Mở Phân tích
    AF->>VM: quan sát getComparisonState()
    VM->>TR: getAll() (Room, offline)
    TR-->>VM: danh sách giao dịch
    VM->>UC: execute(all, userId, today, zone) trên diskIO
    UC->>AG: execute(giao dịch cửa sổ tháng này)
    UC->>AG: execute(giao dịch cửa sổ tháng trước)
    UC-->>VM: MonthComparison
    VM-->>AF: UiState.Success hoặc Empty
    AF-->>U: Thẻ so sánh, ghi rõ thống kê không phải AI
```

Dự báo chạm hạn mức và gợi ý hạn mức theo cùng khuôn: `BudgetListFragment` đưa `BudgetListViewModel.getProgressByBudgetId()` vào `BudgetProjectionViewModel.project(budgets, progressByBudgetId, today)`; `AddEditBudgetFragment` đưa phạm vi và kỳ vào `BudgetLimitSuggestionViewModel`.

Nguồn code: `AnalyticsFragment`, `MonthComparisonViewModel`, `CompareMonthlyExpenseUseCase`, `AggregateAnalyticsUseCase`, `BudgetListFragment`, `BudgetListViewModel`, `BudgetProjectionViewModel`, `ProjectBudgetExhaustionUseCase`, `CalculateBudgetProgressUseCase`, `AddEditBudgetFragment`, `BudgetLimitSuggestionViewModel`, `SuggestBudgetLimitUseCase`.

## 10. Gợi ý giao dịch định kỳ

### 10.1 Gợi ý tạo giao dịch định kỳ từ lịch sử

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant HF as HomeFragment
    participant VM as RecurringSuggestionViewModel
    participant UC as DetectRecurringCandidatesUseCase
    participant RP as RecurringSuggestionPreferences
    participant AF as AddEditTransactionFragment
    participant AV as AddEditTransactionViewModel

    U->>HF: Mở Home
    HF->>VM: quan sát getSuggestion()
    VM->>VM: đọc giao dịch và mẫu định kỳ của user hiện tại (Room)
    VM->>RP: getDismissedKeys(userId)
    VM->>UC: execute(all, templates, dismissedKeys, userId, today, zone)
    UC-->>VM: danh sách ứng viên (lấy phần tử đầu)
    VM-->>HF: UiState.Success hoặc Empty
    alt Chạm Tạo
        U->>HF: Tạo
        HF->>VM: accept()
        VM-->>HF: RecurringPrefill
        HF->>AF: navigate kèm TransactionPrefillArgs.toBundle(amount, type, occurredAt, note, categoryId, recurringDay)
        AF->>AV: đọc prefill, bật công tắc định kỳ, ngày lặp D
        U->>AF: Kiểm tra, bấm Lưu giao dịch
        Note right of AF: Chỉ lúc này mới ghi Room và tạo mẫu (AddTransactionUseCase)
    else Chạm Bỏ qua
        U->>HF: Bỏ qua
        HF->>VM: dismiss()
        VM->>RP: dismiss(userId, key)
    end
```

Nguồn code: `HomeFragment`, `RecurringSuggestionViewModel`, `DetectRecurringCandidatesUseCase`, `RecurringSuggestionPreferences`, `RecurringPrefillDateCalculator`, `TransactionPrefillArgs`, `AddEditTransactionFragment`, `AddEditTransactionViewModel`, `AddTransactionUseCase`, `RecurringTransactionWorker` (quy tắc `MONTHLY:`).