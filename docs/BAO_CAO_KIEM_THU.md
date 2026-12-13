# Báo cáo kiểm thử — Ngày 55

**Người thực hiện:** Nguyễn Phi Long
**Ngày chạy:** 02/11/2026
**Nhánh / commit đã kiểm thử:** `sprint7-long` / `ee8d8b1`
**Thiết bị Android:** Emulator Pixel 5 (AVD), Android 11
**Nguồn đối chiếu:** Master Plan Mục 19 (Testing Strategy) và các biên bản kiểm thử đã có trong repo (đường dẫn ghi ở từng mục).

Danh sách từng test case: `docs/PHU_LUC_DANH_SACH_TEST.md`. Quy ước kết quả: ĐẠT / KHÔNG ĐẠT.

## 1. Phạm vi và cách kiểm thử

| Loại kiểm thử | Công cụ / cách chạy | Mục Master Plan |
|---|---|---|
| Unit test Android | JUnit 4 trên JVM; `gradlew.bat testDebugUnitTest --rerun` (trong `android`) | 19.1 |
| Test instrumented Android | Room thật, WorkManager, kho token mã hoá trên emulator; `gradlew.bat connectedDebugAndroidTest` (trong `android`) | 19.2, 19.8 |
| Test backend | `pytest` với dữ liệu giả lập, không kết nối Postgres hay Render thật; `python -m pytest -q` (trong `backend`) | 19.1, 19.2, 19.3, 19.5, 19.6 |
| Script đồng bộ trên Postgres thật | `backend/scripts/simulate_two_devices.py`, `sync_functional_check.py`, `sync_edge_check.py`, chạy trên local và Render | 19.5 |
| Kiểm thử thủ công trên emulator | Các buổi demo và kiểm thử luồng chính (Mục 6, Mục 7) | 19.4, 19.7 |
| Benchmark hiệu năng | Room: `TransactionListPerformanceTest`; Backend: `backend/scripts/benchmark_render_latency.py` | 19.8 |

Không có load test và stress test (ngoài phạm vi đồ án theo Master Plan Mục 19.8).

## 2. Kết quả chạy toàn bộ bộ test tự động

Lần chạy hồi quy DP-26: ngày 06/12/2026, nhánh `dp/long` (đồng bộ `origin/dev`), commit `dbfd0c4`, thiết bị Android: Pixel 4 (AVD `emulator-5554`), Android 10. Lần chạy Ngày 55 (02/11/2026, commit `ee8d8b1`) nằm ở bảng diễn biến bên dưới.

| Hạng mục | Lệnh | Số test | Số lỗi | Kết quả |
|---|---|---|---|---|
| Unit test Android | `gradlew.bat testDebugUnitTest --rerun` (trong `android`) | 529 | 0 | ĐẠT |
| Test instrumented Android | `gradlew.bat connectedDebugAndroidTest` (trong `android`) | 35 | 0 | ĐẠT |
| Backend | `python -m pytest -q` (trong `backend`) | 393 | 0 | ĐẠT |

Tổng cộng 957 test tự động.

Số test chạy ra khớp số test đếm được trong mã nguồn: 529 hàm `@Test` (unit), 35 hàm `@Test` (instrumented), 393 test pytest thu thập được (backend có 261 hàm `test_`, một số hàm được chạy nhiều lần với các tham số khác nhau).

Chênh lệch so với kỳ vọng ở `docs/DP_03_KE_HOACH_KIEM_THU.md` mục 7.3 (523 unit, 35 instrumented, 379 backend, tổng 937): unit nhiều hơn 6 và backend nhiều hơn 14. Nguyên nhân: mốc "hiện có" 409 và 379 của DP_03 lấy từ báo cáo Ngày 55, chưa gồm chức năng Xuất CSV thêm ở Ngày 57 (+5 unit `ExportViewModelTest`; +14 backend gồm `test_export` 9, `test_security_jwt_all_endpoints` 74 lên 78, `test_security_user_isolation` 27 lên 28, theo `docs/NGAY58_KET_QUA_KIEM_TRA_CUOI.md` mục 2); ngoài ra 1 unit do `TN1-U15` được viết thành 2 hàm (a) và (b) trong `ChangePasswordViewModelTest`. Cả hai nguyên nhân đều không phải lỗi và không có test thiếu, nên không có gì cần sửa; số thực tế được giữ nguyên, không sửa cho khớp kỳ vọng.

Ghi chú về 2 lỗi instrumented ở lần chạy Ngày 55 (02/11/2026): đó là `transactionList_5000Rows_sortedListUnder100ms` (trung vị 156.2 ms) và `transactionList_filterByCategoryAndDateRange_under100ms` (trung vị 161.7 ms), cùng vượt mục tiêu dưới 100 ms ở lần chạy full. Không có test nào khác lỗi. Sau đó chạy riêng lớp `TransactionListPerformanceTest` khi máy yên thì cả 3 phép đo đều đạt (xem Mục 4). Không sửa mã và không đổi ngưỡng.

Lần chạy DP-26 (06/12/2026): cả 35 test instrumented đạt, gồm 3 test hiệu năng Room.

Diễn biến kết quả hồi quy qua các mốc:

| Mốc | Unit test Android | Test instrumented | Backend | Nguồn |
|---|---|---|---|---|
| Ngày 51 (20/10/2026) | 288 test, 0 lỗi | 25 test, 0 lỗi ở lần chạy lại (lần đầu 1 lỗi hiệu năng) | 379 test, 0 lỗi | `backend/docs/ngay51-ket-qua-regression-va-ban-release.md` |
| Ngày UI-7 (31/10/2026) | 409 test, 0 lỗi | 29 test, 0 lỗi | 379 test, 0 lỗi | `docs/UI7_KET_QUA_HOI_QUY.md` |
| Ngày 53 (01/11/2026) | 409 test, 0 lỗi | 29 test, 2 lỗi hiệu năng ở cả 2 lần chạy | 379 test, 0 lỗi | `docs/NGAY53_KET_QUA_KIEM_THU_CUOI.md` |
| Ngày 55 (02/11/2026) | 409 test, 0 lỗi | 29 test, 2 lỗi hiệu năng ở lần chạy full (chạy riêng lớp hiệu năng khi máy yên: 3/3 đạt) | 379 test, 0 lỗi | Mục 2 và Mục 4 của báo cáo này |
| Ngày DP-26 (06/12/2026) | 529 test, 0 lỗi | 35 test, 0 lỗi | 393 test, 0 lỗi | Mục 2 của báo cáo này |

Số test Android khác Ngày 51 (288 và 25) vì Sprint UI đã xoá 2 file test mẫu và thêm test mới. So với Ngày 55 (409, 29, 379), Ngày DP-26 nhiều hơn 120 unit (5 của Xuất CSV Ngày 57 và 115 của 6 tính năng bổ sung), 6 instrumented và 14 backend (Xuất CSV).

## 3. Test case theo nhóm chức năng

Cột "Kết quả" lấy từ lần chạy ở Mục 2. Tên từng test nằm trong `docs/PHU_LUC_DANH_SACH_TEST.md`.

### 3.1. Unit test Android — 529 test

| Nhóm | Lớp test | Số test | Nội dung kiểm tra chính | Kết quả |
|---|---|---|---|---|
| Xác thực, phiên đăng nhập, đăng xuất | `AuthAuthenticatorTest`, `AuthManagerTest`, `AuthViewModelTest`, `LogoutUseCaseTest` | 17 | Làm mới token đúng 1 lần dù nhiều yêu cầu cùng gặp 401; đọc `sub` và email từ token; Đăng ký báo lỗi khi mật khẩu nhập lại không khớp; các nhánh đăng xuất (không còn dữ liệu chờ, đồng bộ lần cuối thành công, mất mạng, quá thời gian chờ, "Vẫn đăng xuất", huỷ) | ĐẠT |
| Xử lý lỗi | `ErrorMapperTest` | 20 | Chuyển ngoại lệ và mã lỗi HTTP (gồm 400, 401, 500, 503 và lỗi AI bận) thành loại lỗi và thông báo hiển thị; mã lỗi Supabase Auth otp_expired (mã sai hoặc hết hạn) và same_password (mật khẩu mới trùng mật khẩu hiện tại) | ĐẠT |
| Kiểm tra hợp lệ dữ liệu nhập | `FormValidatorTest` | 33 | Số tiền (0, âm, vượt giới hạn trên, đúng giới hạn), ghi chú tối đa 500 ký tự, ngày giao dịch quá xa, kỳ ngân sách, tên/số tiền hiện tại/hạn của mục tiêu; mật khẩu mới và nhập lại, email khôi phục, mã khôi phục 6 chữ số | ĐẠT |
| Giao dịch (use case) | `AddTransactionUseCaseTest`, `UpdateTransactionUseCaseTest`, `DeleteTransactionUseCaseTest`, `FilterTransactionsUseCaseTest`, `FindSimilarTransactionUseCaseTest`, `AddSuggestedTransactionsUseCaseTest`, `CheckTransactionAnomalyUseCaseTest` | 27 | Thêm, sửa (đánh dấu chờ đồng bộ), xoá mềm; lọc theo danh mục và khoảng ngày, loại giao dịch đã xoá; tìm giao dịch tương tự; lưu các giao dịch đề xuất từ Nhập nhanh; xử lý kết quả phát hiện bất thường (kèm cờ còn giao dịch chờ đồng bộ) | ĐẠT |
| Danh mục | `CategoryUseCaseTest` | 14 | Chỉ sửa/xoá danh mục của chính người dùng; từ chối sửa/xoá danh mục hệ thống; từ chối tên rỗng, dài hơn 50 ký tự, trùng tên và loại với danh mục hệ thống | ĐẠT |
| Ngân sách | `AddBudgetUseCaseTest`, `BudgetThresholdCheckerTest`, `CalculateBudgetProgressUseCaseTest`, `CheckBudgetThresholdUseCaseTest`, `DeleteBudgetUseCaseTest`, `UpdateBudgetUseCaseTest` | 40 | Tiến độ (chỉ tính chi tiêu, loại giao dịch đã xoá, giao dịch chưa phân loại tính vào ngân sách tổng, hạn mức 0); các mốc ngưỡng cảnh báo; kiểm tra sau khi thêm, sửa giao dịch và sau khi kéo dữ liệu về; chặn 2 ngân sách tổng cùng tháng | ĐẠT |
| Mục tiêu tiết kiệm | `CalculateGoalRequiredMonthlyUseCaseTest`, `GoalStatusUseCaseTest`, `GoalUseCaseTest` | 14 | Số tiền cần tiết kiệm mỗi tháng (làm tròn lên, đã đạt, đã vượt, đến hạn chưa đạt); trạng thái đang thực hiện/đã đạt/đã hết hạn tính lại mỗi lần đọc; xoá mục tiêu của người khác bị từ chối | ĐẠT |
| Thống kê | `AggregateAnalyticsUseCaseTest`, `CalculateMonthToDateNetUseCaseTest` | 16 | Chi theo danh mục, xu hướng theo tháng, tổng thu/chi, tỷ lệ tiết kiệm (kể cả thu bằng 0), danh sách rỗng, loại giao dịch đã xoá; chuỗi số dư ròng lũy kế từ đầu tháng | ĐẠT |
| Giao dịch định kỳ | `RecurringTransactionWorkerTest` | 17 | Sinh đúng 1 giao dịch mỗi kỳ, chống trùng khi chạy 2 lần, bù các tháng thiếu, ngày 31 vào tháng có 30/28/29 ngày, sửa quy tắc không đổi giao dịch đã sinh, xoá mẫu thì dừng sinh nhưng giữ giao dịch đã sinh, chỉ chạy khi còn đăng nhập | ĐẠT |
| Đồng bộ | `SyncPullerTest`, `SyncPusherTest`, `SyncTombstoneTest`, `SyncLockTest`, `SyncTablesTest`, `DeletedCategoryNoticeTest` | 43 | Kéo theo con trỏ (lô 500, con trỏ không tiến khi lỗi, dừng khi 2 lần trả cùng tập bản ghi); đẩy theo lô 50 (kể cả trên 100 bản ghi, mất mạng giữa chừng); quy tắc xung đột (bản mới hơn thắng, trùng thời gian thì giữ bản đã có); xoá mềm giữ nguyên ở cả 5 bảng; thứ tự 5 bảng; thông báo giao dịch chuyển sang "Danh mục không xác định" | ĐẠT |
| ViewModel: Thêm/Sửa giao dịch, Trang chủ, Nhập nhanh, danh sách giao dịch | `AddEditTransactionViewModelTest`, `HomeViewModelTest`, `QuickAddNlViewModelTest`, `TransactionListViewModelTest`, `TransactionGrouperTest` | 111 | Form Thêm/Sửa (kiểm tra hợp lệ, gợi ý phân loại AI đủ trạng thái, banner bất thường, giao dịch định kỳ, cảnh báo giao dịch tương tự); Trang chủ (tổng quan tháng, giao dịch gần đây, ngân sách, trạng thái đang tải/rỗng); Nhập nhanh (phân tích, chọn/sửa từng dòng, lưu, AI bận, tắt hoặc ngoại tuyến); danh sách giao dịch nhóm theo ngày; form Thêm giao dịch nhận dữ liệu điền sẵn (số tiền, loại, ngày, ghi chú, ngày lặp định kỳ) và bỏ qua dữ liệu đó khi ở chế độ Sửa | ĐẠT |
| ViewModel: Thống kê và Dự báo | `AnalyticsViewModelTest`, `ForecastViewModelTest` | 33 | Khoảng thời gian, trạng thái đang tải/rỗng/có dữ liệu, gộp danh mục, cột thu/chi theo tháng; dự báo: đang tải/thành công/chưa đủ dữ liệu/lỗi, ẩn thẻ khi mất mạng | ĐẠT |
| Logic hiển thị dùng chung | `BudgetDisplayNameTest`, `BudgetProgressLevelTest`, `CategoryGrouperTest`, `AmountTextWatcherTest`, `CategoryIconMapperTest`, `PaymentMethodUiTest`, `GoalDisplayTextTest`, `CategorySummaryTextTest` | 36 | Tên ngân sách ("Danh mục không xác định" khi danh mục đã xoá), mức màu thanh tiến độ, nhóm danh mục, dấu phân cách nghìn khi nhập tiền, icon danh mục, 5 phương thức thanh toán, chữ hiển thị mục tiêu và tóm tắt danh mục | ĐẠT |
| Quên mật khẩu và đổi mật khẩu (TN-1) | `ForgotPasswordViewModelTest`, `ChangePasswordViewModelTest` | 9 | Quên mật khẩu: email trống, gửi mã thành công chuyển sang bước nhập mã và bắt đầu đếm ngược gửi lại, lỗi mạng giữ bước nhập email, nhập lại mật khẩu không khớp, đặt lại thành công và không tạo phiên; đổi mật khẩu: mật khẩu hiện tại trống, mật khẩu mới trùng mật khẩu hiện tại, thành công (xác minh rồi mới đổi), mật khẩu hiện tại sai thì không đổi | ĐẠT |
| Quét hoá đơn (TN-2) | `ReceiptTextParserTest`, `ReceiptScanViewModelTest` | 24 | Trích tổng tiền (ưu tiên dòng thanh toán, bỏ tiền khách đưa và tiền thối, nhãn và số tiền nằm ở 2 dòng, dự phòng lấy số lớn nhất, bỏ dòng có chữ giảm giá, từ khoá có dấu và không dấu, nhiều định dạng số, vượt mức tối đa thì không lấy); trích ngày (nhiều định dạng, ngày quá cuối năm hiện tại, quá 5 năm trước, ngày không tồn tại); chọn tên cửa hàng (bỏ dòng tiêu đề, dòng ngày và số điện thoại); ViewModel: thành công, không tìm thấy số tiền (cho nhập tay), lỗi đọc ảnh, xoá ảnh tạm đúng 1 lần, ảnh chọn từ thư viện không bị xoá | ĐẠT |
| Nhắc nhở (TN-3) | `ComputeNextTriggerUseCaseTest`, `FindUpcomingRecurringDueUseCaseTest`, `FindGoalsNearDeadlineUseCaseTest`, `ReminderSettingsViewModelTest` | 13 | Độ trễ tới giờ nhắc kế tiếp (trước, đúng, sau giờ đặt; ngày đổi giờ mùa hè); giao dịch định kỳ đến hạn ngày mai (ngày 31 vào tháng 30 ngày, tháng 2 thường và nhuận, mẫu không đủ điều kiện); mục tiêu còn 7 ngày và còn 1 ngày, mục tiêu không đủ điều kiện; cài đặt: bật nhắc khi chưa có quyền thông báo thì lưu cấu hình, hiện banner và vẫn xếp lịch, đổi giờ lưu 450 phút, tắt thì huỷ lịch | ĐẠT |
| So sánh chi tiêu và gợi ý ngân sách (TN-4) | `CompareMonthlyExpenseUseCaseTest`, `ProjectBudgetExhaustionUseCaseTest`, `SuggestBudgetLimitUseCaseTest`, `MonthComparisonViewModelTest`, `BudgetProjectionViewModelTest`, `BudgetLimitSuggestionViewModelTest` | 16 | So sánh chi tiêu theo danh mục cùng kỳ tháng trước (sắp theo chênh lệch tuyệt đối, danh mục mới và biến mất, kẹp ngày theo độ dài tháng trước, loại thu nhập, giao dịch đã xoá và của người khác); dự kiến ngày chạm hạn mức (hạn mức 3.000.000đ đã chi 2.000.000đ ngày 10 thì ngày 15; trước ngày thứ 7 của tháng, không chạm trước cuối tháng, đã chạm hạn mức, chưa chi hoặc kỳ khác thì không dự kiến); gợi ý hạn mức từ trung bình tối đa 3 tháng (làm tròn nửa lên, không dữ liệu hoặc chỉ có tháng quá cũ thì không gợi ý, theo danh mục); 3 ViewModel | ĐẠT |
| Làm mới và đồng bộ (TN-5) | `LastSyncFormatterTest`, `SyncRefreshViewModelTest`, `ForegroundSyncObserverTest` | 9 | Định dạng "Đồng bộ lần cuối" theo múi giờ và chữ "chưa có"; kéo để làm mới: thành công, ngoại tuyến, kết thúc có lỗi, hết thời gian chờ mà chưa bắt đầu, đang làm mới thì chỉ yêu cầu đồng bộ 1 lần; về foreground: yêu cầu đồng bộ tối đa 1 lần mỗi phút khi đã đăng nhập, không yêu cầu khi chưa đăng nhập | ĐẠT |
| Gợi ý giao dịch định kỳ (TN-6) | `DetectRecurringCandidatesUseCaseTest`, `RecurringPrefillDateCalculatorTest`, `RecurringSuggestionViewModelTest` | 29 | Phát hiện ứng viên: 3 tháng liên tiếp cùng số tiền và ngày thì có 1 ứng viên; loại khi chỉ 2 tháng, số tiền lệch quá 10%, ngày lệch từ 4 ngày, thiếu tháng giữa, tháng có 2 giao dịch, giao dịch do Worker sinh, đã có mẫu định kỳ, giao dịch đã xoá, của người khác, chưa phân loại, ở tương lai, nhóm đã bỏ qua; ngày 31 kẹp theo tháng ngắn, giờ UTC+7, thu nhập, xếp theo số tháng liên tiếp giảm dần; tính ngày điền sẵn (ngày đã qua hoặc là hôm nay thì sang tháng sau, ngày 31, sang năm sau); ViewModel: phát ứng viên đầu tiên hoặc rỗng, bỏ qua lưu khoá theo người dùng, chấp nhận trả về dữ liệu điền sẵn | ĐẠT |
| Dọn dữ liệu theo người dùng khi đăng xuất (dùng chung) | `UserSessionCleanersTest` | 3 | Gọi từng bộ dọn đúng 1 lần với userId; một bộ dọn ném lỗi thì các bộ còn lại vẫn chạy; userId rỗng (null) vẫn truyền xuống | ĐẠT |
| Xuất CSV (Ngày 57) | `ExportViewModelTest` | 5 | Trạng thái ban đầu rỗng và chưa gọi repository; xuất: đang tải rồi thành công kèm tệp; lỗi hiện thông báo của server; đang tải thì không gọi lại; xử lý xong thì về rỗng | ĐẠT |
| **Tổng** | | **529** | | |

### 3.2. Test instrumented Android — 35 test

| Nhóm | Lớp test | Số test | Nội dung kiểm tra chính | Kết quả |
|---|---|---|---|---|
| Cơ sở dữ liệu Room | `AppDatabaseTest` | 18 | Nạp 12 danh mục mặc định; thêm và đọc lại giao dịch, ngân sách, mục tiêu, dữ liệu sửa gợi ý; ràng buộc danh mục không trùng tên và loại; xoá mềm ở giao dịch, danh mục, ngân sách, mục tiêu (không còn trong truy vấn đang dùng nhưng vẫn đọc được theo mã); bản ghi xoá mềm của cả 5 bảng vẫn nằm trong danh sách chờ đồng bộ; truy vấn giao dịch tương tự | ĐẠT |
| Hiệu năng Room | `TransactionListPerformanceTest` | 3 | 5.000 giao dịch giả lập, mục tiêu trung vị dưới 100 ms (xem Mục 4) | ĐẠT (3/3) ở lần chạy riêng lớp test khi máy yên; KHÔNG ĐẠT (2/3) ở lần chạy full của Mục 2 |
| Giao dịch định kỳ trên Room thật | `RecurringTransactionWorkerRoomTest` | 3 | Sinh đúng 1 giao dịch cho kỳ hiện tại; chạy 2 lần không trùng; mẫu đã xoá mềm bị loại khỏi truy vấn mẫu định kỳ | ĐẠT |
| Kéo dữ liệu trên Room thật | `SyncPullerRoomTest` | 2 | Lô hợp lệ lưu đủ và đẩy con trỏ cùng lúc; lô có bản ghi hỏng không ghi gì và giữ nguyên con trỏ | ĐẠT |
| Kho token mã hoá | `EncryptedTokenStoreTest` | 2 | Lưu và đọc lại token; xoá token | ĐẠT |
| Theo dõi kết nối mạng | `NetworkObserverTest` | 1 | Khởi tạo không lỗi và có `LiveData` trạng thái mạng | ĐẠT |
| Ảnh hoá đơn tạm (TN-2) | `ReceiptImageStoreInstrumentedTest` | 2 | Tạo tệp `receipt_*.jpg` trong `cache/receipts` và URI có authority của FileProvider; xoá từng tệp và xoá tất cả thì thư mục rỗng | ĐẠT |
| Cấu hình theo người dùng và đối số điền sẵn (TN-3, TN-5, TN-6, dùng chung) | `ReminderPreferencesInstrumentedTest`, `SyncPreferencesLastSuccessInstrumentedTest`, `RecurringSuggestionPreferencesInstrumentedTest`, `TransactionPrefillArgsInstrumentedTest` | 4 | Cấu hình nhắc nhở, mốc đồng bộ thành công (độc lập với con trỏ kéo và lỗi cuối) và danh sách gợi ý đã bỏ qua tách biệt theo từng người dùng, về mặc định sau khi dọn; `toBundle` đọc lại đúng giá trị theo hằng số khoá | ĐẠT |
| **Tổng** | | **35** | | |

### 3.3. Test backend — 393 test

| Nhóm | File test (`backend/app/tests`) | Số test | Nội dung kiểm tra chính | Kết quả |
|---|---|---|---|---|
| Bảo mật JWT và cách ly dữ liệu | `test_security` (3), `test_security_jwt_all_endpoints` (78), `test_security_jwt_http` (8), `test_security_user_isolation` (28), `test_sync_expired_token` (2) | 119 | Token hợp lệ, hết hạn, sai chữ ký; token giả (khoá khác, sửa payload, `alg=none`, ký HS256), thiếu `sub`, thiếu header Authorization trên cả 19 endpoint; `user_id` do client gửi không bao giờ tới database; mỗi endpoint chỉ đọc dữ liệu của chính người gọi; hết hạn giữa lúc đồng bộ rồi thử lại với token mới; endpoint xuất CSV nằm trong danh mục kiểm tra token và cách ly | ĐẠT |
| Đồng bộ | `test_sync_endpoint` (10), `test_sync_all_tables` (9), `test_sync_service` (25), `test_sync_tombstone_duplicate` (7), `test_sync_categories_write` (7) | 58 | Đẩy/kéo cho 5 bảng; bản mới hơn ghi đè; xoá mềm không hồi sinh; gửi trùng yêu cầu; ghi danh mục (danh mục hệ thống và của người khác bị từ chối, không làm hỏng cả lô) | ĐẠT |
| Phân loại AI (TF-IDF + Naive Bayes) | `test_tfidf` (11), `test_naive_bayes` (13), `test_categorize_service` (8), `test_seed_dataset` (3) | 35 | Giá trị TF-IDF và Naive Bayes (có làm mượt Laplace) khớp kết quả tính tay; dùng model riêng khi có từ 10 mẫu huấn luyện trở lên, ngược lại dùng model mặc định; danh mục dự đoán phải nằm trong danh sách hợp lệ; tập seed không trùng tập kiểm tra | ĐẠT |
| Sửa gợi ý và huấn luyện lại | `test_correction_endpoint` (3), `test_correction_service` (5), `test_retrain_endpoint` (3), `test_retrain_no_data` (2), `test_retrain_service` (2), `test_retrain_user_isolation` (2), `test_rate_limit` (4) | 21 | Lưu lần sửa đúng chủ giao dịch; giới hạn tần suất (chặn trong thời gian chờ, cho phép khi đúng bằng thời gian chờ); khoá chống chạy đồng thời; 400 khi chưa có dữ liệu; model của 2 người dùng độc lập | ĐẠT |
| Phát hiện bất thường | `test_anomaly_stats` (16), `test_anomaly_endpoint` (4) | 20 | Trung bình + độ lệch chuẩn (từ 10 mẫu), khoảng tứ phân vị (5 đến 9 mẫu), "chưa đủ dữ liệu" (dưới 5 mẫu); cả 2 chiều cao và thấp | ĐẠT |
| Dự báo | `test_forecast` (17), `test_forecast_endpoint` (4) | 21 | Làm mượt cấp số mũ hệ số 0,3; chuỗi thu − chi theo tuần (giờ Việt Nam); dưới 4 tuần trọn vẹn thì "chưa đủ dữ liệu"; chọn tháng; từ chối định dạng tháng sai | ĐẠT |
| Nhập nhanh và Gemini dự phòng | `test_nl_parser` (38), `test_parse_nl_endpoint` (10), `test_gemini_fallback` (28), `test_validation_service` (26) | 102 | Tách câu và nhận diện số tiền; khớp từ khoá với danh mục; chỉ gọi Gemini khi mọi phần đều dưới ngưỡng tin cậy và `allow_gemini = true`; lỗi gọi Gemini (mã 4xx/5xx, mất mạng, quá thời gian, phản hồi không phải JSON) coi là không khả dụng và trả `AI_BUSY`; kiểm tra schema và danh mục hợp lệ của kết quả Gemini | ĐẠT |
| Quyền ghi danh mục, giới hạn body, định dạng lỗi | `test_category_service` (5), `test_request_size_limit` (2), `test_validation_error_format` (1) | 8 | Danh mục của chính mình hợp lệ, danh mục hệ thống hoặc của người khác bị từ chối; body trong 1 MB được nhận, vượt 1 MB bị từ chối; lỗi trả về theo định dạng chung | ĐẠT |
| Xuất CSV (Ngày 57) | `test_export` (9) | 9 | Tệp CSV chỉ có BOM và dòng tiêu đề khi chưa có giao dịch; giờ Việt Nam và nhãn tiếng Việt; dòng thu nhập và thiếu phương thức thanh toán; nhãn danh mục chưa phân loại hoặc đã xoá; ghi chú có dấu phẩy được đặt trong dấu nháy; chặn lần xuất thứ hai của cùng người dùng trong thời gian chờ, theo từng người dùng và hết hạn; endpoint trả CSV của đúng người gọi | ĐẠT |
| **Tổng** | | **393** | | |

## 4. Kiểm thử hiệu năng (Master Plan Mục 19.8)

Mục tiêu: Room truy vấn danh sách giao dịch với 5.000 bản ghi dưới 100 ms; Backend phản hồi dưới 3 giây sau khi làm nóng. Chỉ là benchmark cơ bản, không phải load test hay stress test.

### 4.1. Room — Ngày 50

Nguồn: `backend/docs/ngay50-ket-qua-hieu-nang-room.md`. Ngày chạy 19/10/2026, thiết bị Medium Phone (Android 16, emulator), bản debug, test `TransactionListPerformanceTest`.

Cách đo: tạo 5.000 giao dịch giả lập cố định (trải khoảng 21 tháng) trong file Room riêng; mỗi phép đo chạy 1 lần khởi động (không tính) rồi đo 5 lần, lấy trung vị so với 100 ms.

| Phép đo | Số dòng | Nhỏ nhất (ms) | Trung vị (ms) | Lớn nhất (ms) | Mục tiêu | Kết quả |
|---|---|---|---|---|---|---|
| `getAll`, sắp xếp mới nhất trước | 5000 | 53.7 | 59.9 | 73.2 | < 100 ms | ĐẠT |
| `getAll` + lọc danh mục + khoảng ngày | 73 | 60.2 | 71.6 | 75.8 | < 100 ms | ĐẠT |
| `searchByNote` + sắp xếp | 111 | 5.7 | 6.6 | 6.6 | < 100 ms | ĐẠT |

### 4.2. Room — các lần đo lại

Cột là trung vị (ms). Dấu "—" nghĩa là biên bản không ghi số, chỉ ghi test đạt.

| Lần chạy | Ngày | Thiết bị | `getAll` | `getAll` + lọc | `searchByNote` | Kết quả |
|---|---|---|---|---|---|---|
| Ngày 50 | 19/10/2026 | Medium Phone, Android 16 | 59.9 | 71.6 | 6.6 | ĐẠT |
| Ngày 51, lần đầu | 20/10/2026 | Medium Phone, Android 16 | 179.5 | — | — | KHÔNG ĐẠT (1/25 test; máy đang chịu tải sau unit test) |
| Ngày 51, chạy lại khi máy yên | 20/10/2026 | Medium Phone, Android 16 | — | — | — | ĐẠT (25/25) |
| Ngày UI-7 | 31/10/2026 | Pixel 5, Android 11 | — | — | — | ĐẠT (29/29) |
| Ngày 53, lần 1 | 01/11/2026 | Pixel 5, Android 11 | 263.6 | 261.3 | — | KHÔNG ĐẠT (2/29) |
| Ngày 53, chạy lại | 01/11/2026 | Pixel 5, Android 11 | 206.9 | 119.0 | — | KHÔNG ĐẠT (2/29) |
| Ngày 55, lần chạy full (Mục 2) | 02/11/2026 | Pixel 5, Android 11 | 156.2 | 161.7 | 31.5 | KHÔNG ĐẠT (2/3 phép đo; 2/29 test) |
| Ngày 55, chạy riêng lớp test khi máy yên | 02/11/2026 | Pixel 5, Android 11 | 82.9 | 62.3 | 9.2 | ĐẠT (3/3) |

Số nhỏ nhất và lớn nhất của 2 lần chạy Ngày 55 (ms): lần chạy full `getAll` 152.8 – 196.8, lọc 150.7 – 171.1, `searchByNote` 21.8 – 49.2; lần chạy riêng `getAll` 57.1 – 94.5, lọc 59.4 – 64.8, `searchByNote` 8.0 – 10.2. Nguồn: Logcat tag `PlixPerf` ngày 02/11/2026.

### 4.3. Đánh giá Room

Ở lần đo riêng Ngày 55 (chạy lớp `TransactionListPerformanceTest` khi máy yên) cả 3 phép đo đều dưới 100 ms (trung vị lớn nhất 82.9 ms, lần đo đơn lớn nhất 94.5 ms). Tuy nhiên lần chạy full ngay trước đó cùng ngày vẫn có 2 phép đo vượt ngưỡng (156.2 ms và 161.7 ms). Kết quả dao động giữa các lần chạy và giữa các thiết bị: Ngày 53 có 2 phép đo vượt ngưỡng ở cả hai lần chạy trên Pixel 5. Nguyên nhân chưa được xác định; ở Ngày 51, lần vượt ngưỡng xảy ra khi emulator đang chịu tải và đạt khi chạy lại lúc máy yên. Báo cáo ghi cả lần đạt và lần không đạt; không đổi ngưỡng và không sửa mã để đạt số liệu. Số đo chỉ gồm thời gian truy vấn và dựng danh sách trên emulator, bản debug, chưa gồm thời gian vẽ giao diện, nên kết quả trên máy thật có thể khác.

### 4.4. Backend trên Render — Ngày 50

Nguồn: `backend/docs/ngay50-ket-qua-hieu-nang-backend.md`, script `backend/scripts/benchmark_render_latency.py`, backend https://plix-7jfp.onrender.com.

Cách đo: đăng nhập Supabase lấy JWT thật; gọi `GET /api/v1/health` để làm nóng (không tính); mỗi endpoint gọi 1 lần khởi động rồi đo 5 lần liên tiếp, thời gian tính từ máy chạy script tới khi nhận đủ phản hồi (gồm độ trễ mạng). ĐẠT khi cả 5 lần đo dưới 3 giây.

| Endpoint | Điều kiện đo | Nhỏ nhất (ms) | Trung vị (ms) | Lớn nhất (ms) | Mục tiêu | Kết quả |
|---|---|---|---|---|---|---|
| `POST /api/v1/categorize` | ghi chú "cà phê" | 2060.4 | 2099.2 | 2793.2 | < 3000 ms | ĐẠT |
| `GET /api/v1/sync/transactions/pull` | since=0, limit=500, trả 500 bản ghi | 1669.1 | 1702.3 | 2384.0 | < 3000 ms | ĐẠT |

Lần đo chậm nhất là 2793.2 ms, dưới 3 giây. Backend chỉ đo 1 lần ở Ngày 50 (không chạy lại ở Ngày 55).

### 4.5. Huấn luyện lại mô hình — Ngày 26

Nguồn: `backend/docs/ngay26-xu-ly-van-de-phat-sinh.md` mục 3. Đo bằng `python -m app.services.ai.benchmark_retrain` với 5.000 giao dịch giả lập của 1 người dùng, chạy từ máy cá nhân tới Supabase thật (không đo trên Render): `retrain_user_model` mất 1.037 giây; ước tính 1 lần gọi `/retrain` khoảng 1.470 giây (chưa gồm xác thực JWT); mốc tham chiếu dưới 3 giây: ĐẠT.

## 5. Trường hợp biên đã kiểm thử ở các Sprint trước

Kết quả "ĐẠT" của các dòng có test tự động nghĩa là test đó nằm trong lần chạy ở Mục 2 với 0 lỗi.

### 5.1. Trường hợp biên của Ngày 49

| Mã | Trường hợp biên | Cách kiểm tra và bằng chứng | Kết quả |
|---|---|---|---|
| E1 | Bản build không chứa khoá bí mật của máy chủ (chỉ chứa khoá công khai) | Giá trị đưa vào bản build Android (`BuildConfig` trong `android/app/build.gradle.kts`) chỉ gồm `SUPABASE_URL`, `SUPABASE_ANON_KEY` (khoá công khai) và `BACKEND_BASE_URL`. Tìm `service_role`, `SERVICE_KEY`, `sb_secret`, `AIza` bằng `git grep -n -i -E "service_role\|SERVICE_KEY\|sb_secret\|AIza" -- android backend`: không có kết quả (chạy lại Ngày 55 trên commit `ee8d8b1`, cùng kết quả). Ngày 52 đã tìm cùng mẫu trong `android`, `backend`, `docs` với cùng kết quả (`docs/SECURITY_REVIEW.md`, SEC-07) | ĐẠT |
| E2 | Log không chứa dữ liệu nhạy cảm | Rà soát mã nguồn (SEC-08 trong `docs/SECURITY_REVIEW.md`): Timber chỉ bật ở bản debug; không có `HttpLoggingInterceptor`, `printStackTrace`, `System.out`; backend chỉ ghi `logger.warning` không chứa khoá, câu người dùng hay token; 4 lời gọi `Log.e` chỉ ghi thông báo cố định và exception. Đây là rà soát mã, không phải test tự động | ĐẠT |
| E3 | Worker giao dịch định kỳ chạy sau khi đã đăng xuất | `RecurringTransactionWorkerTest`: `isEligibleToRun_noSession_returnsFalse`, `isEligibleToRun_hasAccessTokenInMemory_returnsTrue`, `isEligibleToRun_afterRealLogout_returnsFalse`. Worker kiểm tra `AuthManager.isLoggedIn()` và tự huỷ công việc nếu không còn phiên | ĐẠT |
| E4 | Hơn 100 bản ghi chờ đồng bộ cùng lúc | `SyncPusherTest`: `push_120PendingRecords_sendsBatchesOf50And50And20_eachIdExactlyOnce`, `push_exactly100PendingRecords_sendsTwoFullBatchesAndNoEmptyBatch`, `push_120PendingNetworkLostOnSecondBatch_retryOnlySendsTheRemaining70` | ĐẠT |
| E5 | Ngân sách của danh mục vừa bị xoá | `BudgetDisplayNameTest.of_categoryDeleted_returnsUnknownCategoryName` (hiển thị "Danh mục không xác định"); phía giao dịch: `DeletedCategoryNoticeTest` (7 test) | ĐẠT |

### 5.2. Trường hợp biên của các Sprint khác

| Mã | Trường hợp biên | Bằng chứng | Kết quả |
|---|---|---|---|
| E6 | Ngân sách tại các mốc ngưỡng: 0%, 79%, từ 79% lên 80%, đã ở ngưỡng thì không báo lại, từ 79% lên 100%, đã vượt 100%, hạn mức bằng 0 | `BudgetThresholdCheckerTest` (7 test), `CalculateBudgetProgressUseCaseTest.execute_limitAmountZero_doesNotDivideByZero` | ĐẠT |
| E7 | Sửa giao dịch làm vượt ngưỡng; kéo dữ liệu về làm vượt ngưỡng; nhiều giao dịch kéo về cùng ngân sách chỉ báo 1 lần | `CheckBudgetThresholdUseCaseTest.checkAfterUpdate_editAmountPushesOverThreshold_notifies`, `checkAfterPull_severalPulledTransactionsSameBudget_notifiesOnlyOnce`, `checkAfterPull_alreadyAboveThresholdBeforePull_doesNotNotifyAgain` | ĐẠT |
| E8 | Chặn 2 ngân sách tổng cùng tháng; trùng danh mục cùng kỳ | `AddBudgetUseCaseTest.execute_secondOverallBudgetSameMonth_rejectsWithCorrectMessage`, `execute_secondCategoryBudgetSamePeriodAndCategory_rejectsWithCorrectMessage` | ĐẠT |
| E9 | Giao dịch định kỳ: ngày 31 vào tháng 30 ngày, tháng 2 thường và tháng 2 nhuận; bù 3 tháng bị bỏ lỡ; chạy 2 lần cùng kỳ không trùng | `RecurringTransactionWorkerTest`: `generateMissingInstances_day31RuleInto30DayMonth_clampsToDay30`, `..._day31RuleIntoNonLeapFebruary_clampsToDay28`, `..._day31RuleIntoLeapFebruary_clampsToDay29`, `..._threeConsecutiveMonthsMissed_catchesUpExactlyThreeInstances`, `..._calledTwiceSamePeriod_doesNotCreateDuplicate` | ĐẠT |
| E10 | Sửa quy tắc định kỳ không đổi giao dịch đã sinh; xoá mẫu không xoá giao dịch đã sinh; xoá giao dịch đã sinh không sinh lại | `RecurringTransactionWorkerTest`: `editingRecurrenceRuleAfterInstanceGenerated_doesNotChangePastInstance`, `softDeletingTemplate_stopsGeneratingNewInstances_butKeepsAlreadyGeneratedOnes`, `deletingGeneratedInstance_doesNotRegenerateOnNextWorkerRun`; trên Room thật: `RecurringTransactionWorkerRoomTest` (3 test) | ĐẠT |
| E11 | Mục tiêu: đã đạt, đã vượt, đến hạn chưa đạt, chia không hết (làm tròn lên); đã đạt nhưng giảm số tiền thì quay lại đang thực hiện | `CalculateGoalRequiredMonthlyUseCaseTest` (6 test), `GoalStatusUseCaseTest.execute_currentReducedBelowTargetAfterAchieved_returnsActiveAgain` | ĐẠT |
| E12 | Thống kê: danh sách rỗng hoặc `null`; thu bằng 0 không chia cho 0; loại giao dịch đã xoá | `AggregateAnalyticsUseCaseTest.execute_emptyList_returnsZeroedSummaryWithoutCrash`, `execute_nullList_...`, `execute_savingsRate_zeroIncome_doesNotDivideByZero`, `execute_excludesDeletedTransactions` | ĐẠT |
| E13 | Kiểm tra dữ liệu nhập tại biên: số tiền 0, âm, vượt giới hạn, đúng giới hạn; ghi chú đúng 500 ký tự và vượt 500; ngày quá xa | `FormValidatorTest` (33 test) | ĐẠT |
| E14 | Danh mục hệ thống không được sửa/xoá; trùng tên và loại với danh mục hệ thống; tên rỗng; tên dài hơn 50 ký tự; ghi danh mục của người khác qua đồng bộ | `CategoryUseCaseTest` (14 test), `test_category_service` (5 test), `test_sync_categories_write` (7 test); Room: `AppDatabaseTest.category_exactDuplicateNameAndType_throwsConstraintException` | ĐẠT |
| E15 | Kéo dữ liệu: hơn 500 bản ghi (lặp theo con trỏ), đúng 500 bản ghi, 501 bản ghi cùng thời gian cập nhật (dừng khi 2 lần trả cùng tập), lỗi giữa chừng giữ con trỏ lô trước, lô có bản ghi hỏng không ghi gì | `SyncPullerTest` (23 test), `SyncPullerRoomTest` (2 test) | ĐẠT |
| E16 | Xung đột: `updated_at` khác nhau thì bản mới thắng ở cả hai thứ tự đến; trùng `updated_at` thì giữ bản đã lưu; bản xoá không hồi sinh; gửi trùng yêu cầu không tạo bản ghi thứ hai | `SyncPullerTest.upsertBatch_differentUpdatedAt_newerWinsInEitherArrivalOrder`, `upsertBatch_sameUpdatedAt_firstStoredVersionWinsAndLaterOneNeverOverwrites`; backend `test_sync_tombstone_duplicate` (7 test) | ĐẠT |
| E17 | Token hết hạn giữa lúc đồng bộ; nhiều yêu cầu cùng gặp 401 chỉ làm mới token 1 lần | `AuthAuthenticatorTest.authenticate_manyConcurrent401_refreshesExactlyOnce`, `authenticate_expiredToken_refreshesOnceAndRetriesWithNewToken`; backend `test_sync_expired_token` (2 test) | ĐẠT |
| E18 | Đăng xuất: không còn dữ liệu chờ, còn dữ liệu chờ khi mất mạng, đồng bộ lần cuối quá thời gian chờ, thành công một phần, "Vẫn đăng xuất", huỷ | `LogoutUseCaseTest` (7 test) | ĐẠT |
| E19 | Token giả mạo trên cả 19 endpoint: hết hạn, ký bằng khoá khác, sai định dạng, thiếu header; token `alg=none`, ký HS256, sửa payload, thiếu `sub` | `test_security_jwt_all_endpoints` (78 test), `test_security_jwt_http` (8 test), `test_security` (3 test) | ĐẠT |
| E20 | Cách ly người dùng: `user_id` do client gửi không tới database ở cả 19 endpoint; sửa gợi ý trên giao dịch của người khác bị từ chối | `test_security_user_isolation` (28 test), `test_correction_endpoint.test_correction_is_rejected_when_transaction_belongs_to_another_user` | ĐẠT |
| E21 | Body yêu cầu vượt 1 MB; thiếu trường bắt buộc | `test_request_size_limit` (2 test), `test_validation_error_format` (1 test) | ĐẠT |
| E22 | `/retrain`: bị chặn trong thời gian chờ (429), cho phép khi đúng bằng thời gian chờ, 2 yêu cầu đồng thời chỉ 1 thành công (409), chưa có dữ liệu huấn luyện (400) | `test_retrain_endpoint` (3), `test_rate_limit` (4), `test_retrain_service` (2), `test_retrain_no_data` (2); demo thật Ngày 27: 2 yêu cầu đồng thời ra `[200, 409]`, gọi ngay sau ra 429 (`backend/docs/ngay27-demo-noi-bo-sprint3.md`) | ĐẠT |
| E23 | "Chưa đủ dữ liệu": phát hiện bất thường dưới 5 mẫu; dự báo dưới 4 tuần trọn vẹn | `test_anomaly_stats.test_fewer_than_five_samples_is_insufficient_data_for_high_amount`, `test_anomaly_endpoint.test_anomaly_returns_insufficient_data_for_new_category`, `test_forecast.test_three_complete_weeks_is_insufficient_data`, `test_four_complete_weeks_is_enough` | ĐẠT |
| E24 | Gemini lỗi hoặc hết hạn mức thì trả `AI_BUSY`; công tắc tắt hoặc thiếu trường `allow_gemini` thì không gọi Gemini | `test_gemini_fallback` (28 test), `test_parse_nl_endpoint.test_parse_nl_returns_ai_busy_when_gemini_is_unavailable`, `test_parse_nl_does_not_call_gemini_when_allow_gemini_is_false`, `test_parse_nl_does_not_call_gemini_when_allow_gemini_is_omitted`; Android: `ErrorMapperTest` | ĐẠT |
| E25 | Giao dịch tương tự: cùng số tiền, danh mục, cùng ngày; bỏ qua giao dịch đã xoá; ranh giới nửa đêm | `FindSimilarTransactionUseCaseTest` (6 test), `AppDatabaseTest.transaction_findSimilar_*` (5 test) | ĐẠT |

## 6. Kiểm thử đồng bộ dữ liệu

### 6.1. Script trên Postgres thật (Ngày 34 – 36)

| Script | Nội dung | Kết quả | Nguồn |
|---|---|---|---|
| `simulate_two_devices.py` | 5 kịch bản 2 thiết bị: bản mới hơn thắng (2 thứ tự đến), 2 thiết bị gửi đồng thời, trùng `updated_at` (2 thứ tự đến) | 5/5 đạt (Render) | `backend/docs/ngay36-ket-qua-test-phuc-tap.md` mục 2 |
| `sync_functional_check.py` | F1 đẩy mới; F2 kéo về đúng; F3 bản sửa ghi đè; F4 tombstone vẫn kéo về; F5 không hồi sinh bản đã xoá; F6 gửi trùng yêu cầu; F7 gửi lại cả lô sau mất mạng; mỗi case chạy cho 5 bảng | local 35/35, Render 35/35 | `backend/docs/ngay35-ket-qua-test-functional.md` mục 2 |
| `sync_edge_check.py` | G1 cài lại app và đăng nhập (since=0); G2a, G2b thiết bị thứ 2; G3 kéo lỗi 401 rồi kéo lại; G4 kéo một phần rồi lỗi; mỗi case chạy cho 5 bảng. G5a, G5b (chỉ bảng giao dịch, chỉ Render): xin `limit=100000` khi có 501 bản ghi, server chỉ trả 500 và `has_more = true`, kéo tiếp đủ 501 | local 25/25, Render 27/27 (gồm G5a, G5b); chạy lại Ngày 37 trên Render (không chạy G5): 25/25 | `backend/docs/ngay36-ket-qua-test-phuc-tap.md` mục 2, `backend/docs/ngay37-demo-noi-bo-dong-bo.md` mục 1 |

### 6.2. Đối chiếu tình huống bắt buộc của Master Plan Mục 18.6

Theo biên bản Ngày 37 (`backend/docs/ngay37-demo-noi-bo-dong-bo.md` mục 3): bảng đối chiếu 20 dòng (18 tình huống của Mục 18.6 cộng 2 tình huống bổ sung theo Day 36: con trỏ không tiến khi có lỗi, phản hồi quá lớn) đạt 20/20. Bằng chứng từng dòng (test tự động, script, kiểm thử thủ công) nằm ở `backend/docs/ngay36-ket-qua-test-phuc-tap.md` mục 5. Các test tự động trong bảng đó nằm trong lần chạy ở Mục 2 của báo cáo này.

### 6.3. Kiểm thử thủ công trên emulator (app → Render → Supabase)

| Buổi | Nội dung | Số bước | Kết quả | Nguồn |
|---|---|---|---|---|
| Ngày 37 | Ngoại tuyến thêm/sửa/xoá giao dịch, danh mục, ngân sách, mục tiêu (A1–A5); có mạng lại và đồng bộ (B1–B3); thiết bị thứ 2 đăng nhập, sửa rồi thiết bị 1 nhận (C1–C3); đăng xuất có và không có dữ liệu chờ, "Huỷ", "Vẫn đăng xuất", đăng nhập lại (D1–D6) | 17 | 17/17 ĐẠT | `backend/docs/ngay37-demo-noi-bo-dong-bo.md` mục 2 |
| Ngày 46 | Phát hiện bất thường cao/thấp/bình thường/chưa đủ dữ liệu (A1–A4); dự báo (F1, F2); Nhập nhanh (P1–P5); Gemini bật/tắt/AI bận (G1–G3); máy bay (O1, O2); smoke test gợi ý danh mục và đồng bộ (S1) | 17 | 17/17 ĐẠT (G3 kiểm bằng test tự động `ErrorMapperTest` và `test_parse_nl_returns_ai_busy_when_gemini_is_unavailable`) | `backend/docs/ngay46-demo-noi-bo-sprint4.md` mục 2 |

Kiểm thử ngoại tuyến (Master Plan 19.4) có bằng chứng ở Ngày 37 (A1–A5), Ngày 46 (O1, O2) và các test Room ở Mục 3.2.

## 7. Hồi quy Sprint UI và bản release (R8)

### 7.1. Hồi quy Ngày UI-7

Nguồn: `docs/UI7_KET_QUA_HOI_QUY.md`. Thiết bị Pixel 5 (AVD), Android 11.

| Hạng mục | Kết quả |
|---|---|
| Dọn tài nguyên không còn dùng | Xoá 13 icon `drawable` không còn nơi tham chiếu (tìm toàn thư mục `android`); `assembleDebug` BUILD SUCCESSFUL |
| Unit test Android | 409 test, 0 lỗi — ĐẠT |
| Test instrumented Android | 29 test, 0 lỗi — ĐẠT |
| Backend | 379 test, 0 lỗi — ĐẠT |

### 7.2. Bản release đã thu gọn mã (R8)

Cấu hình: `isMinifyEnabled = true` cho `release`, dùng `proguard-android-optimize.txt` và `proguard-rules.pro`; `assembleRelease` BUILD SUCCESSFUL, có `mapping.txt`; quy tắc phải bổ sung thêm: không có. Bản release ký tạm bằng khoá debug chỉ để chạy thử.

| Bước kiểm tra | Ngày 51 | Ngày UI-7 |
|---|---|---|
| Đăng nhập | C1 ĐẠT | R1 ĐẠT |
| Thêm giao dịch (45.000, "cà phê test R8") | C2 ĐẠT | R2 ĐẠT |
| Đồng bộ (biểu tượng dừng quay, có dòng trên bảng `transactions`) | C3 ĐẠT | R3 ĐẠT |
| Gợi ý phân loại ("cà phê") | C4 ĐẠT | R4 ĐẠT |
| Mở màn Thống kê | C5 ĐẠT | R5 ĐẠT (4 chip khoảng thời gian) |
| Thêm giao dịch định kỳ (ngày 31 hằng tháng) | — | R6 ĐẠT |

Nguồn: `backend/docs/ngay51-ket-qua-regression-va-ban-release.md` (mục 2 cấu hình, mục 3 luồng kiểm tra) và `docs/UI7_KET_QUA_HOI_QUY.md` mục 3.

## 8. Đối chiếu Master Plan Mục 19 (Testing Strategy)

| Mục | Yêu cầu | Bằng chứng | Kết quả |
|---|---|---|---|
| 19.1 | Ngân sách: các mốc 0%, 79%, 80%, 100%, trên 100%, hạn mức 0; loại giao dịch đã xoá | `BudgetThresholdCheckerTest`, `CalculateBudgetProgressUseCaseTest`, `CheckBudgetThresholdUseCaseTest` (Mục 5, E6–E7) | ĐẠT |
| 19.1 | Mục tiêu: đạt/vượt/hết hạn, trạng thái tính lại mỗi lần đọc | `CalculateGoalRequiredMonthlyUseCaseTest`, `GoalStatusUseCaseTest` (E11) | ĐẠT |
| 19.1 | Danh mục: không sửa/xoá danh mục hệ thống, chỉ chủ sở hữu được sửa/xoá | `CategoryUseCaseTest`, `test_category_service` (E14) | ĐẠT |
| 19.1 | Giao dịch: thêm, sửa, xoá mềm, lọc loại giao dịch đã xoá | `AddTransactionUseCaseTest`, `UpdateTransactionUseCaseTest`, `DeleteTransactionUseCaseTest`, `FilterTransactionsUseCaseTest`, `AppDatabaseTest` | ĐẠT |
| 19.1 | Số tiền là số nguyên, cộng dồn không sai số làm tròn | Số tiền là `long` ở Room và DTO, `BIGINT` ở Postgres, `int` ở Pydantic (`docs/API_CONTRACT_VERIFY.md` mục 2); `AggregateAnalyticsUseCaseTest.execute_totalIncomeAndExpense_summedAcrossWholeList` | ĐẠT |
| 19.1 | Giao dịch định kỳ: cắt ngày cuối tháng, chống trùng, bù kỳ thiếu | `RecurringTransactionWorkerTest` (E9, E10) | ĐẠT |
| 19.1 | TF-IDF, Naive Bayes: công thức đúng, làm mượt Laplace | `test_tfidf` (11), `test_naive_bayes` (13) | ĐẠT |
| 19.1 | Phát hiện bất thường: 3 mức ngưỡng (dưới 5 mẫu: chưa đủ dữ liệu; 5–9 mẫu: khoảng tứ phân vị; từ 10 mẫu: trung bình + độ lệch chuẩn) × 2 chiều cao/thấp | `test_anomaly_stats` (16), `test_anomaly_endpoint` (4) | ĐẠT |
| 19.1 | Dự báo: công thức thu − chi đúng, cả thu và chi được tính | `test_forecast` (17), `test_forecast_endpoint` (4) | ĐẠT |
| 19.1 | Phân tích câu nhập nhanh: tách câu, nhận diện tiền | `test_nl_parser` (38) | ĐẠT |
| 19.1 | Thống kê: 4 loại thống kê trên tập biết trước, trường hợp rỗng | `AggregateAnalyticsUseCaseTest` (9) | ĐẠT |
| 19.1 | Kiểm tra hợp lệ dữ liệu nhập: từng quy tắc | `FormValidatorTest` (33) | ĐẠT |
| 19.2 | Room DAO với Repository (5 bảng, lọc `is_deleted`) | `AppDatabaseTest` (18) | ĐẠT |
| 19.2 | FastAPI với Postgres (upsert, tie-breaker, tombstone, 5 bảng) | `test_sync_*` (pool giả) và 3 script ở Mục 6.1 (Postgres thật) | ĐẠT |
| 19.2 | Luồng đăng nhập đầu cuối | `AuthAuthenticatorTest`, `AuthManagerTest`; Ngày 37 A1, D4; Ngày 51 C1; Ngày UI-7 R1 | ĐẠT |
| 19.2 | SyncWorker với `/sync/{table}` (5 bảng, con trỏ) | `SyncPusherTest`, `SyncPullerTest`, `SyncPullerRoomTest`; Mục 6 | ĐẠT |
| 19.2 | Quản lý danh mục đầu cuối cục bộ (tạo, sửa, xoá mềm, giao dịch tham chiếu hiển thị "Danh mục không xác định") và qua đồng bộ | `CategoryUseCaseTest`, `AppDatabaseTest` (xoá mềm danh mục), `DeletedCategoryNoticeTest`, `BudgetDisplayNameTest`, `test_sync_categories_write`; Ngày 37 A3, B2, C1 | ĐẠT |
| 19.2 | Cập nhật `current_amount` của mục tiêu | `CalculateGoalRequiredMonthlyUseCaseTest.execute_afterIncreasingCurrentAmount_requiredMonthlyDecreasesImmediately`; Ngày 37 C2 (sửa mục tiêu rồi lên server) | ĐẠT |
| 19.2 | `/retrain`: giới hạn tần suất và khoá đồng thời (2 yêu cầu đồng thời, 1 thành công, 1 nhận 409) | `test_retrain_endpoint.test_concurrent_retrain_requests_only_one_succeeds`; demo thật Ngày 27 (E22) | ĐẠT |
| 19.2 | `RecurringTransactionWorker` với Room | `RecurringTransactionWorkerRoomTest` (3) | ĐẠT |
| 19.3 | JWT không hợp lệ, hết hạn, giả mạo | E19 | ĐẠT |
| 19.3 | Cách ly dữ liệu người dùng qua mọi endpoint (gồm `GET /categories`) | E20 | ĐẠT |
| 19.3 | Bản build không chứa khoá dịch vụ (kiểm tra trên mã nguồn và cấu hình build) | E1 | ĐẠT |
| 19.3 | Quyền ghi danh mục: người dùng A không ghi/xoá được danh mục của B | `test_category_service`, `test_sync_categories_write` (E14) | ĐẠT |
| 19.4 | Hoạt động ngoại tuyến | Ngày 37 A1–A5, Ngày 46 O1–O2, `AppDatabaseTest` | ĐẠT |
| 19.5 | Đồng bộ 5 bảng: tombstone, tie-breaker, con trỏ, đăng xuất, đua luồng | Mục 6; E15–E18 | ĐẠT |
| 19.6 | AI trên dữ liệu cố định (phân loại, bất thường, dự báo, phân tích câu) | Test ở Mục 3.3. Đo độ chính xác phân loại trên tập 50 câu cố định: Ngày 25 đạt 38/50 (76,0%) với seed 500 dòng, Ngày 26 đạt 43/50 (86,0%) với seed 600 dòng, mốc nhóm đặt 80% (`backend/docs/ngay25-ket-qua-do-chinh-xac.md`, `ngay26-xu-ly-van-de-phat-sinh.md`); đánh giá chi tiết theo từng danh mục nằm ở tài liệu AI methodology | ĐẠT |
| 19.7 | Luồng chính và Quản lý danh mục trên giao diện | Thủ công: Ngày 37, Ngày 46, bản release Ngày 51 (C1–C5) và Ngày UI-7 (R1–R6). Chưa có test giao diện tự động (Espresso) | ĐẠT (thủ công) |
| 19.8 | Hiệu năng Room dưới 100 ms, Backend dưới 3 giây | Mục 4 | Room: ĐẠT ở lần đo riêng Ngày 55 (3/3), KHÔNG ĐẠT ở lần chạy full cùng ngày (2/3), xem Mục 4.2; Backend: ĐẠT |

## 9. Lỗi phát hiện trong quá trình kiểm thử và cách xử lý

| Ngày | Lỗi / hiện tượng | Cách xử lý |
|---|---|---|
| 26 | `POST /retrain` khi người dùng chưa có giao dịch nào có danh mục trả 500 và người dùng bị chặn 429 trong 1 giờ dù chưa huấn luyện được | Sửa `retrain_service.py` (xoá hàng giữ chỗ, báo `NoTrainingDataError`) và router trả 400; thêm 2 test trong `test_retrain_no_data.py` (`backend/docs/ngay26-xu-ly-van-de-phat-sinh.md`) |
| 46 | Công tắc "Cho phép dùng Gemini dự phòng" chỉ lưu cục bộ, backend vẫn gọi Gemini khi người dùng đã tắt | App gửi `allow_gemini`, backend chỉ gọi Gemini khi `allow_gemini = true` (thiếu trường coi là `false`) (`backend/docs/ngay46-demo-noi-bo-sprint4.md`) |
| 51 | 1/25 test instrumented lỗi hiệu năng ở lần chạy đầu (179.5 ms) | Không sửa mã, không đổi ngưỡng; chạy lại khi máy yên: 25/25 đạt |
| 52 (S1) | Mở lại app sau khi tắt hẳn phải đăng nhập lại; `SyncWorker` chạy nền bỏ qua lượt đồng bộ vì không có `userId` trong RAM | `AuthManager` nạp token đã lưu khi khởi tạo; `MainActivity` mở thẳng `mainGraph` khi đã đăng nhập; kiểm tra lại trên emulator (`docs/SECURITY_REVIEW.md` mục 6) |
| 52 (S2) | `android:allowBackup="true"` cùng quy tắc sao lưu mẫu có thể đưa dữ liệu tài chính chưa mã hoá lên sao lưu hệ thống | Đặt `android:allowBackup="false"` trong `AndroidManifest.xml` |
| 53 | 2 test hiệu năng Room (`transactionList_5000Rows_sortedListUnder100ms`, `transactionList_filterByCategoryAndDateRange_under100ms`) vượt 100 ms ở cả 2 lần chạy | Không sửa mã, không đổi ngưỡng; xem Mục 4.2 và 4.3 |

## 10. Vấn đề còn tồn và giới hạn của việc kiểm thử

| Hạng mục | Tình trạng |
|---|---|
| Hiệu năng Room | Lần đo riêng Ngày 55: ĐẠT (3/3); lần chạy full cùng ngày: KHÔNG ĐẠT (2/3). Kết quả dao động giữa các lần chạy (Ngày 53 vượt ngưỡng), nguyên nhân chưa xác định; số liệu và đánh giá ở Mục 4 |
| Backlog bảo mật B1–B7 | Còn mở tính đến Ngày 53, chi tiết ở `docs/SECURITY_REVIEW.md` mục 6 |
| Lệch giao diện ghi nhận chưa sửa | N1–N7 trong `docs/UI6_DOI_CHIEU_MAN_LONG.md` (chờ quyết định, không phải test lỗi) |
| Test giao diện tự động | Chưa có (Espresso); giao diện kiểm thủ công |
| Kiểm tra khoá bí mật | Thực hiện trên mã nguồn và cấu hình build; chưa giải nén file APK để tìm chuỗi |
| Test backend | Chạy với dữ liệu giả lập; kết nối Postgres thật được kiểm bằng 3 script ở Mục 6.1 |
| Hiệu năng backend | Đo 1 lần ở Ngày 50, từ máy cá nhân tới Render (gồm độ trễ mạng); không phải load test |
| Phạm vi đo hiệu năng Room | Đo trên emulator, bản debug, chưa gồm thời gian vẽ giao diện; chưa đo trên máy thật |
| Thời gian huấn luyện lại | Đo từ máy cá nhân tới Supabase, chưa đo trực tiếp trên Render |
| Email đặt lại mật khẩu (TN-1) | Không đạt ngày 26/11/2026 vì email chỉ có liên kết, không có mã 6 chữ số (CXM-01, rủi ro R4); kế hoạch chạy lại TN1-M03 trên bản release ở DP-27-V1 |
| Đo OCR (CXM-07) | Số liệu ở Mục 12.3; 8 hoá đơn của Vương chưa có trong tệp kết quả |
| Kết quả thủ công TN-4, TN-6 | Chưa có kết quả TN4-M01..M04, TN6-M01..M05 trong kho mã tại DP-26 |
| Hồi quy còn lại | TN-6 trên bản release: ĐẠT (TN6-M01, TN6-M02 chạy bổ sung ngày 07/12/2026 ở DP-30-L2); TNX-R06: phần của Long đã chạy ở DP-28-L1 (05/12/2026), phần của Vương (DP-28-V1) chưa có biên bản trong kho mã |
| Phần DP-24-V1 của Vương | Chưa hợp nhất vào dev tại DP-26 (Vương chưa tới DP-24); chạy lại ở DP-27-L2 |
| Diễn tập demo trên dữ liệu thử (DP-29-L1) | Lần diễn tập DP-28-L1 (05/12/2026) chạy trên tài khoản thử chưa có bộ dữ liệu seed chuẩn (`seed_demo_data.py` báo `forbidden` ở `demo-cat-thu-cung`, `demo-cat-qua-tang`) nên các bước C3, C4, C5, B5, B7, B8b, B8c chưa kiểm tra được trên dữ liệu demo chuẩn; không phải lỗi mã, không chặn, không sửa |
| Nút Nhập nhanh (AI) khi mới tắt mạng (DP-29-L1) | Ở bước B10 của lần diễn tập DP-28-L1 (05/12/2026), nút chưa ẩn ngay trong 2 giây đầu sau khi tắt mạng; không chặn, không sửa |
| Kịch bản demo bước B9a (DP-29-V1) | Ghi nhận ở DP-28-V1 (12/12/2026): `docs/KICH_BAN_DEMO.md` B9a yêu cầu nhập "Số tiền đã tiết kiệm hiện tại" 5000000 nhưng form Thêm mục tiêu không hiện ô này (chỉ hiện khi sửa mục tiêu). Khi demo bỏ qua ô này, vẫn tạo được mục tiêu; không chặn, không sửa |

## 11. Kết luận

Ngày 02/11/2026 trên commit `ee8d8b1`, bộ test tự động gồm 817 test chạy như sau: unit test Android 409/409 đạt, test instrumented 27/29 đạt và Backend 379/379 đạt. Các trường hợp biên của Ngày 49 và của các Sprint trước (Mục 5) đều có test hoặc bằng chứng đạt. Đồng bộ dữ liệu đạt 35/35 case chức năng và 25/25 case phức tạp trên local và Render (Mục 6), hồi quy Sprint UI và bản release R8 đạt (Mục 7).

Hiệu năng Backend đạt (lần đo chậm nhất 2793.2 ms, dưới 3 giây). Hiệu năng Room ở lần đo riêng Ngày 55: ĐẠT, trung vị lớn nhất 82.9 ms, dưới 100 ms; tuy nhiên lần chạy full cùng ngày KHÔNG ĐẠT ở 2 phép đo (`getAll` 5.000 dòng 156.2 ms, lọc danh mục + khoảng ngày 161.7 ms), nên 2 test instrumented lỗi ở Mục 2. Kết quả Room dao động giữa các lần chạy (Ngày 53 vượt ngưỡng), số liệu và đánh giá ở Mục 4.

Ngày 06/12/2026 (DP-26) trên commit `dbfd0c4`, bộ test tự động gồm 957 test chạy như sau: unit test Android 529/529 đạt, test instrumented 35/35 đạt (gồm 3 test hiệu năng Room) và Backend 393/393 đạt. 38 ca thủ công và phép đo OCR của 6 tính năng bổ sung ghi ở Mục 12; các hạng mục chưa chạy hoặc chưa đạt nằm ở Mục 10.

## 12. Kiểm thử 6 tính năng bổ sung

Nguồn: `docs/DP_03_KE_HOACH_KIEM_THU.md` (mã test) và các tệp kết quả: `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md`, `docs/TN2_TN5_KET_QUA_XAC_MINH.md`, `docs/TN2_KET_QUA_DO_OCR.md`. Test thủ công không cộng vào số test tự động ở Mục 2.

### 12.1. Test tự động theo tính năng

Số hàm `@Test` của 6 tính năng, đếm theo mã test trong Javadoc (`TN<số>-U`, `TN<số>-I`); lần chạy ở Mục 2.

| Nhóm | Unit (kế hoạch DP_03) | Unit (thực tế) | Instrumented (kế hoạch) | Instrumented (thực tế) | Kết quả |
|---|---|---|---|---|---|
| TN-1 Quên và đổi mật khẩu | 15 | 16 | 0 | 0 | ĐẠT |
| TN-2 Quét hoá đơn | 24 | 24 | 2 | 2 | ĐẠT |
| TN-3 Nhắc nhở | 13 | 13 | 1 | 1 | ĐẠT |
| TN-4 So sánh chi tiêu và gợi ý ngân sách | 16 | 16 | 0 | 0 | ĐẠT |
| TN-5 Làm mới và đồng bộ | 9 | 9 | 1 | 1 | ĐẠT |
| TN-6 Gợi ý giao dịch định kỳ | 29 | 29 | 1 | 1 | ĐẠT |
| Dùng chung (TNX) | 8 | 8 | 1 | 1 | ĐẠT |
| **Tổng** | **114** | **115** | **6** | **6** | |

TN-1 thực tế nhiều hơn kế hoạch 1 hàm vì mã `TN1-U15` được viết thành 2 hàm (a) và (b) trong `ChangePasswordViewModelTest`.

Cột "Kết quả" là `ĐẠT` khi lần chạy ở Mục 2 không có test lỗi thuộc nhóm đó.

### 12.2. Kiểm thử thủ công (38 ca TN*-M)

| Nhóm | Số ca | Ngày chạy, người chạy | Kết quả | Nguồn |
|---|---|---|---|---|
| TN-1 (TN1-M01..M08) | 8 | 26/11/2026, Vương | 5 đạt; không đạt M01, M03, M04: email đặt lại mật khẩu chỉ có liên kết, không có mã 6 chữ số (khớp CXM-01, rủi ro R4) | `TN1_KET_QUA_XAC_MINH_SUPABASE.md` mục 8 |
| TN-2 (TN2-M01..M08) | 8 | 18/11/2026 (M01, M02, M05) và 26/11/2026 (M03, M04, M06, M07, M08), Long | 8 đạt | `TN2_TN5_KET_QUA_XAC_MINH.md` |
| TN-3 (TN3-M01..M08) | 8 | 01/12/2026, Long | 8 đạt | `TN2_TN5_KET_QUA_XAC_MINH.md` |
| TN-4 (TN4-M01..M04) | 4 | Chưa có | Chưa có kết quả trong kho mã tại DP-26 | `TN1_KET_QUA_XAC_MINH_SUPABASE.md` |
| TN-5 (TN5-M01..M05) | 5 | 26/11/2026, Long | 5 đạt | `TN2_TN5_KET_QUA_XAC_MINH.md` |
| TN-6 (TN6-M01..M05) | 5 | Chưa có | Chưa có kết quả trong kho mã tại DP-26 | `TN1_KET_QUA_XAC_MINH_SUPABASE.md` |

### 12.3. Đo OCR trên hoá đơn thật (TN2-Q01, CXM-07)

Nguồn: `docs/TN2_KET_QUA_DO_OCR.md` mục 3 và mục 4. Số liệu thô, không phải cam kết cho người dùng cuối và không đặt ngưỡng đạt hay không đạt. Số bên dưới là của n = 10 hoá đơn của Long (8 hoá đơn của Vương chưa có trong tệp kết quả).

| Chỉ tiêu | Số hoá đơn đúng | Số hoá đơn sai | Không đọc được hoặc không có | Tổng số hoá đơn đo |
|---|---|---|---|---|
| Tổng tiền | 7 | 2 | 1 | 10 |
| Ngày | 3 | 0 | 7 | 10 |
| Tên cửa hàng (đúng) | 1 | 8 | 1 | 10 |
| Tên cửa hàng (chấp nhận được) | 2 | 7 | 1 | 10 |
| Dấu tiếng Việt (giữ) | 5 | 0 | 5 | 10 |
| Có cảnh báo chưa chắc chắn | 3 | 7 | — | 10 |

Thời gian từ lúc chọn ảnh đến lúc form Thêm giao dịch mở: nhỏ nhất 4.75 giây, lớn nhất 17.34 giây, trung vị 10.16 giây (10 giá trị, không gồm lần quét đầu sau khi cài). Quy ước xếp cột và lỗi điển hình theo nhóm hoá đơn ở tệp nguồn. CXM-07 còn mở.

### 12.4. Hồi quy (TNX-R01..R06)

| Mã | Nội dung | Kết quả | Ghi chú |
|---|---|---|---|
| TNX-R01 | Unit test Android | 529 test, 0 lỗi, ĐẠT (DP-26, 06/12/2026) | Mục 2 |
| TNX-R02 | Test instrumented | 35 test, 0 lỗi, ĐẠT (gồm 3 test hiệu năng Room, DP-26, 06/12/2026) | Mục 2 và Mục 4 |
| TNX-R03 | Backend pytest | 393 test, 0 lỗi, ĐẠT (DP-26, 06/12/2026) | Mục 2 |
| TNX-R04 | Build release R8 và 6 tính năng | Lần 1 (DP-23-L1, 03/12/2026): ĐẠT sau khi thêm 3 dòng `-keep` cho `CommonComponentRegistrar`, `TextRegistrar`, `VisionCommonRegistrar` trong `proguard-rules.pro`. DP-25-V1: chưa có biên bản trong kho mã. Lần cuối (DP-27-L1, 05/12/2026): ĐẠT, `assembleRelease` thành công, ca chính của TN-2, TN-3, TN-5 đạt; TN-1 (TN1-M07, phần R8 của TN1-M03) và TN-4 (TN4-M01, TN4-M03) đạt; TN-6 (TN6-M01, TN6-M02 chạy bổ sung ngày 07/12/2026 ở DP-30-L2: ĐẠT), không có lỗi R8 trong logcat | `TN2_TN5_KET_QUA_XAC_MINH.md` mục "Kết quả build release R8 lần 1" và mục "Kết quả build release R8 lần cuối và hồi quy luồng cốt lõi" |
| TNX-R05 | Hồi quy luồng cốt lõi | ĐẠT (DP-27-L1, 05/12/2026): đăng ký, đăng nhập, thêm/sửa/xoá giao dịch, ngân sách, mục tiêu, đồng bộ, đăng xuất theo Master Plan 18.5 chạy đúng, không crash | `TN2_TN5_KET_QUA_XAC_MINH.md` mục "Kết quả build release R8 lần cuối và hồi quy luồng cốt lõi" |
| TNX-R06 | Diễn tập demo | Phần của Long (DP-28-L1, 05/12/2026): ĐẠT, chạy trọn `docs/KICH_BAN_DEMO.md` một lần trên bản release, không có lỗi chặn; phần của Vương (DP-28-V1): chưa có biên bản trong kho mã | `TN2_TN5_KET_QUA_XAC_MINH.md` mục "Kết quả diễn tập demo (DP-28-L1, TNX-R06)" |