# Kết quả xác minh kỹ thuật TN-2, TN-3, TN-5

**Người thực hiện:** Nguyễn Phi Long
**Ngày chạy:** 13/11/2026
**Thiết bị:** Pixel 6 Pro (AVD), Android 12


## CXM-08. Mô hình ML Kit qua Google Play services: lần quét đầu khi offline

**Ngày chạy:** 18/11/2026
**Thiết bị:** Samsung A15, Android 16

Cách làm: gỡ app, cài lại bản debug, đăng nhập khi có mạng, bật chế độ máy bay, quét một ảnh hoá đơn bằng "Chọn từ thư viện"; sau đó bật mạng và quét lại cùng ảnh.

- Google Play services trên thiết bị: Có; app Play Store: Có.
- Trước lần quét này, thiết bị đã từng quét hoá đơn bằng ML Kit: Chưa.
- Lần quét đầu khi offline: Hiện form trống, không có điền gì cả.
- Thông báo hiện ra khi mô hình chưa sẵn sàng (nguyên văn): Số tiền chưa chắc chắn, vui lòng kiểm tra; nút "Nhập tay": Có.
- Quét lại cùng ảnh khi có mạng: Hiện form trống, không có điền gì cả.
- Kết luận theo quan sát: Không rõ.

## CXM-09. Chụp bằng Intent hệ thống có cần quyền CAMERA khi Manifest không khai báo

**Ngày chạy:** 18/11/2026
**Thiết bị:** Samsung A15; máy thật

- Manifest: có `uses-feature android.hardware.camera required=false`, không có `uses-permission CAMERA`.
- Bấm "Chụp ảnh": ứng dụng máy ảnh hệ thống có mở; không có hộp thoại xin quyền CAMERA.
- Chụp xong quay về Plix: Có chạy đọc ảnh và hiện ra form trống chưa điền gì cả.
- Kết luận theo quan sát: Không cần quyền CAMERA.

## CXM-10. Phiên bản thư viện giải quyết được

Lệnh: `gradlew.bat :app:dependencies --configuration debugRuntimeClasspath` (trong `android`). Cột "Giải quyết thành" là phiên bản cuối cùng trong cây phụ thuộc (số sau `->` nếu có).

| Thư viện | Khai báo | Giải quyết thành | Kết luận |
|---|---|---|---|
| `com.google.android.gms:play-services-mlkit-text-recognition` | 19.0.2 | 19.0.2 | Giải quyết được |
| `androidx.swiperefreshlayout:swiperefreshlayout` | 1.2.0 | 1.2.0 | Giải quyết được |
| `androidx.lifecycle:lifecycle-process` | 2.8.7 | 2.9.0 | Giải quyết được (Gradle tự nâng từ 2.8.7 lên 2.9.0 vì thư viện khác yêu cầu) |
| `androidx.activity:activity` | không khai báo riêng | 1.8.0 | Ghi nhận |
| `androidx.core:core` | không khai báo riêng | 1.16.0 | Ghi nhận |

- `ActivityResultContracts.PickVisualMedia` và `TakePicture` có trong `androidx.activity` 1.8.0: Có.
- Build debug (`assembleDebug`) sau khi thêm 3 thư viện: BUILD SUCCESSFUL.
- Mở app sau khi thêm 3 thư viện: mở được, không crash.
- Phiên bản thay thế: Không có.

## CXM-11. Nhắc nhở bằng WorkManager trễ bao nhiêu trong điều kiện thường và trong Doze

**Ngày chạy:** 01/12/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`), Android 10 (emulator)

Cách làm: bật "Nhắc ghi chép hằng ngày", đặt giờ bằng giờ máy cộng 2 phút, ra màn hình chính và chờ; giờ thông báo lấy từ dòng `Worker result SUCCESS` của `DailyReminderWorker` trong logcat (`adb logcat -v time WM-WorkerWrapper:I *:S`). Doze: `adb shell dumpsys deviceidle force-idle`, đặt giờ nhắc trong lúc idle, rồi `adb shell dumpsys deviceidle unforce`.

- Điều kiện thường (TN3-M01): giờ đặt 11:35:00; thông báo xuất hiện lúc 11:35:00 (`11:35:00.465`); độ trễ đo được: 0 giây (0,465 giây).
- Lệnh `force-idle` trả về (nguyên văn): `Now forced in to deep idle mode`.
- Doze (TN3-M02): giờ đặt 11:53:00; `dumpsys deviceidle get deep` trả về: `IDLE`; trong lúc idle, thông báo: hiện lúc 11:53:00 (`11:53:00.633`); sau `unforce`: thông báo đã hiện trước đó trong lúc `IDLE` (lệnh `unforce` trả về `Light state: ACTIVE, deep state: ACTIVE`); app không văng: Có.
- Kết luận theo quan sát: trên Pixel 4 AVD Android 10, điều kiện thường trễ 0 giây (0,465 giây); trong trạng thái ép Doze (`IDLE`) trên emulator này thông báo vẫn chạy đúng lúc 11:53:00 (trễ 0,633 giây).

## CXM-12. Kiểu `Theme_Plix_DatePicker` áp dụng cho `TimePickerDialog`

**Ngày chạy:** 28/11/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`), Android 10

Cách làm: Cài đặt, bật "Nhắc ghi chép hằng ngày", chạm giờ để mở `TimePickerDialog` (`is24HourView = true`, kiểu `R.style.Theme_Plix_DatePicker`).

- Hộp thoại mở được, không văng: Có.
- Dạng 24 giờ (không có AM/PM): Có (hiển thị `20:00` / `07:30`, vòng ngoài `1–12` và vòng trong `13–23, 00`, không có AM/PM).
- Màu vòng chọn giờ và kim đồng hồ: Màu xanh lục primary `#0C7968` đúng theo `@color/primary` (nền phần tiêu đề giờ, vòng tròn chọn số và kim đồng hồ đều dùng `#0C7968`, chữ số đang chọn màu trắng).
- Nút xác nhận và huỷ (nhãn nguyên văn: `Cancel` và `OK`): Chữ màu xanh lục primary `#0C7968`, kiểu chữ đậm và giữ nguyên chữ thường/hoa không ép viết hoa toàn bộ (`Cancel`, `OK`), khớp với `Widget.Plix.DatePicker.Button` (`TextAppearance.Plix.Button`).
- Chọn giờ xong hiện đúng `HH:mm`: Có (chọn `07:30` và bấm `OK` hiển thị đúng `07:30` ở `textReminderDailyTime`).
- Kết luận theo quan sát: Hiển thị đúng token màu.

## CXM-13. Xếp lượt kế tiếp bằng REPLACE từ bên trong chính Worker đang chạy

**Ngày chạy:** 27/11/2026
**Nguồn:** developer.android.com, trang "Managing work" (`/develop/background-work/background-tasks/persistent/how-to/manage-work`), các phần "Conflict resolution policy" và "Stop a running Worker".

- `ExistingWorkPolicy.REPLACE`: thay công việc hiện có bằng công việc mới và huỷ công việc hiện có.
- Khi enqueue `WorkRequest` mới với `REPLACE` cho unique work, `WorkRequest` cũ lập tức bị coi là đã huỷ; Worker đang chạy bị dừng và `Result` của nó bị WorkManager bỏ qua.
- Trang không có câu nào nêu trường hợp gọi `enqueueUniqueWork(REPLACE)` từ bên trong chính Worker cùng tên, nên không xác nhận được lượt mới có được giữ lại hay không.
- Kết luận theo tài liệu: Không xác nhận được.
- Cách xử lý đã chọn (theo DP_04 DP-17-L1 việc 5 và DP_02 mục 3.1): dùng hai tên xen kẽ `reminder_daily` và `reminder_daily_alt`; lượt kế tiếp luôn xếp ở tên khác với lượt đang chạy, chọn theo ngày chẵn/lẻ của lần nhắc kế tiếp.
- Kiểm chứng thực tế (thiết bị: Pixel 4 AVD Android 10 `emulator-5554`, bản build debug nhánh `dp/long`): đặt giờ nhắc cách thời điểm mở app 2 phút (khởi động lúc 13:51, giờ đích 13:53), thông báo "Nhắc ghi chép" ("Hôm nay bạn đã ghi chi tiêu chưa?", icon `ic_stat_reminder`, chạm mở `MainActivity`) hiện lúc 13:53: Có.
- Trạng thái WorkManager (`androidx.work.workdb` bảng `WorkSpec`/`WorkName`) sau khi thông báo hiện (13:53:01.788): lượt vừa chạy (`reminder_daily_alt`) Succeeded (`state = 2`); lượt mới cho ngày kế tiếp (`reminder_daily`, `initial_delay = 86398279 ms`) Enqueued (`state = 0`): Có.
- Đăng xuất: lượt đang chờ (`reminder_daily`) chuyển sang Cancelled (`state = 5`): Có.
- Mở rộng ở DP-18-L1: nhắc định kỳ và mục tiêu (`reminder_due`) cũng dùng hai tên xen kẽ `reminder_due` và `reminder_due_alt` theo ngày chẵn/lẻ của lần nhắc kế tiếp, và `ReminderSchedulerImpl.applyForCurrentUser` không huỷ trước khi xếp, để lời gọi trong `PlixApplication.onCreate` không huỷ lượt đang tới giờ chạy khi WorkManager khởi động lại tiến trình. Khi đổi giờ nhắc, `ReminderSettingsViewModel.setDailyTime` gọi `cancelDaily()` trước `applyForCurrentUser()`.


## Kết quả test thủ công quét hoá đơn (DP-8-L2)

**Ngày chạy:** 18/11/2026
**Thiết bị:** Samsung A15

| Mã | Kết quả | Ghi chú |
|---|---|---|
| TN2-M01 | Đạt | camera hệ thống mở; không có hộp thoại xin quyền CAMERA |
| TN2-M02 | Đạt | không xin quyền đọc ảnh; ảnh gốc còn nguyên |
| TN2-M05 | Đạt | tình huống 1: rỗng; tình huống 2: rỗng; tình huống 3: rỗng |

### Lỗi tìm thấy (DP-8-L2)

- Không có lỗi mới.


## Kết quả test thủ công TN-5 (DP-13-L1)

**Ngày chạy:** 26/11/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`, Android 10); máy thứ hai do thành viên tạo dữ liệu trên tài khoản A
**Bản build:** debug, nhánh dp/long

| Mã | Kết quả | Ghi chú |
|---|---|---|
| TN5-M01 | Đạt | Trang chủ: Snackbar 'Đã đồng bộ', `SyncWorker: Đồng bộ xong`; Giao dịch: Snackbar 'Đã đồng bộ', `SyncWorker: Đồng bộ xong`; Ngân sách: Snackbar 'Đã đồng bộ', `SyncWorker: Đồng bộ xong` và số 'Đã chi' cập nhật lên `2.840.499đ` sau khi đồng bộ 2 giao dịch mới (`Dp13 m01 lan 1`, `Dp13 m01 lan 2`); Mục tiêu: Snackbar 'Đã đồng bộ', `SyncWorker: Đồng bộ xong`; Thống kê: không có `swipeRefresh`, kéo xuống không kích hoạt đồng bộ và không hiện Snackbar (vòng quay hiển thị rất ngắn khi đồng bộ xong nhanh) |
| TN5-M02 | Đạt | Máy bay: Snackbar `'Không có mạng, dữ liệu sẽ đồng bộ khi có mạng'`, vòng quay tắt ngay không quay mãi; danh sách đã cuộn (Giao dịch): chỉ cuộn nội dung (`01/11/2026` di chuyển trong danh sách), không kích hoạt `SyncWorker` và không hiện Snackbar |
| TN5-M03 | Đạt | Mốc đầu `T0 = 15:17 26/11/2026`. Lần 1 (92 giây nền): có đồng bộ tự động (bằng chứng: hộp thoại hiện `'Đang đồng bộ dữ liệu lên máy chủ...'`, logcat `SyncWorker: Đồng bộ xong`, mốc đổi thành `15:19 26/11/2026`); lần 2 (20 giây nền ngay sau đó): không kích hoạt `SyncWorker` trong 10 giây, mốc giữ `15:19 26/11/2026`; xoay màn hình (sau hơn 70 giây ở foreground, xoay ngang/dọc 2 lần): không kích hoạt `SyncWorker` trong 10 giây, mốc giữ `15:19 26/11/2026` |
| TN5-M04 | Đạt | IDLE: `'Không có lỗi đồng bộ. Các thay đổi trên máy sẽ tự được gửi lên máy chủ khi có mạng.'` + `'Đồng bộ lần cuối: 15:11 26/11/2026'` (cùng các mốc `15:17`, `15:19`, `17:45`); SYNCING: `'Đang đồng bộ dữ liệu lên máy chủ...'` + `'Đồng bộ lần cuối: chưa có'` (lần đăng nhập đầu); ERROR (sau khi Suspend Render): `'Đồng bộ thất bại: Máy chủ phản hồi lỗi (mã 503). Dữ liệu vẫn an toàn trên máy - Plix sẽ tự thử lại khi có thể.'` + `'Đồng bộ lần cuối: 17:45 26/11/2026'` (không ghi đè mốc thành công); tài khoản B mới (khi server đang Suspend): `'Đồng bộ lần cuối: chưa có'` |
| TN5-M05 | Đạt | D1 (còn pending, có mạng): đăng xuất về màn Đăng nhập không hiện hộp thoại, đăng nhập lại A vẫn còn giao dịch `DP13 M05 D1`; D2 (offline): hộp thoại `'Còn dữ liệu chưa đồng bộ'` hiện `N=1` (`'Bạn có 1 thay đổi chưa đồng bộ lên cloud...'`), Back và chạm ngoài không đóng được, chọn Huỷ vẫn ở Cài đặt và còn `DP13 M05 D2`, chọn Vẫn đăng xuất về màn Đăng nhập và đăng nhập lại A thì `DP13 M05 D2` không còn; D3 (kéo làm mới rồi bấm Đăng xuất ngay): không văng hay treo, đồng bộ kịp và thoát về màn Đăng nhập; sau đăng xuất/đăng nhập lại A khi server đang Suspend: `'Đồng bộ lần cuối: chưa có'` |

### Lỗi tìm thấy (DP-13-L1)

- Không có lỗi mới. (Ghi chú hành vi đã biết theo DP_02 mục 6.7: ở lần kéo làm mới ngay sau khi Render vừa Resume trong lúc `SyncWorker` trước đó đang chờ retry sau lỗi 503, app hiện Snackbar `'Không thể đồng bộ lúc này, thử lại sau'`.)


## Kết quả tích hợp quét hoá đơn với form có prefill (DP-13-L2)

**Ngày chạy:** 26/11/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`, Android 10)
**Bản build:** debug, nhánh dp/long đã gộp `dev` có `DP-7-V2`

| Mã | Kết quả | Ghi chú |
|---|---|---|
| TN2-M03 | Đạt | Offline (chờ `NetworkObserver` chuyển offline, `cardFabQuickAdd` ẩn, `cardFabScanReceipt` vẫn hiện), HD1 (`hd1.png` qua Chọn từ thư viện): số tiền `135.000`, ngày `08/11/2026`, ghi chú `HIGHLANDS COFFEE`; khối gợi ý danh mục: không có; chọn tay danh mục `Di chuyển` và lưu: được, hiện trong Giao dịch (đã xoá giao dịch thử sau khi kiểm tra). Lưu ý: nếu vừa bật máy bay <3 giây trước khi `NetworkObserver` nhận `onLost()`, form vẫn kịp gọi `/categorize` và hiện `'Không lấy được gợi ý, nhập tay'` |
| TN2-M04 | Đạt | Online, HD1 (`hd1.png` qua Chọn từ thư viện): form điền sẵn `135.000`, `08/11/2026`, `HIGHLANDS COFFEE`, loại Chi tiêu; gợi ý danh mục hiện sau ~500 ms là `'Độ tin cậy thấp · 20%'` (`sys_an_uong`) kèm `'Vui lòng kiểm tra lại danh mục.'`; Back không lưu thì danh sách không có giao dịch mới |
| TN2-M06 | Đạt | Kiểm tra trên Android Studio Network Inspector khi quét online HD1: số request `categorize`: 1 (`POST https://plix-7jfp.onrender.com/api/v1/categorize`, 27 bytes); thân request chỉ có `{"note":"HIGHLANDS COFFEE"}`: Có; request mang ảnh hoặc `parse-nl`: Không có (chỉ có 1 request telemetry nội bộ `datatransport/2.3.3` tới `firebaselogging.googleapis.com` của Google Play services/ML Kit) |
| TN2-M07 | Đạt | HD4 (`hd4.png` qua Chọn từ thư viện): số tiền `45.000`, ngày hôm nay `26/11/2026`, ghi chú `QUAN COM TAM`; Snackbar cảnh báo nguyên văn: `'Số tiền chưa chắc chắn, vui lòng kiểm tra'`; Back không lưu |
| TN2-M08 | Đạt | Chụp ảnh + `adb shell am kill com.longvuong.plix` (dừng PID 4161) rồi xác nhận ảnh: Plix khởi tạo lại tiến trình (PID 10133), không văng, quay về màn `Quét hoá đơn` (hiện `'Không có kết nối mạng'` và nút `'Nhập tay'`); `cache/receipts` sau `am force-stop` và mở lại app: rỗng |

### Lỗi tìm thấy (DP-13-L2)

- Không có lỗi mới.


## Kết quả test thủ công TN-3 (DP-20-L1)

**Ngày chạy:** 01/12/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`), Android 10
**Bản build:** debug, nhánh dp/long

| Mã | Kết quả | Ghi chú |
|---|---|---|
| TN3-M01 | Đạt | giờ đặt 11:35:00, thông báo 11:35:00 (11:35:00.465, độ trễ 0 giây); tiêu đề `Nhắc ghi chép`, nội dung `Hôm nay bạn đã ghi chi tiêu chưa?`; chạm thông báo mở được Plix: Có |
| TN3-M02 | Đạt | `force-idle` trả về `Now forced in to deep idle mode`, `get deep` trả về `IDLE`, giờ đặt 11:53:00, thông báo hiện trong lúc idle lúc 11:53:00 (`11:53:00.633`), sau `unforce` mở lại Plix; không văng: Có |
| TN3-M03 | Đạt | tắt thông báo của Plix trong cài đặt hệ thống: banner `Plix chưa được cấp quyền hiển thị thông báo...` hiện ở Cài đặt: Có; bật nhắc, đặt giờ 12:00:00, chờ qua giờ: không có thông báo: Có (`DailyReminderWorker` chạy lúc `12:00:00.697` nhưng không phát thông báo); không văng: Có; hộp thoại xin quyền hiện ra (nếu có): không có (Android 10); sau khi bật lại quyền, banner biến mất: Có |
| TN3-M04 | Đạt | bật, đặt giờ 12:04:00 rồi tắt ngay; chờ qua giờ: không có thông báo: Có; logcat không có dòng `DailyReminderWorker` mới: Có |
| TN3-M05 | Đạt | A bật 3 công tắc (nhắc hằng ngày 12:10:00) rồi đăng xuất; B: 3 công tắc tắt Có; chờ qua 12:10:00: không có thông báo Có; đăng nhập lại A: 3 công tắc tắt Có |
| TN3-M06 | Đạt | mẫu `MONTHLY:2` (nhập trên máy 450.009đ), ghi chú `Tien net thu nhac`; ép chạy `DueReminderWorker` bằng `adb shell cmd jobscheduler run -f com.longvuong.plix 144` (`Running job [FORCED]`); thông báo nguyên văn: `Nhắc giao dịch định kỳ` / `Ngày mai đến hạn giao dịch định kỳ: Tien net thu nhac 450.009đ` |
| TN3-M07 | Đạt | mục tiêu hạn sau 7 ngày (`08/12/2026`), ép chạy `jobId` 147: thông báo nguyên văn `Mục tiêu "Thu nhac muc tieu" còn 7 ngày đến hạn`; sau khi sửa số tiền đã tiết kiệm bằng số tiền mục tiêu (`10.000.000đ`) và ép chạy lại (`jobId` 148, 152): không có thông báo mới: Có |
| TN3-M08 | Đạt | Cài đặt, nhóm Nhắc nhở hiện dòng nguyên văn: `Giờ nhắc có thể trễ vài phút tuỳ hệ thống.` |

### Lỗi tìm thấy (DP-20-L1)

- Không có lỗi mới.


## Kết quả build release R8 lần 1 (DP-23-L1, TNX-R04)

**Ngày chạy:** 03/12/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`), Android 10
**Bản build:** release (`assembleRelease`, `isMinifyEnabled = true`), nhánh dp/long, commit `01a1901`

| Mã | Kết quả | Ghi chú |
|---|---|---|
| assembleRelease | Đạt | `BUILD SUCCESSFUL`; đã thêm 3 dòng `-keep` cho `<init>()` của `CommonComponentRegistrar`, `TextRegistrar`, `VisionCommonRegistrar` trong `android/app/proguard-rules.pro` sau khi lần chạy đầu gặp `NoSuchMethodException` ở `ComponentDiscovery` khi mở Quét hoá đơn |
| Quét hoá đơn (như TN2-M04, ML Kit) | Đạt | Chọn từ thư viện (`hd1.png`): điền sẵn `135.000`, `08/11/2026`, `HIGHLANDS COFFEE`, loại Chi tiêu, hiện gợi ý danh mục (`Độ tin cậy thấp · 20%`), không lưu; bấm Chụp ảnh: mở `com.android.camera2/com.android.camera.CaptureActivity` (app Camera2 của emulator tự văng `NullPointerException`, Plix không văng) |
| Nhắc hằng ngày (như TN3-M01, `DailyReminderWorker`) | Đạt | Đặt `08:07`, `DailyReminderWorker` chạy và hiện thông báo `Nhắc ghi chép` / `Hôm nay bạn đã ghi chi tiêu chưa?` lúc `08:07:01`; chạm thông báo mở được Plix |
| Nhắc định kỳ (như TN3-M06, `DueReminderWorker`) | Đạt | Giao dịch `Test nhac R8` (`45.000`, lặp ngày 4), ép chạy `jobId 13`: thông báo `Nhắc giao dịch định kỳ` / `Ngày mai đến hạn giao dịch định kỳ: Test nhac R8 45.000đ` |
| Kéo để làm mới (như TN5-M01, `SwipeRefreshLayout`) | Đạt | Trang chủ: kéo xuống kích hoạt `SyncWorker` (`Worker result SUCCESS`), cập nhật mốc đồng bộ `08:12 03/12/2026` |
| Về foreground (như lần 1 TN5-M03, `ForegroundSyncObserver`) | Đạt | Đưa app xuống nền 95 giây rồi mở lại: mốc `Đồng bộ lần cuối` đổi từ `08:12 03/12/2026` sang `08:14 03/12/2026` |
| Quét logcat | Đạt | Không có `FATAL EXCEPTION`, `ClassNotFoundException`, `NoSuchMethodException` hay `GlobalExceptionHandler` của `com.longvuong.plix` sau khi thêm rule R8 |

### Lỗi tìm thấy (DP-23-L1)

- Lỗi R8 ở lần chạy đầu: `ComponentDiscovery` báo `NoSuchMethodException` cho `CommonComponentRegistrar.<init>()`, `TextRegistrar.<init>()`, `VisionCommonRegistrar.<init>()`, gây `NullPointerException` trong `MlKitReceiptOcrEngine.<init>` khi mở Quét hoá đơn. Đã xử lý bằng cách thêm 3 dòng `-keep` tối thiểu vào `android/app/proguard-rules.pro` (`01a1901`), build lại và chạy đạt toàn bộ các ca trên.


## Kết quả build release R8 lần cuối và hồi quy luồng cốt lõi (DP-27-L1, TNX-R04, TNX-R05)

**Ngày chạy:** 05/12/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`), Android 10
**Bản build:** release (`assembleRelease`, `isMinifyEnabled = true`), nhánh `dp/long` đã gộp `dev`, commit `f474e37`

| Hạng mục | Kết quả | Ghi chú |
|---|---|---|
| assembleRelease | Đạt | `BUILD SUCCESSFUL`; `app-release.apk` (6.083.009 byte, đã ký) và `mapping.txt` (34.289.296 byte) có; `adb shell run-as com.longvuong.plix` báo `run-as: package not debuggable: com.longvuong.plix` |

### TNX-R04: 6 tính năng trên bản release

| Mã | Kết quả | Ghi chú |
|---|---|---|
| TN2-M04 (quét hoá đơn, ML Kit) | Đạt | Chọn `hd1.png` từ thư viện: form mở sẵn `135.000`, `08/11/2026`, `HIGHLANDS COFFEE`, loại Chi tiêu, khối gợi ý danh mục `Độ tin cậy thấp · 20%` / `Vui lòng kiểm tra lại danh mục.`; không lưu, bấm Back. Bấm Chụp ảnh: mở `com.android.camera2/com.android.camera.CaptureActivity`, Plix không văng |
| TN3-M01 (nhắc hằng ngày) | Đạt | Giờ đặt `14:26`, `DailyReminderWorker` chạy lúc `14:26:01.181` (`Worker result SUCCESS`), thông báo `Nhắc ghi chép` / `Hôm nay bạn đã ghi chi tiêu chưa?`; chạm thông báo mở được Plix |
| TN3-M06 (nhắc định kỳ) | Đạt | Giao dịch `Test nhac R05` (`45.000`, lặp ngày 6), ép chạy `jobId 10` (`DueReminderWorker`): thông báo nguyên văn `Nhắc giao dịch định kỳ` / `Ngày mai đến hạn giao dịch định kỳ: Test nhac R05 45.000đ` |
| TN5-M01 (kéo để làm mới) | Đạt | Trang chủ (khi có giao dịch để `ScrollView` hiển thị): kéo từ trên xuống hiện Snackbar `Đã đồng bộ`; mốc `Đồng bộ lần cuối` đổi từ `14:33 05/12/2026` sang `14:34 05/12/2026` |
| TN5-M03 lần 1 (về foreground) | Đạt | Đưa app xuống nền 96 giây (`14:34:52` → mở lại), hộp thoại hiện `Đang đồng bộ dữ liệu lên máy chủ...`, sau đó mốc `Đồng bộ lần cuối` đổi từ `14:34 05/12/2026` sang `14:36 05/12/2026` |
| TN1-M07 (đổi mật khẩu) | Đạt | Nhập sai mật khẩu hiện tại báo `Email hoặc mật khẩu không đúng`; nhập đúng mật khẩu hiện tại đổi thành công, vẫn đang đăng nhập và đăng nhập lại bằng mật khẩu mới vào được Trang chủ |
| TN1-M03 (phần R8: mã sai) | Đạt (phần R8) | Nhập email chưa đăng ký `khongco-r05@gmail.com` chuyển sang bước 2 bình thường; nhập mã `000000` báo nguyên văn `Mã xác nhận không đúng hoặc đã hết hạn`, không crash. Phần nhận mã thật: chưa chạy ở DP-27-L1, lý do cấu hình email Supabase chỉ gửi liên kết (CXM-01), Vương chạy ở DP-27-V1 |
| TN4-M01 (thẻ so sánh) | Đạt | Trên dữ liệu thử D (tính tay 01–05/12 là `300.000`, 01–05/11 là `660.000`, chênh `-360.000`): thẻ hiện `Từ 01 đến 05/12 so với 01 đến 05/11`, `-360.000đ (-55%)`, `Giải trí -260.000đ (-100%)`, `Ăn uống -100.000đ (-25%)`, và `Thống kê từ dữ liệu của bạn, không phải AI`; bật chế độ máy bay mở lại vẫn hiển thị |
| TN4-M03 (chip gợi ý hạn mức) | Đạt | Thêm ngân sách tổng hiện nguyên văn `Trung bình 3 tháng gần nhất: 393.000đ (thống kê, không phải AI)` (trung bình 260k + 260k + 660k) kèm chip `Dùng số này`; bấm chip điền `393.000`, bấm Back không lưu thì danh sách vẫn `Chưa có ngân sách` |
| TN6-M01 (chấp nhận gợi ý) | Đạt | Chạy bổ sung trên bản release ngày 07/12/2026 (DP-30-L2) với 3 giao dịch Netflix `260.000` (Giải trí, ngày 5 các tháng 09, 10, 11/2026): thẻ `Netflix: 3 tháng liên tiếp, khoảng 260.000đ vào ngày 5` hiện trên Trang chủ; bấm `Tạo`, form mở sẵn loại `Chi tiêu`, số tiền `260.000`, danh mục `Giải trí`, ghi chú `Netflix`, công tắc định kỳ `ON`, dòng `Lặp lại vào ngày 5 hằng tháng`; bấm `Lưu giao dịch` lưu thành công và thẻ gợi ý biến mất |
| TN6-M02 (bỏ qua, đa tài khoản) | Đạt | Chạy bổ sung trên bản release ngày 07/12/2026 (DP-30-L2): bấm `Bỏ qua` trên tài khoản A thì thẻ ẩn ngay và không hiện lại sau khi đóng/mở lại app; đăng nhập tài khoản B cùng dữ liệu vẫn thấy thẻ; đăng xuất B và đăng nhập lại tài khoản A thấy lại thẻ |
| Quét logcat | Đạt | Không có `FATAL EXCEPTION`, `ClassNotFoundException`, `NoSuchMethodException` hay `GlobalExceptionHandler` của `com.longvuong.plix` trong cả phần của Long và phần của Vương |

### TNX-R05: hồi quy luồng cốt lõi

| Bước | Kết quả | Ghi chú |
|---|---|---|
| Đăng ký (5.1) | Đạt | Đăng ký tài khoản thử A vào thẳng Trang chủ |
| Đăng xuất không hộp thoại, đăng nhập lại (5.2) | Đạt | Đăng xuất không hiện hộp thoại, đăng nhập lại vào Trang chủ |
| Giao dịch thêm, sửa, xoá (5.3) | Đạt | Thêm `45.000`, sửa thành `50.000` (hiển thị `-50.000đ`), xoá qua hộp thoại `Xoá giao dịch?` biến mất khỏi danh sách |
| Ngân sách tạo, sửa, xoá (5.4) | Đạt | Tạo ngân sách tổng `5.000.000đ` (hiện thanh tiến độ `6%`), sửa thành `6.000.000đ`, xoá về `Chưa có ngân sách` |
| Mục tiêu tạo, sửa, xoá (5.5) | Đạt | Tạo `Test R05` (`0đ / 2.000.000đ`, hạn `05/12/2027`), sửa đã tiết kiệm thành `800.000đ` (`800.000đ / 2.000.000đ`), xoá về `Chưa có mục tiêu tiết kiệm` |
| Đồng bộ: dữ liệu còn sau đăng xuất và đăng nhập lại (5.6) | Đạt | Thêm `R05 SYNC` (`12.000đ`), `SyncWorker` chạy `SUCCESS`, đăng xuất không hộp thoại và đăng nhập lại thấy `R05 SYNC · 05/12/2026` vẫn còn |
| Đăng xuất khi còn dữ liệu chờ, Master Plan 18.5 (5.7) | Đạt | Bật chế độ máy bay, thêm `R05 PENDING` (`13.000đ`); Đăng xuất hiện hộp thoại `Còn dữ liệu chưa đồng bộ` (`Bạn có 1 thay đổi chưa đồng bộ lên cloud...`), Back không đóng được; chọn `Huỷ, để tôi thử lại sau` giữ `R05 PENDING`; chọn `Vẫn đăng xuất (mất thay đổi chưa đồng bộ)`, tắt máy bay đăng nhập lại thì `R05 PENDING` mất, `R05 SYNC` còn |
| Quét logcat | Đạt | Không có `FATAL EXCEPTION`, `ClassNotFoundException`, `NoSuchMethodException` hay `GlobalExceptionHandler` của `com.longvuong.plix` |

### Lỗi tìm thấy (DP-27-L1)

- Không có lỗi mới. Ghi nhận trạng thái: `RecurringSuggestionViewModel` (TN-6) chưa được nối vào Trang chủ trong `dev` tại commit `f474e37` (sẽ chạy ở DP-27-L2 sau khi hợp nhất).

## Kết quả diễn tập demo (DP-28-L1, TNX-R06)

**Ngày chạy:** 05/12/2026
**Thiết bị:** Pixel 4 (AVD `emulator-5554`), Android 10 (dùng **Chọn từ thư viện** với ảnh `hd1.png` thay cho **Chụp ảnh** ở B6a vì emulator không có camera thật)
**Bản build:** release (`assembleRelease`, `isMinifyEnabled = true`), nhánh `dp/long` đã gộp `dev`, commit `1515b5f`
**Người chạy:** Nguyễn Phi Long, một mình, theo `docs/KICH_BAN_DEMO.md`

| Bước | Thời gian (giây) | Kết quả | Ghi chú |
|---|---|---|---|
| C1 đến C8 (chuẩn bị) | — | Đạt phần chuẩn bị kỹ thuật | `C1` `/health` trả `{"status":"OK","database":"connected"}`; `C2` Trang chủ có dữ liệu; `C7` ML Kit quét được ảnh từ thư viện; `C8` quyền thông báo bật và 3 công tắc Nhắc nhở tắt. `C3`, `C4`, `C5` không khớp tài khoản demo seed do dùng tài khoản thử sẵn có (`seed_demo_data.py` báo `forbidden` ở `demo-cat-thu-cung`, `demo-cat-qua-tang`) |
| B1 | 1 | Đạt | Trang chủ hiển thị Thu nhập `0đ`, Chi tiêu `100.000đ`, Ngân sách tháng này và Giao dịch gần đây |
| B2 | 5 | Đạt (lọc từ khoá) | Tìm `Dp13` lọc đúng các giao dịch có ghi chú chứa `Dp13`/`DP13` (tài khoản thử không có giao dịch `cà phê` từ seed) |
| B3 | 12 | Đạt (lưu giao dịch) | Nhập `45.000`, `tra sua` (gợi ý `Độ tin cậy thấp · 10%` do không dấu); chọn `Chi tiêu test` và lưu, màn hình đóng |
| B4 | 17 | Đạt | Nhập `5.000`, `ca phe`, chọn `Chi tiêu test`: hiện banner `Chi tiêu thấp bất thường` (`trung bình 1.922.353đ, giao dịch này 5.000đ. Chỉ để bạn lưu ý, không phải lỗi.`) |
| B5 | 21 | Không kích hoạt banner trên dữ liệu thử | Nhập `2.500.000`, `an toi nha hang`, chọn `Chi tiêu test`: nằm trong ngưỡng bình thường so với trung bình `1.922.353đ` nên lưu và đóng bình thường |
| B6 | 13 | Đạt | Gõ `pho 50k, grab 35k`: `Kết quả nhận diện (2)` gồm `-50.000đ` (`Chưa chọn danh mục`) và `-35.000đ` (`Di chuyển`, `Độ tin cậy: 75%`); bấm lưu 1 giao dịch hợp lệ |
| B6a | 6 | Đạt (qua thư viện) | Màn Quét hoá đơn có dòng `"Ảnh chỉ được đọc trên máy của bạn và không được gửi đi"`; chọn `hd1.png` từ thư viện mở form với `135.000`, `08/11/2026`, `HIGHLANDS COFFEE`, loại `Chi tiêu`, gợi ý `Độ tin cậy thấp · 20%`; bấm Back không lưu |
| B7 | 4 | Chưa đủ dữ liệu cho Dự báo | Thấy `Chi tiêu theo danh mục`, `Xu hướng thu chi theo tháng`, `Thu vs Chi (tháng)`, thẻ so sánh `-9.999đ (-100%)`; không có thẻ `Dự báo NET cuối tháng` trên tài khoản thử |
| B8 | 3 | Đạt | Hiển thị 12 danh mục hệ thống và 2 danh mục người dùng (`Chi tiêu test`, `Danh muc thu`) |
| B8a | 9 | Đạt | Thêm `Du lich`, loại `Chi tiêu`: xuất hiện trong danh sách `Chi tiêu (13)` |
| B8b | — | Không chạy được trên tài khoản thử | Tài khoản thử không có danh mục `Quà tặng` |
| B8c | — | Không chạy được trên tài khoản thử | Tài khoản thử không có danh mục `Thú cưng` |
| B9 | 4 | Đạt (kiểm tra hiển thị) | Tài khoản thử đã có sẵn `Ngân sách tổng` (`Hạn mức 14.919.000đ`, `Đã chi 2.685.000đ`, `18%`) kèm thanh tiến độ |
| B9a | 3 | Đạt (kiểm tra hiển thị) | Tài khoản thử đã có sẵn mục tiêu `Mua laptop mới` (`5.000.000đ / 20.000.000đ`, `Cần tiết kiệm thêm 1.363.637đ/tháng để đạt mục tiêu đúng hạn`) |
| B10 | 24 | Đạt (lưu offline) | Tắt Wi-Fi/Data, thêm `40.000` `com trua` lưu được ngay (Chi tiêu tăng lên `2.725.000đ`); ghi chú: nút `Nhập nhanh (AI)` chưa kịp ẩn ngay trong 2 giây đầu khi mới tắt mạng |
| B10a | 6 | Đạt | Bật lại Wi-Fi/Data: đồng bộ chạy khi có mạng lại |
| B10b | 10 | Đạt | Kéo xuống ở Trang chủ làm mới xong không lỗi (Snackbar tắt nhanh trước khi dump UI kiểm tra) |
| B10c | 3 | Đạt | Hộp thoại `Trạng thái đồng bộ` hiện `"Không có lỗi đồng bộ. Các thay đổi trên máy sẽ tự được gửi lên máy chủ khi có mạng."` và `Đồng bộ lần cuối: 23:41 05/12/2026` (khớp giờ máy lúc kéo ở B10b); bấm `Đóng` |
| B11 | 11 | Đạt | Bấm `Cải thiện gợi ý AI` hiện Snackbar `Đã cập nhật mô hình gợi ý AI` |
| B11a | 7 | Đạt | Bật `Nhắc ghi chép hằng ngày`, đặt `23:45` lúc `23:42`, dòng giờ hiện `23:45`, nhóm có dòng `Giờ nhắc có thể trễ vài phút tuỳ hệ thống.` |
| B12 | 6 | Đạt | Bấm `Xuất dữ liệu ra CSV` hiện bảng `Share` với tệp `plix-giao-dich-2026-12-05.csv` |
| B13 | 5 | Đạt | Mở `Giới thiệu` thấy thông tin `Plix`, phiên bản `1.0`, `Nguyễn Phi Long (24521007)`, `Nguyễn Đại Vương (24522050)` |
| B13a | 111 | Đạt | `DailyReminderWorker` chạy lúc `23:45:00.781` (`Worker result SUCCESS`, độ trễ `+0,78` giây so với giờ đặt `23:45`); thông báo hiện `Nhắc ghi chép` / `Hôm nay bạn đã ghi chi tiêu chưa?`; chạm thông báo mở lại Plix |

### Lỗi tìm thấy (DP-28-L1)

- Không có lỗi chặn.
- Ghi nhận môi trường và dữ liệu (không chặn): trên emulator `emulator-5554` không có camera thật nên ở `B6a` dùng **Chọn từ thư viện** thay cho **Chụp ảnh**; tài khoản thử dùng khi chạy chưa có bộ dữ liệu seed chuẩn (`seed_demo_data.py` báo `forbidden` với `demo-cat-thu-cung`, `demo-cat-qua-tang`) nên các bước phụ thuộc dữ liệu seed (`C3`–`C5`, `B5`, `B7`, `B8b`, `B8c`) chưa kiểm tra được đầy đủ trên dữ liệu demo chuẩn. Quét logcat không có `FATAL EXCEPTION`, `ClassNotFoundException`, `NoSuchMethodException` hay `GlobalExceptionHandler` của `com.longvuong.plix`.
