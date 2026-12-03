# DP_02 — Thiết kế chi tiết cho 6 tính năng bổ sung

Tài liệu này là thiết kế để hiện thực, bám đúng tên trong DP_01 mục 3 và mã hiện có (nguồn ở DP_01 mục 2, mã H01 đến H30). Không có mã ứng dụng nào được viết trong tài liệu; các đoạn Java chỉ là chữ ký phương thức cần có. Viết tắt đường dẫn: `J/` = `android/app/src/main/java/com/longvuong/plix/`, `R/` = `android/app/src/main/res/`, `TEST/` = `android/app/src/test/java/com/longvuong/plix/`, `ANDROIDTEST/` = `android/app/src/androidTest/java/com/longvuong/plix/`.

Mục lục: 0 Nguồn và xác minh; 1 TN-1; 2 TN-2; 3 TN-3; 4 Phần chung (4.1 Phần A bảng sở hữu tệp chung, 4.2 Phần B hợp đồng tích hợp); 5 TN-4; 6 TN-5; 7 TN-6; 8 Thay đổi cấu hình tổng hợp và kiểm tra trùng tên.

## 0. Nguồn và xác minh

### 0.1. Tài liệu chính thức đã tra (ngày tra 08/11/2026; đối chiếu lại ngày 13/11/2026: giới hạn Supabase, cấu hình CLI, ML Kit và SwipeRefreshLayout đúng như bảng)

| Chủ đề | Điều đã xác nhận | Nguồn |
|---|---|---|
| Mẫu email Supabase | Email 'Reset password' dùng mẫu 'Reset password'; biến `{{ .Token }}` là mã OTP 6 chữ số có thể dùng thay `{{ .ConfirmationURL }}`; trang không nêu thời hạn mã | supabase.com/docs/guides/auth/auth-email-templates |
| Giới hạn Supabase | '2 emails per hour' với nhà cung cấp email tích hợp; `/auth/v1/verify` tối đa 30 yêu cầu mỗi 5 phút mỗi IP; `/auth/v1/recover` mỗi người dùng cách nhau 60 giây | supabase.com/docs/guides/auth/rate-limits |
| Mật khẩu | `resetPasswordForEmail` không tiết lộ tài khoản có tồn tại; đổi mật khẩu bằng cập nhật người dùng (`updateUser`) | supabase.com/docs/guides/auth/passwords |
| Cấu hình Auth | `auth.email.otp_length` mặc định 6, `auth.email.otp_expiry` mặc định 3600 giây, `auth.email.enable_confirmations` mặc định false (giá trị của CLI cục bộ, không chắc bằng giá trị project thật) | supabase.com/docs/reference/cli/config |
| ML Kit Text Recognition v2 | Gói kèm app `com.google.mlkit:text-recognition:16.0.1` (khoảng 4 MB mỗi ngôn ngữ mỗi kiến trúc); gói qua Google Play services `com.google.android.gms:play-services-mlkit-text-recognition:19.0.2` (khoảng 260 KB), khai báo `com.google.mlkit.vision.DEPENDENCIES` giá trị `ocr` để tải khi cài, nếu không mô hình tải ở lần dùng đầu và kết quả có thể rỗng trước khi tải xong; trang liệt kê tiếng Việt (`vi`) thuộc mô hình chữ Latin ở mức 'accepted' (không cam kết độ chính xác dấu) | developers.google.com/ml-kit/vision/text-recognition/v2/android và developers.google.com/ml-kit/vision/text-recognition/v2/languages |
| WorkManager | Chu kỳ lặp tối thiểu 15 phút; thời điểm chạy thực tế 'phụ thuộc ràng buộc và tối ưu của hệ thống'; initialDelay chỉ áp dụng lần chạy đầu | developer.android.com/guide/background/persistent/getting-started/define-work |
| Báo thức chính xác | `SCHEDULE_EXACT_ALARM` bị từ chối mặc định với app cài mới nhắm API 33 trở lên; `USE_EXACT_ALARM` chỉ cho app lịch hoặc báo thức và bị Google Play hạn chế; lựa chọn thay thế là WorkManager hoặc `setWindow`. Kết luận: Plix không dùng báo thức chính xác | developer.android.com/about/versions/14/changes/schedule-exact-alarms |
| Chụp ảnh bằng Intent | `ACTION_IMAGE_CAPTURE` kèm `EXTRA_OUTPUT` và FileProvider; khai báo `uses-feature camera required=false`. Trang không nêu có cần quyền CAMERA hay không (CXM-09) | developer.android.com, trang 'Take photos' của Camera Intents |
| SwipeRefreshLayout | Bản ổn định mới nhất 1.2.0 (03/12/2025), ở chế độ bảo trì | developer.android.com/jetpack/androidx/releases/swiperefreshlayout |

### 0.2. Các điểm CẦN XÁC MINH và tác vụ xác minh

Chưa có điểm nào dưới đây được xem là đã biết. Mỗi điểm có tác vụ xác minh sớm; kết luận ghi vào tài liệu kết quả tương ứng.

| Mã | Điều cần xác minh | Cách xác minh | Tác vụ, người, ngày | Ghi kết quả vào |
|---|---|---|---|---|
| CXM-01 | Sửa mẫu email 'Reset password' sang `{{ .Token }}` có được và email đến đúng định dạng | Sửa mẫu trong Supabase Dashboard, gửi thử | DP-1-V1, Vương, DP-1 (11/11/2026) | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md |
| CXM-02 | Thân yêu cầu và phản hồi của `POST auth/v1/recover`, `POST auth/v1/verify` (type recovery) và `PUT auth/v1/user`; mã HTTP | Gọi bằng curl hoặc Postman với tài khoản thử | DP-1-V1, Vương, DP-1 (11/11/2026) | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md |
| CXM-03 | Chuỗi `error_code` thực tế: mã sai/hết hạn (dự kiến `otp_expired`), mật khẩu trùng (dự kiến `same_password`), mật khẩu yếu, giới hạn email | Gây từng lỗi và ghi thân phản hồi | DP-1-V1, Vương, DP-1 (11/11/2026) | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md |
| CXM-04 | Thời hạn mã thực tế của project | Gửi mã, chờ và thử lại | DP-1-V1, Vương, DP-1 (11/11/2026) | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md |
| CXM-05 | Độ dài mật khẩu tối thiểu của project (Sprint UI Câu hỏi 1) | Đặt mật khẩu ngắn qua `PUT auth/v1/user` và ghi `weak_password` | DP-1-V1, Vương, DP-1 (11/11/2026) | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md |
| CXM-06 | Trạng thái 'Confirm email', nhà cung cấp SMTP, hạn mức email mỗi giờ | Xem Authentication trong Dashboard | DP-1-V1, Vương, DP-1 (11/11/2026) | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md |
| CXM-07 | ML Kit đọc dấu tiếng Việt trên hoá đơn thật đến mức nào | Đo 15 đến 20 hoá đơn (TN2-Q01) | DP-20-V2, Vương, DP-20 (30/11/2026); DP-21-L1, Long, DP-21 (01/12/2026); tổng hợp DP-22-L1, Long, DP-22 (02/12/2026) | docs/TN2_KET_QUA_DO_OCR.md |
| CXM-08 | Mô hình ML Kit qua Play services: lần quét đầu khi offline hoặc chưa tải xong có hành vi gì; emulator có Play services không | Cài mới, tắt mạng, quét | DP-8-L2, Long, DP-8 (18/11/2026) | docs/TN2_TN5_KET_QUA_XAC_MINH.md |
| CXM-09 | Chụp bằng Intent hệ thống có cần quyền CAMERA khi Manifest không khai báo | Chụp trên thiết bị và emulator | DP-8-L2, Long, DP-8 (18/11/2026) | docs/TN2_TN5_KET_QUA_XAC_MINH.md |
| CXM-10 | Các phiên bản `lifecycle-process:2.8.7`, `swiperefreshlayout:1.2.0`, `play-services-mlkit-text-recognition:19.0.2` giải quyết được; phiên bản `androidx.activity` có `PickVisualMedia` | `gradlew.bat :app:dependencies` sau khi thêm | DP-1-L3, Long, DP-1 (11/11/2026) | docs/TN2_TN5_KET_QUA_XAC_MINH.md |
| CXM-11 | Nhắc nhở bằng WorkManager trễ bao nhiêu trong điều kiện thường và trong Doze | TN3-M01, TN3-M02 | DP-20-L1, Long, DP-20 (30/11/2026) | docs/TN2_TN5_KET_QUA_XAC_MINH.md |
| CXM-12 | Kiểu `Theme_Plix_DatePicker` có hiển thị đúng với `TimePickerDialog` | Mở thử hộp thoại chọn giờ | DP-19-L1, Long, DP-19 (29/11/2026) | docs/TN2_TN5_KET_QUA_XAC_MINH.md |
| CXM-13 | Xếp lượt kế tiếp bằng `enqueueUniqueWork` cùng tên với `ExistingWorkPolicy.REPLACE` từ bên trong chính Worker đang chạy: lượt mới có được giữ lại không (mã `SyncWorker.java` đã coi REPLACE là dừng lượt đang chạy) | Đọc trang chính thức về unique work và `ExistingWorkPolicy`; nếu không xác nhận thì dùng hai tên xen kẽ (mục 3.6) | DP-17-L1, Long, DP-17 (27/11/2026) | docs/TN2_TN5_KET_QUA_XAC_MINH.md |

## 1. TN-1: Quên mật khẩu và Đổi mật khẩu (AUTH-14, AUTH-15, AUTH-16)

### 1.1. Luồng người dùng và quyết định thiết kế

**Quyết định thiết kế: mã 6 chữ số hay liên kết email kèm deep link.**

| Tiêu chí | Liên kết email + deep link | Mã 6 chữ số nhập trong app | Kết luận |
|---|---|---|---|
| Thay đổi Manifest | Cần intent-filter cho scheme hoặc App Link và cấu hình Redirect URL trong Supabase | Không đổi Manifest | Mã |
| Phù hợp tài liệu dự án | Master Plan mục 9 (dòng 236): 'Deep link: không cần trong MVP' | Phù hợp | Mã |
| Số bước người dùng | Mở email, bấm liên kết, app xử lý token trong URL, mới nhập mật khẩu mới | Mở email, đọc mã, nhập mã và mật khẩu mới trong cùng một màn | Mã |
| Mã hoá phiên | Token trong URL phải được tách và xử lý an toàn; dễ vô tình tạo phiên | Dùng `verify` rồi `PUT user` trong bộ nhớ, không lưu phiên (AUTH-16) | Mã |
| Giới hạn email Supabase | Cùng hạn mức 2 email mỗi giờ | Cùng hạn mức | Hoà |
| Rủi ro dò mã | Không có | Mã 6 chữ số có 10^6 khả năng; Supabase giới hạn `/verify` 30 yêu cầu mỗi 5 phút mỗi IP (nguồn mục 0.1) và mã có thời hạn | Chấp nhận, ghi ở mục 1.8 |
| Điều kiện bắt buộc | Không cần sửa mẫu email | Phải sửa mẫu email sang `{{ .Token }}` (CXM-01) | Rủi ro R4, Q7 ở DP_01 |

Chọn mã 6 chữ số. Nếu CXM-01 không làm được thì quay về phương án liên kết, việc đó ngoài 120 giờ của kế hoạch này (DP_01 mục 11, R4).

**Luồng A: Quên mật khẩu (người dùng chưa đăng nhập).**
1. Màn Đăng nhập, chạm `textForgotPassword` ('Quên mật khẩu?') -> màn Quên mật khẩu, bước 1 (`layoutStepEmail`).
2. Nhập email, bấm 'Gửi mã'. App kiểm tra `FormValidator.validateRecoveryEmail`; hợp lệ thì gọi `AuthManager.requestPasswordRecovery`. Dù email có tồn tại hay không, thành công đều như nhau (Supabase không tiết lộ, mục 0.1).
3. Chuyển sang bước 2 (`layoutStepCode`), hiện 'Đã gửi mã tới <email>', ghi `lastSentAt`; nút 'Gửi lại mã' bị khoá 60 giây.
4. Nhập mã 6 chữ số, mật khẩu mới, nhập lại; bấm 'Đặt lại mật khẩu'. App kiểm tra `validateRecoveryCode` và `validateNewPassword`, rồi gọi `AuthManager.resetPasswordWithCode`.
5. Thành công: Snackbar 'Đã đặt lại mật khẩu, vui lòng đăng nhập', điều hướng về màn Đăng nhập. App không lưu phiên.
6. Lỗi: `textRecoveryError` hiện thông báo; ô nhập giữ nguyên.

**Luồng B: Đổi mật khẩu (đã đăng nhập).**
1. Cài đặt, chạm `rowChangePassword` ('Đổi mật khẩu') -> màn Đổi mật khẩu.
2. Nhập mật khẩu hiện tại, mật khẩu mới, nhập lại; bấm 'Đổi mật khẩu'.
3. ViewModel kiểm tra trên máy (rỗng, khớp, mới khác cũ); rồi `AuthManager.verifyCurrentPassword`, thành công thì `AuthManager.changePassword`.
4. Thành công: Snackbar 'Đã đổi mật khẩu', quay lại Cài đặt; vẫn đăng nhập.

### 1.2. Màn hình và trạng thái

Thiết kế mới theo token hiện có. Hai màn dùng nền `@color/background`, thẻ ô nhập `Widget.Plix.TextInputLayout`, nút `Widget.Plix.Button`, liên kết `Widget.Plix.TextLink`, chữ `TextAppearance.Plix.*`, khoảng cách `@dimen/spacing_*`, mẫu bố cục lấy từ `R/layout/fragment_login.xml`.

**`R/layout/fragment_forgot_password.xml`** (cuộn được, thứ tự từ trên xuống):

| # | View (id) | Văn bản tiếng Việt | Ghi chú |
|---|---|---|---|
| 1 | Tiêu đề (TextView, `TextAppearance.Plix.SectionTitle`) | Quên mật khẩu | dòng đầu màn |
| 2 | Dòng mô tả bước 1 | Nhập email đã đăng ký, Plix sẽ gửi mã 6 chữ số | trong `layoutStepEmail` |
| 3 | `editRecoverEmail` (TextInputEditText, inputType email, `imeAction=Done`) | hint: Email | bước 1 chỉ có một ô nên Done là ô cuối |
| 4 | `buttonSendCode` (`Widget.Plix.Button`) | Gửi mã | cao tối thiểu `@dimen/touch_target_min` |
| 5 | `progressSendCode` (ProgressBar, mặc định gone) | (vòng quay, không có chữ) | hiện thay cho chữ nút khi đang gửi |
| 6 | `layoutStepCode` (mặc định gone): dòng mô tả bước 2 | Đã gửi mã tới <email>. Nhập mã và mật khẩu mới | hiện sau khi gửi mã thành công; `<email>` là email đã nhập |
| 7 | `editRecoveryCode` (inputType number, maxLength 6) | hint: Mã xác nhận (6 chữ số) | chỉ nhận chữ số |
| 8 | `editNewPassword` (textPassword) | hint: Mật khẩu mới (tối thiểu 8 ký tự) | hint giống màn Đăng ký (`R/layout/fragment_register.xml` dòng 96) |
| 9 | `editConfirmNewPassword` (textPassword, `imeAction=Done`) | hint: Nhập lại mật khẩu mới | ô cuối của bước 2 |
| 10 | `textRecoveryError` (`@color/color_expense`, mặc định gone) | (thông báo lỗi) | thông báo lỗi từ ErrorMapper (mục 1.7) |
| 11 | `buttonResetPassword` + `progressResetPassword` | Đặt lại mật khẩu | nút chính của bước 2; tiến trình thay chữ khi đang gửi |
| 12 | `textResendCode` (`Widget.Plix.TextLink`) | Gửi lại mã / Gửi lại sau <n> giây | vô hiệu khi `canResend` false |
| 13 | `textBackToLogin` (`Widget.Plix.TextLink`) | Quay lại đăng nhập | đưa về `loginFragment` (action `action_forgotPassword_to_login`) |

Trạng thái: Loading (ProgressBar thay chữ nút, khoá các ô và nút); Empty (không áp dụng, màn nhập liệu); Error (`textRecoveryError`); Offline ('Không có kết nối mạng', giữ nội dung ô). Xoay ngang vẫn dùng cùng layout (cuộn). `contentDescription`: các điều khiển đều có chữ nên không bắt buộc; ProgressBar có `contentDescription` 'Đang xử lý'.

**`R/layout/fragment_change_password.xml`:** tiêu đề 'Đổi mật khẩu'; `editCurrentPassword` (hint 'Mật khẩu hiện tại'); `editNewPassword` (hint 'Mật khẩu mới (tối thiểu 8 ký tự)'); `editConfirmNewPassword` (`imeAction=Done`, hint 'Nhập lại mật khẩu mới'); `textChangePasswordError`; `buttonChangePassword` ('Đổi mật khẩu') và `progressChangePassword`. Trạng thái như trên.

**Thêm vào màn hiện có:** `fragment_login.xml` thêm `textForgotPassword` ('Quên mật khẩu?', `Widget.Plix.TextLink`, canh phải) giữa ô mật khẩu `editPassword` và nút `buttonLogin`; `fragment_settings.xml` thêm hàng `rowChangePassword` ('Đổi mật khẩu', biểu tượng mũi tên `ic_chev_right`) cùng kiểu và chiều cao của `rowAbout`, đặt ngay trước `rowLogout`.

### 1.3. Lớp MVVM

| Package | Lớp | Trách nhiệm | Chữ ký Java cần có | Phụ thuộc |
|---|---|---|---|---|
| `data/remote/dto` | `RecoverRequestDto` | Thân yêu cầu gửi mã | `public final String email;` + constructor | Gson |
| `data/remote/dto` | `VerifyOtpRequestDto` | Thân yêu cầu xác minh mã | `public final String type; public final String email; public final String token;` constructor `(String email, String token)` đặt `type = "recovery"` | Gson |
| `data/remote/dto` | `UpdateUserRequestDto` | Thân yêu cầu đổi mật khẩu | `public final String password;` | Gson |
| `data/remote/api` | `AuthApiService` (sửa) | Thêm 3 lời gọi Supabase Auth | `@POST("auth/v1/recover") Call<Void> recover(@Body RecoverRequestDto b);` `@POST("auth/v1/verify") Call<AuthResponseDto> verifyRecovery(@Body VerifyOtpRequestDto b);` `@PUT("auth/v1/user") Call<Void> updateUser(@Header("Authorization") String bearer, @Body UpdateUserRequestDto b);` | Retrofit |
| `core/auth` | `AuthManager` (sửa) | Bốn lời gọi mới và `ActionCallback`; không gọi `saveSession` cho luồng đặt lại | `public interface ActionCallback { void onSuccess(); void onError(String message); }` `public void requestPasswordRecovery(String email, ActionCallback cb)` `public void resetPasswordWithCode(String email, String code, String newPassword, ActionCallback cb)` `public void verifyCurrentPassword(String currentPassword, ActionCallback cb)` `public void changePassword(String newPassword, ActionCallback cb)` | `AuthApiService`, `ErrorMapper` |
| `core/error` | `ErrorMapper` (sửa) | Thêm 2 nhánh trong `mapAuthHttpCode` | giữ chữ ký `<T> Result<T> mapAuthHttpCode(int code, @Nullable String errorBodyJson)` | Không có |
| `domain/validation` | `FormValidator` (sửa) | Ba hàm kiểm tra mới | `public Result<Void> validateNewPassword(String password, String confirm)` `public Result<Void> validateRecoveryEmail(String email)` `public Result<Void> validateRecoveryCode(String code)` | Không có |
| `presentation/auth` | `ForgotPasswordViewModel` | Hai bước, thời điểm gửi lại, kiểm tra và gọi AuthManager | `public enum Step { ENTER_EMAIL, ENTER_CODE }` `public static final long RESEND_COOLDOWN_MILLIS = 60_000L;` `public void requestCode(String email)` `public void resetPassword(String code, String newPassword, String confirm)` `public boolean canResend(long nowMillis)` `public long getResendRemainingMillis(long nowMillis)` `LiveData<Step> getStep()` `LiveData<UiState<Void>> getRequestCodeState()` `LiveData<UiState<Void>> getResetState()` `public String getEmail()` | `AuthManager`, `FormValidator`, `SavedStateHandle` |
| `presentation/auth` | `ForgotPasswordFragment` | Chỉ hiển thị: gắn view, quan sát LiveData, đếm ngược bằng `CountDownTimer` huỷ trong `onDestroyView`, điều hướng | `@AndroidEntryPoint`; `new ViewModelProvider(this).get(ForgotPasswordViewModel.class)` | `ForgotPasswordViewModel`, `SnackbarHelper` |
| `presentation/auth` | `ChangePasswordViewModel` | Kiểm tra trên máy rồi `verifyCurrentPassword` -> `changePassword` | `public void changePassword(String current, String newPassword, String confirm)` `LiveData<UiState<Void>> getChangeState()` | `AuthManager`, `FormValidator` |
| `presentation/auth` | `ChangePasswordFragment` | Chỉ hiển thị | như trên | `ChangePasswordViewModel` |

`ForgotPasswordViewModel` lưu trong `SavedStateHandle` (tự phục hồi sau process death): `email` (String), `step` (String tên Step), `lastSentAt` (long). Không bao giờ lưu mã, mật khẩu hay token.

### 1.4. Luồng dữ liệu

`ForgotPasswordFragment` -> `ForgotPasswordViewModel.requestCode` -> `FormValidator.validateRecoveryEmail` -> `AuthManager.requestPasswordRecovery` -> `AuthApiService.recover` (Retrofit Supabase, thêm header `apikey` qua `ApiKeyInterceptor` hiện có) -> phản hồi -> `ActionCallback` -> `UiState` -> Fragment. Luồng đặt lại: `resetPasswordWithCode` gọi `verifyRecovery`; nhận `AuthResponseDto.accessToken`; gọi `updateUser("Bearer " + accessToken, new UpdateUserRequestDto(newPassword))`; xong thì `onSuccess()`. Token này chỉ nằm trong biến cục bộ, bị bỏ sau lời gọi. Luồng đổi: `verifyCurrentPassword` lấy email bằng `getCurrentUserEmail()`, gọi `authApiService.login("password", new LoginRequestDto(email, currentPassword))`; thành công thì giữ `accessToken` mới trong trường riêng tư `verifiedAccessToken` (RAM) và KHÔNG gọi `saveSession`; `changePassword` dùng `verifiedAccessToken` (rồi gán null), nếu null thì `getAccessToken()`; lý do dùng token mới của lần xác minh: token đã lưu có thể đã quá hạn khi Supabase Retrofit không có cơ chế tự làm mới (H04).

### 1.5. API và ánh xạ lỗi

| Lời gọi | Yêu cầu | Phản hồi kỳ vọng | Trạng thái xác minh |
|---|---|---|---|
| `POST {SUPABASE_URL}/auth/v1/recover` | JSON `{"email": "<email>"}`; header `apikey` (thêm sẵn bởi `ApiKeyInterceptor`) | 200 và thân rỗng hoặc `{}`; email chưa đăng ký cũng 200 (mục 0.1) | CẦN XÁC MINH (CXM-02) |
| `POST {SUPABASE_URL}/auth/v1/verify` | JSON `{"type": "recovery", "email": "<email>", "token": "<6 chữ số>"}` | 200 với `access_token` và `refresh_token` (khớp `AuthResponseDto`); sai mã: 4xx kèm `error_code` | CẦN XÁC MINH (CXM-02, CXM-03) |
| `PUT {SUPABASE_URL}/auth/v1/user` | JSON `{"password": "<mật khẩu mới>"}`; header `Authorization: Bearer <access_token>` | 200 kèm thông tin người dùng (bỏ qua thân); mật khẩu trùng: 422 `same_password` (dự kiến); yếu: 422 `weak_password` | CẦN XÁC MINH (CXM-02, CXM-03, CXM-05) |
| `POST {SUPABASE_URL}/auth/v1/token?grant_type=password` | đã có (`login`) | dùng để xác minh mật khẩu hiện tại; sai: `invalid_credentials` | đã có trong mã (H05) |

### 1.6. Lưu trữ và thay đổi cấu hình

- Room: không đổi (phiên bản 1). SharedPreferences: không thêm khoá. `EncryptedTokenStore`: luồng đặt lại không ghi.
- Gradle, Manifest: không đổi.
- `R/navigation/nav_graph.xml` (Vương, DP-15): trong `authGraph` thêm `<fragment android:id="@+id/forgotPasswordFragment" android:name="com.longvuong.plix.presentation.auth.ForgotPasswordFragment" android:label="Quên mật khẩu" tools:layout="@layout/fragment_forgot_password">` kèm `<action android:id="@+id/action_forgotPassword_to_login" app:destination="@id/loginFragment" app:popUpTo="@id/loginFragment" app:popUpToInclusive="true" />`; trong `loginFragment` thêm `<action android:id="@+id/action_login_to_forgotPassword" app:destination="@id/forgotPasswordFragment" />`; trong `settingsGraph` thêm `<fragment android:id="@+id/changePasswordFragment" android:name="com.longvuong.plix.presentation.auth.ChangePasswordFragment" android:label="Đổi mật khẩu" tools:layout="@layout/fragment_change_password">` và trong `settingsFragment` thêm `<action android:id="@+id/action_settingsFragment_to_changePasswordFragment" app:destination="@id/changePasswordFragment" />`.
- Hilt: `ForgotPasswordViewModel` và `ChangePasswordViewModel` dùng `@HiltViewModel` + `@Inject constructor` như `AuthViewModel`; không cần module mới.
- Chuỗi giao diện viết thẳng trong layout/Java như hiện trạng (H27).

### 1.7. Ánh xạ lỗi (ErrorMapper)

| Tình huống | Nhận diện | Thông báo hiển thị | Test |
|---|---|---|---|
| Mã sai hoặc hết hạn | `error_code` = `otp_expired` (dự kiến, CXM-03), HTTP 403 | Mã xác nhận không đúng hoặc đã hết hạn (`ErrorType.VALIDATION`) | TN1-U01 |
| Mật khẩu mới trùng mật khẩu cũ | `error_code` = `same_password` (dự kiến, CXM-03), HTTP 422 | Mật khẩu mới phải khác mật khẩu hiện tại (`VALIDATION`) | TN1-U02 |
| Mật khẩu yếu | `weak_password` (đã có) | Mật khẩu quá yếu, vui lòng chọn mật khẩu mạnh hơn (đã có) | test hiện có của ErrorMapper |
| Mật khẩu hiện tại sai | `invalid_credentials` (đã có) | Email hoặc mật khẩu không đúng (đã có) | TN1-M07 |
| Gửi quá nhanh hoặc vượt hạn mức email | HTTP 429 | Thông báo của `mapHttpCode(429)` hiện có ('Vui lòng thử lại sau ít phút' hoặc thông điệp máy chủ) | TN1-M01 (ghi nhận) |
| Mất mạng | `IOException` | Không có kết nối mạng (`mapThrowable` hiện có) | TN1-M06 |
| Khác | mọi mã còn lại | Không thực hiện được, vui lòng kiểm tra lại thông tin (hiện có) | Không có |

Nếu CXM-03 cho thấy chuỗi `error_code` khác dự kiến, dùng chuỗi thật và sửa cả bảng này lẫn đầu vào của TN1-U01 và TN1-U02 trong DP-2-V2.

### 1.8. Biên, bảo mật, tương tác

- **Bảo mật (SEC-08, AUTH-16):** không ghi log mật khẩu, mã, token (không `Timber` nào nhận các giá trị này); `AuthManager` không gọi `saveSession` trong `resetPasswordWithCode`, `verifyCurrentPassword`, `changePassword`; ô nhập đặt `inputType` mật khẩu; mã không lưu `SavedStateHandle`.
- **Dò mã:** 10^6 khả năng, được giảm nhẹ bởi giới hạn `/verify` 30 yêu cầu mỗi 5 phút mỗi IP và thời hạn mã (mục 0.1, CXM-04); app không tự thử lại.
- **Không lộ tài khoản:** bước 1 luôn chuyển sang bước 2 khi server trả thành công, kể cả email chưa đăng ký.
- **Đăng xuất / hết phiên:** màn Quên mật khẩu nằm trong `authGraph`, dùng được khi chưa đăng nhập. Màn Đổi mật khẩu chỉ mở khi đã đăng nhập; nếu phiên hết hạn trong lúc đó, 401 hiện 'Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại' và luồng `sessionExpiredLiveData` hiện có của `MainActivity` đưa về Đăng nhập.
- **Đa tài khoản:** không lưu dữ liệu theo người dùng nên không cần bộ dọn.
- **Offline:** cả hai luồng cần mạng; hiện 'Không có kết nối mạng', không hàng đợi.
- **Xoay màn hình, process death:** `Step`, email và `lastSentAt` trong `SavedStateHandle`; đếm ngược tính từ `lastSentAt`; test TN1-M05.
- **Gửi lại:** khoá 60 giây theo giới hạn `/recover` của Supabase; nếu server vẫn trả 429 thì hiện thông báo 429.
- **Sau khi đổi mật khẩu:** phiên hiện tại giữ nguyên; việc các phiên khác của cùng tài khoản còn hiệu lực hay không do Supabase quyết định (không cam kết và kế hoạch này không có ca kiểm thử riêng cho việc đó).

### 1.9. Sơ đồ tuần tự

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

Nguồn code: `ForgotPasswordFragment`, `ForgotPasswordViewModel`, `FormValidator`, `AuthManager`, `ErrorMapper`, `AuthApiService` (thiết kế mới; phần hiện có tham chiếu tới `docs/SEQUENCE_DIAGRAMS.md` mục 1.1).

Đổi mật khẩu (luồng B):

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

### 1.10. Use case (thêm vào `docs/USE_CASE_DIAGRAM.md` mục 1)

```mermaid
flowchart LR
    U(["Người dùng"]):::actor
    SA(["Supabase Auth"]):::actor

    subgraph SYS["Plix - Tài khoản (bổ sung TN-1)"]
        A2(["Đăng nhập"])
        A4(["Quên mật khẩu bằng mã email"])
        A5(["Đổi mật khẩu"])
    end

    U --- A4
    U --- A5
    A4 --- SA
    A5 --- SA
    A4 -. «extend» .-> A2

    classDef actor fill:#fff3cd,stroke:#b58900,stroke-width:2px
```


## 2. TN-2: Quét hoá đơn (AI-08, AI-13, AI-14, SEC-10)

### 2.1. Luồng người dùng

1. Ở Home hoặc Giao dịch, mở nút thêm nhanh, chạm 'Quét hoá đơn' (`cardFabScanReceipt`, hiện cả khi offline) -> màn Quét hoá đơn.
2. Chọn 'Chụp ảnh' (mở ứng dụng camera hệ thống, ảnh lưu vào tệp tạm của Plix) hoặc 'Chọn từ thư viện' (photo picker của hệ thống, chỉ đọc).
3. Plix hiện 'Đang đọc hoá đơn', chạy ML Kit trên thiết bị, rồi `ReceiptTextParser` trích tổng tiền, ngày, tên cửa hàng.
4. Thành công: mở form Thêm giao dịch với số tiền, ngày, ghi chú (tên cửa hàng) điền sẵn, loại mặc định 'expense'. Online thì gợi ý danh mục tự chạy như khi gõ ghi chú (`setNote` -> `/categorize`); offline thì không có gợi ý (AI-10).
5. Người dùng kiểm tra, sửa, bấm 'Lưu giao dịch'. Chỉ lúc đó giao dịch mới được ghi vào Room (AI-11). Không bao giờ tự lưu.
6. Không đọc được số tiền: khối lỗi 'Không đọc được số tiền trên hoá đơn' với nút 'Nhập tay' mở form trống.

### 2.2. Màn hình và trạng thái

`R/layout/fragment_receipt_scan.xml` (thiết kế mới theo token hiện có; mẫu bố cục `fragment_quick_add_nl.xml`; nền `@color/background`), thứ tự:

| # | View (id) | Văn bản | Ghi chú |
|---|---|---|---|
| 1 | Tiêu đề (`TextAppearance.Plix.SectionTitle`) | Quét hoá đơn | dòng đầu màn |
| 2 | Dòng mô tả | Chụp hoặc chọn ảnh hoá đơn, Plix sẽ điền sẵn số tiền, ngày và tên cửa hàng để bạn kiểm tra | mô tả ngắn phía trên hai nút |
| 3 | `buttonCapture` (`Widget.Plix.Button`) | Chụp ảnh | mở camera hệ thống |
| 4 | `buttonPickGallery` (`Widget.Plix.Button.Outlined`) | Chọn từ thư viện | photo picker |
| 5 | `textScanPrivacy` (`TextAppearance.Plix.Caption`) | Ảnh chỉ được đọc trên máy của bạn và không được gửi đi | SEC-10 |
| 6 | `layoutScanLoading` (dùng `layout_state_loading.xml`, mặc định gone) | Đang đọc hoá đơn | khoá hai nút trong lúc đọc |
| 7 | `layoutScanError` (mặc định gone): `textScanError`, `buttonEnterManually` (`Widget.Plix.Button.Text`) | Không đọc được số tiền trên hoá đơn / Nhập tay | `buttonEnterManually` mở form trống |

Trạng thái: Loading (`layoutScanLoading`); Empty (không áp dụng: màn chọn nguồn ảnh); Error (`layoutScanError`; thông báo lấy từ `ReceiptScanViewModel`: 'Không đọc được số tiền trên hoá đơn' hoặc lỗi engine qua `ErrorMapper.mapThrowable`); Offline (quét vẫn chạy; nếu mô hình chưa sẵn sàng hiện lỗi engine kèm 'Nhập tay'; trên form không có khối gợi ý danh mục). Cảnh báo trên form khi `totalSource = FALLBACK_MAX`: dòng 'Số tiền chưa chắc chắn, vui lòng kiểm tra' (hiển thị bằng `Snackbar` khi mở form, xem mục 2.3).

Thêm `cardFabScanReceipt` vào `view_expandable_fab.xml`: cùng kiểu `cardFabQuickAdd` (biểu tượng `ic_cardpay` sẵn có), `contentDescription` 'Quét hoá đơn', là thẻ thứ ba cạnh `cardFabQuickAdd` và `cardFabAddTransaction`; `setQuickAddVisible(false)` (khi offline hoặc tắt Nhập nhanh) không ẩn mục này.

### 2.3. Lớp MVVM

| Package | Lớp | Trách nhiệm | Chữ ký Java cần có | Phụ thuộc |
|---|---|---|---|---|
| `domain/usecase/ocr` | `ReceiptParseResult` | Giá trị kết quả phân tích | `public final Long totalAmount; public final TotalSource totalSource; public final LocalDate date; public final String storeName; public enum TotalSource { KEYWORD, FALLBACK_MAX, NONE }` | Không có |
| `domain/usecase/ocr` | `ReceiptTextParser` | Trích tổng tiền, ngày, tên cửa hàng từ danh sách dòng; Java thuần | `public ReceiptParseResult parse(List<String> lines, LocalDate today)` | `FormValidator` (hằng số giới hạn) |
| `data/ocr` | `ReceiptImageStore` | Tạo, xoá tệp ảnh tạm trong `cacheDir/receipts`, cấp URI FileProvider | `File newCaptureFile()` `Uri uriFor(File f)` `void delete(File f)` `void deleteAll()` | `@ApplicationContext` |
| `data/ocr` | `ReceiptOcrEngine` | Giao diện đọc chữ từ ảnh | `void recognize(String imageUriString, RepositoryCallback<List<String>> callback)` | Không có |
| `data/ocr` | `MlKitReceiptOcrEngine` | Cài đặt bằng ML Kit `TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)`; kết quả theo thứ tự trên xuống | như giao diện | `ErrorMapper`, `@ApplicationContext` |
| `data/repository` | `ReceiptCaptureTarget` | Giá trị: URI chuỗi và token để xoá | `public final String uriString; public final String token;` | Không có |
| `data/repository` | `ReceiptRepository` | Điều phối tệp tạm và OCR; trả kết quả qua callback | `void createCapture(RepositoryCallback<ReceiptCaptureTarget> cb)` `void recognize(String uriString, RepositoryCallback<List<String>> cb)` `void deleteCapture(String token)` | `ReceiptImageStore`, `ReceiptOcrEngine`, `AppExecutors` |
| `data/repository` | `ReceiptRepositoryImpl` | Cài đặt trên | như giao diện | như trên |
| `core/di` | `OcrModule` | `@Binds` `ReceiptOcrEngine` và `ReceiptRepository` | `@Module @InstallIn(SingletonComponent.class)` lớp trừu tượng | không sửa `DataModule` |
| `presentation/transaction` | `ReceiptPrefill` | Giá trị điền sẵn cho form | `long amount; String type; long occurredAt; String note; boolean lowConfidence` + getter | Không có |
| `presentation/transaction` | `ReceiptScanViewModel` | Máy trạng thái quét; xoá ảnh tạm đúng lúc | `void onCaptureRequested()` `void onImageCaptured(String token, String uriString)` `void onImagePicked(String uriString)` `void onCaptureCancelled()` `LiveData<UiState<ReceiptPrefill>> getScanState()` `boolean canEnterManually()` | `ReceiptRepository`, `ReceiptTextParser` |
| `presentation/transaction` | `ReceiptScanFragment` | Chỉ hiển thị: đăng ký `TakePicture` và `PickVisualMedia`, quan sát trạng thái, điều hướng kèm `TransactionPrefillArgs.toBundle` | `@AndroidEntryPoint` | `ReceiptScanViewModel`, `TransactionPrefillArgs` |

### 2.4. Luồng dữ liệu

1. `ReceiptScanFragment` -> `ReceiptScanViewModel.onCaptureRequested()` -> `ReceiptRepository.createCapture` (tạo tệp `receipt_<millis>.jpg`, trả URI + token) -> Fragment chạy `TakePicture(uri)`.
2. Chụp xong -> `onImageCaptured(token, uri)`; chọn thư viện -> `onImagePicked(uri)`.
3. ViewModel -> `ReceiptRepository.recognize(uri)` (chạy trên `AppExecutors.diskIO()`) -> `MlKitReceiptOcrEngine` -> danh sách dòng -> `ReceiptTextParser.parse(lines, today)` -> `ReceiptParseResult`.
4. `totalAmount == null` -> `UiState.Error('Không đọc được số tiền trên hoá đơn')` và `canEnterManually() = true`. Ngược lại -> `UiState.Success(ReceiptPrefill)` với `amount = totalAmount`, `type = "expense"`, `occurredAt = date != null ? đầu ngày(date) : đầu ngày(today)`, `note = storeName` (có thể null), `lowConfidence = (totalSource == FALLBACK_MAX)`.
5. Ngay khi xong (thành công hoặc lỗi), nếu ảnh là ảnh chụp thì `ReceiptRepository.deleteCapture(token)`; ảnh chọn từ thư viện không bị xoá. `onCaptureCancelled()` và `onCleared()` cũng xoá ảnh chụp còn giữ.
6. Fragment nhận `Success` -> điều hướng `action_receiptScanFragment_to_addEditTransactionFragment` bằng `TransactionPrefillArgs.toBundle(amount, type, occurredAt, note, null, 0)` với `popUpTo receiptScanFragment inclusive`; nếu `lowConfidence` thì hiện Snackbar 'Số tiền chưa chắc chắn, vui lòng kiểm tra' sau khi form mở (qua `requireActivity().findViewById(android.R.id.content)`).
7. `AddEditTransactionViewModel` (Vương, DP-7-V2) đọc prefill; `prefillNote` không rỗng -> gọi `setNote` một lần -> `scheduleCategorize` (debounce 500 ms, ẩn khi offline) -> `/categorize` với `CategorizeRequestDto(note)` là tên cửa hàng, không gì khác (AI-14, SEC-10). Ảnh không bao giờ vào request.

### 2.5. Phụ thuộc, Manifest và Gradle (từng dòng)

Thêm vào `android/app/build.gradle.kts` (khối `dependencies`, cùng kiểu chú thích `//` hiện có; Long, DP-1-L3):

```kotlin
    //ML Kit Text Recognition (OCR hoá đơn trên thiết bị, mô hình tải qua Google Play services)
    implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.2")

    //Kéo để làm mới (Home, Giao dịch, Ngân sách, Mục tiêu)
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.2.0")

    //Theo dõi app về foreground (ProcessLifecycleOwner) cho đồng bộ tự động
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
```

Các phiên bản đã đối chiếu: ML Kit 19.0.2 và SwipeRefreshLayout 1.2.0 theo mục 0.1; `lifecycle-process:2.8.7` cùng phiên bản các thư viện lifecycle hiện có (H02); việc chúng giải quyết được là CXM-10 (DP-1-L3). `androidx.activity` (cho `TakePicture`, `PickVisualMedia`) không khai báo riêng trong tệp Gradle hiện có (xem khối dependencies ở H02) mà đến qua `appcompat:1.7.1`; CXM-10 ghi phiên bản đã giải quyết và xác nhận có `PickVisualMedia`.

Thêm vào `AndroidManifest.xml` (Long, DP-2-L2): trong `<manifest>` trước `<application>`: `<uses-feature android:name="android.hardware.camera" android:required="false" />`; trong `<application>`: `<meta-data android:name="com.google.mlkit.vision.DEPENDENCIES" android:value="ocr" />`. Không thêm `<uses-permission android:name="android.permission.CAMERA" />` (Q2; CXM-09).

Thêm vào `R/xml/file_paths.xml` (Long, DP-2-L2), cạnh dòng `exports`: `<cache-path name="receipts" path="receipts/" />`.

**Phương án B (chỉ dùng nếu Q3 xảy ra):** CameraX (`androidx.camera:camera-camera2`, `camera-lifecycle`, `camera-view`), khai báo quyền CAMERA và xin quyền lúc chạy; phiên bản và công sức chưa được xác minh nên không nằm trong 120 giờ.

### 2.6. Thuật toán `ReceiptTextParser.parse(lines, today)`

**Chuẩn hoá.** Với mỗi dòng: `java.text.Normalizer.normalize(line, Normalizer.Form.NFD)`, bỏ các ký tự dấu (loại `\p{M}`), thay `đ`/`Đ` bằng `d`, chuyển chữ thường, gộp khoảng trắng. Ví dụ 'TỔNG CỘNG' -> 'tong cong'; 'TONG CÔNG' -> 'tong cong'. Lý do: ML Kit có thể nhận sai hoặc mất dấu (CXM-07), nên từ khoá không được phụ thuộc dấu.

**Từ khoá tổng.** Ưu tiên P1: `thanh toan`, `tong thanh toan`, `phai tra`, `grand total`, `amount due`. Ưu tiên P2: `tong cong`, `tong tien`, `tong so tien`, `total`. Dòng chứa từ loại trừ không bao giờ được xét: `giam gia`, `chiet khau`, `khuyen mai`, `tien thua`, `khach dua`, `tam tinh`, `subtotal`, `sub total`, `change`, `diem`, `chua vat`, `chua thue`, `truoc thue`. Khớp theo chuỗi con trên dòng đã chuẩn hoá, nên 'Tong tien giam gia' bị loại (chứa `giam gia`) dù có `tong tien`.

**Tổng tiền.**
1. Tìm các dòng khớp từ khoá và không bị loại; chọn mức ưu tiên cao nhất có mặt (P1 hơn P2); trong mức đó chọn dòng cuối cùng (hoá đơn thường ghi tổng cuối).
2. Lấy số tiền ở cùng dòng (token tiền cuối cùng trên dòng). Nếu không có, xét đúng một dòng kế tiếp và chỉ nhận nếu dòng đó là token tiền.
3. Token tiền hợp lệ: số có nhóm nghìn (`45.000`, `1,250,000`) hoặc có hậu tố tiền tệ (`45.000đ`, `45.000 VND`, `45000đ`, `vnd`, `d`); chữ số trần (4 đến 12 chữ số) chỉ nhận khi nằm cùng dòng với từ khoá tổng. Bỏ dấu `.` và `,` làm phân cách nghìn rồi đọc thành số nguyên.
4. Số phải trong khoảng 1 đến `FormValidator.MAX_AMOUNT` (999_999_999_999); ngoài khoảng thì coi như không có (TN2-U11).
5. Không tìm được: dự phòng `FALLBACK_MAX` = số lớn nhất trong các token tiền hợp lệ của dòng không bị loại; không có token nào -> `NONE`, `totalAmount = null`.

**Ngày.** Tìm mẫu `dd/MM/yyyy`, `dd-MM-yyyy`, `dd.MM.yyyy`, `dd/MM/yy` (năm hai chữ số hiểu là 20yy). Lấy ngày hợp lệ đầu tiên (loại ngày không tồn tại như 31/02) nằm trong khoảng của `FormValidator.validateOccurredAt`: không sau ngày 31/12 của năm hiện tại và không trước `today` trừ 5 năm. Không có -> `date = null` và giao diện dùng hôm nay.

**Tên cửa hàng.** Trong 5 dòng đầu, lấy dòng đầu tiên thoả: có ít nhất 2 chữ cái (để nhận tên như 'GS25'); không phải dòng chỉ gồm số, ngày hay điện thoại; không chứa từ tiêu đề (`hoa don`, `phieu`, `receipt`, `invoice`), từ địa chỉ (`dc:`, `dia chi`) hay từ khoá tổng. Giữ nguyên chữ gốc của dòng (không bỏ dấu) làm `storeName`.

### 2.7. Ví dụ tính tay (today = 2026-11-08)

**HD1** (9 dòng): `HIGHLANDS COFFEE` / `DC: 12 Le Loi, Q1` / `08/11/2026 09:15` / `Ca phe sua da 45.000` / `Banh mi 30.000` / `Tam tinh 75.000` / `Phi dich vu 60.000` / `Tong cong 135.000` / `Thanh toan 135.000`. Dòng loại: `Tam tinh`. Có P1 (`Thanh toan 135.000`) và P2 (`Tong cong 135.000`); P1 cao hơn nên chọn dòng `Thanh toan`: **135000**, `KEYWORD`. Ngày: `08/11/2026` -> **2026-11-08**. Tên: dòng 1 `HIGHLANDS COFFEE`. (Số học đã kiểm: 45.000 + 30.000 + 60.000 = 135.000.)

**HD2** (6 dòng): `CIRCLE K` / `07/11/2026 18:40` / `Sua chua 18.000` / `Tong tien 18.000` / `Tien khach dua 20.000` / `Tien thua 2.000`. `Tong tien` (P2) là dòng duy nhất không bị loại: **18000**; `Tien khach dua` và `Tien thua` bị loại. Ngày **2026-11-07**. Tên `CIRCLE K`.

**HD3** (6 dòng): `BACH HOA XANH` / `08.11.2026` / `Sua tuoi 62.000` / `Rau cai 85.000` / `TONG CONG` / `147.000`. Dòng `TONG CONG` (P2) không có số cùng dòng; dòng kế tiếp `147.000` là token tiền: **147000** (62.000 + 85.000 = 147.000). Ngày `08.11.2026` -> **2026-11-08**. Tên `BACH HOA XANH`.

**HD4** (4 dòng): `QUAN COM TAM` / `Com suon 45.000` / `Tra da 5.000` / `Cam on quy khach`. Không có từ khoá tổng; dự phòng số lớn nhất **45000**, `FALLBACK_MAX` (giao diện cảnh báo chưa chắc chắn). Không có ngày. Tên `QUAN COM TAM`.

### 2.8. Quyền riêng tư, biên và tương tác

- **SEC-10 (mới):** ảnh hoá đơn không bao giờ rời thiết bị; chỉ `storeName` có thể đi tới `/categorize` như ghi chú thường. Không gọi `/parse-nl`. Không log nội dung OCR, số tiền hay đường dẫn ảnh.
- **Vòng đời ảnh tạm:** tạo ở `cacheDir/receipts`; xoá khi OCR xong, khi huỷ, trong `onCleared`; `PlixApplication.onCreate` gọi `ReceiptImageStore.deleteAll()` trên `AppExecutors.diskIO()` để dọn tệp sót sau khi tiến trình bị dừng (Long, DP-11-L1; TN2-M05).
- **Process death khi đang chụp:** app camera chạy ở tiến trình khác; khi quay lại, `ReceiptScanFragment` được tạo lại, `ActivityResultLauncher` đăng ký lại và trả kết quả; nếu mất, người dùng chụp lại; tệp sót được dọn ở lần mở sau (TN2-M08).
- **Offline (AI-10):** quét chạy được khi mô hình ML Kit đã sẵn sàng (CXM-08); không có gợi ý danh mục.
- **Đa tài khoản, đăng xuất:** không lưu dữ liệu theo người dùng; ảnh tạm bị dọn khi mở app; không cần bộ dọn phiên.
- **Giới hạn:** văn bản trả về rỗng thì `NONE`; số quá lớn bị loại; không cam kết độ chính xác trước khi đo (TN2-Q01, CXM-07).
- **Cảnh báo AI-12:** giao diện gọi là 'đọc chữ trên thiết bị', không gọi là AI dự đoán.

### 2.9. Sơ đồ tuần tự

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant SF as ReceiptScanFragment
    participant VM as ReceiptScanViewModel
    participant RR as ReceiptRepository
    participant OE as MlKitReceiptOcrEngine
    participant TP as ReceiptTextParser
    participant AF as AddEditTransactionFragment
    participant AV as AddEditTransactionViewModel
    participant AI as AiRepository (/categorize)

    U->>SF: Chạm Quét hoá đơn, chọn Chụp ảnh
    SF->>VM: onCaptureRequested()
    VM->>RR: createCapture()
    RR-->>VM: uri + token (tệp trong cache/receipts)
    SF->>SF: TakePicture(uri) mở camera hệ thống
    SF->>VM: onImageCaptured(token, uri)
    VM-->>SF: UiState.Loading
    VM->>RR: recognize(uri)
    RR->>OE: recognize(uri) trên diskIO
    OE-->>RR: danh sách dòng chữ (không rời thiết bị)
    RR-->>VM: lines
    VM->>TP: parse(lines, today)
    TP-->>VM: ReceiptParseResult
    VM->>RR: deleteCapture(token)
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

Nguồn code: `ReceiptScanFragment`, `ReceiptScanViewModel`, `ReceiptRepository`, `MlKitReceiptOcrEngine`, `ReceiptTextParser`, `AddEditTransactionViewModel`, `AiRepositoryImpl` (thiết kế mới; phần `/categorize` theo `docs/SEQUENCE_DIAGRAMS.md` mục 3.1).

### 2.10. Use case (thêm vào `docs/USE_CASE_DIAGRAM.md` mục 2)

```mermaid
flowchart LR
    U(["Người dùng"]):::actor

    subgraph SYS["Plix - Giao dịch (bổ sung TN-2)"]
        T1(["Thêm giao dịch"])
        T6(["Quét hoá đơn (đọc chữ trên thiết bị)"])
        T7(["Chụp hoặc chọn ảnh hoá đơn"])
    end

    U --- T6
    T6 -. «extend» .-> T1
    T7 -. «extend» .-> T6

    classDef actor fill:#fff3cd,stroke:#b58900,stroke-width:2px
```

## 3. TN-3: Nhắc nhở thông minh (FIN-10, FIN-11, FIN-12, FIN-13)

### 3.1. Luồng người dùng và quyết định thiết kế

**Luồng.**

1. Cài đặt, nhóm 'Nhắc nhở' (`groupReminders`) có ba công tắc, mặc định tắt: 'Nhắc ghi chép hằng ngày' (`switchReminderDaily`, kèm giờ `textReminderDailyTime`, mặc định 20:00), 'Nhắc giao dịch định kỳ sắp đến hạn' (`switchReminderRecurring`), 'Nhắc mục tiêu sắp đến hạn' (`switchReminderGoal`).
2. Bật công tắc khi chưa có quyền `POST_NOTIFICATIONS` (Android 13 trở lên): app xin quyền bằng luồng hiện có của `NotificationHelper` (chỉ hỏi một lần) và banner có sẵn `groupNotificationPermission` hiện ở Cài đặt. Cấu hình vẫn được lưu; không có thông báo nào được phát cho tới khi người dùng cấp quyền.
3. Chạm `textReminderDailyTime` mở `TimePickerDialog` 24 giờ; chọn xong hiện 'HH:mm' và lịch được xếp lại.
4. Đến giờ, thông báo 'Nhắc ghi chép: Hôm nay bạn đã ghi chi tiêu chưa?' xuất hiện; chạm vào mở app (`MainActivity`). Thông báo không kiểm tra người dùng đã ghi chi tiêu hay chưa (không đọc dữ liệu giao dịch).
5. Mỗi ngày lúc 09:00 (giờ máy) một lượt kiểm tra phát: (i) mẫu định kỳ có ngày đến hạn là ngày mai thì thông báo 'Ngày mai đến hạn giao dịch định kỳ: <ghi chú> 45.000đ' (nhiều hơn một mẫu: 'Ngày mai có N giao dịch định kỳ đến hạn'); (ii) mục tiêu chưa đạt còn đúng 7 hoặc 1 ngày thì thông báo 'Mục tiêu "<tên>" còn 7 ngày đến hạn' (nhiều hơn một: 'Có N mục tiêu sắp đến hạn'). Nhắc không tự tạo giao dịch; giao dịch định kỳ vẫn do `RecurringTransactionWorker` hiện có sinh.
6. Tắt công tắc: lịch tương ứng bị huỷ ngay. Đăng xuất: cấu hình của người dùng đó bị xoá và mọi lịch bị huỷ (mục 3.7).

**Quyết định thiết kế: cách hẹn giờ (thay thế cho dòng 'không có nhắc nhở' của hiện trạng).**

| Tiêu chí | A. Chuỗi `OneTimeWorkRequest` tự xếp lịch (chọn) | B. `PeriodicWorkRequest` chu kỳ 15 phút rồi so giờ | C. Báo thức chính xác (`AlarmManager`) |
|---|---|---|---|
| Cơ sở tài liệu (mục 0.1) | `initialDelay` tính từ đồng hồ hiện tại; thời điểm chạy thực tế do hệ thống tối ưu | Chu kỳ tối thiểu 15 phút; thời điểm chạy không đảm bảo | `SCHEDULE_EXACT_ALARM` bị từ chối mặc định với app mới nhắm API 33 trở lên; `USE_EXACT_ALARM` chỉ cho app lịch hoặc báo thức |
| Độ chính xác giờ nhắc | Lệch theo hệ thống (Doze, tối ưu pin); đo ở TN3-M01, TN3-M02, kết quả CXM-11 | Lệch tới một chu kỳ cộng độ trễ của hệ thống | Chính xác nhất nhưng cần quyền Plix không đủ điều kiện xin |
| Đã có trong dự án | Có: WorkManager 2.11.2, `hilt-work`, mẫu `@HiltWorker` ở `RecurringTransactionWorker` (`build.gradle.kts`, DP_01 H02) | Có (cùng thư viện) | Không có mã, cần thêm quyền Manifest |
| Chi phí chạy nền | Một lượt mỗi ngày cho mỗi loại nhắc | Chạy mỗi 15 phút cả ngày chỉ để so giờ | Thấp |
| Kết luận | Chọn. Giờ nhắc được ghi trung thực là có thể trễ vài phút (mục 3.6) | Loại vì tốn chạy nền và vẫn không chính xác | Loại vì quyền; không dùng báo thức chính xác |

Hệ quả của lựa chọn A: chuỗi tự xếp lịch có thể đứt nếu hệ thống dừng tiến trình giữa hai lượt; vì vậy mỗi lượt xếp lượt kế tiếp trong khối `finally` của chính nó và `PlixApplication.onCreate` gọi `ReminderScheduler.applyForCurrentUser()` (chính sách KEEP) để nối lại chuỗi mỗi lần mở app. Điểm cần kiểm chứng: gọi `enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)` từ trong chính Worker cùng tên có giữ lại lượt mới không (CXM-13, DP-17-L1); nếu không xác nhận được thì dùng hai tên xen kẽ `reminder_daily` và `reminder_daily_alt`.

### 3.2. Màn hình và trạng thái

Thêm nhóm vào `R/layout/fragment_settings.xml` (thiết kế mới theo token hiện có, không có trong `plix-ui-design.html`), nằm giữa nhóm 'AI & Quyền riêng tư' (`rowQuickAdd`, `rowGeminiFallback`, `rowRetrainAi`) và `groupNotificationPermission`, cùng kiểu hàng (chiều cao tối thiểu `@dimen/touch_target_min`, công tắc `Widget.Plix.Switch`) như `rowQuickAdd` + `switchQuickAdd`:

| # | View (id) | Văn bản | Ghi chú |
|---|---|---|---|
| 1 | `groupReminders` (nhóm, cùng kiểu nhóm hiện có) | Nhắc nhở | chứa các hàng dưới |
| 2 | `rowReminderDaily` + `switchReminderDaily` + `textReminderDailyTime` | Nhắc ghi chép hằng ngày / 20:00 | chạm hàng hoặc giờ mở `TimePickerDialog`; `textReminderDailyTime` hiện 'HH:mm', ẩn khi công tắc tắt |
| 3 | `rowReminderRecurring` + `switchReminderRecurring` | Nhắc giao dịch định kỳ sắp đến hạn | phụ đề 'Nhắc 1 ngày trước ngày đến hạn' |
| 4 | `rowReminderGoal` + `switchReminderGoal` | Nhắc mục tiêu sắp đến hạn | phụ đề 'Nhắc khi còn 7 ngày và 1 ngày' |
| 5 | `textReminderHint` (`TextAppearance.Plix.Caption`) | Giờ nhắc có thể trễ vài phút tuỳ hệ thống. | FIN-10, TN3-M08 |

Trạng thái: Loading, Empty, Error không áp dụng (cấu hình lưu cục bộ, đọc đồng bộ). Offline: không ảnh hưởng, mọi nhắc chạy hoàn toàn trên máy và không gọi mạng. Thiếu quyền: banner `bannerNotificationPermission` có sẵn (`ReminderSettingsViewModel.getPermissionBannerNeeded()` = true khi có công tắc bật mà thiếu quyền). Giờ chọn bằng `android.app.TimePickerDialog` (`is24HourView = true`, kiểu `Theme_Plix_DatePicker`, có hiển thị đúng token hay không là CXM-12).

Thông báo: kênh mới `reminders` ('Nhắc nhở', `IMPORTANCE_DEFAULT`), biểu tượng `R/drawable/ic_stat_reminder.xml` (vector 24dp, tô `@color/white`, theo yêu cầu biểu tượng thông báo đơn sắc), `PendingIntent` mở `MainActivity` với `FLAG_IMMUTABLE`, `setAutoCancel(true)`. ID thông báo cố định: 7001 nhắc hằng ngày, 7002 nhắc định kỳ, 7003 nhắc mục tiêu (đã kiểm tra không trùng ID nào trong mã; `NotificationHelper` hiện dùng `budget.id.hashCode()` cho cảnh báo ngân sách, `NotificationHelper.java` dòng 75).

### 3.3. Lớp MVVM

| Package | Lớp | Trách nhiệm | Chữ ký Java cần có | Phụ thuộc |
|---|---|---|---|---|
| `domain/usecase/reminder` | `ComputeNextTriggerUseCase` | Số mili giây tới lần `target` kế tiếp nghiêm ngặt sau `now`; Java thuần | `public long execute(ZonedDateTime now, LocalTime target)` | Không có |
| `domain/usecase/reminder` | `UpcomingRecurringDue` | Giá trị: mẫu và ngày đến hạn | `public final TransactionEntity template; public final LocalDate dueDate;` | `TransactionEntity` |
| `domain/usecase/reminder` | `FindUpcomingRecurringDueUseCase` | Chọn mẫu định kỳ đến hạn sau `leadDays` ngày | `public List<UpcomingRecurringDue> execute(List<TransactionEntity> templates, String userId, LocalDate today, int leadDays)` | Không có |
| `domain/usecase/reminder` | `GoalDeadlineReminder` | Giá trị: mục tiêu và số ngày còn lại | `public final GoalEntity goal; public final int daysLeft;` | `GoalEntity` |
| `domain/usecase/reminder` | `FindGoalsNearDeadlineUseCase` | Chọn mục tiêu chưa đạt còn đúng 7 hoặc 1 ngày | `public List<GoalDeadlineReminder> execute(List<GoalEntity> goals, String userId, LocalDate today, ZoneId zone)` | `GoalStatusUseCase` (hiện có) |
| `data/reminder` | `ReminderPreferences` | Cấu hình nhắc theo người dùng; bộ dọn phiên (hợp đồng C1) | `boolean isDailyEnabled(String userId)` `void setDailyEnabled(String userId, boolean v)` `int getDailyMinutes(String userId)` `void setDailyMinutes(String userId, int minutesOfDay)` `boolean isRecurringEnabled(String userId)` `void setRecurringEnabled(String userId, boolean v)` `boolean isGoalEnabled(String userId)` `void setGoalEnabled(String userId, boolean v)` `void clearForUser(@Nullable String userId)`; `implements UserSessionCleaner` | `@ApplicationContext`, `Provider<ReminderScheduler>` |
| `data/reminder` | `ReminderScheduler` | Giao diện xếp và huỷ lịch | `void applyForCurrentUser()` `void scheduleNextDaily()` `void cancelDaily()` `void cancelDue()` `void cancelAll()` | Không có |
| `data/reminder` | `ReminderSchedulerImpl` | Cài đặt bằng WorkManager: `reminder_daily` (và `reminder_daily_alt` nếu CXM-13 yêu cầu), `reminder_due` | như giao diện | `WorkManager`, `ReminderPreferences`, `AuthManager`, `ComputeNextTriggerUseCase` |
| `data/reminder` | `DailyReminderWorker` | `@HiltWorker`: phát nhắc hằng ngày (id 7001) rồi xếp lượt kế tiếp trong `finally`; chưa đăng nhập hoặc công tắc tắt thì `cancelDaily()` | `@AssistedInject` constructor; `Result doWork()` | `AuthManager`, `ReminderPreferences`, `NotificationHelper`, `ReminderScheduler` |
| `data/reminder` | `DueReminderWorker` | `@HiltWorker`: lúc 09:00 (`DUE_CHECK_HOUR = 9`) đọc `TransactionDao.getActiveRecurringTemplates()` và `GoalDao.getActiveGoalsOnce()`, gọi hai use case, phát id 7002 và 7003, xếp lượt kế tiếp trong `finally` | `@AssistedInject` constructor; `Result doWork()` | `TransactionDao`, `GoalDao`, `AuthManager`, `ReminderPreferences`, `NotificationHelper`, `ReminderScheduler` |
| `core/notification` | `NotificationPermissionChecker` | Giao diện hẹp để test không cần Android | `boolean isNotificationPermissionGranted()` | Không có |
| `core/notification` | `NotificationHelper` (sửa) | Thêm kênh `reminders` và `notifyReminder`; `implements NotificationPermissionChecker` | `void notifyReminder(int notificationId, String title, String text)` `void requestPermissionIfNeeded()` | giữ nguyên các hàm hiện có |
| `data/local/dao` | `GoalDao` (sửa) | Thêm truy vấn đọc một lần | `@Query('SELECT * FROM goals WHERE is_deleted = 0 ORDER BY deadline ASC') List<GoalEntity> getActiveGoalsOnce();` | không đổi schema Room |
| `core/di` | `ReminderModule` | `@Binds` `ReminderScheduler`, `NotificationPermissionChecker`, và `@Binds @IntoSet UserSessionCleaner` cho `ReminderPreferences` | `@Module @InstallIn(SingletonComponent.class)` lớp trừu tượng | không sửa `DataModule` |
| `presentation/settings` | `ReminderSettingsViewModel` | `@HiltViewModel`: lưu cấu hình, gọi scheduler, tính cờ banner quyền | `LiveData<Boolean> getDailyEnabled()` `LiveData<Integer> getDailyMinutes()` `LiveData<Boolean> getRecurringEnabled()` `LiveData<Boolean> getGoalEnabled()` `LiveData<Boolean> getPermissionBannerNeeded()` `void setDailyEnabled(boolean v)` `void setDailyTime(int hour, int minute)` `void setRecurringEnabled(boolean v)` `void setGoalEnabled(boolean v)` | `ReminderPreferences`, `ReminderScheduler`, `AuthManager`, `NotificationPermissionChecker` |
| `presentation/settings` | `SettingsFragment` (sửa) | Chỉ hiển thị: gắn công tắc, mở `TimePickerDialog`, gọi `notificationHelper.requestPermissionIfNeeded()` khi bật mà thiếu quyền | giữ nguyên `@AndroidEntryPoint` | `ReminderSettingsViewModel` |

`PlixApplication.onCreate` (sửa, Long, DP-18-L1) gọi `reminderScheduler.applyForCurrentUser()`. `ReminderSettingsViewModel` không import lớp Android (dùng `NotificationPermissionChecker`); không gọi DAO hay Retrofit.

### 3.4. Thuật toán và ví dụ tính tay

**`ComputeNextTriggerUseCase.execute(now, target)`:** `next = now.toLocalDate().atTime(target).atZone(now.getZone())`; nếu `next` không sau `now` thì `next = now.toLocalDate().plusDays(1).atTime(target).atZone(now.getZone())`; kết quả = `Duration.between(now, next).toMillis()`. Tính bằng `ZonedDateTime` nên đúng khi chuyển giờ.

| Test | `now` | `target` | Tính tay | Kết quả |
|---|---|---|---|---|
| TN3-U01 | 2026-11-08 19:00 (Asia/Ho_Chi_Minh) | 20:00 | 20:00 cùng ngày sau `now` 1 giờ | 3.600.000 ms |
| TN3-U02 | 2026-11-08 20:00 | 20:00 | không sau `now` nên sang 09/11 20:00 = 24 giờ | 86.400.000 ms |
| TN3-U03 | 2026-11-08 21:30 | 20:00 | 21:30 đến 20:00 hôm sau = 22,5 giờ = 22,5 x 3.600.000 | 81.000.000 ms |
| TN3-U04 | 2026-03-07 21:00 (America/New_York, UTC-5) | 09:00 | 09:00 ngày 08/03/2026 đã là UTC-4 (giờ mùa hè bắt đầu 02:00 ngày 08/03); 21:00 UTC-5 = 02:00Z, 09:00 UTC-4 = 13:00Z, hiệu 11 giờ | 39.600.000 ms |

**`FindUpcomingRecurringDueUseCase.execute(templates, userId, today, leadDays)`:** giữ mẫu có `userId` trùng, `isRecurring = true`, `recurrenceParentId == null`, `isDeleted = false`, `recurrenceRule` đúng dạng `MONTHLY:<d>` với `d` từ 1 đến 31 (cùng quy tắc `RecurringTransactionWorker`, tiền tố `MONTHLY:`). Đặt `target = today.plusDays(leadDays)`; mẫu đến hạn khi `target.getDayOfMonth() == min(d, target.lengthOfMonth())` và `dueDate = target`. Sắp xếp theo `dueDate` tăng rồi `amount` giảm dần. Gọi với `leadDays = 1` (FIN-11). Cách đặt `target` xử lý đúng ngày 31 ở tháng ngắn và qua tháng.

| Test | `today` | Mẫu | Tính tay | Kết quả |
|---|---|---|---|---|
| TN3-U05 | 2026-11-08 | `MONTHLY:9`, `:8`, `:10` | `target` = 09/11; chỉ d = 9 bằng ngày 9 | chỉ `MONTHLY:9`, dueDate 2026-11-09 |
| TN3-U06 | 2026-11-29 | `MONTHLY:31` | `target` = 30/11, tháng 11 có 30 ngày, min(31, 30) = 30 = ngày của `target` | dueDate 2026-11-30 |
| TN3-U07a | 2027-02-27 | `:29`, `:30`, `:31` | `target` = 28/02/2027 (không nhuận, 28 ngày); min(d, 28) = 28 cho cả ba | cả ba, dueDate 2027-02-28 |
| TN3-U07b | 2028-02-28 | `:31` | `target` = 29/02/2028 (nhuận); min(31, 29) = 29 | dueDate 2028-02-29 |
| TN3-U08 | 2026-11-08 | mẫu đã xoá; user khác; `recurrenceParentId` khác null; `isRecurring = false`; `WEEKLY:3`; `MONTHLY:0` | mỗi mẫu bị một điều kiện loại | danh sách rỗng |

**`FindGoalsNearDeadlineUseCase.execute(goals, userId, today, zone)`:** giữ mục tiêu `userId` trùng, `isDeleted = false`, `GoalStatusUseCase.execute(goal, today.atStartOfDay(zone).toInstant().toEpochMilli())` bằng `ACTIVE` (bỏ `ACHIEVED` khi `currentAmount >= targetAmount` và `EXPIRED` khi mốc `now` sau `deadline`); `daysLeft = ChronoUnit.DAYS.between(today, Instant.ofEpochMilli(goal.deadline).atZone(zone).toLocalDate())`; giữ khi `daysLeft` bằng 7 hoặc 1.

| Test | `today` | Mục tiêu (hạn) | Tính tay | Kết quả |
|---|---|---|---|---|
| TN3-U09 | 2026-11-08 | 15/11, 09/11, 12/11 | 7, 1, 4 ngày | hai mục tiêu đầu với daysLeft 7 và 1; mục 12/11 bị loại |
| TN3-U10 | 2026-11-08 | đã đạt; đã xoá; hạn hôm nay hoặc đã qua; của user khác | `ACHIEVED`; `isDeleted`; daysLeft 0 hoặc âm; userId khác | rỗng |

**Nội dung thông báo định kỳ:** số tiền định dạng như `GoalDisplayText.formatCurrency` hiện có (`NumberFormat` `vi-VN` cộng 'đ'), ví dụ 45000 hiện '45.000đ'; `DueReminderWorker` tự có hàm private tương đương, không thêm lớp tiện ích mới. Mẫu không có ghi chú dùng chữ 'giao dịch định kỳ'.

### 3.5. Lưu trữ, cấu hình và thay đổi từng dòng

- **Room: không đổi** (`schemas/1.json` giữ nguyên); `GoalDao.getActiveGoalsOnce()` chỉ thêm truy vấn.
- **SharedPreferences** tệp `reminder_prefs`, phạm vi theo `user_id`, xoá khi đăng xuất bởi `ReminderPreferences.clearForUser`:

| Khoá | Kiểu | Mặc định | Ý nghĩa |
|---|---|---|---|
| `<userId>_daily_enabled` | boolean | false | bật nhắc ghi chép hằng ngày |
| `<userId>_daily_minutes` | int | 1200 | phút trong ngày của giờ nhắc (1200 = 20:00); `setDailyTime(7, 30)` lưu 450 |
| `<userId>_recurring_enabled` | boolean | false | bật nhắc giao dịch định kỳ |
| `<userId>_goal_enabled` | boolean | false | bật nhắc mục tiêu |

- **WorkManager:** `reminder_daily` (và `reminder_daily_alt` nếu CXM-13 yêu cầu), `reminder_due`; không trùng `sync_periodic_worker`, `sync_one_time_worker` và tên của `RecurringTransactionWorker` (DP_01 mục 3).
- **Kênh thông báo:** `reminders` (mới) cạnh `budget_warning`.
- **Manifest:** không đổi (đã có `POST_NOTIFICATIONS`, `AndroidManifest.xml`; không thêm `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`).
- **Gradle:** không thêm thư viện (`work-runtime` 2.11.2 và `hilt-work` 1.4.0 đã có).
- **`strings.xml`:** không đổi (chỉ có `app_name`; chuỗi tiếng Việt nằm trong layout và Java như mã hiện có).
- **`nav_graph.xml`:** không đổi (nhóm nằm trong màn Cài đặt hiện có).

### 3.6. Độ chính xác về thời gian (ghi trung thực)

- WorkManager đảm bảo công việc được thực hiện nhưng không đảm bảo thời điểm chính xác: tài liệu nêu thời điểm chạy phụ thuộc ràng buộc và tối ưu của hệ thống (mục 0.1). Vì vậy Plix chỉ cam kết 'trễ vài phút tuỳ hệ thống' và dòng này hiển thị ở Cài đặt (`textReminderHint`).
- Độ trễ thực tế trong điều kiện thường và khi Doze chưa được biết: đo ở TN3-M01 và TN3-M02, ghi vào CXM-11 (`docs/TN2_TN5_KET_QUA_XAC_MINH.md`). Không đưa số liệu nào vào tài liệu khi chưa đo.
- Không dùng báo thức chính xác; không xin quyền liên quan (mục 3.1).
- Nhắc định kỳ và mục tiêu chạy một lần mỗi ngày lúc 09:00 (giờ máy): nếu lượt bị trễ qua nửa đêm thì ngày nhắc có thể bị bỏ lỡ; đây là hạn chế đã biết, không bù.

### 3.7. Biên, bảo mật và tương tác

- **Đăng xuất:** `LogoutRepositoryImpl.clearLocalSession` gọi `UserSessionCleaners.clearAll` (hợp đồng C1, mục 4.2), trong đó `ReminderPreferences.clearForUser(userId)` xoá bốn khoá của người dùng và gọi `Provider<ReminderScheduler>.get().cancelAll()` (dùng `Provider` để tránh vòng phụ thuộc). Luồng đăng xuất hiện có (kiểm tra pending, đồng bộ cuối 10 giây, xác nhận, xoá dữ liệu; Master Plan mục 18.5) giữ nguyên thứ tự.
- **Hết phiên / chưa đăng nhập:** cả hai Worker kiểm tra `AuthManager.isLoggedIn()` ngay đầu `doWork`; nếu sai thì huỷ lịch của mình và kết thúc, không phát gì.
- **Nhiều tài khoản trên một máy:** mọi khoá có tiền tố `user_id` nên tài khoản B không đọc được cấu hình của A; Worker đọc cấu hình theo `AuthManager.getCurrentUserId()` tại thời điểm chạy; đăng xuất xoá cấu hình nên tài khoản đăng nhập kế tiếp thấy ba công tắc tắt (TN3-M05, TN3-I01).
- **Quyền bị thu hồi:** `NotificationHelper.notifyReminder` không phát khi `isNotificationPermissionGranted()` sai; không văng.
- **Xoay màn hình / tiến trình bị huỷ:** cấu hình đọc lại từ `SharedPreferences`; lịch nằm ở WorkManager nên không phụ thuộc Activity; chuỗi được nối lại bởi `applyForCurrentUser()` mỗi lần mở app.
- **Riêng tư và SEC-08:** nội dung thông báo định kỳ chứa ghi chú và số tiền nên có thể hiện trên màn hình khoá theo cài đặt của máy; không ghi nội dung đó vào Timber hay Log. Không gửi gì lên backend; không gọi mạng.
- **Giờ máy bị đổi hoặc đổi múi giờ:** lượt kế tiếp được tính lại từ đồng hồ hiện tại mỗi lần chạy nên không trôi tích luỹ; thay đổi trong lúc đang chờ chỉ được áp dụng ở lượt sau hoặc lần mở app kế tiếp (`applyForCurrentUser`).

### 3.8. Sơ đồ tuần tự

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant SF as SettingsFragment
    participant VM as ReminderSettingsViewModel
    participant RP as ReminderPreferences
    participant RS as ReminderScheduler
    participant WM as WorkManager
    participant DW as DailyReminderWorker
    participant NH as NotificationHelper

    U->>SF: Bật công tắc, chọn giờ 20:00
    SF->>VM: setDailyEnabled(true), setDailyTime(20, 0)
    VM->>RP: lưu theo user_id
    VM->>RS: applyForCurrentUser()
    RS->>WM: enqueueUniqueWork(reminder_daily, initialDelay tới 20:00 kế tiếp)
    WM-->>DW: chạy (có thể trễ vài phút tuỳ hệ thống)
    DW->>RP: đọc công tắc của người dùng hiện tại
    alt Đã đăng nhập và công tắc bật
        DW->>NH: notifyReminder(7001, Nhắc ghi chép, Hôm nay bạn đã ghi chi tiêu chưa?)
    else Chưa đăng nhập hoặc công tắc tắt
        DW->>RS: cancelDaily()
    end
    DW->>RS: scheduleNextDaily() (trong finally, chỉ khi còn bật)
    Note over U,NH: Đăng xuất: ReminderPreferences.clearForUser -> ReminderScheduler.cancelAll()
```

Nguồn code: `SettingsFragment`, `NotificationHelper`, `RecurringTransactionWorker` (mẫu `@HiltWorker`), `LogoutRepositoryImpl` (thiết kế mới cho các lớp còn lại).

### 3.9. Use case (thêm vào `docs/USE_CASE_DIAGRAM.md` mục 1)

```mermaid
flowchart LR
    U(["Người dùng"]):::actor

    subgraph SYS["Plix - Cài đặt (bổ sung TN-3)"]
        S1(["Cài đặt"])
        S9(["Bật tắt nhắc nhở và chọn giờ"])
        S10(["Nhận thông báo nhắc nhở"])
    end

    U --- S9
    S9 -. «extend» .-> S1
    U --- S10

    classDef actor fill:#fff3cd,stroke:#b58900,stroke-width:2px
```



## 4. Phần chung

### 4.1. Phần A: Ma trận sở hữu tệp chung

Quy tắc: mỗi tệp chung có một chủ; người còn lại chỉ thêm đúng phần ghi trong bảng, vào đúng ngày ghi, trên nhánh riêng (`dp/long`, `dp/vuong`) rồi hợp nhất vào `develop`; trước khi sửa tệp đã có người khác sửa, kéo `develop` về và chỉ thêm thẻ mở, thẻ đóng hoặc khối mới, không thụt lề lại nội dung có sẵn (giảm xung đột XML). Hai người không sửa cùng một tệp trong cùng một ngày. Cột 'Ngày sửa' được sinh từ DP_04 mục 3 (nhãn `DP-ngày`, L = Long, V = Vương).

| Tệp | Chủ | Ai được thêm gì và khi nào | Ngày sửa (người) |
|---|---|---|---|
| `android/app/build.gradle.kts` | Long | Long thêm 3 thư viện ở DP-1-L3 (`play-services-mlkit-text-recognition`, `swiperefreshlayout`, `lifecycle-process`). Vương không sửa. | DP-1-L |
| `android/app/src/main/AndroidManifest.xml` | Long | Long thêm `uses-feature camera required=false` và meta-data `com.google.mlkit.vision.DEPENDENCIES` ở DP-2-L2. Vương không sửa. | DP-2-L |
| `R/xml/file_paths.xml` | Long | Long thêm `cache-path receipts` ở DP-2-L2. | DP-2-L |
| `R/navigation/nav_graph.xml` | Long (đối số prefill, đích quét hoá đơn); Vương (đích TN-1) | Long: 6 đối số prefill ở DP-1-L2 và `receiptScanFragment` ở DP-7-L1. Vương: `forgotPasswordFragment` (trong `authGraph`) và `changePasswordFragment` (trong `settingsGraph`) ở DP-15-V1, sau Long 8 ngày. | DP-1-L, DP-7-L, DP-15-V |
| `R/values/strings.xml` | không ai | Không đổi; chuỗi tiếng Việt nằm trong layout và Java như mã hiện có. | không có |
| `J/core/di/DataModule.java` | không ai | Không đổi; mọi `@Binds` mới nằm trong module riêng (`OcrModule`, `ReminderModule`, `SessionCleanerModule`, `RecurringSuggestionModule`). | không có |
| `J/core/PlixApplication.java` | Long | Long thêm `ForegroundSyncObserver` và dọn ảnh tạm ở DP-11-L1, gọi `ReminderScheduler.applyForCurrentUser()` ở DP-18-L1. Vương không sửa. | DP-11-L, DP-18-L |
| `J/data/repository/LogoutRepositoryImpl.java` | Long | Long thêm vòng gọi `UserSessionCleaners.clearAll` ở DP-1-L1 và `clearLastSuccessAt` ở DP-9-L1. | DP-1-L, DP-9-L |
| `J/presentation/settings/SettingsFragment.java` | Vương (hàng Đổi mật khẩu); Long (nhóm Nhắc nhở) | Vương thêm `rowChangePassword` ở DP-16-V1; Long thêm nhóm Nhắc nhở ở DP-19-L1, sau Vương 3 ngày; Long kéo `develop` trước. | DP-16-V, DP-19-L |
| `R/layout/fragment_settings.xml` | Vương (hàng Đổi mật khẩu); Long (nhóm Nhắc nhở) | Như `SettingsFragment.java`. Vương chèn hàng trong nhóm tài khoản; Long chèn nhóm mới giữa nhóm 'AI & Quyền riêng tư' và `groupNotificationPermission`. | DP-16-V, DP-19-L |
| `J/presentation/transaction/HomeFragment.java` | Long (FAB, kéo để làm mới); Vương (thẻ gợi ý định kỳ) | Long: DP-8-L1 (`setOnScanReceiptClickListener`) và DP-12-L1 (`SwipeRefreshLayout`). Vương: DP-21-V1, sau Long 9 ngày. | DP-8-L, DP-12-L, DP-21-V |
| `R/layout/fragment_home.xml` | Long (bọc `SwipeRefreshLayout`); Vương (thẻ `cardRecurringSuggestion`) | Như `HomeFragment.java`. `scrollHome` và các id hiện có giữ nguyên. | DP-12-L, DP-21-V |
| `J/presentation/budget/BudgetListFragment.java` | Long (kéo để làm mới); Vương (dự báo) | Long ở DP-12-L1; Vương ở DP-18-V1, sau Long 6 ngày. | DP-12-L, DP-18-V |
| `J/presentation/transaction/AddEditTransactionViewModel.java` | Vương | Vương thêm đọc prefill ở DP-7-V2 (chủ của tệp theo ma trận); Long chỉ cung cấp hợp đồng C2 ở DP-1-L2 và không sửa tệp. `AddEditTransactionFragment.java` không đổi. | DP-7-V |

Các tệp chung còn lại chỉ có một người sửa nên không cần phối hợp: `SyncWorker`, `SyncScheduler`, `SyncPreferences`, `SyncRepository(Impl)`, `SyncStatusViewModel`, `SyncIndicatorMenuProvider`, `ExpandableFabView`, `view_expandable_fab.xml`, `TransactionListFragment`, `GoalListFragment`, `fragment_transaction_list.xml`, `fragment_goal_list.xml`, `fragment_budget_list.xml`, `NotificationHelper`, `GoalDao` (Long); `AuthManager`, `AuthApiService`, `ErrorMapper`, `FormValidator`, `LoginFragment`, `fragment_login.xml`, `AnalyticsFragment`, `fragment_analytics.xml`, `AddEditBudgetFragment`, `fragment_add_edit_budget.xml`, `BudgetAdapter`, `item_budget.xml` (Vương).

### 4.2. Phần B: Hợp đồng tích hợp và bản giả

Nguyên tắc: bên cung cấp chốt chữ ký ở đây; bên dùng chỉ dựa vào chữ ký này (và bản giả bên dưới), không đọc mã của bên cung cấp, và chỉ nối thật sau khi bên cung cấp xong ít nhất 2 ngày.

**C1. `UserSessionCleaner` (NF-11)** (Long cung cấp ở DP-1-L1; Vương dùng ở DP-22-V1).

```java
package com.longvuong.plix.core.auth;
public interface UserSessionCleaner {
    void clearForUser(@Nullable String userId);
}
public final class UserSessionCleaners {
    public static void clearAll(Set<UserSessionCleaner> cleaners, @Nullable String userId); // gọi từng bộ dọn trong try/catch, Timber.w không kèm dữ liệu
}
// SessionCleanerModule: @Module @InstallIn(SingletonComponent.class) abstract; @Multibinds abstract Set<UserSessionCleaner> cleaners();
// LogoutRepositoryImpl.clearLocalSession: gọi clearAll(cleaners, userId) sau khối if (userId != null) (khối xoá 5 bảng theo userId rồi gọi syncPreferences.clearPullCursors(userId)), trước syncPreferences.clearLastError() và authManager.logout(); nằm ngoài khối if nên gọi cả khi userId null.
```

Bên dùng đăng ký bằng `@Provides @IntoSet static UserSessionCleaner provideRecurringSuggestionCleaner(RecurringSuggestionPreferences prefs) { return prefs::clearForUser; }` trong module riêng của mình, nên lớp lưu trữ của Vương (`RecurringSuggestionPreferences`) không cần `implements UserSessionCleaner` và không cần biên dịch cùng mã của Long cho tới lúc đăng ký. Chữ ký bắt buộc của bên dùng: `void clearForUser(@Nullable String userId)`. Bản giả: Vương kiểm thử `RecurringSuggestionPreferences.clearForUser` trực tiếp (TN6-I01); Long dùng các bộ dọn ghi nhận lời gọi viết ngay trong `UserSessionCleanersTest` như lớp lồng (không phải tệp riêng) cho TNX-U01 đến TNX-U03. Long đăng ký `ReminderPreferences` (DP-14-L1) theo cách khác: lớp này `implements UserSessionCleaner` và `ReminderModule` dùng `@Binds @IntoSet` (mục 3.3, 8.4), dùng ngay vì bộ dọn của chính mình.

**C2. `TransactionPrefillArgs` (FIN-20)** (Long cung cấp ở DP-1-L2; Vương dùng ở DP-7-V2 và DP-21-V1).

```java
package com.longvuong.plix.presentation.transaction;
public final class TransactionPrefillArgs {
    public static final String KEY_AMOUNT = "prefillAmount";            // long, mặc định 0
    public static final String KEY_TYPE = "prefillType";                // String, mặc định rỗng ("expense" hoặc "income")
    public static final String KEY_OCCURRED_AT = "prefillOccurredAt";   // long mili giây, mặc định 0
    public static final String KEY_NOTE = "prefillNote";                // String, nullable
    public static final String KEY_CATEGORY_ID = "prefillCategoryId";   // String, nullable
    public static final String KEY_RECURRING_DAY = "prefillRecurringDay"; // int 1..31, mặc định 0 (0 = không định kỳ)
    public static Bundle toBundle(long amount, String type, long occurredAt, @Nullable String note, @Nullable String categoryId, int recurringDay);
}
```

`nav_graph.xml`: sáu thẻ `<argument>` cùng tên và `defaultValue` tương ứng trong `addEditTransactionFragment`, giữ nguyên `transactionId`. Ngữ nghĩa phía form (Vương, `AddEditTransactionViewModel`): chỉ dùng ở chế độ Thêm; `prefillAmount > 0`, `prefillType` không rỗng, `prefillOccurredAt > 0`, `prefillNote` khác null và không rỗng, `prefillCategoryId` khác null, `prefillRecurringDay > 0` thì điền trường tương ứng (`prefillRecurringDay` bật công tắc định kỳ và đặt ngày lặp); `prefillNote` không rỗng gọi `setNote` đúng một lần. Bản giả: Vương viết `SavedStateHandle` với đúng sáu chuỗi khoá ở trên (TNX-U04 đến TNX-U08), không cần lớp của Long; Long kiểm thử Bundle bằng TNX-I01 và dùng thật ở DP-13-L2. `RecurringPrefill` (Vương, mục 7.5) là lớp giá trị thuần Java; `HomeFragment` đổi nó sang `Bundle` bằng `toBundle`.

**Các điểm chạm khác, sinh từ DP_04 mục 6 (mọi công việc có phụ thuộc chéo):**

| Công việc dùng | Phụ thuộc | Cách | Đầu vào (nguồn) | Việc thay thế nếu bên cung cấp trễ |
|---|---|---|---|---|
| DP-13-L2 | DP-7-V2 | 6 ngày | Form đọc prefill từ Vương (DP-7-V2, hoàn tất 6 ngày trước) và màn Quét của Long (OWN DP-7-L1) | Nếu lỗi nằm ở phía form: ghi cho Vương, Long chỉ chạy lại ca sau khi Vương sửa; việc thay thế trong lúc chờ là DP-14-L1 |
| DP-19-L1 | DP-16-V1 | 3 ngày | ReminderSettingsViewModel (OWN DP-18-L2), fragment_settings.xml (Vương sửa hàng Đổi mật khẩu ở DP-16-V1, hoàn tất 3 ngày trước) | Nếu trễ: bỏ TimePickerDialog tuỳ biến kiểu, dùng kiểu mặc định của hệ thống (đổi kiểu sau ở DP-20-L2) |
| DP-22-L1 | DP-20-V2 | 2 ngày | ket_qua_do_vuong.csv do Vương nộp ở DP-20-V2 (gửi qua kênh nhóm, 2 ngày trước) và CSV của Long (OWN DP-21-L1) | Nếu thiếu CSV của Vương: tổng hợp phần của Long trước và ghi rõ số hoá đơn còn thiếu; phần còn lại bổ sung ở DP-24-L2 |
| DP-25-L2 | DP-23-V1 | 2 ngày | Kết quả TN2-M05, TN2-M06 (OWN DP-13-L2) và tài liệu sau DP-23-V1 | Không cắt. Nếu phần của Vương (DP-23-V1) chưa hợp nhất vào develop: Long viết mục TN-2, TN-3 trước trên nhánh dp/long (mục riêng trong cùng tệp) rồi hợp nhất sau khi develop có phần của Vương; phần trễ nhận vào khối dự phòng DP-25-L3 |
| DP-26-L1 | DP-24-V1 | 2 ngày | develop sau DP-24-V1 (Vương, 2 ngày trước) | Nếu có lỗi mới: ghi vào BAO_CAO_KIEM_THU mục tồn đọng, chủ tính năng sửa ở DP-28 (Vương: khối dự phòng DP-28-V2), Long chạy lại phần liên quan ở DP-30-L1. Nếu phần của Vương (DP-24-V1) chưa hợp nhất: chạy toàn bộ test trên develop hiện tại, ghi các test của Vương chưa có kết quả vào mục tồn đọng và chạy lại ở khối dự phòng DP-27-L2 |
| DP-27-L1 | DP-24-V1 | 3 ngày | develop sau DP-24-V1 (Vương, 3 ngày trước) | Lỗi release do mã của Vương: ghi vào mục tồn đọng, Vương sửa ở DP-29-V1 (cách 2 ngày). Nếu phần của Vương (DP-24-V1) chưa hợp nhất: build release từ develop hiện tại, chạy TNX-R05 và các ca của TN-2, TN-3, TN-5 trước; phần của Vương chạy lại ở khối dự phòng DP-27-L2 |
| DP-28-L1 | DP-25-V2 | 3 ngày | KICH_BAN_DEMO.md sau DP-25-V2 và bản build develop hết DP-26 | Nếu lỗi chặn: ghi vào danh sách cho DP-29. Nếu phần KICH_BAN_DEMO của Vương (DP-25-V2) chưa hợp nhất: Long viết và diễn tập phần TN-2, TN-3, TN-5 trước trên nhánh dp/long rồi hợp nhất sau khi develop có phần của Vương; phần trễ nhận vào khối dự phòng DP-28-L2 |
| DP-7-V2 | DP-1-L2 | 6 ngày | TransactionPrefillArgs và nav_graph (Long hoàn tất ở DP-1-L2, cách 6 ngày); mã hiện có AddEditTransactionViewModel | Không cắt (Long cần ở DP-13-L2). Nếu trễ: giữ TNX-U04, TNX-U05, TNX-U06 và hoàn tất 2 test còn lại ở DP-8-V1 |
| DP-15-V1 | DP-7-L1 | 8 ngày | Fragment quên mật khẩu (OWN DP-14-V1); nav_graph sau thay đổi của Long ở DP-7-L1 (cách 8 ngày) | Không cắt. Nếu nav_graph.xml của Long (DP-7-L1) chưa có trong develop: làm trước DP-15-V2; thêm hai đích và các action vào nav_graph.xml trên nhánh dp/vuong rồi hợp nhất khi develop có phần của Long; phần trễ nhận vào khối dự phòng DP-16-V3 |
| DP-18-V1 | DP-12-L1 | 6 ngày | ProjectBudgetExhaustionUseCase (OWN DP-12-V1); fragment_budget_list.xml và BudgetListFragment sau SwipeRefresh của Long (DP-12-L1, cách 6 ngày) | Nếu trễ: hoàn tất ở DP-20-V1 |
| DP-20-V2 | DP-13-L2 | 7 ngày | Bản build có Quét hoá đơn do Long hoàn tất ở DP-8-L1 và DP-13-L2 (cách 7 ngày) và ảnh của Vương (OWN DP-8-V2) | Không cắt (CXM-07 cần số liệu thật). Nếu bản build của Long chưa quét hoá đơn chạy được: làm trước DP-23-V1 trong giờ này (không cần mã của Long); đo 8 hoá đơn ngay khi có bản build, ở khối dự phòng DP-22-V3; hoá đơn chưa đo ghi vào BAO_CAO_KIEM_THU và CXM-07 còn mở (DP-22-L1 xử lý thiếu CSV như đã nêu) |
| DP-21-V1 | DP-12-L1 | 9 ngày | RecurringSuggestionViewModel (OWN DP-9-V2); fragment_home.xml và HomeFragment sau thay đổi của Long (DP-12-L1, cách 9 ngày); form nhận prefill (OWN DP-7-V2) | Không cắt FIN-19. Nếu trễ: giữ thẻ và nút Tạo, dời nút Bỏ qua sang DP-22-V3 |
| DP-22-V1 | DP-1-L1 | 21 ngày | UserSessionCleaner, UserSessionCleaners, SessionCleanerModule của Long (DP-1-L1, cách 21 ngày) và RecurringSuggestionPreferences (OWN DP-8-V1) | Không cắt. Nếu develop chưa có UserSessionCleaner của Long (DP-1-L1): ghi lỗi hợp đồng C1 cho Long, làm trước DP-22-V2; hoàn tất DP-22-V1 ở khối dự phòng DP-22-V3 sau khi Long hợp nhất, nếu vẫn chưa thì ở khối dự phòng kế tiếp của chính mình (DP-24-V2) |
| DP-25-V1 | DP-23-L1 | 2 ngày | proguard-rules.pro sau DP-23-L1 (cách 2 ngày) và mã của mình | Ba DTO mới đều nằm trong `data/remote/dto` và đã được rule hiện có `-keep class com.longvuong.plix.data.remote.dto.** { *; }` trong proguard-rules.pro bao phủ, nên Vương không sửa tệp này; nếu bản release vẫn lỗi JSON của Supabase: ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, Long (chủ tệp) xử lý ở khối dự phòng DP-27-L2 |
| DP-26-V1 | DP-24-L1 | 2 ngày | Tài liệu sau thay đổi của Long ở DP-24-L1 (cách 2 ngày) và DP_02 | Nếu trễ: làm USE_CASE trước, SEQUENCE ở DP-26-V2 |
| DP-28-V1 | DP-26-L1 | 2 ngày | KICH_BAN_DEMO.md sau DP-25-V2 (phần của Vương; phần của Long được thêm ở DP-28-L1 cùng ngày nên không dùng) và bản build develop hết DP-26 (gồm kết quả chạy lại test DP-26-L1 của Long, cách 2 ngày) | Không cắt. Nếu develop chưa có đủ phần của Long hết DP-26: diễn tập trước kịch bản TN-1, TN-4, TN-6 và ghi các kịch bản chưa chạy; phần còn lại diễn tập ở khối dự phòng DP-28-V2 |
| DP-28-V2 | DP-26-L1 | 2 ngày | Mục tồn đọng của BAO_CAO_KIEM_THU do Long ghi ở DP-26-L1 (cách 2 ngày) và phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | Nếu Long chưa ghi mục tồn đọng ở DP-26-L1: hoàn tất phần trễ của DP-28-V1 (đã nêu ở Việc làm) và nhận lỗi ở DP-29-V1. Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp |
| DP-29-V1 | DP-27-L1 | 2 ngày | Danh sách lỗi diễn tập (OWN DP-28-V1) và mục tồn đọng do Long ghi ở DP-27-L1 | Lỗi không chặn ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, không sửa. Nếu mục tồn đọng do Long ghi ở DP-27-L1 chưa có: sửa trước lỗi từ buổi diễn tập DP-28-V1; lỗi release của Long (nếu có) sửa ở khối dự phòng DP-29-V2 |

NF-12 (mỗi ngày build chạy được; có ngày riêng cho sửa lỗi, chạy lại toàn bộ test, build R8, cập nhật tài liệu, diễn tập demo, đóng băng) được hiện thực bằng quy trình và công việc ở DP_04 mục 1, 3, 7 và 8, không có mã mới; bảng sở hữu trên là điều kiện để mỗi người build được trên nhánh riêng.

Quy ước nhánh: Long làm trên `dp/long`, Vương trên `dp/vuong`; hợp nhất vào `develop` cuối mỗi ngày khi build debug thành công; mỗi người kéo `develop` về đầu ngày trước khi sửa tệp chung. Hợp đồng C1 và C2 được hợp nhất vào `develop` ngay ngày DP-1; trước khi hợp nhất cả hai bên chỉ làm trên tệp riêng của mình.


## 5. TN-4: Thống kê so sánh và gợi ý ngân sách (FIN-14, FIN-15, FIN-16)

Mọi chữ hiển thị gọi đây là thống kê, không phải AI (AI-12). Toàn bộ chạy trên máy, không gọi backend, không đổi Room, offline vẫn hiển thị.

### 5.1. Luồng người dùng và vị trí hiển thị

- **So sánh tháng (FIN-14):** vị trí: màn Phân tích (`AnalyticsFragment`), thẻ mới `cardMonthComparison` ngay sau `cardForecast`. Lý do: Phân tích đã là nơi người dùng xem tổng hợp chi tiêu và `fragment_analytics.xml` có chỗ cho thẻ; Home đã có thẻ gợi ý định kỳ của TN-6 nên không thêm thẻ nữa. Thẻ không phụ thuộc bộ lọc khoảng thời gian `chipGroupRange` (luôn so tháng này với tháng trước).
- **Dự báo chạm hạn mức (FIN-15):** vị trí: từng mục ngân sách của tháng hiện tại trong danh sách Ngân sách (`item_budget.xml`, `textProjection`). Lý do: cảnh báo gắn với đúng ngân sách đang theo dõi.
- **Gợi ý hạn mức (FIN-16):** vị trí: form Thêm/Sửa ngân sách (`fragment_add_edit_budget.xml`), ngay dưới `inputLayoutLimitAmount`.

Luồng: (1) mở Phân tích thấy thẻ 'So sánh với tháng trước'; (2) mở Ngân sách thấy dòng cam 'Dự kiến chạm hạn mức vào ngày 15/11' dưới thanh tiến độ khi đủ điều kiện; (3) mở form Thêm ngân sách thấy 'Trung bình 3 tháng gần nhất: 4.000.000đ (thống kê, không phải AI)' cùng chip 'Dùng số này'; chạm chip điền vào ô hạn mức, người dùng vẫn phải bấm Lưu.

### 5.2. Màn hình và trạng thái

**`cardMonthComparison`** (`Widget.Plix.Card`, thiết kế mới theo token hiện có), thứ tự: tiêu đề 'So sánh với tháng trước' (`TextAppearance.Plix.SectionTitle`); `textComparisonRange` 'Từ 01 đến 08/11 so với 01 đến 08/10' (dựng từ cửa sổ thật); `textComparisonTotal` '+50.000đ (+9%)' (màu `@color/color_expense` như `textTotalExpense` ở `fragment_analytics.xml` dòng 387); `layoutComparisonRows` tối đa 5 hàng (tên danh mục, '+100.000đ (+25%)' hoặc '-50.000đ (-33%)' hoặc 'mới'); `textComparisonDisclaimer` (`TextAppearance.Plix.Caption`) 'Thống kê từ dữ liệu của bạn, không phải AI'. Trạng thái: Loading (dùng `layoutAnalyticsLoading` hiện có của màn); Empty: 'Chưa đủ dữ liệu để so sánh' khi không có chi tiêu ở cả hai cửa sổ; Error: ẩn thẻ (không chặn màn Phân tích); Offline: hiển thị bình thường.

**`item_budget.xml`:** thêm `textProjection` (mặc định gone, màu `@color/warn_strong`, `TextAppearance.Plix.Caption`), hai dòng: 'Dự kiến chạm hạn mức vào ngày 15/11' và 'Ước tính theo thống kê, không phải AI'. Không đổi các id hiện có (`imageBudgetIcon`, `textBudgetName`, `textThreshold`, `textPercent`, `buttonDeleteBudget`, `progressBudget`, `textSpent`, `textLimit`, `layoutThresholdWarning`).

**`fragment_add_edit_budget.xml`:** thêm dưới `inputLayoutLimitAmount`: `textLimitSuggestion` ('Trung bình 3 tháng gần nhất: 4.000.000đ (thống kê, không phải AI)'; số tháng lấy từ `monthsUsed`, khi `monthsUsed < 3` ghi 'Trung bình 2 tháng gần nhất: 3.001.000đ (thống kê, không phải AI)') và `chipUseLimitSuggestion` (`Widget.Plix.Chip.Action`, 'Dùng số này'), cả hai mặc định gone. Không đổi `editLimitAmount`, `toggleScope`, `btnScopeOverall`, `btnScopeCategory`, `chipGroupCategory`, `sliderThreshold`, `buttonSave`.

### 5.3. Lớp MVVM

| Package | Lớp | Trách nhiệm | Chữ ký Java cần có | Phụ thuộc |
|---|---|---|---|---|
| `domain/usecase/analytics` | `CategoryComparison` | Một dòng so sánh | `public final String categoryId; public final long currentAmount; public final long previousAmount; public final long deltaAmount; public final Integer percent;` (`null` khi `previousAmount = 0`) | Không có |
| `domain/usecase/analytics` | `MonthComparison` | Kết quả so sánh | `public final long currentTotal; public final long previousTotal; public final long deltaTotal; public final Integer percentTotal; public final List<CategoryComparison> categories; public final LocalDate currentFrom; public final LocalDate currentTo; public final LocalDate previousFrom; public final LocalDate previousTo;` | Không có |
| `domain/usecase/analytics` | `CompareMonthlyExpenseUseCase` | So sánh chi tiêu cùng kỳ; Java thuần; tái dùng `AggregateAnalyticsUseCase` (không sửa) | `public MonthComparison execute(List<TransactionEntity> all, String userId, LocalDate today, ZoneId zone)` | `AggregateAnalyticsUseCase` |
| `domain/usecase/budget` | `BudgetProjection` | Kết quả dự báo | `public final LocalDate exhaustionDate; public final int exhaustionDay;` | Không có |
| `domain/usecase/budget` | `ProjectBudgetExhaustionUseCase` | Dự báo ngày chạm hạn mức; Java thuần | `public BudgetProjection execute(long limit, long spent, LocalDate today, YearMonth period)` (trả `null` khi không dự báo) | Không có |
| `domain/usecase/budget` | `BudgetLimitSuggestion` | Kết quả gợi ý | `public final long suggestedAmount; public final int monthsUsed;` | Không có |
| `domain/usecase/budget` | `SuggestBudgetLimitUseCase` | Trung bình chi tiêu tối đa 3 tháng liền trước | `public BudgetLimitSuggestion execute(List<TransactionEntity> all, String userId, String categoryIdOrNull, YearMonth target, ZoneId zone)` (trả `null` khi không có dữ liệu) | Không có |
| `presentation/analytics` | `MonthComparisonViewModel` | `@HiltViewModel`: lấy giao dịch qua `TransactionRepository.getAll()` và tên danh mục qua `CategoryRepository.getActiveCategories()`, lọc theo `AuthManager.getCurrentUserId()`, tính trên `AppExecutors.diskIO()` | `LiveData<UiState<MonthComparison>> getComparisonState()` `LiveData<Map<String,String>> getCategoryNamesById()` | `TransactionRepository`, `CategoryRepository`, `AuthManager`, `CompareMonthlyExpenseUseCase`, `AppExecutors` |
| `presentation/budget` | `BudgetProjectionViewModel` | `@HiltViewModel`: tính dự báo cho từng ngân sách kỳ hiện tại từ tiến độ đã có | `void project(List<BudgetEntity> budgets, Map<String, BudgetProgress> progressByBudgetId, LocalDate today)` `LiveData<Map<String, BudgetProjection>> getProjectionByBudgetId()` | `ProjectBudgetExhaustionUseCase` |
| `presentation/budget` | `BudgetLimitSuggestionViewModel` | `@HiltViewModel`: tính gợi ý theo phạm vi và tháng đang chỉnh | `void setScope(@Nullable String categoryIdOrNull)` `void setPeriod(YearMonth period)` `LiveData<BudgetLimitSuggestion> getSuggestion()` | `TransactionRepository`, `AuthManager`, `SuggestBudgetLimitUseCase`, `AppExecutors` |
| `presentation/analytics`, `presentation/budget` | `AnalyticsFragment`, `BudgetAdapter` (+ `submitProjection(Map<String, BudgetProjection>)`), `BudgetListFragment`, `AddEditBudgetFragment` (sửa) | Chỉ hiển thị và nối ViewModel (`BudgetListFragment` nối `BudgetListViewModel.getProgressByBudgetId()` với `BudgetProjectionViewModel.project`, không sửa `BudgetListViewModel`) | giữ nguyên `@AndroidEntryPoint` | các ViewModel trên |

### 5.4. Thuật toán, ngưỡng và lý do

**So sánh tháng.** Giao dịch lấy vào: `type = "expense"`, `isDeleted = false`, `userId` trùng. Cửa sổ tháng này: từ ngày 1 đến `today`. Cửa sổ tháng trước: từ ngày 1 đến `min(today.getDayOfMonth(), số ngày của tháng trước)`. Lý do: so cùng số ngày để tháng đang dở không luôn ra 'giảm' so với tháng đủ ngày; kẹp theo độ dài tháng trước cho ngày hôm nay lớn hơn số ngày tháng trước (30/03 so với 28/02). Mỗi cửa sổ chuyển qua `AggregateAnalyticsUseCase.execute` (hàm hiện có; nó nhóm chi theo danh mục và sắp xếp giảm dần, dùng `ZoneId.systemDefault()`; use case mới lọc trước nên không sửa nó). `delta = current - previous`; `percent = Math.floorDiv(delta * 200 + previous, previous * 2)` tức làm tròn nửa lên của `delta * 100 / previous` (với `delta` âm thì làm tròn nửa lên về phía dương: -33,33 thành -33); `percent = null` khi `previous = 0` (hiển thị 'mới'); danh mục chỉ có ở tháng trước có `current = 0`, `percent = -100`. Thứ tự dòng: theo `|delta|` giảm dần, đồng hạng theo `categoryId` tăng dần. Hiển thị tối đa 5 dòng.

**Dự báo chạm hạn mức.** Điều kiện: `period` là tháng của `today`; `today.getDayOfMonth() >= 7` (ít nhất 7 ngày dữ liệu; lý do: ít hơn thì nhịp chi quá nhiễu); `spent > 0`; `spent < limit`. Công thức: `X = ceil(limit * d / spent)` với `d = today.getDayOfMonth()`, tính bằng số nguyên `(limit * d + spent - 1) / spent`; chỉ hiển thị khi `X < số ngày của tháng` (nếu `X` không nhỏ hơn thì dự kiến không chạm trong tháng). `spent` lấy từ `BudgetProgress.spentAmount` do `CalculateBudgetProgressUseCase` đã tính (không tính lại). Giả định tuyến tính: tốc độ chi trung bình đều theo ngày; đây là ước tính thống kê, không phải dự đoán.

**Gợi ý hạn mức.** Lấy 3 tháng lịch liền trước `target`; một tháng chỉ tính khi có ít nhất một giao dịch chi (của danh mục đang chọn, hoặc của tất cả khi ngân sách tổng); `trung bình = tổng chi của các tháng có dữ liệu / số tháng có dữ liệu`, làm tròn nửa lên đến 1.000 gần nhất (`1000 * floorDiv(trungBinh + 500, 1000)`); không có tháng nào thì `null` (ẩn gợi ý). Lý do chỉ tính tháng có dữ liệu: tháng chưa dùng app không nên kéo trung bình xuống; làm tròn nghìn vì hạn mức người dùng đặt thường tròn nghìn. Tháng quá 3 tháng bị bỏ.

### 5.5. Ví dụ tính tay

**Bộ T4-1** (`today` = 2026-11-08, cửa sổ tháng này 01 đến 08/11/2026, tháng trước 01 đến 08/10/2026):

| Ngày | Danh mục | Số tiền | Thuộc |
|---|---|---|---|
| 03/11 | Ăn uống | 300.000 | tháng này |
| 05/11 | Ăn uống | 200.000 | tháng này |
| 06/11 | Di chuyển | 100.000 | tháng này |
| 09/11 | Ăn uống | 50.000 | loại (sau `today`) |
| 02/10 | Ăn uống | 400.000 | tháng trước |
| 07/10 | Di chuyển | 150.000 | tháng trước |
| 20/10 | Ăn uống | 999.999 | loại (sau ngày 8) |

Ăn uống: hiện tại 300.000 + 200.000 = 500.000; trước 400.000; `delta` +100.000; 100.000 x 100 / 400.000 = 25 nên +25%. Di chuyển: hiện tại 100.000; trước 150.000; `delta` -50.000; -50.000 x 100 / 150.000 = -33,33 nên -33%. Tổng: hiện tại 600.000; trước 550.000; `delta` +50.000; 50.000 x 100 / 550.000 = 9,09 nên +9%. Thứ tự: |+100.000| rồi |-50.000| nên Ăn uống trước Di chuyển (TN4-U01).

Các bộ nhỏ: TN4-U02 Giải trí 80.000 chỉ có tháng này nên `percent = null` ('mới'); Y tế 120.000 chỉ có tháng trước nên `current = 0`, `delta` -120.000, `percent` -100. TN4-U03 `today` 2027-03-30: tháng trước là 02/2027 có 28 ngày nên cửa sổ 01 đến 28/02; giao dịch 25/02 100.000 được tính (`previous` 100.000), 05/03 60.000 là `current`.

**Dự báo.** TN4-U05: limit 3.000.000, ngày 10, spent 2.000.000: 3.000.000 x 10 / 2.000.000 = 15 đúng, `X` = 15 < 30 nên hiển thị 'ngày 15/11'. TN4-U06: ngày 6 < 7 nên không dự báo. TN4-U07a: limit 5.000.000, ngày 20, spent 2.000.000: 5.000.000 x 20 / 2.000.000 = 50, không nhỏ hơn 30 nên không hiển thị; TN4-U07b: limit 3.000.000, ngày 10, spent 1.000.000: 30, không nhỏ hơn 30 nên không hiển thị. TN4-U08: limit 2.900.000, ngày 10, spent 1.000.000: 29.000.000 / 1.000.000 = 29 < 30 nên hiển thị ngày 29/11.

**Gợi ý.** TN4-U10: (3.000.000 + 4.000.000 + 5.000.000) / 3 = 4.000.000 (đã tròn nghìn), `monthsUsed` = 3. TN4-U11: (4.000.000 + 2.001.000) / 2 = 3.000.500; làm tròn nửa lên đến nghìn: 3.000.500 + 500 = 3.001.000 nên 3.001.000, `monthsUsed` = 2. TN4-U12: không có chi, hoặc chỉ có chi 06/2026 (ngoài 08, 09, 10/2026) nên `null`. TN4-U13: danh mục `cat-food` có 600.000 trong 10/2026 (giao dịch của `cat-ent`, giao dịch thu, giao dịch đã xoá và của user khác bị loại) nên trung bình 600.000, `monthsUsed` = 1.

### 5.6. Lưu trữ, cấu hình, offline

Room không đổi; SharedPreferences không dùng; Manifest, Gradle, `nav_graph.xml`, `strings.xml` không đổi. Mọi tính toán dùng dữ liệu Room cục bộ qua `TransactionRepository.getAll()`; không gọi mạng nên hành vi offline giống online.

### 5.7. Biên, bảo mật và tương tác

- **Múi giờ:** `ZoneId.systemDefault()` (cùng cách `AggregateAnalyticsUseCase` và `CalculateBudgetProgressUseCase` đang dùng).
- **Người dùng:** mọi use case nhận `userId` từ `AuthManager.getCurrentUserId()`; dữ liệu người dùng khác không được tính (TN4-U04, TN4-M04).
- **Đăng xuất, hết phiên, đa tài khoản:** không lưu trạng thái nào theo người dùng; không cần bộ dọn phiên; khi đổi tài khoản, ViewModel mới tính lại từ dữ liệu Room của tài khoản hiện tại.
- **Xoay màn hình, tiến trình bị huỷ:** kết quả tính lại từ Room khi tạo lại ViewModel; không có trạng thái cần giữ.
- **Thuật ngữ (AI-12):** thẻ, dòng dự báo và chip gợi ý đều ghi 'thống kê, không phải AI'; không dùng chữ 'AI', 'thông minh', 'dự đoán' trên giao diện.
- **Hiệu năng:** tính trên `AppExecutors.diskIO()`; số giao dịch lớn (5.000 dòng như bài đo hiện có) chỉ cần một lượt lọc và hai lần gọi `AggregateAnalyticsUseCase`.
- **Riêng tư (SEC-06, SEC-08):** không gửi dữ liệu nào lên backend; không log số tiền.

### 5.8. Sơ đồ tuần tự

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

Dự báo ngân sách và gợi ý hạn mức theo cùng khuôn: `BudgetListFragment` đưa `BudgetListViewModel.getProgressByBudgetId()` vào `BudgetProjectionViewModel.project(budgets, progressByBudgetId, today)`; `AddEditBudgetFragment` đưa phạm vi và kỳ vào `BudgetLimitSuggestionViewModel`. Nguồn code: `AnalyticsFragment`, `AnalyticsViewModel`, `BudgetListViewModel`, `CalculateBudgetProgressUseCase`, `AggregateAnalyticsUseCase`.

### 5.9. Use case (thêm vào `docs/USE_CASE_DIAGRAM.md` mục 2)

```mermaid
flowchart LR
    U(["Người dùng"]):::actor

    subgraph SYS["Plix - Phân tích và Ngân sách (bổ sung TN-4)"]
        A1(["Xem phân tích"])
        A6(["Xem so sánh với tháng trước (thống kê)"])
        B1(["Tạo ngân sách"])
        B5(["Xem dự báo chạm hạn mức (thống kê)"])
        B6(["Dùng gợi ý hạn mức (thống kê)"])
    end

    U --- A6
    A6 -. «extend» .-> A1
    U --- B5
    U --- B6
    B6 -. «extend» .-> B1

    classDef actor fill:#fff3cd,stroke:#b58900,stroke-width:2px
```

## 6. TN-5: Làm mới và đồng bộ (SYNC-10, SYNC-11, SYNC-12)

### 6.1. Luồng người dùng và quyết định thiết kế

**Luồng.**

1. Ở Home, Giao dịch, Ngân sách, Mục tiêu: kéo xuống khi danh sách đang ở đầu. Vòng quay (`SwipeRefreshLayout`, màu `@color/primary`) hiện cho tới khi đồng bộ kết thúc.
2. Kết thúc thành công: Snackbar 'Đã đồng bộ'. Lỗi: Snackbar với nội dung lỗi lấy từ `SyncRepository.getLastSyncError()` (chuỗi do `SyncPreferences` đã lưu, ví dụ 'Máy chủ phản hồi lỗi (mã 503)'). Offline: Snackbar 'Không có mạng, dữ liệu sẽ đồng bộ khi có mạng' và vòng quay không hiện. Không bắt đầu được sau 8 giây: Snackbar 'Không thể đồng bộ lúc này, thử lại sau'.
3. Khi app quay lại foreground (từ nền hoặc sau khi tắt màn hình), nếu đã đăng nhập và lần yêu cầu trước cách đây từ 60 giây trở lên thì tự yêu cầu đồng bộ qua `SyncRepository.requestSync()` (debounce 3 giây có sẵn). Xoay màn hình không tính là quay lại foreground.
4. Chạm biểu tượng trạng thái đồng bộ hiện có (`SyncIndicatorMenuProvider`) mở hộp thoại 'Trạng thái đồng bộ' có thêm dòng 'Đồng bộ lần cuối: 14:05 08/11/2026' (hoặc 'Đồng bộ lần cuối: chưa có') ở cả ba trạng thái IDLE, SYNCING, ERROR.

**Quyết định thiết kế.**

- **Màn có kéo để làm mới:** Home, Giao dịch, Ngân sách, Mục tiêu (bốn màn danh sách chính của `homeGraph` và `budgetGoalGraph`, dữ liệu đến từ bảng được đồng bộ). Không thêm vào Phân tích (biểu đồ tính từ dữ liệu có sẵn, không phải danh sách; Phân tích hiển thị lại khi dữ liệu Room đổi) và không thêm vào Cài đặt, Danh mục, form (không phải màn xem dữ liệu đồng bộ).
- **Vị trí 'Đồng bộ lần cuối':** trong hộp thoại trạng thái đồng bộ hiện có, vì đã là nơi người dùng tra cứu trạng thái đồng bộ (`SyncIndicatorMenuProvider.showStatusDialog`, dòng 112 đến 128); không thêm chữ cố định lên màn hình để tránh chiếm chỗ.
- **Lượt đồng bộ khi kéo:** thêm `SyncScheduler.requestSyncNow()` không trễ, ràng buộc `NetworkType.CONNECTED`, tên duy nhất `SyncWorker.UNIQUE_ONE_TIME_WORK_NAME`, chính sách `KEEP` (không huỷ lượt đang chạy). `requestSync()` hiện có dùng `REPLACE` kèm trễ 3 giây và vẫn là đường của foreground. Hệ quả: nếu có một lượt debounce đang chờ thì `KEEP` giữ lượt đó nên lượt kéo bắt đầu tối đa sau 3 giây, nằm trong ngưỡng 8 giây; trường hợp lượt đang chờ thử lại sau lỗi: xem mục 6.7.
- **Không đổi cursor, tombstone, định dạng đồng bộ:** chỉ thêm một khoá `SharedPreferences` và một lần ghi sau khi lượt đồng bộ thành công.

### 6.2. Màn hình và trạng thái

- `fragment_home.xml`: bọc `SwipeRefreshLayout` (id `swipeRefresh`) quanh `scrollHome`; chỉ thêm thẻ mở và thẻ đóng, không thụt lề lại nội dung bên trong, giữ `layoutHomeLoading`, `emptyHome`, `expandableFab` và mọi id hiện có.
- `fragment_transaction_list.xml`, `fragment_budget_list.xml`, `fragment_goal_list.xml`: bọc `SwipeRefreshLayout` (id `swipeRefresh`) quanh `FrameLayout` chứa recycler và các khối trạng thái (cùng cách).
- Với ba màn danh sách, Fragment gọi `setOnChildScrollUpCallback` để chỉ cho kéo khi recycler ở đầu (`!recycler.canScrollVertically(-1)`); danh sách trống vẫn kéo được.
- Trạng thái: Loading (vòng quay của `SwipeRefreshLayout`); Empty (không áp dụng, danh sách trống vẫn kéo được); Error và Offline qua Snackbar nêu ở mục 6.1; Snackbar neo vào `requireActivity().findViewById(android.R.id.content)`.
- Hộp thoại trạng thái: giữ tiêu đề 'Trạng thái đồng bộ' và nút 'Đóng'; nội dung = văn bản hiện có theo trạng thái + xuống dòng + 'Đồng bộ lần cuối: ' + giá trị.

### 6.3. Lớp MVVM và máy trạng thái

| Package | Lớp | Trách nhiệm | Chữ ký Java cần có | Phụ thuộc |
|---|---|---|---|---|
| `data/sync` | `SyncPreferences` (sửa) | Lưu thời điểm đồng bộ thành công theo người dùng (khoá `last_success_at_<userId>`, kiểu long, tệp `sync_prefs` hiện có) | `long getLastSuccessAt(String userId)` (0 khi chưa có) `void setLastSuccessAt(String userId, long timeMillis)` `void clearLastSuccessAt(String userId)` | Không có |
| `data/sync` | `SyncWorker` (sửa) | Ngay sau `syncPreferences.clearLastError()` (dòng 98) gọi `setLastSuccessAt(userId, System.currentTimeMillis())`; chỉ chạm tới khi cả đẩy và kéo thành công và không bị dừng | không đổi chữ ký | `SyncPreferences` |
| `data/sync` | `SyncScheduler` (sửa) | Thêm lượt đồng bộ ngay | `public void requestSyncNow()` | WorkManager |
| `data/repository` | `SyncRepository`, `SyncRepositoryImpl` (sửa) | Thêm ba hàm; `SyncRepositoryImpl` thêm `NetworkObserver` và `AuthManager` vào constructor `@Inject` (provider trong `DataModule` chỉ nhận `SyncRepositoryImpl` nên không sửa `DataModule`) | `void requestSyncNow()` `long getLastSuccessAt()` (0 khi không có người dùng) `boolean isOnline()` | `SyncScheduler`, `SyncPreferences`, `NetworkObserver`, `AuthManager` |
| `data/sync` | `ForegroundSyncObserver` | `@Singleton`, `implements DefaultLifecycleObserver`; `MIN_INTERVAL_MILLIS = 60_000L` | `void onStart(LifecycleOwner owner)` `void onForeground(long nowMillis)` | `SyncRepository`, `AuthManager` |
| `core` | `PlixApplication` (sửa) | `ProcessLifecycleOwner.get().getLifecycle().addObserver(foregroundSyncObserver)`; gọi `ReceiptImageStore.deleteAll()` trên `AppExecutors.diskIO()` | Không có | `ForegroundSyncObserver`, `ReceiptImageStore`, `AppExecutors` |
| `presentation/sync` | `LastSyncFormatter` | Định dạng thời điểm; Java thuần | `public static String format(@Nullable Long lastSuccessAt, ZoneId zone)` (null hoặc nhỏ hơn hoặc bằng 0 trả 'chưa có') | Không có |
| `presentation/sync` | `SyncRefreshEvent` | Giá trị sự kiện một lần cho Snackbar | `public enum Type { SUCCESS, ERROR, OFFLINE, NOT_STARTED } public final Type type; public final String message;` | Không có |
| `presentation/sync` | `SyncRefreshViewModel` | Máy trạng thái kéo để làm mới (bên dưới); mỗi Fragment một thể hiện | `void requestRefresh()` `void onRefreshTimeout()` `void onEventHandled()` `LiveData<Boolean> getRefreshing()` `LiveData<SyncRefreshEvent> getEvent()` | `SyncRepository` |
| `presentation/sync` | `SyncStatusViewModel` (sửa) | Thêm giá trị cho hộp thoại | `long getLastSuccessAt()` | `SyncRepository` |
| `presentation/sync` | `SyncIndicatorMenuProvider` (sửa) | Thêm dòng 'Đồng bộ lần cuối' vào `showStatusDialog` | Không có | `LastSyncFormatter` |
| `presentation/transaction`, `budget`, `goal` | `HomeFragment`, `TransactionListFragment`, `BudgetListFragment`, `GoalListFragment` (sửa) | Chỉ hiển thị: gắn `setOnRefreshListener`, quan sát `getRefreshing()` và `getEvent()`, `postDelayed(8_000)` gọi `onRefreshTimeout()` | Không có | `SyncRefreshViewModel` bằng `new ViewModelProvider(this).get(SyncRefreshViewModel.class)` |

**Máy trạng thái `SyncRefreshViewModel`** (trạng thái trong: `refreshing`, `sawSyncing`):

1. `requestRefresh()`: nếu `refreshing = true` thì bỏ qua (kéo liên tiếp chỉ tạo một lượt, TN5-U07). Ngược lại gọi `syncRepository.requestSyncNow()` đúng một lần; nếu `!syncRepository.isOnline()` thì phát `OFFLINE` ('Không có mạng, dữ liệu sẽ đồng bộ khi có mạng') và không đặt `refreshing` (lượt vẫn được xếp, WorkManager chạy khi có mạng); nếu online thì `refreshing = true`, `sawSyncing = (getSyncStatus() hiện là SYNCING)`.
2. Quan sát `getSyncStatus()`: khi `SYNCING` thì `sawSyncing = true`. Khi `IDLE` hoặc `ERROR` mà `refreshing` và `sawSyncing`: `refreshing = false`; `ERROR` phát `ERROR` kèm `getLastSyncError()` (nếu null dùng 'Đồng bộ thất bại'); `IDLE` phát `SUCCESS` 'Đã đồng bộ'. Giá trị IDLE có sẵn từ trước khi lượt bắt đầu không kết thúc vòng quay vì chưa thấy `SYNCING`.
3. `onRefreshTimeout()` (Fragment gọi sau 8.000 ms): nếu `refreshing` và chưa `sawSyncing` thì `refreshing = false` và phát `NOT_STARTED` ('Không thể đồng bộ lúc này, thử lại sau'); ngược lại không làm gì (đã bắt đầu thì chờ đến khi kết thúc).
4. `onEventHandled()` xoá sự kiện để không phát lại khi xoay màn hình.

`ForegroundSyncObserver.onForeground(now)`: bỏ qua nếu `!authManager.isLoggedIn()` hoặc `now - lastRequestAt < 60_000`; ngược lại gọi `syncRepository.requestSync()` và đặt `lastRequestAt = now`. Giá trị ban đầu `lastRequestAt = 0` nên lần khởi động nguội đầu tiên cũng yêu cầu một lượt đồng bộ.

### 6.4. Định dạng 'Đồng bộ lần cuối' và ví dụ tính tay

`LastSyncFormatter.format` dùng `DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")` với múi giờ thiết bị (`ZoneId.systemDefault()` khi gọi từ hộp thoại).

| Test | Đầu vào | Tính tay | Kết quả |
|---|---|---|---|
| TN5-U01 | 1794121500000 ms, `Asia/Ho_Chi_Minh` | 1794121500000 ms = 2026-11-08 07:05:00 UTC; cộng 7 giờ | `14:05 08/11/2026` |
| TN5-U01 | 1794121500000 ms, UTC | không cộng múi giờ | `07:05 08/11/2026` |
| TN5-U02 | `null` | không có giá trị | `chưa có` |

Dòng hiển thị: 'Đồng bộ lần cuối: 14:05 08/11/2026' hoặc 'Đồng bộ lần cuối: chưa có' (SYNC-12).

### 6.5. Đồng bộ khi về foreground

- Dùng `ProcessLifecycleOwner` (`androidx.lifecycle:lifecycle-process:2.8.7`, CXM-10). Theo mô tả của lớp này, các sự kiện dừng bị trì hoãn đủ lâu để việc tạo lại Activity do xoay màn hình không phát sự kiện; điều này được kiểm chứng ở TN5-M03 (xoay màn hình không kích hoạt đồng bộ), không coi là đã biết.
- Giới hạn 60 giây nằm trong `ForegroundSyncObserver` (kiểm thử được bằng `onForeground(long)` không cần Android, TN5-U08, TN5-U09); chống gọi dồn ở lớp dưới vẫn do debounce 3 giây của `SyncScheduler.requestSync()` và `SyncLock` của `SyncWorker` giữ nguyên.
- Giá trị 60 giây: đủ dài để việc chuyển qua lại ứng dụng nhanh không tạo lượt đồng bộ liên tiếp, đủ ngắn để dữ liệu từ thiết bị khác được kéo về khi người dùng quay lại sau một khoảng nghỉ. Đây là quyết định kỹ thuật, không phải số đo.

### 6.6. Lưu trữ và đăng xuất

- Room không đổi; định dạng đồng bộ, con trỏ kéo (`pull_cursor_<userId>_<bảng>`) và tombstone không đổi.
- `SyncPreferences`: thêm khoá `last_success_at_<userId>` (long). `LogoutRepositoryImpl.clearLocalSession` gọi `syncPreferences.clearLastSuccessAt(userId)` ngay cạnh `clearPullCursors(userId)` (DP-9-L1); thứ tự các bước đăng xuất (Master Plan 18.5) giữ nguyên.
- Manifest, `nav_graph.xml`, `strings.xml`: không đổi. Gradle: thêm `swiperefreshlayout:1.2.0` và `lifecycle-process:2.8.7` (mục 2.5).

### 6.7. Biên, bảo mật và tương tác

- **Hết phiên, chưa đăng nhập:** `ForegroundSyncObserver` bỏ qua khi `isLoggedIn()` sai; kéo để làm mới chỉ có ở màn sau đăng nhập.
- **Đăng xuất trong lúc kéo hoặc đồng bộ nền:** luồng hiện có tự xử lý (kiểm tra pending, đồng bộ cuối 10 giây, xác nhận, xoá dữ liệu); TN5-M05 hồi quy. `last_success_at_<userId>` bị xoá cùng cursor.
- **Nhiều tài khoản:** khoá theo `user_id`; tài khoản mới chưa đồng bộ thấy 'chưa có'.
- **Mất mạng giữa chừng:** lượt kết thúc ở `ERROR` nên vòng quay tắt và Snackbar lỗi hiện; không ghi `last_success_at`.
- **Xoay màn hình:** `getRefreshing()` giữ vòng quay; `getEvent()` xoá bằng `onEventHandled()`; `postDelayed` huỷ trong `onDestroyView`. Tiến trình bị huỷ: lượt WorkManager vẫn chạy, trạng thái cũ không cần khôi phục.
- **Bảo mật:** không thêm request nào ngoài `SyncWorker` hiện có; không log nội dung dữ liệu; Snackbar lỗi chỉ hiện chuỗi lỗi đã được `ErrorMapper` và `SyncPreferences` làm sạch.
- **Hạn chế đã biết:** `SyncStatus` không có giá trị 'hết hạn'; nếu `SYNCING` kéo dài bất thường thì vòng quay chờ đến khi kết thúc. Nếu `SyncWorker` đang ở trạng thái chờ thử lại sau một lỗi trước đó (`Result.retry`), `KEEP` giữ lượt chờ đó, lượt kéo không bắt đầu trong 8 giây và người dùng thấy 'Không thể đồng bộ lúc này, thử lại sau'; đây là hành vi chấp nhận được vì dữ liệu vẫn an toàn trên máy và lượt chờ sẽ tự chạy.

### 6.8. Sơ đồ tuần tự

```mermaid
sequenceDiagram
    autonumber
    actor U as Người dùng
    participant F as Fragment (Home/Giao dịch/Ngân sách/Mục tiêu)
    participant VM as SyncRefreshViewModel
    participant SR as SyncRepository
    participant SS as SyncScheduler
    participant SW as SyncWorker
    participant SP as SyncPreferences

    U->>F: Kéo xuống
    F->>VM: requestRefresh()
    VM->>SR: isOnline()
    alt Offline
        VM->>SR: requestSyncNow()
        VM-->>F: event OFFLINE (không quay)
    else Online
        VM->>SR: requestSyncNow()
        SR->>SS: requestSyncNow() (KEEP, CONNECTED)
        SS-->>SW: chạy lượt đồng bộ
        SW-->>SR: SyncStatus SYNCING
        SW->>SP: setLastSuccessAt(userId, now) khi đẩy và kéo thành công
        SW-->>SR: SyncStatus IDLE hoặc ERROR
        VM-->>F: refreshing=false, event SUCCESS hoặc ERROR
    end
    F-->>U: Snackbar kết quả
```

Về foreground: `ProcessLifecycleOwner` -> `ForegroundSyncObserver.onStart` -> `onForeground(now)` -> (đã đăng nhập và cách lần trước từ 60 giây) -> `SyncRepository.requestSync()` -> `SyncScheduler.requestSync()` (debounce 3 giây). Nguồn code: `SyncScheduler`, `SyncWorker`, `SyncPreferences`, `SyncRepositoryImpl`, `SyncIndicatorMenuProvider` (xem `docs/SEQUENCE_DIAGRAMS.md` phần đồng bộ).

### 6.9. Use case (thêm vào `docs/USE_CASE_DIAGRAM.md` mục 1)

```mermaid
flowchart LR
    U(["Người dùng"]):::actor

    subgraph SYS["Plix - Đồng bộ (bổ sung TN-5)"]
        Y1(["Đồng bộ dữ liệu"])
        Y5(["Kéo để làm mới"])
        Y6(["Xem thời điểm đồng bộ lần cuối"])
    end

    U --- Y5
    Y5 -. «include» .-> Y1
    U --- Y6

    classDef actor fill:#fff3cd,stroke:#b58900,stroke-width:2px
```



## 7. TN-6: Gợi ý giao dịch định kỳ từ lịch sử (FIN-17, FIN-18, FIN-19)

Thuật toán thống kê chạy trên máy; không gọi mạng; không khẳng định độ chính xác.

### 7.1. Luồng người dùng

1. Mở Home. Nếu lịch sử có khoản lặp hằng tháng (mục 7.3) và chưa bị bỏ qua, thẻ 'Tạo giao dịch định kỳ?' hiện ở đầu nội dung, tối đa một ứng viên mỗi lần.
2. 'Tạo': mở form Thêm giao dịch với số tiền, loại, danh mục, ghi chú điền sẵn, công tắc định kỳ bật và 'Lặp lại vào ngày D hằng tháng'; ngày giao dịch là lần đến hạn kế tiếp (mục 7.6). Người dùng kiểm tra, sửa và bấm 'Lưu giao dịch'; chỉ lúc đó mẫu định kỳ mới được tạo (bằng `AddTransactionUseCase` hiện có). Thoát form không lưu thì không có gì thay đổi.
3. 'Bỏ qua': thẻ biến mất; khoá `type|categoryId` được lưu theo người dùng nên không hiện lại cho cùng loại và danh mục.
4. Offline: thẻ vẫn hiện (tính từ Room).

### 7.2. Màn hình và trạng thái

Thêm vào `R/layout/fragment_home.xml` (thiết kế mới theo token hiện có, không có trong `plix-ui-design.html`), vào đầu nội dung cuộn của `scrollHome`, `CardView` `cardRecurringSuggestion` (`Widget.Plix.Card`, mặc định gone):

| # | View (id) | Văn bản | Ghi chú |
|---|---|---|---|
| 1 | `textRecurringSuggestionTitle` (`TextAppearance.Plix.SectionTitle`) | Tạo giao dịch định kỳ? | dòng đầu của thẻ |
| 2 | `textRecurringSuggestionDetail` (`TextAppearance.Plix.Body`) | Netflix: 3 tháng liên tiếp, khoảng 260.000đ vào ngày 5 | dựng từ ghi chú của giao dịch gần nhất; không có ghi chú thì 'Khoản chi' hoặc 'Khoản thu' theo loại; số tiền định dạng như `45.000đ` |
| 3 | `buttonCreateRecurring` (`Widget.Plix.Button`) | Tạo | chiều cao tối thiểu `@dimen/touch_target_min` |
| 4 | `buttonDismissRecurring` (`Widget.Plix.Button.Text`) | Bỏ qua | chiều cao tối thiểu `@dimen/touch_target_min` |

Trạng thái: Loading: thẻ ẩn (không chặn Home); Empty: thẻ ẩn khi không có ứng viên; Error: thẻ ẩn; Offline: không ảnh hưởng. Form Thêm giao dịch khi mở từ thẻ: công tắc định kỳ và 'Lặp lại vào ngày D hằng tháng' dùng các view hiện có của `AddEditTransactionFragment`, điền qua `AddEditTransactionViewModel` (mục 4.2, hợp đồng C2).

### 7.3. Thuật toán và ngưỡng

`DetectRecurringCandidatesUseCase.execute(all, activeTemplates, dismissedKeys, userId, today, zone)` (Java thuần, dùng `java.time`, không import `android.*`):

1. **Giao dịch đủ điều kiện:** `userId` trùng, `isDeleted = false`, `recurrenceParentId == null` (loại giao dịch do `RecurringTransactionWorker` sinh), `isRecurring = false` (loại mẫu), `categoryId != null`, `amount > 0`, `occurredAt` không sau cuối ngày `today` theo `zone`.
2. **Nhóm:** theo `key = type + "|" + categoryId`. Không nhóm theo ghi chú vì ghi chú thường thay đổi; hạn chế: hai khoản lặp khác nhau trong cùng danh mục cùng tháng làm tháng đó không 'đơn' và cắt chuỗi (BD8).
3. **Loại nhóm đã có mẫu:** bỏ nhóm mà `activeTemplates` có mẫu (`userId` trùng, `isRecurring`, `recurrenceParentId == null`, chưa xoá) cùng `type` và `categoryId`.
4. **Tháng:** gom giao dịch của nhóm theo `YearMonth` của ngày địa phương theo `zone`. Tháng 'đơn' là tháng có đúng một giao dịch.
5. **Neo:** tháng gần nhất của nhóm phải là tháng của `today` hoặc tháng liền trước và phải là tháng đơn; giao dịch của tháng đó là **tham chiếu** (số tiền `A`, ngày `D`, ghi chú).
6. **Đi lùi:** từng tháng liền trước; tháng phải là đơn, `|số tiền - A| x 100 <= A x 10` (độ lệch số tiền tối đa 10%), và `|ngày - min(D, số ngày của tháng đó)| <= 3`; dừng ở tháng đầu tiên không khớp hoặc khi đã xét đủ 12 tháng kể cả neo.
7. **Ứng viên:** chuỗi (kể cả neo) có từ 3 tháng trở lên: `RecurringCandidate{type, categoryId, amount = A, dayOfMonth = D, note, consecutiveMonths, lastOccurredAt, key}`.
8. **Bỏ qua:** loại ứng viên có `key` thuộc `dismissedKeys`.
9. **Thứ tự:** `consecutiveMonths` giảm dần, rồi `amount` giảm dần, rồi `key` tăng dần.

| Ngưỡng | Giá trị | Lý do chọn (quyết định kỹ thuật, chưa đo) |
|---|---|---|
| `MIN_CONSECUTIVE_MONTHS` | 3 | Một lần hoặc hai tháng liền dễ là trùng hợp; ba tháng liên tiếp là số nhỏ nhất cho thấy khoản lặp lại nhiều hơn một lần. Tăng lên làm gợi ý đến chậm hơn, giảm xuống làm gợi ý nhiều nhưng nhiễu hơn. |
| `AMOUNT_TOLERANCE_PERCENT` | 10 | Cho phép dao động nhỏ như tiền điện, internet đổi theo tháng nhưng loại các khoản khác nhau cùng danh mục; so với giao dịch gần nhất để bám giá hiện tại. |
| `DAY_TOLERANCE_DAYS` | 3 | Ngày thanh toán thường lệch vài ngày do cuối tuần, ngày lễ; so với ngày của giao dịch gần nhất và kẹp theo độ dài tháng để ngày 31 không làm đứt chuỗi. |
| `LOOKBACK_MONTHS` | 12 | Giới hạn chi phí tính và tránh nối chuỗi quá xa; chuỗi dài hơn 12 tháng không cần phân biệt thêm. |

Các điểm chủ ý: dùng ngày địa phương theo múi giờ thiết bị (BD14, BD15); ngày 31 ở tháng ngắn dùng `min(D, số ngày của tháng)` (BD13); giao dịch tương lai bị loại (BD20); thu nhập cũng được xét (BD16). Giới hạn đã biết: một mẫu định kỳ tạo từ gợi ý khiến `RecurringTransactionWorker` hiện có sinh thêm một bản trong cùng tháng với mẫu (DP_01 mục 8, kiểm tra ở TN6-M03); Worker không bị sửa.

### 7.4. Bộ dữ liệu cố định BD1 đến BD20 và kết quả tính tay

Mọi bộ dùng `today` = 2026-11-08 và `zone` = `Asia/Ho_Chi_Minh` trừ khi ghi khác; loại `expense`, danh mục `cat-ent`, người dùng `user-A`, không có mẫu, `dismissedKeys` rỗng.

| Mã | Dữ liệu | Tính tay | Kết quả | Test |
|---|---|---|---|---|
| BD1 | 260.000 vào 05/08, 05/09, 05/10/2026 | Neo: tháng 10 (liền trước, đơn); tháng 9 và 8 đều lệch 0 ngày, 0 tiền; tháng 7 không có nên dừng; chuỗi 3 | 1 ứng viên: expense, cat-ent, 260.000, ngày 5, 3 tháng | TN6-U01 |
| BD2 | 260.000 vào 05/09, 05/10 | Chuỗi 2 nhỏ hơn 3 | không có | TN6-U02 |
| BD3 | ngày 5: 08 = 200.000, 09 = 200.000, 10 = 230.000 | A = 230.000; tháng 9: 30.000 x 100 = 3.000.000 > 230.000 x 10 = 2.300.000; chuỗi 1 | không có | TN6-U03 |
| BD4 | ngày 5: 08 = 210.000, 09 = 220.000, 10 = 230.000 | A = 230.000; tháng 9: 10.000 x 100 = 1.000.000 <= 2.300.000; tháng 8: 20.000 x 100 = 2.000.000 <= 2.300.000; chuỗi 3 | 1 ứng viên 230.000, 3 tháng | TN6-U04 |
| BD5 | 100.000: 05/08, 08/09, 05/10 | D = 5; tháng 9: \|8 - 5\| = 3 <= 3; tháng 8: 0; chuỗi 3 | 1 ứng viên ngày 5, 3 tháng | TN6-U05 |
| BD6 | 100.000: 05/08, 09/09, 05/10 | tháng 9: \|9 - 5\| = 4 > 3; chuỗi 1 | không có | TN6-U06 |
| BD7 | 100.000 ngày 5 chỉ tháng 08 và 10 | tháng 9 không có nên chuỗi dừng ở 1 | không có | TN6-U07 |
| BD8 | 100.000: 05/08, 05/09, 20/09, 05/10 | tháng 9 có 2 giao dịch (không đơn) nên chuỗi từ neo chỉ còn tháng 10 | không có | TN6-U08 |
| BD9 | 100.000 ngày 5 tháng 08, 09, 10, đều có `recurrenceParentId` = 'tpl-1' | bị loại ở bước 1 | không có | TN6-U09 |
| BD10 | dữ liệu BD1 cộng 1 mẫu (`isRecurring = true`, `recurrenceParentId = null`, chưa xoá, expense, cat-ent) | nhóm bị loại ở bước 3 | không có | TN6-U10 |
| BD11 | dữ liệu BD1 nhưng giao dịch tháng 09 `isDeleted = true` | bước 1 loại tháng 9; chuỗi 1 | không có | TN6-U11 |
| BD12 | dữ liệu BD1 nhưng `userId` = 'user-B', gọi với 'user-A' | bước 1 loại hết | không có | TN6-U12 |
| BD13 | `today` 2027-04-10; cat-rent 5.000.000: 31/01, 28/02, 31/03/2027 | Neo tháng 3 (liền trước), D = 31; tháng 2: min(31, 28) = 28, \|28 - 28\| = 0; tháng 1: min(31, 31) = 31, lệch 0; chuỗi 3 | 1 ứng viên ngày 31, 3 tháng | TN6-U13 |
| BD14 | 90.000 tại 2026-07-31T17:30Z, 2026-08-31T17:30Z, 2026-09-30T17:30Z; zone Asia/Ho_Chi_Minh (UTC+7) | Giờ địa phương: 01/08 00:30, 01/09 00:30, 01/10 00:30; neo tháng 10, D = 1; chuỗi 3 | 1 ứng viên ngày 1, 3 tháng | TN6-U14 |
| BD15 | Như BD14 nhưng zone UTC | Tháng 07, 08, 09 (ngày 31, 31, 30); tháng gần nhất là 09, không phải tháng 10 hay 11 nên không có neo | không có | TN6-U15 |
| BD16 | income cat-salary 15.000.000 ngày 10: 08, 09, 10/2026 | Chuỗi 3 loại income | 1 ứng viên income, 15.000.000, ngày 10, 3 tháng | TN6-U16 |
| BD17 | dữ liệu BD1 nhưng `categoryId = null` | bị loại ở bước 1 | không có | TN6-U17 |
| BD18 | dữ liệu BD1 và `dismissedKeys` = {'expense\|cat-ent'} | bị loại ở bước 8 | không có | TN6-U18 |
| BD19 | 100.000 ngày 5 tháng 09, 10, 11/2026; `today` 2026-11-08 | 05/11 không sau cuối ngày 08/11 nên được xét; neo tháng 11 (tháng hiện tại); tháng 10 và 9 khớp; chuỗi 3 | 1 ứng viên, 3 tháng | TN6-U19 |
| BD20 | Như BD19 nhưng `today` 2026-11-04 | 05/11 sau cuối ngày 04/11 nên bị loại; neo tháng 10; tháng 9 khớp; tháng 8 không có; chuỗi 2 | không có | TN6-U20 |

Thứ tự (TN6-U21): BD1 (chuỗi 3 tháng, 260.000) cộng cat-rent 5.000.000 ngày 1 các tháng 07, 08, 09, 10/2026 (chuỗi 4 tháng): cat-rent đứng trước vì 4 > 3.

### 7.5. Lớp, lưu trữ và nối giao diện

| Package | Lớp | Trách nhiệm | Chữ ký Java cần có | Phụ thuộc |
|---|---|---|---|---|
| `domain/usecase/transaction` | `RecurringCandidate` | Giá trị bất biến | `public final String type, categoryId; public final long amount; public final int dayOfMonth; public final String note; public final int consecutiveMonths; public final long lastOccurredAt; public String getKey()` (trả `type + '\|' + categoryId`) | Không có |
| `domain/usecase/transaction` | `DetectRecurringCandidatesUseCase` | Thuật toán mục 7.3 | `public List<RecurringCandidate> execute(List<TransactionEntity> all, List<TransactionEntity> activeTemplates, Set<String> dismissedKeys, String userId, LocalDate today, ZoneId zone)` | Không có |
| `domain/usecase/transaction` | `RecurringPrefillDateCalculator` | Ngày điền sẵn (mục 7.6) | `public LocalDate calculate(int dayOfMonth, LocalDate today)` | Không có |
| `data/recurring` | `RecurringSuggestionPreferences` | Danh sách bỏ qua theo người dùng; không `implements UserSessionCleaner` (hợp đồng C1 nối bằng method reference ở DP-22-V1) | `Set<String> getDismissedKeys(String userId)` `void dismiss(String userId, String key)` `void clearForUser(@Nullable String userId)` | `@ApplicationContext` |
| `core/di` | `RecurringSuggestionModule` | Đăng ký bộ dọn: `@Provides @IntoSet static UserSessionCleaner provideRecurringSuggestionCleaner(RecurringSuggestionPreferences prefs) { return prefs::clearForUser; }` | `@Module @InstallIn(SingletonComponent.class)` | `UserSessionCleaner` (C1) |
| `presentation/transaction` | `RecurringPrefill` | Giá trị điền sẵn thuần Java | `public final long amount; public final String type; public final String categoryId; public final String note; public final long occurredAt; public final int recurringDay;` | Không có |
| `presentation/transaction` | `RecurringSuggestionViewModel` | `@HiltViewModel`: tính ứng viên đầu tiên trên `AppExecutors.diskIO()` từ giao dịch (`TransactionRepository.getAll()` như `HomeViewModel`), `TransactionDao.getActiveRecurringTemplates()` qua repository hiện có, lọc theo `AuthManager.getCurrentUserId()` | `LiveData<UiState<RecurringCandidate>> getSuggestion()` `void dismiss()` `RecurringPrefill accept()` | `TransactionRepository`, `AuthManager`, `RecurringSuggestionPreferences`, `DetectRecurringCandidatesUseCase`, `RecurringPrefillDateCalculator`, `AppExecutors` |
| `presentation/transaction` | `HomeFragment` (sửa) | Chỉ hiển thị: hiện thẻ khi `Success`; 'Tạo' gọi `accept()` rồi `navigate(R.id.action_homeFragment_to_addEditTransactionFragment, TransactionPrefillArgs.toBundle(amount, type, occurredAt, note, categoryId, recurringDay))`; 'Bỏ qua' gọi `dismiss()` | Không có | `RecurringSuggestionViewModel`, `TransactionPrefillArgs` |

`accept()` tạo `RecurringPrefill` với `amount = candidate.amount`, `type`, `categoryId`, `note`, `occurredAt = đầu ngày của RecurringPrefillDateCalculator.calculate(dayOfMonth, today) theo ZoneId.systemDefault()`, `recurringDay = dayOfMonth`; sau đó Fragment gọi `TransactionPrefillArgs.toBundle(amount, type, occurredAt, note, categoryId, recurringDay)`. Không có mẫu nào được tạo ở bước này.

Lưu trữ: Room không đổi; SharedPreferences tệp `recurring_suggestion_prefs`, `StringSet` khoá `dismissed_<userId>` (giá trị `type|categoryId`); `clearForUser(userId)` xoá khoá đó (kể cả khi `userId` null thì không làm gì).

### 7.6. Ngày điền sẵn và ví dụ tính tay

`RecurringPrefillDateCalculator.calculate(D, today)`: `c = ngày D của tháng của today, kẹp theo số ngày của tháng`; nếu `c` sau `today` thì kết quả là `c`; ngược lại `c` = ngày D của tháng sau (kẹp theo số ngày của tháng sau); nếu năm của kết quả khác năm của `today` thì kết quả là `today` (`FormValidator.validateOccurredAt` chỉ cho phép tới hết năm hiện tại, `FormValidator.java` dòng 45 đến 52).

| Test | `today` | D | Tính tay | Kết quả |
|---|---|---|---|---|
| TN6-U22 | 2026-11-08 | 5 | 05/11 không sau 08/11 nên sang tháng sau: 05/12 | 2026-12-05 |
| TN6-U23 | 2026-11-08 | 8 | 08/11 không sau 08/11 (bằng) nên 08/12 | 2026-12-08 |
| TN6-U24 | 2026-11-08 | 31 | tháng 11 có 30 ngày nên kẹp 30/11 sau 08/11 | 2026-11-30 |
| TN6-U25 | 2026-12-10 | 5 | 05/12 không sau 10/12 nên 05/01/2027; năm khác nên dùng hôm nay | 2026-12-10 |
| TN6-U26 | 2026-12-10 | 20 | 20/12 sau 10/12 | 2026-12-20 |

### 7.7. Biên, bảo mật và tương tác

- **Đăng xuất / đa tài khoản:** khoá bỏ qua theo `user_id`; `UserSessionCleaners.clearAll` gọi `RecurringSuggestionPreferences.clearForUser(userId)` khi đăng xuất (NF-11, DP-22-V1); tài khoản B vẫn thấy gợi ý mà A đã bỏ qua (TN6-I01, TN6-M02).
- **Mất mạng:** không gọi mạng nên không đổi hành vi (TN6-M05).
- **Ghi chú trên thẻ:** hiển thị ghi chú của chính người dùng; không log ghi chú hay số tiền (SEC-08); không gửi gì lên backend (SEC-06).
- **Xoay màn hình, tiến trình bị huỷ:** ứng viên tính lại từ Room khi tạo lại ViewModel; thẻ chỉ là kết quả tính, không có trạng thái cần giữ; danh sách bỏ qua nằm trong `SharedPreferences`.
- **Giao dịch bị xoá, sửa hoặc kéo về từ đồng bộ:** ứng viên tính lại từ dữ liệu hiện tại; không lưu ứng viên.
- **Chấp nhận nhưng không lưu:** không tạo gì, thẻ vẫn hiện lần sau; không có trạng thái 'đã tạo' riêng vì sau khi lưu, mẫu mới khiến nhóm bị loại ở bước 3.
- **Thuật ngữ (AI-12):** thẻ không gọi là AI; gọi là gợi ý từ lịch sử giao dịch.

### 7.8. Sơ đồ tuần tự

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

Nguồn code: `HomeFragment`, `HomeViewModel`, `AddTransactionUseCase`, `RecurringTransactionWorker` (quy tắc `MONTHLY:`) (thiết kế mới cho các lớp còn lại).

### 7.9. Use case (thêm vào `docs/USE_CASE_DIAGRAM.md` mục 2)

```mermaid
flowchart LR
    U(["Người dùng"]):::actor

    subgraph SYS["Plix - Giao dịch (bổ sung TN-6)"]
        T1(["Thêm giao dịch"])
        T8(["Nhận gợi ý giao dịch định kỳ từ lịch sử"])
        T9(["Bỏ qua gợi ý"])
    end

    U --- T8
    T8 -. «extend» .-> T1
    T9 -. «extend» .-> T8
    U --- T9

    classDef actor fill:#fff3cd,stroke:#b58900,stroke-width:2px
```



## 8. Thay đổi cấu hình tổng hợp và kiểm tra trùng tên

### 8.1. Gradle (`android/app/build.gradle.kts`, Long, DP-1-L3)

Ba dòng ở mục 2.5; không thêm thư viện nào khác. `work-runtime` 2.11.2, `hilt-work` 1.4.0, `lifecycle` 2.8.7 đã có (DP_01 H02).

### 8.2. Manifest (`AndroidManifest.xml`, Long, DP-2-L2)

Một `uses-feature camera required=false` và một `meta-data com.google.mlkit.vision.DEPENDENCIES = ocr`; không thêm quyền. Quyền `POST_NOTIFICATIONS`, `INTERNET`, `ACCESS_NETWORK_STATE` và `FileProvider` đã có.

### 8.3. `nav_graph.xml` và đối số điều hướng

| Thay đổi | Người, ngày | Mục |
|---|---|---|
| `addEditTransactionFragment`: thêm sáu `<argument>` prefill, giữ `transactionId` | Long, DP-1-L2 | 4.2 (C2) |
| `homeGraph`: thêm `receiptScanFragment` và action `action_receiptScanFragment_to_addEditTransactionFragment` (`popUpTo receiptScanFragment` inclusive) | Long, DP-7-L1 | 2.4 |
| `authGraph`: thêm `forgotPasswordFragment` và các action tới và từ `loginFragment` | Vương, DP-15-V1 | 1.6 |
| `settingsGraph`: thêm `changePasswordFragment` và action từ `settingsFragment` | Vương, DP-15-V1 | 1.6 |

TN-3, TN-4, TN-5, TN-6 không thêm đích điều hướng (TN-6 dùng action `action_homeFragment_to_addEditTransactionFragment` hiện có kèm Bundle).

### 8.4. Hilt

| Module | Nội dung | Người, ngày |
|---|---|---|
| `SessionCleanerModule` (mới) | `@Multibinds Set<UserSessionCleaner>` | Long, DP-1-L1 |
| `OcrModule` (mới) | `@Binds` `ReceiptOcrEngine`, `ReceiptRepository` | Long, DP-5-L1 |
| `ReminderModule` (mới, sửa ở DP-17) | `@Binds` `ReminderScheduler`, `NotificationPermissionChecker`; `@Binds @IntoSet UserSessionCleaner` cho `ReminderPreferences` | Long, DP-14-L1, DP-17-L1 |
| `RecurringSuggestionModule` (mới) | `@Provides @IntoSet static UserSessionCleaner` cho `RecurringSuggestionPreferences` | Vương, DP-22-V1 |

`DataModule` không đổi; ViewModel mới dùng `@HiltViewModel` + `@Inject` constructor; Worker mới dùng `@HiltWorker` + `@AssistedInject` như `RecurringTransactionWorker`.

### 8.5. Không đổi

Room (`AppDatabase` phiên bản 1, `schemas/1.json`; `GoalDao` chỉ thêm một truy vấn), định dạng đồng bộ, con trỏ và tombstone, mọi `android:id` đang được Java dùng, `strings.xml`, backend (FastAPI, `/categorize` dùng nguyên trạng, `/parse-nl` không dùng), `UseCase` hiện có (`AggregateAnalyticsUseCase`, `CalculateBudgetProgressUseCase`, `GoalStatusUseCase`, `CheckBudgetThresholdUseCase`, `AddTransactionUseCase`).

### 8.6. Kiểm tra trùng tên

Mọi tệp Java và XML mới của kế hoạch (cột tệp ở DP_04 mục 3) được đối chiếu với toàn bộ tên tệp trong `android/app/src` của zip: không có tên nào trùng với tệp đang có.


Số tệp mới đã đối chiếu: 93.


### 8.7. Tệp test, bản giả và tệp hỗ trợ kiểm thử

Danh sách các tệp phía test do kế hoạch tạo hoặc sửa; mã test và nội dung từng ca ở DP_03 mục 2, công việc ở DP_04 mục 3. Bản giả (lớp có tên bắt đầu bằng `Fake`) là lớp con hoặc cài đặt giao diện viết trong thư mục test, không có Mockito (DP_01 mục 2, H03).

| Tệp | Mới hoặc sửa | Vai trò | Mã test | Công việc |
|---|---|---|---|---|
| `TEST/core/auth/UserSessionCleanersTest.java` | mới | Test của `UserSessionCleaners` | TNX-U01, TNX-U02, TNX-U03 | DP-1-L1 (11/11/2026, Long) |
| `ANDROIDTEST/presentation/transaction/TransactionPrefillArgsInstrumentedTest.java` | mới | Test của `TransactionPrefillArgs` | TNX-I01 | DP-1-L2 (11/11/2026, Long) |
| `ANDROIDTEST/data/ocr/ReceiptImageStoreInstrumentedTest.java` | mới | Test của `ReceiptImageStore` | TN2-I01, TN2-I02 | DP-2-L2 (12/11/2026, Long) |
| `TEST/domain/usecase/ocr/ReceiptTextParserTest.java` | mới | Test của `ReceiptTextParser` | TN2-U01, TN2-U02, TN2-U03, TN2-U04, TN2-U05, TN2-U06, TN2-U07, TN2-U08, TN2-U09, TN2-U10, TN2-U11, TN2-U12, TN2-U13, TN2-U14, TN2-U15, TN2-U16, TN2-U17, TN2-U18, TN2-U19 | DP-4-L1 (14/11/2026, Long) |
| `TEST/presentation/transaction/ReceiptScanViewModelTest.java` | mới | Test của `ReceiptScanViewModel` | TN2-U20, TN2-U21, TN2-U22, TN2-U23, TN2-U24 | DP-6-L1 (16/11/2026, Long) |
| `TEST/presentation/transaction/FakeReceiptRepository.java` | mới | Bản giả dùng trong test của cùng tính năng | dùng chung cho nhiều test | DP-6-L1 (16/11/2026, Long) |
| `ANDROIDTEST/data/sync/SyncPreferencesLastSuccessInstrumentedTest.java` | mới | Test của `SyncPreferences` (thời điểm đồng bộ thành công) | TN5-I01 | DP-9-L1 (19/11/2026, Long) |
| `TEST/presentation/sync/LastSyncFormatterTest.java` | mới | Test của `LastSyncFormatter` | TN5-U01, TN5-U02 | DP-9-L3 (19/11/2026, Long) |
| `TEST/presentation/sync/SyncRefreshViewModelTest.java` | mới | Test của `SyncRefreshViewModel` | TN5-U03, TN5-U04, TN5-U05, TN5-U06, TN5-U07 | DP-10-L1 (20/11/2026, Long) |
| `TEST/presentation/sync/FakeSyncRepository.java` | mới | Bản giả dùng trong test của cùng tính năng | dùng chung cho nhiều test | DP-10-L1 (20/11/2026, Long) |
| `TEST/data/sync/ForegroundSyncObserverTest.java` | mới | Test của `ForegroundSyncObserver` | TN5-U08, TN5-U09 | DP-11-L1 (21/11/2026, Long) |
| `TEST/presentation/auth/FakeAuthManager.java` | mới | Bản giả dùng trong test của cùng tính năng | dùng chung cho nhiều test | DP-11-L1 (21/11/2026, Long) |
| `ANDROIDTEST/data/reminder/ReminderPreferencesInstrumentedTest.java` | mới | Test của `ReminderPreferences` | TN3-I01 | DP-14-L1 (24/11/2026, Long) |
| `TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java` | mới | Test của `ComputeNextTriggerUseCase` | TN3-U01, TN3-U02, TN3-U03, TN3-U04 | DP-14-L2 (24/11/2026, Long) |
| `TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java` | mới | Test của `FindUpcomingRecurringDueUseCase` | TN3-U05, TN3-U06, TN3-U07, TN3-U08 | DP-15-L1 (25/11/2026, Long) |
| `TEST/domain/usecase/reminder/FindGoalsNearDeadlineUseCaseTest.java` | mới | Test của `FindGoalsNearDeadlineUseCase` | TN3-U09, TN3-U10 | DP-16-L1 (26/11/2026, Long) |
| `TEST/presentation/settings/ReminderSettingsViewModelTest.java` | mới | Test của `ReminderSettingsViewModel` | TN3-U11, TN3-U12, TN3-U13 | DP-18-L2 (28/11/2026, Long) |
| `TEST/presentation/settings/FakeReminderScheduler.java` | mới | Bản giả dùng trong test của cùng tính năng | dùng chung cho nhiều test | DP-18-L2 (28/11/2026, Long) |
| `TEST/presentation/settings/FakeNotificationPermission.java` | mới | Bản giả dùng trong test của cùng tính năng | dùng chung cho nhiều test | DP-18-L2 (28/11/2026, Long) |
| `TEST/core/error/ErrorMapperTest.java` | sửa | Test của `ErrorMapper` | TN1-U01, TN1-U02 | DP-2-V2 (12/11/2026, Vương) |
| `TEST/domain/validation/FormValidatorTest.java` | sửa | Test của `FormValidator` | TN1-U03, TN1-U04, TN1-U05, TN1-U06, TN1-U07 | DP-2-V3 (12/11/2026, Vương) |
| `TEST/presentation/auth/ForgotPasswordViewModelTest.java` | mới | Test của `ForgotPasswordViewModel` | TN1-U08, TN1-U09, TN1-U10, TN1-U11, TN1-U12 | DP-4-V1 (14/11/2026, Vương) |
| `TEST/presentation/auth/FakeAuthManagerForRecovery.java` | mới | Bản giả dùng trong test của cùng tính năng | dùng chung cho nhiều test | DP-4-V1 (14/11/2026, Vương) |
| `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | mới | Test của `DetectRecurringCandidatesUseCase` | TN6-U01, TN6-U02, TN6-U03, TN6-U04, TN6-U05, TN6-U06, TN6-U07, TN6-U08, TN6-U09, TN6-U10, TN6-U11, TN6-U12 | DP-6-V2 (16/11/2026, Vương) |
| `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java` | sửa | Test của `DetectRecurringCandidatesUseCase` | TN6-U13, TN6-U14, TN6-U15, TN6-U16, TN6-U17, TN6-U18, TN6-U19, TN6-U20, TN6-U21 | DP-7-V1 (17/11/2026, Vương) |
| `TEST/presentation/transaction/AddEditTransactionViewModelTest.java` | sửa | Test của `AddEditTransactionViewModel` | TNX-U04, TNX-U05, TNX-U06, TNX-U07, TNX-U08 | DP-7-V2 (17/11/2026, Vương) |
| `ANDROIDTEST/data/recurring/RecurringSuggestionPreferencesInstrumentedTest.java` | mới | Test của `RecurringSuggestionPreferences` | TN6-I01 | DP-8-V1 (18/11/2026, Vương) |
| `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java` | mới | Test của `RecurringPrefillDateCalculator` | TN6-U22, TN6-U23, TN6-U24, TN6-U25, TN6-U26 | DP-9-V1 (19/11/2026, Vương) |
| `TEST/presentation/transaction/RecurringSuggestionViewModelTest.java` | mới | Test của `RecurringSuggestionViewModel` | TN6-U27, TN6-U28, TN6-U29 | DP-9-V2 (19/11/2026, Vương) |
| `TEST/presentation/auth/ChangePasswordViewModelTest.java` | mới | Test của `ChangePasswordViewModel` | TN1-U13, TN1-U14, TN1-U15 | DP-10-V1 (20/11/2026, Vương) |
| `TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java` | mới | Test của `CompareMonthlyExpenseUseCase` | TN4-U01, TN4-U02, TN4-U03, TN4-U04 | DP-11-V1 (21/11/2026, Vương) |
| `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java` | mới | Test của `ProjectBudgetExhaustionUseCase` | TN4-U05, TN4-U06, TN4-U07, TN4-U08, TN4-U09 | DP-12-V1 (22/11/2026, Vương) |
| `TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java` | mới | Test của `SuggestBudgetLimitUseCase` | TN4-U10, TN4-U11, TN4-U12, TN4-U13 | DP-13-V1 (23/11/2026, Vương) |
| `TEST/presentation/analytics/MonthComparisonViewModelTest.java` | mới | Test của `MonthComparisonViewModel` | TN4-U14 | DP-17-V1 (27/11/2026, Vương) |
| `TEST/presentation/budget/BudgetProjectionViewModelTest.java` | mới | Test của `BudgetProjectionViewModel` | TN4-U15 | DP-18-V1 (28/11/2026, Vương) |
| `TEST/presentation/budget/BudgetLimitSuggestionViewModelTest.java` | mới | Test của `BudgetLimitSuggestionViewModel` | TN4-U16 | DP-19-V1 (29/11/2026, Vương) |
