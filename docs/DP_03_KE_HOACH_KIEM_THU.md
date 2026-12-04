# DP_03 — Kế hoạch kiểm thử cho 6 tính năng bổ sung

Tài liệu liệt kê mọi test của TN-1 đến TN-6, quy trình đo OCR, các ca thủ công, kiểm thử đăng xuất, mất mạng, nhiều tài khoản và hồi quy. Mã yêu cầu, mã test, mã công việc lấy đúng từ DP_01 mục 3 và DP_02; kết quả mong đợi suy ra từ công thức và ví dụ tính tay trong DP_02. Cột 'Kết quả' luôn là 'Chưa chạy' cho tới khi nhóm chạy thật và ghi lại; tài liệu này không ghi kết quả nào là đã chạy và không đặt ngưỡng đạt hay không đạt cho phép đo OCR. Viết tắt đường dẫn: `TEST/` = `android/app/src/test/java/com/longvuong/plix/`, `ANDROIDTEST/` = `android/app/src/androidTest/java/com/longvuong/plix/`.

## 1. Quy ước

### 1.1. Loại test và nơi đặt

| Loại | Nơi đặt và cách chạy | Quy ước |
|---|---|---|
| Unit | `android/app/src/test/java/com/longvuong/plix/`; `gradlew.bat testDebugUnitTest --rerun` trong `android` (cùng lệnh với `docs/BAO_CAO_KIEM_THU.md` mục 2); JUnit thuần, không Mockito hay Robolectric (không có trong `build.gradle.kts`, DP_01 H03), dùng lớp giả viết tay như `FakeTransactionRepository` hiện có | Mỗi mã test Unit là đúng một hàm `@Test`; dòng đầu của Javadoc hàm ghi mã test (ví dụ `TN3-U01`) để tra ngược bằng tìm kiếm văn bản; tên hàm theo mẫu `tênHàm_điềuKiện_kếtQuả` như test hiện có |
| Instrumented | `android/app/src/androidTest/java/com/longvuong/plix/`; `gradlew.bat connectedDebugAndroidTest` trong `android`, cần emulator hoặc thiết bị | Như trên; dùng `SharedPreferences` và `FileProvider` thật của ứng dụng thử |
| Manual | Emulator hoặc thiết bị (kiểm thử thủ công, mục 2 và mục 4) | Ghi kết quả vào `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md` (TN-1, TN-4, TN-6) hoặc `docs/TN2_TN5_KET_QUA_XAC_MINH.md` (TN-2, TN-3, TN-5) |
| Đo lường | Quy trình mục 3 (OCR trên hoá đơn thật) | Chỉ ghi số đo thực |
| Hồi quy | Mục 7: chạy lại toàn bộ bộ test hiện có và mới | Ghi vào `docs/BAO_CAO_KIEM_THU.md` theo mục 7.3 |

### 1.2. Số lượng test mới

Số hàm `@Test` mới được tính theo mã test loại Unit và Instrumented, không tính các mã hồi quy `TNX-R01` đến `TNX-R06` (đó là lần chạy, không phải hàm test).

| Nhóm | Unit mới | Instrumented mới | Thủ công | Đo lường | Lần chạy hồi quy |
|---|---|---|---|---|---|
| TN-1 | 15 | 0 | 8 | 0 | 0 |
| TN-2 | 24 | 2 | 8 | 1 | 0 |
| TN-3 | 13 | 1 | 8 | 0 | 0 |
| TN-4 | 16 | 0 | 4 | 0 | 0 |
| TN-5 | 9 | 1 | 5 | 0 | 0 |
| TN-6 | 29 | 1 | 5 | 0 | 0 |
| XC | 8 | 1 | 0 | 0 | 6 |
| Tổng | 114 | 6 | 38 | 1 | 6 |

## 2. Test theo tính năng


### 2.1. TN-1: Quên mật khẩu và Đổi mật khẩu (AUTH-14, AUTH-15, AUTH-16)

Dữ liệu thử: tài khoản Supabase thử của nhóm (CXM-01 đến CXM-06 ở DP-1-V1); không dùng tài khoản thật của người khác. Mã xác nhận và mật khẩu không được chép vào tài liệu hay log (SEC-08).

**Test tự động:**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN1-U01` | Unit | AUTH-14, AUTH-16 | ErrorMapper ánh xạ mã lỗi mã xác nhận sai/hết hạn | mapAuthHttpCode(403, body có error_code = mã OTP do DP-1-V1 ghi nhận; dự kiến otp_expired) | Result.Error(VALIDATION) với message 'Mã xác nhận không đúng hoặc đã hết hạn'; không chứa mã HTTP | `TEST/core/error/ErrorMapperTest.java` | DP-2-V2 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U02` | Unit | AUTH-15, AUTH-16 | ErrorMapper ánh xạ lỗi mật khẩu mới trùng mật khẩu cũ | mapAuthHttpCode(422, body error_code = mã do DP-1-V1 ghi nhận; dự kiến same_password) | Result.Error(VALIDATION) message 'Mật khẩu mới phải khác mật khẩu hiện tại' | `TEST/core/error/ErrorMapperTest.java` | DP-2-V2 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U03` | Unit | AUTH-14, AUTH-15 | FormValidator.validateNewPassword rỗng | validateNewPassword("", "") | Result.Error message 'Vui lòng nhập mật khẩu mới' | `TEST/domain/validation/FormValidatorTest.java` | DP-2-V3 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U04` | Unit | AUTH-14, AUTH-15 | validateNewPassword không khớp | validateNewPassword("Abc12345", "Abc12346") | Result.Error message 'Mật khẩu nhập lại không khớp' | `TEST/domain/validation/FormValidatorTest.java` | DP-2-V3 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U05` | Unit | AUTH-14, AUTH-15 | validateNewPassword hợp lệ | validateNewPassword("Abc12345", "Abc12345") | Result.Success (độ mạnh do Supabase quyết định, weak_password được ErrorMapper xử lý) | `TEST/domain/validation/FormValidatorTest.java` | DP-2-V3 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U06` | Unit | AUTH-14 | validateRecoveryEmail | "" ; "   " ; " a@b.c " | hai giá trị đầu Error 'Vui lòng nhập email'; giá trị thứ ba Success (cắt khoảng trắng) | `TEST/domain/validation/FormValidatorTest.java` | DP-2-V3 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U07` | Unit | AUTH-14 | validateRecoveryCode | "12345" ; "123456" ; "12345a" ; "1234567" | Error 'Mã gồm 6 chữ số' ; Success ; Error ; Error | `TEST/domain/validation/FormValidatorTest.java` | DP-2-V3 (12/11/2026, Vương) | Chưa chạy |
| `TN1-U08` | Unit | AUTH-14 | ForgotPasswordViewModel.requestCode email rỗng | requestCode("") với FakeAuthManagerForRecovery | requestCodeState = Error 'Vui lòng nhập email'; FakeAuthManagerForRecovery.recoverCalls = 0; step vẫn ENTER_EMAIL | `TEST/presentation/auth/ForgotPasswordViewModelTest.java` | DP-4-V1 (14/11/2026, Vương) | Chưa chạy |
| `TN1-U09` | Unit | AUTH-14 | requestCode thành công chuyển bước | FakeAuthManagerForRecovery trả thành công; requestCode("a@b.c") | step = ENTER_CODE; requestCodeState = Success; recoverCalls = 1; canResend(now) = false, canResend(now + 60_000) = true | `TEST/presentation/auth/ForgotPasswordViewModelTest.java` | DP-4-V1 (14/11/2026, Vương) | Chưa chạy |
| `TN1-U10` | Unit | AUTH-14 | requestCode lỗi mạng giữ bước | FakeAuthManagerForRecovery trả onError('Không có kết nối mạng') | step vẫn ENTER_EMAIL; requestCodeState = Error('Không có kết nối mạng') | `TEST/presentation/auth/ForgotPasswordViewModelTest.java` | DP-4-V1 (14/11/2026, Vương) | Chưa chạy |
| `TN1-U11` | Unit | AUTH-14 | resetPassword mật khẩu nhập lại không khớp | resetPassword("123456", "Abc12345", "Abc12346") | resetState = Error 'Mật khẩu nhập lại không khớp'; resetCalls = 0 | `TEST/presentation/auth/ForgotPasswordViewModelTest.java` | DP-4-V1 (14/11/2026, Vương) | Chưa chạy |
| `TN1-U12` | Unit | AUTH-14, AUTH-16 | resetPassword thành công không tạo phiên | FakeAuthManagerForRecovery trả thành công; resetPassword("123456", "Abc12345", "Abc12345") | resetState = Success; FakeAuthManagerForRecovery nhận đúng (email, code, newPassword); getAccessToken() = null và isLoggedIn() = false sau đó | `TEST/presentation/auth/ForgotPasswordViewModelTest.java` | DP-4-V1 (14/11/2026, Vương) | Chưa chạy |
| `TN1-U13` | Unit | AUTH-15 | ChangePasswordViewModel mật khẩu hiện tại rỗng | changePassword("", "Abc12345", "Abc12345") | Error 'Vui lòng nhập mật khẩu hiện tại'; changeCalls = 0 | `TEST/presentation/auth/ChangePasswordViewModelTest.java` | DP-10-V1 (20/11/2026, Vương) | Chưa chạy |
| `TN1-U14` | Unit | AUTH-15 | Mật khẩu mới trùng hiện tại | changePassword("Abc12345", "Abc12345", "Abc12345") | Error 'Mật khẩu mới phải khác mật khẩu hiện tại'; changeCalls = 0 (không gọi mạng) | `TEST/presentation/auth/ChangePasswordViewModelTest.java` | DP-10-V1 (20/11/2026, Vương) | Chưa chạy |
| `TN1-U15` | Unit | AUTH-15 | changePassword thành công và thất bại | FakeAuthManagerForRecovery: (a) thành công; (b) onError('Email hoặc mật khẩu không đúng') | (a) state Success; (b) state Error đúng nguyên văn, updateCalls = 0 | `TEST/presentation/auth/ChangePasswordViewModelTest.java` | DP-10-V1 (20/11/2026, Vương) | Chưa chạy |

**Kiểm thử thủ công (Dữ liệu vào cố định là các bước thực hiện):**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN1-M01` | Manual | AUTH-14 | Gửi mã cho email đã đăng ký | Màn Quên mật khẩu, nhập email của tài khoản thử, bấm Gửi mã | Hộp thư nhận email có mã 6 chữ số trước khi mã hết hạn (thời hạn đo ở CXM-04), ghi thời gian nhận thực tế (giây) vào kết quả; app sang bước 2; nút Gửi lại bị khoá 60 giây | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương) | Chưa chạy |
| `TN1-M02` | Manual | AUTH-14 | Gửi mã cho email chưa đăng ký | Nhập email không có tài khoản | App sang bước 2 giống TN1-M01 (không lộ email chưa đăng ký); không có email nào được gửi | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương) | Chưa chạy |
| `TN1-M03` | Manual | AUTH-14, AUTH-16 | Đặt lại mật khẩu thành công rồi đăng nhập | Nhập đúng mã và mật khẩu mới ở bước 2, quay về Đăng nhập, đăng nhập bằng mật khẩu mới | Snackbar 'Đã đặt lại mật khẩu, vui lòng đăng nhập'; đăng nhập bằng mật khẩu mới thành công; mật khẩu cũ bị từ chối | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương); DP-27-V1 (07/12/2026, Vương) | Chưa chạy |
| `TN1-M04` | Manual | AUTH-14 | Mã sai và mã hết hạn | Nhập mã sai; nhập mã cũ đã được thay bằng mã gửi lại | Thông báo 'Mã xác nhận không đúng hoặc đã hết hạn'; mật khẩu không đổi | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương) | Chưa chạy |
| `TN1-M05` | Manual | AUTH-14 | Xoay màn hình và process death ở bước 2 | Ở bước 2 xoay ngang rồi dọc; dùng 'Don't keep activities' hoặc adb shell am kill | Bước, email đã nhập và thời điểm cho phép gửi lại được giữ; không văng app | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương) | Chưa chạy |
| `TN1-M06` | Manual | AUTH-14, AUTH-15 | Mất mạng | Bật chế độ máy bay rồi Gửi mã, Đặt lại, Đổi mật khẩu | Mỗi thao tác hiện 'Không có kết nối mạng'; các ô nhập giữ nguyên | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương) | Chưa chạy |
| `TN1-M07` | Manual | AUTH-15 | Đổi mật khẩu khi đã đăng nhập | Cài đặt, Đổi mật khẩu: nhập sai mật khẩu hiện tại; rồi nhập đúng | Sai thì báo 'Email hoặc mật khẩu không đúng'; đúng thì Snackbar 'Đã đổi mật khẩu', vẫn đăng nhập, kéo để làm mới vẫn đồng bộ được | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương); DP-27-V1 (07/12/2026, Vương) | Chưa chạy |
| `TN1-M08` | Manual | AUTH-16 | Không lộ mật khẩu/mã trong log | Chạy cả hai luồng với logcat mở: adb logcat \| grep -i -E 'password\|token\|otp\|123456' | Không dòng nào chứa mật khẩu đã nhập, mã 6 chữ số hoặc access token | — (thủ công, DP_03 mục 2.1) | DP-16-V2 (26/11/2026, Vương) | Chưa chạy |


### 2.2. TN-2: Quét hoá đơn (AI-08, AI-13, AI-14, SEC-10)

Dữ liệu cố định HD1 đến HD4 là các danh sách dòng chữ tính tay ở DP_02 mục 2.7 (`today` = 2026-11-08). Bốn ca TN2-M03, TN2-M04, TN2-M06, TN2-M07 dùng hoá đơn HD1 hoặc HD4 in sẵn trên giấy hoặc hiển thị trên màn hình thứ hai. TN2-Q01 ở mục 3.

**Test tự động và đo lường:**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN2-U01` | Unit | AI-13 | Dữ liệu HD1 (có THANH TOÁN và TỔNG CỘNG) | 9 dòng HD1 (DP_02 mục 2.7), today = 2026-11-08 | total = 135000 (dòng Thanh toan, ưu tiên P1); date = 2026-11-08; store = 'HIGHLANDS COFFEE'; totalSource = KEYWORD | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U02` | Unit | AI-13 | Dữ liệu HD2 (Tong tien + tiền khách đưa + tiền thừa) | 6 dòng HD2 | total = 18000; date = 2026-11-07; store = 'CIRCLE K'; dòng 'Tien khach dua 20.000' và 'Tien thua 2.000' không được chọn | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U03` | Unit | AI-13 | Dữ liệu HD3 (nhãn và số tiền nằm ở 2 dòng) | 6 dòng HD3: 'TONG CONG' rồi '147.000' | total = 147000 (lấy dòng kế tiếp); date = 2026-11-08 từ '08.11.2026'; store = 'BACH HOA XANH' | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U04` | Unit | AI-13 | Dữ liệu HD4 (không có từ khoá tổng) | HD4: 'Com suon 45.000' và 'Tra da 5.000' | total = 45000; totalSource = FALLBACK_MAX (giao diện hiện cảnh báo chưa chắc chắn); store = 'QUAN COM TAM' | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U05` | Unit | AI-13 | Không có số tiền | ['CUA HANG ABC', 'Cam on quy khach'] | total = null; date = null; store = 'CUA HANG ABC' | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U06` | Unit | AI-13 | Tạm tính và giảm giá không phải tổng | ['Tam tinh 100.000', 'Giam gia 10.000', 'Tong cong 90.000'] | total = 90000 | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U07` | Unit | AI-13 | Dòng 'Tong tien giam gia' bị loại | ['Tong tien giam gia 10.000', 'Thanh toan 90.000'] | total = 90000 | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U08` | Unit | AI-13 | Có dấu và không dấu cho cùng kết quả | ['Tổng cộng 125.000'] so với ['Tong cong 125.000'] | cả hai total = 125000 | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U09` | Unit | AI-13 | Dấu bị nhận sai vẫn khớp từ khoá | ['TONG CÔNG 125.000'] (Ô thay cho Ộ) | total = 125000 (chuẩn hoá bỏ dấu ra 'tong cong') | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U10` | Unit | AI-13 | Các định dạng số tiền | '45,000' ; '45.000' ; '45.000đ' ; '45.000 VND' ; '1.250.000' ; '45000đ' | 45000 ; 45000 ; 45000 ; 45000 ; 1250000 ; 45000 | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U11` | Unit | AI-13 | Số tiền vượt giới hạn FormValidator | ['Tong cong 1.000.000.000.000'] | total = null (lớn hơn MAX_AMOUNT = 999.999.999.999) | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U12` | Unit | AI-13 | Các định dạng ngày | '08/11/2026' ; '08-11-2026' ; '08.11.2026' ; '08/11/26' | tất cả = 2026-11-08 | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U13` | Unit | AI-13 | Ngày vượt hết năm hiện tại | '01/01/2027' với today = 2026-11-08 | date = null | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U14` | Unit | AI-13 | Ngày quá 5 năm trước | '08/11/2020' với today = 2026-11-08 (giới hạn dưới 2021-11-08) | date = null | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U15` | Unit | AI-13 | Ngày không tồn tại | '31/02/2026' | date = null | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U16` | Unit | AI-13 | Tên cửa hàng bỏ qua dòng tiêu đề | ['HOA DON BAN HANG', 'SIEU THI COOPMART', 'DC: 12 Le Loi'] | store = 'SIEU THI COOPMART' | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U17` | Unit | AI-13 | Tên cửa hàng bỏ qua dòng toàn số/ngày/điện thoại | ['0909123456', '08/11/2026', 'GS25'] | store = 'GS25' | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U18` | Unit | AI-13 | Danh sách rỗng | [] | total = null, date = null, store = null | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U19` | Unit | AI-13 | Nhiều dòng THANH TOÁN lấy dòng cuối | ['Thanh toan 100.000', 'Thanh toan 90.000'] | total = 90000 | `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | DP-4-L1 (14/11/2026, Long) | Chưa chạy |
| `TN2-U20` | Unit | AI-08, SEC-10 | ReceiptScanViewModel OCR thành công | FakeReceiptRepository trả HD1 sau recognize | state = Success(prefill: amount 135000, type 'expense', occurredAt đầu ngày 2026-11-08, note 'HIGHLANDS COFFEE'); deleteCapture được gọi đúng 1 lần | `TEST/presentation/transaction/ReceiptScanViewModelTest.java` | DP-6-L1 (16/11/2026, Long) | Chưa chạy |
| `TN2-U21` | Unit | AI-08 | OCR không đọc được số tiền | FakeReceiptRepository trả ['CUA HANG ABC'] | state = Error('Không đọc được số tiền trên hoá đơn') kèm cờ canEnterManually = true; ảnh tạm bị xoá | `TEST/presentation/transaction/ReceiptScanViewModelTest.java` | DP-6-L1 (16/11/2026, Long) | Chưa chạy |
| `TN2-U22` | Unit | AI-08, SEC-10 | OCR lỗi engine | FakeReceiptRepository trả Result.Error('Không đọc được ảnh') | state = Error đúng nguyên văn; ảnh tạm bị xoá | `TEST/presentation/transaction/ReceiptScanViewModelTest.java` | DP-6-L1 (16/11/2026, Long) | Chưa chạy |
| `TN2-U23` | Unit | SEC-10 | Huỷ chụp và onCleared xoá ảnh tạm | onCaptureCancelled(); onCleared() với một capture đang giữ | deleteCapture(token) gọi đúng 1 lần cho mỗi capture; không gọi cho ảnh chọn từ thư viện | `TEST/presentation/transaction/ReceiptScanViewModelTest.java` | DP-6-L1 (16/11/2026, Long) | Chưa chạy |
| `TN2-U24` | Unit | AI-08 | Ảnh từ thư viện không bị xoá | onImagePicked(uriString) rồi OCR xong | deleteCapture không được gọi | `TEST/presentation/transaction/ReceiptScanViewModelTest.java` | DP-6-L1 (16/11/2026, Long) | Chưa chạy |
| `TN2-I01` | Instrumented | SEC-10 | ReceiptImageStore tạo tệp tạm đúng thư mục | newCaptureFile() | tệp nằm trong cacheDir/receipts, tên bắt đầu 'receipt_' và kết thúc '.jpg'; uriFor(file) có authority '<applicationId>.fileprovider' | `ANDROIDTEST/data/ocr/ReceiptImageStoreInstrumentedTest.java` | DP-2-L2 (12/11/2026, Long) | Chưa chạy |
| `TN2-I02` | Instrumented | SEC-10 | ReceiptImageStore xoá tệp và dọn tệp sót | delete(file); tạo 3 tệp rồi deleteAll() | tệp bị xoá; sau deleteAll thư mục receipts rỗng | `ANDROIDTEST/data/ocr/ReceiptImageStoreInstrumentedTest.java` | DP-2-L2 (12/11/2026, Long) | Chưa chạy |
| `TN2-Q01` | Đo lường | AI-08, AI-13 | Đo trên 15 đến 20 hoá đơn thật | Quy trình DP_03 mục 3 | Bảng số liệu thô ở DP_03 mục 3.5 được điền; không có ngưỡng đạt/không đạt | — (thủ công, DP_03 mục 3) | DP-20-V2 (30/11/2026, Vương); DP-21-L1 (01/12/2026, Long); DP-22-L1 (02/12/2026, Long) | Chưa chạy |

**Kiểm thử thủ công (Dữ liệu vào cố định là các bước thực hiện):**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN2-M01` | Manual | AI-08 | Chụp hoá đơn không xin quyền CAMERA | FAB, Quét hoá đơn, Chụp ảnh (CAMERA không có trong Manifest) | Mở ứng dụng camera hệ thống, chụp xong quay về; không có hộp thoại xin quyền; (kết quả ghi vào CXM-09) | — (thủ công, DP_03 mục 2.2) | DP-8-L2 (18/11/2026, Long) | Chưa chạy |
| `TN2-M02` | Manual | AI-08 | Chọn ảnh từ thư viện | FAB, Quét hoá đơn, Chọn từ thư viện (photo picker) | Ảnh được đọc, không cần quyền đọc bộ nhớ; ảnh gốc trong thư viện còn nguyên sau khi xong | — (thủ công, DP_03 mục 2.2) | DP-8-L2 (18/11/2026, Long) | Chưa chạy |
| `TN2-M03` | Manual | AI-08, AI-14 | Quét khi offline | Tắt mạng, quét hoá đơn HD1 in sẵn | Form mở với số tiền/ngày/ghi chú điền sẵn; không có khối gợi ý danh mục; chọn danh mục tay và lưu được | — (thủ công, DP_03 mục 2.2) | DP-13-L2 (23/11/2026, Long) | Chưa chạy |
| `TN2-M04` | Manual | AI-14 | Quét khi online | Bật mạng, quét hoá đơn HD1 | Sau độ trễ 500 ms của cơ chế gõ ghi chú hiện có form gửi /categorize, khối gợi ý danh mục hiện khi có phản hồi như khi gõ ghi chú; chỉ khi bấm Lưu mới có giao dịch | — (thủ công, DP_03 mục 2.2) | DP-13-L2 (23/11/2026, Long) | Chưa chạy |
| `TN2-M05` | Manual | SEC-10 | Ảnh tạm được dọn | Chụp rồi huỷ ở app camera; chụp xong OCR; ép dừng app giữa chừng rồi mở lại; kiểm tra cache/receipts bằng Android Studio Device Explorer | Thư mục cache/receipts rỗng sau mỗi tình huống (sau khi mở lại app với trường hợp ép dừng) | — (thủ công, DP_03 mục 2.2) | DP-8-L2 (18/11/2026, Long) | Chưa chạy |
| `TN2-M06` | Manual | SEC-10 | Không có request mang ảnh | Android Studio Network Inspector khi quét online | Chỉ thấy tối đa 1 request POST api/v1/categorize với body chỉ có trường note là tên cửa hàng; không có request nào khác từ luồng quét | — (thủ công, DP_03 mục 2.2) | DP-13-L2 (23/11/2026, Long) | Chưa chạy |
| `TN2-M07` | Manual | AI-08, AI-13 | Cảnh báo chưa chắc chắn | Quét HD4 in sẵn (không có từ khoá tổng) | Form mở với số tiền 45.000 và dòng cảnh báo 'Số tiền chưa chắc chắn, vui lòng kiểm tra' từ cờ FALLBACK_MAX | — (thủ công, DP_03 mục 2.2) | DP-13-L2 (23/11/2026, Long) | Chưa chạy |
| `TN2-M08` | Manual | AI-08, SEC-10 | Process death trong lúc chụp | Bấm chụp rồi adb shell am kill khi đang ở app camera, quay lại | App phục hồi về màn Quét hoá đơn hoặc màn trước, không văng; không còn tệp ảnh sót sau lần mở sau | — (thủ công, DP_03 mục 2.2) | DP-13-L2 (23/11/2026, Long) | Chưa chạy |


### 2.3. TN-3: Nhắc nhở thông minh (FIN-10, FIN-11, FIN-12, FIN-13)

Độ trễ đo được ở TN3-M01 và TN3-M02 ghi vào CXM-11; không đưa số liệu vào tài liệu trước khi đo. Chạy `DueReminderWorker` bằng `adb shell cmd jobscheduler run -f <package> <jobId>` với `jobId` lấy từ `adb shell dumpsys jobscheduler`.

**Test tự động:**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN3-U01` | Unit | FIN-10 | ComputeNextTriggerUseCase trước giờ đặt | now 2026-11-08T19:00 Asia/Ho_Chi_Minh, target 20:00 | 3_600_000 ms | `TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java` | DP-14-L2 (24/11/2026, Long) | Chưa chạy |
| `TN3-U02` | Unit | FIN-10 | Đúng giờ đặt thì tính sang ngày mai | now 2026-11-08T20:00:00, target 20:00 | 86_400_000 ms | `TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java` | DP-14-L2 (24/11/2026, Long) | Chưa chạy |
| `TN3-U03` | Unit | FIN-10 | Sau giờ đặt | now 2026-11-08T21:30, target 20:00 | 81_000_000 ms (22,5 giờ) | `TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java` | DP-14-L2 (24/11/2026, Long) | Chưa chạy |
| `TN3-U04` | Unit | FIN-10 | Chuyển giờ mùa hè | now 2026-03-07T21:00 America/New_York, target 09:00 | 39_600_000 ms (11 giờ thực vì 02:00 nhảy tới 03:00 ngày 08/03/2026) | `TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java` | DP-14-L2 (24/11/2026, Long) | Chưa chạy |
| `TN3-U05` | Unit | FIN-11 | Mẫu đến hạn vào ngày mai | today 2026-11-08, mẫu MONTHLY:9; mẫu MONTHLY:8; mẫu MONTHLY:10 | chỉ mẫu MONTHLY:9 được trả về, dueDate = 2026-11-09 | `TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java` | DP-15-L1 (25/11/2026, Long) | Chưa chạy |
| `TN3-U06` | Unit | FIN-11 | Ngày 31 trong tháng 30 ngày | today 2026-11-29, mẫu MONTHLY:31 | trả về với dueDate = 2026-11-30 | `TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java` | DP-15-L1 (25/11/2026, Long) | Chưa chạy |
| `TN3-U07` | Unit | FIN-11 | Tháng 2 không nhuận và nhuận | (a) today 2027-02-27, mẫu MONTHLY:29, :30, :31; (b) today 2028-02-28, mẫu MONTHLY:31 | (a) cả 3 mẫu trả về dueDate = 2027-02-28; (b) trả về dueDate = 2028-02-29 | `TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java` | DP-15-L1 (25/11/2026, Long) | Chưa chạy |
| `TN3-U08` | Unit | FIN-11, NF-11 | Loại trừ | mẫu đã xoá; mẫu của user khác; giao dịch có recurrenceParentId; isRecurring=false; quy tắc 'WEEKLY:3'; quy tắc 'MONTHLY:0' | không mục nào được trả về | `TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java` | DP-15-L1 (25/11/2026, Long) | Chưa chạy |
| `TN3-U09` | Unit | FIN-12 | Mục tiêu còn 7 và 1 ngày | today 2026-11-08; deadline 2026-11-15 ; 2026-11-09 ; 2026-11-12 | hai mục tiêu đầu được trả về với daysLeft 7 và 1; mục tiêu deadline 2026-11-12 (còn 4) không được trả về | `TEST/domain/usecase/reminder/FindGoalsNearDeadlineUseCaseTest.java` | DP-16-L1 (26/11/2026, Long) | Chưa chạy |
| `TN3-U10` | Unit | FIN-12 | Loại trừ mục tiêu | đã đạt (currentAmount >= targetAmount); đã xoá; deadline hôm nay hoặc đã qua; của user khác | không mục nào được trả về | `TEST/domain/usecase/reminder/FindGoalsNearDeadlineUseCaseTest.java` | DP-16-L1 (26/11/2026, Long) | Chưa chạy |
| `TN3-U11` | Unit | FIN-13 | ReminderSettingsViewModel bật công tắc khi chưa có quyền | FakeNotificationPermission = không có quyền; setDailyEnabled(true) | cấu hình được lưu enabled=true; LiveData permissionBannerNeeded = true; scheduler.apply được gọi | `TEST/presentation/settings/ReminderSettingsViewModelTest.java` | DP-18-L2 (28/11/2026, Long) | Chưa chạy |
| `TN3-U12` | Unit | FIN-10, FIN-13 | Đổi giờ nhắc | setDailyTime(7, 30) | lưu 450 phút; FakeReminderScheduler.applyCalls tăng 1; textReminderDailyTime hiển thị '07:30' | `TEST/presentation/settings/ReminderSettingsViewModelTest.java` | DP-18-L2 (28/11/2026, Long) | Chưa chạy |
| `TN3-U13` | Unit | FIN-13 | Tắt công tắc huỷ lịch | setDailyEnabled(false) | FakeReminderScheduler.cancelDailyCalls = 1 | `TEST/presentation/settings/ReminderSettingsViewModelTest.java` | DP-18-L2 (28/11/2026, Long) | Chưa chạy |
| `TN3-I01` | Instrumented | FIN-13, NF-11 | ReminderPreferences theo người dùng | set daily enabled cho user-A; đọc cho user-B; clearForUser('user-A') | user-B mặc định false; sau clearForUser user-A trở về mặc định, user-B không đổi | `ANDROIDTEST/data/reminder/ReminderPreferencesInstrumentedTest.java` | DP-14-L1 (24/11/2026, Long) | Chưa chạy |

**Kiểm thử thủ công (Dữ liệu vào cố định là các bước thực hiện):**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN3-M01` | Manual | FIN-10 | Nhắc hằng ngày hoạt động | Bật nhắc, đặt giờ = giờ hiện tại + 2 phút, ra màn hình chính | Thông báo 'Hôm nay bạn đã ghi chi tiêu chưa?' xuất hiện (ghi lại độ trễ so với giờ đặt); chạm mở app | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M02` | Manual | FIN-10 | Doze | adb shell dumpsys deviceidle force-idle, đặt giờ nhắc trong lúc idle, adb shell dumpsys deviceidle unforce | Ghi lại thông báo đến muộn hay đúng giờ (kết quả quan sát, không cam kết); không văng app | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M03` | Manual | FIN-13 | Quyền thông báo bị từ chối | Gỡ quyền thông báo của app, bật nhắc | Banner quyền hiện ở Cài đặt; không văng; không có thông báo | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M04` | Manual | FIN-13 | Tắt công tắc | Bật rồi tắt nhắc, chờ qua giờ đặt | Không có thông báo | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M05` | Manual | FIN-13, NF-11 | Đăng xuất và đa tài khoản | Bật 3 nhắc ở tài khoản A, đăng xuất, đăng nhập tài khoản B, rồi A lại | Tài khoản B và A (sau đăng nhập lại) đều thấy 3 công tắc tắt; không có thông báo nào sau khi đăng xuất | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M06` | Manual | FIN-11 | Nhắc giao dịch định kỳ | Tạo mẫu MONTHLY:<ngày mai>; chạy DueReminderWorker bằng adb shell cmd jobscheduler run -f <package> <jobId> (jobId lấy từ dumpsys jobscheduler) | Thông báo 'Ngày mai đến hạn giao dịch định kỳ: <ghi chú> 45.000đ' xuất hiện | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M07` | Manual | FIN-12 | Nhắc mục tiêu | Tạo mục tiêu hạn sau 7 ngày, chạy DueReminderWorker như TN3-M06 | Thông báo nhắc mục tiêu xuất hiện; mục tiêu đã đạt thì không | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |
| `TN3-M08` | Manual | FIN-10, FIN-13 | Ghi chú thời gian không chính xác | Mở Cài đặt, nhóm Nhắc nhở | Có dòng 'Giờ nhắc có thể trễ vài phút tuỳ hệ thống.' | — (thủ công, DP_03 mục 2.3) | DP-20-L1 (30/11/2026, Long) | Chưa chạy |


### 2.4. TN-4: Thống kê so sánh và gợi ý ngân sách (FIN-14, FIN-15, FIN-16)

Dữ liệu T4-1 ở DP_02 mục 5.5; các ca thủ công nạp dữ liệu bằng cách tạo giao dịch tay (hoặc đặt ngày máy) cho khớp T4-1.

**Test tự động:**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN4-U01` | Unit | FIN-14 | So sánh theo danh mục cùng kỳ (T4-1) | today 2026-11-08; chi: 03/11 Ăn uống 300.000; 05/11 Ăn uống 200.000; 06/11 Di chuyển 100.000; 09/11 Ăn uống 50.000 (sau hôm nay); 02/10 Ăn uống 400.000; 07/10 Di chuyển 150.000; 20/10 Ăn uống 999.999 (sau ngày 8) | Ăn uống cur 500.000 prev 400.000 delta +100.000 (+25%); Di chuyển cur 100.000 prev 150.000 delta -50.000 (-33%); tổng cur 600.000 prev 550.000 delta +50.000 (+9%); thứ tự Ăn uống rồi Di chuyển | `TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java` | DP-11-V1 (21/11/2026, Vương) | Chưa chạy |
| `TN4-U02` | Unit | FIN-14 | Danh mục mới và danh mục biến mất | tháng này có Giải trí 80.000, tháng trước không có; tháng trước có Y tế 120.000, tháng này không | Giải trí percent = null (hiện 'mới'); Y tế cur 0 delta -120.000 percent -100 | `TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java` | DP-11-V1 (21/11/2026, Vương) | Chưa chạy |
| `TN4-U03` | Unit | FIN-14 | Ngày hôm nay lớn hơn số ngày của tháng trước | today 2027-03-30; chi 25/02/2027 100.000; 05/03/2027 60.000 | cửa sổ tháng trước là 01 đến 28/02/2027: prev = 100.000; cur = 60.000 | `TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java` | DP-11-V1 (21/11/2026, Vương) | Chưa chạy |
| `TN4-U04` | Unit | FIN-14 | Loại trừ | giao dịch thu; đã xoá; của user khác | không tính vào cur và prev | `TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java` | DP-11-V1 (21/11/2026, Vương) | Chưa chạy |
| `TN4-U05` | Unit | FIN-15 | Dự kiến chạm hạn mức | limit 3.000.000; today 2026-11-10; spent 2.000.000; period 2026-11 | exhaustionDay = ceil(3.000.000 x 10 / 2.000.000) = 15 -> ngày 2026-11-15 | `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java` | DP-12-V1 (22/11/2026, Vương) | Chưa chạy |
| `TN4-U06` | Unit | FIN-15 | Không dự báo khi chưa đủ ngày | limit 3.000.000; today 2026-11-06; spent 2.000.000 | kết quả null (daysElapsed 6 < 7) | `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java` | DP-12-V1 (22/11/2026, Vương) | Chưa chạy |
| `TN4-U07` | Unit | FIN-15 | Ngày dự kiến không sớm hơn cuối tháng | (a) limit 5.000.000, today 2026-11-20, spent 2.000.000 -> ngày 50; (b) limit 3.000.000, today 2026-11-10, spent 1.000.000 -> ngày 30 | (a) null; (b) null (30 không nhỏ hơn 30 ngày của tháng 11) | `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java` | DP-12-V1 (22/11/2026, Vương) | Chưa chạy |
| `TN4-U08` | Unit | FIN-15 | Ngày dự kiến 29 vẫn hiện | limit 2.900.000; today 2026-11-10; spent 1.000.000 | ngày = ceil(2.900.000 x 10 / 1.000.000) = 29 -> 2026-11-29 | `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java` | DP-12-V1 (22/11/2026, Vương) | Chưa chạy |
| `TN4-U09` | Unit | FIN-15 | Không dự báo khi đã vượt, chưa chi, hoặc sai kỳ | spent >= limit; spent = 0; period 2026-10 khi today ở 2026-11 | cả 3 trường hợp trả null | `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java` | DP-12-V1 (22/11/2026, Vương) | Chưa chạy |
| `TN4-U10` | Unit | FIN-16 | Trung bình 3 tháng đủ dữ liệu | target 2026-11; chi tổng: 08/2026 3.000.000; 09/2026 4.000.000; 10/2026 5.000.000 | suggested = 4.000.000; monthsUsed = 3 | `TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java` | DP-13-V1 (23/11/2026, Vương) | Chưa chạy |
| `TN4-U11` | Unit | FIN-16 | Chỉ 2 tháng có dữ liệu và làm tròn | target 2026-11; 09/2026 4.000.000; 10/2026 2.001.000 | suggested = 3.001.000 (3.000.500 làm tròn nửa lên đến nghìn); monthsUsed = 2 | `TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java` | DP-13-V1 (23/11/2026, Vương) | Chưa chạy |
| `TN4-U12` | Unit | FIN-16 | Không có dữ liệu và tháng quá cũ | (a) không có chi nào; (b) chỉ có chi tháng 06/2026 9.000.000 | cả hai trả null | `TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java` | DP-13-V1 (23/11/2026, Vương) | Chưa chạy |
| `TN4-U13` | Unit | FIN-16 | Ngân sách theo danh mục và loại trừ | categoryId = 'cat-food'; chi cat-food 10/2026 600.000; chi cat-ent 10/2026 400.000; giao dịch thu; đã xoá; user khác | suggested = 1.000 x round(600.000/1.000)= 600.000 (chỉ cat-food, N = 1) | `TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java` | DP-13-V1 (23/11/2026, Vương) | Chưa chạy |
| `TN4-U14` | Unit | FIN-14, AI-12 | MonthComparisonViewModel trạng thái | FakeTransactionRepository: (a) không có chi nào; (b) có dữ liệu T4-1 | (a) UiState.Empty; (b) UiState.Success với 2 dòng và tổng +9% | `TEST/presentation/analytics/MonthComparisonViewModelTest.java` | DP-17-V1 (27/11/2026, Vương) | Chưa chạy |
| `TN4-U15` | Unit | FIN-15 | BudgetProjectionViewModel | ngân sách tổng 3.000.000 kỳ hiện tại, today ngày 10, chi 2.000.000 | map projectionByBudgetId chứa đúng ngày 15 cho ngân sách đó; ngân sách đã vượt không có mục | `TEST/presentation/budget/BudgetProjectionViewModelTest.java` | DP-18-V1 (28/11/2026, Vương) | Chưa chạy |
| `TN4-U16` | Unit | FIN-16 | BudgetLimitSuggestionViewModel | đổi phạm vi từ Tổng sang danh mục 'cat-food' và đổi kỳ | gợi ý được tính lại đúng theo phạm vi và kỳ mới | `TEST/presentation/budget/BudgetLimitSuggestionViewModelTest.java` | DP-19-V1 (29/11/2026, Vương) | Chưa chạy |

**Kiểm thử thủ công (Dữ liệu vào cố định là các bước thực hiện):**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN4-M01` | Manual | FIN-14, AI-12 | Thẻ so sánh trong Phân tích | Nạp dữ liệu T4-1 bằng tay; mở Phân tích online và offline | Thẻ hiện đúng số liệu, caption 'Từ 01 đến 08/11 so với 01 đến 08/10'; dòng 'Thống kê từ dữ liệu của bạn, không phải AI'; offline vẫn hiện | — (thủ công, DP_03 mục 2.4) | DP-20-V1 (30/11/2026, Vương); DP-27-V1 (07/12/2026, Vương) | Chưa chạy |
| `TN4-M02` | Manual | FIN-15 | Dòng cảnh báo trong danh sách ngân sách | Tạo ngân sách 3.000.000 và chi 2.000.000 vào ngày 10 (đặt giờ máy hoặc dữ liệu cho phù hợp) | Mục ngân sách hiện 'Dự kiến chạm hạn mức vào ngày 15/11' cùng chú thích ước tính thống kê | — (thủ công, DP_03 mục 2.4) | DP-20-V1 (30/11/2026, Vương) | Chưa chạy |
| `TN4-M03` | Manual | FIN-16 | Chip gợi ý hạn mức | Có chi 3 tháng liền trước; mở Thêm ngân sách | Dòng 'Trung bình 3 tháng gần nhất: 4.000.000đ' kèm chữ 'thống kê, không phải AI' và chip 'Dùng số này'; bấm chip điền ô hạn mức; chưa bấm Lưu thì chưa có ngân sách | — (thủ công, DP_03 mục 2.4) | DP-20-V1 (30/11/2026, Vương); DP-27-V1 (07/12/2026, Vương) | Chưa chạy |
| `TN4-M04` | Manual | FIN-14, FIN-15, FIN-16 | Đa tài khoản | Đăng nhập tài khoản B trên máy từng dùng tài khoản A (sau hết phiên, không xoá dữ liệu) | Ba tính năng chỉ tính dữ liệu của tài khoản B | — (thủ công, DP_03 mục 2.4) | DP-20-V1 (30/11/2026, Vương) | Chưa chạy |


### 2.5. TN-5: Làm mới và đồng bộ (SYNC-10, SYNC-11, SYNC-12)

Cần backend Render đang chạy (như kiểm thử đồng bộ hiện có, `docs/BAO_CAO_KIEM_THU.md` mục 6.3). Thiết bị thứ hai hoặc sửa trực tiếp trên Supabase để tạo dữ liệu mới. Mốc 1794121500000 ms = 14:05 08/11/2026 giờ Việt Nam.

**Test tự động:**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN5-U01` | Unit | SYNC-12 | LastSyncFormatter múi giờ thiết bị | format(1794121500000L, Asia/Ho_Chi_Minh) và format(1794121500000L, UTC) | '14:05 08/11/2026' và '07:05 08/11/2026' | `TEST/presentation/sync/LastSyncFormatterTest.java` | DP-9-L3 (19/11/2026, Long) | Chưa chạy |
| `TN5-U02` | Unit | SYNC-12 | Chưa có lần đồng bộ nào | format(null, zone) | 'chưa có' | `TEST/presentation/sync/LastSyncFormatterTest.java` | DP-9-L3 (19/11/2026, Long) | Chưa chạy |
| `TN5-U03` | Unit | SYNC-10 | Kéo khi online, thành công | FakeSyncRepository online; requestRefresh(); status IDLE->SYNCING->IDLE | refreshing true rồi false; requestSyncNowCalls = 1; event SUCCESS 'Đã đồng bộ' | `TEST/presentation/sync/SyncRefreshViewModelTest.java` | DP-10-L1 (20/11/2026, Long) | Chưa chạy |
| `TN5-U04` | Unit | SYNC-10 | Kéo khi offline | isOnline = false; requestRefresh() | refreshing không bao giờ true; event OFFLINE 'Không có mạng, dữ liệu sẽ đồng bộ khi có mạng'; requestSyncNowCalls = 1 | `TEST/presentation/sync/SyncRefreshViewModelTest.java` | DP-10-L1 (20/11/2026, Long) | Chưa chạy |
| `TN5-U05` | Unit | SYNC-10 | Kết thúc bằng lỗi | status SYNCING->ERROR; getLastSyncError = 'Máy chủ phản hồi lỗi (mã 503)' | refreshing false; event ERROR kèm đúng chuỗi lỗi | `TEST/presentation/sync/SyncRefreshViewModelTest.java` | DP-10-L1 (20/11/2026, Long) | Chưa chạy |
| `TN5-U06` | Unit | SYNC-10 | Không bắt đầu được sau 8 giây | requestRefresh() rồi gọi onRefreshTimeout() khi chưa từng thấy SYNCING | refreshing false; event NOT_STARTED 'Không thể đồng bộ lúc này, thử lại sau' | `TEST/presentation/sync/SyncRefreshViewModelTest.java` | DP-10-L1 (20/11/2026, Long) | Chưa chạy |
| `TN5-U07` | Unit | SYNC-10 | Kéo liên tiếp | requestRefresh() hai lần khi đang refreshing | requestSyncNowCalls = 1 | `TEST/presentation/sync/SyncRefreshViewModelTest.java` | DP-10-L1 (20/11/2026, Long) | Chưa chạy |
| `TN5-U08` | Unit | SYNC-11 | ForegroundSyncObserver đủ điều kiện | isLoggedIn = true; onForeground(now = 100_000) ; rồi onForeground(now = 100_000 + 30_000) ; rồi onForeground(now = 100_000 + 60_000) | requestSyncCalls: 1 sau lần 1; vẫn 1 sau lần 2 (30 giây); thành 2 sau lần 3 (đủ 60 giây) | `TEST/data/sync/ForegroundSyncObserverTest.java` | DP-11-L1 (21/11/2026, Long) | Chưa chạy |
| `TN5-U09` | Unit | SYNC-11 | Chưa đăng nhập | isLoggedIn = false; onForeground(now) | requestSyncCalls = 0 | `TEST/data/sync/ForegroundSyncObserverTest.java` | DP-11-L1 (21/11/2026, Long) | Chưa chạy |
| `TN5-I01` | Instrumented | SYNC-12, NF-11 | SyncPreferences thời điểm đồng bộ thành công theo người dùng | setLastSuccessAt('user-A', 1794121500000); getLastSuccessAt('user-B'); clearLastSuccessAt('user-A') | user-B trả 0 (chưa có); user-A trả 1794121500000 trước khi xoá và 0 sau khi xoá; clearPullCursors và clearLastError hiện có không bị ảnh hưởng | `ANDROIDTEST/data/sync/SyncPreferencesLastSuccessInstrumentedTest.java` | DP-9-L1 (19/11/2026, Long) | Chưa chạy |

**Kiểm thử thủ công (Dữ liệu vào cố định là các bước thực hiện):**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN5-M01` | Manual | SYNC-10 | Kéo để làm mới ở 4 màn | Ở Home, Giao dịch, Ngân sách, Mục tiêu kéo xuống; thêm 1 giao dịch ở thiết bị khác (hoặc sửa trực tiếp Supabase) trước đó | Vòng quay hiện và tắt khi xong; Snackbar 'Đã đồng bộ'; dữ liệu mới xuất hiện; màn Phân tích không có thao tác kéo | — (thủ công, DP_03 mục 2.5) | DP-13-L1 (23/11/2026, Long) | Chưa chạy |
| `TN5-M02` | Manual | SYNC-10 | Kéo khi máy bay và khi danh sách đã cuộn | Bật máy bay rồi kéo; cuộn danh sách giao dịch xuống giữa rồi vuốt lên | Máy bay: Snackbar offline, không quay mãi; danh sách đã cuộn: vuốt lên chỉ cuộn, không kích hoạt làm mới | — (thủ công, DP_03 mục 2.5) | DP-13-L1 (23/11/2026, Long) | Chưa chạy |
| `TN5-M03` | Manual | SYNC-11 | Về foreground | Đưa app xuống nền 90 giây rồi mở lại; sau đó xuống nền 20 giây rồi mở lại; xoay màn hình | Lần 1 có đồng bộ (chấm trạng thái chuyển SYNCING); lần 2 và xoay màn hình không kích hoạt | — (thủ công, DP_03 mục 2.5) | DP-13-L1 (23/11/2026, Long) | Chưa chạy |
| `TN5-M04` | Manual | SYNC-12 | Hộp thoại có dòng đồng bộ lần cuối | Chạm biểu tượng đồng bộ ở 3 trạng thái (IDLE, SYNCING, ERROR bằng cách tắt server) | Dòng 'Đồng bộ lần cuối: HH:mm dd/MM/yyyy' ở cả 3 trạng thái; tài khoản mới chưa đồng bộ hiện 'chưa có' | — (thủ công, DP_03 mục 2.5) | DP-13-L1 (23/11/2026, Long) | Chưa chạy |
| `TN5-M05` | Manual | SYNC-10, SYNC-11, SYNC-12 | Hồi quy đăng xuất 18.5 và đồng bộ | Thực hiện đăng xuất khi còn dữ liệu chờ đẩy, khi offline, khi pull-to-refresh đang chạy | Luồng kiểm tra pending, đồng bộ cuối 10 giây, hộp thoại xác nhận chạy đúng như trước; sau đăng xuất 'Đồng bộ lần cuối' của tài khoản đó bị xoá | — (thủ công, DP_03 mục 2.5) | DP-13-L1 (23/11/2026, Long) | Chưa chạy |


### 2.6. TN-6: Gợi ý giao dịch định kỳ từ lịch sử (FIN-17, FIN-18, FIN-19)

Bộ BD1 đến BD20 và ví dụ ngày điền sẵn ở DP_02 mục 7.4 và 7.6. Ca thủ công dùng dữ liệu BD1 (260.000 ngày 5 của ba tháng 08, 09, 10/2026 với `today` = 2026-11-08).

**Test tự động:**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN6-U01` | Unit | FIN-17 | BD1 chuỗi 3 tháng đủ điều kiện | today 2026-11-08, zone Asia/Ho_Chi_Minh; expense cat-ent: 05/08, 05/09, 05/10/2026, mỗi giao dịch 260.000 | 1 ứng viên {expense, cat-ent, amount 260.000, day 5, months 3} | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U02` | Unit | FIN-17 | BD2 chỉ 2 tháng | cat-ent 05/09 và 05/10, 260.000 | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U03` | Unit | FIN-17 | BD3 lệch số tiền quá 10% | cat-ent ngày 5: 08 = 200.000; 09 = 200.000; 10 = 230.000 | không có ứng viên (\|200.000-230.000\| x 100 = 3.000.000 > 230.000 x 10 = 2.300.000) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U04` | Unit | FIN-17 | BD4 lệch số tiền trong 10% so với giao dịch mới nhất | cat-ent ngày 5: 08 = 210.000; 09 = 220.000; 10 = 230.000 | 1 ứng viên amount 230.000, months 3 (20.000 x 100 = 2.000.000 <= 2.300.000) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U05` | Unit | FIN-17 | BD5 lệch ngày 3 | cat-ent 100.000: 05/08, 08/09, 05/10 | 1 ứng viên day 5 months 3 (\|8-5\| = 3) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U06` | Unit | FIN-17 | BD6 lệch ngày 4 | cat-ent 100.000: 05/08, 09/09, 05/10 | không có ứng viên (\|9-5\| = 4 > 3) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U07` | Unit | FIN-17 | BD7 thiếu tháng giữa | cat-ent 100.000 ngày 5 chỉ tháng 08 và 10 | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U08` | Unit | FIN-17 | BD8 tháng có 2 giao dịch | cat-ent 100.000: 05/08, 05/09, 20/09, 05/10 | không có ứng viên (tháng 09 không đơn lẻ làm đứt chuỗi, chuỗi chỉ còn tháng 10) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U09` | Unit | FIN-17 | BD9 giao dịch do Worker sinh | 3 giao dịch tháng 08, 09, 10 đều có recurrenceParentId = 'tpl-1' | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U10` | Unit | FIN-17 | BD10 đã có mẫu định kỳ cùng loại và danh mục | dữ liệu BD1 cộng 1 mẫu (isRecurring = true, recurrenceParentId = null, chưa xoá, expense, cat-ent) | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U11` | Unit | FIN-17 | BD11 giao dịch đã xoá | dữ liệu BD1 nhưng giao dịch tháng 09 isDeleted = true | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U12` | Unit | FIN-17, NF-11 | BD12 giao dịch của người dùng khác | dữ liệu BD1 nhưng userId = 'user-B' khi gọi với 'user-A' | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-6-V2 (16/11/2026, Vương) | Chưa chạy |
| `TN6-U13` | Unit | FIN-17 | BD13 ngày 31 và tháng 2 | today 2027-04-10; cat-rent 5.000.000: 31/01/2027, 28/02/2027, 31/03/2027 | 1 ứng viên day 31, months 3 (tháng 2 có hiệu lực ngày min(31, 28) = 28, lệch 0) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U14` | Unit | FIN-17 | BD14 múi giờ +07 | cat-ent 90.000 tại 2026-07-31T17:30Z, 2026-08-31T17:30Z, 2026-09-30T17:30Z; zone Asia/Ho_Chi_Minh; today 2026-11-08 | 1 ứng viên day 1, months 3 (giờ địa phương là 01/08, 01/09, 01/10) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U15` | Unit | FIN-17 | BD15 cùng dữ liệu BD14 ở múi giờ UTC | như BD14 nhưng zone UTC | không có ứng viên (tháng 07, 08, 09: tháng neo 09 không phải tháng này hay tháng trước) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U16` | Unit | FIN-17 | BD16 thu nhập định kỳ | income cat-salary 15.000.000 ngày 10: 08, 09, 10/2026 | 1 ứng viên type income, amount 15.000.000, day 10, months 3 | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U17` | Unit | FIN-17 | BD17 không có danh mục | dữ liệu BD1 nhưng categoryId = null | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U18` | Unit | FIN-19 | BD18 đã bỏ qua | dữ liệu BD1 và dismissedKeys = {'expense\|cat-ent'} | không có ứng viên | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U19` | Unit | FIN-17 | BD19 tháng neo là tháng hiện tại | today 2026-11-08; cat-ent 100.000 ngày 5 tháng 09, 10, 11 | 1 ứng viên months 3 (giao dịch 05/11 đã xảy ra) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U20` | Unit | FIN-17 | BD20 giao dịch ở tương lai | today 2026-11-04; như BD19 | không có ứng viên (05/11 sau hôm nay bị loại, chuỗi còn tháng 10 và 09 = 2) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U21` | Unit | FIN-17 | Thứ tự kết quả | BD1 (260.000, 3 tháng) cộng cat-rent 5.000.000 ngày 1 các tháng 07, 08, 09, 10 | cat-rent đứng trước (4 tháng > 3 tháng) | `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | DP-7-V1 (17/11/2026, Vương) | Chưa chạy |
| `TN6-U22` | Unit | FIN-18 | Ngày điền sẵn: đã qua trong tháng | today 2026-11-08, day 5 | 2026-12-05 | `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java` | DP-9-V1 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U23` | Unit | FIN-18 | Ngày điền sẵn: đúng hôm nay thì sang tháng sau | today 2026-11-08, day 8 | 2026-12-08 | `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java` | DP-9-V1 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U24` | Unit | FIN-18 | Ngày điền sẵn: ngày 31 tháng 11 | today 2026-11-08, day 31 | 2026-11-30 | `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java` | DP-9-V1 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U25` | Unit | FIN-18 | Ngày điền sẵn sang năm sau thì dùng hôm nay | today 2026-12-10, day 5 | 2026-12-10 (lần kế tiếp 05/01/2027 vượt hết năm hiện tại) | `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java` | DP-9-V1 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U26` | Unit | FIN-18 | Ngày điền sẵn trong cùng năm | today 2026-12-10, day 20 | 2026-12-20 | `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java` | DP-9-V1 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U27` | Unit | FIN-17, FIN-19 | RecurringSuggestionViewModel hiện ứng viên đầu tiên | FakeTransactionRepository dữ liệu BD1; prefs rỗng | state Success với 1 ứng viên (260.000, ngày 5, 3 tháng); không dữ liệu thì Empty | `TEST/presentation/transaction/RecurringSuggestionViewModelTest.java` | DP-9-V2 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U28` | Unit | FIN-19 | Bỏ qua gợi ý | dismiss() trên ứng viên BD1 | prefs có khoá 'expense\|cat-ent' cho user hiện tại; state chuyển Empty | `TEST/presentation/transaction/RecurringSuggestionViewModelTest.java` | DP-9-V2 (19/11/2026, Vương) | Chưa chạy |
| `TN6-U29` | Unit | FIN-18 | Chấp nhận gợi ý tạo đúng đối số | accept() với ứng viên BD1, today 2026-11-08 | đối số: prefillAmount 260000, prefillType 'expense', prefillCategoryId 'cat-ent', prefillOccurredAt = đầu ngày 2026-12-05, prefillRecurringDay 5 | `TEST/presentation/transaction/RecurringSuggestionViewModelTest.java` | DP-9-V2 (19/11/2026, Vương) | Chưa chạy |
| `TN6-I01` | Instrumented | FIN-19, NF-11 | RecurringSuggestionPreferences theo người dùng | dismiss('user-A','expense\|cat-ent'); đọc user-B; clearForUser('user-A') | user-B không thấy khoá; sau clearForUser user-A rỗng | `ANDROIDTEST/data/recurring/RecurringSuggestionPreferencesInstrumentedTest.java` | DP-8-V1 (18/11/2026, Vương); DP-22-V1 (02/12/2026, Vương) | Chưa chạy |

**Kiểm thử thủ công (Dữ liệu vào cố định là các bước thực hiện):**

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TN6-M01` | Manual | FIN-17, FIN-18 | Chấp nhận gợi ý | Nạp 3 tháng giao dịch Netflix 260.000 ngày 5; mở Home; bấm Tạo | Thẻ 'Tạo giao dịch định kỳ?' hiện; form mở với số tiền, loại, danh mục, ghi chú điền sẵn, công tắc định kỳ bật, 'Lặp lại vào ngày 5 hằng tháng'; Lưu mới tạo mẫu | — (thủ công, DP_03 mục 2.6) | DP-22-V2 (02/12/2026, Vương); DP-27-V1 (07/12/2026, Vương) | Chưa chạy |
| `TN6-M02` | Manual | FIN-19 | Bỏ qua và đa tài khoản | Bấm Bỏ qua, mở lại app; đăng nhập tài khoản B cùng dữ liệu; đăng xuất tài khoản A rồi đăng nhập lại | Thẻ không hiện lại cho A; B vẫn thấy; sau đăng xuất A thấy lại thẻ | — (thủ công, DP_03 mục 2.6) | DP-22-V2 (02/12/2026, Vương); DP-27-V1 (07/12/2026, Vương) | Chưa chạy |
| `TN6-M03` | Manual | FIN-18 | Ghi nhận hành vi hai giao dịch cùng tháng của mẫu | Lưu mẫu từ gợi ý (ngày điền sẵn 05/12), đợi RecurringTransactionWorker chạy ở tháng đó (hoặc đổi ngày máy), đếm giao dịch trong tháng | Ghi lại số giao dịch trong tháng đến hạn (hành vi hiện có của Worker tạo thêm 1 bản sinh cùng tháng với mẫu); không sửa Worker; kết quả đưa vào DP_01 mục 8 | — (thủ công, DP_03 mục 2.6) | DP-22-V2 (02/12/2026, Vương) | Chưa chạy |
| `TN6-M04` | Manual | FIN-18 | Tháng 12 sang tháng 1 | Đặt ngày máy 10/12/2026, bấm Tạo cho gợi ý ngày 5 | Form điền ngày 10/12/2026 và lưu được (không báo ngày quá xa) | — (thủ công, DP_03 mục 2.6) | DP-22-V2 (02/12/2026, Vương) | Chưa chạy |
| `TN6-M05` | Manual | FIN-17 | Không gọi mạng | Bật máy bay, mở Home | Thẻ gợi ý vẫn hiện từ dữ liệu cục bộ | — (thủ công, DP_03 mục 2.6) | DP-22-V2 (02/12/2026, Vương) | Chưa chạy |


### 2.7. Hợp đồng dùng chung (NF-11, FIN-20)

Các test dưới đây kiểm tra hai hợp đồng C1 và C2 (DP_02 mục 4.2). Các lần chạy hồi quy `TNX-R01` đến `TNX-R06` ở mục 7.

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TNX-U01` | Unit | NF-11 | UserSessionCleaners gọi mọi bộ dọn | clearAll({cleanerA, cleanerB}, 'user-A') | cleanerA và cleanerB mỗi bộ nhận đúng 1 lần 'user-A' | `TEST/core/auth/UserSessionCleanersTest.java` | DP-1-L1 (11/11/2026, Long) | Chưa chạy |
| `TNX-U02` | Unit | NF-11 | Một bộ dọn ném lỗi | cleanerA ném RuntimeException, cleanerB bình thường | cleanerB vẫn được gọi; clearAll không ném lỗi | `TEST/core/auth/UserSessionCleanersTest.java` | DP-1-L1 (11/11/2026, Long) | Chưa chạy |
| `TNX-U03` | Unit | NF-11 | userId null | clearAll({cleanerA}, null) | cleanerA nhận null | `TEST/core/auth/UserSessionCleanersTest.java` | DP-1-L1 (11/11/2026, Long) | Chưa chạy |
| `TNX-U04` | Unit | FIN-20 | Form nhận prefill số tiền, loại, ngày, ghi chú | SavedStateHandle: prefillAmount=135000, prefillType='expense', prefillOccurredAt=T, prefillNote='HIGHLANDS COFFEE' | getAmount()=135000; getType()='expense'; getOccurredAt()=T; getNote()='HIGHLANDS COFFEE'; isRecurring()=false | `TEST/presentation/transaction/AddEditTransactionViewModelTest.java` | DP-7-V2 (17/11/2026, Vương) | Chưa chạy |
| `TNX-U05` | Unit | FIN-20, FIN-18 | Form nhận prefill định kỳ | prefillRecurringDay=5 | isRecurring()=true; getRecurringDay()=5 | `TEST/presentation/transaction/AddEditTransactionViewModelTest.java` | DP-7-V2 (17/11/2026, Vương) | Chưa chạy |
| `TNX-U06` | Unit | FIN-20 | Chế độ sửa bỏ qua prefill | transactionId='tx-1' kèm prefillAmount=999 | VM nạp giao dịch tx-1, getAmount() là số tiền của tx-1 | `TEST/presentation/transaction/AddEditTransactionViewModelTest.java` | DP-7-V2 (17/11/2026, Vương) | Chưa chạy |
| `TNX-U07` | Unit | FIN-20 | Không có prefill thì giữ mặc định | không có khoá prefill* | amount 0, type 'expense', recurring false, recurringDay = ngày hôm nay (hành vi hiện có) | `TEST/presentation/transaction/AddEditTransactionViewModelTest.java` | DP-7-V2 (17/11/2026, Vương) | Chưa chạy |
| `TNX-U08` | Unit | FIN-20, AI-14 | prefillNote kích hoạt gợi ý danh mục | prefillNote='HIGHLANDS COFFEE'; FakeAiRepository; tiến thời gian qua debounce theo cách test hiện có | FakeAiRepository.categorize được gọi đúng 1 lần với 'HIGHLANDS COFFEE' | `TEST/presentation/transaction/AddEditTransactionViewModelTest.java` | DP-7-V2 (17/11/2026, Vương) | Chưa chạy |
| `TNX-I01` | Instrumented | FIN-20 | TransactionPrefillArgs đóng gói Bundle | toBundle(135000, 'expense', T, 'HIGHLANDS COFFEE', 'cat-food', 0) rồi đọc lại bằng hằng số khoá | mọi khoá đọc lại đúng giá trị; khoá không dùng không có mặt hoặc bằng mặc định | `ANDROIDTEST/presentation/transaction/TransactionPrefillArgsInstrumentedTest.java` | DP-1-L2 (11/11/2026, Long) | Chưa chạy |


## 3. Quy trình đo OCR trên hoá đơn thật (TN2-Q01, CXM-07)

### 3.1. Mục đích và nguyên tắc

- Mục đích: có số đo thực cho câu hỏi 'ML Kit đọc hoá đơn tiếng Việt của nhóm đến mức nào' (CXM-07). Tài liệu của ML Kit liệt kê tiếng Việt ở mức 'accepted' nhưng không cam kết độ chính xác dấu (DP_02 mục 0.1), nên không có con số nào được coi là biết trước.
- Không đặt ngưỡng đạt hay không đạt. Kết quả đo chỉ là số đếm thô và mô tả lỗi; báo cáo không dùng chữ 'chính xác bằng bao nhiêu phần trăm' như một cam kết của sản phẩm.
- Đo trên bản debug đã gộp có cả Quét hoá đơn (Long, DP-8-L1, DP-13-L2) và form nhận prefill (Vương, DP-7-V2). Mỗi người đo bộ hoá đơn của mình, độc lập nhau; Long tổng hợp sau.
- Quyền riêng tư: ảnh hoá đơn và CSV giá trị đúng nằm ngoài kho git (`~/plix_receipts/long/`, `~/plix_receipts/vuong/`), không commit, không gửi lên bất kỳ dịch vụ nào. Báo cáo trong kho chỉ chứa số đếm thô và mô tả lỗi, không chép tên cửa hàng hay số tiền của từng hoá đơn.

### 3.2. Cách chọn hoá đơn đa dạng (18 tờ: Long 10, Vương 8)

| Nhóm | Đặc điểm cần có | Số tờ Long | Số tờ Vương |
|---|---|---|---|
| A | Siêu thị: nhiều dòng hàng, nhiều con số (đơn giá, số lượng, thành tiền), có dòng tổng cộng cuối | 3 | 1 |
| B | Quán cà phê, trà sữa: hoá đơn ngắn, tên cửa hàng viết hoa, in nhiệt | 2 | 0 |
| C | Quán ăn, nhà hàng: có VAT, phí phục vụ, khác biệt giữa 'tạm tính' và 'thanh toán' | 2 | 2 |
| D | Cửa hàng tiện lợi: có tạm tính, giảm giá, tiền khách đưa, tiền thừa (các con số không phải tổng) | 1 | 1 |
| E | In nhiệt phai màu hoặc mờ | 0 | 2 |
| F | Có chiết khấu hoặc giảm giá ở cuối hoá đơn | 0 | 1 |
| G | Nhăn, gấp hoặc cong | 1 | 0 |
| H | Chụp thiếu sáng hoặc hơi nghiêng | 1 | 1 |
| Tổng | 18 tờ | 10 | 8 |

Yêu cầu chung: mỗi tờ là hoá đơn thật của chính người chụp (không dùng hoá đơn mạng); giữ nguyên ngày in của hoá đơn thật, các dạng `dd/MM/yyyy` và `dd-MM-yy` đều chấp nhận; Vương ưu tiên các nhóm E, F, C để khác bộ của Long. Tổng 18 tờ nằm trong khoảng 15 đến 20 theo yêu cầu.

### 3.3. Cách chụp, ghi giá trị đúng và cách đo

1. Chụp trước (DP-2-L1 cho Long, DP-8-V2 cho Vương) bằng camera điện thoại, lưu trong thư viện ảnh của máy; mỗi tờ một ảnh, chụp một lần.
2. Ghi `receipts_<tên>.csv` (ngoài git) với cột: `tên tệp`, `tổng tiền đúng` (đồng, số nguyên), `ngày đúng` (`dd/MM/yyyy`), `tên cửa hàng đúng`, `loại giấy`, `điều kiện chụp`, `nhóm` (A đến H).
3. Đo (DP-21-L1 cho Long, DP-20-V2 cho Vương): cài bản debug đã gộp; với từng ảnh dùng 'Chọn từ thư viện' (để đo đúng cùng một ảnh và không phụ thuộc lần chụp); bấm giờ từ lúc chọn ảnh đến lúc form Thêm giao dịch mở; ghi vào `ket_qua_do_<tên>.csv` (ngoài git) theo mục 3.4. Lần quét đầu sau khi cài mới được ghi riêng cùng điều kiện mạng (liên quan CXM-08), không tính vào thời gian chung.
4. Ghi thêm: kiểu máy hoặc emulator, phiên bản Android, có Google Play services hay không, trạng thái mạng lúc đo.
5. Không sửa mã hay quy tắc `ReceiptTextParser` trong lúc đo để chạy cho đẹp số liệu; lỗi điển hình ghi lại để quyết định riêng ở DP-22-L2 (sửa lỗi) nếu thuộc phạm vi.

### 3.4. Chỉ tiêu ghi nhận cho mỗi hoá đơn

| Chỉ tiêu | Giá trị ghi | Định nghĩa |
|---|---|---|
| Tổng tiền | đúng / sai / không đọc được | 'đúng' khi số tiền điền sẵn trên form bằng đúng `tổng tiền đúng`; 'không đọc được' khi form báo 'Không đọc được số tiền trên hoá đơn' |
| Cảnh báo chưa chắc chắn | có / không | có khi form hiện 'Số tiền chưa chắc chắn, vui lòng kiểm tra' (`totalSource = FALLBACK_MAX`) |
| Ngày | đúng / sai / không đọc được | 'đúng' khi ngày điền sẵn trùng `ngày đúng`; 'không đọc được' khi form dùng ngày hôm nay |
| Tên cửa hàng | đúng / chấp nhận được / sai / không có | 'đúng' khi trùng `tên cửa hàng đúng` không phân biệt hoa thường; 'chấp nhận được' khi vẫn nhận ra cửa hàng nhưng sai hoặc thiếu dấu hoặc thiếu từ; 'không có' khi ghi chú để trống |
| Dấu tiếng Việt | giữ / một phần / mất / không có chữ có dấu | quan sát trên tên cửa hàng ở ô ghi chú (chỉ đoạn chữ này hiển thị cho người dùng) |
| Thời gian | giây | từ lúc chọn ảnh đến lúc form mở, đo bằng đồng hồ bấm giờ |
| Ghi chú lỗi | văn bản ngắn | ví dụ 'chọn dòng tạm tính', 'đọc 0 thành O', 'mất dấu' (không chép số tiền hay tên cửa hàng thật vào tài liệu trong kho) |

### 3.5. Bảng ghi kết quả (để trống; điền khi đã đo)

Mỗi dòng ứng với một hoá đơn (mã `R-L` của Long, `R-V` của Vương) với nhóm ở mục 3.2. Giá trị 'Chưa đo' được thay bằng kết quả thật ở `docs/TN2_KET_QUA_DO_OCR.md` (DP-22-L1).

| Mã | Nhóm | Tổng tiền | Cảnh báo chưa chắc chắn | Ngày | Tên cửa hàng | Dấu tiếng Việt | Thời gian (giây) | Ghi chú lỗi |
|---|---|---|---|---|---|---|---|---|
| R-L01 | A | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L02 | A | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L03 | A | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L04 | B | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L05 | B | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L06 | C | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L07 | C | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L08 | D | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L09 | G | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-L10 | H | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V01 | A | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V02 | C | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V03 | C | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V04 | D | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V05 | E | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V06 | E | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V07 | F | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| R-V08 | H | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo | Chưa đo |

**Bảng tổng hợp số đếm thô** (điền ở DP-22-L1; không có cột đạt hay không đạt):

| Chỉ tiêu | Số hoá đơn đúng | Số hoá đơn sai | Không đọc được hoặc không có | Tổng số hoá đơn đo |
|---|---|---|---|---|
| Tổng tiền | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| Ngày | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| Tên cửa hàng (đúng) | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| Tên cửa hàng (chấp nhận được) | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| Dấu tiếng Việt (giữ) | Chưa đo | Chưa đo | Chưa đo | Chưa đo |
| Có cảnh báo chưa chắc chắn | Chưa đo | Chưa đo | Chưa đo | Chưa đo |

### 3.6. Cách tổng hợp và báo cáo

- Gộp hai CSV thành bảng trong `docs/TN2_KET_QUA_DO_OCR.md` (DP-22-L1, Long); với mỗi chỉ tiêu ghi số đếm thô 'x trên n hoá đơn'; liệt kê lỗi điển hình theo nhóm hoá đơn; thời gian ghi nhỏ nhất, lớn nhất và trung vị của các giá trị đã đo (không đặt mục tiêu).
- Kết luận CXM-07 là câu mô tả số liệu đã đo ('trên 18 hoá đơn, x tờ đúng tổng tiền' với x là số đã đếm), không phải lời cam kết cho người dùng cuối.
- Nếu thiếu CSV của Vương ở DP-22-L1: Long tổng hợp phần của mình, ghi rõ số hoá đơn còn thiếu và bổ sung ở DP-24-L2 (DP_04 mục 6).
- Giao diện và tài liệu hướng dẫn chỉ dùng cách nói 'điền sẵn để bạn kiểm tra', không nói 'tự động chính xác'.

## 4. Kiểm thử đăng xuất, hết phiên, mất mạng và nhiều tài khoản

Mỗi dòng nêu hành vi mong đợi (suy ra từ DP_02 mục 1.8, 2.8, 3.7, 5.7, 6.7, 7.7) và test kiểm chứng.

| Tính năng | Đăng xuất | Hết phiên hoặc chưa đăng nhập | Mất mạng | Nhiều tài khoản trên một máy |
|---|---|---|---|---|
| TN-1 | Không lưu dữ liệu theo người dùng; access token xác minh của luồng đổi mật khẩu chỉ giữ trong RAM của `AuthManager`, không lưu phiên (DP_02 mục 1.4, 1.8) | Quên mật khẩu dùng được khi chưa đăng nhập (TN1-M01); Đổi mật khẩu gặp 401 thì báo 'Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại' và đưa về Đăng nhập bằng luồng `sessionExpiredLiveData` hiện có (DP_02 mục 1.8; phần hết phiên đã có test hiện có `AuthAuthenticatorTest`, không thêm ca mới) | Mỗi thao tác báo 'Không có kết nối mạng', giữ ô nhập (TN1-M06) | Đổi mật khẩu chỉ ảnh hưởng tài khoản đang đăng nhập (TN1-M07) |
| TN-2 | Ảnh tạm không gắn người dùng, được dọn khi mở app (TN2-M05, TN2-I02) | Màn quét chỉ có sau đăng nhập; không dữ liệu theo người dùng | Quét chạy được nếu mô hình sẵn sàng; không có gợi ý danh mục (TN2-M03; CXM-08) | Không có trạng thái theo người dùng; prefill chỉ nằm trong form |
| TN-3 | `ReminderPreferences.clearForUser` xoá cấu hình và huỷ lịch (TN3-I01, TN3-M05) | Worker tự huỷ khi `isLoggedIn()` sai; không phát thông báo (TN3-M05) | Không ảnh hưởng, nhắc chạy hoàn toàn trên máy (TN3-M01) | Cấu hình tách theo `user_id`, tài khoản mới thấy ba công tắc tắt (TN3-I01, TN3-M05) |
| TN-4 | Không lưu trạng thái; không cần bộ dọn | Tính từ dữ liệu của người dùng hiện tại | Vẫn hiển thị (TN4-M01) | Chỉ tính dữ liệu tài khoản hiện tại (TN4-U04, TN4-M04) |
| TN-5 | `last_success_at_<userId>` bị xoá cùng con trỏ kéo; luồng 18.5 giữ nguyên (TN5-I01, TN5-M05) | Foreground sync bỏ qua khi chưa đăng nhập (TN5-U09) | Kéo báo 'Không có mạng, dữ liệu sẽ đồng bộ khi có mạng' (TN5-U04, TN5-M02) | 'Đồng bộ lần cuối' theo `user_id`; tài khoản mới 'chưa có' (TN5-I01, TN5-M04) |
| TN-6 | `RecurringSuggestionPreferences.clearForUser` qua hợp đồng C1 (TN6-I01, TN6-M02) | Tính theo người dùng hiện tại | Thẻ vẫn hiện từ dữ liệu cục bộ (TN6-M05) | Bỏ qua của A không ảnh hưởng B (TN6-I01, TN6-M02) |
| Dùng chung | Mọi bộ dọn gọi đúng một lần; lỗi một bộ không chặn các bộ khác (TNX-U01 đến TNX-U03) | Không có | Không có | Không có |

## 5. Truy vết yêu cầu sang test

Mỗi yêu cầu có ít nhất một test; khoá chính của truy vết đầy đủ nằm ở DP_01 mục 9.

| Yêu cầu | Test (DP_03) |
|---|---|
| AUTH-14 | TN1-M01, TN1-M02, TN1-M03, TN1-M04, TN1-M05, TN1-M06, TN1-U01, TN1-U03, TN1-U04, TN1-U05, TN1-U06, TN1-U07, TN1-U08, TN1-U09, TN1-U10, TN1-U11, TN1-U12 |
| AUTH-15 | TN1-M06, TN1-M07, TN1-U02, TN1-U03, TN1-U04, TN1-U05, TN1-U13, TN1-U14, TN1-U15 |
| AUTH-16 | TN1-M03, TN1-M08, TN1-U01, TN1-U02, TN1-U12 |
| AI-08 | TN2-M01, TN2-M02, TN2-M03, TN2-M07, TN2-M08, TN2-Q01, TN2-U20, TN2-U21, TN2-U22, TN2-U24 |
| AI-13 | TN2-M07, TN2-Q01, TN2-U01, TN2-U02, TN2-U03, TN2-U04, TN2-U05, TN2-U06, TN2-U07, TN2-U08, TN2-U09, TN2-U10, TN2-U11, TN2-U12, TN2-U13, TN2-U14, TN2-U15, TN2-U16, TN2-U17, TN2-U18, TN2-U19 |
| AI-14 | TN2-M03, TN2-M04, TNX-U08 |
| SEC-10 | TN2-I01, TN2-I02, TN2-M05, TN2-M06, TN2-M08, TN2-U20, TN2-U22, TN2-U23, TNX-R04 |
| FIN-10 | TN3-M01, TN3-M02, TN3-M08, TN3-U01, TN3-U02, TN3-U03, TN3-U04, TN3-U12 |
| FIN-11 | TN3-M06, TN3-U05, TN3-U06, TN3-U07, TN3-U08 |
| FIN-12 | TN3-M07, TN3-U09, TN3-U10 |
| FIN-13 | TN3-I01, TN3-M03, TN3-M04, TN3-M05, TN3-M08, TN3-U11, TN3-U12, TN3-U13 |
| FIN-14 | TN4-M01, TN4-M04, TN4-U01, TN4-U02, TN4-U03, TN4-U04, TN4-U14 |
| FIN-15 | TN4-M02, TN4-M04, TN4-U05, TN4-U06, TN4-U07, TN4-U08, TN4-U09, TN4-U15 |
| FIN-16 | TN4-M03, TN4-M04, TN4-U10, TN4-U11, TN4-U12, TN4-U13, TN4-U16 |
| SYNC-10 | TN5-M01, TN5-M02, TN5-M05, TN5-U03, TN5-U04, TN5-U05, TN5-U06, TN5-U07 |
| SYNC-11 | TN5-M03, TN5-M05, TN5-U08, TN5-U09 |
| SYNC-12 | TN5-I01, TN5-M04, TN5-M05, TN5-U01, TN5-U02 |
| FIN-17 | TN6-M01, TN6-M05, TN6-U01, TN6-U02, TN6-U03, TN6-U04, TN6-U05, TN6-U06, TN6-U07, TN6-U08, TN6-U09, TN6-U10, TN6-U11, TN6-U12, TN6-U13, TN6-U14, TN6-U15, TN6-U16, TN6-U17, TN6-U19, TN6-U20, TN6-U21, TN6-U27 |
| FIN-18 | TN6-M01, TN6-M03, TN6-M04, TN6-U22, TN6-U23, TN6-U24, TN6-U25, TN6-U26, TN6-U29, TNX-U05 |
| FIN-19 | TN6-I01, TN6-M02, TN6-U18, TN6-U27, TN6-U28 |
| FIN-20 | TNX-I01, TNX-U04, TNX-U05, TNX-U06, TNX-U07, TNX-U08 |
| NF-11 | TN3-I01, TN3-M05, TN3-U08, TN5-I01, TN6-I01, TN6-U12, TNX-U01, TNX-U02, TNX-U03 |
| NF-12 | TNX-R01, TNX-R02, TNX-R03, TNX-R04, TNX-R05, TNX-R06 |

## 6. Môi trường và dữ liệu thử

- Máy phát triển: Windows (lệnh `gradlew.bat` theo `docs/BAO_CAO_KIEM_THU.md` mục 2); Android Studio với emulator có Google Play (cần cho ML Kit qua Google Play services, CXM-08) và một thiết bị thật nếu có để đo nhắc nhở và máy ảnh.
- Backend: dùng bản Render hiện có cho các ca đồng bộ và gợi ý danh mục; không có thay đổi backend nên chỉ cần `python -m pytest -q` để xác nhận (TNX-R03).
- Tài khoản thử: tài khoản Supabase thử của nhóm; ít nhất hai tài khoản (A, B) cho các ca nhiều tài khoản.
- Dữ liệu cố định: HD1 đến HD4 (DP_02 mục 2.7), T4-1 (mục 5.5), BD1 đến BD20 (mục 7.4), ví dụ nhắc nhở (mục 3.4), mốc 1794121500000 ms (mục 6.4).
- Không có bí mật nào (mật khẩu, mã xác nhận, access token, ảnh hoá đơn) được ghi vào tài liệu, log hay kho git.

## 7. Hồi quy toàn bộ và quy ước cập nhật số test

### 7.1. Các lần chạy hồi quy

| Mã test | Loại | Yêu cầu | Mô tả | Dữ liệu vào cố định | Kết quả mong đợi | Tệp test | Công việc (ngày, người) | Kết quả |
|---|---|---|---|---|---|---|---|---|
| `TNX-R01` | Unit | NF-12 | Hồi quy toàn bộ unit test Android | gradlew.bat testDebugUnitTest --rerun (trong android) | 409 test hiện có cộng số test mới trong DP_03 mục 7 đều đạt, 0 lỗi | — (thủ công, DP_03 mục 7) | DP-24-V1 (04/12/2026, Vương); DP-26-L1 (06/12/2026, Long) | Chưa chạy |
| `TNX-R02` | Instrumented | NF-12 | Hồi quy test instrumented | gradlew.bat connectedDebugAndroidTest (trong android) trên emulator | 29 test hiện có (2 test hiệu năng đã biết) cộng test mới; ghi nhận kết quả theo BAO_CAO_KIEM_THU mục 2 | — (thủ công, DP_03 mục 7) | DP-26-L1 (06/12/2026, Long) | Chưa chạy |
| `TNX-R03` | Manual | NF-12 | Hồi quy backend | python -m pytest -q (trong backend) | 379 test hiện có đều đạt (backend không đổi) | — (thủ công, DP_03 mục 7) | DP-26-L1 (06/12/2026, Long) | Chưa chạy |
| `TNX-R04` | Manual | NF-12, SEC-10 | Build release R8 và chạy 6 tính năng | gradlew.bat assembleRelease, cài APK, chạy các ca thủ công chính của TN-1 đến TN-6 | APK cài được, không crash do R8 ở ML Kit, Worker nhắc nhở, SwipeRefreshLayout, ForegroundSyncObserver | — (thủ công, DP_03 mục 7) | DP-23-L1 (03/12/2026, Long); DP-25-V1 (05/12/2026, Vương); DP-27-L1 (07/12/2026, Long) | Chưa chạy |
| `TNX-R05` | Manual | NF-12 | Hồi quy luồng cốt lõi sau khi thêm 6 tính năng | đăng ký, đăng nhập, thêm/sửa/xoá giao dịch, ngân sách, mục tiêu, đồng bộ, đăng xuất (Master Plan 18.5) | hành vi như trước khi thêm tính năng; không crash | — (thủ công, DP_03 mục 7) | DP-27-L1 (07/12/2026, Long) | Chưa chạy |
| `TNX-R06` | Manual | NF-12 | Diễn tập demo | chạy theo KICH_BAN_DEMO.md đã cập nhật | 6 tính năng chạy trọn vẹn theo kịch bản, không lỗi chặn | — (thủ công, DP_03 mục 7) | DP-28-L1 (08/12/2026, Long); DP-28-V1 (08/12/2026, Vương) | Chưa chạy |


### 7.2. Lệnh và điều kiện

- Unit: `gradlew.bat testDebugUnitTest --rerun` (trong `android`). Instrumented: `gradlew.bat connectedDebugAndroidTest` (trong `android`, có emulator); hai test hiệu năng Room đã biết là không đạt (`docs/BAO_CAO_KIEM_THU.md` mục 2 và 4), ghi nhận như hiện trạng chứ không coi là lỗi mới. Backend: `python -m pytest -q` (trong `backend`).
- Build release R8: `gradlew.bat assembleRelease` khi một trong các thay đổi sau có mặt (đều có trong kế hoạch này): thư viện mới (ML Kit, SwipeRefreshLayout, lifecycle-process), Manifest (meta-data ML Kit, `uses-feature`), Worker mới (`DailyReminderWorker`, `DueReminderWorker`), DTO Gson mới (TN-1). Chạy ở DP-23-L1 (lần 1) và DP-27-L1 (lần cuối); Vương chạy thử TN-1, TN-4, TN-6 trên bản release ở DP-25-V1 và DP-27-V1.
- Tuân thủ Master Plan mục 27.2: cuối mỗi ngày build debug thành công và app chạy được.

### 7.3. Quy ước cập nhật số test trong báo cáo

Hiện trạng (`docs/BAO_CAO_KIEM_THU.md` mục 2): 409 unit, 29 instrumented (2 lỗi hiệu năng đã biết), 379 backend. Quy ước đếm giữ nguyên: một hàm `@Test` hoặc một test pytest thu thập được là một test.

| Hạng mục | Hiện có | Thêm mới theo DP_03 | Kỳ vọng tổng sau khi hoàn tất | Số chạy thực tế |
|---|---|---|---|---|
| Unit test Android | 409 | 114 | 523 | 529 (0 lỗi; hơn kỳ vọng 6, xem BAO_CAO_KIEM_THU mục 2) |
| Test instrumented Android | 29 | 6 | 35 | 35 (0 lỗi, gồm 3 test hiệu năng Room) |
| Backend (pytest) | 379 | 0 | 379 | 393 (0 lỗi; hơn kỳ vọng 14, xem BAO_CAO_KIEM_THU mục 2) |
| Tổng test tự động | 817 | 120 | 937 | 957 |

Cách cập nhật (Long, DP-26-L2): (1) chạy ba lệnh ở mục 7.2 và chép số thực tế vào cột 'Số chạy thực tế' và vào mục 2 của `docs/BAO_CAO_KIEM_THU.md`; (2) nếu số thực tế khác 'Kỳ vọng', nêu nguyên nhân (test thiếu, test thừa, lỗi) và sửa, không sửa số cho khớp; (3) thêm vào `docs/PHU_LUC_DANH_SACH_TEST.md` các tệp test mới cùng tên hàm `@Test` theo đúng định dạng hiện có (mục theo tệp, số lượng trong ngoặc, mỗi hàm một dòng); (4) bảng thủ công (38 ca) và 1 phép đo ghi ở `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md`, `docs/TN2_TN5_KET_QUA_XAC_MINH.md`, `docs/TN2_KET_QUA_DO_OCR.md` và được tóm tắt trong `docs/BAO_CAO_KIEM_THU.md` thành một mục mới 'Kiểm thử 6 tính năng bổ sung'; (5) test thủ công không cộng vào số test tự động.

Số lượng trong tài liệu này (Unit mới 114, Instrumented mới 6) là kế hoạch; số thật chỉ được ghi sau khi chạy.
