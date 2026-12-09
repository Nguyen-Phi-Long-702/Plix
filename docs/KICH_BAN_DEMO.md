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
| C9 | **Tài khoản thử dữ liệu** (đăng ký riêng, khác tài khoản demo; email/mật khẩu giữ riêng). Làm trước C2, trên máy demo: đăng nhập, nạp bằng tay 8 giao dịch **Chi tiêu**, **Giao dịch định kỳ** tắt, với M là tháng demo. Bộ T4-1 dời sang tháng demo: **Ăn uống** 300.000 ngày 03 và 200.000 ngày 05 của M; **Di chuyển** 100.000 ngày 06 của M; **Ăn uống** 400.000 ngày 02 và **Di chuyển** 150.000 ngày 07 của M−1 (bỏ hai dòng ngày 09 và 20 của bộ gốc để số không đổi theo ngày demo). Bộ BD1 dời: **Giải trí** 260.000, ghi chú `Netflix`, ngày 05 của M−3, M−2, M−1. Ví dụ demo tháng 12/2026: T4-1 là 03/12, 05/12, 06/12, 02/11, 07/11; BD1 là 05/09, 05/10, 05/11. Tài khoản không có giao dịch khác, không có ngân sách tháng M (nếu còn từ lần diễn tập trước thì **Xoá ngân sách**). Demo từ ngày 07 của tháng trở đi. Chờ đồng bộ xong rồi **Đăng xuất** | **Trang chủ** của tài khoản này có thẻ **Tạo giao dịch định kỳ?**; tab **Ngân sách** chưa có ngân sách tháng M |
| C10 | **Hộp thư** của một tài khoản thử đã từng nhận email đặt lại mật khẩu: đăng nhập sẵn và mở trên máy tính. Trong 1 giờ trước demo không bấm **Gửi mã** (nhà cung cấp email mặc định giới hạn khoảng 2 email mỗi giờ) | Hộp thư mở sẵn, thấy được thư đến |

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
| B14 | *(Ước tính 15 giây)* Mở lại Plix → **Cài đặt** → **Đăng xuất** | Về màn **Đăng nhập** |
| B14a | *(Ước tính 30 giây)* Bấm **Quên mật khẩu?** → nhập email của hộp thư ở C10 → **Gửi mã** | Sang bước 2: dòng "Đã gửi mã tới (email). Nhập mã và mật khẩu mới" và đếm ngược "Gửi lại sau N giây"; hộp thư nhận email đặt lại mật khẩu |
| B14b | *(Ước tính 30 giây)* Nhập mã `000000`, mật khẩu mới và nhập lại (từ 8 ký tự) → **Đặt lại mật khẩu**; sau đó bấm **Quay lại đăng nhập** | App báo "Mã xác nhận không đúng hoặc đã hết hạn". Nói rõ giới hạn hiện tại: email của dự án chỉ có liên kết, chưa có mã 6 chữ số (CXM-01), nên chưa demo được bước đặt lại thành công; không bấm liên kết trong email |
| B15 | *(Ước tính 20 giây)* Đăng nhập **tài khoản thử dữ liệu** (C9), chờ biểu tượng đồng bộ ngừng quay | **Trang chủ** có dữ liệu |
| B16 | *(Ước tính 30 giây)* Tab **Thống kê** → thẻ **So sánh với tháng trước** (nằm dưới thẻ dự báo; tài khoản này chỉ có khoản chi nên thẻ dự báo báo chưa đủ dữ liệu là bình thường) | Dòng "Từ 01 đến (hôm nay) so với 01 đến (cùng ngày tháng trước)"; tổng `-210.000đ (-26%)`; **Giải trí** `-260.000đ (-100%)`, **Ăn uống** `+100.000đ (+25%)`, **Di chuyển** `-50.000đ (-33%)`; có dòng "Thống kê từ dữ liệu của bạn, không phải AI" |
| B17 | *(Ước tính 20 giây)* Tab **Ngân sách** → **Thêm ngân sách** → Phạm vi **Ngân sách tổng** → bấm **Dùng số này** | Có dòng "Trung bình 3 tháng gần nhất: 443.000đ (thống kê, không phải AI)"; ô **Hạn mức** được điền 443.000 |
| B18 | *(Ước tính 20 giây)* Sửa **Hạn mức** thành `900000` (demo ngày 07–19) hoặc `650000` (demo ngày 20–26) → **Lưu ngân sách** | Ngân sách có "Đã chi 600.000đ" và hai dòng "Dự kiến chạm hạn mức vào ngày dd/MM", "Ước tính theo thống kê, không phải AI". Với 900.000, ngày dự kiến = 1,5 × ngày hôm nay, làm tròn lên (ví dụ hôm nay 10/12 thì là 15/12). Với 650.000, ngày dự kiến = ngày hôm nay × 13 / 12, làm tròn lên (ví dụ 20/12 thì là 22/12) và có thêm cảnh báo vượt ngưỡng |
| B19 | *(Ước tính 30 giây)* **Trang chủ** → thẻ **Tạo giao dịch định kỳ?** → bấm **Tạo**, xem form rồi bấm **Back** của điện thoại, không bấm **Lưu giao dịch** | Thẻ ghi "Netflix: 3 tháng liên tiếp, khoảng 260.000đ vào ngày 5"; form điền sẵn **Chi tiêu**, 260.000, **Giải trí**, `Netflix`, công tắc định kỳ bật, "Lặp lại vào ngày 5 hằng tháng", ngày giao dịch là ngày 05 tháng sau (demo trong tháng 12 thì là hôm nay). Sau khi Back, thẻ vẫn còn |
| B20 | *(Ước tính 20 giây)* **Cài đặt** → **Đăng xuất** → đăng nhập lại tài khoản demo (để làm mục 4) | **Trang chủ** hiện lại dữ liệu của tài khoản demo |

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
| B14a chưa thấy email | Kiểm tra thư rác, đợi thêm; không bấm **Gửi lại mã** liên tục. Vẫn làm được B14b vì bước đó dùng mã sai |
| B14a báo "Vui lòng thử lại sau ít phút" | Đã chạm giới hạn email của Supabase (khoảng 2 email mỗi giờ). Nói rõ giới hạn này, bấm **Quay lại đăng nhập**, bỏ qua B14b và làm tiếp B15 |
| B14 hoặc B20 hiện hộp thoại **Còn dữ liệu chưa đồng bộ** | Bấm **Huỷ, để tôi thử lại sau**, kiểm tra mạng, đợi đồng bộ xong rồi đăng xuất lại |
| B16 hoặc B17 ra số khác kịch bản | Dữ liệu của tài khoản thử không đúng C9 (thừa hoặc thiếu giao dịch, sai tháng, demo trước ngày 07) hoặc chưa đồng bộ xong |
| B18 không có dòng "Dự kiến chạm hạn mức" | Chỉ hiện từ ngày 07, khi chưa vượt hạn mức và ngày dự kiến nằm trước ngày cuối tháng. Dùng đúng hạn mức theo khoảng ngày ở B18; từ ngày 27 trở đi kịch bản không bảo đảm có dòng này, nói rõ điều kiện trên |
| B19 không có thẻ **Tạo giao dịch định kỳ?** | Nếu đã bấm **Bỏ qua**: đăng xuất rồi đăng nhập lại. Nếu đã lỡ **Lưu giao dịch**: xoá giao dịch Netflix vừa tạo. Ngoài ra kiểm tra 3 giao dịch BD1 đúng tháng như C9 |

## 4. Dọn dẹp sau mỗi lần diễn tập hoặc demo

1. Xoá 6 giao dịch kịch bản đã tạo (biểu tượng **Xoá giao dịch** → **Xoá**): `trà sữa` 45.000, `cà phê` 5.000, `ăn tối nhà hàng` 2.500.000, `phở` 50.000, `grab` 35.000, `cơm trưa` 40.000.
2. Xoá danh mục **Du lịch**; xoá ngân sách tổng và mục tiêu **Mua laptop mới** (biểu tượng **Xoá ngân sách**, **Xoá mục tiêu**).
3. Trên máy tính, chạy lại script nạp dữ liệu (`python -m scripts.seed_demo_data` trong `backend`) để khôi phục danh mục **Thú cưng**, tên **Quà tặng** và làm mới ngày giờ dữ liệu.
4. Trên app: **Đăng xuất** rồi **Đăng nhập** lại tài khoản demo để kéo dữ liệu đã khôi phục. Bước này cũng đặt 3 công tắc **Nhắc nhở** (đã bật ở B11a) về tắt vì cấu hình nhắc nhở được xoá khi đăng xuất.