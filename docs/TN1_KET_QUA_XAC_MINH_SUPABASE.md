# Kết quả xác minh Supabase Auth cho quên và đổi mật khẩu — Ngày DP-1

**Người thực hiện:** Nguyễn Đại Vương
**Thiết bị:** Máy tính Windows (PowerShell, curl.exe)

## 1. CXM-01 — Mẫu email 'Reset password' dùng `{{ .Token }}`

- Nội dung mẫu cần đặt: tiêu đề trong thân thư "Đặt lại mật khẩu Plix" và dòng "Mã xác nhận (6 chữ số): {{ .Token }}", không còn `{{ .ConfirmationURL }}` (không áp dụng được, xem kết luận).
- Email nhận được: có, sau khoảng 1 phút, hiển thị liên kết.
- Kết luận: Không làm được: SMTP mặc định của Supabase không cho sửa mẫu email.
- Thông báo trên Dashboard (chép ngắn) và ngày xem: "Set up custom SMTP to edit templates. Emails will be sent using the default templates. Set up custom SMTP to edit their subject and body." (xem ngày 18/12/2026)
- Phương án quay về theo R4: liên kết kèm deep link, ngoài 120 giờ.

## 2. CXM-02 — Thân yêu cầu, phản hồi và mã HTTP

| Điểm cuối | Thân yêu cầu | Header | HTTP khi thành công | Tên trường JSON của phản hồi thành công |
|---|---|---|---|---|
| `POST auth/v1/recover` | `{"email": "<email>"}` | `apikey` | 200 | thân rỗng |
| `POST auth/v1/verify` | `{"type": "recovery", "email": "<email>", "token": "<mã 6 chữ số>"}` | `apikey` | không xác minh được | không xác minh được |
| `PUT auth/v1/user` | `{"password": "<mật khẩu mới>"}` | `apikey`, `Authorization: Bearer <token đã ẩn>` | [CẦN ĐIỀN] | [CẦN ĐIỀN] |

- `verify`: không xác minh được vì CXM-01 không làm được, email chỉ có liên kết nên không có mã 6 chữ số thật để gọi `verify` thành công.
- Kết luận: `recover` khớp kế hoạch; `verify` và `PUT` chưa có phản hồi thành công thật để đối chiếu với kế hoạch.

## 3. CXM-03 — Mã HTTP và `error_code` thực tế

| Trường hợp | Điểm cuối | HTTP | `error_code` | Tên trường thông điệp lỗi |
|---|---|---|---|---|
| Mã sai | `POST auth/v1/verify` | 403 | `otp_expired` | `msg` |
| Mã hết hạn | `POST auth/v1/verify` | không xác minh được | không xác minh được | không xác minh được |
| Mật khẩu trùng mật khẩu hiện tại | `PUT auth/v1/user` | 422 | `same_password` | `msg` |
| Mật khẩu yếu | `PUT auth/v1/user` | 422 | `weak_password` | `msg` |
| Email chưa đăng ký | `POST auth/v1/recover` | 200 | không có | không có |
| Gọi lại trong 60 giây | `POST auth/v1/recover` | 403 | `otp_expired` | `msg` |

- Mã sai: thử ngày 16/11/2026 với mã `000000`; phản hồi `{"code":403,"error_code":"otp_expired","msg":"Token has expired or is invalid"}`.
- Mã hết hạn: không xác minh được vì cần một mã thật đã hết hạn, mà CXM-01 không làm được nên không có mã thật.

## 4. CXM-04 — Thời hạn mã thực tế (không xác minh được)

- Thời hạn cấu hình trên Dashboard: 3600 giây.
- Đã chờ ... phút kể từ lúc gửi: không xác minh được vì không có mã 6 chữ số thật (CXM-01 không làm được).
- Kết luận: không xác minh được thời hạn thực tế của mã.

## 5. CXM-05 — Độ dài mật khẩu tối thiểu

- Độ dài ngắn nhất được chấp nhận: 6 ký tự.
- Kết quả mật khẩu quá ngắn: HTTP 422, `error_code` weak_password.
- So với hint "Tối thiểu 8 ký tự" ở màn Đăng ký: không khớp.

## 6. CXM-06 — Cấu hình Auth hiện tại

| Mục | Giá trị |
|---|---|
| Confirm email | Tắt |
| Nhà cung cấp SMTP | SMTP mặc định của Supabase |
| Hạn mức email mỗi giờ | 2 |
| Người nhận email với SMTP mặc định | [CẦN ĐIỀN: chỉ thành viên organization hoặc khác; ghi `email_address_not_authorized` nếu đã gặp khi dùng địa chỉ ngoài] |

## 7. Bảng mã lỗi cần ánh xạ cho DP-2-V2

| Tình huống | HTTP thực tế | `error_code` thực tế | Dự kiến trong thiết kế | Khớp |
|---|---|---|---|---|
| Mã sai | 403 | `otp_expired` | 403 `otp_expired` | Có |
| Mã hết hạn | không xác minh được | không xác minh được | 403 `otp_expired` | không xác minh được |
| Mật khẩu yếu | 422 | `weak_password` | 422 `weak_password` | Có |
| Mật khẩu mới trùng mật khẩu hiện tại | 422 | `same_password` | 422 `same_password` | Có |
| Giới hạn gửi email | 429 | `over_email_send_rate_limit` | 429 | Có |

Tên trường thông điệp lỗi của Supabase: `msg`. `ErrorResponseDto` hiện đọc `error_code` và `message`, nên `extractServerMessage` không đọc được câu thông báo của Supabase Auth (tên trường khác nhau).

## 8. Kiểm thử thủ công TN-1 (TN1-M01 đến TN1-M08) — Ngày DP-16

- Ngày chạy: 26/11/2026
- Người thực hiện: Nguyễn Đại Vương
- Thiết bị: Pixel, Android 14
- Bản ứng dụng: build debug, nhánh dp/vuong
- Tài khoản thử: tài khoản Supabase thử của nhóm (không ghi mật khẩu, mã xác nhận hay token vào tài liệu)

| Mã test | Kết quả | Ghi chú |
|---|---|---|
| TN1-M01 | Không đạt | Email chỉ chứa liên kết, không có mã 6 chữ số (khớp CXM-01). Các phần khác đạt: app sang bước 2, nút gửi lại bị khoá 60 giây. Thời gian nhận email: 10 giây. |
| TN1-M02 | Đạt | App sang bước 2 giống M01 (không lộ email nào đã đăng ký); hộp thư địa chỉ chưa đăng ký không có thư. |
| TN1-M03 | Không đạt | Không có mã 6 chữ số thật để nhập (CXM-01). |
| TN1-M04 | Không đạt | Phần 1 (mã sai) đạt: hiện "Mã xác nhận không đúng hoặc đã hết hạn", mật khẩu không đổi. Phần 2 (mã cũ sau khi gửi lại) không chạy được vì không có mã 6 chữ số thật (CXM-01). |
| TN1-M05 | Đạt | Xoay màn hình và process death ở bước 2: giữ bước, email đã nhập và thời điểm gửi lại; không văng app. |
| TN1-M06 | Đạt | Gửi mã, Đặt lại, Đổi mật khẩu khi mất mạng đều hiện "Không có kết nối mạng"; các ô nhập giữ nguyên. |
| TN1-M07 | Đạt | Sai mật khẩu hiện tại hiện "Email hoặc mật khẩu không đúng"; đúng thì hiện Snackbar "Đã đổi mật khẩu", vẫn đăng nhập; kéo để làm mới đồng bộ được. |
| TN1-M08 | Đạt | Dùng Select-String với các mẫu password, token, otp, 123456; không có dòng nào chứa mật khẩu, mã hay access token thật. |

### Lỗi ghi nhận cho khối dự phòng

- TN1-M01, TN1-M03, TN1-M04 (phần 2): email đặt lại mật khẩu chỉ chứa liên kết, không có mã 6 chữ số (khớp CXM-01, rủi ro R4 trong DP_01). Không sửa trong DP-16.

## 9. Kiểm thử thủ công TN-4 (TN4-M01 đến TN4-M04) — Ngày DP-20

- Ngày chạy: 5/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Thiết bị: Pixel 5, Android 14
- Bản ứng dụng: build debug, nhánh dp/vuong
- Tài khoản thử: hai tài khoản Supabase thử A và B, đều chưa có dữ liệu trước khi thử 
- Cách làm: nạp bộ T4-1 bằng tay trên A (cùng 4 giao dịch ngoài hai cửa sổ so sánh để dựng dữ liệu TN4-U10 và TN4-U05), đặt ngày máy 08/11/2026 cho TN4-M01 và 10/11/2026 cho TN4-M02, TN4-M03, TN4-M04; TN4-M04 mô phỏng hết phiên bằng xoá tệp lưu token qua adb để dữ liệu của A còn trong Room.

| Mã test | Kết quả | Ghi chú |
|---|---|---|
| TN4-M01 | Đạt | Dòng khoảng ngày "Từ 01 đến 08/11 so với 01 đến 08/10"; tổng "+50.000đ (+9%)"; hàng Ăn uống "+100.000đ (+25%)", hàng Di chuyển "-50.000đ (-33%)"; có dòng "Thống kê từ dữ liệu của bạn, không phải AI"; offline vẫn hiện đúng số liệu |
| TN4-M02 | Đạt | Hiện hai dòng "Dự kiến chạm hạn mức vào ngày 15/11" và "Ước tính theo thống kê, không phải AI"; đã chi hiển thị 2.000.000đ |
| TN4-M03 | Đạt | Dòng gợi ý "Trung bình 3 tháng gần nhất: 4.000.000đ (thống kê, không phải AI)" cùng chip "Dùng số này"; bấm chip thì ô hạn mức điền 4.000.000; thoát form không bấm Lưu thì chưa có ngân sách nào |
| TN4-M04 | Không đạt | Sau khi xoá tệp token, app ra màn Đăng nhập. Với tài khoản B: thẻ so sánh và gợi ý hạn mức chỉ tính dữ liệu của B (đạt). Không đạt ở danh sách ngân sách: khi đăng nhập B, danh sách vẫn hiện ngân sách của tài khoản A. Bước 7 (ngân sách 300.000 của B và dòng "Dự kiến chạm hạn mức vào ngày 25/11") chưa xác nhận được ở lần chạy này; chạy lại ở mục 11.

### Lỗi ghi nhận cho khối dự phòng (DP-20-V1)

- TN4-M04 (bước 7): đăng nhập tài khoản B trên máy còn dữ liệu của A thì tab Ngân sách vẫn hiện ngân sách của A (kỳ tháng 11/2026), lẽ ra danh sách chỉ có ngân sách của B. Chỗ cần xem: truy vấn `getActiveByPeriod(period)` trong `BudgetDao`, hiện chỉ lọc theo kỳ, không lọc theo `user_id`. Ngày sửa: DP-23-V2, sửa xong chạy lại TN4-M04.


## 10. Kiểm thử thủ công TN-6 (TN6-M01 đến TN6-M05) — Ngày DP-22

- Ngày chạy: 6/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Thiết bị: Pixel, Android 14
- Bản ứng dụng: build debug, nhánh dp/vuong
- Tài khoản thử: hai tài khoản Supabase thử A và B (không ghi mật khẩu, mã xác nhận hay token vào tài liệu)
- Cách làm: nạp bộ BD1 (Netflix 260.000, danh mục Giải trí, ngày 5 của tháng 08, 09, 10/2026) bằng tay trên A và B với ngày máy 08/11/2026 cho TN6-M05, TN6-M02, TN6-M01; ngày máy 10/12/2026 cho TN6-M03 và TN6-M04; các bước cần mạng (đăng nhập, nạp dữ liệu và chờ đồng bộ) làm ở ngày thật vì chứng chỉ HTTPS của máy chủ chỉ có hiệu lực từ 20/11/2026; TN6-M04 dùng thêm bộ Internet 220.000 (danh mục Hoá đơn (điện/nước/internet), ngày 5 của tháng 09, 10, 11/2026) vì ở ngày máy 10/12/2026 bộ BD1 không còn tháng neo hợp lệ, và nhóm Netflix đã có mẫu từ TN6-M01; thứ tự chạy M05, M02, M01, M03, M04.

| Mã test | Kết quả | Ghi chú |
|---|---|---|
| TN6-M01 | Đạt | Thẻ "Tạo giao dịch định kỳ?" hiện; bấm Tạo, form điền sẵn loại Chi tiêu, số tiền 260.000, danh mục Giải trí, ghi chú Netflix, công tắc định kỳ bật, dòng "Lặp lại vào ngày 5 hằng tháng", ngày giao dịch 05/12/2026; sau khi Lưu thẻ biến mất và mẫu có trong danh sách |
| TN6-M02 | Đạt | Sau Bỏ qua thẻ ẩn ngay và không hiện lại sau khi mở lại app; tài khoản B với cùng dữ liệu vẫn thấy thẻ; sau khi đăng xuất A rồi đăng nhập lại, A thấy lại thẻ |
| TN6-M03 | Ghi nhận hành vi | Số giao dịch Netflix trong tháng 12/2026: trước khi chờ: 1, sau khi Worker chạy 2; ngày của 2 giao dịch: 5/12/2026; đã chờ khoảng 20 phút. Số lượng 2 khớp DP_01 mục 8 dòng M7 (Worker sinh thêm một bản trong chính tháng của mẫu). Không sửa Worker |
| TN6-M04 | Đạt | Ngày máy 10/12/2026, form điền ngày giao dịch 10/12/2026 và dòng "Lặp lại vào ngày 5 hằng tháng"; Lưu được, không báo ngày quá xa |
| TN6-M05 | Đạt | Bật máy bay, thẻ gợi ý vẫn hiện với nội dung "Netflix: 3 tháng liên tiếp, khoảng 260.000đ vào ngày 5" |

## 11. Rà soát lỗi và chạy lại — Ngày DP-23

- Ngày: 7/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Phạm vi: lỗi đã ghi ở mục 8 (TN1-M), mục 9 (TN4-M) và mục 10 (TN6-M)

| Tính năng | Lỗi đã ghi | Xử lý ở DP-23-V2 |
|---|---|---|
| TN-1 | TN1-M01, TN1-M03, TN1-M04 (phần 2): email đặt lại mật khẩu chỉ có liên kết, không có mã 6 chữ số (CXM-01) | Không sửa: phương án thay thế (liên kết kèm deep link) nằm ngoài 120 giờ của kế hoạch (DP_01 mục 11, rủi ro R4). Chuyển cho Long ghi vào mục tồn đọng của `docs/BAO_CAO_KIEM_THU.md` ở DP-26-L2 |
| TN-4 | TN4-M04: tab Ngân sách của tài khoản B vẫn hiện ngân sách của tài khoản A; khi đọc mã ở DP-23-V2 còn thấy số "đã chi" của ngân sách cộng cả giao dịch của tài khoản khác | Đã sửa 2 chỗ: (1) `BudgetDao.getActiveByPeriod(userId, period)` lọc thêm theo `user_id`, `BudgetRepositoryImpl` truyền `AuthManager.getCurrentUserId()`; (2) `CalculateBudgetProgressUseCase.execute` chỉ cộng giao dịch có cùng `userId` với ngân sách. Thêm test `budget_activeByPeriod_returnsOnlyBudgetsOfGivenUser` (`AppDatabaseTest`) và `execute_ignoresTransactionsOfOtherUsers` (`CalculateBudgetProgressUseCaseTest`) |
| TN-6 | Không có lỗi. TN6-M03 là ghi nhận hành vi theo Q5 phương án A (DP_01 mục 7) | Không sửa `RecurringTransactionWorker` |

### Chạy lại TN4-M04 sau khi sửa

- Ngày chạy: 7/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Thiết bị: Pixel 5 Android 14
- Bản ứng dụng: build debug, nhánh dp/vuong
- Cách làm: giống mục 9; điểm khác (nếu có): không có

| Nội dung kiểm tra | Kết quả | Ghi chú |
|---|---|---|
| Tab Ngân sách khi đăng nhập B | Đạt |  |
| Thẻ so sánh chi tiêu và gợi ý hạn mức của B | Đạt |  |
| Ngân sách 300.000 của B và dòng "Dự kiến chạm hạn mức vào ngày 25/11" | Đạt |  |

Kết luận TN4-M04 sau khi sửa: Đạt.


## 12. Chạy thử TN-1, TN-4, TN-6 trên bản release R8 (TNX-R04) — Ngày DP-25

- Ngày chạy: 9/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Thiết bị: Pixel 5, Android 14
- Bản ứng dụng: build release (R8), nhánh dp/vuong, commit; ký bằng khoá debug tạm để chạy thử
- `gradlew.bat assembleRelease`: BUILD SUCCESSFUL
- Cách làm: TN1-M03 ở ngày thật; TN4-M01 rồi TN6-M01 trên một tài khoản thử mới với ngày máy 08/11/2026 (không ghi mật khẩu, mã xác nhận hay token vào tài liệu)

| Mã test | Kết quả | Ghi chú |
|---|---|---|
| TN1-M03 | Không đạt | email chỉ có liên kết |
| TN4-M01 | Đạt |  |
| TN6-M01 | Đạt |  |

- Log crash (`adb logcat -b crash`): không có crash của com.longvuong.plix
- - Kết luận: Không thấy lỗi do R8 ở 3 ca. TN4-M01 và TN6-M01 đạt. TN1-M03 không đạt trọn ca vì email đặt lại mật khẩu chỉ có liên kết, không có mã 6 chữ số (CXM-01); đây không phải lỗi R8, trên bản release app vẫn gửi được yêu cầu và đọc đúng mã lỗi của Supabase.


## 13. Chạy lại luồng chính TN-1, TN-4, TN-6 trên bản release — Ngày DP-27

- Ngày chạy: 11/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Thiết bị: Pixel 5, Android 14
- Bản ứng dụng: build release (R8), nhánh dp/vuong, commit 044a227; ký bằng khoá debug tạm để chạy thử
- Tài khoản thử: ba tài khoản Supabase thử mới A, B, T (không ghi mật khẩu, mã xác nhận hay token vào tài liệu)
- Cách làm: TN1-M03, TN1-M07, nạp dữ liệu, đăng nhập và đăng xuất ở ngày thật; TN-4 và TN-6 kiểm ở ngày máy 08/11/2026. A và B nạp bộ BD1; T nạp bộ T4-1 cùng 3 giao dịch Mua sắm (15/08, 15/09, 25/10) cho TN4-M03.

| Mã test | Kết quả | Ghi chú |
|---|---|---|
| TN1-M03 | Không đạt | Email chỉ có liên kết, không có mã 6 chữ số (CXM-01, R4); nhập mã sai báo "Mã xác nhận không đúng hoặc đã hết hạn", không crash |
| TN1-M07 | Đạt | Sai mật khẩu hiện tại báo "Email hoặc mật khẩu không đúng"; đúng thì báo "Đã đổi mật khẩu", vẫn đăng nhập, kéo để làm mới báo "Đã đồng bộ" |
| TN4-M01 | Đạt | "Từ 01 đến 08/11 so với 01 đến 08/10"; tổng +50.000đ (+9%); Ăn uống +100.000đ (+25%); Di chuyển -50.000đ (-33%); đúng cả khi offline và online |
| TN4-M03 | Đạt | "Trung bình 3 tháng gần nhất: 4.000.000đ"; chip "Dùng số này" điền ô hạn mức; không bấm Lưu thì chưa có ngân sách |
| TN6-M01 | Đạt | Form điền sẵn Chi tiêu, 260.000, Giải trí, Netflix, ngày 05/12/2026, định kỳ ngày 5; chỉ sau khi Lưu thẻ mới biến mất |
| TN6-M02 | Đạt | A bỏ qua thì không hiện lại sau khi mở lại app; B vẫn thấy; A đăng xuất rồi đăng nhập lại thấy lại thẻ |

- Đăng xuất B rồi đăng nhập T: không còn thẻ hay dữ liệu gợi ý của B
- Log crash (`adb logcat -b crash`): Không crash trong 6 ca kiểm thử (có 1 log lỗi hệ thống lúc 15:58:06 từ broadcast RescheduleReceiver dùng UID cũ sau khi gỡ và cài lại APK, không thuộc mã nguồn ứng dụng)
- Kết luận: 5/6 ca đạt, không crash. TN1-M03 không đạt do cấu hình email của Supabase (CXM-01), không phải lỗi mã hay R8.

## 14. Diễn tập demo toàn bộ kịch bản (TNX-R06) — Ngày DP-28

- Ngày chạy: 12/12/2026
- Người thực hiện: Nguyễn Đại Vương (chạy một mình)
- Thiết bị: Pixel 5, Android 14
- Bản ứng dụng: build release (R8) từ `dev`, commit 7c51aad (mã `android`, `backend` giống 044a227, hết DP-26); ký bằng khoá debug tạm
- Kịch bản: `docs/KICH_BAN_DEMO.md`
- Chuẩn bị C1 đến C10: C1–C6, C8–C10 đạt; C7 không đạt trên emulator Pixel 5 (`google_apis`) vì Google Play Services chưa tải được mô hình OCR ML Kit lần đầu, báo "Đã xảy ra lỗi không xác định, vui lòng thử lại" (giới hạn số 13 trong README; Long đã kiểm tra lại cùng bản release trên máy ảo có Google Play Services chạy bình thường)

| Bước | Nội dung | Thời gian (giây) | Kết quả | Ghi chú |
|---|---|---|---|---|
| B1 | Trang chủ | 2 | Đạt | Thấy Thu nhập 15.663.000đ, Chi tiêu 8.776.000đ, Còn lại NS tổng —, Giao dịch gần đây |
| B2 | Tìm kiếm giao dịch | 6 | Đạt | Gõ "cà phê", danh sách lọc còn giao dịch 18/11/2026 Ăn uống -30.000đ |
| B3 | Gợi ý danh mục | 15 | Đạt | 45.000đ "trà sữa", hiện gợi ý Ăn uống (63%), bấm Dùng gợi ý và lưu, không cảnh báo |
| B4 | Chi tiêu thấp bất thường | 35 | Đạt | Banner "Chi tiêu thấp bất thường" (trung bình 85.312đ, giao dịch này 5.000đ. Chỉ để bạn lưu ý, không phải lỗi.) |
| B5 | Chi tiêu cao bất thường | 41 | Đạt | Banner "Chi tiêu cao bất thường" (trung bình 80.588đ, giao dịch này 2.500.000đ) |
| B6 | Nhập nhanh (AI) | 18 | Đạt | "Phở 50k, grab 35k" nhận diện 2 dòng: Ăn uống 100% -50.000đ và Di chuyển 75% -35.000đ, đã lưu |
| B6a | Quét hoá đơn (TN-2) | 24 | Không đạt | Dùng Chọn từ thư viện với `hd1.png`; trên emulator báo "Đã xảy ra lỗi không xác định, vui lòng thử lại" và hiện nút Nhập tay (bấm Back, không lưu) |
| B7 | Thống kê và dự báo | 8 | Đạt | Đủ Chi tiêu theo danh mục, Thu vs Chi (tháng), Xu hướng thu chi theo tháng, Dự báo NET cuối tháng (-1.252.763đ) |
| B8 | Quản lý danh mục | 9 | Đạt | Thấy 12 danh mục hệ thống và 2 danh mục của bạn (Quà tặng, Thú cưng) |
| B8a | Thêm danh mục | 12 | Đạt | Báo "Đã lưu danh mục", danh mục mới xuất hiện trong danh sách |
| B8b | Sửa danh mục | 17 | Đạt | Đổi tên Quà tặng thành Quà biếu |
| B8c | Xoá danh mục | 18 | Đạt | Xoá Thú cưng; giao dịch cũ hiển thị "Danh mục không xác định" |
| B9 | Thêm ngân sách | 8 | Đạt | Ngân sách tổng 5.000.000đ kèm thanh tiến độ (229%, đã vượt ngưỡng cảnh báo) |
| B9a | Thêm mục tiêu | 10 | Đạt | Mua laptop mới 20.000.000đ, hạn 12/12/2027, tự tính 1.666.667đ/tháng |
| B10 | Lưu giao dịch khi offline | 37 | Đạt | Bật chế độ máy bay, Nhập nhanh (AI) ẩn, lưu 40.000đ "cơm trưa" thành công |
| B10a | Có mạng lại | 20 | Đạt | Tắt chế độ máy bay, Nhập nhanh (AI) hiện lại |
| B10b | Kéo để làm mới (TN-5) | 7 | Đạt | Kéo xuống làm mới trên Trang chủ hoàn tất đồng bộ |
| B10c | Đồng bộ lần cuối (TN-5) | 4 | Đạt | Trạng thái đồng bộ không có lỗi, Đồng bộ lần cuối: 12:14 12/12/2026 |
| B11 | Cải thiện gợi ý AI | 11 | Đạt | Báo "Đã cập nhật mô hình gợi ý AI" |
| B11a | Bật nhắc ghi chép (TN-3) | 10 | Đạt | Bật Nhắc ghi chép hằng ngày, đặt 12:18, hiển thị đúng giờ và ghi chú trễ |
| B12 | Xuất CSV | 18 | Đạt | Hiện bảng chia sẻ `plix-giao-dich-2026-12-12.csv`; bấm lại báo đợi 51 giây |
| B13 | Giới thiệu | 4 | Đạt | Thấy thông tin Plix phiên bản 1.0, nhóm thực hiện và giảng viên hướng dẫn |
| B13a | Nhận thông báo (TN-3) | 113 | Đạt | Thông báo "Nhắc ghi chép: Hôm nay bạn đã ghi chi tiêu chưa?" xuất hiện lúc 12:18:04, chạm mở lại Plix |
| B14 | Đăng xuất | 13 | Đạt | Về màn hình Đăng nhập |
| B14a | Quên mật khẩu, gửi mã (TN-1) | 15 | Đạt | Sang bước 2: "Đã gửi mã tới ... Nhập mã và mật khẩu mới", đếm ngược 57 giây |
| B14b | Nhập mã sai (TN-1) | 22 | Đạt | Nhập mã 000000 báo "Mã xác nhận không đúng hoặc đã hết hạn" (giới hạn CXM-01), quay lại đăng nhập |
| B15 | Đăng nhập tài khoản thử dữ liệu | 13 | Đạt | Trang chủ có dữ liệu (-600.000đ) và thẻ Tạo giao dịch định kỳ |
| B16 | So sánh với tháng trước (TN-4) | 4 | Đạt | Từ 01 đến 12/12 so với 01 đến 12/11; tổng -210.000đ (-26%); Giải trí -100%, Ăn uống +25%, Di chuyển -33% |
| B17 | Gợi ý hạn mức (TN-4) | 12 | Đạt | Trung bình 3 tháng gần nhất: 443.000đ (thống kê, không phải AI), bấm Dùng số này điền 443.000 |
| B18 | Dự báo chạm hạn mức (TN-4) | 7 | Đạt | Hạn mức 900.000đ: Đã chi 600.000đ, Dự kiến chạm hạn mức vào ngày 18/12 |
| B19 | Gợi ý giao dịch định kỳ (TN-6) | 15 | Đạt | Thẻ Netflix 260.000đ ngày 5; form điền sẵn Chi tiêu, 260.000, Giải trí, Netflix, lặp lại ngày 5 hằng tháng; Back thẻ vẫn còn |
| B20 | Đăng nhập lại tài khoản demo | 25 | Đạt | Trang chủ hiện lại dữ liệu của tài khoản demo |

- Tổng thời gian B1 đến B20: 9 phút 33 giây
- Log crash (`adb logcat -b crash`): Không có crash nào của `com.longvuong.plix` (chỉ có log `libgoldfish-ril` của hệ thống emulator lúc 12:14:19 khi bật/tắt chế độ máy bay)

### Lỗi và chỗ vấp (DP-28-V1)

| # | Bước | Mô tả | Loại | Tính năng, người phụ trách |
|---|---|---|---|---|
| 1 | C7, B6a | Quét hoá đơn bằng Chọn từ thư viện với ảnh `hd1.png` trên emulator Pixel 5 (`google_apis`) báo "Đã xảy ra lỗi không xác định, vui lòng thử lại" và hiện nút Nhập tay do chưa tải được mô hình OCR qua Google Play Services (giới hạn số 13 trong README; Long đã kiểm tra lại trên máy ảo có Google Play Services nhận diện bình thường `135.000`, `08/11/2026`, `HIGHLANDS COFFEE`) | Chỗ vấp | TN-2, Long (hạn chế emulator) |
| 2 | B9a | Kịch bản ghi nhập "Số tiền đã tiết kiệm hiện tại 5000000" nhưng form Thêm mục tiêu hiện tại chỉ có Tên mục tiêu, Số tiền mục tiêu và Hạn hoàn thành | Chỗ vấp | TN-4 / Kịch bản |

- Kết luận TNX-R06: Đạt (31/32 bước đạt trên emulator Pixel 5; B6a/TN-2 đã được Long xác nhận chạy bình thường trên cùng bản release ở máy ảo có Google Play Services); số lỗi chặn: 0

## 15. Kiểm tra lại email khôi phục mật khẩu (TK02, báo cáo kiểm thử 16/12/2026)

- Ngày kiểm tra: 18/12/2026
- Người thực hiện: Nguyễn Đại Vương
- Mẫu "Reset password" trên Dashboard: không sửa được; thông báo hiển thị: "Set up custom SMTP to edit templates. Emails will be sent using the default templates. Set up custom SMTP to edit their subject and body."
- Nhà cung cấp SMTP: mặc định (Supabase built-in)
- Gửi thử một lần từ app (Quên mật khẩu → Gửi mã) tới tài khoản thử: email chỉ có liên kết, nhận sau khoảng 5–10 giây
- Kết luận: khớp CXM-01 và README giới hạn 15; không đổi mã hay cấu hình (chờ Long xử lý phần hiển thị/lời trên màn Quên mật khẩu ở phía FE)
