# Kịch bản demo Plix v1

**Tài khoản:** tài khoản demo riêng của nhóm (email/mật khẩu giữ riêng, không ghi vào kho mã nguồn).
**Thiết bị:** điện thoại hoặc emulator đã cài APK release, Wi-Fi bật.
**Backend:** `https://plix-7jfp.onrender.com` (Render gói miễn phí, sau khoảng 15 phút không dùng thì lần gọi đầu có thể mất 30–60 giây).

## 1. Chuẩn bị trước giờ demo

| # | Việc | Dấu hiệu đạt |
|---|---|---|
| C1 | Làm nóng backend: mở `https://plix-7jfp.onrender.com/api/v1/health` trên trình duyệt, đợi khoảng 1 phút | Trả `"database":"connected"` |
| C2 | Đăng nhập tài khoản demo trên app, chờ biểu tượng đồng bộ ngừng quay | Trang chủ có dữ liệu |
| C3 | Thống kê → thẻ **Dự báo NET cuối tháng** | Hiện số tiền và biểu đồ |
| C4 | Cài đặt → **Quản lý danh mục** | Có **Thú cưng** và **Quà tặng**, không còn **Du lịch** |
| C5 | Tab **Ngân sách** (cả hai tab **Ngân sách** và **Mục tiêu**) | Chưa có ngân sách tổng tháng này, chưa có mục tiêu **Mua laptop mới** |
| C6 | Xem lần cuối bấm **Cải thiện gợi ý AI** (backend chỉ cho huấn luyện lại 1 lần/giờ cho mỗi tài khoản) | Đã quá 1 giờ kể từ lần bấm cuối, hoặc chưa bấm lần nào |
| C7 | Chuẩn bị bản in hoá đơn **HD1** (9 dòng: `HIGHLANDS COFFEE`, `DC: 12 Le Loi, Q1`, `08/11/2026 09:15`, `Ca phe sua da 45.000`, `Banh mi 30.000`, `Tam tinh 75.000`, `Phi dich vu 60.000`, `Tong cong 135.000`, `Thanh toan 135.000`) và để sẵn ảnh HD1 trong thư viện ảnh của điện thoại để dự phòng. Dùng điện thoại thật có camera (app Camera2 của emulator đã tự văng ở DP-23-L1; nếu buộc phải dùng emulator thì dùng **Chọn từ thư viện**). Khi có mạng, quét thử một lần: **Thêm** → **Quét hoá đơn** → **Chụp ảnh** → chụp bản in → đợi form mở → bấm **Back** (không lưu) | Form **Thêm giao dịch** mở với Số tiền `135.000`, Ngày `08/11/2026`, Ghi chú `HIGHLANDS COFFEE`; mô hình đọc chữ của Google Play services đã tải xong (lần quét đầu trên máy có thể chậm hơn các lần sau) |
| C8 | Cho phép Plix hiển thị thông báo (Cài đặt hệ thống → Ứng dụng → Plix → Thông báo); trong app mở **Cài đặt** và nhìn nhóm **Nhắc nhở** | Nhóm **Thông báo** (banner "Plix chưa được cấp quyền hiển thị thông báo...") không hiện; 3 công tắc **Nhắc nhở** đều đang tắt |

## 2. Các bước demo

| Bước | Thao tác | Kết quả mong đợi |
|---|---|---|
| B1 | **Trang chủ** | Thấy **Thu nhập**, **Chi tiêu**, **Ngân sách tháng này**, **Giao dịch gần đây**; dữ liệu có sẵn nhờ đồng bộ từ máy chủ |
| B2 | Bấm **Xem tất cả** → ô **Tìm theo ghi chú...** gõ `cà phê` | Danh sách lọc còn các giao dịch có ghi chú chứa "cà phê" |
| B3 | Bấm **Thêm** → **Thêm giao dịch** → Số tiền `45000`, Ghi chú `trà sữa` | Hiện gợi ý danh mục **Ăn uống**; bấm **Dùng gợi ý** → **Lưu giao dịch** → lưu xong, màn hình đóng (45.000đ nằm trong mức thông thường nên không có cảnh báo) |
| B4 | **Thêm giao dịch** → Số tiền `5000`, Ghi chú `cà phê`, Danh mục **Ăn uống** → **Lưu giao dịch** | Banner **Chi tiêu thấp bất thường**, giải thích có trung bình khoảng 67.000–73.000đ, kèm câu "Chỉ để bạn lưu ý, không phải lỗi." |
| B5 | **Thêm giao dịch** → Số tiền `2500000`, Ghi chú `ăn tối nhà hàng`, Danh mục **Ăn uống** → **Lưu giao dịch** | Banner **Chi tiêu cao bất thường**, giải thích có trung bình khoảng 67.000–73.000đ và giao dịch này 2.500.000đ |
| B6 | Bấm **Thêm** → **Nhập nhanh (AI)** → gõ `phở 50k, grab 35k` → **Phân tích bằng AI** | **Kết quả nhận diện** có 2 dòng: 50.000đ **Ăn uống** và 35.000đ **Di chuyển** → bấm **Lưu giao dịch** |
| B6a | Bấm **Thêm** → **Quét hoá đơn** → **Chụp ảnh** → chụp bản in HD1 (đủ sáng, thấy đủ 9 dòng) rồi xác nhận ảnh ở ứng dụng máy ảnh | Màn **Quét hoá đơn** có dòng "Ảnh chỉ được đọc trên máy của bạn và không được gửi đi"; sau khi chụp hiện **Đang đọc hoá đơn**, rồi mở form **Thêm giao dịch** điền sẵn Số tiền `135.000`, Ngày `08/11/2026`, Ghi chú `HIGHLANDS COFFEE`, loại **Chi tiêu**; khối gợi ý danh mục hiện sau khoảng nửa giây (độ tin cậy có thể thấp vì ghi chú chỉ là tên cửa hàng). Bấm **Back** của điện thoại, không bấm **Lưu giao dịch**: danh sách giao dịch không có giao dịch mới |
| B7 | Tab **Thống kê** | Thấy **Chi tiêu theo danh mục**, **Thu vs Chi (tháng)**, **Xu hướng thu chi theo tháng**; kéo xuống thẻ **Dự báo NET cuối tháng** có số tiền, biểu đồ và dòng giải thích đây là số ước tính, không phải số dư ngân hàng |
| B8 | **Cài đặt → Quản lý danh mục** | Thấy danh mục hệ thống và danh mục của người dùng |
| B8a | Menu **Thêm danh mục** → Tên `Du lịch`, Loại **Chi tiêu** → **Lưu** | Báo **Đã lưu danh mục**, **Du lịch** xuất hiện trong danh sách |
| B8b | Bấm biểu tượng **Sửa danh mục** ở **Quà tặng** → đổi tên thành `Quà biếu` → **Lưu** | Tên đổi thành **Quà biếu** |
| B8c | Bấm biểu tượng **Xoá danh mục** ở **Thú cưng** → **Xoá** | Danh mục biến mất; quay lại danh sách giao dịch, các giao dịch cũ của **Thú cưng** hiển thị **Danh mục không xác định** |
| B9 | Tab **Ngân sách** → nút **Thêm ngân sách** → Phạm vi **Ngân sách tổng**, Hạn mức `5000000` → **Lưu ngân sách** | Ngân sách xuất hiện kèm thanh tiến độ |
| B9a | Chuyển sang tab **Mục tiêu** → nút **Thêm mục tiêu** → Tên `Mua laptop mới`, Số tiền mục tiêu `20000000`, Số tiền đã tiết kiệm hiện tại `5000000`, Hạn hoàn thành chọn một ngày trong tương lai → **Lưu mục tiêu** | Mục tiêu xuất hiện trong danh sách; Plix tự tính số tiền cần tiết kiệm mỗi tháng |
| B10 | Bật **chế độ máy bay** → **Thêm giao dịch** → Số tiền `40000`, Ghi chú `cơm trưa`, Danh mục **Ăn uống** → **Lưu giao dịch** | Lưu được ngay không cần mạng; nút **Nhập nhanh (AI)** và thẻ dự báo bị ẩn |
| B10a | Tắt chế độ máy bay | Biểu tượng đồng bộ quay rồi ngừng; nút **Nhập nhanh (AI)** và thẻ dự báo hiện lại |
| B10b | Về **Trang chủ** (đang có mạng), đặt ngón tay ở đầu màn hình rồi **kéo xuống** | Vòng quay hiện rồi tắt; Snackbar **Đã đồng bộ** |
| B10c | Chạm biểu tượng đồng bộ trên thanh tiêu đề | Hộp thoại **Trạng thái đồng bộ** hiện "Không có lỗi đồng bộ. Các thay đổi trên máy sẽ tự được gửi lên máy chủ khi có mạng." và dòng **Đồng bộ lần cuối: HH:mm dd/MM/yyyy** là giờ máy của lần đồng bộ ở B10b; bấm **Đóng** |
| B11 | **Cài đặt → Cải thiện gợi ý AI** | Báo **Đã cập nhật mô hình gợi ý AI**. Nếu vừa huấn luyện trong vòng 1 giờ thì báo "Vui lòng đợi thêm khoảng N phút trước khi huấn luyện lại" |
| B11a | **Cài đặt** → nhóm **Nhắc nhở** → bật **Nhắc ghi chép hằng ngày** → chạm dòng giờ hiện ngay dưới tên mục (mặc định `20:00`) → chọn giờ hiện tại cộng 2 phút → **OK** | Công tắc bật; dòng giờ hiện đúng giờ vừa chọn (dạng `HH:mm`, 24 giờ); trong nhóm có dòng "Giờ nhắc có thể trễ vài phút tuỳ hệ thống." |
| B12 | *(Chỉ khi đã làm xuất CSV)* **Cài đặt → Xuất dữ liệu ra CSV** | Hiện bảng chia sẻ **Chia sẻ file CSV**; chọn một ứng dụng nhận file. Mở file thấy 6 cột tiếng Việt đúng dấu: Ngày giờ, Loại, Danh mục, Số tiền (VND), Ghi chú, Phương thức thanh toán. Bấm lần 2 trong vòng 60 giây → báo "Vui lòng đợi thêm N giây trước khi xuất dữ liệu lại" |
| B13 | **Cài đặt → Giới thiệu** | Thấy thông tin Plix, phiên bản và nhóm thực hiện |
| B13a | Bấm nút Home của điện thoại để ra màn hình chính, chờ đến giờ đã đặt ở B11a rồi kéo thanh thông báo xuống | Thông báo **Nhắc ghi chép**: "Hôm nay bạn đã ghi chi tiêu chưa?" xuất hiện (có thể trễ vài phút); chạm vào thông báo thì Plix mở lại |

## 3. Khi có sự cố

| Tình huống | Cách xử lý |
|---|---|
| Lần gọi AI hoặc đồng bộ đầu tiên chậm | Backend Render đang khởi động lại; đợi tối đa 1 phút (đã làm nóng ở C1 thì hiếm gặp) |
| Banner nói danh mục chưa đủ giao dịch | Dữ liệu demo chưa kéo hết về máy → đăng xuất, đăng nhập lại, chờ đồng bộ xong |
| B6, B7 không dùng được AI/dự báo | Máy đang mất mạng (các tính năng này cần mạng); bật lại mạng |
| Dưới banner ở B5 có dòng "Kết quả có thể chưa tính giao dịch mới nhất đang chờ đồng bộ" | Bình thường: giao dịch ở B4 chưa kịp đồng bộ. Đợi vài giây giữa B4 và B5 thì dòng này không hiện |
| B11 báo phải đợi N phút | Đã huấn luyện trong vòng 1 giờ qua; có thể dùng chính thông báo này để minh hoạ giới hạn tần suất |
| Lần quét hoá đơn đầu tiên trên máy chậm, form mở ra trống hoặc hiện nút **Nhập tay** | Mô hình đọc chữ do Google Play services tải về ở lần dùng đầu (cần mạng, xem `docs/HUONG_DAN_TRIEN_KHAI.md` mục 4.3). Làm bước C7 trước giờ demo; nếu gặp trong lúc demo thì quét lại, nếu vẫn trống thì bấm **Nhập tay** và nói rõ máy chưa tải xong mô hình đọc chữ |
| B6a đọc sai số tiền, ngày hoặc tên cửa hàng | Plix chỉ điền sẵn để người dùng kiểm tra, không tự lưu; trên hoá đơn thật có tờ đọc sai (`docs/TN2_KET_QUA_DO_OCR.md`). Dùng đúng bản in HD1, chụp thẳng, đủ sáng, không chói; hoặc bấm **Chọn từ thư viện** và chọn ảnh HD1 đã để sẵn ở C7 |
| B13a chưa thấy thông báo sau giờ đã đặt | Giờ nhắc có thể trễ vài phút tuỳ hệ thống (dòng ghi chú ở **Cài đặt**). Nếu **Cài đặt** hiện banner "Plix chưa được cấp quyền hiển thị thông báo..." thì cấp quyền, rồi chạm lại dòng giờ ở **Nhắc ghi chép hằng ngày** và đặt giờ hiện tại cộng 2 phút |
| B10b báo "Không thể đồng bộ lúc này, thử lại sau" | Lượt đồng bộ trước đó gặp lỗi và đang chờ thử lại (ví dụ backend Render vừa khởi động lại); dữ liệu vẫn an toàn trên máy và lượt chờ sẽ tự chạy. Làm nóng backend như C1, đợi một lúc rồi kéo lại |
| B10c hiện "Đồng bộ lần cuối: chưa có" | Tài khoản chưa có lần đồng bộ thành công nào trên máy (ví dụ vừa đăng nhập lại, chưa đồng bộ xong); đợi biểu tượng đồng bộ ngừng quay hoặc làm B10b rồi mở lại hộp thoại |

## 4. Dọn dẹp sau mỗi lần diễn tập hoặc demo

1. Xoá 6 giao dịch kịch bản đã tạo (biểu tượng **Xoá giao dịch** → **Xoá**): `trà sữa` 45.000, `cà phê` 5.000, `ăn tối nhà hàng` 2.500.000, `phở` 50.000, `grab` 35.000, `cơm trưa` 40.000.
2. Xoá danh mục **Du lịch**; xoá ngân sách tổng và mục tiêu **Mua laptop mới** (biểu tượng **Xoá ngân sách**, **Xoá mục tiêu**).
3. Trên máy tính, chạy lại script nạp dữ liệu (`python -m scripts.seed_demo_data` trong `backend`) để khôi phục danh mục **Thú cưng**, tên **Quà tặng** và làm mới ngày giờ dữ liệu.
4. Trên app: **Đăng xuất** rồi **Đăng nhập** lại tài khoản demo để kéo dữ liệu đã khôi phục. Bước này cũng đặt 3 công tắc **Nhắc nhở** (đã bật ở B11a) về tắt vì cấu hình nhắc nhở được xoá khi đăng xuất.