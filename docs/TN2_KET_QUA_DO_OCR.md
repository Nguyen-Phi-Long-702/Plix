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

## 3. Số đếm thô theo chỉ tiêu

n = 10 hoá đơn đã đo (Long 10, Vương 0 — bổ sung ở DP-24-L2).

| Chỉ tiêu | Số hoá đơn đúng | Số hoá đơn sai | Không đọc được hoặc không có | Tổng số hoá đơn đo |
|---|---|---|---|---|
| Tổng tiền | 7 | 2 | 1 | 10 |
| Ngày | 3 | 0 | 7 | 10 |
| Tên cửa hàng (đúng) | 1 | 8 | 1 | 10 |
| Tên cửa hàng (chấp nhận được) | 2 | 7 | 1 | 10 |
| Dấu tiếng Việt (giữ) | 5 | 0 | 5 | 10 |
| Có cảnh báo chưa chắc chắn | 3 | 7 | — | 10 |

Mỗi số ở các cột đọc là "x trên n hoá đơn" (DP_03 mục 3.6).

Quy ước xếp cột của tài liệu này (DP_03 không nêu cách xếp các giá trị trung gian nên ghi rõ để người đọc không hiểu nhầm):
- Tổng tiền, Ngày: "đúng", "sai", "không đọc được".
- Tên cửa hàng (đúng): cột 2 gồm các tờ "chấp nhận được" và "sai"; cột 3 là các tờ "không có".
- Tên cửa hàng (chấp nhận được): cột 1 gồm các tờ "đúng" và "chấp nhận được"; cột 2 là các tờ "sai"; cột 3 là các tờ "không có".
- Dấu tiếng Việt (giữ): cột 2 gồm các tờ "một phần" và "mất"; cột 3 là các tờ "không có chữ có dấu".
- Có cảnh báo chưa chắc chắn: cột 1 là số tờ có cảnh báo, cột 2 là số tờ không có cảnh báo, cột 3 để "—".

## 4. Thời gian từ lúc chọn ảnh đến lúc form Thêm giao dịch mở (giây)

Nhỏ nhất 4.75; lớn nhất 17.34; trung vị 10.16. Tính trên 10 giá trị đã đo, không gồm lần quét đầu sau khi cài mới; không đặt mục tiêu.

## 5. Lỗi điển hình theo nhóm hoá đơn

| Nhóm | Lỗi điển hình (mô tả chung, không chép tên cửa hàng hay số tiền) |
|---|---|
| A | chọn nhầm số khác làm tổng tiền; không đọc được ngày; chọn nhầm mã hoá đơn hoặc dòng ngày tạo làm tên cửa hàng; đọc nhầm 0 thành O và o thành 0 |
| B | không đọc được số tiền và tên cửa hàng trên một hoá đơn; không đọc được ngày |
| C | không đọc được ngày; chọn nhầm dòng địa chỉ làm tên cửa hàng; nhận nhầm ký tự đầu tên cửa hàng |
| D | không có ngày trên ảnh; chọn nhầm chữ giao diện làm tên cửa hàng |
| E | Không có hoá đơn trong nhóm này (thuộc bộ của Vương, bổ sung ở DP-24-L2) |
| F | Không có hoá đơn trong nhóm này (thuộc bộ của Vương, bổ sung ở DP-24-L2) |
| G | chọn nhầm dòng số fax làm tên cửa hàng |
| H | chọn nhầm dòng tiền khách đưa làm tổng tiền; chọn nhầm địa chỉ làm tên cửa hàng |

## 6. Kết luận CXM-07

CXM-07 còn mở. Số liệu đã đo, không phải cam kết cho người dùng cuối: trên 10 hoá đơn của Long đã đo, 7 tờ đúng tổng tiền, 3 tờ đúng ngày, 1 tờ đúng tên cửa hàng (2 tờ ở mức chấp nhận được trở lên), 5 tờ giữ nguyên dấu tiếng Việt; 3 tờ có cảnh báo chưa chắc chắn. Ứng dụng chỉ điền sẵn để người dùng kiểm tra trước khi lưu. 8 hoá đơn của Vương bổ sung ở DP-24-L2.
