# DP_01 — Đặc tả yêu cầu cho 6 tính năng bổ sung (TN-1 đến TN-6)

Phạm vi: bộ tài liệu DP_01 đến DP_04 mô tả 30 ngày làm việc liên tục, từ DP-1 (Thứ Tư 11/11/2026) đến DP-30 (Thứ Năm 10/12/2026), cho hai thành viên: Nguyễn Phi Long (Long, thành viên 1) và Nguyễn Đại Vương (Vương, thành viên 2). Mỗi người làm đúng 2,0 giờ mỗi ngày (60 giờ mỗi người, 120 giờ cả nhóm), bảy ngày mỗi tuần, không nghỉ. Toàn bộ mã, kiểm thử, cập nhật tài liệu và commit nằm trong 2,0 giờ đó.

Quy ước đọc: mọi nhãn ngày viết kèm ngày thật, ví dụ DP-1 (11/11/2026). Mọi khẳng định về hiện trạng dự án có nguồn ghi bằng đường dẫn tệp (và số dòng hoặc mục) trong kho `Plix-dev`; khẳng định về dịch vụ bên ngoài có nguồn tài liệu chính thức hoặc ghi 'CẦN XÁC MINH' kèm tác vụ xác minh. Tất cả cột 'Kết quả' trong DP_03 là 'Chưa chạy'.

## 1. Mục tiêu và phạm vi

### 1.1. Mục tiêu

Bổ sung 6 tính năng vào ứng dụng Plix đã hoàn thành đến Ngày 58 và Sprint UI, giữ nguyên kiến trúc (Java, XML với findViewById, MVVM, Hilt, Room v1, Retrofit, WorkManager) và mọi hành vi hiện có. Mỗi tính năng có yêu cầu kiểm chứng được (mục 4), thiết kế chi tiết (DP_02), test (DP_03) và tác vụ theo ngày cho từng người (DP_04).

| Mã | Tính năng | Người phụ trách chính | Yêu cầu |
|---|---|---|---|
| TN-1 | Quên mật khẩu và Đổi mật khẩu (Supabase Auth) | Vương | AUTH-14, AUTH-15, AUTH-16 |
| TN-2 | Quét hoá đơn bằng OCR trên thiết bị (ML Kit) | Long | AI-08, AI-13, AI-14, SEC-10 |
| TN-3 | Nhắc nhở thông minh (thông báo cục bộ) | Long | FIN-10, FIN-11, FIN-12, FIN-13 |
| TN-4 | Thống kê so sánh và gợi ý ngân sách (thống kê thuần tuý) | Vương | FIN-14, FIN-15, FIN-16 |
| TN-5 | Kéo để làm mới và đồng bộ khi về foreground | Long | SYNC-10, SYNC-11, SYNC-12 |
| TN-6 | Gợi ý giao dịch định kỳ từ lịch sử | Vương | FIN-17, FIN-18, FIN-19 |
| Dùng chung | Hợp đồng prefill, bộ dọn phiên, quy trình | Long định nghĩa, Vương dùng | FIN-20, NF-11, NF-12 |

Phân công mặc định (Long: TN-2, TN-3, TN-5; Vương: TN-1, TN-4, TN-6) được giữ nguyên. Hai ngoại lệ có lý do, đều nằm trong DP_04: (a) Vương đo OCR trên 8 hoá đơn của mình ở DP-8 (chụp) và DP-20 (đo) để bộ mẫu OCR đủ 15 đến 20 tờ với hai người chụp độc lập (DP_03 mục 3); (b) Vương mở rộng `AddEditTransactionViewModel` để nhận dữ liệu điền sẵn (FIN-20) vì tệp này thuộc Vương theo bảng sở hữu (DP_02 mục 4.1), còn Long định nghĩa hợp đồng đối số ở DP-1.

### 1.2. Thông số cố định của kế hoạch

| Thông số | Giá trị |
|---|---|
| Số ngày | 30 ngày liên tục, 7 ngày mỗi tuần, không ngày nghỉ |
| DP-1 | DP-1 (Thứ Tư 11/11/2026) |
| DP-30 | DP-30 (Thứ Năm 10/12/2026) |
| Giờ mỗi người mỗi ngày | 2,0 giờ (bội số của 0,25 giờ) |
| Tổng giờ | 60 giờ mỗi người, 120 giờ cả nhóm |
| Nhánh làm việc | `dp/long`, `dp/vuong`, tích hợp qua `develop` (DP_02 mục 4.2) |
| Mã tác vụ | `DP-<ngày>-<L hoặc V><số thứ tự trong ngày>`, ví dụ DP-7-V2 |

### 1.3. Ngoài phạm vi

Các mục sau không được làm trong 30 ngày này và không có tác vụ nào trong DP_04 cho chúng: Crashlytics; SQLCipher; khoá sinh trắc học hoặc PIN; xoá tài khoản; nhập CSV; CI/CD; đồng bộ đa thiết bị thời gian thực; chế độ tối (dark mode); chatbot chi tiêu bằng Gemini; đa tiền tệ; các mục giao diện đã hoãn trong `KE_HOACH_SPRINT_UI.md` mục 6 (trừ 'Quên mật khẩu', được TN-1 thay thế, xem mục 8 dòng M4); mọi thay đổi backend không bắt buộc (backend FastAPI không đổi trong cả 6 tính năng, kiểm chứng bằng TNX-R03).

## 2. Hiện trạng dự án (có nguồn)

Đường dẫn gốc: `android/app/src/main/java/com/longvuong/plix/` viết tắt `J/`; tài nguyên `android/app/src/main/res/` viết tắt `R/`. Số dòng lấy từ bản `Plix-dev` đã nhận (Plix-dev_2.zip).

| Mã | Chủ đề | Hiện trạng | Nguồn |
|---|---|---|---|
| H01 | Ngôn ngữ và công cụ | Java 17, AGP 9.1.1 (khai báo ở android/gradle/libs.versions.toml), compileSdk 36 (phiên bản nhỏ 1: `release(36) { minorApiLevel = 1 }`), targetSdk 36, minSdk 26 | android/app/build.gradle.kts; android/gradle/libs.versions.toml |
| H02 | Phiên bản thư viện | appcompat 1.7.1, material 1.14.0, lifecycle 2.8.7, navigation 2.9.8, Hilt 2.60.1, Room 2.8.4, Retrofit 3.0.0, work 2.11.2, hilt-work 1.4.0, MPAndroidChart v3.1.0, security-crypto 1.1.0, core-splashscreen 1.2.0 | android/app/build.gradle.kts (khối dependencies; riêng appcompat và material khai báo ở android/gradle/libs.versions.toml) |
| H03 | Thư viện test | Chỉ có junit, ext-junit, espresso, core-testing; không có Mockito, Robolectric, MockWebServer. Test giả bằng lớp con (ví dụ `new AuthManager(null)` trong `AuthViewModelTest`) | android/app/build.gradle.kts; android/app/src/test/java/com/longvuong/plix/presentation/auth/AuthViewModelTest.java |
| H04 | Auth: API | `AuthApiService` chỉ có `signup` (POST auth/v1/signup), `login` và `refresh` (POST auth/v1/token); retrofit riêng của Supabase chỉ có ApiKeyInterceptor, không gắn Bearer | J/data/remote/api/AuthApiService.java; J/core/di (module mạng) |
| H05 | Auth: AuthManager | `AuthCallback` (dòng 36); `login` (73-74); `saveSession` (157); `SimpleCallback` (171) luôn gọi `saveSession` khi thành công; có `getAccessToken`, `getCurrentUserId` (102), `isLoggedIn` (165), `logout` (146) | J/core/auth/AuthManager.java |
| H06 | Auth: ánh xạ lỗi | `mapAuthHttpCode` (63-82) nhận `invalid_credentials`, `user_already_exists`/`email_exists`, `weak_password`, `email_address_invalid`; 429 và 5xx chuyển sang `mapHttpCode`; lỗi lạ trả 'Không thực hiện được, vui lòng kiểm tra lại thông tin'. `ErrorType` có NETWORK, SERVER, VALIDATION, AUTH, AI_BUSY, UNKNOWN | J/core/error/ErrorMapper.java; J/core/error/ErrorType.java |
| H07 | Kiểm tra form | `MAX_AMOUNT = 999_999_999_999L` (17), `MAX_NOTE_LENGTH = 500` (18), `MAX_PAST_YEARS = 5` (21), `validateOccurredAt` (45): tối đa đến hết năm hiện tại, tối thiểu 5 năm trước | J/domain/validation/FormValidator.java |
| H08 | Đăng xuất 18.5 | `clearLocalSession` (129-152): `cancelRunningSync` -> khoá `SyncLock` -> (userId khác null) xoá 5 bảng theo userId và `syncPreferences.clearPullCursors(userId)` (142) -> `clearLastError` (144) -> `authManager.logout()` (145) -> mở khoá -> `syncScheduler.schedulePeriodicSync()` (151). Constructor `@Inject` ở dòng 45-46 | J/data/repository/LogoutRepositoryImpl.java |
| H09 | Dữ liệu không lọc theo user | `TransactionDao.getAll()` (22), `getActiveRecurringTemplates()` (31), `getAllOnce()` (40) không có tham số user_id; hết phiên không xoá dữ liệu cục bộ (chỉ `LogoutRepositoryImpl` xoá) | J/data/local/dao/TransactionDao.java; J/core/auth/AuthAuthenticator.java (không gọi LogoutRepository) |
| H10 | Đồng bộ: Worker | Tên duy nhất `sync_periodic_worker` và `sync_one_time_worker` (29-30); chưa đăng nhập thì trả thành công không làm gì (74-77); nhánh thành công `clearLastError()` rồi `Result.success()` (98-100); kiểm tra `isStopped()` giữa các bước | J/data/sync/SyncWorker.java |
| H11 | Đồng bộ: lịch | Định kỳ 15 phút, chính sách KEEP (22, 39-40); `requestSync()` = REPLACE + initialDelay 3 giây (`DEBOUNCE_DELAY_SECONDS = 3`, 23; 43-51) | J/data/sync/SyncScheduler.java |
| H12 | Đồng bộ: repository | `SyncRepository` có 5 hàm: `getSyncStatus`, `getLastSyncError`, `requestSync`, `getDeletedCategoryNotice`, `onDeletedCategoryNoticeHandled`; `SyncRepositoryImpl` constructor (32) nhận Context, SyncPreferences, SyncScheduler, DeletedCategoryNotice; `toSyncStatus` (65) | J/data/repository/SyncRepository.java; J/data/repository/SyncRepositoryImpl.java |
| H13 | Trạng thái đồng bộ | `SyncStatus` có IDLE, SYNCING, ERROR; hộp thoại 'Trạng thái đồng bộ' ở dòng 127 | J/data/sync/SyncStatus.java; J/presentation/sync/SyncIndicatorMenuProvider.java |
| H14 | Cấu hình đồng bộ | File `sync_prefs` (15); khoá `last_health_call_at`, `last_error`, tiền tố `pull_cursor_` (16-18); mốc kéo `pull_cursor_<userId>_<table>` | J/data/sync/SyncPreferences.java |
| H15 | Thông báo | `NotificationHelper` là `@Singleton` (29-30), implements `BudgetThresholdNotifier`; kênh `budget_warning` 'Cảnh báo ngân sách' IMPORTANCE_DEFAULT tạo trong constructor qua `createChannelIfNeeded` (41-47); khoá `notification_permission_asked` (33); `permissionRequestNeeded` LiveData (36); phát thông báo ngân sách bằng id `budget.id.hashCode()` (75) | J/core/notification/NotificationHelper.java |
| H16 | Giao dịch định kỳ | Quy tắc `MONTHLY:<ngày>` (28); `doWork` (44); `firstMissingPeriod` (91): bù các kỳ thiếu từ kỳ sau bản sinh cuối (hoặc kỳ của mẫu nếu chưa có bản sinh) đến kỳ hiện tại, không kiểm tra ngày không vượt quá hôm nay; ngày kẹp theo độ dài tháng; dùng `Calendar` múi giờ mặc định (115-137); bản sinh có isRecurring=false, recurrenceRule=null, recurrenceParentId=id mẫu | J/data/sync/RecurringTransactionWorker.java |
| H17 | Khởi động app | `PlixApplication` implements `Configuration.Provider` (24); `onCreate` gọi `scheduleRecurringTransactionWorker()` và `syncScheduler.schedulePeriodicSync()` (45-46) | J/core/PlixApplication.java |
| H18 | Form giao dịch | `ARG_TRANSACTION_ID = "transactionId"` (48); `SavedStateHandle` (68, 107); `initDefaultsForAdd` (151); `setNote` gọi `scheduleCategorize` (316-318); lưu `recurrenceRule = RECURRENCE_RULE_PREFIX + getRecurringDay()` khi bật định kỳ (436) | J/presentation/transaction/AddEditTransactionViewModel.java |
| H19 | Nút thêm nhanh | `ExpandableFabView` có `cardFabQuickAdd`, `cardFabAddTransaction` (41-42), `setQuickAddVisible` (55), `setOnQuickAddClickListener` (59), `setOnAddTransactionClickListener` (63) | J/presentation/common/ExpandableFabView.java; R/layout/view_expandable_fab.xml |
| H20 | Điều hướng | `authGraph` (loginFragment, registerFragment), `mainGraph` gồm `homeGraph` (homeFragment, addEditTransactionFragment có argument `transactionId`, transactionListFragment, quickAddNlFragment), `budgetGoalGraph`, `analyticsGraph`, `settingsGraph` (settingsFragment, categoryManagementFragment, aboutFragment); chưa có đích quên mật khẩu | R/navigation/nav_graph.xml |
| H21 | Cài đặt | Các hàng `rowCategoryManagement`, `rowQuickAdd`/`switchQuickAdd`, `rowGeminiFallback`/`switchGeminiFallback`, `rowRetrainAi`, `groupNotificationPermission` (346, mặc định ẩn), `rowExportCsv`, `rowAbout`, `rowLogout`, `textAppVersion` | R/layout/fragment_settings.xml |
| H22 | Use case dùng lại | `AggregateAnalyticsUseCase.execute(List<TransactionEntity>)` (24) trả `AnalyticsSummary`; `CalculateBudgetProgressUseCase.execute(budget, transactions, start, end)` (17) và `periodStartAtMillis(String)` (38); `GoalStatusUseCase.execute(goal)` (12) và `execute(goal, nowEpochMs)` (16); `BudgetProgress.spentAmount`, `percent` | J/domain/usecase/analytics, budget, goal |
| H23 | Ngân sách: danh sách | `BudgetListViewModel.getProgressByBudgetId()` (91) trả `Map<String, BudgetProgress>`; `BudgetAdapter.submitProgress` (61) | J/presentation/budget/BudgetListViewModel.java; BudgetAdapter.java |
| H24 | Thực thể | `TransactionEntity` có id, userId, amount, type, categoryId, note, paymentMethod, occurredAt, isRecurring, recurrenceRule, recurrenceParentId, updatedAt, syncStatus, isDeleted; `BudgetEntity` có limitAmount, period, categoryId (null = ngân sách tổng); `GoalEntity` có targetAmount, currentAmount, deadline (epoch ms) | J/data/local/entity/*.java |
| H25 | Hạ tầng dùng lại | `RepositoryCallback`, `Result.Success/Error`, `UiState.Loading/Success/Error/Empty`, `AppExecutors.diskIO/networkIO/mainThread`, `NetworkObserver.getIsConnected()`, `SnackbarHelper` | J/core/error, J/core/executor, J/core/network, J/presentation/common |
| H26 | Manifest | Quyền INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS; không có CAMERA, SCHEDULE_EXACT_ALARM, intent-filter deep link; FileProvider `${applicationId}.fileprovider` | android/app/src/main/AndroidManifest.xml (5-7, 30-38) |
| H27 | FileProvider | `file_paths.xml` chỉ có `<cache-path name="exports" path="exports/" />` | R/xml/file_paths.xml |
| H28 | Chuỗi giao diện | `strings.xml` chỉ có `app_name`; văn bản tiếng Việt viết thẳng trong layout và Java. Ghi nhận như hiện trạng, các màn mới theo cùng cách | R/values/strings.xml; R/layout/*.xml |
| H29 | Cơ sở kiểm thử | 409 unit test (0 lỗi), 29 instrumented (2 lỗi hiệu năng Room đã biết), 379 test backend | docs/BAO_CAO_KIEM_THU.md mục 2 |
| H30 | Tài liệu hiện có | AI_METHODOLOGY, API_CONTRACT_VERIFY, BAO_CAO_KIEM_THU, HUONG_DAN_CAI_DAT, HUONG_DAN_TRIEN_KHAI, KICH_BAN_DEMO, MA_TRAN_TRUY_VET, NGAY53/57/58, PHU_LUC_DANH_SACH_TEST, SECURITY_REVIEW, SEQUENCE_DIAGRAMS, SO_DO_ERD, SO_DO_KIEN_TRUC, SYNC_PAYLOAD_SCHEMA, UI6, UI7, USE_CASE_DIAGRAM | docs/ và README.md |


## 3. Bảng định danh chuẩn

Đây là nguồn duy nhất cho tên gọi; DP_02, DP_03 và DP_04 dùng đúng các tên này. Tên mới đã được kiểm tra không trùng với tên nào trong kho hiện có (tìm các từ Receipt, Reminder, Insight, ForgotPassword, ChangePassword, SwipeRefresh, ProcessLifecycle, UserSessionCleaner, Prefill, MonthComparison, BudgetProjection, RecurringCandidate: không có kết quả trùng). Hai tên trùng chữ với tên đã có nhưng không xung đột: ID `buttonEnterManually` cũng có trong `fragment_quick_add_nl.xml` (khác tệp layout, `findViewById` tìm trong layout của chính màn); lớp giả `FakeAuthManager` (`TEST/presentation/auth/`) trùng tên với lớp lồng riêng tư `FakeAuthManager` trong `AuthAuthenticatorTest` (khác package, lớp lồng chỉ dùng trong tệp đó).

### 3.1. Mã yêu cầu mới

| Mã | Tính năng | Tóm tắt |
|---|---|---|
| AUTH-14 | TN-1 | Quên mật khẩu bằng mã 6 chữ số gửi qua email (Supabase Auth) |
| AUTH-15 | TN-1 | Đổi mật khẩu cho người dùng đã đăng nhập: hàng 'Đổi mật khẩu' trong Cài đặt, nhập mật khẩu hiện tại, mật khẩu mới và nhập lại |
| AUTH-16 | TN-1 | Luồng quên/đổi mật khẩu không lưu phiên đăng nhập ngoài ý muốn, không ghi log mật khẩu hoặc mã xác nhận, mọi lỗi đi qua ErrorMapper |
| AI-08 | TN-2 | Quét hoá đơn: chụp hoặc chọn ảnh, ML Kit Text Recognition chạy trên thiết bị, trích tổng tiền, ngày và tên cửa hàng, điền sẵn form Thêm giao dịch để người dùng xác nhận |
| AI-13 | TN-2 | Quy tắc trích xuất từ văn bản hoá đơn dựa trên chữ số và từ khoá không phụ thuộc dấu tiếng Việt: dòng TỔNG CỘNG / THANH TOÁN / TOTAL cho tổng tiền, định dạng ngày dd/MM/yyyy, tên cửa hàng ở các dòng đầu |
| AI-14 | TN-2 | Tên cửa hàng được điền vào ô ghi chú; gợi ý danh mục đi qua cơ chế /categorize hiện có của form và bị ẩn khi offline |
| SEC-10 | TN-2 | Ảnh hoá đơn không rời thiết bị, ảnh tạm được xoá sau khi dùng, nội dung hoá đơn không bị ghi log |
| FIN-10 | TN-3 | Nhắc ghi chép hằng ngày vào giờ người dùng chọn |
| FIN-11 | TN-3 | Nhắc giao dịch định kỳ sắp đến hạn (1 ngày trước ngày đến hạn) |
| FIN-12 | TN-3 | Nhắc mục tiêu tiết kiệm sắp đến hạn (còn 7 ngày và còn 1 ngày) |
| FIN-13 | TN-3 | Cấu hình nhắc nhở theo người dùng: công tắc bật/tắt, quyền thông báo, xoá khi đăng xuất, tách riêng giữa nhiều tài khoản trên một máy |
| FIN-14 | TN-4 | Thẻ so sánh chi tiêu theo danh mục: tháng này (từ ngày 1 đến hôm nay) so với cùng kỳ tháng trước |
| FIN-15 | TN-4 | Cảnh báo 'dự kiến chạm hạn mức vào ngày X' từ nhịp chi tiêu hiện tại của ngân sách tháng này |
| FIN-16 | TN-4 | Gợi ý hạn mức khi tạo ngân sách bằng trung bình chi tiêu của tối đa 3 tháng liền trước kỳ ngân sách |
| SYNC-10 | TN-5 | Kéo để làm mới ở các màn danh sách phù hợp (Home, Giao dịch, Ngân sách, Mục tiêu) để kích hoạt đồng bộ |
| SYNC-11 | TN-5 | Tự đồng bộ khi app quay lại foreground, có giới hạn tần suất qua debounce hiện có |
| SYNC-12 | TN-5 | Hiển thị 'Đồng bộ lần cuối: …' trong hộp thoại Trạng thái đồng bộ |
| FIN-17 | TN-6 | Phát hiện giao dịch lặp hằng tháng từ lịch sử và hỏi 'Tạo giao dịch định kỳ?' |
| FIN-18 | TN-6 | Chấp nhận gợi ý mở form Thêm giao dịch với công tắc định kỳ bật sẵn theo quy tắc MONTHLY:<ngày> |
| FIN-19 | TN-6 | Ghi nhớ 'Bỏ qua gợi ý' theo từng người dùng |
| FIN-20 | XC | Form Thêm giao dịch nhận dữ liệu điền sẵn qua các đối số điều hướng đã cố định (dùng chung cho TN-2 và TN-6) |
| NF-11 | XC | Mọi cấu hình mới theo người dùng bị dọn khi đăng xuất qua một điểm chung (UserSessionCleaner), mỗi tính năng tự đăng ký bộ dọn của mình |
| NF-12 | XC | Mỗi ngày app build và chạy được; có ngày/giờ riêng cho sửa lỗi và hồi quy, chạy lại toàn bộ test, build release R8, cập nhật tài liệu hiện có, tập demo và đóng băng |

Mã yêu cầu hiện có (AUTH-01..13, FIN-01..09 kèm FIN-06b và FIN-07b, AI-01..07 và AI-09..12, SYNC-01..09, SEC-01..09, CLOUD-01..06, NF-01..10, CATEGORY-01..04) giữ nguyên; các mã mới không trùng (AUTH-14, AI-08 đã tồn tại trong Master Plan ở mức Could Have và được hiện thực hoá ở đây; AI-13, AI-14, SEC-10, FIN-10 trở đi, SYNC-10 trở đi, NF-11, NF-12 là mới).

### 3.2. Tệp mới theo tính năng

Viết tắt: `J/` = `android/app/src/main/java/com/longvuong/plix/`; `R/` = `android/app/src/main/res/`; `TEST/` = `android/app/src/test/java/com/longvuong/plix/`; `ANDROIDTEST/` = `android/app/src/androidTest/java/com/longvuong/plix/`.

| Tệp mới | Tính năng | Người tạo | Ngày tạo | Tác vụ |
|---|---|---|---|---|
| J/core/auth/UserSessionCleaner.java | XC | Long | DP-1 (11/11/2026) | DP-1-L1 |
| J/core/auth/UserSessionCleaners.java | XC | Long | DP-1 (11/11/2026) | DP-1-L1 |
| J/core/di/SessionCleanerModule.java | XC | Long | DP-1 (11/11/2026) | DP-1-L1 |
| TEST/core/auth/UserSessionCleanersTest.java | XC | Long | DP-1 (11/11/2026) | DP-1-L1 |
| J/presentation/transaction/TransactionPrefillArgs.java | XC | Long | DP-1 (11/11/2026) | DP-1-L2 |
| ANDROIDTEST/presentation/transaction/TransactionPrefillArgsInstrumentedTest.java | XC | Long | DP-1 (11/11/2026) | DP-1-L2 |
| J/data/ocr/ReceiptImageStore.java | TN-2 | Long | DP-2 (12/11/2026) | DP-2-L2 |
| ANDROIDTEST/data/ocr/ReceiptImageStoreInstrumentedTest.java | TN-2 | Long | DP-2 (12/11/2026) | DP-2-L2 |
| J/data/remote/dto/RecoverRequestDto.java | TN-1 | Vương | DP-2 (12/11/2026) | DP-2-V1 |
| J/data/remote/dto/VerifyOtpRequestDto.java | TN-1 | Vương | DP-2 (12/11/2026) | DP-2-V1 |
| J/data/remote/dto/UpdateUserRequestDto.java | TN-1 | Vương | DP-2 (12/11/2026) | DP-2-V1 |
| J/domain/usecase/ocr/ReceiptTextParser.java | TN-2 | Long | DP-3 (13/11/2026) | DP-3-L1 |
| J/domain/usecase/ocr/ReceiptParseResult.java | TN-2 | Long | DP-3 (13/11/2026) | DP-3-L1 |
| TEST/domain/usecase/ocr/ReceiptTextParserTest.java | TN-2 | Long | DP-4 (14/11/2026) | DP-4-L1 |
| J/presentation/auth/ForgotPasswordViewModel.java | TN-1 | Vương | DP-4 (14/11/2026) | DP-4-V1 |
| TEST/presentation/auth/ForgotPasswordViewModelTest.java | TN-1 | Vương | DP-4 (14/11/2026) | DP-4-V1 |
| TEST/presentation/auth/FakeAuthManagerForRecovery.java | TN-1 | Vương | DP-4 (14/11/2026) | DP-4-V1 |
| J/data/ocr/ReceiptOcrEngine.java | TN-2 | Long | DP-5 (15/11/2026) | DP-5-L1 |
| J/data/ocr/MlKitReceiptOcrEngine.java | TN-2 | Long | DP-5 (15/11/2026) | DP-5-L1 |
| J/data/repository/ReceiptRepository.java | TN-2 | Long | DP-5 (15/11/2026) | DP-5-L1 |
| J/data/repository/ReceiptCaptureTarget.java | TN-2 | Long | DP-5 (15/11/2026) | DP-5-L1 |
| J/data/repository/ReceiptRepositoryImpl.java | TN-2 | Long | DP-5 (15/11/2026) | DP-5-L1 |
| J/core/di/OcrModule.java | TN-2 | Long | DP-5 (15/11/2026) | DP-5-L1 |
| J/domain/usecase/transaction/RecurringCandidate.java | TN-6 | Vương | DP-5 (15/11/2026) | DP-5-V1 |
| J/domain/usecase/transaction/DetectRecurringCandidatesUseCase.java | TN-6 | Vương | DP-5 (15/11/2026) | DP-5-V1 |
| J/presentation/transaction/ReceiptScanViewModel.java | TN-2 | Long | DP-6 (16/11/2026) | DP-6-L1 |
| J/presentation/transaction/ReceiptPrefill.java | TN-2 | Long | DP-6 (16/11/2026) | DP-6-L1 |
| TEST/presentation/transaction/ReceiptScanViewModelTest.java | TN-2 | Long | DP-6 (16/11/2026) | DP-6-L1 |
| TEST/presentation/transaction/FakeReceiptRepository.java | TN-2 | Long | DP-6 (16/11/2026) | DP-6-L1 |
| TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java | TN-6 | Vương | DP-6 (16/11/2026) | DP-6-V2 |
| J/presentation/transaction/ReceiptScanFragment.java | TN-2 | Long | DP-7 (17/11/2026) | DP-7-L1 |
| R/layout/fragment_receipt_scan.xml | TN-2 | Long | DP-7 (17/11/2026) | DP-7-L1 |
| J/data/recurring/RecurringSuggestionPreferences.java | TN-6 | Vương | DP-8 (18/11/2026) | DP-8-V1 |
| ANDROIDTEST/data/recurring/RecurringSuggestionPreferencesInstrumentedTest.java | TN-6 | Vương | DP-8 (18/11/2026) | DP-8-V1 |
| ANDROIDTEST/data/sync/SyncPreferencesLastSuccessInstrumentedTest.java | TN-5 | Long | DP-9 (19/11/2026) | DP-9-L1 |
| J/presentation/sync/LastSyncFormatter.java | TN-5 | Long | DP-9 (19/11/2026) | DP-9-L3 |
| TEST/presentation/sync/LastSyncFormatterTest.java | TN-5 | Long | DP-9 (19/11/2026) | DP-9-L3 |
| J/domain/usecase/transaction/RecurringPrefillDateCalculator.java | TN-6 | Vương | DP-9 (19/11/2026) | DP-9-V1 |
| TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java | TN-6 | Vương | DP-9 (19/11/2026) | DP-9-V1 |
| J/presentation/transaction/RecurringSuggestionViewModel.java | TN-6 | Vương | DP-9 (19/11/2026) | DP-9-V2 |
| J/presentation/transaction/RecurringPrefill.java | TN-6 | Vương | DP-9 (19/11/2026) | DP-9-V2 |
| TEST/presentation/transaction/RecurringSuggestionViewModelTest.java | TN-6 | Vương | DP-9 (19/11/2026) | DP-9-V2 |
| J/presentation/sync/SyncRefreshViewModel.java | TN-5 | Long | DP-10 (20/11/2026) | DP-10-L1 |
| J/presentation/sync/SyncRefreshEvent.java | TN-5 | Long | DP-10 (20/11/2026) | DP-10-L1 |
| TEST/presentation/sync/SyncRefreshViewModelTest.java | TN-5 | Long | DP-10 (20/11/2026) | DP-10-L1 |
| TEST/presentation/sync/FakeSyncRepository.java | TN-5 | Long | DP-10 (20/11/2026) | DP-10-L1 |
| J/presentation/auth/ChangePasswordViewModel.java | TN-1 | Vương | DP-10 (20/11/2026) | DP-10-V1 |
| TEST/presentation/auth/ChangePasswordViewModelTest.java | TN-1 | Vương | DP-10 (20/11/2026) | DP-10-V1 |
| J/data/sync/ForegroundSyncObserver.java | TN-5 | Long | DP-11 (21/11/2026) | DP-11-L1 |
| TEST/data/sync/ForegroundSyncObserverTest.java | TN-5 | Long | DP-11 (21/11/2026) | DP-11-L1 |
| TEST/presentation/auth/FakeAuthManager.java | TN-5 | Long | DP-11 (21/11/2026) | DP-11-L1 |
| J/domain/usecase/analytics/CompareMonthlyExpenseUseCase.java | TN-4 | Vương | DP-11 (21/11/2026) | DP-11-V1 |
| J/domain/usecase/analytics/MonthComparison.java | TN-4 | Vương | DP-11 (21/11/2026) | DP-11-V1 |
| J/domain/usecase/analytics/CategoryComparison.java | TN-4 | Vương | DP-11 (21/11/2026) | DP-11-V1 |
| TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java | TN-4 | Vương | DP-11 (21/11/2026) | DP-11-V1 |
| J/domain/usecase/budget/ProjectBudgetExhaustionUseCase.java | TN-4 | Vương | DP-12 (22/11/2026) | DP-12-V1 |
| J/domain/usecase/budget/BudgetProjection.java | TN-4 | Vương | DP-12 (22/11/2026) | DP-12-V1 |
| TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java | TN-4 | Vương | DP-12 (22/11/2026) | DP-12-V1 |
| J/domain/usecase/budget/SuggestBudgetLimitUseCase.java | TN-4 | Vương | DP-13 (23/11/2026) | DP-13-V1 |
| J/domain/usecase/budget/BudgetLimitSuggestion.java | TN-4 | Vương | DP-13 (23/11/2026) | DP-13-V1 |
| TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java | TN-4 | Vương | DP-13 (23/11/2026) | DP-13-V1 |
| J/data/reminder/ReminderPreferences.java | TN-3 | Long | DP-14 (24/11/2026) | DP-14-L1 |
| J/core/di/ReminderModule.java | TN-3 | Long | DP-14 (24/11/2026) | DP-14-L1 |
| ANDROIDTEST/data/reminder/ReminderPreferencesInstrumentedTest.java | TN-3 | Long | DP-14 (24/11/2026) | DP-14-L1 |
| J/domain/usecase/reminder/ComputeNextTriggerUseCase.java | TN-3 | Long | DP-14 (24/11/2026) | DP-14-L2 |
| TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java | TN-3 | Long | DP-14 (24/11/2026) | DP-14-L2 |
| J/presentation/auth/ForgotPasswordFragment.java | TN-1 | Vương | DP-14 (24/11/2026) | DP-14-V1 |
| R/layout/fragment_forgot_password.xml | TN-1 | Vương | DP-14 (24/11/2026) | DP-14-V1 |
| J/domain/usecase/reminder/FindUpcomingRecurringDueUseCase.java | TN-3 | Long | DP-15 (25/11/2026) | DP-15-L1 |
| J/domain/usecase/reminder/UpcomingRecurringDue.java | TN-3 | Long | DP-15 (25/11/2026) | DP-15-L1 |
| TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java | TN-3 | Long | DP-15 (25/11/2026) | DP-15-L1 |
| J/presentation/auth/ChangePasswordFragment.java | TN-1 | Vương | DP-15 (25/11/2026) | DP-15-V2 |
| R/layout/fragment_change_password.xml | TN-1 | Vương | DP-15 (25/11/2026) | DP-15-V2 |
| J/domain/usecase/reminder/FindGoalsNearDeadlineUseCase.java | TN-3 | Long | DP-16 (26/11/2026) | DP-16-L1 |
| J/domain/usecase/reminder/GoalDeadlineReminder.java | TN-3 | Long | DP-16 (26/11/2026) | DP-16-L1 |
| TEST/domain/usecase/reminder/FindGoalsNearDeadlineUseCaseTest.java | TN-3 | Long | DP-16 (26/11/2026) | DP-16-L1 |
| J/core/notification/NotificationPermissionChecker.java | TN-3 | Long | DP-16 (26/11/2026) | DP-16-L2 |
| R/drawable/ic_stat_reminder.xml | TN-3 | Long | DP-16 (26/11/2026) | DP-16-L2 |
| J/data/reminder/ReminderScheduler.java | TN-3 | Long | DP-17 (27/11/2026) | DP-17-L1 |
| J/data/reminder/ReminderSchedulerImpl.java | TN-3 | Long | DP-17 (27/11/2026) | DP-17-L1 |
| J/data/reminder/DailyReminderWorker.java | TN-3 | Long | DP-17 (27/11/2026) | DP-17-L1 |
| J/presentation/analytics/MonthComparisonViewModel.java | TN-4 | Vương | DP-17 (27/11/2026) | DP-17-V1 |
| TEST/presentation/analytics/MonthComparisonViewModelTest.java | TN-4 | Vương | DP-17 (27/11/2026) | DP-17-V1 |
| J/data/reminder/DueReminderWorker.java | TN-3 | Long | DP-18 (28/11/2026) | DP-18-L1 |
| J/presentation/settings/ReminderSettingsViewModel.java | TN-3 | Long | DP-18 (28/11/2026) | DP-18-L2 |
| TEST/presentation/settings/ReminderSettingsViewModelTest.java | TN-3 | Long | DP-18 (28/11/2026) | DP-18-L2 |
| TEST/presentation/settings/FakeReminderScheduler.java | TN-3 | Long | DP-18 (28/11/2026) | DP-18-L2 |
| TEST/presentation/settings/FakeNotificationPermission.java | TN-3 | Long | DP-18 (28/11/2026) | DP-18-L2 |
| J/presentation/budget/BudgetProjectionViewModel.java | TN-4 | Vương | DP-18 (28/11/2026) | DP-18-V1 |
| TEST/presentation/budget/BudgetProjectionViewModelTest.java | TN-4 | Vương | DP-18 (28/11/2026) | DP-18-V1 |
| J/presentation/budget/BudgetLimitSuggestionViewModel.java | TN-4 | Vương | DP-19 (29/11/2026) | DP-19-V1 |
| TEST/presentation/budget/BudgetLimitSuggestionViewModelTest.java | TN-4 | Vương | DP-19 (29/11/2026) | DP-19-V1 |
| J/core/di/RecurringSuggestionModule.java | XC | Vương | DP-22 (02/12/2026) | DP-22-V1 |

### 3.3. Tệp sẽ bị sửa

Gồm các tệp có sẵn trong Plix-dev và 4 tệp mới ở mục 3.2 được sửa tiếp ở một ngày sau: `J/domain/usecase/transaction/DetectRecurringCandidatesUseCase.java` (tạo DP-5, sửa DP-6), `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` (tạo DP-6, sửa DP-7), `J/core/di/ReminderModule.java` (tạo DP-14, sửa DP-17), `J/data/reminder/ReminderSchedulerImpl.java` (tạo DP-17, sửa DP-18).

| Tệp | Người sửa, ngày, tác vụ |
|---|---|
| J/data/repository/LogoutRepositoryImpl.java | Long DP-1 (11/11/2026) (DP-1-L1); Long DP-9 (19/11/2026) (DP-9-L1) |
| R/navigation/nav_graph.xml | Long DP-1 (11/11/2026) (DP-1-L2); Long DP-7 (17/11/2026) (DP-7-L1); Vương DP-15 (25/11/2026) (DP-15-V1) |
| android/app/build.gradle.kts | Long DP-1 (11/11/2026) (DP-1-L3) |
| R/xml/file_paths.xml | Long DP-2 (12/11/2026) (DP-2-L2) |
| android/app/src/main/AndroidManifest.xml | Long DP-2 (12/11/2026) (DP-2-L2) |
| J/data/remote/api/AuthApiService.java | Vương DP-2 (12/11/2026) (DP-2-V1) |
| J/core/error/ErrorMapper.java | Vương DP-2 (12/11/2026) (DP-2-V2) |
| TEST/core/error/ErrorMapperTest.java | Vương DP-2 (12/11/2026) (DP-2-V2) |
| J/domain/validation/FormValidator.java | Vương DP-2 (12/11/2026) (DP-2-V3) |
| TEST/domain/validation/FormValidatorTest.java | Vương DP-2 (12/11/2026) (DP-2-V3) |
| J/core/auth/AuthManager.java | Vương DP-3 (13/11/2026) (DP-3-V1) |
| J/domain/usecase/transaction/DetectRecurringCandidatesUseCase.java | Vương DP-6 (16/11/2026) (DP-6-V1) |
| TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java | Vương DP-7 (17/11/2026) (DP-7-V1) |
| J/presentation/transaction/AddEditTransactionViewModel.java | Vương DP-7 (17/11/2026) (DP-7-V2) |
| TEST/presentation/transaction/AddEditTransactionViewModelTest.java | Vương DP-7 (17/11/2026) (DP-7-V2) |
| J/presentation/common/ExpandableFabView.java | Long DP-8 (18/11/2026) (DP-8-L1) |
| R/layout/view_expandable_fab.xml | Long DP-8 (18/11/2026) (DP-8-L1) |
| J/presentation/transaction/HomeFragment.java | Long DP-8 (18/11/2026) (DP-8-L1); Long DP-12 (22/11/2026) (DP-12-L1); Vương DP-21 (01/12/2026) (DP-21-V1) |
| J/presentation/transaction/TransactionListFragment.java | Long DP-8 (18/11/2026) (DP-8-L1); Long DP-12 (22/11/2026) (DP-12-L1) |
| J/data/sync/SyncPreferences.java | Long DP-9 (19/11/2026) (DP-9-L1) |
| J/data/sync/SyncWorker.java | Long DP-9 (19/11/2026) (DP-9-L1) |
| J/data/sync/SyncScheduler.java | Long DP-9 (19/11/2026) (DP-9-L2) |
| J/data/repository/SyncRepository.java | Long DP-9 (19/11/2026) (DP-9-L2) |
| J/data/repository/SyncRepositoryImpl.java | Long DP-9 (19/11/2026) (DP-9-L2) |
| J/presentation/sync/SyncStatusViewModel.java | Long DP-10 (20/11/2026) (DP-10-L2) |
| J/presentation/sync/SyncIndicatorMenuProvider.java | Long DP-10 (20/11/2026) (DP-10-L2) |
| J/core/PlixApplication.java | Long DP-11 (21/11/2026) (DP-11-L1); Long DP-18 (28/11/2026) (DP-18-L1) |
| R/layout/fragment_home.xml | Long DP-12 (22/11/2026) (DP-12-L1); Vương DP-21 (01/12/2026) (DP-21-V1) |
| R/layout/fragment_transaction_list.xml | Long DP-12 (22/11/2026) (DP-12-L1) |
| R/layout/fragment_budget_list.xml | Long DP-12 (22/11/2026) (DP-12-L1) |
| R/layout/fragment_goal_list.xml | Long DP-12 (22/11/2026) (DP-12-L1) |
| J/presentation/budget/BudgetListFragment.java | Long DP-12 (22/11/2026) (DP-12-L1); Vương DP-18 (28/11/2026) (DP-18-V1) |
| J/presentation/goal/GoalListFragment.java | Long DP-12 (22/11/2026) (DP-12-L1) |
| R/layout/fragment_login.xml | Vương DP-15 (25/11/2026) (DP-15-V1) |
| J/presentation/auth/LoginFragment.java | Vương DP-15 (25/11/2026) (DP-15-V1) |
| J/core/notification/NotificationHelper.java | Long DP-16 (26/11/2026) (DP-16-L2) |
| R/layout/fragment_settings.xml | Vương DP-16 (26/11/2026) (DP-16-V1); Long DP-19 (29/11/2026) (DP-19-L1) |
| J/presentation/settings/SettingsFragment.java | Vương DP-16 (26/11/2026) (DP-16-V1); Long DP-19 (29/11/2026) (DP-19-L1) |
| J/core/di/ReminderModule.java | Long DP-17 (27/11/2026) (DP-17-L1) |
| J/presentation/analytics/AnalyticsFragment.java | Vương DP-17 (27/11/2026) (DP-17-V1) |
| R/layout/fragment_analytics.xml | Vương DP-17 (27/11/2026) (DP-17-V1) |
| J/data/local/dao/GoalDao.java | Long DP-18 (28/11/2026) (DP-18-L1) |
| J/data/reminder/ReminderSchedulerImpl.java | Long DP-18 (28/11/2026) (DP-18-L1) |
| J/presentation/budget/BudgetAdapter.java | Vương DP-18 (28/11/2026) (DP-18-V1) |
| R/layout/item_budget.xml | Vương DP-18 (28/11/2026) (DP-18-V1) |
| J/presentation/budget/AddEditBudgetFragment.java | Vương DP-19 (29/11/2026) (DP-19-V1) |
| R/layout/fragment_add_edit_budget.xml | Vương DP-19 (29/11/2026) (DP-19-V1) |

Các tệp tài liệu bị sửa nằm ở mục 10.

### 3.4. Tên Android: ID view, đích điều hướng, hành động

| Nhóm | Tên |
|---|---|
| Đích điều hướng mới | `forgotPasswordFragment` (trong `authGraph`), `changePasswordFragment` (trong `settingsGraph`), `receiptScanFragment` (trong `homeGraph`) |
| Hành động điều hướng mới | `action_login_to_forgotPassword`, `action_forgotPassword_to_login` (cùng kiểu đặt tên `action_login_to_register` hiện có trong `authGraph`), `action_settingsFragment_to_changePasswordFragment`, `action_receiptScanFragment_to_addEditTransactionFragment`; Home và Giao dịch điều hướng tới `receiptScanFragment` bằng mã đích `R.id.receiptScanFragment`, không thêm action (cách `TransactionListFragment` đang dùng cho `quickAddNlFragment`) |
| Đối số mới của `addEditTransactionFragment` | `prefillAmount` (long, 0), `prefillType` (string, rỗng), `prefillOccurredAt` (long, 0), `prefillNote` (string, nullable), `prefillCategoryId` (string, nullable), `prefillRecurringDay` (int, 0); giữ `transactionId` |
| fragment_forgot_password.xml | `layoutStepEmail`, `editRecoverEmail`, `buttonSendCode`, `progressSendCode`, `layoutStepCode`, `editRecoveryCode`, `editNewPassword`, `editConfirmNewPassword`, `buttonResetPassword`, `progressResetPassword`, `textResendCode`, `textRecoveryError`, `textBackToLogin` |
| fragment_change_password.xml | `editCurrentPassword`, `editNewPassword`, `editConfirmNewPassword`, `buttonChangePassword`, `progressChangePassword`, `textChangePasswordError` |
| fragment_login.xml (thêm) | `textForgotPassword` |
| fragment_settings.xml (thêm) | `rowChangePassword`; nhóm nhắc nhở `groupReminders`, `rowReminderDaily`, `switchReminderDaily`, `textReminderDailyTime`, `rowReminderRecurring`, `switchReminderRecurring`, `rowReminderGoal`, `switchReminderGoal`, `textReminderHint` |
| fragment_receipt_scan.xml | `buttonCapture`, `buttonPickGallery`, `layoutScanLoading`, `layoutScanError`, `textScanError`, `buttonEnterManually`, `textScanPrivacy` |
| view_expandable_fab.xml (thêm) | `cardFabScanReceipt` |
| fragment_home.xml, fragment_transaction_list.xml, fragment_budget_list.xml, fragment_goal_list.xml (thêm) | `swipeRefresh` |
| fragment_home.xml (thêm) | `cardRecurringSuggestion`, `textRecurringSuggestionTitle`, `textRecurringSuggestionDetail`, `buttonCreateRecurring`, `buttonDismissRecurring` |
| fragment_analytics.xml (thêm) | `cardMonthComparison` cùng các view con (DP_02 mục 5.2) |
| item_budget.xml (thêm) | `textProjection` |
| fragment_add_edit_budget.xml (thêm) | `textLimitSuggestion`, `chipUseLimitSuggestion` |

### 3.5. Khoá lưu trữ, tên công việc, kênh thông báo, hằng số

| Loại | Tên | Giá trị / phạm vi |
|---|---|---|
| SharedPreferences (mới) | `reminder_prefs` | khoá `<userId>_daily_enabled` (boolean), `<userId>_daily_minutes` (int, mặc định 1200), `<userId>_recurring_enabled`, `<userId>_goal_enabled`; xoá theo user khi đăng xuất |
| SharedPreferences (mới) | `recurring_suggestion_prefs` | khoá `dismissed_<userId>` (StringSet các khoá `type\|categoryId`); xoá theo user khi đăng xuất |
| SharedPreferences (thêm khoá) | `sync_prefs` | khoá `last_success_at_<userId>` (long); xoá khi đăng xuất |
| Công việc WorkManager (mới) | `reminder_daily`, `reminder_due` | OneTimeWork duy nhất, tự xếp lịch lượt kế tiếp |
| Công việc WorkManager (dùng lại) | `sync_one_time_worker` | `requestSyncNow()` dùng cùng tên với chính sách KEEP |
| Kênh thông báo (mới) | `reminders` (tên 'Nhắc nhở', IMPORTANCE_DEFAULT) | kênh `budget_warning` giữ nguyên |
| ID thông báo (mới) | 7001 (nhắc hằng ngày), 7002 (giao dịch định kỳ), 7003 (mục tiêu) | ID thông báo ngân sách hiện có là `budget.id.hashCode()` (H15); khả năng trùng với 3 số này là không đáng kể và không ảnh hưởng chức năng |
| Thư mục ảnh tạm | `cacheDir/receipts/receipt_<millis>.jpg` | FileProvider `<cache-path name="receipts" path="receipts/" />` |
| Hằng số | `RESEND_COOLDOWN_MILLIS = 60_000` | ForgotPasswordViewModel |
| Hằng số | thời gian chờ bắt đầu đồng bộ khi kéo: 8.000 ms (`postDelayed(8_000)`) | Fragment gọi `SyncRefreshViewModel.onRefreshTimeout()` (DP_02 mục 6.3) |
| Hằng số | `MIN_INTERVAL_MILLIS = 60_000` | ForegroundSyncObserver |
| Hằng số | `DUE_CHECK_HOUR = 9` | DueReminderWorker |
| Hằng số | `MIN_CONSECUTIVE_MONTHS = 3`, `AMOUNT_TOLERANCE_PERCENT = 10`, `DAY_TOLERANCE_DAYS = 3`, `LOOKBACK_MONTHS = 12` | DetectRecurringCandidatesUseCase |

### 3.6. Mã test, nhánh, commit

| Đối tượng | Quy ước |
|---|---|
| Mã test | `TN<số>-<loại><hai chữ số>` với loại U = unit, I = instrumented, M = thủ công, Q = đo lường; `TNX-` = dùng chung và hồi quy (U, I, R). Mã test hiện có (E1..E25, dòng R-series trong BAO_CAO_KIEM_THU) giữ nguyên, không trùng |
| Nhánh | `dp/long`, `dp/vuong`, `develop`; thẻ đóng băng `freeze-long`, `freeze-vuong` |
| Commit | Tiếng Việt, tiền tố `feat:`, `fix:`, `refactor:`, `chore:`, `docs:` (theo Master Plan); mỗi tác vụ trong DP_04 có commit gợi ý |
| Mốc tích hợp | Trạng thái `develop` tính đến hết ngày DP-N; người tiêu thụ chỉ dùng mốc của ngày DP-(N-2) trở về trước (DP_04 mục 6) |

## 4. Yêu cầu chức năng

Cột theo Master Plan mục 5. Loại: A Explicit, B Necessary Implementation Detail, C Engineering Decision, D Optional, E Out of Scope. Priority: MH (Must Have), SH (Should Have), CH (Could Have), OOS. Trong bộ tài liệu này mọi yêu cầu TN-1..TN-6 là phạm vi bắt buộc của 30 ngày; cột Priority thể hiện mức ưu tiên khi phải cắt (mục 11 và báo cáo cuối): MH là nền tảng của tính năng, SH là chức năng chính, CH là phần mở rộng.

### 4.1. TN-1: Quên mật khẩu và Đổi mật khẩu

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| AUTH-14 | Quên mật khẩu bằng mã 6 chữ số gửi qua email (Supabase Auth). Người dùng nhập email, nhận mã, nhập mã và mật khẩu mới trong app. | A | SH | AuthApiService, AuthManager, ErrorMapper, FormValidator, ForgotPasswordViewModel, ForgotPasswordFragment, LoginFragment | AUTH-01, AUTH-02, AUTH-16 | (1) Trên màn Đăng nhập có liên kết 'Quên mật khẩu?' dẫn tới màn Quên mật khẩu.<br>(2) Bước 1: nhập email hợp lệ rồi bấm 'Gửi mã' thì app gọi POST auth/v1/recover đúng 1 lần và chuyển sang bước 2; email không tồn tại cũng cho cùng kết quả (không lộ email nào đã đăng ký).<br>(3) Bước 2: nhập đúng mã 6 chữ số và mật khẩu mới khớp ô nhập lại thì mật khẩu được đổi; app quay về màn Đăng nhập kèm Snackbar 'Đã đặt lại mật khẩu, vui lòng đăng nhập'.<br>(4) Mã sai hoặc hết hạn thì hiện thông báo 'Mã xác nhận không đúng hoặc đã hết hạn' (qua ErrorMapper), không đổi mật khẩu.<br>(5) Nút 'Gửi lại mã' bị khoá 60 giây sau mỗi lần gửi và hiện số giây còn lại.<br>(6) Mất mạng khi gửi mã hoặc đặt lại thì hiện 'Không có kết nối mạng', các ô nhập giữ nguyên nội dung. |
| AUTH-15 | Đổi mật khẩu cho người dùng đã đăng nhập: hàng 'Đổi mật khẩu' trong Cài đặt, nhập mật khẩu hiện tại, mật khẩu mới và nhập lại. | A | SH | SettingsFragment, ChangePasswordViewModel, ChangePasswordFragment, AuthManager, AuthApiService | AUTH-04, AUTH-16 | (1) Cài đặt có hàng 'Đổi mật khẩu' mở màn Đổi mật khẩu.<br>(2) Mật khẩu hiện tại sai thì báo 'Email hoặc mật khẩu không đúng' và không gọi PUT auth/v1/user.<br>(3) Mật khẩu mới trùng mật khẩu hiện tại thì báo 'Mật khẩu mới phải khác mật khẩu hiện tại' ngay trên máy, không gọi mạng.<br>(4) Đổi thành công thì Snackbar 'Đã đổi mật khẩu', người dùng vẫn đăng nhập và đồng bộ vẫn chạy bình thường.<br>(5) Mất mạng thì hiện 'Không có kết nối mạng' và không đổi gì. |
| AUTH-16 | Luồng quên/đổi mật khẩu không lưu phiên đăng nhập ngoài ý muốn, không ghi log mật khẩu hoặc mã xác nhận, mọi lỗi đi qua ErrorMapper. | B | MH | AuthManager (không gọi saveSession cho luồng đặt lại), ErrorMapper, Timber | SEC-08 | (1) Sau khi đặt lại mật khẩu xong, AuthManager.isLoggedIn() vẫn là false nếu trước đó chưa đăng nhập (EncryptedTokenStore không bị ghi).<br>(2) Quét logcat trong lúc chạy cả hai luồng không thấy mật khẩu, mã 6 chữ số, access token.<br>(3) Mọi thông báo lỗi hiển thị lấy từ ErrorMapper, không hiện mã HTTP hay chuỗi thô của Supabase. |

### 4.2. TN-2: Quét hoá đơn (OCR trên thiết bị)

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| AI-08 | Quét hoá đơn: chụp hoặc chọn ảnh, ML Kit Text Recognition chạy trên thiết bị, trích tổng tiền, ngày và tên cửa hàng, điền sẵn form Thêm giao dịch để người dùng xác nhận. | A | SH | ReceiptScanFragment, ReceiptScanViewModel, ReceiptRepository, MlKitReceiptOcrEngine, ReceiptTextParser, ExpandableFabView | FIN-01, AI-13, FIN-20, SEC-10 | (1) FAB ở Home và Giao dịch có mục 'Quét hoá đơn' (hiện cả khi offline).<br>(2) Chụp hoặc chọn ảnh xong, app hiện trạng thái đang đọc rồi mở form Thêm giao dịch với số tiền, ngày, ghi chú (tên cửa hàng) đã điền sẵn; loại mặc định 'expense'.<br>(3) App không tự lưu giao dịch; chỉ khi người dùng bấm 'Lưu giao dịch' mới ghi vào Room (AI-11).<br>(4) Không đọc được số tiền thì hiện 'Không đọc được số tiền trên hoá đơn' và nút 'Nhập tay' mở form trống.<br>(5) Quét hoạt động khi tắt mạng (sau khi mô hình ML Kit đã sẵn sàng).<br>(6) Không dùng endpoint /parse-nl cho hoá đơn. |
| AI-13 | Quy tắc trích xuất từ văn bản hoá đơn dựa trên chữ số và từ khoá không phụ thuộc dấu tiếng Việt: dòng TỔNG CỘNG / THANH TOÁN / TOTAL cho tổng tiền, định dạng ngày dd/MM/yyyy, tên cửa hàng ở các dòng đầu. | B | MH | ReceiptTextParser, ReceiptParseResult (domain/usecase/ocr, Java thuần) | AI-08 | (1) Với 4 bộ dữ liệu cố định HD1 đến HD4 trong DP_02 mục 2.7, ReceiptTextParser trả đúng kết quả đã tính tay (135.000; 18.000; 147.000; 45.000 kèm cờ 'chưa chắc chắn').<br>(2) Từ khoá khớp không phân biệt hoa thường và dấu (TỔNG CỘNG, Tong cong, TONG CÔNG đều nhận).<br>(3) Dòng tạm tính, giảm giá, tiền khách đưa, tiền thừa không bao giờ được chọn làm tổng.<br>(4) Ngày ngoài khoảng cho phép của FormValidator.validateOccurredAt (quá 5 năm trước hoặc sau hết năm hiện tại) thì bỏ qua. |
| AI-14 | Tên cửa hàng được điền vào ô ghi chú; gợi ý danh mục đi qua cơ chế /categorize hiện có của form và bị ẩn khi offline. | B | SH | AddEditTransactionViewModel.setNote (có sẵn), AiRepository.categorize (có sẵn) | AI-08, AI-10, FIN-20 | (1) Khi form mở từ Quét hoá đơn có ghi chú điền sẵn và đang online, form gửi /categorize sau độ trễ 500 ms của cơ chế gõ ghi chú hiện có và khối gợi ý danh mục hiện khi có phản hồi, như khi người dùng gõ ghi chú.<br>(2) Offline thì khối gợi ý danh mục không hiện và form vẫn nhập tay bình thường (AI-10).<br>(3) Chỉ chuỗi tên cửa hàng được gửi đi trong trường note của /categorize; không gửi ảnh, không gửi toàn bộ văn bản hoá đơn. |
| SEC-10 | Ảnh hoá đơn không rời thiết bị, ảnh tạm được xoá sau khi dùng, nội dung hoá đơn không bị ghi log. | B | MH | ReceiptImageStore, file_paths.xml, ReceiptScanViewModel, PlixApplication | SEC-06, SEC-08, AI-08 | (1) Theo dõi mạng trong lúc quét (Network Inspector) chỉ thấy tối đa 1 request /categorize chứa chuỗi tên cửa hàng, không có request nào mang ảnh.<br>(2) Ảnh chụp lưu ở cache/receipts và bị xoá khi OCR xong, khi huỷ, khi ViewModel bị huỷ, và các tệp sót bị xoá khi app khởi động.<br>(3) Ảnh chọn từ thư viện không bị sao chép và không bị xoá.<br>(4) Timber và Log không ghi văn bản hoá đơn, số tiền đọc được hay tên cửa hàng. |

### 4.3. TN-3: Nhắc nhở thông minh

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| FIN-10 | Nhắc ghi chép hằng ngày vào giờ người dùng chọn. | A | SH | ReminderScheduler, DailyReminderWorker, ComputeNextTriggerUseCase, NotificationHelper, SettingsFragment | FIN-13 | (1) Bật công tắc 'Nhắc ghi chép hằng ngày' và chọn giờ thì có đúng 1 lượt nhắc được xếp lịch cho lần tới của giờ đó.<br>(2) Đến giờ, thông báo 'Hôm nay bạn đã ghi chi tiêu chưa?' xuất hiện; chạm vào mở app.<br>(3) Sau mỗi lượt chạy, lượt kế tiếp được xếp lịch lại theo đồng hồ hiện tại (không trôi tích luỹ).<br>(4) Màn Cài đặt ghi rõ giờ nhắc có thể trễ vài phút tuỳ hệ thống. |
| FIN-11 | Nhắc giao dịch định kỳ sắp đến hạn (1 ngày trước ngày đến hạn). | A | SH | DueReminderWorker, FindUpcomingRecurringDueUseCase, TransactionDao.getActiveRecurringTemplates | FIN-02, FIN-13 | (1) Có mẫu định kỳ MONTHLY:9 và hôm nay là 08/11/2026 thì lúc 09:00 có thông báo về giao dịch đó; hôm nay 09/11 hoặc 10/11 thì không.<br>(2) Mẫu ngày 31 trong tháng 30 ngày nhắc vào ngày 29; mẫu ngày 29, 30, 31 trong tháng 2 không nhuận nhắc vào ngày 27.<br>(3) Chỉ xét mẫu của người dùng hiện tại, bỏ qua mẫu đã xoá và giao dịch do Worker sinh ra. |
| FIN-12 | Nhắc mục tiêu tiết kiệm sắp đến hạn (còn 7 ngày và còn 1 ngày). | A | SH | DueReminderWorker, FindGoalsNearDeadlineUseCase, GoalStatusUseCase | FIN-13 | (1) Mục tiêu chưa đạt có hạn còn đúng 7 ngày hoặc đúng 1 ngày thì lúc 09:00 có thông báo; còn 4 ngày thì không.<br>(2) Mục tiêu đã đạt, đã xoá, đã quá hạn, hoặc của người dùng khác thì không nhắc. |
| FIN-13 | Cấu hình nhắc nhở theo người dùng: công tắc bật/tắt, quyền thông báo, xoá khi đăng xuất, tách riêng giữa nhiều tài khoản trên một máy. | B | MH | ReminderPreferences, ReminderSettingsViewModel, SettingsFragment, fragment_settings.xml, UserSessionCleaner | NF-11, FIN-06b | (1) Mặc định cả 3 công tắc tắt; bật công tắc khi chưa có quyền POST_NOTIFICATIONS thì hiện banner quyền có sẵn của Cài đặt.<br>(2) Tắt công tắc thì lịch tương ứng bị huỷ ngay (không còn thông báo).<br>(3) Đăng xuất xoá cấu hình của người dùng đó và huỷ cả 2 lịch; đăng nhập tài khoản khác thấy cả 3 công tắc tắt.<br>(4) Cấu hình lưu theo user_id, tài khoản B không đọc được cấu hình tài khoản A. |

### 4.4. TN-4: Thống kê so sánh và gợi ý ngân sách

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| FIN-14 | Thẻ so sánh chi tiêu theo danh mục: tháng này (từ ngày 1 đến hôm nay) so với cùng kỳ tháng trước. | A | SH | CompareMonthlyExpenseUseCase, MonthComparisonViewModel, AnalyticsFragment, AggregateAnalyticsUseCase | FIN-01, AI-12 | (1) Với bộ dữ liệu cố định T4-1 trong DP_02 mục 5.5, thẻ cho Ăn uống tăng 100.000đ (+25%), Di chuyển giảm 50.000đ (-33%), tổng tăng 50.000đ (+9%).<br>(2) Danh mục chưa có chi tiêu tháng trước hiện 'mới' thay cho phần trăm.<br>(3) Thẻ ghi rõ 'Thống kê từ dữ liệu của bạn, không phải AI'.<br>(4) Hoạt động offline, không gọi backend; chỉ tính giao dịch của người dùng hiện tại. |
| FIN-15 | Cảnh báo 'dự kiến chạm hạn mức vào ngày X' từ nhịp chi tiêu hiện tại của ngân sách tháng này. | A | SH | ProjectBudgetExhaustionUseCase, BudgetProjectionViewModel, BudgetAdapter, CalculateBudgetProgressUseCase | FIN-06, AI-12 | (1) Hạn mức 3.000.000đ, hôm nay ngày 10, đã chi 2.000.000đ thì hiện 'Dự kiến chạm hạn mức vào ngày 15/11'.<br>(2) Trước ngày thứ 7 của tháng, hoặc khi đã chi bằng 0, hoặc khi đã vượt hạn mức, hoặc khi ngày dự kiến không nhỏ hơn số ngày của tháng thì không hiện.<br>(3) Chỉ hiện cho ngân sách của tháng hiện tại; dòng chữ ghi rõ là ước tính theo thống kê, không phải AI. |
| FIN-16 | Gợi ý hạn mức khi tạo ngân sách bằng trung bình chi tiêu của tối đa 3 tháng liền trước kỳ ngân sách. | A | SH | SuggestBudgetLimitUseCase, BudgetLimitSuggestionViewModel, AddEditBudgetFragment, fragment_add_edit_budget.xml | FIN-06, AI-12 | (1) Tháng 8, 9, 10 lần lượt chi 3.000.000, 4.000.000, 5.000.000 thì kỳ 11/2026 gợi ý 4.000.000đ.<br>(2) Chỉ có tháng 9 chi 4.000.000 và tháng 10 chi 2.001.000 thì gợi ý (4.000.000 + 2.001.000) / 2 = 3.000.500 làm tròn đến nghìn là 3.001.000đ.<br>(3) Không có dữ liệu thì không hiện gợi ý.<br>(4) Bấm gợi ý chỉ điền vào ô hạn mức, người dùng vẫn phải bấm Lưu; ngân sách tổng dùng tổng chi, ngân sách danh mục dùng chi của danh mục đó. |

### 4.5. TN-5: Kéo để làm mới và đồng bộ

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| SYNC-10 | Kéo để làm mới ở các màn danh sách phù hợp (Home, Giao dịch, Ngân sách, Mục tiêu) để kích hoạt đồng bộ. | A | SH | SwipeRefreshLayout, SyncRefreshViewModel, SyncScheduler.requestSyncNow, SyncRepository | SYNC-03, SYNC-04 | (1) Kéo xuống ở 4 màn trên thì vòng quay hiện cho tới khi đồng bộ kết thúc (hoặc tối đa 8 giây khi không bắt đầu được).<br>(2) Thành công thì Snackbar 'Đã đồng bộ'; lỗi thì Snackbar với nội dung lỗi từ SyncPreferences; offline thì 'Không có mạng, dữ liệu sẽ đồng bộ khi có mạng'.<br>(3) Kéo nhiều lần liên tiếp chỉ tạo 1 lượt đồng bộ; không huỷ lượt đang chạy.<br>(4) Màn Phân tích không có kéo để làm mới. |
| SYNC-11 | Tự đồng bộ khi app quay lại foreground, có giới hạn tần suất qua debounce hiện có. | A | SH | ForegroundSyncObserver, PlixApplication, SyncScheduler.requestSync, SyncLock | SYNC-03 | (1) Đưa app xuống nền rồi mở lại sau hơn 60 giây thì có đúng 1 lượt đồng bộ (qua requestSync có debounce 3 giây).<br>(2) Mở lại trong vòng 60 giây hoặc khi chưa đăng nhập thì không có lượt mới.<br>(3) Xoay màn hình không kích hoạt đồng bộ.<br>(4) Luồng đăng xuất (Master Plan 18.5) và con trỏ/tombstone không bị ảnh hưởng. |
| SYNC-12 | Hiển thị 'Đồng bộ lần cuối: …' trong hộp thoại Trạng thái đồng bộ. | A | SH | SyncPreferences, SyncWorker, SyncRepository, SyncStatusViewModel, SyncIndicatorMenuProvider, LastSyncFormatter | SYNC-03 | (1) Hộp thoại ở cả 3 trạng thái (IDLE, SYNCING, ERROR) có thêm dòng 'Đồng bộ lần cuối: 14:05 08/11/2026' theo múi giờ thiết bị.<br>(2) Chưa có lần đồng bộ thành công nào thì ghi 'Đồng bộ lần cuối: chưa có'.<br>(3) Giá trị lưu theo user_id và bị xoá khi đăng xuất; chỉ ghi khi cả chu kỳ đẩy và kéo thành công. |

### 4.6. TN-6: Gợi ý giao dịch định kỳ từ lịch sử

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| FIN-17 | Phát hiện giao dịch lặp hằng tháng từ lịch sử và hỏi 'Tạo giao dịch định kỳ?'. | A | SH | DetectRecurringCandidatesUseCase, RecurringSuggestionViewModel, HomeFragment, fragment_home.xml | FIN-02, FIN-19 | (1) Với 20 bộ dữ liệu cố định BD1 đến BD20 trong DP_02 mục 7.4, use case trả đúng ứng viên (hoặc không có ứng viên) như đã tính tay.<br>(2) Loại trừ: giao dịch đã xoá, của người dùng khác, do Worker sinh (recurrenceParentId khác null), nhóm đã có mẫu định kỳ cùng loại và danh mục, giao dịch không có danh mục.<br>(3) Ngày trong tháng tính theo múi giờ thiết bị; ngày 31 ở tháng ngắn không làm đứt chuỗi.<br>(4) Thẻ gợi ý ở Home hiện tối đa 1 ứng viên cùng lúc và không gọi mạng. |
| FIN-18 | Chấp nhận gợi ý mở form Thêm giao dịch với công tắc định kỳ bật sẵn theo quy tắc MONTHLY:<ngày>. | A | SH | HomeFragment, AddEditTransactionViewModel (prefill), TransactionPrefillArgs | FIN-17, FIN-20, FIN-02 | (1) Bấm 'Tạo' mở form với số tiền, loại, danh mục, ghi chú điền sẵn, công tắc định kỳ bật và ngày lặp bằng ngày của gợi ý.<br>(2) Ngày giao dịch điền sẵn là lần đến hạn kế tiếp; nếu lần đó sang năm sau (vượt giới hạn của FormValidator) thì dùng hôm nay.<br>(3) Chỉ khi bấm 'Lưu giao dịch' mới tạo mẫu định kỳ (AddTransactionUseCase có sẵn). |
| FIN-19 | Ghi nhớ 'Bỏ qua gợi ý' theo từng người dùng. | A | SH | RecurringSuggestionPreferences, RecurringSuggestionViewModel, UserSessionCleaner | NF-11 | (1) Bấm 'Bỏ qua' thì thẻ biến mất và không hiện lại cho cùng loại và danh mục sau khi mở lại app.<br>(2) Tài khoản khác trên cùng máy vẫn thấy gợi ý đó.<br>(3) Đăng xuất xoá danh sách đã bỏ qua của người dùng đó. |

### 4.7. XC: Hợp đồng dùng chung và quy trình

| ID | Requirement | Loại | Priority | Component | Dependency | Acceptance Criteria |
|---|---|---|---|---|---|---|
| FIN-20 | Form Thêm giao dịch nhận dữ liệu điền sẵn qua các đối số điều hướng đã cố định (dùng chung cho TN-2 và TN-6). | B | MH | TransactionPrefillArgs, nav_graph.xml, AddEditTransactionViewModel, AddEditTransactionFragment | FIN-01 | (1) Mở form không có đối số prefill thì hành vi y hệt hiện tại (AddEditTransactionViewModelTest hiện có vẫn đạt).<br>(2) Mở form với prefillAmount, prefillType, prefillOccurredAt, prefillNote, prefillCategoryId, prefillRecurringDay thì các trường tương ứng được điền, kể cả sau xoay màn hình và process death.<br>(3) Chế độ sửa (có transactionId) bỏ qua mọi đối số prefill.<br>(4) prefillNote khác rỗng kích hoạt cơ chế gợi ý danh mục hiện có đúng 1 lần. |
| NF-11 | Mọi cấu hình mới theo người dùng bị dọn khi đăng xuất qua một điểm chung (UserSessionCleaner), mỗi tính năng tự đăng ký bộ dọn của mình. | B | MH | UserSessionCleaner, UserSessionCleaners, SessionCleanerModule, LogoutRepositoryImpl | AUTH-11, SYNC-07 | (1) Khi đăng xuất, mọi UserSessionCleaner đã đăng ký đều được gọi đúng 1 lần với user_id đang đăng xuất.<br>(2) Một bộ dọn ném lỗi không làm hỏng các bộ dọn khác và không chặn đăng xuất.<br>(3) Luồng đăng xuất hiện có (kiểm tra pending, đồng bộ cuối 10 giây, xác nhận, xoá dữ liệu) giữ nguyên thứ tự. |
| NF-12 | Mỗi ngày app build và chạy được; có ngày/giờ riêng cho sửa lỗi và hồi quy, chạy lại toàn bộ test, build release R8, cập nhật tài liệu hiện có, tập demo và đóng băng. | C | MH | Quy trình DP_04, DP_03 mục 7 | NF-03, NF-04 | (1) Cuối mỗi ngày DP-n: build debug thành công và app mở được (Master Plan 27.2).<br>(2) Trước đóng băng: unit test Android, test instrumented, pytest backend chạy lại và ghi kết quả; build release R8 cài được và chạy 6 tính năng.<br>(3) Các tài liệu liệt kê ở DP_01 mục 10 được cập nhật đúng ngày đã định. |


## 5. Ràng buộc phi chức năng áp dụng

| Ràng buộc | Nội dung áp dụng cho 6 tính năng | Nguồn |
|---|---|---|
| Kiến trúc | Java; XML với findViewById; MVVM: Fragment chỉ hiển thị; ViewModel không gọi DAO hoặc Retrofit trực tiếp; Repository trả `Result<T>`; ViewModel phơi `LiveData<UiState<T>>`; use case là Java thuần; việc nền qua `AppExecutors`; Entity dùng làm Domain model; Hilt cho DI | Master Plan (kiến trúc); H01-H02, H24 |
| Room và đồng bộ | Room giữ phiên bản 1 (không đổi schema), định dạng đồng bộ không đổi; con trỏ kéo và tombstone giữ nguyên | Master Plan SYNC; H13 |
| Giao diện | Chỉ dùng token màu, dimen, style hiện có; không đổi `android:id` mà Java đang dùng; `contentDescription` cho điều khiển chỉ có biểu tượng; vùng chạm tối thiểu 48dp (`@dimen/touch_target_min`); số tiền dạng '45.000đ'; `imeAction=Done` ở ô cuối; Snackbar sau khi thành công; đủ trạng thái Loading, Empty, Error, Offline | Master Plan mục 10.1; KE_HOACH_SPRINT_UI.md mục 7; plix-ui-design.html |
| Bảo mật SEC-08 | Không ghi log mật khẩu, token, mã xác nhận, nội dung hoá đơn; gửi tối thiểu dữ liệu lên backend; user_id lấy từ token; token chỉ trong `EncryptedTokenStore`; ảnh hoá đơn không rời thiết bị (SEC-10 mới) | Master Plan SEC-06, SEC-08; SECURITY_REVIEW.md |
| Trung thực thuật ngữ | Chỉ nhãn 'AI' cho phần thật sự dùng mô hình; TN-4 gọi là thống kê; OCR là 'đọc chữ trên thiết bị'; không nêu số độ chính xác trước khi đo | Master Plan AI-12, CLOUD-05 |
| Hành vi offline | Mỗi tính năng ghi rõ ở DP_02: TN-1 cần mạng; TN-2 chạy offline sau khi mô hình sẵn sàng, gợi ý danh mục ẩn khi offline (AI-10); TN-3, TN-4, TN-6 hoàn toàn cục bộ; TN-5 báo offline rõ ràng | Master Plan AI-10 |
| Đa tài khoản | Mọi use case mới lọc theo `AuthManager.getCurrentUserId()`; cấu hình theo user; bộ dọn theo user khi đăng xuất (NF-11) | H09; NF-11 |
| Definition of Done mỗi ngày | Mã xong trong phạm vi, build thành công, test liên quan đạt, không crash, commit rõ ràng, tài liệu cập nhật; app biên dịch và chạy được mỗi ngày | Master Plan mục 27.2 |
| Giữ logic hiện có | Giữ nguyên logic use case hiện có; chỉ thêm lớp mới hoặc mở rộng tối thiểu có lý do (mục 8) | Yêu cầu của nhóm |

## 6. Trạng thái màn hình theo tính năng

Loading / Empty / Error / Offline theo Master Plan mục 10.1. 'Không áp dụng' kèm lý do khi trạng thái không có nghĩa.

| Màn hình | Loading | Empty | Error | Offline |
|---|---|---|---|---|
| TN-1 Quên mật khẩu | Nút 'Gửi mã' và 'Đặt lại mật khẩu' hiện ProgressBar, khoá nhập | Không áp dụng (màn nhập liệu, không có danh sách) | `textRecoveryError` hiện thông báo từ ErrorMapper | Hiện 'Không có kết nối mạng', giữ nguyên nội dung ô |
| TN-1 Đổi mật khẩu | `progressChangePassword` và khoá nút | Không áp dụng | `textChangePasswordError` | 'Không có kết nối mạng', không đổi gì |
| TN-2 Quét hoá đơn | `layoutScanLoading` 'Đang đọc hoá đơn' | Không áp dụng (màn chọn nguồn ảnh) | `layoutScanError`: 'Không đọc được số tiền trên hoá đơn' hoặc lỗi engine, kèm 'Nhập tay' | Quét vẫn chạy; khi mô hình chưa tải xong hiện lỗi engine kèm 'Nhập tay' (CXM-08); không có gợi ý danh mục (AI-10) |
| TN-3 Nhắc nhở (Cài đặt) | Không áp dụng (đọc SharedPreferences tức thì) | Không áp dụng (công tắc luôn có giá trị) | Banner quyền thông báo `groupNotificationPermission` khi thiếu quyền | Không áp dụng (không dùng mạng) |
| TN-4 Thẻ so sánh | Skeleton của màn Phân tích hiện có | 'Chưa đủ dữ liệu để so sánh' khi cả hai cửa sổ không có chi | Thẻ ẩn, không chặn các thẻ khác | Hoạt động bình thường (dữ liệu cục bộ) |
| TN-4 Dự báo ngân sách | Dòng ẩn cho tới khi có kết quả | Không có dòng khi chưa đủ 7 ngày hoặc không có dự báo | Dòng ẩn | Hoạt động bình thường |
| TN-4 Gợi ý hạn mức | Chip ẩn | Chip ẩn khi không có tháng nào có chi | Chip ẩn | Hoạt động bình thường |
| TN-5 Kéo để làm mới | Vòng quay của `SwipeRefreshLayout` | Không áp dụng (không đổi trạng thái rỗng sẵn có của từng màn) | Snackbar lỗi kèm nội dung lỗi đồng bộ | Snackbar 'Không có mạng, dữ liệu sẽ đồng bộ khi có mạng', không quay |
| TN-6 Thẻ gợi ý định kỳ | Thẻ ẩn trong lúc tính | Thẻ ẩn khi không có ứng viên | Thẻ ẩn (không báo lỗi vì là gợi ý phụ) | Hoạt động bình thường (dữ liệu cục bộ) |

## 7. Quyết định cần chốt

Kế hoạch (DP_02 đến DP_04) dùng phương án đề xuất. Nếu nhóm chọn phương án khác, các mục ảnh hưởng ghi ở cột cuối cần làm lại.

| Mã | Câu hỏi | Phương án kế hoạch dùng | Tác vụ và test bị ảnh hưởng |
|---|---|---|---|
| Q1 | Mô hình ML Kit: gói kèm app (`com.google.mlkit:text-recognition:16.0.1`, khoảng 4 MB mỗi ngôn ngữ mỗi kiến trúc) hay mô hình tải qua Google Play services (`com.google.android.gms:play-services-mlkit-text-recognition:19.0.2`, khoảng 260 KB) | Dùng bản qua Google Play services kèm khai báo `com.google.mlkit.vision.DEPENDENCIES = ocr` trong Manifest để tải khi cài; lý do: nhẹ hơn, và không mâu thuẫn với AI-09 vì OCR là đọc chữ chứ không phải mô hình dự đoán chạy trên máy (mục 8 dòng M1) | DP_02 mục 2.5; DP-1-L3; TN2-M01..M03; CXM-08 |
| Q2 | Cách chụp ảnh: Intent hệ thống (`ActivityResultContracts.TakePicture`) cộng chọn ảnh (`PickVisualMedia`) hay CameraX | Dùng Intent hệ thống và photo picker, không khai báo quyền CAMERA, thêm `uses-feature camera required=false`; lý do: không thêm thư viện, không cần xin quyền; CẦN XÁC MINH trên thiết bị rằng không cần CAMERA (CXM-09) | DP_02 mục 2.2; DP-8-L2; TN2-M01 |
| Q3 | Nếu CXM-09 cho thấy bắt buộc quyền CAMERA hoặc Intent không hoạt động | Chuyển sang CameraX (phương án B ở DP_02 mục 2.5); việc này tốn thêm giờ và phải dùng khối dự phòng DP-9-L4 | DP-8-L2, DP-9-L4 |
| Q4 | Thống kê so sánh tháng: so cùng kỳ (từ ngày 1 đến ngày hôm nay của hai tháng) hay so cả tháng | So cùng kỳ (like-for-like), cắt ở `min(ngày hôm nay, số ngày tháng trước)`, chú thích 'Từ 01 đến 08/11 so với 01 đến 08/10'; lý do: so tháng đang dở với tháng đủ ngày sẽ luôn ra 'giảm' | DP_02 mục 5.4; TN4-U01, U03 |
| Q5 | Bản sinh cùng tháng với mẫu định kỳ (hành vi hiện có của Worker, mục 8 dòng M7) | Phương án A: giữ Worker nguyên, ngày điền sẵn là ngày đến hạn kế tiếp, ghi nhận hành vi bằng TN6-M03. Phương án B: sửa tối thiểu Worker để không sinh bản trong tháng của mẫu (rủi ro cho 17 test của `RecurringTransactionWorkerTest` và 3 test khác). Chọn A | DP_02 mục 7.3; TN6-M03 |
| Q6 | Khoá bỏ qua gợi ý định kỳ: theo `type\|categoryId` (thô) hay theo từng giao dịch cụ thể | Theo `type\|categoryId`; lý do: đơn giản, đủ cho 'bỏ qua chuỗi này', không cần lưu số tiền và ngày; hạn chế: bỏ qua nhầm thì chỉ hết bằng cách đăng xuất hoặc xoá dữ liệu ứng dụng | DP_02 mục 7.5; TN6-U18, U28 |
| Q7 | Quên mật khẩu bằng liên kết email và deep link hay bằng mã 6 chữ số nhập trong app | Mã 6 chữ số; lý do ở DP_02 mục 1 (Quyết định thiết kế); phải sửa mẫu email 'Reset password' của Supabase thành `{{ .Token }}` (CXM-01); nếu CXM-01 không làm được thì quay về phương án liên kết (tốn thêm giờ, ngoài kế hoạch) | DP_02 mục 1.1; DP-1-V1; AUTH-14 |
| Q8 | Độ dài mật khẩu tối thiểu của Supabase (Sprint UI Câu hỏi 1 chưa chốt) | `validateNewPassword` không kiểm tra độ dài ở app (như màn Đăng ký hiện có, Supabase quyết định); CXM-05 đo giá trị thật để kiểm chứng hint 'tối thiểu 8 ký tự'; nếu khác 8, người dùng quyết định có đổi hint hay không | DP-1-V1, DP-2-V3; TN1-U05 |

## 8. Mâu thuẫn phát hiện

Mỗi dòng ghi nguồn A nói gì, nguồn B nói gì, và cách xử lý trong kế hoạch. Không dòng nào được chọn ngầm.

| Mã | Nguồn A nói | Nguồn B nói | Cách xử lý |
|---|---|---|---|
| M1 | Master Plan AI-09 (dòng 92): 'Toàn bộ predict là API call có JWT, không lưu/chạy model trên thiết bị'; MA_TRAN dòng 57 ghi 'Đã làm' | Yêu cầu của nhóm: OCR bằng ML Kit chạy trên thiết bị | Giữ hai điều đồng thời: AI-09 nói về mô hình dự đoán danh mục của Plix; ML Kit chỉ đọc chữ. Chọn mô hình tải qua Google Play services (Q1) để không bị hiểu là đóng gói mô hình trong app. Ghi chú vào MA_TRAN_TRUY_VET dòng AI-09 (DP-23-L2) |
| M2 | Master Plan mục 16.6 (dòng 818) và AI_WORKING_PLAN mục 7.6 (dòng 677-679): OCR 'tái sử dụng NLP Parser' để trích số tiền | Yêu cầu của nhóm: không dùng `/parse-nl` cho hoá đơn | Làm theo yêu cầu của nhóm: quy tắc riêng `ReceiptTextParser` (AI-13); chỉ tên cửa hàng đi qua `/categorize` như ghi chú thường |
| M3 | Master Plan mục 9 (dòng 236): 'Deep link: không cần trong MVP (không có yêu cầu nguồn), không thêm' | Quên mật khẩu bằng email thông thường dựa vào liên kết deep link | Chọn mã 6 chữ số nhập trong app (Q7), phù hợp M3; Manifest không thêm intent-filter |
| M4 | KE_HOACH_SPRINT_UI.md mục 6 (dòng 116): 'Màn Quên mật khẩu: Không làm — nằm trong danh sách nếu còn thời gian, không có backend' | Yêu cầu của nhóm: TN-1 làm Quên mật khẩu và Đổi mật khẩu | TN-1 thay thế mục đó; ghi vào KE_HOACH_SPRINT_UI.md không nằm trong danh sách tài liệu được sửa, nên ghi nhận ở MA_TRAN_TRUY_VET (AUTH-14) và README |
| M5 | docs/MA_TRAN_TRUY_VET.md dòng 39 và 56: AUTH-14 'Quên mật khẩu qua email' và AI-08 'OCR hoá đơn' đều 'Không làm (Could Have)' | TN-1 và TN-2 hiện thực hoá hai mã này | Cập nhật thành 'Đã làm' kèm mã nguồn và test ở DP-23-L2 |
| M6 | KE_HOACH_SPRINT_UI.md mục 7: chỉ Long sửa `nav_graph.xml` và `MainActivity`, chỉ Vương sửa component dùng chung | Kế hoạch này cần cả hai sửa `nav_graph.xml`, màn Cài đặt, Home | Sprint UI đã xong; áp dụng bảng sở hữu mới ở DP_02 mục 4.1 (mỗi tệp chung có chủ và ngày sửa riêng, không ai sửa cùng tệp cùng ngày) |
| M7 | docs/MA_TRAN_TRUY_VET.md (FIN-02) và mô tả giao dịch định kỳ: mỗi kỳ một giao dịch | `RecurringTransactionWorker.generateMissingInstancesForTemplate` (dòng 70-89, gọi `firstMissingPeriod` ở dòng 91) luôn sinh bản trong chính tháng của mẫu, không kiểm tra ngày không vượt quá hôm nay, nên mẫu và bản sinh cùng tháng | Chọn Q5 phương án A: không sửa Worker, ghi nhận bằng TN6-M03; ngày điền sẵn là ngày đến hạn kế tiếp |
| M8 | Master Plan: dữ liệu theo user_id | DAO không lọc theo user (H09) và hết phiên không xoá dữ liệu | Mọi use case mới nhận `userId` và lọc; cấu hình theo user; bộ dọn `UserSessionCleaner` khi đăng xuất (NF-11) |
| M9 | `FormValidator.validateOccurredAt` cho phép ngày tới hết năm hiện tại | Ngày đến hạn kế tiếp của gợi ý tháng 12 rơi sang tháng 1 năm sau | `RecurringPrefillDateCalculator` dùng hôm nay khi kết quả sang năm khác (TN6-U25, TN6-M04) |
| M10 | Master Plan (dòng 476 và 1072): JWT ký HS256 với `SUPABASE_JWT_SECRET` | docs/HUONG_DAN_TRIEN_KHAI.md mục 2.4 (dòng 56-62): backend chỉ chấp nhận JWT ký ES256 lấy khoá từ JWKS của Supabase | Ngoài phạm vi 6 tính năng (backend không đổi); chỉ ghi nhận để người đọc không nhầm; không sửa tài liệu nào vì việc này |
| M11 | Master Plan: chuỗi giao diện cần tách (nếu có) | `strings.xml` chỉ có `app_name`, toàn bộ chuỗi viết thẳng (H27) | Không có tài liệu nào bắt buộc dùng `strings.xml`; màn mới theo cách hiện có |
| M12 | Sprint UI Câu hỏi 1: độ dài mật khẩu tối thiểu chưa chốt | TN-1 cần biết hint 'tối thiểu 8 ký tự' đúng hay sai | CXM-05 đo ở DP-1-V1; `validateNewPassword` không kiểm tra độ dài (như màn Đăng ký), hint lấy từ màn Đăng ký; nếu giá trị đo khác 8 thì người dùng quyết định |
| M13 | Supabase mặc định gửi tối đa 2 email mỗi giờ (nhà cung cấp email tích hợp) | Cả hai cách quên mật khẩu đều cần email, và kiểm thử TN1-M01..M05 gửi nhiều email | Ghi vào rủi ro R3; dùng ít tài khoản thử, chạy các ca gửi mã tuần tự, TN1-M04 và M05 chạy sau khi hết giới hạn (DP-16-V2); CXM-06 xác minh cấu hình SMTP |

## 9. Ma trận truy vết

Yêu cầu -> mục thiết kế -> tác vụ theo ngày -> test. Mỗi yêu cầu có ít nhất một tác vụ triển khai và một test; tác vụ liệt kê theo mã trong DP_04 mục 3.

| Yêu cầu | Mục thiết kế | Tác vụ (DP_04) | Test (DP_03) |
|---|---|---|---|
| AUTH-14 | DP_02 mục 1.1 đến 1.6 | DP-1-V1, DP-2-V1, DP-2-V3, DP-3-V1, DP-4-V1, DP-14-V1, DP-15-V1, DP-16-V2 | TN1-M01, TN1-M02, TN1-M03, TN1-M04, TN1-M05, TN1-M06, TN1-U01, TN1-U03, TN1-U04, TN1-U05, TN1-U06, TN1-U07, TN1-U08, TN1-U09, TN1-U10, TN1-U11, TN1-U12 |
| AUTH-15 | DP_02 mục 1.1 đến 1.6 | DP-1-V1, DP-2-V1, DP-2-V3, DP-3-V1, DP-10-V1, DP-15-V1, DP-15-V2, DP-16-V1, DP-16-V2 | TN1-M06, TN1-M07, TN1-U02, TN1-U03, TN1-U04, TN1-U05, TN1-U13, TN1-U14, TN1-U15 |
| AUTH-16 | DP_02 mục 1.4, 1.7, 1.8 | DP-1-V1, DP-2-V2, DP-3-V1, DP-4-V1, DP-10-V1, DP-14-V1, DP-15-V2, DP-16-V2 | TN1-M03, TN1-M08, TN1-U01, TN1-U02, TN1-U12 |
| AI-08 | DP_02 mục 2.1 đến 2.5 | DP-1-L3, DP-2-L1, DP-2-L2, DP-5-L1, DP-6-L1, DP-7-L1, DP-8-L1, DP-8-L2, DP-8-V2, DP-13-L2, DP-20-V2, DP-21-L1, DP-22-L1 | TN2-M01, TN2-M02, TN2-M03, TN2-M07, TN2-M08, TN2-Q01, TN2-U20, TN2-U21, TN2-U22, TN2-U24 |
| AI-13 | DP_02 mục 2.6, 2.7 | DP-2-L1, DP-3-L1, DP-4-L1, DP-8-V2, DP-20-V2, DP-21-L1, DP-22-L1 | TN2-M07, TN2-Q01, TN2-U01, TN2-U02, TN2-U03, TN2-U04, TN2-U05, TN2-U06, TN2-U07, TN2-U08, TN2-U09, TN2-U10, TN2-U11, TN2-U12, TN2-U13, TN2-U14, TN2-U15, TN2-U16, TN2-U17, TN2-U18, TN2-U19 |
| AI-14 | DP_02 mục 2.4 | DP-13-L2 | TN2-M03, TN2-M04, TNX-U08 |
| SEC-10 | DP_02 mục 2.8 | DP-2-L2, DP-5-L1, DP-6-L1, DP-7-L1, DP-8-L2, DP-11-L1, DP-13-L2, DP-25-L2 | TN2-I01, TN2-I02, TN2-M05, TN2-M06, TN2-M08, TN2-U20, TN2-U22, TN2-U23, TNX-R04 |
| FIN-10 | DP_02 mục 3.1 đến 3.6 | DP-14-L2, DP-16-L2, DP-17-L1, DP-18-L2, DP-19-L1, DP-20-L1 | TN3-M01, TN3-M02, TN3-M08, TN3-U01, TN3-U02, TN3-U03, TN3-U04, TN3-U12 |
| FIN-11 | DP_02 mục 3.3, 3.4 | DP-15-L1, DP-16-L2, DP-18-L1, DP-19-L1, DP-20-L1 | TN3-M06, TN3-U05, TN3-U06, TN3-U07, TN3-U08 |
| FIN-12 | DP_02 mục 3.3, 3.4 | DP-16-L1, DP-16-L2, DP-18-L1, DP-19-L1, DP-20-L1 | TN3-M07, TN3-U09, TN3-U10 |
| FIN-13 | DP_02 mục 3.2, 3.5, 3.7 | DP-14-L1, DP-17-L1, DP-18-L1, DP-18-L2, DP-19-L1, DP-20-L1 | TN3-I01, TN3-M03, TN3-M04, TN3-M05, TN3-M08, TN3-U11, TN3-U12, TN3-U13 |
| FIN-14 | DP_02 mục 5.1 đến 5.5 | DP-11-V1, DP-17-V1, DP-20-V1 | TN4-M01, TN4-M04, TN4-U01, TN4-U02, TN4-U03, TN4-U04, TN4-U14 |
| FIN-15 | DP_02 mục 5.4, 5.5 | DP-12-V1, DP-18-V1, DP-20-V1 | TN4-M02, TN4-M04, TN4-U05, TN4-U06, TN4-U07, TN4-U08, TN4-U09, TN4-U15 |
| FIN-16 | DP_02 mục 5.4, 5.5 | DP-13-V1, DP-19-V1, DP-20-V1 | TN4-M03, TN4-M04, TN4-U10, TN4-U11, TN4-U12, TN4-U13, TN4-U16 |
| SYNC-10 | DP_02 mục 6.1 đến 6.3 | DP-1-L3, DP-9-L2, DP-10-L1, DP-12-L1, DP-13-L1 | TN5-M01, TN5-M02, TN5-M05, TN5-U03, TN5-U04, TN5-U05, TN5-U06, TN5-U07 |
| SYNC-11 | DP_02 mục 6.3, 6.5 | DP-1-L3, DP-11-L1, DP-13-L1 | TN5-M03, TN5-M05, TN5-U08, TN5-U09 |
| SYNC-12 | DP_02 mục 6.4, 6.5 | DP-9-L1, DP-9-L2, DP-9-L3, DP-10-L2, DP-13-L1 | TN5-I01, TN5-M04, TN5-M05, TN5-U01, TN5-U02 |
| FIN-17 | DP_02 mục 7.3, 7.4 | DP-5-V1, DP-6-V1, DP-6-V2, DP-7-V1, DP-9-V2, DP-22-V2 | TN6-M01, TN6-M05, TN6-U01, TN6-U02, TN6-U03, TN6-U04, TN6-U05, TN6-U06, TN6-U07, TN6-U08, TN6-U09, TN6-U10, TN6-U11, TN6-U12, TN6-U13, TN6-U14, TN6-U15, TN6-U16, TN6-U17, TN6-U19, TN6-U20, TN6-U21, TN6-U27 |
| FIN-18 | DP_02 mục 7.5, 7.6 | DP-6-V2, DP-7-V1, DP-8-V1, DP-9-V1, DP-9-V2, DP-21-V1, DP-22-V2 | TN6-M01, TN6-M03, TN6-M04, TN6-U22, TN6-U23, TN6-U24, TN6-U25, TN6-U26, TN6-U29, TNX-U05 |
| FIN-19 | DP_02 mục 7.5, 7.7 | DP-9-V2, DP-21-V1, DP-22-V1, DP-22-V2 | TN6-I01, TN6-M02, TN6-U18, TN6-U27, TN6-U28 |
| FIN-20 | DP_02 mục 4.2 (hợp đồng C2) | DP-1-L2, DP-7-V2, DP-13-L2 | TNX-I01, TNX-U04, TNX-U05, TNX-U06, TNX-U07, TNX-U08 |
| NF-11 | DP_02 mục 4.2 (hợp đồng C1) | DP-1-L1, DP-8-V1, DP-9-L1, DP-14-L1, DP-22-V1 | TN3-I01, TN3-M05, TN3-U08, TN5-I01, TN6-I01, TN6-U12, TNX-U01, TNX-U02, TNX-U03 |
| NF-12 | DP_02 mục 4.1; DP_03 mục 7 | DP-22-L2, DP-23-L1, DP-23-V2, DP-24-V1, DP-25-V1, DP-25-V2, DP-26-L1, DP-27-L1, DP-27-V1, DP-28-L1, DP-28-V1, DP-29-L1, DP-29-V1, DP-30-L1, DP-30-V1 | TNX-R01, TNX-R02, TNX-R03, TNX-R04, TNX-R05, TNX-R06 |

## 10. Tác động tới tài liệu hiện có

Chỉ các tệp sau được sửa; mỗi dòng có tệp, mục, thay đổi cụ thể, người làm và ngày (khớp DP_04 mục 8).

| Tệp | Mục | Thay đổi cụ thể | Người làm | Ngày (tác vụ) |
|---|---|---|---|---|
| docs/MA_TRAN_TRUY_VET.md | Bảng truy vết (dòng AUTH-14, AI-08, AI-09) và mục Tổng hợp | AUTH-14 và AI-08 đổi từ 'Không làm (Could Have)' sang 'Đã làm' kèm tên lớp và test; thêm các dòng AUTH-15, AUTH-16, AI-13, AI-14, SEC-10, FIN-10..FIN-20, SYNC-10..SYNC-12, NF-11, NF-12; cập nhật số tổng; dòng AI-09 thêm ghi chú về ML Kit (M1) | Long | DP-23-L2 |
| README.md | Mục 'Chức năng', 'Tính năng AI', 'Tài liệu', 'Giới hạn đã biết của hệ thống' | Mục Chức năng: sửa dòng 'Tài khoản' thành có quên và đổi mật khẩu, thêm các dòng Quét hoá đơn (OCR trên thiết bị), Nhắc nhở, So sánh chi tiêu và gợi ý ngân sách, Kéo để làm mới, Gợi ý giao dịch định kỳ; mục Tính năng AI: ghi OCR chạy trên thiết bị, không phải mô hình của backend; mục Tài liệu: thêm dòng cho DP_01..DP_04 và 3 tài liệu kết quả, đổi '(75 mã)' ở dòng MA_TRAN_TRUY_VET thành số mã mới; mục Giới hạn đã biết: thêm giới hạn 13 (OCR cần Google Play services và có thể sai với hoá đơn mờ), 14 (nhắc nhở có thể trễ vài phút), 15 (quên mật khẩu bị giới hạn số email của Supabase), nối tiếp 12 giới hạn hiện có; số test ở DP-30-L1 | Long | DP-23-L2, DP-30-L1 |
| docs/SEQUENCE_DIAGRAMS.md | Thêm mục 5 'Quét hoá đơn', 6 'Nhắc nhở', 7 'Kéo để làm mới' (Long) và mục 8 'Quên mật khẩu', 9 'So sánh chi tiêu', 10 'Gợi ý giao dịch định kỳ' (Vương) | Mermaid sequenceDiagram theo mẫu hiện có (autonumber, dòng 'Nguồn code:'); nội dung lấy từ DP_02 mục 1.9, 2.9, 3.8, 5.8, 6.8, 7.8 | Long, rồi Vương | DP-24-L1; DP-26-V1 |
| docs/USE_CASE_DIAGRAM.md | Mục 1 (Tài khoản, cài đặt và đồng bộ), mục 2 (Giao dịch và trợ lý AI), mục 3 (Danh mục, ngân sách, mục tiêu và thống kê) | Thêm use case: Quên mật khẩu, Đổi mật khẩu (mục 1, «extend» Đăng nhập, Quản lý tài khoản); Nhắc nhở, Kéo để làm mới (mục 1); Quét hoá đơn, Gợi ý định kỳ (mục 2, «extend» Thêm giao dịch); So sánh chi tiêu, Dự báo ngân sách, Gợi ý hạn mức (mục 3) | Long, rồi Vương | DP-24-L1; DP-26-V1 |
| docs/SO_DO_KIEN_TRUC.md | Sơ đồ và mục Chú giải | Thêm khối ML Kit trên thiết bị, `ReceiptRepository`, workers nhắc nhở, `ForegroundSyncObserver`, `UserSessionCleaner`; ghi chú: ảnh hoá đơn không rời thiết bị | Long | DP-25-L1 |
| docs/SECURITY_REVIEW.md | Mục 1 (Tổng hợp theo yêu cầu bảo mật), mục 5 (Bảo vệ khác), mục 7 (Known Limitations) | Thêm SEC-10 (ảnh hoá đơn); ghi cách kiểm chứng luồng quên/đổi mật khẩu không log bí mật (TN1-M08); ghi nhận dữ liệu TN-4 và TN-6 lọc theo user_id; Known Limitations: mã 6 chữ số có hạn mức email của Supabase | Vương, rồi Long | DP-23-V1; DP-25-L2 |
| docs/HUONG_DAN_TRIEN_KHAI.md | Mục 2.3 (Cấu hình Auth), mục 4.3 (Cài lên điện thoại), mục 5 (Kiểm tra sau triển khai) | Thêm bước sửa mẫu email 'Reset password' dùng `{{ .Token }}` và lưu ý hạn mức email (Vương); thêm yêu cầu Google Play services và mô hình ML Kit tải lần đầu, quyền thông báo cho nhắc nhở (Long); thêm mục kiểm tra sau triển khai cho quên mật khẩu | Vương, rồi Long | DP-23-V1; DP-25-L2 |
| docs/KICH_BAN_DEMO.md | Mục 1 (Chuẩn bị), mục 2 (Các bước demo), mục 3 (Khi có sự cố) | Thêm bước demo cho 6 tính năng, dữ liệu chuẩn bị (hoá đơn in sẵn HD1, dữ liệu BD1, dữ liệu T4-1, tài khoản thử) và cách xử lý khi email chậm hoặc ML Kit chưa tải xong | Vương, rồi Long | DP-25-V2; DP-28-L1 |
| docs/BAO_CAO_KIEM_THU.md | Mục 2 (Kết quả chạy), mục 3 (Test case theo nhóm), thêm mục mới 'Kiểm thử 6 tính năng bổ sung', mục 11 | Cập nhật bảng Mục 2 (cột 'Số test' của ba hàng Unit test Android, Test instrumented Android, Backend và dòng 'Tổng cộng 817 test tự động') và thêm dòng vào bảng diễn biến theo mốc, theo quy ước DP_03 mục 7; thêm kết quả TN*-M, TN2-Q01, TNX-R01..R06; mục 10 (tồn đọng) | Long | DP-26-L2 |
| docs/PHU_LUC_DANH_SACH_TEST.md | Mục 1 (Unit test Android), mục 2 (instrumented) | Thêm các tệp test mới và hàm @Test mới theo định dạng hiện có (liệt kê tên hàm); cập nhật số đếm trong tiêu đề từng tệp | Long | DP-26-L2 |

Tài liệu kết quả mới (không thuộc danh sách trên, tạo mới trong `docs/`): `TN1_KET_QUA_XAC_MINH_SUPABASE.md`, `TN2_TN5_KET_QUA_XAC_MINH.md`, `TN2_KET_QUA_DO_OCR.md`. Chúng chỉ ghi kết quả xác minh và đo, không chứa bí mật hay ảnh hoá đơn.


## 11. Rủi ro

Định dạng theo Master Plan mục 28. Mức độ nghiêm trọng = Xác suất x Tác động (Thấp = 1, Vừa = 2, Cao = 3): 1 đến 2 Thấp, 3 đến 4 Vừa, 6 đến 9 Cao.

| Rủi ro | Mô tả | Xác suất | Tác động | Mức độ nghiêm trọng | Dấu hiệu kích hoạt (Trigger) | Phòng ngừa (Prevention) | Giảm thiểu (Mitigation) | Người phụ trách (Owner) |
|---|---|---|---|---|---|---|---|---|
| R1 | ML Kit đọc sai dấu tiếng Việt hoặc sai số trên hoá đơn nhiệt phai | Vừa | Vừa | Vừa (4) | Số liệu đo ở DP-21-L1 và DP-20-V2 cho thấy sai nhiều | Quy tắc dựa vào chữ số và từ khoá không phụ thuộc dấu (AI-13); người dùng luôn xác nhận trước khi lưu (AI-11) | Hiện cảnh báo chưa chắc chắn, nút 'Nhập tay'; ghi số thô vào báo cáo, không tuyên bố độ chính xác | Long |
| R2 | Mô hình ML Kit chưa tải xong lần đầu hoặc máy thiếu Google Play services | Vừa | Vừa | Vừa (4) | CXM-08 ở DP-8-L2 cho thấy lần quét đầu trả rỗng hoặc lỗi | Khai báo meta-data `ocr` để tải khi cài; ghi yêu cầu trong HUONG_DAN_TRIEN_KHAI | Thông báo lỗi engine kèm 'Nhập tay'; nếu CXM-08 cho thấy lần quét đầu trả rỗng hoặc lỗi, chuyển gói kèm app (Q1) ở khối dự phòng | Long |
| R3 | Supabase giới hạn email (2 email mỗi giờ với nhà cung cấp mặc định) làm kẹt kiểm thử và demo quên mật khẩu | Cao | Vừa | Cao (6) | CXM-06 hoặc TN1-M01 báo over_email_send_rate_limit | Dùng ít tài khoản thử, chạy ca gửi mã tuần tự; chuẩn bị tài khoản và mã trước demo | Cấu hình SMTP riêng nếu nhóm có (ngoài kế hoạch); ghi lại trong KICH_BAN_DEMO | Vương |
| R4 | Mẫu email 'Reset password' không đổi được sang `{{ .Token }}` hoặc mã hết hạn quá nhanh | Thấp | Cao | Vừa (3) | CXM-01 hoặc CXM-04 ở DP-1-V1 thất bại | Làm CXM-01 đầu tiên ở DP-1 | Quay về phương án liên kết kèm deep link (Q7), ngoài 120 giờ; báo cáo cuối nêu rõ | Vương |
| R5 | Nhắc nhở trễ hoặc không đến do tối ưu pin của hệ thống (WorkManager không đảm bảo giờ chính xác) | Cao | Thấp | Vừa (3) | TN3-M01/M02 ở DP-20-L1 cho thấy trễ nhiều phút | Không hứa giờ chính xác, ghi chú 'trễ vài phút' trên giao diện; không dùng báo thức chính xác (DP_02 mục 3.1) | Ghi nhận độ trễ đo được vào báo cáo | Long |
| R6 | Sửa chung tệp (nav_graph, Cài đặt, Home) gây xung đột merge | Vừa | Vừa | Vừa (4) | `git merge` báo xung đột ở tệp trong bảng sở hữu | Bảng sở hữu và ngày sửa riêng (DP_02 mục 4.1), rebase trước khi sửa, không thụt lề lại XML | Giải xung đột bằng giữ cả hai khối; chủ tệp quyết định | Cả hai |
| R7 | R8 loại bỏ lớp ML Kit, Worker mới hoặc DTO Gson của Supabase ở bản release | Vừa | Cao | Cao (6) | TNX-R04 ở DP-23-L1 hoặc DP-25-V1 lỗi | Chạy release sớm (DP-23); thêm -keep tối thiểu theo thông báo lỗi | Sửa `proguard-rules.pro` (Long, chủ tệp) trong khối dự phòng; DTO của Supabase đã được rule `-keep` gói `data.remote.dto` hiện có bao phủ | Long |
| R8 | Quá giờ do ước lượng sai | Vừa | Vừa | Vừa (4) | Một tác vụ vượt khung giờ hai ngày liền | Khối dự phòng 18,5 giờ (15,4%) rải theo tuần; quy tắc cắt ở từng tác vụ | Báo cáo cuối đề xuất cắt theo thứ tự TN-6, TN-4, TN-2, rồi các phần còn lại | Cả hai |
| R9 | Dữ liệu của tài khoản khác lọt vào gợi ý, nhắc nhở (DAO không lọc user) | Vừa | Cao | Cao (6) | TN4-M04, TN3-M05, TN6-M02 thấy dữ liệu tài khoản khác | Mọi use case nhận userId; cấu hình theo user; `UserSessionCleaner` | Sửa lọc, thêm test | Cả hai |
| R10 | Thuật toán gợi ý định kỳ báo sai (hai giao dịch cùng tháng của mẫu, nhầm khoản trùng hợp) | Vừa | Thấp | Thấp (2) | TN6-M01..M03 thấy gợi ý không hợp lý | Ngưỡng bảo thủ (3 tháng, 10%, 3 ngày), loại giao dịch do Worker sinh, người dùng bấm Bỏ qua | Điều chỉnh ngưỡng bằng hằng số, không tuyên bố độ chính xác | Vương |
| R11 | Sửa lỗi cuối kỳ chưa được kiểm thử tích hợp lại vì quy tắc cách 2 ngày | Vừa | Vừa | Vừa (4) | Lỗi chặn xuất hiện ở DP-29 hoặc DP-30 | Khoá mã ở cuối DP-28 trừ lỗi chặn; mỗi người đóng băng nhánh riêng và chạy lại test phần mình | Lỗi chặn ở DP-29 được sửa trong khối dự phòng và ghi vào mục tồn đọng của BAO_CAO_KIEM_THU | Cả hai |
| R12 | Hộp thoại quyền thông báo bị từ chối nên không có nhắc nhở | Vừa | Thấp | Thấp (2) | TN3-M03 | Banner quyền sẵn có ở Cài đặt, không hỏi lặp | Hướng dẫn mở cài đặt thông báo (đã có `buildNotificationSettingsIntent`) | Long |

