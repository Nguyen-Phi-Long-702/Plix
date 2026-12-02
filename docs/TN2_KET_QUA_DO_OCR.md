# Kết quả đo OCR trên hoá đơn thật (TN2-Q01, CXM-07)

**Người tổng hợp:** Nguyễn Phi Long
**Ngày tổng hợp:** 02/12/2026
**Nguồn số liệu:** `ket_qua_do_long.csv` (Long, đo ngày 01/12/2026); hiện chưa có `ket_qua_do_vuong.csv` của Vương (bổ sung ở DP-24-L2); file CSV và ảnh hoá đơn nằm ngoài kho git.
**Bản build đo:** debug đã gộp, có Quét hoá đơn và form nhận dữ liệu điền sẵn; mỗi ảnh đo bằng "Chọn từ thư viện".

Tài liệu chỉ ghi số đếm thô và mô tả lỗi. Không có tên cửa hàng, số tiền của từng hoá đơn và không đặt ngưỡng đạt hay không đạt.

## 1. Điều kiện đo

| Người đo | Thiết bị | Android | Có Google Play services | Trạng thái mạng lúc đo |
|---|---|---|---|---|
| Long | Pixel 4 (AVD emulator-5554, Android SDK built for x86_64) | 10 | Có (26.45.31) | Wi-Fi bật |
| Vương | Chưa có dữ liệu (bổ sung ở DP-24-L2) | — | — | — |

- Lần quét đầu sau khi cài mới (ghi riêng, không tính vào mục 4): Long 8.57 giây (mạng: Wi-Fi bật); Vương: chưa có dữ liệu.

## 2. Bảng thô theo từng hoá đơn

| Mã | Nhóm | Tổng tiền | Cảnh báo chưa chắc chắn | Ngày | Tên cửa hàng | Dấu tiếng Việt | Thời gian (giây) | Ghi chú lỗi |
|---|---|---|---|---|---|---|---|---|
| R-L01 | A | sai | có | không đọc được | sai | không có chữ có dấu | 7.80 | chọn nhầm số khác; không đọc được ngày; sai tên cửa hàng |
| R-L02 | A | đúng | không | không đọc được | sai | không có chữ có dấu | 17.34 | không đọc được ngày; chọn mã hoá đơn làm tên cửa hàng và đọc 0 thành O |
| R-L03 | A | đúng | không | không đọc được | sai | giữ | 6.11 | không đọc được ngày; chọn nhầm dòng ngày tạo làm tên cửa hàng và đọc o thành 0 |
| R-L04 | B | không đọc được | không | không đọc được | không có | không có chữ có dấu | 12.03 | Không đọc được số tiền trên hoá đơn |
| R-L05 | B | đúng | không | không đọc được | đúng | giữ | 4.75 | không đọc được ngày |
| R-L06 | C | đúng | không | đúng | sai | giữ | 10.07 | chọn nhầm dòng địa chỉ làm tên cửa hàng |
| R-L07 | C | đúng | không | không đọc được | chấp nhận được | không có chữ có dấu | 16.53 | không đọc được ngày; nhận nhầm ký tự đầu tên cửa hàng |
| R-L08 | D | đúng | không | không đọc được | sai | giữ | 13.01 | không có ngày trên ảnh; chọn nhầm chữ giao diện làm tên cửa hàng |
| R-L09 | G | đúng | có | đúng | sai | không có chữ có dấu | 5.36 | chọn nhầm dòng số fax làm tên cửa hàng |
| R-L10 | H | sai | có | đúng | sai | giữ | 10.25 | chọn nhầm dòng tiền khách đưa; chọn nhầm địa chỉ làm tên cửa hàng |

Còn thiếu: 8 hoá đơn của Vương (R-V01..R-V08), bổ sung ở DP-24-L2.
