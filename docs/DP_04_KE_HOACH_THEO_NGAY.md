# DP_04 — Kế hoạch công việc theo ngày

Kế hoạch 30 ngày liên tục cho hai thành viên, từ DP-1 (11/11/2026, Thứ Tư) đến DP-30 (10/12/2026, Thứ Năm), mỗi người đúng 2,0 giờ mỗi ngày, mọi việc (viết mã, viết test, chạy test, cập nhật tài liệu, commit) nằm trong 2,0 giờ đó. Mã yêu cầu theo DP_01 mục 3 và 4, tên lớp và tệp theo DP_02, mã test theo DP_03. Viết tắt đường dẫn: `J/` = `android/app/src/main/java/com/longvuong/plix/`, `R/` = `android/app/src/main/res/`, `TEST/` = `android/app/src/test/java/com/longvuong/plix/`, `ANDROIDTEST/` = `android/app/src/androidTest/java/com/longvuong/plix/`.

Mục lục: 1 Quy ước; 2 Tổng quan 30 ngày; 3 Công việc theo ngày và theo người; 4 Tổng giờ; 5 Dự phòng và ngân sách giờ; 6 Bảng phụ thuộc (đầu vào của từng công việc đến từ đâu); 7 Cổng kiểm tra theo tuần; 8 Lịch cập nhật tài liệu hiện có.

## 1. Quy ước

- **Phân công (giữ nguyên mặc định):** Nguyễn Phi Long (Long, mã `L`): TN-2, TN-3, TN-5. Nguyễn Đại Vương (Vương, mã `V`): TN-1, TN-4, TN-6. Không có căn cứ để đổi phân công: tổng giờ mỗi người đúng 60,0 giờ và mọi phụ thuộc chéo thoả quy tắc độc lập (mục 6).
- **Mã công việc:** `DP-<ngày>-<L hoặc V><số thứ tự trong ngày>`, ví dụ `DP-7-L1` là ngày 7, Long, công việc 1. Nhãn ngày luôn kèm ngày tháng.
- **Giờ:** mỗi công việc là bội số của 0,25 giờ; tổng mỗi người mỗi ngày đúng 2,0 giờ (kiểm ở mục 4.3).
- **Nhánh git:** Long làm trên `dp/long`, Vương làm trên `dp/vuong`, cả hai hợp nhất vào `develop` cuối ngày khi build debug thành công. Mỗi tệp chung có một chủ và ngày sửa riêng theo DP_02 mục 4.1; trước khi sửa một tệp chung đã có người kia sửa, kéo `develop` về và chỉ thêm đúng phần được giao, không thụt lề lại XML.
- **Mốc tích hợp:** `develop` tính đến hết ngày DP-(N-2); người tiêu thụ chỉ dùng sản phẩm của người kia từ mốc này trở về trước (DP_01 mục 3). Công việc phụ thuộc chéo (loại `INT`) luôn ghi mã công việc bên cung cấp và khoảng cách ngày (mục 6.2).
- **Định nghĩa xong của một ngày (Master Plan 27.2):** code đúng phạm vi trong ngày; build thành công; test liên quan đạt; không crash khi chạy thử; commit rõ ràng; tài liệu cập nhật nếu có thay đổi đáng ghi. Cuối mỗi ngày app phải biên dịch và chạy được (NF-12).
- **Commit:** tiếng Việt, tiền tố `feat`, `fix`, `refactor`, `chore` hoặc `docs`, tách nhỏ theo phần; mỗi công việc ghi một commit gợi ý, được tách thêm khi công việc có nhiều phần.
- **Khối dự phòng:** công việc có tiêu đề bắt đầu bằng 'Khối dự phòng' chỉ nhận phần trễ hoặc lỗi của các công việc được liệt kê trong ngoặc, không nhận việc mới; giờ dự phòng được đặt rải theo tuần (mục 5).
- **Không có công việc điều kiện:** mỗi việc trong kế hoạch có giờ cụ thể và nằm trong phạm vi; việc ngoài phạm vi (DP_01 mục 1) không xuất hiện.
- **Kết quả test:** mọi kết quả ghi trong DP_03 là 'Chưa chạy' cho tới khi chạy thật.
- **Thứ tự cột trong mỗi công việc:** yêu cầu; tệp và lớp; việc làm; đầu vào (kèm loại nguồn); đầu ra; test; commit; tiêu chí xong; việc cắt hoặc dời nếu trễ.


## 2. Tổng quan 30 ngày

| Ngày | Long: công việc [tính năng] giờ | Vương: công việc [tính năng] giờ | Tính năng chính trong ngày |
|---|---|---|---|
| DP-1 (Thứ Tư 11/11/2026) | DP-1-L1 [XC] 1; DP-1-L2 [XC] 0,5; DP-1-L3 [TN-2] 0,5 | DP-1-V1 [TN-1] 2 | TN-1, TN-2 |
| DP-2 (Thứ Năm 12/11/2026) | DP-2-L1 [TN-2] 1; DP-2-L2 [TN-2] 1 | DP-2-V1 [TN-1] 0,75; DP-2-V2 [TN-1] 0,75; DP-2-V3 [TN-1] 0,5 | TN-1, TN-2 |
| DP-3 (Thứ Sáu 13/11/2026) | DP-3-L1 [TN-2] 2 | DP-3-V1 [TN-1] 1,5; DP-3-V2 [Dự phòng] 0,5 | TN-1, TN-2 |
| DP-4 (Thứ Bảy 14/11/2026) | DP-4-L1 [TN-2] 1,5; DP-4-L2 [Dự phòng] 0,5 | DP-4-V1 [TN-1] 1,5; DP-4-V2 [Dự phòng] 0,5 | TN-1, TN-2 |
| DP-5 (Chủ nhật 15/11/2026) | DP-5-L1 [TN-2] 1,5; DP-5-L2 [Dự phòng] 0,5 | DP-5-V1 [TN-6] 2 | TN-2, TN-6 |
| DP-6 (Thứ Hai 16/11/2026) | DP-6-L1 [TN-2] 1,5; DP-6-L2 [Dự phòng] 0,5 | DP-6-V1 [TN-6] 0,5; DP-6-V2 [TN-6] 1,5 | TN-2, TN-6 |
| DP-7 (Thứ Ba 17/11/2026) | DP-7-L1 [TN-2] 2 | DP-7-V1 [TN-6] 0,5; DP-7-V2 [XC] 1,5 | TN-2, TN-6 |
| DP-8 (Thứ Tư 18/11/2026) | DP-8-L1 [TN-2] 1; DP-8-L2 [TN-2] 0,5; DP-8-L3 [Dự phòng] 0,5 | DP-8-V1 [TN-6] 1; DP-8-V2 [TN-2] 1 | TN-2, TN-6 |
| DP-9 (Thứ Năm 19/11/2026) | DP-9-L1 [TN-5] 0,5; DP-9-L2 [TN-5] 0,5; DP-9-L3 [TN-5] 0,5; DP-9-L4 [Dự phòng] 0,5 | DP-9-V1 [TN-6] 0,5; DP-9-V2 [TN-6] 1,5 | TN-5, TN-6 |
| DP-10 (Thứ Sáu 20/11/2026) | DP-10-L1 [TN-5] 1,5; DP-10-L2 [TN-5] 0,5 | DP-10-V1 [TN-1] 1,5; DP-10-V2 [Dự phòng] 0,5 | TN-1, TN-5 |
| DP-11 (Thứ Bảy 21/11/2026) | DP-11-L1 [TN-5] 1,5; DP-11-L2 [Dự phòng] 0,5 | DP-11-V1 [TN-4] 2 | TN-4, TN-5 |
| DP-12 (Chủ nhật 22/11/2026) | DP-12-L1 [TN-5] 2 | DP-12-V1 [TN-4] 1,5; DP-12-V2 [Dự phòng] 0,5 | TN-4, TN-5 |
| DP-13 (Thứ Hai 23/11/2026) | DP-13-L1 [TN-5] 1; DP-13-L2 [TN-2] 0,5; DP-13-L3 [Dự phòng] 0,5 | DP-13-V1 [TN-4] 1,5; DP-13-V2 [Dự phòng] 0,5 | TN-2, TN-4, TN-5 |
| DP-14 (Thứ Ba 24/11/2026) | DP-14-L1 [TN-3] 1; DP-14-L2 [TN-3] 1 | DP-14-V1 [TN-1] 2 | TN-1, TN-3 |
| DP-15 (Thứ Tư 25/11/2026) | DP-15-L1 [TN-3] 1,5; DP-15-L2 [Dự phòng] 0,5 | DP-15-V1 [TN-1] 1; DP-15-V2 [TN-1] 1 | TN-1, TN-3 |
| DP-16 (Thứ Năm 26/11/2026) | DP-16-L1 [TN-3] 1; DP-16-L2 [TN-3] 1 | DP-16-V1 [TN-1] 0,5; DP-16-V2 [TN-1] 1; DP-16-V3 [Dự phòng] 0,5 | TN-1, TN-3 |
| DP-17 (Thứ Sáu 27/11/2026) | DP-17-L1 [TN-3] 2 | DP-17-V1 [TN-4] 2 | TN-3, TN-4 |
| DP-18 (Thứ Bảy 28/11/2026) | DP-18-L1 [TN-3] 1; DP-18-L2 [TN-3] 1 | DP-18-V1 [TN-4] 2 | TN-3, TN-4 |
| DP-19 (Chủ nhật 29/11/2026) | DP-19-L1 [TN-3] 2 | DP-19-V1 [TN-4] 2 | TN-3, TN-4 |
| DP-20 (Thứ Hai 30/11/2026) | DP-20-L1 [TN-3] 1,5; DP-20-L2 [Dự phòng] 0,5 | DP-20-V1 [TN-4] 1; DP-20-V2 [TN-2] 1 | TN-2, TN-3, TN-4 |
| DP-21 (Thứ Ba 01/12/2026) | DP-21-L1 [TN-2] 1; DP-21-L2 [Dự phòng] 1 | DP-21-V1 [TN-6] 2 | TN-2, TN-6 |
| DP-22 (Thứ Tư 02/12/2026) | DP-22-L1 [TN-2] 1; DP-22-L2 [XC] 1 | DP-22-V1 [XC] 0,5; DP-22-V2 [TN-6] 1; DP-22-V3 [Dự phòng] 0,5 | TN-2, TN-6 |
| DP-23 (Thứ Năm 03/12/2026) | DP-23-L1 [XC] 1; DP-23-L2 [XC] 1 | DP-23-V1 [XC] 1; DP-23-V2 [XC] 1 | Tài liệu và quy trình chung |
| DP-24 (Thứ Sáu 04/12/2026) | DP-24-L1 [XC] 1,5; DP-24-L2 [Dự phòng] 0,5 | DP-24-V1 [XC] 1; DP-24-V2 [Dự phòng] 1 | Tài liệu và quy trình chung |
| DP-25 (Thứ Bảy 05/12/2026) | DP-25-L1 [XC] 0,5; DP-25-L2 [XC] 1; DP-25-L3 [Dự phòng] 0,5 | DP-25-V1 [XC] 0,5; DP-25-V2 [XC] 1; DP-25-V3 [Dự phòng] 0,5 | Tài liệu và quy trình chung |
| DP-26 (Chủ nhật 06/12/2026) | DP-26-L1 [XC] 1; DP-26-L2 [XC] 1 | DP-26-V1 [XC] 1; DP-26-V2 [Dự phòng] 1 | Tài liệu và quy trình chung |
| DP-27 (Thứ Hai 07/12/2026) | DP-27-L1 [XC] 1,5; DP-27-L2 [Dự phòng] 0,5 | DP-27-V1 [XC] 1; DP-27-V2 [Dự phòng] 1 | Tài liệu và quy trình chung |
| DP-28 (Thứ Ba 08/12/2026) | DP-28-L1 [XC] 1,5; DP-28-L2 [Dự phòng] 0,5 | DP-28-V1 [XC] 1,5; DP-28-V2 [Dự phòng] 0,5 | Tài liệu và quy trình chung |
| DP-29 (Thứ Tư 09/12/2026) | DP-29-L1 [XC] 1,5; DP-29-L2 [Dự phòng] 0,5 | DP-29-V1 [XC] 1; DP-29-V2 [Dự phòng] 1 | Tài liệu và quy trình chung |
| DP-30 (Thứ Năm 10/12/2026) | DP-30-L1 [XC] 1; DP-30-L2 [Dự phòng] 1 | DP-30-V1 [XC] 1; DP-30-V2 [Dự phòng] 1 | Tài liệu và quy trình chung |

Chú thích: `[XC]` là việc chung (hợp đồng, quy trình, tài liệu, hồi quy). `[Dự phòng]` là khối dự phòng.


## 3. Công việc theo ngày và theo người

Mỗi ngày có hai khối (Long, Vương). Mỗi khối bắt đầu bằng một câu mục tiêu của ngày và tổng giờ.


### DP-1 (Thứ Tư 11/11/2026)


**Long — mục tiêu ngày:** Hoàn tất hợp đồng C1: UserSessionCleaner, UserSessionCleaners, SessionCleanerModule và vòng gọi trong LogoutRepositoryImpl; hợp đồng C2: TransactionPrefillArgs và đối số điều hướng prefill trong nav_graph; xác minh phụ thuộc Gradle (CXM-10): ML Kit, SwipeRefreshLayout, lifecycle-process; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-1-L1` — Hợp đồng C1: UserSessionCleaner, UserSessionCleaners, SessionCleanerModule và vòng gọi trong LogoutRepositoryImpl (1 giờ)

- Yêu cầu: NF-11.
- Tệp và lớp: `J/core/auth/UserSessionCleaner.java (mới)`; `J/core/auth/UserSessionCleaners.java (mới)`; `J/core/di/SessionCleanerModule.java (mới)`; `J/data/repository/LogoutRepositoryImpl.java (sửa)`; `TEST/core/auth/UserSessionCleanersTest.java (mới)`.
- Việc làm: 1) Tạo interface UserSessionCleaner { void clearForUser(@Nullable String userId); }. 2) Tạo UserSessionCleaners.clearAll(Set<UserSessionCleaner>, @Nullable String) gọi từng bộ dọn trong try/catch, ghi Timber.w không kèm dữ liệu. 3) Tạo SessionCleanerModule abstract với @Multibinds Set<UserSessionCleaner>. 4) Thêm tham số Set<UserSessionCleaner> vào constructor @Inject của LogoutRepositoryImpl và gọi UserSessionCleaners.clearAll(cleaners, userId) trong clearLocalSession, đặt sau khối if (userId != null) (khối xoá 5 bảng theo userId rồi gọi syncPreferences.clearPullCursors(userId)), nằm ngoài khối nên gọi cả khi userId null, trước syncPreferences.clearLastError() và authManager.logout(). 5) Viết TNX-U01 đến TNX-U03.
- Đầu vào (Mã đã có sẵn ở đầu dự án (không cần ai khác)): Mã hiện có: LogoutRepositoryImpl.clearLocalSession (data/repository/LogoutRepositoryImpl.java dòng 129 đến 152).
- Đầu ra: Hợp đồng C1 có trong nhánh develop; bộ dọn trống không đổi hành vi đăng xuất.
- Test: `TNX-U01`, `TNX-U02`, `TNX-U03`.
- Commit gợi ý: `feat: thêm UserSessionCleaner để dọn cấu hình theo người dùng khi đăng xuất`.
- Tiêu chí xong: Build debug thành công; 3 test TNX-U01..U03 đạt; test LogoutUseCaseTest hiện có vẫn đạt; app mở được.
- Cắt hoặc dời nếu trễ: Giữ nguyên toàn bộ; đây là hợp đồng cho Vương (DP-22-V1), không được cắt. Nếu trễ: bỏ tạo SessionCleanerModule trước, giữ interface và UserSessionCleaners.

#### `DP-1-L2` — Hợp đồng C2: TransactionPrefillArgs và đối số điều hướng prefill trong nav_graph (0,5 giờ)

- Yêu cầu: FIN-20.
- Tệp và lớp: `J/presentation/transaction/TransactionPrefillArgs.java (mới)`; `R/navigation/nav_graph.xml (sửa)`; `ANDROIDTEST/presentation/transaction/TransactionPrefillArgsInstrumentedTest.java (mới)`.
- Việc làm: 1) Tạo lớp hằng số với 6 khoá: prefillAmount (long, mặc định 0), prefillType (string, mặc định rỗng), prefillOccurredAt (long, mặc định 0), prefillNote (string, nullable), prefillCategoryId (string, nullable), prefillRecurringDay (int, mặc định 0) và hàm toBundle. 2) Trong nav_graph.xml thêm 6 thẻ <argument> với defaultValue tương ứng vào fragment addEditTransactionFragment, giữ nguyên argument transactionId. 3) Viết TNX-I01.
- Đầu vào (Mã đã có sẵn ở đầu dự án (không cần ai khác)): Mã hiện có: nav_graph.xml (addEditTransactionFragment chỉ có argument transactionId).
- Đầu ra: Hợp đồng C2 có trong develop; mở form từ mọi nơi hiện có không đổi hành vi.
- Test: `TNX-I01`.
- Commit gợi ý: `feat: thêm hằng số và đối số điều hướng điền sẵn cho form giao dịch`.
- Tiêu chí xong: Build debug thành công; TNX-I01 đạt trên emulator; mở form Thêm và Sửa vẫn hoạt động.
- Cắt hoặc dời nếu trễ: Giữ nguyên; là hợp đồng cho Vương (DP-7-V2). Nếu trễ: dời TNX-I01 sang khối dự phòng DP-4-L2.

#### `DP-1-L3` — Xác minh phụ thuộc Gradle (CXM-10): ML Kit, SwipeRefreshLayout, lifecycle-process (0,5 giờ)

- Yêu cầu: AI-08, SYNC-10, SYNC-11.
- Tệp và lớp: `android/app/build.gradle.kts (sửa)`; `docs/TN2_TN5_KET_QUA_XAC_MINH.md (mới)`.
- Việc làm: 1) Thêm vào dependencies: com.google.android.gms:play-services-mlkit-text-recognition:19.0.2, androidx.swiperefreshlayout:swiperefreshlayout:1.2.0, androidx.lifecycle:lifecycle-process:2.8.7. 2) Sync Gradle và chạy gradlew.bat :app:dependencies, ghi phiên bản androidx.activity và androidx.core thực sự được giải quyết. 3) Nếu một phiên bản không tồn tại, ghi phiên bản thay thế gần nhất đã giải quyết được và lý do. 4) Ghi kết quả vào docs/TN2_TN5_KET_QUA_XAC_MINH.md mục CXM-10.
- Đầu vào (Việc xác minh hoặc chuẩn bị đầu vào, độc lập hoàn toàn): Mã hiện có: android/app/build.gradle.kts mục dependencies; tài liệu chính thức đã tra ở DP_02 mục 0.
- Đầu ra: docs/TN2_TN5_KET_QUA_XAC_MINH.md có mục CXM-10; build debug thành công với 3 thư viện mới.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: thêm thư viện ML Kit, SwipeRefreshLayout và lifecycle-process`.
- Tiêu chí xong: Build debug thành công, app mở được, mục CXM-10 ghi đủ phiên bản đã giải quyết.
- Cắt hoặc dời nếu trễ: Không cắt (mọi tác vụ sau cần). Nếu phiên bản sai: dùng phiên bản thay thế đã ghi và cập nhật DP_02 mục 2.5.


**Vương — mục tiêu ngày:** Hoàn tất xác minh Supabase Auth cho quên mật khẩu và đổi mật khẩu (CXM-01 đến CXM-06); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-1-V1` — Xác minh Supabase Auth cho quên mật khẩu và đổi mật khẩu (CXM-01 đến CXM-06) (2 giờ)

- Yêu cầu: AUTH-14, AUTH-15, AUTH-16.
- Tệp và lớp: `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (mới)`.
- Việc làm: 1) Trong Supabase Dashboard mục Authentication, mở mẫu email 'Reset password' và sửa nội dung dùng {{ .Token }} thay cho {{ .ConfirmationURL }} (CXM-01). 2) Dùng một tài khoản thử (email của Vương) và công cụ HTTP (curl hoặc Postman) gọi POST auth/v1/recover, POST auth/v1/verify (type recovery), PUT auth/v1/user: ghi mã trạng thái, tên trường JSON và error_code cho các trường hợp thành công, mã sai, mã hết hạn, mật khẩu trùng mật khẩu cũ, mật khẩu yếu, email chưa đăng ký, gọi lại trong 60 giây (CXM-02, CXM-03). 3) Ghi thời hạn mã thực tế và độ dài mật khẩu tối thiểu (CXM-04, CXM-05). 4) Ghi trạng thái 'Confirm email' và nhà cung cấp SMTP đang dùng, hạn mức email mỗi giờ (CXM-06). 5) Ghi kết quả vào docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md, tuyệt đối không ghi mật khẩu, mã OTP hoặc token thật (chỉ ghi dạng 'mã 6 chữ số', 'token đã ẩn').
- Đầu vào (Việc xác minh hoặc chuẩn bị đầu vào, độc lập hoàn toàn): Tài khoản Supabase của nhóm và tài liệu chính thức đã tra ở DP_02 mục 0 (không phụ thuộc người khác).
- Đầu ra: docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md với 6 mục CXM; bảng mã lỗi cần ánh xạ cho DP-2-V2.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: ghi kết quả xác minh Supabase cho quên và đổi mật khẩu`.
- Tiêu chí xong: Cả 6 mục CXM-01 đến CXM-06 có kết luận hoặc ghi rõ không xác minh được và lý do; không có bí mật trong tệp.
- Cắt hoặc dời nếu trễ: Không cắt (mọi tác vụ TN-1 cần). Nếu email thử bị giới hạn 2 email mỗi giờ: ghi lại, chạy các bước còn lại sau 60 phút trong cùng khối thời gian, phần chưa chạy được chuyển sang DP-3-V2 (khối dự phòng).


### DP-2 (Thứ Năm 12/11/2026)


**Long — mục tiêu ngày:** Hoàn tất chụp bộ ảnh hoá đơn của Long (10 tờ) và ghi giá trị đúng; ReceiptImageStore, file_paths.xml, Manifest và test instrumented; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-2-L1` — Chụp bộ ảnh hoá đơn của Long (10 tờ) và ghi giá trị đúng (1 giờ)

- Yêu cầu: AI-08, AI-13.
- Tệp và lớp: ~/plix_receipts/long/ (ngoài kho git, không commit); ~/plix_receipts/long/receipts_long.csv (ngoài kho git).
- Việc làm: 1) Chụp 10 hoá đơn thật theo bảng đa dạng ở DP_03 mục 3.2 (siêu thị, quán cà phê, quán ăn, cửa hàng tiện lợi, hoá đơn nhăn, thiếu sáng). 2) Với mỗi tờ ghi vào CSV: tên tệp, tổng tiền đúng, ngày đúng, tên cửa hàng đúng, loại giấy, điều kiện chụp. 3) Không đưa ảnh hoặc CSV vào kho git.
- Đầu vào (Việc xác minh hoặc chuẩn bị đầu vào, độc lập hoàn toàn): Hoá đơn giấy thật của Long (không phụ thuộc mã hay người khác).
- Đầu ra: 10 ảnh và CSV giá trị đúng trên máy của Long.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `(không commit; ảnh và CSV nằm ngoài kho)`.
- Tiêu chí xong: 10 hoá đơn có đủ cột trong CSV; ảnh rõ chữ ít nhất ở vùng tổng tiền.
- Cắt hoặc dời nếu trễ: Nếu chỉ chụp được ít hơn 10: ghi số thực tế, phần thiếu bù ở DP-4-L2 (khối dự phòng); tổng 2 người vẫn phải từ 15 tờ.

#### `DP-2-L2` — ReceiptImageStore, file_paths.xml, Manifest và test instrumented (1 giờ)

- Yêu cầu: SEC-10, AI-08.
- Tệp và lớp: `J/data/ocr/ReceiptImageStore.java (mới)`; `R/xml/file_paths.xml (sửa)`; `android/app/src/main/AndroidManifest.xml (sửa)`; `ANDROIDTEST/data/ocr/ReceiptImageStoreInstrumentedTest.java (mới)`.
- Việc làm: 1) ReceiptImageStore (@Singleton, @ApplicationContext): newCaptureFile() tạo cacheDir/receipts/receipt_<millis>.jpg; uriFor(File) dùng FileProvider.getUriForFile với authority applicationId + '.fileprovider'; delete(File); deleteAll(). 2) Thêm vào file_paths.xml dòng <cache-path name="receipts" path="receipts/" /> bên cạnh exports. 3) Trong Manifest thêm <uses-feature android:name="android.hardware.camera" android:required="false" /> và trong <application> thêm <meta-data android:name="com.google.mlkit.vision.DEPENDENCIES" android:value="ocr" />; không thêm quyền CAMERA. 4) Viết TN2-I01, TN2-I02.
- Đầu vào (Mã đã có sẵn ở đầu dự án (không cần ai khác)): Mã hiện có: file_paths.xml chỉ có exports; AndroidManifest.xml đã có FileProvider ${applicationId}.fileprovider.
- Đầu ra: ReceiptImageStore dùng được; Manifest có meta-data ML Kit.
- Test: `TN2-I01`, `TN2-I02`.
- Commit gợi ý: `feat: thêm kho ảnh tạm cho quét hoá đơn và khai báo Manifest`.
- Tiêu chí xong: TN2-I01, TN2-I02 đạt; build debug thành công; xuất CSV (FileProvider exports) vẫn hoạt động.
- Cắt hoặc dời nếu trễ: Không cắt SEC-10. Nếu trễ: dời TN2-I02 sang DP-4-L2.


**Vương — mục tiêu ngày:** Hoàn tất DTO và AuthApiService: recover, verifyRecovery, updateUser; ErrorMapper: ánh xạ lỗi quên và đổi mật khẩu cùng 2 test; FormValidator: validateNewPassword, validateRecoveryEmail, validateRecoveryCode và 5 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-2-V1` — DTO và AuthApiService: recover, verifyRecovery, updateUser (0,75 giờ)

- Yêu cầu: AUTH-14, AUTH-15.
- Tệp và lớp: `J/data/remote/dto/RecoverRequestDto.java (mới)`; `J/data/remote/dto/VerifyOtpRequestDto.java (mới)`; `J/data/remote/dto/UpdateUserRequestDto.java (mới)`; `J/data/remote/api/AuthApiService.java (sửa)`.
- Việc làm: 1) Tạo 3 DTO theo mẫu data/remote/dto/AuthRequestDto: RecoverRequestDto(email), VerifyOtpRequestDto(type = "recovery", email, token), UpdateUserRequestDto(password), dùng @SerializedName khớp tên trường đã xác minh ở DP-1-V1. 2) Thêm vào AuthApiService: @POST("auth/v1/recover") recover, @POST("auth/v1/verify") verifyRecovery trả AuthResponseDto, @PUT("auth/v1/user") updateUser với @Header("Authorization") String bearer. Giữ nguyên signup, login, refresh. 3) Không ghi log nội dung body.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN DP-1-V1) và mã hiện có AuthApiService.
- Đầu ra: 3 DTO và 3 phương thức Retrofit biên dịch được.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm DTO và API Supabase cho đặt lại mật khẩu`.
- Tiêu chí xong: Build debug thành công; AuthViewModelTest hiện có vẫn đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-2-V2` — ErrorMapper: ánh xạ lỗi quên và đổi mật khẩu cùng 2 test (0,75 giờ)

- Yêu cầu: AUTH-16.
- Tệp và lớp: `J/core/error/ErrorMapper.java (sửa)`; `TEST/core/error/ErrorMapperTest.java (sửa)`.
- Việc làm: 1) Trong mapAuthHttpCode thêm nhánh cho các error_code đã xác minh ở DP-1-V1: mã sai hoặc hết hạn -> 'Mã xác nhận không đúng hoặc đã hết hạn'; mật khẩu trùng -> 'Mật khẩu mới phải khác mật khẩu hiện tại'; giữ nguyên các nhánh invalid_credentials, user_already_exists, weak_password, email_address_invalid, 429 và 5xx. 2) Nếu CXM-02 cho thấy mã khác dự kiến, dùng mã thật và ghi vào DP_02 mục 1.7. 3) Viết TN1-U01 và TN1-U02 trong ErrorMapperTest.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Bảng mã lỗi trong docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN DP-1-V1).
- Đầu ra: ErrorMapper có thêm 2 ánh xạ; 2 test đạt.
- Test: `TN1-U01`, `TN1-U02`.
- Commit gợi ý: `feat: ánh xạ lỗi Supabase cho đặt lại mật khẩu`.
- Tiêu chí xong: TN1-U01, TN1-U02 đạt; ErrorMapperTest hiện có vẫn đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-2-V3` — FormValidator: validateNewPassword, validateRecoveryEmail, validateRecoveryCode và 5 test (0,5 giờ)

- Yêu cầu: AUTH-14, AUTH-15.
- Tệp và lớp: `J/domain/validation/FormValidator.java (sửa)`; `TEST/domain/validation/FormValidatorTest.java (sửa)`.
- Việc làm: 1) Thêm validateNewPassword(String password, String confirm) (không rỗng, khớp ô nhập lại với thông báo 'Mật khẩu nhập lại không khớp' như AuthViewModel.PASSWORD_MISMATCH_MESSAGE; không kiểm tra độ dài ở app, cùng cách màn Đăng ký hiện có: AuthViewModel.register chỉ kiểm tra khớp, độ mạnh do Supabase quyết định và weak_password đi qua ErrorMapper, TN1-U05; hint 'tối thiểu 8 ký tự' lấy từ fragment_register.xml dòng 96; nếu CXM-05 cho thấy giá trị tối thiểu khác 8 thì ghi vào docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md và chuyển cho người dùng quyết định có đổi hint hay không, không tự đổi), validateRecoveryEmail(String) (cắt khoảng trắng, không rỗng; định dạng email do Supabase kiểm tra và ErrorMapper dịch email_address_invalid), validateRecoveryCode(String) (đúng 6 chữ số, bỏ khoảng trắng đầu cuối). 2) Trả lỗi bằng Result.Error kiểu ErrorType.VALIDATION kèm thông điệp tiếng Việt như các hàm validate hiện có. 3) Viết TN1-U03 đến TN1-U07.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Mã hiện có FormValidator (các hàm validate trả Result<Void>, J/domain/validation/FormValidator.java) và kết luận CXM-05 ở docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN).
- Đầu ra: 3 hàm mới và 5 test đạt.
- Test: `TN1-U03`, `TN1-U04`, `TN1-U05`, `TN1-U06`, `TN1-U07`.
- Commit gợi ý: `feat: thêm kiểm tra mật khẩu mới, email và mã xác nhận`.
- Tiêu chí xong: 5 test đạt; FormValidatorTest hiện có vẫn đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U03 đến U05, dời U06 và U07 sang DP-3-V2.


### DP-3 (Thứ Sáu 13/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReceiptTextParser, ReceiptParseResult và bộ chuẩn hoá chuỗi; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-3-L1` — ReceiptTextParser, ReceiptParseResult và bộ chuẩn hoá chuỗi (2 giờ)

- Yêu cầu: AI-13.
- Tệp và lớp: `J/domain/usecase/ocr/ReceiptTextParser.java (mới)`; `J/domain/usecase/ocr/ReceiptParseResult.java (mới)`.
- Việc làm: 1) ReceiptParseResult: Long totalAmount (nullable), TotalSource totalSource (KEYWORD, FALLBACK_MAX, NONE), LocalDate date (nullable), String storeName (nullable). 2) ReceiptTextParser.parse(List<String> lines, LocalDate today) theo đúng các bước của DP_02 mục 2.6: chuẩn hoá bằng java.text.Normalizer (NFD, bỏ dấu, đ thành d, chữ thường); từ khoá P1 và P2; danh sách loại trừ; dòng kế tiếp khi dòng nhãn không có số; chỉ nhận token tiền có nhóm nghìn hoặc hậu tố tiền tệ (hoặc 4 đến 12 chữ số trần khi cùng dòng với từ khoá tổng); dự phòng lấy số lớn nhất; ngày dd/MM/yyyy và biến thể, kiểm tra khoảng của FormValidator; tên cửa hàng ở 5 dòng đầu. 3) Không import android.*.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): Quy tắc đã chốt ở DP_02 mục 2.6 và hằng số FormValidator.MAX_AMOUNT, MAX_PAST_YEARS (domain/validation/FormValidator.java).
- Đầu ra: ReceiptTextParser biên dịch, dùng được từ test.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm bộ phân tích văn bản hoá đơn lấy tổng tiền, ngày và tên cửa hàng`.
- Tiêu chí xong: Biên dịch thành công, không có import android; chạy thử HD1 đến HD4 trả kết quả đúng (kiểm tra thật ở DP-4-L1).
- Cắt hoặc dời nếu trễ: Không cắt. Nếu trễ: hoàn tất ngày/tên cửa hàng ở DP-4-L2 và dời bước dự phòng 'số lớn nhất' sang DP-4-L1 cùng test.


**Vương — mục tiêu ngày:** Hoàn tất AuthManager: requestPasswordRecovery, resetPasswordWithCode, verifyCurrentPassword, changePassword; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-3-V1` — AuthManager: requestPasswordRecovery, resetPasswordWithCode, verifyCurrentPassword, changePassword (1,5 giờ)

- Yêu cầu: AUTH-14, AUTH-15, AUTH-16.
- Tệp và lớp: `J/core/auth/AuthManager.java (sửa)`.
- Việc làm: 1) Thêm interface lồng ActionCallback { void onSuccess(); void onError(String message); }. 2) requestPasswordRecovery(email, cb) gọi recover; resetPasswordWithCode(email, code, newPassword, cb) gọi verifyRecovery rồi updateUser bằng access_token của phản hồi, sau đó KHÔNG gọi saveSession và không lưu token; verifyCurrentPassword(currentPassword, cb) lấy email bằng getCurrentUserEmail(), gọi login endpoint hiện có (grant_type password) nhưng KHÔNG gọi saveSession; giữ access_token mới nhận được trong trường riêng tư verifiedAccessToken (chỉ trong RAM); changePassword(newPassword, cb) gọi updateUser với verifiedAccessToken (rồi đặt về null), nếu null thì dùng getAccessToken(); 401 thì báo 'Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại' qua ErrorMapper.mapHttpCode, không tự đăng xuất. 3) Lỗi qua ErrorMapper.mapAuthHttpCode; không ghi log mật khẩu, mã, token. 4) Không đổi chữ ký các phương thức đang có.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): AuthApiService, DTO và ErrorMapper mới (OWN DP-2); mã hiện có AuthManager (SimpleCallback, saveSession).
- Đầu ra: 4 phương thức mới; đăng nhập/đăng ký không đổi.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm luồng quên mật khẩu và đổi mật khẩu vào AuthManager`.
- Tiêu chí xong: Build debug thành công; AuthViewModelTest hiện có vẫn đạt; không có Timber nào nhận mật khẩu hoặc mã.
- Cắt hoặc dời nếu trễ: Nếu trễ: làm requestPasswordRecovery và resetPasswordWithCode trước (TN-1 quên mật khẩu), dời verifyCurrentPassword và changePassword vào DP-3-V2 và DP-10-V2.

#### `DP-3-V2` — Khối dự phòng (nhận phần trễ của: DP-1-V1, DP-2-V1, DP-2-V2, DP-2-V3, DP-3-V1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-4 (Thứ Bảy 14/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReceiptTextParserTest với 19 test trên dữ liệu cố định HD1 đến HD4 và biên; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-4-L1` — ReceiptTextParserTest với 19 test trên dữ liệu cố định HD1 đến HD4 và biên (1,5 giờ)

- Yêu cầu: AI-13.
- Tệp và lớp: `TEST/domain/usecase/ocr/ReceiptTextParserTest.java (mới)`.
- Việc làm: 1) Dựng 4 danh sách dòng HD1 đến HD4 đúng như DP_02 mục 2.7. 2) Viết TN2-U01 đến TN2-U19 với today cố định 2026-11-08. 3) Chạy, sửa ReceiptTextParser khi test đúng đề bài phát hiện lỗi mã.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ReceiptTextParser từ DP-3-L1 (OWN) và số liệu tính tay ở DP_02 mục 2.7.
- Đầu ra: 19 test đạt.
- Test: `TN2-U01`, `TN2-U02`, `TN2-U03`, `TN2-U04`, `TN2-U05`, `TN2-U06`, `TN2-U07`, `TN2-U08`, `TN2-U09`, `TN2-U10`, `TN2-U11`, `TN2-U12`, `TN2-U13`, `TN2-U14`, `TN2-U15`, `TN2-U16`, `TN2-U17`, `TN2-U18`, `TN2-U19`.
- Commit gợi ý: `chore: thêm 19 test cho bộ phân tích hoá đơn`.
- Tiêu chí xong: 19 test đạt, 0 lỗi; build debug thành công.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U01 đến U12 (dữ liệu và định dạng), dời U13 đến U19 vào DP-5-L2.

#### `DP-4-L2` — Khối dự phòng (nhận phần trễ của: DP-3-L1, DP-4-L1, DP-2-L1, DP-2-L2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất ForgotPasswordViewModel và 5 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-4-V1` — ForgotPasswordViewModel và 5 test (1,5 giờ)

- Yêu cầu: AUTH-14, AUTH-16.
- Tệp và lớp: `J/presentation/auth/ForgotPasswordViewModel.java (mới)`; `TEST/presentation/auth/ForgotPasswordViewModelTest.java (mới)`; `TEST/presentation/auth/FakeAuthManagerForRecovery.java (mới)`.
- Việc làm: 1) ViewModel Hilt với AuthManager: enum Step { ENTER_EMAIL, ENTER_CODE }; RESEND_COOLDOWN_MILLIS = 60_000; requestCode(email), canResend(long now), resetPassword(code, newPassword, confirm); LiveData<Step> getStep(), LiveData<UiState<Void>> getRequestCodeState() và getResetState(); trạng thái bước lưu trong SavedStateHandle (email và Step, không lưu mã hay mật khẩu). 2) FakeAuthManagerForRecovery extends AuthManager, ghi đè 2 phương thức mới (theo cách AuthViewModelTest đang tạo AuthManager giả). 3) Viết TN1-U08 đến TN1-U12.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): AuthManager mới (OWN DP-3-V1) và FormValidator mới (OWN DP-2-V3).
- Đầu ra: ViewModel và 5 test đạt.
- Test: `TN1-U08`, `TN1-U09`, `TN1-U10`, `TN1-U11`, `TN1-U12`.
- Commit gợi ý: `feat: thêm ForgotPasswordViewModel hai bước nhập email và nhập mã`.
- Tiêu chí xong: 5 test đạt; build debug thành công.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U08 đến U10, dời U11 và U12 vào DP-4-V2.

#### `DP-4-V2` — Khối dự phòng (nhận phần trễ của: DP-3-V1, DP-4-V1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-5 (Chủ nhật 15/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReceiptOcrEngine, MlKitReceiptOcrEngine, ReceiptRepository(+Impl) và OcrModule; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-5-L1` — ReceiptOcrEngine, MlKitReceiptOcrEngine, ReceiptRepository(+Impl) và OcrModule (1,5 giờ)

- Yêu cầu: AI-08, SEC-10.
- Tệp và lớp: `J/data/ocr/ReceiptOcrEngine.java (mới)`; `J/data/ocr/MlKitReceiptOcrEngine.java (mới)`; `J/data/repository/ReceiptRepository.java (mới)`; `J/data/repository/ReceiptCaptureTarget.java (mới)`; `J/data/repository/ReceiptRepositoryImpl.java (mới)`; `J/core/di/OcrModule.java (mới)`.
- Việc làm: 1) ReceiptOcrEngine: void recognize(String imageUriString, RepositoryCallback<List<String>> cb). 2) MlKitReceiptOcrEngine dùng TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS), InputImage.fromFilePath(context, Uri.parse(imageUriString)), trả danh sách dòng từ Text.getTextBlocks()/getLines() theo thứ tự trên xuống; lỗi qua ErrorMapper.mapThrowable; không ghi log nội dung. 3) ReceiptRepository: createCapture(cb) -> ReceiptCaptureTarget{uriString, token}; recognize(uriString, cb); deleteCapture(token); chạy trên AppExecutors.diskIO()/mainThread() như AiRepositoryImpl. 4) OcrModule @Binds ReceiptOcrEngine và ReceiptRepository (không sửa DataModule).
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ReceiptImageStore từ DP-2-L2 (OWN); mẫu repository: data/repository/AiRepositoryImpl.java.
- Đầu ra: ReceiptRepository inject được; có thể gọi recognize trên ảnh thử.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm bộ đọc chữ ML Kit và ReceiptRepository cho quét hoá đơn`.
- Tiêu chí xong: Build debug thành công; gọi thử recognize trên một ảnh trả về danh sách dòng (kiểm tra thủ công ở DP-8-L2).
- Cắt hoặc dời nếu trễ: Không cắt. Nếu trễ: dời OcrModule và ReceiptRepositoryImpl.deleteCapture sang DP-5-L2.

#### `DP-5-L2` — Khối dự phòng (nhận phần trễ của: DP-5-L1, DP-4-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất RecurringCandidate và DetectRecurringCandidatesUseCase (phần 1: lọc, gom nhóm, neo); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-5-V1` — RecurringCandidate và DetectRecurringCandidatesUseCase (phần 1: lọc, gom nhóm, neo) (2 giờ)

- Yêu cầu: FIN-17.
- Tệp và lớp: `J/domain/usecase/transaction/RecurringCandidate.java (mới)`; `J/domain/usecase/transaction/DetectRecurringCandidatesUseCase.java (mới)`.
- Việc làm: 1) RecurringCandidate (bất biến): type, categoryId, amount, dayOfMonth, note (nullable), consecutiveMonths, lastOccurredAt, key = type + '|' + categoryId. 2) DetectRecurringCandidatesUseCase.execute(List<TransactionEntity> all, List<TransactionEntity> activeTemplates, Set<String> dismissedKeys, String userId, LocalDate today, ZoneId zone) với hằng MIN_CONSECUTIVE_MONTHS = 3, AMOUNT_TOLERANCE_PERCENT = 10, DAY_TOLERANCE_DAYS = 3, LOOKBACK_MONTHS = 12. Phần 1 làm bước lọc giao dịch đủ điều kiện (chưa xoá, đúng userId, recurrenceParentId null, không phải mẫu, categoryId khác null, amount > 0, occurredAt không sau cuối hôm nay), gom theo type|categoryId, bỏ nhóm có mẫu định kỳ đang hoạt động cùng type và category, xác định tháng 'đơn' (đúng 1 giao dịch) và neo (tháng gần nhất phải là tháng hiện tại hoặc tháng trước và là tháng đơn). Không import android.*. Dùng java.time.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Quy tắc đã chốt ở DP_02 mục 7.3 và mã hiện có TransactionEntity (data/local/entity).
- Đầu ra: Lớp biên dịch được với phần 1 hoàn tất.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm lớp phát hiện giao dịch lặp hằng tháng (phần lọc và neo)`.
- Tiêu chí xong: Biên dịch thành công, không import android.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu trễ: phần 1 hoàn tất ở DP-6-V1 cùng phần 2.


### DP-6 (Thứ Hai 16/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReceiptScanViewModel và 5 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-6-L1` — ReceiptScanViewModel và 5 test (1,5 giờ)

- Yêu cầu: AI-08, SEC-10.
- Tệp và lớp: `J/presentation/transaction/ReceiptScanViewModel.java (mới)`; `J/presentation/transaction/ReceiptPrefill.java (mới)`; `TEST/presentation/transaction/ReceiptScanViewModelTest.java (mới)`; `TEST/presentation/transaction/FakeReceiptRepository.java (mới)`.
- Việc làm: 1) ViewModel Hilt với ReceiptRepository và ReceiptTextParser: onCaptureRequested(), onImageCaptured(token, uriString), onImagePicked(uriString), onCaptureCancelled(); LiveData<UiState<ReceiptPrefill>> getScanState(). 2) ReceiptPrefill giữ amount, type 'expense', occurredAt (đầu ngày), note, lowConfidence. 3) Xoá ảnh tạm qua repository.deleteCapture ngay khi OCR xong, khi huỷ và trong onCleared; không xoá ảnh chọn từ thư viện. 4) Viết TN2-U20 đến TN2-U24 với FakeReceiptRepository.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ReceiptRepository (hợp đồng DP_02 phần B, OWN từ DP-5-L1) và ReceiptTextParser (OWN).
- Đầu ra: ViewModel và 5 test đạt.
- Test: `TN2-U20`, `TN2-U21`, `TN2-U22`, `TN2-U23`, `TN2-U24`.
- Commit gợi ý: `feat: thêm ReceiptScanViewModel xử lý quét hoá đơn`.
- Tiêu chí xong: 5 test đạt; build debug thành công.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U20 và U21, dời U22 đến U24 vào DP-6-L2.

#### `DP-6-L2` — Khối dự phòng (nhận phần trễ của: DP-6-L1, DP-5-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất DetectRecurringCandidatesUseCase (phần 2: đi lùi theo tháng, dung sai, sắp xếp) và test U01 đến U12; DetectRecurringCandidatesUseCaseTest phần 1 (TN6-U01 đến TN6-U12); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-6-V1` — DetectRecurringCandidatesUseCase (phần 2: đi lùi theo tháng, dung sai, sắp xếp) và test U01 đến U12 (0,5 giờ)

- Yêu cầu: FIN-17.
- Tệp và lớp: `J/domain/usecase/transaction/DetectRecurringCandidatesUseCase.java (sửa)`.
- Việc làm: Hoàn tất thuật toán: lấy giao dịch neo làm tham chiếu; đi lùi từng tháng liên tiếp, mỗi tháng phải là tháng đơn, |số tiền - tham chiếu| * 100 <= tham chiếu * 10 và lệch ngày <= 3 so với min(ngày tham chiếu, số ngày của tháng); dừng ở tháng đầu tiên không khớp hoặc hết LOOKBACK_MONTHS; chuỗi >= 3 tháng thành ứng viên; loại khoá đã bỏ qua; sắp xếp theo số tháng giảm dần, số tiền giảm dần, key tăng dần.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần 1 (OWN DP-5-V1) và số liệu BD1 đến BD20 ở DP_02 mục 7.4.
- Đầu ra: Thuật toán hoàn chỉnh.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: hoàn tất thuật toán phát hiện giao dịch lặp hằng tháng`.
- Tiêu chí xong: Biên dịch thành công; chạy thử BD1 (3 tháng khớp) ra 1 ứng viên (kiểm tra thật ở tác vụ kế tiếp).
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-6-V2` — DetectRecurringCandidatesUseCaseTest phần 1 (TN6-U01 đến TN6-U12) (1,5 giờ)

- Yêu cầu: FIN-17, FIN-18.
- Tệp và lớp: `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java (mới)`.
- Việc làm: Dựng bộ dữ liệu BD1 đến BD12 đúng như DP_02 mục 7.4 (today cố định 2026-11-08, zone Asia/Ho_Chi_Minh); viết TN6-U01 đến TN6-U12; sửa thuật toán khi test đúng đề bài phát hiện lỗi mã.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): DetectRecurringCandidatesUseCase (OWN DP-5-V1, DP-6-V1) và số liệu DP_02 mục 7.4.
- Đầu ra: 12 test đạt.
- Test: `TN6-U01`, `TN6-U02`, `TN6-U03`, `TN6-U04`, `TN6-U05`, `TN6-U06`, `TN6-U07`, `TN6-U08`, `TN6-U09`, `TN6-U10`, `TN6-U11`, `TN6-U12`.
- Commit gợi ý: `chore: thêm 12 test đầu cho thuật toán phát hiện giao dịch lặp`.
- Tiêu chí xong: 12 test đạt, 0 lỗi.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U01 đến U08, dời U09 đến U12 vào DP-7-V1.


### DP-7 (Thứ Ba 17/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReceiptScanFragment, fragment_receipt_scan.xml và đích điều hướng receiptScanFragment; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-7-L1` — ReceiptScanFragment, fragment_receipt_scan.xml và đích điều hướng receiptScanFragment (2 giờ)

- Yêu cầu: AI-08, SEC-10.
- Tệp và lớp: `J/presentation/transaction/ReceiptScanFragment.java (mới)`; `R/layout/fragment_receipt_scan.xml (mới)`; `R/navigation/nav_graph.xml (sửa)`.
- Việc làm: 1) Layout theo DP_02 mục 2.2: nút 'Chụp ảnh' (buttonCapture), 'Chọn từ thư viện' (buttonPickGallery), vùng trạng thái đang đọc (layoutScanLoading dùng layout_state_loading), khối lỗi (layoutScanError với textScanError, buttonEnterManually), dòng gợi ý quyền riêng tư (textScanPrivacy). 2) Fragment dùng registerForActivityResult với ActivityResultContracts.TakePicture và PickVisualMedia, bắt ActivityNotFoundException hiện Snackbar. 3) Khi OCR thành công điều hướng tới addEditTransactionFragment bằng TransactionPrefillArgs.toBundle với popUpTo receiptScanFragment inclusive. 4) Thêm <fragment android:id="@+id/receiptScanFragment"> vào homeGraph trong nav_graph.xml.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ReceiptScanViewModel (OWN DP-6-L1), TransactionPrefillArgs (OWN DP-1-L2), mẫu UI: fragment_quick_add_nl.xml và QuickAddNlFragment.
- Đầu ra: Màn Quét hoá đơn chạy được; điều hướng tới form kèm đối số (form chưa đọc đối số cho tới khi Vương xong DP-7-V2, không ảnh hưởng chạy app).
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm màn Quét hoá đơn chụp hoặc chọn ảnh`.
- Tiêu chí xong: Build debug thành công; mở màn bằng ID, chụp hoặc chọn ảnh, thấy trạng thái đang đọc rồi form mở ra; không crash.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu trễ: dời khối lỗi 'Nhập tay' sang DP-8-L3.


**Vương — mục tiêu ngày:** Hoàn tất DetectRecurringCandidatesUseCaseTest phần 2 (TN6-U13 đến TN6-U21); AddEditTransactionViewModel nhận prefill từ TransactionPrefillArgs và 5 test (TNX-U04 đến TNX-U08); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-7-V1` — DetectRecurringCandidatesUseCaseTest phần 2 (TN6-U13 đến TN6-U21) (0,5 giờ)

- Yêu cầu: FIN-17, FIN-18.
- Tệp và lớp: `TEST/domain/usecase/transaction/DetectRecurringCandidatesUseCaseTest.java (sửa)`.
- Việc làm: Thêm bộ dữ liệu BD13 đến BD20 và TN6-U13 đến TN6-U21 (biên dung sai 10%, 3 ngày, tháng thiếu, tháng có 2 giao dịch, đã bỏ qua, ngày 31 kẹp tháng 30 ngày, qua năm).
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Thuật toán (OWN) và số liệu DP_02 mục 7.4.
- Đầu ra: 9 test đạt.
- Test: `TN6-U13`, `TN6-U14`, `TN6-U15`, `TN6-U16`, `TN6-U17`, `TN6-U18`, `TN6-U19`, `TN6-U20`, `TN6-U21`.
- Commit gợi ý: `chore: thêm 9 test biên cho thuật toán phát hiện giao dịch lặp`.
- Tiêu chí xong: 9 test đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: dời U19 đến U21 vào DP-8-V1.

#### `DP-7-V2` — AddEditTransactionViewModel nhận prefill từ TransactionPrefillArgs và 5 test (TNX-U04 đến TNX-U08) (1,5 giờ)

- Yêu cầu: FIN-20.
- Tệp và lớp: `J/presentation/transaction/AddEditTransactionViewModel.java (sửa)`; `TEST/presentation/transaction/AddEditTransactionViewModelTest.java (sửa)`.
- Việc làm: 1) Trong initDefaultsForAdd (chế độ Thêm) đọc từ SavedStateHandle các khoá prefillAmount, prefillType, prefillOccurredAt, prefillNote, prefillCategoryId, prefillRecurringDay (tên khớp TransactionPrefillArgs của Long); khi có giá trị > 0 hoặc không rỗng điền vào draft tương ứng (draft_amount, draft_type, draft_occurred_at, draft_note, draft_category_id, draft_recurring + draft_recurring_day); prefillNote không rỗng thì gọi setNote một lần để kích hoạt gợi ý danh mục hiện có; chế độ Sửa bỏ qua prefill; không có prefill thì giữ mặc định hiện tại. 2) Không đổi chữ ký hàm công khai đang có và ID layout. 3) Viết TNX-U04 đến TNX-U08.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): TransactionPrefillArgs và nav_graph (Long hoàn tất ở DP-1-L2, cách 6 ngày); mã hiện có AddEditTransactionViewModel. Phụ thuộc chéo: `DP-1-L2` (DP-1 (11/11/2026), cách 6 ngày).
- Đầu ra: Form nhận prefill; 5 test đạt.
- Test: `TNX-U04`, `TNX-U05`, `TNX-U06`, `TNX-U07`, `TNX-U08`.
- Commit gợi ý: `feat: form giao dịch nhận dữ liệu điền sẵn qua đối số điều hướng`.
- Tiêu chí xong: 5 test đạt; AddEditTransactionViewModelTest hiện có vẫn đạt; mở form Thêm và Sửa không đổi hành vi.
- Cắt hoặc dời nếu trễ: Không cắt (Long cần ở DP-13-L2). Nếu trễ: giữ TNX-U04, TNX-U05, TNX-U06 và hoàn tất 2 test còn lại ở DP-8-V1.


### DP-8 (Thứ Tư 18/11/2026)


**Long — mục tiêu ngày:** Hoàn tất mục 'Quét hoá đơn' trong ExpandableFabView và nối vào Home, Giao dịch; kiểm thử thủ công quét hoá đơn: camera không CAMERA, thư viện, ảnh tạm, CXM-08 và CXM-09; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-8-L1` — Mục 'Quét hoá đơn' trong ExpandableFabView và nối vào Home, Giao dịch (1 giờ)

- Yêu cầu: AI-08.
- Tệp và lớp: `J/presentation/common/ExpandableFabView.java (sửa)`; `R/layout/view_expandable_fab.xml (sửa)`; `J/presentation/transaction/HomeFragment.java (sửa)`; `J/presentation/transaction/TransactionListFragment.java (sửa)`.
- Việc làm: 1) Thêm thẻ cardFabScanReceipt vào view_expandable_fab.xml (cùng kiểu cardFabQuickAdd, có contentDescription) và hàm setOnScanReceiptClickListener trong ExpandableFabView; mục này không bị ẩn khi offline. 2) Trong HomeFragment và TransactionListFragment gọi setOnScanReceiptClickListener điều hướng tới R.id.receiptScanFragment (theo cách quickAddNlFragment đang dùng). 3) Không đổi ID đang dùng trong Java.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ExpandableFabView hiện có (2 thẻ: cardFabQuickAdd, cardFabAddTransaction), receiptScanFragment từ DP-7-L1 (OWN).
- Đầu ra: FAB có mục thứ ba mở màn Quét hoá đơn ở 2 màn.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm mục Quét hoá đơn vào nút thêm nhanh`.
- Tiêu chí xong: Build debug thành công; 2 màn đều mở được màn Quét; mục Nhập nhanh vẫn ẩn khi offline như cũ.
- Cắt hoặc dời nếu trễ: Nếu trễ: chỉ nối ở màn Giao dịch, nối Home ở DP-9-L4 (khối dự phòng).

#### `DP-8-L2` — Kiểm thử thủ công quét hoá đơn: camera không CAMERA, thư viện, ảnh tạm, CXM-08 và CXM-09 (0,5 giờ)

- Yêu cầu: AI-08, SEC-10.
- Tệp và lớp: `docs/TN2_TN5_KET_QUA_XAC_MINH.md (sửa)`.
- Việc làm: 1) Trên thiết bị hoặc emulator có Google Play: chạy TN2-M01, TN2-M02, TN2-M05. 2) Ghi vào docs/TN2_TN5_KET_QUA_XAC_MINH.md: CXM-08 (mô hình ML Kit lần đầu có cần mạng, hiện thông báo gì khi chưa sẵn sàng) và CXM-09 (chụp có cần quyền CAMERA khi không khai báo). 3) Ghi lỗi tìm thấy cho khối dự phòng.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Màn Quét hoá đơn (OWN DP-7-L1) và FAB (OWN DP-8-L1).
- Đầu ra: Mục CXM-08, CXM-09 có kết quả quan sát; danh sách lỗi (nếu có).
- Test: `TN2-M01`, `TN2-M02`, `TN2-M05`.
- Commit gợi ý: `docs: ghi kết quả xác minh ML Kit và chụp ảnh không quyền CAMERA`.
- Tiêu chí xong: 3 ca thủ công có kết quả ghi lại (Đạt/Không đạt kèm ghi chú).
- Cắt hoặc dời nếu trễ: Nếu CXM-09 cho thấy cần quyền CAMERA: dừng, ghi vào DP_01 mục 7 (Q3) và chuyển sang khối dự phòng DP-9-L4 để đổi sang CameraX theo phương án B.

#### `DP-8-L3` — Khối dự phòng (nhận phần trễ của: DP-7-L1, DP-8-L1, DP-8-L2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất RecurringSuggestionPreferences và test instrumented; chụp bộ ảnh hoá đơn của Vương (8 tờ) và ghi giá trị đúng; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-8-V1` — RecurringSuggestionPreferences và test instrumented (1 giờ)

- Yêu cầu: FIN-18, NF-11.
- Tệp và lớp: `J/data/recurring/RecurringSuggestionPreferences.java (mới)`; `ANDROIDTEST/data/recurring/RecurringSuggestionPreferencesInstrumentedTest.java (mới)`.
- Việc làm: 1) RecurringSuggestionPreferences (@Singleton, constructor @Inject nhận @ApplicationContext, KHÔNG implements UserSessionCleaner ở tác vụ này): file 'recurring_suggestion_prefs', StringSet khoá 'dismissed_<userId>'; Set<String> getDismissedKeys(String userId), void dismiss(String userId, String key), void clearForUser(@Nullable String userId) xoá khoá (cùng chữ ký với hàm của hợp đồng C1 để DP-22-V1 nối bằng method reference). 2) Không tạo module Hilt và không đăng ký bộ dọn ở tác vụ này (đăng ký ở DP-22-V1 sau khi hợp đồng C1 của Long có trong develop). 3) Viết TN6-I01.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): Chữ ký clearForUser(@Nullable String userId) theo hợp đồng C1 ở DP_02 mục 4.2 (Vương chỉ dùng chữ ký đã chốt trong tài liệu, không dùng mã của Long cho tới DP-22-V1).
- Đầu ra: Lớp lưu danh sách bỏ qua dùng được.
- Test: `TN6-I01`.
- Commit gợi ý: `feat: lưu danh sách gợi ý định kỳ đã bỏ qua theo người dùng`.
- Tiêu chí xong: TN6-I01 đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-8-V2` — Chụp bộ ảnh hoá đơn của Vương (8 tờ) và ghi giá trị đúng (1 giờ)

- Yêu cầu: AI-08, AI-13.
- Tệp và lớp: ~/plix_receipts/vuong/ (ngoài kho git, không commit); ~/plix_receipts/vuong/receipts_vuong.csv (ngoài kho git).
- Việc làm: 1) Chụp 8 hoá đơn thật theo bảng đa dạng DP_03 mục 3.2, khác loại với bộ của Long (ưu tiên hoá đơn in nhiệt phai, hoá đơn nhà hàng, hoá đơn có chiết khấu). 2) Ghi CSV: tên tệp, tổng tiền đúng, ngày đúng, tên cửa hàng đúng, loại giấy, điều kiện chụp. 3) Không đưa vào git.
- Đầu vào (Việc xác minh hoặc chuẩn bị đầu vào, độc lập hoàn toàn): Hoá đơn giấy thật của Vương (không phụ thuộc mã hay người khác).
- Đầu ra: 8 ảnh và CSV giá trị đúng.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `(không commit; ảnh và CSV nằm ngoài kho)`.
- Tiêu chí xong: 8 hoá đơn có đủ cột trong CSV.
- Cắt hoặc dời nếu trễ: Nếu chỉ chụp được ít hơn 8: ghi số thực tế và bù ở DP-10-V2; tổng hai người vẫn phải từ 15 tờ.


### DP-9 (Thứ Năm 19/11/2026)


**Long — mục tiêu ngày:** Hoàn tất SyncPreferences thời điểm đồng bộ thành công, ghi trong SyncWorker và xoá khi đăng xuất; SyncScheduler.requestSyncNow và SyncRepository: requestSyncNow, getLastSuccessAt, isOnline; LastSyncFormatter và 2 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-9-L1` — SyncPreferences thời điểm đồng bộ thành công, ghi trong SyncWorker và xoá khi đăng xuất (0,5 giờ)

- Yêu cầu: SYNC-12, NF-11.
- Tệp và lớp: `J/data/sync/SyncPreferences.java (sửa)`; `J/data/sync/SyncWorker.java (sửa)`; `J/data/repository/LogoutRepositoryImpl.java (sửa)`; `ANDROIDTEST/data/sync/SyncPreferencesLastSuccessInstrumentedTest.java (mới)`.
- Việc làm: 1) SyncPreferences thêm getLastSuccessAt(String userId), setLastSuccessAt(String userId, long), clearLastSuccessAt(String userId) với khoá last_success_at_<userId> kiểu long, trả 0 khi chưa có. 2) SyncWorker.doWorkLocked: ngay sau syncPreferences.clearLastError() (dòng 98) gọi syncPreferences.setLastSuccessAt(userId, System.currentTimeMillis()). 3) LogoutRepositoryImpl.clearLocalSession thêm syncPreferences.clearLastSuccessAt(userId) cạnh clearPullCursors. 4) Viết TN5-I01.
- Đầu vào (Mã đã có sẵn ở đầu dự án (không cần ai khác)): Mã hiện có: SyncPreferences, SyncWorker.java dòng 98, LogoutRepositoryImpl.java.
- Đầu ra: SyncPreferences có 3 hàm mới; SyncWorker ghi mốc thành công.
- Test: `TN5-I01`.
- Commit gợi ý: `feat: lưu thời điểm đồng bộ thành công theo người dùng`.
- Tiêu chí xong: TN5-I01 đạt; SyncPusherTest và SyncPullerTest hiện có vẫn đạt; cơ chế con trỏ và tombstone không đổi.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu trễ: dời TN5-I01 sang DP-9-L4.

#### `DP-9-L2` — SyncScheduler.requestSyncNow và SyncRepository: requestSyncNow, getLastSuccessAt, isOnline (0,5 giờ)

- Yêu cầu: SYNC-10, SYNC-12.
- Tệp và lớp: `J/data/sync/SyncScheduler.java (sửa)`; `J/data/repository/SyncRepository.java (sửa)`; `J/data/repository/SyncRepositoryImpl.java (sửa)`.
- Việc làm: 1) SyncScheduler.requestSyncNow(): OneTimeWorkRequest SyncWorker không có initialDelay, ràng buộc NetworkType.CONNECTED, enqueueUniqueWork cùng tên SyncWorker.UNIQUE_ONE_TIME_WORK_NAME với ExistingWorkPolicy.KEEP (không huỷ lượt đang chạy). 2) SyncRepository thêm requestSyncNow(), long getLastSuccessAt(), boolean isOnline(). 3) SyncRepositoryImpl cài đặt: getLastSuccessAt đọc SyncPreferences theo authManager.getCurrentUserId() (0 khi null), isOnline dùng NetworkObserver; thêm NetworkObserver và AuthManager vào constructor @Inject. 4) Không sửa DataModule (provider chỉ nhận SyncRepositoryImpl).
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): SyncPreferences mới (OWN DP-9-L1); mã hiện có SyncScheduler.requestSync, SyncRepositoryImpl.
- Đầu ra: Ba hàm mới có thể gọi từ ViewModel.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm requestSyncNow và thời điểm đồng bộ cuối vào SyncRepository`.
- Tiêu chí xong: Build debug thành công; requestSync (debounce 3 giây) hiện có không đổi.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-9-L3` — LastSyncFormatter và 2 test (0,5 giờ)

- Yêu cầu: SYNC-12.
- Tệp và lớp: `J/presentation/sync/LastSyncFormatter.java (mới)`; `TEST/presentation/sync/LastSyncFormatterTest.java (mới)`.
- Việc làm: 1) format(@Nullable Long lastSuccessAt, ZoneId zone) trả 'HH:mm dd/MM/yyyy' (java.time, DateTimeFormatter) hoặc 'chưa có' khi giá trị là null hoặc nhỏ hơn hoặc bằng 0. 2) Viết TN5-U01 và TN5-U02 với 1794121500000L.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Số liệu DP_02 mục 6.4 (1794121500000 ms = 14:05 08/11/2026 giờ Việt Nam).
- Đầu ra: 2 test đạt.
- Test: `TN5-U01`, `TN5-U02`.
- Commit gợi ý: `feat: thêm bộ định dạng thời điểm đồng bộ cuối`.
- Tiêu chí xong: 2 test đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-9-L4` — Khối dự phòng (nhận phần trễ của: DP-8-L1, DP-9-L1, DP-9-L2, DP-9-L3) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất RecurringPrefillDateCalculator và 5 test (TN6-U22 đến TN6-U26); RecurringSuggestionViewModel và 3 test (TN6-U27 đến TN6-U29); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-9-V1` — RecurringPrefillDateCalculator và 5 test (TN6-U22 đến TN6-U26) (0,5 giờ)

- Yêu cầu: FIN-18.
- Tệp và lớp: `J/domain/usecase/transaction/RecurringPrefillDateCalculator.java (mới)`; `TEST/domain/usecase/transaction/RecurringPrefillDateCalculatorTest.java (mới)`.
- Việc làm: calculate(int dayOfMonth, LocalDate today): ngày đến hạn kế tiếp nghiêm ngặt sau today (kẹp ngày theo độ dài tháng), nếu kết quả sang năm khác với today thì trả today (FormValidator chỉ cho tối đa cuối năm hiện tại). Viết TN6-U22 đến TN6-U26 theo ví dụ DP_02 mục 7.6.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Quy tắc DP_02 mục 7.6 và hằng FormValidator (domain/validation/FormValidator.java).
- Đầu ra: Lớp và 5 test đạt.
- Test: `TN6-U22`, `TN6-U23`, `TN6-U24`, `TN6-U25`, `TN6-U26`.
- Commit gợi ý: `feat: tính ngày điền sẵn cho giao dịch định kỳ gợi ý`.
- Tiêu chí xong: 5 test đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-9-V2` — RecurringSuggestionViewModel và 3 test (TN6-U27 đến TN6-U29) (1,5 giờ)

- Yêu cầu: FIN-17, FIN-18, FIN-19.
- Tệp và lớp: `J/presentation/transaction/RecurringSuggestionViewModel.java (mới)`; `J/presentation/transaction/RecurringPrefill.java (mới)`; `TEST/presentation/transaction/RecurringSuggestionViewModelTest.java (mới)`.
- Việc làm: ViewModel Hilt với TransactionDao (qua repository hiện có nếu có hàm tương đương, nếu không dùng TransactionRepository.getAll như HomeViewModel), AuthManager, RecurringSuggestionPreferences, DetectRecurringCandidatesUseCase, RecurringPrefillDateCalculator, AppExecutors: LiveData<UiState<RecurringCandidate>> getSuggestion() (tối đa 1 ứng viên mỗi lần, tính trên AppExecutors.diskIO()), dismiss(), accept() trả RecurringPrefill (lớp giá trị thuần Java: amount, type, categoryId, note, occurredAt = đầu ngày tính được, recurringDay = dayOfMonth; Fragment đổi sang Bundle bằng TransactionPrefillArgs.toBundle, nên unit test không cần Android). Tất cả lọc theo AuthManager.getCurrentUserId(). Viết TN6-U27 đến TN6-U29.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Thuật toán và lớp lưu (OWN DP-5 đến DP-8); khoá Bundle theo hợp đồng DP_02 phần B (Long hoàn tất DP-1-L2).
- Đầu ra: ViewModel và 3 test đạt.
- Test: `TN6-U27`, `TN6-U28`, `TN6-U29`.
- Commit gợi ý: `feat: thêm RecurringSuggestionViewModel cho gợi ý giao dịch định kỳ`.
- Tiêu chí xong: 3 test đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U27, dời U28 và U29 vào DP-10-V2.


### DP-10 (Thứ Sáu 20/11/2026)


**Long — mục tiêu ngày:** Hoàn tất SyncRefreshViewModel, SyncRefreshEvent và 5 test; dòng 'Đồng bộ lần cuối' trong hộp thoại Trạng thái đồng bộ; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-10-L1` — SyncRefreshViewModel, SyncRefreshEvent và 5 test (1,5 giờ)

- Yêu cầu: SYNC-10.
- Tệp và lớp: `J/presentation/sync/SyncRefreshViewModel.java (mới)`; `J/presentation/sync/SyncRefreshEvent.java (mới)`; `TEST/presentation/sync/SyncRefreshViewModelTest.java (mới)`; `TEST/presentation/sync/FakeSyncRepository.java (mới)`.
- Việc làm: 1) Máy trạng thái theo DP_02 mục 6.3: requestRefresh(), onRefreshTimeout() (Fragment gọi sau 8_000 ms), onEventHandled(); LiveData<Boolean> getRefreshing(), LiveData<SyncRefreshEvent> getEvent() (SUCCESS, ERROR, OFFLINE, NOT_STARTED). 2) Quan sát SyncRepository.getSyncStatus(); khi chưa từng thấy SYNCING chỉ kết thúc bằng onRefreshTimeout. 3) Viết FakeSyncRepository và TN5-U03 đến TN5-U07.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): SyncRepository mới (OWN DP-9-L2), SyncStatus (mã hiện có).
- Đầu ra: ViewModel và 5 test đạt.
- Test: `TN5-U03`, `TN5-U04`, `TN5-U05`, `TN5-U06`, `TN5-U07`.
- Commit gợi ý: `feat: thêm SyncRefreshViewModel cho kéo để làm mới`.
- Tiêu chí xong: 5 test đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U03, U04, U06; dời U05 và U07 vào DP-11-L2.

#### `DP-10-L2` — Dòng 'Đồng bộ lần cuối' trong hộp thoại Trạng thái đồng bộ (0,5 giờ)

- Yêu cầu: SYNC-12.
- Tệp và lớp: `J/presentation/sync/SyncStatusViewModel.java (sửa)`; `J/presentation/sync/SyncIndicatorMenuProvider.java (sửa)`.
- Việc làm: 1) SyncStatusViewModel thêm getLastSuccessAt() lấy từ SyncRepository. 2) Trong hộp thoại (SyncIndicatorMenuProvider dòng 127) thêm sau nội dung trạng thái một dòng 'Đồng bộ lần cuối: ' + LastSyncFormatter.format(lastSuccessAt, ZoneId.systemDefault()), áp dụng cho cả 3 trạng thái; giữ nguyên tiêu đề và nút Đóng.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): LastSyncFormatter (OWN DP-9-L3), SyncRepository (OWN DP-9-L2).
- Đầu ra: Hộp thoại có dòng mới ở 3 trạng thái.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: hiện thời điểm đồng bộ lần cuối trong hộp thoại trạng thái`.
- Tiêu chí xong: Build debug thành công; mở hộp thoại ở IDLE thấy dòng mới.
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất ChangePasswordViewModel và 3 test (TN1-U13 đến TN1-U15); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-10-V1` — ChangePasswordViewModel và 3 test (TN1-U13 đến TN1-U15) (1,5 giờ)

- Yêu cầu: AUTH-15, AUTH-16.
- Tệp và lớp: `J/presentation/auth/ChangePasswordViewModel.java (mới)`; `TEST/presentation/auth/ChangePasswordViewModelTest.java (mới)`.
- Việc làm: ViewModel Hilt với AuthManager: changePassword(current, newPassword, confirm) kiểm tra FormValidator.validateNewPassword, chặn mật khẩu mới trùng mật khẩu hiện tại ở phía app, gọi verifyCurrentPassword rồi changePassword; LiveData<UiState<Void>>; không giữ mật khẩu sau khi xong. Viết TN1-U13 đến TN1-U15 với AuthManager giả.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): AuthManager (OWN DP-3-V1), FormValidator (OWN DP-2-V3), FakeAuthManagerForRecovery (OWN DP-4-V1).
- Đầu ra: ViewModel và 3 test đạt.
- Test: `TN1-U13`, `TN1-U14`, `TN1-U15`.
- Commit gợi ý: `feat: thêm ChangePasswordViewModel`.
- Tiêu chí xong: 3 test đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-10-V2` — Khối dự phòng (nhận phần trễ của: DP-9-V1, DP-9-V2, DP-10-V1, DP-8-V2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-11 (Thứ Bảy 21/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ForegroundSyncObserver, đăng ký trong PlixApplication, dọn ảnh tạm khi khởi động và 2 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-11-L1` — ForegroundSyncObserver, đăng ký trong PlixApplication, dọn ảnh tạm khi khởi động và 2 test (1,5 giờ)

- Yêu cầu: SYNC-11, SEC-10.
- Tệp và lớp: `J/data/sync/ForegroundSyncObserver.java (mới)`; `J/core/PlixApplication.java (sửa)`; `TEST/data/sync/ForegroundSyncObserverTest.java (mới)`; `TEST/presentation/auth/FakeAuthManager.java (mới)`.
- Việc làm: 1) ForegroundSyncObserver (@Singleton, implements DefaultLifecycleObserver) với MIN_INTERVAL_MILLIS = 60_000L; onStart gọi onForeground(System.currentTimeMillis()); onForeground(long now) bỏ qua khi !authManager.isLoggedIn() hoặc now - lastRequestAt < 60_000, ngược lại gọi syncRepository.requestSync() và ghi lastRequestAt. 2) PlixApplication.onCreate: ProcessLifecycleOwner.get().getLifecycle().addObserver(foregroundSyncObserver) và gọi receiptImageStore.deleteAll() trên AppExecutors.diskIO(); inject thêm 2 đối tượng. 3) Viết FakeAuthManager (extends AuthManager, ghi đè isLoggedIn) và TN5-U08, TN5-U09.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): SyncRepository.requestSync (mã hiện có), ReceiptImageStore (OWN DP-2-L2), PlixApplication hiện có.
- Đầu ra: Foreground sync hoạt động; ảnh tạm sót bị dọn khi mở app.
- Test: `TN5-U08`, `TN5-U09`.
- Commit gợi ý: `feat: tự đồng bộ khi app về foreground và dọn ảnh hoá đơn sót`.
- Tiêu chí xong: 2 test đạt; app mở được; xoay màn hình không gọi đồng bộ.
- Cắt hoặc dời nếu trễ: Không cắt SYNC-11. Nếu trễ: dời việc dọn ảnh khi khởi động sang DP-11-L2.

#### `DP-11-L2` — Khối dự phòng (nhận phần trễ của: DP-10-L1, DP-11-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất CompareMonthlyExpenseUseCase, MonthComparison, CategoryComparison và 4 test (TN4-U01 đến TN4-U04); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-11-V1` — CompareMonthlyExpenseUseCase, MonthComparison, CategoryComparison và 4 test (TN4-U01 đến TN4-U04) (2 giờ)

- Yêu cầu: FIN-14.
- Tệp và lớp: `J/domain/usecase/analytics/CompareMonthlyExpenseUseCase.java (mới)`; `J/domain/usecase/analytics/MonthComparison.java (mới)`; `J/domain/usecase/analytics/CategoryComparison.java (mới)`; `TEST/domain/usecase/analytics/CompareMonthlyExpenseUseCaseTest.java (mới)`.
- Việc làm: execute(List<TransactionEntity> all, String userId, LocalDate today, ZoneId zone): lọc giao dịch chi, chưa xoá, đúng userId; cửa sổ tháng này = từ ngày 1 đến today; cửa sổ tháng trước = từ ngày 1 đến min(today.getDayOfMonth(), số ngày tháng trước); gọi AggregateAnalyticsUseCase hiện có trên từng cửa sổ; trả MonthComparison { currentTotal, previousTotal, deltaTotal, percentTotal (Integer, null khi previousTotal = 0), List<CategoryComparison> theo chênh lệch tuyệt đối giảm dần }. Phần trăm = làm tròn half-up(delta * 100 / previous). Viết TN4-U01 đến TN4-U04 bằng bộ T4-1 (Ăn uống +100.000 (+25%), Di chuyển -50.000 (-33%), tổng +50.000 (+9%)).
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Mã hiện có AggregateAnalyticsUseCase (domain/usecase/analytics) và số liệu tính tay DP_02 mục 5.5 (bộ T4-1).
- Đầu ra: Use case và 4 test đạt.
- Test: `TN4-U01`, `TN4-U02`, `TN4-U03`, `TN4-U04`.
- Commit gợi ý: `feat: thêm so sánh chi tiêu theo danh mục giữa tháng này và tháng trước`.
- Tiêu chí xong: 4 test đạt; AggregateAnalyticsUseCaseTest hiện có vẫn đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U01 và U02, dời U03 và U04 vào DP-12-V2.


### DP-12 (Chủ nhật 22/11/2026)


**Long — mục tiêu ngày:** Hoàn tất SwipeRefreshLayout cho Home, Giao dịch, Ngân sách, Mục tiêu; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-12-L1` — SwipeRefreshLayout cho Home, Giao dịch, Ngân sách, Mục tiêu (2 giờ)

- Yêu cầu: SYNC-10.
- Tệp và lớp: `R/layout/fragment_home.xml (sửa)`; `R/layout/fragment_transaction_list.xml (sửa)`; `R/layout/fragment_budget_list.xml (sửa)`; `R/layout/fragment_goal_list.xml (sửa)`; `J/presentation/transaction/HomeFragment.java (sửa)`; `J/presentation/transaction/TransactionListFragment.java (sửa)`; `J/presentation/budget/BudgetListFragment.java (sửa)`; `J/presentation/goal/GoalListFragment.java (sửa)`.
- Việc làm: 1) Bọc SwipeRefreshLayout (id swipeRefresh, màu vòng quay lấy @color/primary) quanh ScrollView scrollHome (Home) và quanh FrameLayout chứa recycler (Giao dịch, Ngân sách, Mục tiêu) chỉ thêm thẻ mở và thẻ đóng, không thụt lề lại nội dung bên trong. 2) Mỗi Fragment lấy SyncRefreshViewModel bằng new ViewModelProvider(this).get(SyncRefreshViewModel.class), gắn setOnRefreshListener -> requestRefresh(), quan sát getRefreshing() để setRefreshing, quan sát getEvent() hiện Snackbar bằng requireActivity().findViewById(android.R.id.content) rồi onEventHandled(); postDelayed 8_000 ms gọi onRefreshTimeout(). 3) Với 3 màn danh sách dùng setOnChildScrollUpCallback để chỉ cho kéo khi recycler ở đầu. 4) Không thêm vào Phân tích.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): SyncRefreshViewModel (OWN DP-10-L1), SwipeRefreshLayout (OWN DP-1-L3).
- Đầu ra: 4 màn có kéo để làm mới.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm kéo để làm mới ở Home, Giao dịch, Ngân sách và Mục tiêu`.
- Tiêu chí xong: Build debug thành công; kéo ở 4 màn thấy vòng quay và Snackbar; cuộn lên không kích hoạt làm mới.
- Cắt hoặc dời nếu trễ: Nếu trễ: làm Giao dịch và Home trước, dời Ngân sách và Mục tiêu sang DP-13-L3 (khối dự phòng).


**Vương — mục tiêu ngày:** Hoàn tất ProjectBudgetExhaustionUseCase và 5 test (TN4-U05 đến TN4-U09); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-12-V1` — ProjectBudgetExhaustionUseCase và 5 test (TN4-U05 đến TN4-U09) (1,5 giờ)

- Yêu cầu: FIN-15.
- Tệp và lớp: `J/domain/usecase/budget/ProjectBudgetExhaustionUseCase.java (mới)`; `J/domain/usecase/budget/BudgetProjection.java (mới)`; `TEST/domain/usecase/budget/ProjectBudgetExhaustionUseCaseTest.java (mới)`.
- Việc làm: execute(long limit, long spent, LocalDate today, YearMonth period): chỉ tính cho kỳ hiện tại; cần đã qua tối thiểu 7 ngày (today.getDayOfMonth() >= 7); spent = 0 hoặc spent >= limit thì không có dự báo; X = ceil(limit * ngày hiện tại / spent) (tính bằng số nguyên); chỉ hiển thị khi X < số ngày của tháng; trả BudgetProjection { exhaustionDay }. Ví dụ tính tay: limit 3.000.000, spent 2.000.000, ngày 10 -> ceil(3.000.000 * 10 / 2.000.000) = 15 (nhỏ hơn 30 ngày của tháng 11 nên hiển thị). Viết TN4-U05 đến TN4-U09.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Mã hiện có CalculateBudgetProgressUseCase (cách tính spent theo kỳ) và số liệu DP_02 mục 5.5 (ví dụ dự báo).
- Đầu ra: Use case và 5 test đạt.
- Test: `TN4-U05`, `TN4-U06`, `TN4-U07`, `TN4-U08`, `TN4-U09`.
- Commit gợi ý: `feat: thêm dự báo ngày hết hạn mức ngân sách`.
- Tiêu chí xong: 5 test đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U05, U06, U07; dời U08 và U09 vào DP-12-V2.

#### `DP-12-V2` — Khối dự phòng (nhận phần trễ của: DP-11-V1, DP-12-V1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-13 (Thứ Hai 23/11/2026)


**Long — mục tiêu ngày:** Hoàn tất kiểm thử thủ công TN-5: kéo, offline, foreground, hộp thoại, hồi quy đăng xuất; tích hợp thủ công Quét hoá đơn với form có prefill: offline, online, mạng, cảnh báo, process death; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-13-L1` — Kiểm thử thủ công TN-5: kéo, offline, foreground, hộp thoại, hồi quy đăng xuất (1 giờ)

- Yêu cầu: SYNC-10, SYNC-11, SYNC-12.
- Tệp và lớp: `docs/TN2_TN5_KET_QUA_XAC_MINH.md (sửa)`.
- Việc làm: Chạy TN5-M01 đến TN5-M05 theo DP_03 mục 2.5, ghi kết quả; ghi lỗi cho khối dự phòng.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Các tác vụ TN-5 từ DP-9 đến DP-12 (OWN).
- Đầu ra: 5 ca thủ công có kết quả.
- Test: `TN5-M01`, `TN5-M02`, `TN5-M03`, `TN5-M04`, `TN5-M05`.
- Commit gợi ý: `docs: ghi kết quả kiểm thử thủ công TN-5`.
- Tiêu chí xong: Kết quả 5 ca được ghi; không có lỗi chặn.
- Cắt hoặc dời nếu trễ: Nếu có lỗi cần sửa: sửa trong DP-13-L3, sau đó chạy lại ca lỗi.

#### `DP-13-L2` — Tích hợp thủ công Quét hoá đơn với form có prefill: offline, online, mạng, cảnh báo, process death (0,5 giờ)

- Yêu cầu: AI-08, AI-14, SEC-10, FIN-20.
- Tệp và lớp: `docs/TN2_TN5_KET_QUA_XAC_MINH.md (sửa)`.
- Việc làm: Chạy TN2-M03, TN2-M04, TN2-M06, TN2-M07, TN2-M08 trên bản gộp có DP-7-V2 của Vương; ghi lỗi.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Form đọc prefill từ Vương (DP-7-V2, hoàn tất 6 ngày trước) và màn Quét của Long (OWN DP-7-L1). Phụ thuộc chéo: `DP-7-V2` (DP-7 (17/11/2026), cách 6 ngày).
- Đầu ra: 5 ca thủ công có kết quả.
- Test: `TN2-M03`, `TN2-M04`, `TN2-M06`, `TN2-M07`, `TN2-M08`.
- Commit gợi ý: `docs: ghi kết quả tích hợp quét hoá đơn với form`.
- Tiêu chí xong: 5 ca có kết quả; nếu form không nhận prefill, mở lỗi cho Vương trong khối dự phòng DP-22-V3.
- Cắt hoặc dời nếu trễ: Nếu lỗi nằm ở phía form: ghi cho Vương, Long chỉ chạy lại ca sau khi Vương sửa; việc thay thế trong lúc chờ là DP-14-L1.

#### `DP-13-L3` — Khối dự phòng (nhận phần trễ của: DP-12-L1, DP-13-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất SuggestBudgetLimitUseCase và 4 test (TN4-U10 đến TN4-U13); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-13-V1` — SuggestBudgetLimitUseCase và 4 test (TN4-U10 đến TN4-U13) (1,5 giờ)

- Yêu cầu: FIN-16.
- Tệp và lớp: `J/domain/usecase/budget/SuggestBudgetLimitUseCase.java (mới)`; `J/domain/usecase/budget/BudgetLimitSuggestion.java (mới)`; `TEST/domain/usecase/budget/SuggestBudgetLimitUseCaseTest.java (mới)`.
- Việc làm: execute(List<TransactionEntity> all, String userId, String categoryIdOrNull, YearMonth target, ZoneId zone) trả BudgetLimitSuggestion { long suggestedAmount; int monthsUsed } hoặc null: lấy 3 tháng lịch ngay trước target; mỗi tháng chỉ tính nếu có ít nhất 1 giao dịch chi (của danh mục hoặc của toàn bộ khi categoryIdOrNull null); trung bình = tổng / số tháng có dữ liệu, làm tròn half-up đến 1.000 gần nhất; không có tháng nào -> null. Viết TN4-U10 đến TN4-U13 (ví dụ 4.000.000 và 3.001.000 trong DP_02 mục 5.5).
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): TransactionEntity (mã hiện có) và số liệu DP_02 mục 5.5 (ví dụ gợi ý).
- Đầu ra: Use case và 4 test đạt.
- Test: `TN4-U10`, `TN4-U11`, `TN4-U12`, `TN4-U13`.
- Commit gợi ý: `feat: thêm gợi ý hạn mức ngân sách theo trung bình 3 tháng`.
- Tiêu chí xong: 4 test đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: giữ U10 và U11, dời U12 và U13 vào DP-13-V2.

#### `DP-13-V2` — Khối dự phòng (nhận phần trễ của: DP-13-V1, DP-12-V1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-14 (Thứ Ba 24/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReminderPreferences theo người dùng, bộ dọn UserSessionCleaner và test instrumented; ComputeNextTriggerUseCase và 4 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-14-L1` — ReminderPreferences theo người dùng, bộ dọn UserSessionCleaner và test instrumented (1 giờ)

- Yêu cầu: FIN-13, NF-11.
- Tệp và lớp: `J/data/reminder/ReminderPreferences.java (mới)`; `J/core/di/ReminderModule.java (mới)`; `ANDROIDTEST/data/reminder/ReminderPreferencesInstrumentedTest.java (mới)`.
- Việc làm: 1) ReminderPreferences (@Singleton, implements UserSessionCleaner) file 'reminder_prefs'; khoá <userId>_daily_enabled (boolean), <userId>_daily_minutes (int, mặc định 1200 tức 20:00), <userId>_recurring_enabled, <userId>_goal_enabled; mặc định mọi công tắc false; clearForUser xoá khoá của user và gọi ReminderScheduler.cancelAll() qua Provider để tránh vòng phụ thuộc. 2) ReminderModule @Binds @IntoSet UserSessionCleaner. 3) Viết TN3-I01.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): UserSessionCleaner (OWN DP-1-L1).
- Đầu ra: ReminderPreferences dùng được; bộ dọn đã đăng ký.
- Test: `TN3-I01`.
- Commit gợi ý: `feat: thêm cấu hình nhắc nhở theo người dùng và bộ dọn khi đăng xuất`.
- Tiêu chí xong: TN3-I01 đạt; đăng xuất vẫn hoạt động.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-14-L2` — ComputeNextTriggerUseCase và 4 test (1 giờ)

- Yêu cầu: FIN-10.
- Tệp và lớp: `J/domain/usecase/reminder/ComputeNextTriggerUseCase.java (mới)`; `TEST/domain/usecase/reminder/ComputeNextTriggerUseCaseTest.java (mới)`.
- Việc làm: execute(ZonedDateTime now, LocalTime target) trả số mili giây tới lần target kế tiếp nghiêm ngặt sau now (target bằng đúng giờ hiện tại thì tính sang ngày mai), tính bằng ZonedDateTime để đúng khi chuyển giờ. Viết TN3-U01 đến TN3-U04.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Số liệu tính tay DP_02 mục 3.4.
- Đầu ra: 4 test đạt.
- Test: `TN3-U01`, `TN3-U02`, `TN3-U03`, `TN3-U04`.
- Commit gợi ý: `feat: thêm tính thời điểm nhắc kế tiếp theo giờ người dùng chọn`.
- Tiêu chí xong: 4 test đạt.
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất ForgotPasswordFragment và fragment_forgot_password.xml; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-14-V1` — ForgotPasswordFragment và fragment_forgot_password.xml (2 giờ)

- Yêu cầu: AUTH-14, AUTH-16.
- Tệp và lớp: `J/presentation/auth/ForgotPasswordFragment.java (mới)`; `R/layout/fragment_forgot_password.xml (mới)`.
- Việc làm: 1) Layout theo DP_02 mục 1.2 bằng token hiện có: hai khối layoutStepEmail (editRecoverEmail, buttonSendCode, progressSendCode) và layoutStepCode (editRecoveryCode, editNewPassword, editConfirmNewPassword imeAction=Done, buttonResetPassword, progressResetPassword, textResendCode, textRecoveryError), textBackToLogin; ô nhập dùng Widget.Plix.TextInputLayout, nút Widget.Plix.Button, chạm tối thiểu @dimen/touch_target_min. 2) Fragment lấy ForgotPasswordViewModel bằng new ViewModelProvider(this).get(ForgotPasswordViewModel.class), quan sát Step để hiện khối tương ứng, nút gửi lại bị vô hiệu trong 60 giây (CountDownTimer, huỷ trong onDestroyView), hiện lỗi vào textRecoveryError, thành công thì SnackbarHelper.showSuccess 'Đã đặt lại mật khẩu, vui lòng đăng nhập' rồi điều hướng về loginFragment. 3) Mất mạng hiển thị 'Không có kết nối mạng' từ ErrorMapper.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ForgotPasswordViewModel (OWN DP-4-V1), mẫu giao diện: fragment_login.xml và LoginFragment hiện có.
- Đầu ra: Màn Quên mật khẩu hoạt động khi gắn vào nav (nav ở tác vụ kế).
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm màn Quên mật khẩu hai bước`.
- Tiêu chí xong: Build debug thành công; layout hiển thị đúng ở ngang và dọc.
- Cắt hoặc dời nếu trễ: Nếu trễ: bỏ đếm ngược nút gửi lại (chỉ vô hiệu nút sau khi gửi), hoàn tất ở DP-16-V3.


### DP-15 (Thứ Tư 25/11/2026)


**Long — mục tiêu ngày:** Hoàn tất FindUpcomingRecurringDueUseCase, UpcomingRecurringDue và 4 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-15-L1` — FindUpcomingRecurringDueUseCase, UpcomingRecurringDue và 4 test (1,5 giờ)

- Yêu cầu: FIN-11.
- Tệp và lớp: `J/domain/usecase/reminder/FindUpcomingRecurringDueUseCase.java (mới)`; `J/domain/usecase/reminder/UpcomingRecurringDue.java (mới)`; `TEST/domain/usecase/reminder/FindUpcomingRecurringDueUseCaseTest.java (mới)`.
- Việc làm: execute(List<TransactionEntity> templates, String userId, LocalDate today, int leadDays) lọc: userId trùng, isRecurring, recurrenceParentId null, chưa xoá, quy tắc 'MONTHLY:<1..31>' hợp lệ; dueDate = ngày của tháng hiện hoặc tháng kế (tính ngày kẹp theo độ dài tháng) sao cho dueDate = today + leadDays; sắp xếp theo dueDate rồi số tiền giảm dần. Không dùng lại hàm private của RecurringTransactionWorker (không sửa Worker). Viết TN3-U05 đến TN3-U08.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Mã hiện có: RecurringTransactionWorker (quy tắc MONTHLY:<ngày>, kẹp ngày) chỉ để đối chiếu; TransactionEntity.
- Đầu ra: 4 test đạt.
- Test: `TN3-U05`, `TN3-U06`, `TN3-U07`, `TN3-U08`.
- Commit gợi ý: `feat: thêm tìm giao dịch định kỳ sắp đến hạn`.
- Tiêu chí xong: 4 test đạt.
- Cắt hoặc dời nếu trễ: Nếu trễ: dời U08 sang DP-15-L2.

#### `DP-15-L2` — Khối dự phòng (nhận phần trễ của: DP-14-L1, DP-14-L2, DP-15-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất điều hướng forgotPasswordFragment và changePasswordFragment, liên kết 'Quên mật khẩu?' ở màn Đăng nhập; ChangePasswordFragment và fragment_change_password.xml; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-15-V1` — Điều hướng forgotPasswordFragment và changePasswordFragment, liên kết 'Quên mật khẩu?' ở màn Đăng nhập (1 giờ)

- Yêu cầu: AUTH-14, AUTH-15.
- Tệp và lớp: `R/navigation/nav_graph.xml (sửa)`; `R/layout/fragment_login.xml (sửa)`; `J/presentation/auth/LoginFragment.java (sửa)`.
- Việc làm: 1) Kéo develop về (nav_graph đã có thay đổi của Long ở DP-1 và DP-7). 2) Thêm <fragment android:id="@+id/forgotPasswordFragment"> vào authGraph và <fragment android:id="@+id/changePasswordFragment"> vào settingsGraph cùng action từ loginFragment và settingsFragment. 3) fragment_login.xml thêm TextView textForgotPassword (Widget.Plix.TextLink, 'Quên mật khẩu?') giữa ô mật khẩu và nút Đăng nhập; LoginFragment gắn click điều hướng tới forgotPasswordFragment. Không đổi ID hiện có.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Fragment quên mật khẩu (OWN DP-14-V1); nav_graph sau thay đổi của Long ở DP-7-L1 (cách 8 ngày). Phụ thuộc chéo: `DP-7-L1` (DP-7 (17/11/2026), cách 8 ngày).
- Đầu ra: Có thể mở Quên mật khẩu từ Đăng nhập.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm điều hướng và liên kết Quên mật khẩu ở màn Đăng nhập`.
- Tiêu chí xong: Build debug thành công; chạm liên kết mở màn mới; đăng nhập không đổi.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu nav_graph.xml của Long (DP-7-L1) chưa có trong develop: làm trước DP-15-V2; thêm hai đích và các action vào nav_graph.xml trên nhánh dp/vuong rồi hợp nhất khi develop có phần của Long; phần trễ nhận vào khối dự phòng DP-16-V3.

#### `DP-15-V2` — ChangePasswordFragment và fragment_change_password.xml (1 giờ)

- Yêu cầu: AUTH-15, AUTH-16.
- Tệp và lớp: `J/presentation/auth/ChangePasswordFragment.java (mới)`; `R/layout/fragment_change_password.xml (mới)`.
- Việc làm: Layout: editCurrentPassword, editNewPassword, editConfirmNewPassword (imeAction=Done), buttonChangePassword, progressChangePassword, textChangePasswordError; Fragment lấy ChangePasswordViewModel, hiện Snackbar 'Đã đổi mật khẩu' rồi popBackStack; lỗi hiện ở textChangePasswordError; offline hiện thông báo từ ErrorMapper.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ChangePasswordViewModel (OWN DP-10-V1).
- Đầu ra: Màn Đổi mật khẩu hoạt động khi gắn vào nav.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm màn Đổi mật khẩu`.
- Tiêu chí xong: Build debug thành công.
- Cắt hoặc dời nếu trễ: Nếu trễ: hoàn tất ở DP-16-V3.


### DP-16 (Thứ Năm 26/11/2026)


**Long — mục tiêu ngày:** Hoàn tất FindGoalsNearDeadlineUseCase, GoalDeadlineReminder và 2 test; NotificationHelper: kênh 'reminders', notifyReminder và biểu tượng ic_stat_reminder; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-16-L1` — FindGoalsNearDeadlineUseCase, GoalDeadlineReminder và 2 test (1 giờ)

- Yêu cầu: FIN-12.
- Tệp và lớp: `J/domain/usecase/reminder/FindGoalsNearDeadlineUseCase.java (mới)`; `J/domain/usecase/reminder/GoalDeadlineReminder.java (mới)`; `TEST/domain/usecase/reminder/FindGoalsNearDeadlineUseCaseTest.java (mới)`.
- Việc làm: execute(List<GoalEntity> goals, String userId, LocalDate today, ZoneId zone) trả mục tiêu chưa xoá, của userId, chưa đạt (dùng GoalStatusUseCase hiện có), có daysLeft (số ngày giữa today và ngày của deadline theo zone) thuộc {7, 1}. Viết TN3-U09, TN3-U10.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Mã hiện có: GoalStatusUseCase, GoalEntity (domain/usecase/goal, data/local/entity).
- Đầu ra: 2 test đạt.
- Test: `TN3-U09`, `TN3-U10`.
- Commit gợi ý: `feat: thêm tìm mục tiêu tiết kiệm sắp đến hạn`.
- Tiêu chí xong: 2 test đạt; GoalStatusUseCase không đổi.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-16-L2` — NotificationHelper: kênh 'reminders', notifyReminder và biểu tượng ic_stat_reminder (1 giờ)

- Yêu cầu: FIN-10, FIN-11, FIN-12.
- Tệp và lớp: `J/core/notification/NotificationHelper.java (sửa)`; `J/core/notification/NotificationPermissionChecker.java (mới)`; `R/drawable/ic_stat_reminder.xml (mới)`.
- Việc làm: 1) createChannelIfNeeded tạo thêm kênh REMINDER_CHANNEL_ID = "reminders" tên 'Nhắc nhở' IMPORTANCE_DEFAULT, giữ nguyên kênh budget_warning. 2) Thêm notifyReminder(int notificationId, String title, String text): chỉ phát khi isNotificationPermissionGranted(), dùng NotificationCompat với PendingIntent mở MainActivity (FLAG_IMMUTABLE), setAutoCancel(true), không ghi log nội dung. 3) Tạo interface NotificationPermissionChecker { boolean isNotificationPermissionGranted(); } và cho NotificationHelper implements nó (hàm cùng tên đã có); thêm requestPermissionIfNeeded() dùng lại logic permissionRequestNeeded hiện có (chỉ hỏi 1 lần). 4) ic_stat_reminder là vector 24dp tô @color/white.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Mã hiện có: NotificationHelper (kênh budget_warning, permissionRequestNeeded, KEY_PERMISSION_ASKED), MainActivity xử lý yêu cầu quyền.
- Đầu ra: Hàm phát nhắc nhở và kênh mới.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm kênh và hàm phát thông báo nhắc nhở`.
- Tiêu chí xong: Build debug thành công; cảnh báo ngân sách vẫn phát như cũ.
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất hàng 'Đổi mật khẩu' trong Cài đặt; kiểm thử thủ công TN-1 (TN1-M01 đến TN1-M08); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-16-V1` — Hàng 'Đổi mật khẩu' trong Cài đặt (0,5 giờ)

- Yêu cầu: AUTH-15.
- Tệp và lớp: `R/layout/fragment_settings.xml (sửa)`; `J/presentation/settings/SettingsFragment.java (sửa)`.
- Việc làm: Thêm hàng rowChangePassword (cùng kiểu hàng hiện có, ic_chev_right, chạm tối thiểu @dimen/touch_target_min) vào nhóm tài khoản; SettingsFragment gắn click điều hướng tới changePasswordFragment. Không đổi ID hiện có.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): changePasswordFragment trong nav_graph (OWN DP-15-V1).
- Đầu ra: Hàng Đổi mật khẩu mở màn mới.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm hàng Đổi mật khẩu trong Cài đặt`.
- Tiêu chí xong: Build debug thành công; các hàng Cài đặt cũ vẫn hoạt động.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-16-V2` — Kiểm thử thủ công TN-1 (TN1-M01 đến TN1-M08) (1 giờ)

- Yêu cầu: AUTH-14, AUTH-15, AUTH-16.
- Tệp và lớp: `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (sửa)`.
- Việc làm: Chạy 8 ca thủ công theo DP_03 mục 2.1 với tài khoản thử, ghi kết quả; TN1-M08 kiểm tra Logcat không có mật khẩu, mã hay token; ghi lỗi cho khối dự phòng.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Toàn bộ TN-1 (OWN DP-2 đến DP-15).
- Đầu ra: 8 ca có kết quả.
- Test: `TN1-M01`, `TN1-M02`, `TN1-M03`, `TN1-M04`, `TN1-M05`, `TN1-M06`, `TN1-M07`, `TN1-M08`.
- Commit gợi ý: `docs: ghi kết quả kiểm thử thủ công TN-1`.
- Tiêu chí xong: 8 ca có kết quả Đạt hoặc Không đạt kèm ghi chú.
- Cắt hoặc dời nếu trễ: Nếu email thử bị giới hạn 2 email mỗi giờ: chạy M01, M03 trước, M04 và M05 sau khi hết giới hạn trong DP-24-V1.

#### `DP-16-V3` — Khối dự phòng (nhận phần trễ của: DP-14-V1, DP-15-V1, DP-15-V2, DP-16-V1, DP-16-V2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-17 (Thứ Sáu 27/11/2026)


**Long — mục tiêu ngày:** Hoàn tất ReminderScheduler (interface và Impl) và DailyReminderWorker; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-17-L1` — ReminderScheduler (interface và Impl) và DailyReminderWorker (2 giờ)

- Yêu cầu: FIN-10, FIN-13.
- Tệp và lớp: `J/data/reminder/ReminderScheduler.java (mới)`; `J/data/reminder/ReminderSchedulerImpl.java (mới)`; `J/data/reminder/DailyReminderWorker.java (mới)`; `J/core/di/ReminderModule.java (sửa)`; `docs/TN2_TN5_KET_QUA_XAC_MINH.md (sửa)`.
- Việc làm: 1) ReminderScheduler: applyForCurrentUser(), scheduleNextDaily(), cancelDaily(), cancelDue(), cancelAll(). 2) Impl dùng WorkManager OneTimeWorkRequest duy nhất tên 'reminder_daily' với initialDelay = ComputeNextTriggerUseCase(now, giờ đã chọn); REPLACE khi người dùng đổi cấu hình, KEEP khi gọi lúc khởi động app. 3) DailyReminderWorker (@HiltWorker Worker): nếu isLoggedIn và công tắc của người dùng hiện tại bật thì gọi NotificationHelper.notifyReminder(id cố định 7001, 'Nhắc ghi chép', 'Hôm nay bạn đã ghi chi tiêu chưa?') trong khối try và scheduleNextDaily() trong khối finally đi kèm (cùng tên 'reminder_daily', ExistingWorkPolicy.REPLACE, tính lại từ đồng hồ hiện tại); ngược lại gọi cancelDaily() và kết thúc mà không xếp lượt mới. Xếp lượt kế tiếp ở cuối để việc REPLACE huỷ chính lượt đang chạy (xem CXM-13) không còn ảnh hưởng thông báo vừa phát. 4) ReminderModule @Binds ReminderScheduler và @Binds NotificationPermissionChecker từ NotificationHelper. 5) CXM-13: đọc trang chính thức về enqueueUniqueWork và ExistingWorkPolicy (developer.android.com, hướng dẫn WorkManager về unique work), ghi vào docs/TN2_TN5_KET_QUA_XAC_MINH.md mục CXM-13: REPLACE có thay lượt đang chạy bằng lượt mới và lượt mới có được giữ lại khi gọi từ bên trong chính Worker cùng tên hay không (mã hiện có SyncWorker.java đã coi REPLACE là dừng lượt đang chạy, xem chú thích 'bị thay thế bởi lượt debounce mới'); nếu tài liệu không xác nhận lượt mới được giữ lại thì dùng hai tên xen kẽ 'reminder_daily' và 'reminder_daily_alt' (scheduleNextDaily đặt lượt kế tiếp ở tên còn lại, cancelDaily huỷ cả hai) và ghi lựa chọn vào mục CXM-13.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ComputeNextTriggerUseCase, ReminderPreferences (OWN), NotificationHelper (OWN DP-16-L2), mẫu HiltWorker: data/sync/RecurringTransactionWorker.java.
- Đầu ra: Nhắc hằng ngày xếp lịch và phát được.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm lịch và worker nhắc ghi chép hằng ngày`.
- Tiêu chí xong: Build debug thành công; đặt giờ +2 phút thấy thông báo (kiểm tra kỹ ở DP-20-L1).
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất MonthComparisonViewModel và thẻ so sánh trong Phân tích (TN4-U14); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-17-V1` — MonthComparisonViewModel và thẻ so sánh trong Phân tích (TN4-U14) (2 giờ)

- Yêu cầu: FIN-14.
- Tệp và lớp: `J/presentation/analytics/MonthComparisonViewModel.java (mới)`; `TEST/presentation/analytics/MonthComparisonViewModelTest.java (mới)`; `J/presentation/analytics/AnalyticsFragment.java (sửa)`; `R/layout/fragment_analytics.xml (sửa)`.
- Việc làm: 1) ViewModel Hilt lấy giao dịch qua TransactionRepository hiện có, lọc theo AuthManager.getCurrentUserId(), gọi CompareMonthlyExpenseUseCase trên AppExecutors.diskIO(); LiveData<UiState<MonthComparison>>. 2) Thêm CardView cardMonthComparison (Widget.Plix.Card) vào fragment_analytics.xml sau cardForecast: tiêu đề 'So sánh với tháng trước', chú thích 'Từ 01 đến 08/11 so với 01 đến 08/10' dựng từ cửa sổ thật, tổng chênh lệch '+50.000đ (+9%)', danh sách tối đa 5 danh mục (hàng: tên, '+100.000đ (+25%)' hoặc 'mới'), dòng 'Thống kê từ dữ liệu của bạn, không phải AI'. Trạng thái rỗng 'Chưa đủ dữ liệu để so sánh'. 3) AnalyticsFragment quan sát và vẽ; không đổi ID hiện có. 4) Viết TN4-U14.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): CompareMonthlyExpenseUseCase (OWN DP-11-V1); mã hiện có AnalyticsFragment và fragment_analytics.xml.
- Đầu ra: Thẻ so sánh hiển thị trong Phân tích.
- Test: `TN4-U14`.
- Commit gợi ý: `feat: hiển thị so sánh chi tiêu với tháng trước trong màn Phân tích`.
- Tiêu chí xong: TN4-U14 đạt; build debug thành công; các thẻ biểu đồ cũ vẫn hiển thị.
- Cắt hoặc dời nếu trễ: Nếu trễ: bỏ danh sách danh mục, chỉ hiện tổng, hoàn tất ở DP-20-V1 (không dời mốc kiểm thử).


### DP-18 (Thứ Bảy 28/11/2026)


**Long — mục tiêu ngày:** Hoàn tất DueReminderWorker (nhắc định kỳ và mục tiêu 09:00) và nối lịch khi khởi động app; ReminderSettingsViewModel và 3 test; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-18-L1` — DueReminderWorker (nhắc định kỳ và mục tiêu 09:00) và nối lịch khi khởi động app (1 giờ)

- Yêu cầu: FIN-11, FIN-12, FIN-13.
- Tệp và lớp: `J/data/reminder/DueReminderWorker.java (mới)`; `J/data/local/dao/GoalDao.java (sửa)`; `J/data/reminder/ReminderSchedulerImpl.java (sửa)`; `J/core/PlixApplication.java (sửa)`.
- Việc làm: 1) GoalDao thêm @Query('SELECT * FROM goals WHERE is_deleted = 0 ORDER BY deadline ASC') List<GoalEntity> getActiveGoalsOnce() (chỉ thêm truy vấn, không đổi schema Room, use case lọc userId như với getActiveRecurringTemplates). 2) DueReminderWorker (@HiltWorker, @AssistedInject như RecurringTransactionWorker, nhận TransactionDao, GoalDao, AuthManager, ReminderPreferences, NotificationHelper, ReminderScheduler): hằng DUE_CHECK_HOUR = 9; đọc mẫu định kỳ qua TransactionDao.getActiveRecurringTemplates() và mục tiêu qua GoalDao.getActiveGoalsOnce() trên luồng của Worker; gọi 2 use case, phát tối đa 1 thông báo định kỳ (id 7002) và 1 thông báo mục tiêu (id 7003) tuỳ công tắc; khi đã đăng nhập và ít nhất một công tắc bật thì xếp lượt kế tiếp 'reminder_due' lúc 09:00 bằng ReminderScheduler trong khối finally (cùng cách với DailyReminderWorker), ngược lại gọi cancelDue() và kết thúc. 3) ReminderSchedulerImpl.applyForCurrentUser xếp lịch 'reminder_due' khi ít nhất một trong 2 công tắc bật. 4) PlixApplication.onCreate gọi reminderScheduler.applyForCurrentUser() (KEEP).
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Use case TN-3 (OWN DP-15-L1, DP-16-L1), ReminderScheduler (OWN DP-17-L1), TransactionDao.getActiveRecurringTemplates (mã hiện có).
- Đầu ra: Nhắc định kỳ và mục tiêu xếp lịch và phát được.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm worker nhắc giao dịch định kỳ và mục tiêu sắp đến hạn`.
- Tiêu chí xong: Build debug thành công; app mở được; RecurringTransactionWorkerTest hiện có vẫn đạt.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-18-L2` — ReminderSettingsViewModel và 3 test (1 giờ)

- Yêu cầu: FIN-10, FIN-13.
- Tệp và lớp: `J/presentation/settings/ReminderSettingsViewModel.java (mới)`; `TEST/presentation/settings/ReminderSettingsViewModelTest.java (mới)`; `TEST/presentation/settings/FakeReminderScheduler.java (mới)`; `TEST/presentation/settings/FakeNotificationPermission.java (mới)`.
- Việc làm: ViewModel Hilt với ReminderPreferences, ReminderScheduler, AuthManager, NotificationPermissionChecker (FakeNotificationPermission trong test): LiveData cho 3 công tắc, giờ nhắc (phút), permissionBannerNeeded; setDailyEnabled, setDailyTime(hour, minute), setRecurringEnabled, setGoalEnabled; mỗi thay đổi lưu rồi gọi scheduler.applyForCurrentUser() hoặc cancelDaily()/cancelDue(). Viết TN3-U11 đến TN3-U13 với FakeReminderScheduler.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): ReminderPreferences, ReminderScheduler (OWN).
- Đầu ra: ViewModel và 3 test đạt.
- Test: `TN3-U11`, `TN3-U12`, `TN3-U13`.
- Commit gợi ý: `feat: thêm ReminderSettingsViewModel cho cài đặt nhắc nhở`.
- Tiêu chí xong: 3 test đạt.
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất BudgetProjectionViewModel và dòng dự báo trong item_budget (TN4-U15); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-18-V1` — BudgetProjectionViewModel và dòng dự báo trong item_budget (TN4-U15) (2 giờ)

- Yêu cầu: FIN-15.
- Tệp và lớp: `J/presentation/budget/BudgetProjectionViewModel.java (mới)`; `TEST/presentation/budget/BudgetProjectionViewModelTest.java (mới)`; `J/presentation/budget/BudgetAdapter.java (sửa)`; `J/presentation/budget/BudgetListFragment.java (sửa)`; `R/layout/item_budget.xml (sửa)`.
- Việc làm: 1) ViewModel Hilt với ProjectBudgetExhaustionUseCase: project(List<BudgetEntity> budgets, Map<String, BudgetProgress> progressByBudgetId, LocalDate today) đặt LiveData<Map<String, BudgetProjection>> getProjectionByBudgetId(); chi tiêu lấy từ BudgetProgress.spentAmount do BudgetListViewModel.getProgressByBudgetId() đã tính (không sửa BudgetListViewModel; BudgetListFragment nối hai ViewModel, ViewModel không gọi nhau). 2) item_budget.xml thêm TextView textProjection (ẩn mặc định, màu @color/warn_strong, hai dòng: 'Dự kiến chạm hạn mức vào ngày 15/11' và 'Ước tính theo thống kê, không phải AI'), BudgetAdapter thêm submitProjection(Map<String, BudgetProjection>) song song với submitProgress và gán văn bản khi có dự báo; BudgetListFragment nạp dự báo vào adapter. 3) Kéo develop trước vì Long đã thêm SwipeRefreshLayout vào fragment_budget_list.xml và BudgetListFragment ở DP-12-L1. 4) Viết TN4-U15.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): ProjectBudgetExhaustionUseCase (OWN DP-12-V1); fragment_budget_list.xml và BudgetListFragment sau SwipeRefresh của Long (DP-12-L1, cách 6 ngày). Phụ thuộc chéo: `DP-12-L1` (DP-12 (22/11/2026), cách 6 ngày).
- Đầu ra: Dòng dự báo trong danh sách ngân sách.
- Test: `TN4-U15`.
- Commit gợi ý: `feat: hiển thị dự báo ngày hết hạn mức trong danh sách ngân sách`.
- Tiêu chí xong: TN4-U15 đạt; build debug thành công; kéo để làm mới của Long vẫn hoạt động.
- Cắt hoặc dời nếu trễ: Nếu trễ: hoàn tất ở DP-20-V1.


### DP-19 (Chủ nhật 29/11/2026)


**Long — mục tiêu ngày:** Hoàn tất nhóm 'Nhắc nhở' trong Cài đặt: layout, SettingsFragment, chọn giờ, banner quyền; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-19-L1` — Nhóm 'Nhắc nhở' trong Cài đặt: layout, SettingsFragment, chọn giờ, banner quyền (2 giờ)

- Yêu cầu: FIN-10, FIN-11, FIN-12, FIN-13.
- Tệp và lớp: `R/layout/fragment_settings.xml (sửa)`; `J/presentation/settings/SettingsFragment.java (sửa)`; `docs/TN2_TN5_KET_QUA_XAC_MINH.md (sửa)`.
- Việc làm: 1) Thêm nhóm giữa 'AI & Quyền riêng tư' và nhóm quyền thông báo, cùng kiểu hàng hiện có: groupReminders, rowReminderDaily + switchReminderDaily + textReminderDailyTime, rowReminderRecurring + switchReminderRecurring, rowReminderGoal + switchReminderGoal, textReminderHint ('Giờ nhắc có thể trễ vài phút tuỳ hệ thống.'); công tắc dùng Widget.Plix.Switch, hàng cao tối thiểu @dimen/touch_target_min. 2) SettingsFragment lấy ReminderSettingsViewModel, gắn công tắc, mở android.app.TimePickerDialog (is24HourView = true, kiểu R.style.Theme_Plix_DatePicker) khi chạm giờ, hiện giờ dạng 'HH:mm', khi bật mà thiếu quyền gọi notificationHelper.requestPermissionIfNeeded() và để banner có sẵn groupNotificationPermission hiện. 3) Ghi vào docs/TN2_TN5_KET_QUA_XAC_MINH.md mục CXM-12: kiểu Theme_Plix_DatePicker áp dụng cho TimePickerDialog có hiển thị đúng token màu không. 4) Không đổi ID hiện có.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): ReminderSettingsViewModel (OWN DP-18-L2), fragment_settings.xml (Vương sửa hàng Đổi mật khẩu ở DP-16-V1, hoàn tất 3 ngày trước). Phụ thuộc chéo: `DP-16-V1` (DP-16 (26/11/2026), cách 3 ngày).
- Đầu ra: Nhóm Nhắc nhở hoạt động.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: thêm nhóm Nhắc nhở trong Cài đặt`.
- Tiêu chí xong: Build debug thành công; bật/tắt và chọn giờ hoạt động; xoay màn hình giữ trạng thái; hàng Đổi mật khẩu của Vương vẫn còn.
- Cắt hoặc dời nếu trễ: Nếu trễ: bỏ TimePickerDialog tuỳ biến kiểu, dùng kiểu mặc định của hệ thống (đổi kiểu sau ở DP-20-L2).


**Vương — mục tiêu ngày:** Hoàn tất BudgetLimitSuggestionViewModel và chip gợi ý hạn mức trong form Ngân sách (TN4-U16); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-19-V1` — BudgetLimitSuggestionViewModel và chip gợi ý hạn mức trong form Ngân sách (TN4-U16) (2 giờ)

- Yêu cầu: FIN-16.
- Tệp và lớp: `J/presentation/budget/BudgetLimitSuggestionViewModel.java (mới)`; `TEST/presentation/budget/BudgetLimitSuggestionViewModelTest.java (mới)`; `J/presentation/budget/AddEditBudgetFragment.java (sửa)`; `R/layout/fragment_add_edit_budget.xml (sửa)`.
- Việc làm: 1) ViewModel tính SuggestBudgetLimitUseCase theo phạm vi (toàn bộ hoặc danh mục đang chọn) và tháng đang chỉnh; LiveData<BudgetLimitSuggestion> khi có gợi ý. 2) fragment_add_edit_budget.xml thêm dưới inputLayoutLimitAmount: TextView textLimitSuggestion ('Trung bình 3 tháng gần nhất: 4.000.000đ (thống kê, không phải AI)', số tháng lấy từ monthsUsed) và Chip chipUseLimitSuggestion (Widget.Plix.Chip.Action, 'Dùng số này'); ẩn khi không có gợi ý. 3) AddEditBudgetFragment: chạm chip điền editLimitAmount (định dạng số tiền hiện có), đổi phạm vi thì tính lại. 4) Viết TN4-U16.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): SuggestBudgetLimitUseCase (OWN DP-13-V1); mã hiện có AddEditBudgetFragment và id editLimitAmount, toggleScope, chipGroupCategory.
- Đầu ra: Chip gợi ý hạn mức hoạt động.
- Test: `TN4-U16`.
- Commit gợi ý: `feat: gợi ý hạn mức ngân sách theo trung bình 3 tháng trong form`.
- Tiêu chí xong: TN4-U16 đạt; build debug thành công; lưu ngân sách hiện có không đổi.
- Cắt hoặc dời nếu trễ: Nếu trễ: hoàn tất ở DP-20-V1.


### DP-20 (Thứ Hai 30/11/2026)


**Long — mục tiêu ngày:** Hoàn tất kiểm thử thủ công TN-3: nhắc đúng giờ, Doze, quyền, đăng xuất, đa tài khoản, nhắc định kỳ và mục tiêu; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-20-L1` — Kiểm thử thủ công TN-3: nhắc đúng giờ, Doze, quyền, đăng xuất, đa tài khoản, nhắc định kỳ và mục tiêu (1,5 giờ)

- Yêu cầu: FIN-10, FIN-11, FIN-12, FIN-13.
- Tệp và lớp: `docs/TN2_TN5_KET_QUA_XAC_MINH.md (sửa)`.
- Việc làm: Chạy TN3-M01 đến TN3-M08, ghi độ trễ đo được và kết quả CXM-11; ghi lỗi cho khối dự phòng.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Toàn bộ TN-3 (OWN DP-14 đến DP-19).
- Đầu ra: 8 ca thủ công có kết quả; CXM-11 có quan sát.
- Test: `TN3-M01`, `TN3-M02`, `TN3-M03`, `TN3-M04`, `TN3-M05`, `TN3-M06`, `TN3-M07`, `TN3-M08`.
- Commit gợi ý: `docs: ghi kết quả kiểm thử thủ công TN-3 và quan sát Doze`.
- Tiêu chí xong: 8 ca có kết quả.
- Cắt hoặc dời nếu trễ: Nếu không dựng được lệnh jobscheduler cho M06 và M07: đổi ngày máy sát 09:00 hôm sau và ghi cách làm.

#### `DP-20-L2` — Khối dự phòng (nhận phần trễ của: DP-17-L1, DP-18-L1, DP-19-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất kiểm thử thủ công TN-4 (TN4-M01 đến TN4-M04); đo OCR trên 8 hoá đơn của Vương bằng bản build của Long (TN2-Q01); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-20-V1` — Kiểm thử thủ công TN-4 (TN4-M01 đến TN4-M04) (1 giờ)

- Yêu cầu: FIN-14, FIN-15, FIN-16.
- Tệp và lớp: `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (sửa)`.
- Việc làm: Chạy 4 ca thủ công theo DP_03 mục 2.4 trên dữ liệu thử; ghi kết quả; ghi lỗi cho khối dự phòng.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Toàn bộ TN-4 (OWN DP-11 đến DP-19).
- Đầu ra: 4 ca có kết quả.
- Test: `TN4-M01`, `TN4-M02`, `TN4-M03`, `TN4-M04`.
- Commit gợi ý: `docs: ghi kết quả kiểm thử thủ công TN-4`.
- Tiêu chí xong: 4 ca có kết quả.
- Cắt hoặc dời nếu trễ: Nếu có lỗi: sửa ở DP-23-V2 và chạy lại ca lỗi.

#### `DP-20-V2` — Đo OCR trên 8 hoá đơn của Vương bằng bản build của Long (TN2-Q01) (1 giờ)

- Yêu cầu: AI-08, AI-13.
- Tệp và lớp: ~/plix_receipts/vuong/ket_qua_do_vuong.csv (ngoài kho git).
- Việc làm: Cài bản build debug của develop tính đến hết DP-13 (có Quét hoá đơn và form nhận prefill); quét từng hoá đơn trong bộ của mình, ghi theo cột DP_03 mục 3.5; đồng hồ bấm giờ cho thời gian có kết quả; gửi CSV kết quả (không có ảnh) cho Long qua kênh nhóm trước hết DP-20.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Bản build có Quét hoá đơn do Long hoàn tất ở DP-8-L1 và DP-13-L2 (cách 7 ngày) và ảnh của Vương (OWN DP-8-V2). Phụ thuộc chéo: `DP-13-L2` (DP-13 (23/11/2026), cách 7 ngày).
- Đầu ra: ket_qua_do_vuong.csv.
- Test: `TN2-Q01`.
- Commit gợi ý: `(không commit; kết quả gửi Long để tổng hợp ở DP-22-L1)`.
- Tiêu chí xong: 8 dòng kết quả đầy đủ cột.
- Cắt hoặc dời nếu trễ: Không cắt (CXM-07 cần số liệu thật). Nếu bản build của Long chưa quét hoá đơn chạy được: làm trước DP-23-V1 trong giờ này (không cần mã của Long); đo 8 hoá đơn ngay khi có bản build, ở khối dự phòng DP-22-V3; hoá đơn chưa đo ghi vào BAO_CAO_KIEM_THU và CXM-07 còn mở (DP-22-L1 xử lý thiếu CSV như đã nêu).


### DP-21 (Thứ Ba 01/12/2026)


**Long — mục tiêu ngày:** Hoàn tất đo OCR trên 10 hoá đơn của Long theo quy trình DP_03 mục 3; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-21-L1` — Đo OCR trên 10 hoá đơn của Long theo quy trình DP_03 mục 3 (1 giờ)

- Yêu cầu: AI-08, AI-13.
- Tệp và lớp: ~/plix_receipts/long/ket_qua_do_long.csv (ngoài kho git).
- Việc làm: Chạy app bản debug đã gộp, quét từng hoá đơn trong bộ của mình, ghi theo cột DP_03 mục 3.5: tổng tiền đúng/sai, ngày đúng/sai, tên cửa hàng (đúng/chấp nhận được/sai), dấu tiếng Việt (giữ/một phần/mất), thời gian đến lúc có kết quả (đồng hồ bấm giờ), ghi chú lỗi điển hình. Không đưa ảnh vào git.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Bản app đã tích hợp (OWN DP-13-L2), ảnh và CSV giá trị đúng (OWN DP-2-L1).
- Đầu ra: CSV kết quả đo của Long.
- Test: `TN2-Q01`.
- Commit gợi ý: `(không commit; kết quả tổng hợp ở DP-22-L1)`.
- Tiêu chí xong: 10 dòng kết quả đầy đủ cột.
- Cắt hoặc dời nếu trễ: Không cắt (CXM-07 cần số liệu thật).

#### `DP-21-L2` — Khối dự phòng (nhận phần trễ của: DP-20-L1, DP-19-L1, DP-17-L1, DP-13-L1, DP-12-L1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất thẻ gợi ý định kỳ trên Home: layout, HomeFragment và nối RecurringSuggestionViewModel; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-21-V1` — Thẻ gợi ý định kỳ trên Home: layout, HomeFragment và nối RecurringSuggestionViewModel (2 giờ)

- Yêu cầu: FIN-18, FIN-19.
- Tệp và lớp: `R/layout/fragment_home.xml (sửa)`; `J/presentation/transaction/HomeFragment.java (sửa)`.
- Việc làm: 1) Kéo develop về (Long đã sửa Home ở DP-8-L1 và DP-12-L1). 2) fragment_home.xml thêm CardView cardRecurringSuggestion (Widget.Plix.Card, ẩn mặc định) vào đầu nội dung cuộn: textRecurringSuggestionTitle 'Tạo giao dịch định kỳ?', textRecurringSuggestionDetail (ví dụ 'Tiền nhà 3 tháng liên tiếp, khoảng 3.000.000đ vào ngày 5'), buttonCreateRecurring 'Tạo' (Widget.Plix.Button), buttonDismissRecurring 'Bỏ qua' (Widget.Plix.Button.Text). 3) HomeFragment lấy RecurringSuggestionViewModel, hiện thẻ khi có ứng viên, 'Tạo' điều hướng tới addEditTransactionFragment bằng TransactionPrefillArgs.toBundle(amount, type, occurredAt, note, categoryId, recurringDay) từ RecurringPrefill của accept(), 'Bỏ qua' gọi dismiss và ẩn thẻ; không gọi mạng; không đổi HomeViewModel.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): RecurringSuggestionViewModel (OWN DP-9-V2); fragment_home.xml và HomeFragment sau thay đổi của Long (DP-12-L1, cách 9 ngày); form nhận prefill (OWN DP-7-V2). Phụ thuộc chéo: `DP-12-L1` (DP-12 (22/11/2026), cách 9 ngày).
- Đầu ra: Thẻ gợi ý hoạt động trên Home.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `feat: hiển thị gợi ý tạo giao dịch định kỳ trên màn Home`.
- Tiêu chí xong: Build debug thành công; HomeViewModelTest hiện có vẫn đạt; kéo để làm mới của Long vẫn hoạt động.
- Cắt hoặc dời nếu trễ: Không cắt FIN-19. Nếu trễ: giữ thẻ và nút Tạo, dời nút Bỏ qua sang DP-22-V3.


### DP-22 (Thứ Tư 02/12/2026)


**Long — mục tiêu ngày:** Hoàn tất tổng hợp kết quả đo OCR của hai người và ghi vào báo cáo; sửa lỗi và hồi quy TN-2, TN-3, TN-5: chạy lại toàn bộ unit test và sửa lỗi phát hiện; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-22-L1` — Tổng hợp kết quả đo OCR của hai người và ghi vào báo cáo (1 giờ)

- Yêu cầu: AI-08, AI-13.
- Tệp và lớp: `docs/TN2_KET_QUA_DO_OCR.md (mới)`.
- Việc làm: Gộp ket_qua_do_long.csv và ket_qua_do_vuong.csv thành bảng trong docs/TN2_KET_QUA_DO_OCR.md; tính số lượng thô (ví dụ x trên n hoá đơn đúng tổng tiền) cho từng cột, liệt kê lỗi điển hình; không đặt ngưỡng đạt hay không đạt; ghi kết luận CXM-07 bằng số liệu.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): ket_qua_do_vuong.csv do Vương nộp ở DP-20-V2 (gửi qua kênh nhóm, 2 ngày trước) và CSV của Long (OWN DP-21-L1). Phụ thuộc chéo: `DP-20-V2` (DP-20 (30/11/2026), cách 2 ngày).
- Đầu ra: docs/TN2_KET_QUA_DO_OCR.md.
- Test: `TN2-Q01`.
- Commit gợi ý: `docs: tổng hợp kết quả đo OCR trên hoá đơn thật`.
- Tiêu chí xong: Tài liệu có bảng thô của 15 đến 20 hoá đơn và danh sách lỗi điển hình.
- Cắt hoặc dời nếu trễ: Nếu thiếu CSV của Vương: tổng hợp phần của Long trước và ghi rõ số hoá đơn còn thiếu; phần còn lại bổ sung ở DP-24-L2.

#### `DP-22-L2` — Sửa lỗi và hồi quy TN-2, TN-3, TN-5: chạy lại toàn bộ unit test và sửa lỗi phát hiện (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (các tệp của TN-2, TN-3, TN-5 theo lỗi tìm thấy).
- Việc làm: 1) Chạy gradlew.bat testDebugUnitTest. 2) Duyệt danh sách lỗi ghi trong docs/TN2_TN5_KET_QUA_XAC_MINH.md (DP-8-L2, DP-13-L1, DP-13-L2, DP-20-L1, DP-21-L1) và sửa lỗi chặn. 3) Chạy lại ca thủ công liên quan.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Các tác vụ TN-2/3/5 (OWN).
- Đầu ra: Không còn lỗi chặn ở TN-2, TN-3, TN-5.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `fix: sửa lỗi phát hiện khi kiểm thử TN-2, TN-3, TN-5`.
- Tiêu chí xong: Toàn bộ unit test đạt; mọi lỗi chặn đã đóng.
- Cắt hoặc dời nếu trễ: Lỗi không chặn ghi vào DP_04 mục tồn đọng, không sửa trong ngày này.


**Vương — mục tiêu ngày:** Hoàn tất đăng ký bộ dọn RecurringSuggestionPreferences vào tập UserSessionCleaner của Long; kiểm thử thủ công TN-6 (TN6-M01 đến TN6-M05); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-22-V1` — Đăng ký bộ dọn RecurringSuggestionPreferences vào tập UserSessionCleaner của Long (0,5 giờ)

- Yêu cầu: NF-11, FIN-19.
- Tệp và lớp: `J/core/di/RecurringSuggestionModule.java (mới)`.
- Việc làm: Kéo develop (có UserSessionCleaner và SessionCleanerModule của Long từ DP-1-L1). Tạo RecurringSuggestionModule (@Module @InstallIn(SingletonComponent.class), lớp có phương thức static) với @Provides @IntoSet static UserSessionCleaner provideRecurringSuggestionCleaner(RecurringSuggestionPreferences prefs) { return prefs::clearForUser; }; chạy TNX-U01..U03 và TN6-I01 xác nhận; kiểm tra đăng xuất xoá danh sách bỏ qua.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): UserSessionCleaner, UserSessionCleaners, SessionCleanerModule của Long (DP-1-L1, cách 21 ngày) và RecurringSuggestionPreferences (OWN DP-8-V1). Phụ thuộc chéo: `DP-1-L1` (DP-1 (11/11/2026), cách 21 ngày).
- Đầu ra: Bộ dọn đã đăng ký.
- Test: `TN6-I01`.
- Commit gợi ý: `feat: đăng ký bộ dọn gợi ý định kỳ khi đăng xuất`.
- Tiêu chí xong: Build debug thành công; đăng xuất rồi đăng nhập tài khoản khác không còn khoá bỏ qua của tài khoản trước.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu develop chưa có UserSessionCleaner của Long (DP-1-L1): ghi lỗi hợp đồng C1 cho Long, làm trước DP-22-V2; hoàn tất DP-22-V1 ở khối dự phòng DP-22-V3 sau khi Long hợp nhất, nếu vẫn chưa thì ở khối dự phòng kế tiếp của chính mình (DP-24-V2).

#### `DP-22-V2` — Kiểm thử thủ công TN-6 (TN6-M01 đến TN6-M05) (1 giờ)

- Yêu cầu: FIN-17, FIN-18, FIN-19.
- Tệp và lớp: `docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (sửa)`.
- Việc làm: Chạy 5 ca thủ công theo DP_03 mục 2.6 với dữ liệu thử BD1 (3 tháng liên tiếp); ghi kết quả; TN6-M03 ghi nhận hành vi hai giao dịch cùng tháng của mẫu theo DP_01 mục 8.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Toàn bộ TN-6 (OWN DP-5 đến DP-21).
- Đầu ra: 5 ca có kết quả.
- Test: `TN6-M01`, `TN6-M02`, `TN6-M03`, `TN6-M04`, `TN6-M05`.
- Commit gợi ý: `docs: ghi kết quả kiểm thử thủ công TN-6`.
- Tiêu chí xong: 5 ca có kết quả.
- Cắt hoặc dời nếu trễ: Nếu có lỗi: sửa ở DP-23-V2.

#### `DP-22-V3` — Khối dự phòng (nhận phần trễ của: DP-20-V2, DP-21-V1, DP-22-V1, DP-22-V2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-23 (Thứ Năm 03/12/2026)


**Long — mục tiêu ngày:** Hoàn tất build release R8 lần 1 cho TN-2, TN-3, TN-5; cập nhật MA_TRAN_TRUY_VET.md và README.md; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-23-L1` — Build release R8 lần 1 cho TN-2, TN-3, TN-5 (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: `android/app/build.gradle.kts (chỉ xem)`; `android/app/proguard-rules.pro (sửa nếu R8 báo thiếu)`.
- Việc làm: 1) gradlew.bat assembleRelease. 2) Cài APK, chạy ca chính của quét hoá đơn, nhắc nhở, kéo để làm mới. 3) Nếu R8 làm hỏng ML Kit, Worker hoặc SwipeRefreshLayout, thêm -keep tối thiểu vào proguard-rules.pro theo thông báo lỗi.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Bản debug đã ổn định (OWN).
- Đầu ra: APK release chạy được 3 tính năng.
- Test: `TNX-R04`.
- Commit gợi ý: `fix: cập nhật quy tắc R8 cho thư viện mới`.
- Tiêu chí xong: assembleRelease thành công; 3 tính năng chạy trên bản release.
- Cắt hoặc dời nếu trễ: Nếu R8 lỗi khó: ghi lỗi và dùng khối dự phòng DP-24-L2.

#### `DP-23-L2` — Cập nhật MA_TRAN_TRUY_VET.md và README.md (1 giờ)

- Yêu cầu: NF-04.
- Tệp và lớp: `docs/MA_TRAN_TRUY_VET.md (sửa)`; `README.md (sửa)`.
- Việc làm: Làm đúng các dòng của DP_01 mục 10 cho 2 tệp này: MA_TRAN đổi AUTH-14 và AI-08 sang 'Đã làm' kèm mã nguồn và test, thêm các dòng yêu cầu mới và cập nhật số tổng; README cập nhật bảng tính năng, mục giới hạn đã biết (thêm giới hạn 13, 14, 15 như DP_01 mục 10; không bỏ mục nào vì 12 giới hạn hiện có không nói về 6 tính năng này) và chỉ mục tài liệu.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): Danh sách thay đổi ở DP_01 mục 10 và bảng định danh DP_01 mục 3 (hợp đồng, không cần chờ ai).
- Đầu ra: 2 tệp tài liệu cập nhật.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: cập nhật ma trận truy vết và README cho 6 tính năng mới`.
- Tiêu chí xong: Số dòng yêu cầu trong MA_TRAN khớp DP_01; tên tệp mã nguồn trích đúng thư mục.
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất cập nhật SECURITY_REVIEW.md và HUONG_DAN_TRIEN_KHAI.md (TN-1, TN-4, TN-6); sửa lỗi TN-1, TN-4, TN-6 ghi nhận ở các ca thủ công DP-16, DP-20, DP-22; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-23-V1` — Cập nhật SECURITY_REVIEW.md và HUONG_DAN_TRIEN_KHAI.md (TN-1, TN-4, TN-6) (1 giờ)

- Yêu cầu: SEC-08, NF-04.
- Tệp và lớp: `docs/SECURITY_REVIEW.md (sửa)`; `docs/HUONG_DAN_TRIEN_KHAI.md (sửa)`.
- Việc làm: SECURITY_REVIEW: mục TN-1 (không log mật khẩu/mã, token không lưu khi đặt lại, xác minh bằng TN1-M08) và mục dữ liệu TN-4/TN-6 (chỉ dùng dữ liệu cục bộ, lọc theo user_id). HUONG_DAN_TRIEN_KHAI: bước sửa mẫu email 'Reset password' dùng {{ .Token }} và lưu ý hạn mức email (CXM-01, CXM-06). Long sẽ thêm phần của mình ở DP-25 sau khi kéo develop.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN) và DP_01 mục 10.
- Đầu ra: 2 tệp tài liệu cập nhật.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: cập nhật bảo mật và triển khai cho quên mật khẩu và gợi ý`.
- Tiêu chí xong: Mỗi mục trích đúng tên tệp mã nguồn.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-23-V2` — Sửa lỗi TN-1, TN-4, TN-6 ghi nhận ở các ca thủ công DP-16, DP-20, DP-22 (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (các tệp của TN-1, TN-4, TN-6 theo lỗi tìm thấy).
- Việc làm: Duyệt kết quả các ca thủ công TN1-M, TN4-M, TN6-M; sửa lỗi chặn; chạy lại ca lỗi và unit test liên quan.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Kết quả ca thủ công của chính mình (OWN).
- Đầu ra: Không còn lỗi chặn TN-1, TN-4, TN-6.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `fix: sửa lỗi phát hiện khi kiểm thử TN-1, TN-4, TN-6`.
- Tiêu chí xong: Unit test liên quan đạt; ca lỗi chạy lại đạt.
- Cắt hoặc dời nếu trễ: Lỗi không chặn ghi vào mục tồn đọng, không sửa.


### DP-24 (Thứ Sáu 04/12/2026)


**Long — mục tiêu ngày:** Hoàn tất cập nhật SEQUENCE_DIAGRAMS.md và USE_CASE_DIAGRAM.md cho TN-2, TN-3, TN-5; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-24-L1` — Cập nhật SEQUENCE_DIAGRAMS.md và USE_CASE_DIAGRAM.md cho TN-2, TN-3, TN-5 (1,5 giờ)

- Yêu cầu: NF-04.
- Tệp và lớp: `docs/SEQUENCE_DIAGRAMS.md (sửa)`; `docs/USE_CASE_DIAGRAM.md (sửa)`.
- Việc làm: Thêm luồng TN-2, TN-3, TN-5 theo mẫu hiện có (Mermaid sequenceDiagram, autonumber, dòng 'Nguồn code:') lấy từ DP_02 các mục 2.9, 3.8, 6.8, và thêm use case vào lưu đồ 2 và 1 với «extend» theo DP_02 mục 2.10, 3.9, 6.9. Long đi trước: thêm các khối của mình vào mục riêng (tiêu đề riêng cho TN-2, TN-3, TN-5); Vương thêm khối của mình ở DP-26-V1 sau khi kéo develop. Xung đột (nếu có) chỉ ở cuối tệp, giải bằng giữ cả hai khối.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): DP_02 mục 2.9, 2.10, 3.8, 3.9, 6.8, 6.9 (hợp đồng thiết kế) và mẫu hiện có trong 2 tệp tài liệu.
- Đầu ra: 2 tệp có thêm luồng và use case.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: thêm sơ đồ tuần tự và use case cho quét hoá đơn, nhắc nhở, đồng bộ`.
- Tiêu chí xong: Mermaid hiển thị được; tên lớp trong sơ đồ khớp DP_01 mục 3.
- Cắt hoặc dời nếu trễ: Nếu trễ: làm USE_CASE trước, sơ đồ tuần tự TN-5 sang DP-24-L2.

#### `DP-24-L2` — Khối dự phòng (nhận phần trễ của: DP-24-L1, DP-22-L1, DP-22-L2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất chạy lại toàn bộ unit test và sửa lỗi hồi quy phần của Vương; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-24-V1` — Chạy lại toàn bộ unit test và sửa lỗi hồi quy phần của Vương (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (các tệp theo lỗi tìm thấy).
- Việc làm: Chạy gradlew.bat testDebugUnitTest --rerun trên nhánh của mình đã rebase lên develop; sửa lỗi hồi quy thuộc TN-1, TN-4, TN-6, AuthManager, AddEditTransaction; đẩy lên develop trước hết ngày để Long chạy hồi quy ở DP-26.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Nhánh của chính mình (OWN).
- Đầu ra: Toàn bộ unit test đạt trên nhánh của Vương.
- Test: `TNX-R01`.
- Commit gợi ý: `fix: sửa lỗi hồi quy phần quên mật khẩu, so sánh chi tiêu và gợi ý định kỳ`.
- Tiêu chí xong: testDebugUnitTest đạt toàn bộ; nhánh đã merge vào develop.
- Cắt hoặc dời nếu trễ: Nếu trễ: dùng khối dự phòng DP-24-V2 ngay trong ngày; không dời hạn merge.

#### `DP-24-V2` — Khối dự phòng (nhận phần trễ của: DP-23-V2, DP-24-V1, DP-16-V2, DP-22-V1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-25 (Thứ Bảy 05/12/2026)


**Long — mục tiêu ngày:** Hoàn tất cập nhật SO_DO_KIEN_TRUC.md; cập nhật SECURITY_REVIEW.md (SEC-10) và HUONG_DAN_TRIEN_KHAI.md (phần TN-2, TN-3); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-25-L1` — Cập nhật SO_DO_KIEN_TRUC.md (0,5 giờ)

- Yêu cầu: NF-04.
- Tệp và lớp: `docs/SO_DO_KIEN_TRUC.md (sửa)`.
- Việc làm: Thêm ReceiptScan/ML Kit (trên thiết bị), Reminder workers, ForegroundSyncObserver và UserSessionCleaner vào sơ đồ và chú giải; ghi rõ ML Kit chạy trên thiết bị.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): DP_01 mục 3 (tên lớp).
- Đầu ra: Sơ đồ kiến trúc cập nhật.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: cập nhật sơ đồ kiến trúc cho 6 tính năng mới`.
- Tiêu chí xong: Mermaid hiển thị được.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-25-L2` — Cập nhật SECURITY_REVIEW.md (SEC-10) và HUONG_DAN_TRIEN_KHAI.md (phần TN-2, TN-3) (1 giờ)

- Yêu cầu: SEC-10, NF-04.
- Tệp và lớp: `docs/SECURITY_REVIEW.md (sửa)`; `docs/HUONG_DAN_TRIEN_KHAI.md (sửa)`.
- Việc làm: SECURITY_REVIEW: thêm mục SEC-10 (ảnh không rời thiết bị, xoá ảnh tạm, không log nội dung) kèm cách kiểm chứng TN2-M05, TN2-M06. HUONG_DAN_TRIEN_KHAI mục 4.3 (Cài lên điện thoại): máy cần Google Play services cho ML Kit, mô hình ML Kit tải lần đầu, quyền thông báo cho nhắc nhở. Vương đã sửa 2 tệp này ở DP-23-V1; kéo develop về trước.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Kết quả TN2-M05, TN2-M06 (OWN DP-13-L2) và tài liệu sau DP-23-V1. Phụ thuộc chéo: `DP-23-V1` (DP-23 (03/12/2026), cách 2 ngày).
- Đầu ra: 3 tệp tài liệu cập nhật.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: cập nhật bảo mật và hướng dẫn triển khai cho quét hoá đơn và nhắc nhở`.
- Tiêu chí xong: Mỗi mục trích đúng tên tệp mã nguồn.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu phần của Vương (DP-23-V1) chưa hợp nhất vào develop: Long viết mục TN-2, TN-3 trước trên nhánh dp/long (mục riêng trong cùng tệp) rồi hợp nhất sau khi develop có phần của Vương; phần trễ nhận vào khối dự phòng DP-25-L3.

#### `DP-25-L3` — Khối dự phòng (nhận phần trễ của: DP-23-L1, DP-23-L2, DP-24-L1, DP-25-L1, DP-25-L2) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất build release R8 và chạy thử TN-1, TN-4, TN-6 trên bản release; cập nhật KICH_BAN_DEMO.md (TN-1, TN-4, TN-6); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-25-V1` — Build release R8 và chạy thử TN-1, TN-4, TN-6 trên bản release (0,5 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: `android/app/proguard-rules.pro (chỉ xem)`.
- Việc làm: Kéo develop (quy tắc R8 mới của Long từ DP-23-L1), gradlew.bat assembleRelease, cài APK, chạy TN1-M03, TN4-M01, TN6-M01 trên bản release.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): proguard-rules.pro sau DP-23-L1 (cách 2 ngày) và mã của mình. Phụ thuộc chéo: `DP-23-L1` (DP-23 (03/12/2026), cách 2 ngày).
- Đầu ra: Bản release chạy được 3 tính năng.
- Test: `TNX-R04`.
- Commit gợi ý: `chore: xác nhận bản release R8 cho quên mật khẩu, so sánh chi tiêu và gợi ý định kỳ`.
- Tiêu chí xong: assembleRelease thành công; 3 ca đạt trên bản release.
- Cắt hoặc dời nếu trễ: Ba DTO mới đều nằm trong `data/remote/dto` và đã được rule hiện có `-keep class com.longvuong.plix.data.remote.dto.** { *; }` trong proguard-rules.pro bao phủ, nên Vương không sửa tệp này; nếu bản release vẫn lỗi JSON của Supabase: ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, Long (chủ tệp) xử lý ở khối dự phòng DP-27-L2.

#### `DP-25-V2` — Cập nhật KICH_BAN_DEMO.md (TN-1, TN-4, TN-6) (1 giờ)

- Yêu cầu: NF-04, NF-12.
- Tệp và lớp: `docs/KICH_BAN_DEMO.md (sửa)`.
- Việc làm: Thêm bước demo: quên mật khẩu bằng mã 6 chữ số (có tài khoản thử và hộp thư mở sẵn), thẻ so sánh tháng, dự báo hạn mức, gợi ý hạn mức, thẻ gợi ý định kỳ (dữ liệu BD1 nạp sẵn); ghi thời lượng ước tính từng bước. Long thêm phần của mình ở DP-28-L1 sau khi kéo develop.
- Đầu vào (Hợp đồng và bản giả đã chốt ở DP_02 phần B (không cần mã của người kia)): DP_01 mục 3 (tên màn) và kịch bản hiện có docs/KICH_BAN_DEMO.md.
- Đầu ra: Kịch bản demo có phần của Vương.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: thêm bước demo quên mật khẩu, so sánh chi tiêu và gợi ý định kỳ`.
- Tiêu chí xong: Mỗi bước có dữ liệu chuẩn bị trước và kết quả mong đợi.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-25-V3` — Khối dự phòng (nhận phần trễ của: DP-25-V1, DP-25-V2, DP-23-V1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-26 (Chủ nhật 06/12/2026)


**Long — mục tiêu ngày:** Hoàn tất chạy lại toàn bộ test: unit, instrumented, pytest backend; cập nhật BAO_CAO_KIEM_THU.md và PHU_LUC_DANH_SACH_TEST.md; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-26-L1` — Chạy lại toàn bộ test: unit, instrumented, pytest backend (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: `docs/BAO_CAO_KIEM_THU.md (sửa ở DP-26-L2)`.
- Việc làm: Sau khi Vương gộp bản sửa lỗi ở DP-24-V1: kéo develop, chạy gradlew.bat testDebugUnitTest --rerun, gradlew.bat connectedDebugAndroidTest và python -m pytest -q trong backend; ghi số test và số lỗi.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): develop sau DP-24-V1 (Vương, 2 ngày trước). Phụ thuộc chéo: `DP-24-V1` (DP-24 (04/12/2026), cách 2 ngày).
- Đầu ra: Số liệu chạy thật của 3 bộ test.
- Test: `TNX-R01`, `TNX-R02`, `TNX-R03`.
- Commit gợi ý: `chore: chạy lại toàn bộ bộ test trước đóng băng`.
- Tiêu chí xong: Có số liệu của 3 bộ test; test mới đều đạt (2 test hiệu năng Room đã biết được ghi chú riêng).
- Cắt hoặc dời nếu trễ: Nếu có lỗi mới: ghi vào BAO_CAO_KIEM_THU mục tồn đọng, chủ tính năng sửa ở DP-28 (Vương: khối dự phòng DP-28-V2), Long chạy lại phần liên quan ở DP-30-L1. Nếu phần của Vương (DP-24-V1) chưa hợp nhất: chạy toàn bộ test trên develop hiện tại, ghi các test của Vương chưa có kết quả vào mục tồn đọng và chạy lại ở khối dự phòng DP-27-L2.

#### `DP-26-L2` — Cập nhật BAO_CAO_KIEM_THU.md và PHU_LUC_DANH_SACH_TEST.md (1 giờ)

- Yêu cầu: NF-04.
- Tệp và lớp: `docs/BAO_CAO_KIEM_THU.md (sửa)`; `docs/PHU_LUC_DANH_SACH_TEST.md (sửa)`.
- Việc làm: Cập nhật Mục 2 (số test) theo quy ước ở DP_03 mục 7; thêm mục 'Kiểm thử 6 tính năng bổ sung' tóm tắt kết quả TN*-M, TN2-Q01; tạo lại phụ lục bằng cách liệt kê hàm @Test và đánh dấu các test mới.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Kết quả chạy ở DP-26-L1 (OWN).
- Đầu ra: 2 tệp báo cáo cập nhật.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: cập nhật báo cáo kiểm thử và phụ lục test`.
- Tiêu chí xong: Số test trong báo cáo khớp số hàm @Test đếm được.
- Cắt hoặc dời nếu trễ: Không cắt.


**Vương — mục tiêu ngày:** Hoàn tất cập nhật SEQUENCE_DIAGRAMS.md và USE_CASE_DIAGRAM.md (TN-1, TN-4, TN-6); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-26-V1` — Cập nhật SEQUENCE_DIAGRAMS.md và USE_CASE_DIAGRAM.md (TN-1, TN-4, TN-6) (1 giờ)

- Yêu cầu: NF-04.
- Tệp và lớp: `docs/SEQUENCE_DIAGRAMS.md (sửa)`; `docs/USE_CASE_DIAGRAM.md (sửa)`.
- Việc làm: Kéo develop (Long thêm khối TN-2, TN-3, TN-5 ở DP-24-L1). Thêm luồng TN-1, TN-4, TN-6 theo DP_02 các mục 1.9, 5.8, 7.8 (Mermaid sequenceDiagram, autonumber, dòng 'Nguồn code:') và use case «extend» theo DP_02 các mục 1.10, 5.9, 7.9 vào mục riêng của TN-1, TN-4, TN-6.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Tài liệu sau thay đổi của Long ở DP-24-L1 (cách 2 ngày) và DP_02. Phụ thuộc chéo: `DP-24-L1` (DP-24 (04/12/2026), cách 2 ngày).
- Đầu ra: 2 tệp có thêm luồng và use case.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `docs: thêm sơ đồ tuần tự và use case cho quên mật khẩu, so sánh chi tiêu và gợi ý định kỳ`.
- Tiêu chí xong: Mermaid hiển thị được; tên lớp khớp DP_01 mục 3.
- Cắt hoặc dời nếu trễ: Nếu trễ: làm USE_CASE trước, SEQUENCE ở DP-26-V2.

#### `DP-26-V2` — Khối dự phòng (nhận phần trễ của: DP-26-V1, DP-24-V1, DP-25-V1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-27 (Thứ Hai 07/12/2026)


**Long — mục tiêu ngày:** Hoàn tất build release R8 lần cuối và hồi quy luồng cốt lõi; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-27-L1` — Build release R8 lần cuối và hồi quy luồng cốt lõi (1,5 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: `android/app/build.gradle.kts (chỉ xem)`.
- Việc làm: assembleRelease từ develop mới nhất, cài APK, chạy TNX-R05 (đăng ký, đăng nhập, giao dịch, ngân sách, mục tiêu, đồng bộ, đăng xuất 18.5) và 6 tính năng mới trên bản release.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): develop sau DP-24-V1 (Vương, 3 ngày trước). Phụ thuộc chéo: `DP-24-V1` (DP-24 (04/12/2026), cách 3 ngày).
- Đầu ra: APK release chạy đủ 6 tính năng.
- Test: `TNX-R04`, `TNX-R05`.
- Commit gợi ý: `chore: xác nhận bản release R8 chạy đủ tính năng`.
- Tiêu chí xong: Không crash; mọi ca chính đạt.
- Cắt hoặc dời nếu trễ: Lỗi release do mã của Vương: ghi vào mục tồn đọng, Vương sửa ở DP-29-V1 (cách 2 ngày). Nếu phần của Vương (DP-24-V1) chưa hợp nhất: build release từ develop hiện tại, chạy TNX-R05 và các ca của TN-2, TN-3, TN-5 trước; phần của Vương chạy lại ở khối dự phòng DP-27-L2.

#### `DP-27-L2` — Khối dự phòng (nhận phần trễ của: DP-26-L1, DP-27-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất chạy lại luồng chính TN-1, TN-4, TN-6 trên bản release và hồi quy luồng cốt lõi của phần mình; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-27-V1` — Chạy lại luồng chính TN-1, TN-4, TN-6 trên bản release và hồi quy luồng cốt lõi của phần mình (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (không đổi tệp trừ khi sửa lỗi).
- Việc làm: Chạy lại TN1-M03, TN1-M07, TN4-M01, TN4-M03, TN6-M01, TN6-M02 trên APK release dựng từ nhánh của mình; kiểm tra đăng xuất rồi đăng nhập tài khoản khác không còn dữ liệu gợi ý của tài khoản trước.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): APK release dựng từ nhánh của chính mình (OWN DP-25-V1).
- Đầu ra: 6 ca thủ công đạt trên bản release.
- Test: `TN1-M03`, `TN1-M07`, `TN4-M01`, `TN4-M03`, `TN6-M01`, `TN6-M02`.
- Commit gợi ý: `chore: xác nhận luồng chính trên bản release`.
- Tiêu chí xong: 6 ca đạt; không crash.
- Cắt hoặc dời nếu trễ: Nếu ca không đạt: sửa trong khối dự phòng cùng ngày.

#### `DP-27-V2` — Khối dự phòng (nhận phần trễ của: DP-27-V1, DP-24-V1, DP-26-V1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-28 (Thứ Ba 08/12/2026)


**Long — mục tiêu ngày:** Hoàn tất diễn tập demo và cập nhật KICH_BAN_DEMO.md (TN-2, TN-3, TN-5); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-28-L1` — Diễn tập demo và cập nhật KICH_BAN_DEMO.md (TN-2, TN-3, TN-5) (1,5 giờ)

- Yêu cầu: NF-04, NF-12.
- Tệp và lớp: `docs/KICH_BAN_DEMO.md (sửa)`.
- Việc làm: Thêm bước demo cho quét hoá đơn (có bản in HD1 sẵn), nhắc nhở (đặt +2 phút), kéo để làm mới và dòng đồng bộ lần cuối; mỗi người tự diễn tập toàn bộ kịch bản một mình trên bản build của develop tính đến hết DP-26 (cách 2 ngày), ghi thời gian và lỗi. Vương đã sửa tệp này ở DP-25-V2; kéo develop về trước.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): KICH_BAN_DEMO.md sau DP-25-V2 và bản build develop hết DP-26. Phụ thuộc chéo: `DP-25-V2` (DP-25 (05/12/2026), cách 3 ngày).
- Đầu ra: Kịch bản demo cập nhật, danh sách lỗi diễn tập.
- Test: `TNX-R06`.
- Commit gợi ý: `docs: cập nhật kịch bản demo cho quét hoá đơn, nhắc nhở và kéo để làm mới`.
- Tiêu chí xong: Diễn tập chạy trọn vẹn một lần không lỗi chặn.
- Cắt hoặc dời nếu trễ: Nếu lỗi chặn: ghi vào danh sách cho DP-29. Nếu phần KICH_BAN_DEMO của Vương (DP-25-V2) chưa hợp nhất: Long viết và diễn tập phần TN-2, TN-3, TN-5 trước trên nhánh dp/long rồi hợp nhất sau khi develop có phần của Vương; phần trễ nhận vào khối dự phòng DP-28-L2.

#### `DP-28-L2` — Khối dự phòng (nhận phần trễ của: DP-28-L1, DP-27-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất diễn tập demo toàn bộ kịch bản một mình trên bản build develop hết DP-26 (TNX-R06); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-28-V1` — Diễn tập demo toàn bộ kịch bản một mình trên bản build develop hết DP-26 (TNX-R06) (1,5 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (ghi danh sách lỗi vào docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md mục diễn tập).
- Việc làm: Dựng bản build từ develop tính đến hết DP-26 (cách 2 ngày), chạy toàn bộ KICH_BAN_DEMO.md (cả 6 tính năng) một mình, bấm giờ từng bước, ghi lỗi và chỗ vấp.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): KICH_BAN_DEMO.md sau DP-25-V2 (phần của Vương; phần của Long được thêm ở DP-28-L1 cùng ngày nên không dùng) và bản build develop hết DP-26 (gồm kết quả chạy lại test DP-26-L1 của Long, cách 2 ngày). Phụ thuộc chéo: `DP-26-L1` (DP-26 (06/12/2026), cách 2 ngày).
- Đầu ra: Danh sách lỗi và thời lượng diễn tập.
- Test: `TNX-R06`.
- Commit gợi ý: `docs: ghi kết quả diễn tập demo của Vương`.
- Tiêu chí xong: Chạy trọn kịch bản một lần; lỗi chặn được ghi lại.
- Cắt hoặc dời nếu trễ: Không cắt. Nếu develop chưa có đủ phần của Long hết DP-26: diễn tập trước kịch bản TN-1, TN-4, TN-6 và ghi các kịch bản chưa chạy; phần còn lại diễn tập ở khối dự phòng DP-28-V2.

#### `DP-28-V2` — Khối dự phòng (nhận phần trễ của: DP-28-V1, lỗi do Long báo ở DP-26-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Nhận lỗi thuộc phần của Vương trong mục tồn đọng của BAO_CAO_KIEM_THU do Long ghi ở DP-26-L1 (cách 2 ngày); sửa, chạy lại test liên quan; nếu không có lỗi nào thuộc phần của mình, hoàn tất phần trễ của DP-28-V1.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Mục tồn đọng của BAO_CAO_KIEM_THU do Long ghi ở DP-26-L1 (cách 2 ngày) và phần chưa xong của các tác vụ nêu trong tiêu đề (OWN). Phụ thuộc chéo: `DP-26-L1` (DP-26 (06/12/2026), cách 2 ngày).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu Long chưa ghi mục tồn đọng ở DP-26-L1: hoàn tất phần trễ của DP-28-V1 (đã nêu ở Việc làm) và nhận lỗi ở DP-29-V1. Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-29 (Thứ Tư 09/12/2026)


**Long — mục tiêu ngày:** Hoàn tất sửa lỗi từ buổi diễn tập demo (phần TN-2, TN-3, TN-5 và lỗi chung); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-29-L1` — Sửa lỗi từ buổi diễn tập demo (phần TN-2, TN-3, TN-5 và lỗi chung) (1,5 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (các tệp theo lỗi tìm thấy ở DP-28-L1).
- Việc làm: Sửa lỗi chặn trong danh sách diễn tập thuộc TN-2, TN-3, TN-5 hoặc luồng chung; chạy lại test liên quan và ca thủ công.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Danh sách lỗi diễn tập (OWN DP-28-L1).
- Đầu ra: Không còn lỗi chặn trong danh sách.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `fix: sửa lỗi phát hiện khi diễn tập demo`.
- Tiêu chí xong: Test liên quan đạt; ca thủ công bị lỗi đạt.
- Cắt hoặc dời nếu trễ: Lỗi không chặn ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, không sửa.

#### `DP-29-L2` — Khối dự phòng (nhận phần trễ của: DP-29-L1, DP-28-L1) (0,5 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất sửa lỗi từ buổi diễn tập demo và từ bản release của Long (phần của Vương); cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-29-V1` — Sửa lỗi từ buổi diễn tập demo và từ bản release của Long (phần của Vương) (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: (các tệp theo lỗi tìm thấy).
- Việc làm: Sửa lỗi chặn thuộc TN-1, TN-4, TN-6 trong danh sách diễn tập của chính mình (DP-28-V1) và lỗi release do Long ghi ở DP-27-L1 (cách 2 ngày); chạy lại test liên quan.
- Đầu vào (Tích hợp thật với sản phẩm của người kia (khoảng cách ngày ở mục 6.2)): Danh sách lỗi diễn tập (OWN DP-28-V1) và mục tồn đọng do Long ghi ở DP-27-L1. Phụ thuộc chéo: `DP-27-L1` (DP-27 (07/12/2026), cách 2 ngày).
- Đầu ra: Không còn lỗi chặn trong danh sách.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `fix: sửa lỗi phát hiện khi diễn tập demo và bản release`.
- Tiêu chí xong: Test liên quan đạt; ca bị lỗi đạt.
- Cắt hoặc dời nếu trễ: Lỗi không chặn ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, không sửa. Nếu mục tồn đọng do Long ghi ở DP-27-L1 chưa có: sửa trước lỗi từ buổi diễn tập DP-28-V1; lỗi release của Long (nếu có) sửa ở khối dự phòng DP-29-V2.

#### `DP-29-V2` — Khối dự phòng (nhận phần trễ của: DP-29-V1, DP-28-V1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


### DP-30 (Thứ Năm 10/12/2026)


**Long — mục tiêu ngày:** Hoàn tất đóng băng: kiểm tra Definition of Done, build và tag; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-30-L1` — Đóng băng: kiểm tra Definition of Done, build và tag (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: `README.md (sửa)`.
- Việc làm: Rebase nhánh của Long lên develop (tính đến hết DP-28), chạy lại unit test và assembleRelease lần cuối, đối chiếu Master Plan 27.2 và 27.3, ghi số liệu cuối vào README, merge nhánh của Long vào develop, tạo tag Git freeze-long và dừng nhận thay đổi mã của Long. Vương tự đóng băng nhánh của mình ở DP-30-V1 (tag freeze-vuong) độc lập.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Nhánh của Long đã rebase lên develop tính đến hết DP-28 (cách 2 ngày) và mọi tác vụ OWN của Long.
- Đầu ra: Nhánh long đã merge vào develop và có tag freeze-long.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: đóng băng phần việc của Long trong bản bổ sung 6 tính năng`.
- Tiêu chí xong: Build debug và release thành công, unit test đạt, tag freeze-long đã tạo.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-30-L2` — Khối dự phòng (nhận phần trễ của: DP-29-L1, DP-30-L1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: báo ngay trong ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


**Vương — mục tiêu ngày:** Hoàn tất đóng băng phần việc của Vương: kiểm tra Definition of Done, build và tag; cuối ngày build debug thành công và ứng dụng mở được. Tổng 2 giờ.

#### `DP-30-V1` — Đóng băng phần việc của Vương: kiểm tra Definition of Done, build và tag (1 giờ)

- Yêu cầu: NF-12.
- Tệp và lớp: Không có.
- Việc làm: Rebase nhánh của Vương lên develop (tính đến hết DP-28), chạy lại unit test và assembleRelease, đối chiếu Master Plan 27.2 và 27.3, merge nhánh vào develop, tạo tag Git freeze-vuong và dừng nhận thay đổi mã của Vương.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Nhánh của Vương đã rebase lên develop tính đến hết DP-28 (cách 2 ngày) và mọi tác vụ OWN của Vương.
- Đầu ra: Nhánh vuong đã merge vào develop và có tag freeze-vuong.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: đóng băng phần việc của Vương trong bản bổ sung 6 tính năng`.
- Tiêu chí xong: Build debug và release thành công, unit test đạt, tag freeze-vuong đã tạo.
- Cắt hoặc dời nếu trễ: Không cắt.

#### `DP-30-V2` — Khối dự phòng (nhận phần trễ của: DP-29-V1, DP-30-V1) (1 giờ)

- Yêu cầu: NF-03.
- Tệp và lớp: Không có.
- Việc làm: Chỉ dùng cho phần trễ hoặc lỗi của các tác vụ liệt kê trong ngoặc; không nhận việc mới. Cuối khối chạy lại build debug và test của phần vừa sửa.
- Đầu vào (Sản phẩm của chính người làm ở ngày trước, hoặc mã có sẵn): Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN).
- Đầu ra: Các tác vụ nêu trong tiêu đề hoàn tất; build debug thành công.
- Test: không có test riêng (đầu ra kiểm bằng tiêu chí xong).
- Commit gợi ý: `chore: hoàn tất phần trễ trong khối dự phòng`.
- Tiêu chí xong: Các tác vụ được nhận đã đạt tiêu chí hoàn thành của chính chúng; không có việc mới được thêm.
- Cắt hoặc dời nếu trễ: Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp.


## 4. Tổng giờ

### 4.1. Theo người và theo tính năng

| Hạng mục | Long (giờ) | Vương (giờ) | Cộng (giờ) |
|---|---|---|---|
| TN-1: Quên mật khẩu và Đổi mật khẩu | 0 | 14 | 14 |
| TN-2: Quét hoá đơn (OCR trên thiết bị) | 15 | 2 | 17 |
| TN-3: Nhắc nhở thông minh | 13 | 0 | 13 |
| TN-4: Thống kê so sánh và gợi ý ngân sách | 0 | 12 | 12 |
| TN-5: Kéo để làm mới và đồng bộ | 8 | 0 | 8 |
| TN-6: Gợi ý giao dịch định kỳ từ lịch sử | 0 | 10,5 | 10,5 |
| Việc chung (hợp đồng, tài liệu, hồi quy, build, demo, đóng băng) | 15 | 12 | 27 |
| Khối dự phòng | 9 | 9,5 | 18,5 |
| **Tổng** | **60** | **60** | **120** |

Việc của một tính năng do người kia làm được tính theo tính năng: Vương làm hai việc của TN-2 (chụp bộ hoá đơn của Vương và đo bằng bản build của Long), Long không có việc nào của TN-1, TN-4, TN-6 ngoài các việc chung ở dòng 'Việc chung'.

### 4.2. Theo người và theo tuần

| Tuần | Long (giờ) | Vương (giờ) |
|---|---|---|
| Tuần 1 (DP-1 (11/11/2026) đến DP-7 (17/11/2026)) | 14 | 14 |
| Tuần 2 (DP-8 (18/11/2026) đến DP-14 (24/11/2026)) | 14 | 14 |
| Tuần 3 (DP-15 (25/11/2026) đến DP-21 (01/12/2026)) | 14 | 14 |
| Tuần 4 (DP-22 (02/12/2026) đến DP-28 (08/12/2026)) | 14 | 14 |
| Tuần 5 (hai ngày cuối) (DP-29 (09/12/2026) đến DP-30 (10/12/2026)) | 4 | 4 |
| **Tổng** | **60** | **60** |

### 4.3. Theo người và theo ngày (kiểm tra 2,0 giờ mỗi ngày)

| Ngày | Long (giờ) | Vương (giờ) | Đúng 2,0 giờ mỗi người |
|---|---|---|---|
| DP-1 (11/11/2026) | 2 | 2 | Đạt |
| DP-2 (12/11/2026) | 2 | 2 | Đạt |
| DP-3 (13/11/2026) | 2 | 2 | Đạt |
| DP-4 (14/11/2026) | 2 | 2 | Đạt |
| DP-5 (15/11/2026) | 2 | 2 | Đạt |
| DP-6 (16/11/2026) | 2 | 2 | Đạt |
| DP-7 (17/11/2026) | 2 | 2 | Đạt |
| DP-8 (18/11/2026) | 2 | 2 | Đạt |
| DP-9 (19/11/2026) | 2 | 2 | Đạt |
| DP-10 (20/11/2026) | 2 | 2 | Đạt |
| DP-11 (21/11/2026) | 2 | 2 | Đạt |
| DP-12 (22/11/2026) | 2 | 2 | Đạt |
| DP-13 (23/11/2026) | 2 | 2 | Đạt |
| DP-14 (24/11/2026) | 2 | 2 | Đạt |
| DP-15 (25/11/2026) | 2 | 2 | Đạt |
| DP-16 (26/11/2026) | 2 | 2 | Đạt |
| DP-17 (27/11/2026) | 2 | 2 | Đạt |
| DP-18 (28/11/2026) | 2 | 2 | Đạt |
| DP-19 (29/11/2026) | 2 | 2 | Đạt |
| DP-20 (30/11/2026) | 2 | 2 | Đạt |
| DP-21 (01/12/2026) | 2 | 2 | Đạt |
| DP-22 (02/12/2026) | 2 | 2 | Đạt |
| DP-23 (03/12/2026) | 2 | 2 | Đạt |
| DP-24 (04/12/2026) | 2 | 2 | Đạt |
| DP-25 (05/12/2026) | 2 | 2 | Đạt |
| DP-26 (06/12/2026) | 2 | 2 | Đạt |
| DP-27 (07/12/2026) | 2 | 2 | Đạt |
| DP-28 (08/12/2026) | 2 | 2 | Đạt |
| DP-29 (09/12/2026) | 2 | 2 | Đạt |
| DP-30 (10/12/2026) | 2 | 2 | Đạt |

### 4.4. Theo tính năng và theo yêu cầu

Số công việc triển khai theo từng mã yêu cầu mới của DP_01 mục 3.1 và tổng giờ của các công việc ghi mã đó (các mã hiện có NF-04 và SEC-08 chỉ là mã phụ trong trường 'Yêu cầu' của một số công việc nên không có dòng riêng; một công việc có nhiều mã được tính cho từng mã, nên cột này không cộng lại thành tổng giờ):

| Yêu cầu | Tính năng | Số công việc | Giờ |
|---|---|---|---|
| AUTH-14 | TN-1 | 8 | 10,25 |
| AUTH-15 | TN-1 | 9 | 9,75 |
| AUTH-16 | TN-1 | 8 | 11,25 |
| AI-08 | TN-2 | 13 | 13,5 |
| AI-13 | TN-2 | 7 | 8,5 |
| AI-14 | TN-2 | 1 | 0,5 |
| SEC-10 | TN-2 | 8 | 9,5 |
| FIN-10 | TN-3 | 6 | 8,5 |
| FIN-11 | TN-3 | 5 | 7 |
| FIN-12 | TN-3 | 5 | 6,5 |
| FIN-13 | TN-3 | 6 | 8,5 |
| FIN-14 | TN-4 | 3 | 5 |
| FIN-15 | TN-4 | 3 | 4,5 |
| FIN-16 | TN-4 | 3 | 4,5 |
| SYNC-10 | TN-5 | 5 | 5,5 |
| SYNC-11 | TN-5 | 3 | 3 |
| SYNC-12 | TN-5 | 5 | 3 |
| FIN-17 | TN-6 | 6 | 7 |
| FIN-18 | TN-6 | 7 | 8 |
| FIN-19 | TN-6 | 4 | 5 |
| FIN-20 | XC | 3 | 2,5 |
| NF-11 | XC | 5 | 4 |
| NF-12 | XC | 15 | 16,5 |

## 5. Dự phòng và ngân sách giờ

| Tuần | Dự phòng Long (giờ) | Dự phòng Vương (giờ) | Dự phòng cộng (giờ) | Tổng giờ tuần | Tỉ lệ |
|---|---|---|---|---|---|
| Tuần 1 (DP-1 (11/11/2026) đến DP-7 (17/11/2026)) | 1,5 | 1 | 2,5 | 28 | 8,9% |
| Tuần 2 (DP-8 (18/11/2026) đến DP-14 (24/11/2026)) | 2 | 1,5 | 3,5 | 28 | 12,5% |
| Tuần 3 (DP-15 (25/11/2026) đến DP-21 (01/12/2026)) | 2 | 0,5 | 2,5 | 28 | 8,9% |
| Tuần 4 (DP-22 (02/12/2026) đến DP-28 (08/12/2026)) | 2 | 4,5 | 6,5 | 28 | 23,2% |
| Tuần 5 (hai ngày cuối) (DP-29 (09/12/2026) đến DP-30 (10/12/2026)) | 1,5 | 2 | 3,5 | 8 | 43,8% |
| **Tổng** | **9** | **9,5** | **18,5** | **120** | **15,4%** |

Dự phòng là 18,5 giờ trên 120 giờ, tức 15,4% (trong khoảng 15 đến 20% theo yêu cầu) và nằm rải ở cả bốn tuần đầu cùng hai ngày cuối.

**Ngân sách giờ:** tổng ước lượng từ dưới lên bằng đúng quỹ giờ (120 giờ = 2 người x 30 ngày x 2,0 giờ), nên không có phần vượt quỹ giờ để đánh dấu. Giờ của từng công việc được ước lượng riêng theo khối lượng đã nêu ở mục 3; không có công việc nào được nén cho vừa hoặc đệm cho đủ giờ, và phần chênh lệch giữa tổng công việc cốt lõi và quỹ giờ chính là các khối dự phòng ở bảng trên.

**Thứ tự cắt nếu phần trễ lớn hơn dự phòng** (chỉ áp dụng khi nhóm quyết định, kế hoạch này không tự cắt): TN-6, rồi TN-4, rồi TN-2, sau đó các mục còn lại. Giờ giải phóng khi cắt từng tính năng:

| Tính năng | Tên | Số công việc | Giờ của Long | Giờ của Vương | Công việc |
|---|---|---|---|---|---|
| TN-6 | Gợi ý giao dịch định kỳ từ lịch sử | 9 | 0 | 10,5 | DP-5-V1, DP-6-V1, DP-6-V2, DP-7-V1, DP-8-V1, DP-9-V1, DP-9-V2, DP-21-V1, DP-22-V2 |
| TN-4 | Thống kê so sánh và gợi ý ngân sách | 7 | 0 | 12 | DP-11-V1, DP-12-V1, DP-13-V1, DP-17-V1, DP-18-V1, DP-19-V1, DP-20-V1 |
| TN-2 | Quét hoá đơn (OCR trên thiết bị) | 15 | 15 | 2 | DP-1-L3, DP-2-L1, DP-2-L2, DP-3-L1, DP-4-L1, DP-5-L1, DP-6-L1, DP-7-L1, DP-8-L1, DP-8-L2, DP-13-L2, DP-21-L1, DP-22-L1, DP-8-V2, DP-20-V2 |
| TN-3 | Nhắc nhở thông minh | 10 | 13 | 0 | DP-14-L1, DP-14-L2, DP-15-L1, DP-16-L1, DP-16-L2, DP-17-L1, DP-18-L1, DP-18-L2, DP-19-L1, DP-20-L1 |
| TN-5 | Kéo để làm mới và đồng bộ | 8 | 8 | 0 | DP-9-L1, DP-9-L2, DP-9-L3, DP-10-L1, DP-10-L2, DP-11-L1, DP-12-L1, DP-13-L1 |
| TN-1 | Quên mật khẩu và Đổi mật khẩu | 12 | 0 | 14 | DP-1-V1, DP-2-V1, DP-2-V2, DP-2-V3, DP-3-V1, DP-4-V1, DP-10-V1, DP-14-V1, DP-15-V1, DP-15-V2, DP-16-V1, DP-16-V2 |

Khi cắt một tính năng, các công việc phụ thuộc vào nó (cột 'Phụ thuộc' ở mục 6.2) và các dòng tương ứng ở DP_01 mục 10 cũng bị bỏ; giờ giải phóng được dùng cho việc trễ của tính năng còn lại, không nhận việc mới.


## 6. Bảng phụ thuộc

### 6.1. Đầu vào của mỗi công việc đến từ đâu

Cột 'Loại nguồn' lấy từ trường loại của công việc: `PRE` mã có sẵn; `OWN` sản phẩm của chính người làm; `CON` hợp đồng DP_02 phần B; `INT` tích hợp với người kia; `ADM` xác minh hoặc chuẩn bị đầu vào độc lập. Mọi công việc không phải `INT` không cần đầu ra của người kia.

| Công việc | Loại nguồn | Đầu vào | Phụ thuộc chéo |
|---|---|---|---|
| DP-1-L1 | PRE | Mã hiện có: LogoutRepositoryImpl.clearLocalSession (data/repository/LogoutRepositoryImpl.java dòng 129 đến 152) | không |
| DP-1-L2 | PRE | Mã hiện có: nav_graph.xml (addEditTransactionFragment chỉ có argument transactionId) | không |
| DP-1-L3 | ADM | Mã hiện có: android/app/build.gradle.kts mục dependencies; tài liệu chính thức đã tra ở DP_02 mục 0 | không |
| DP-2-L1 | ADM | Hoá đơn giấy thật của Long (không phụ thuộc mã hay người khác) | không |
| DP-2-L2 | PRE | Mã hiện có: file_paths.xml chỉ có exports; AndroidManifest.xml đã có FileProvider ${applicationId}.fileprovider | không |
| DP-3-L1 | CON | Quy tắc đã chốt ở DP_02 mục 2.6 và hằng số FormValidator.MAX_AMOUNT, MAX_PAST_YEARS (domain/validation/FormValidator.java) | không |
| DP-4-L1 | OWN | ReceiptTextParser từ DP-3-L1 (OWN) và số liệu tính tay ở DP_02 mục 2.7 | không |
| DP-4-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-5-L1 | OWN | ReceiptImageStore từ DP-2-L2 (OWN); mẫu repository: data/repository/AiRepositoryImpl.java | không |
| DP-5-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-6-L1 | OWN | ReceiptRepository (hợp đồng DP_02 phần B, OWN từ DP-5-L1) và ReceiptTextParser (OWN) | không |
| DP-6-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-7-L1 | OWN | ReceiptScanViewModel (OWN DP-6-L1), TransactionPrefillArgs (OWN DP-1-L2), mẫu UI: fragment_quick_add_nl.xml và QuickAddNlFragment | không |
| DP-8-L1 | OWN | ExpandableFabView hiện có (2 thẻ: cardFabQuickAdd, cardFabAddTransaction), receiptScanFragment từ DP-7-L1 (OWN) | không |
| DP-8-L2 | OWN | Màn Quét hoá đơn (OWN DP-7-L1) và FAB (OWN DP-8-L1) | không |
| DP-8-L3 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-9-L1 | PRE | Mã hiện có: SyncPreferences, SyncWorker.java dòng 98, LogoutRepositoryImpl.java | không |
| DP-9-L2 | OWN | SyncPreferences mới (OWN DP-9-L1); mã hiện có SyncScheduler.requestSync, SyncRepositoryImpl | không |
| DP-9-L3 | OWN | Số liệu DP_02 mục 6.4 (1794121500000 ms = 14:05 08/11/2026 giờ Việt Nam) | không |
| DP-9-L4 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-10-L1 | OWN | SyncRepository mới (OWN DP-9-L2), SyncStatus (mã hiện có) | không |
| DP-10-L2 | OWN | LastSyncFormatter (OWN DP-9-L3), SyncRepository (OWN DP-9-L2) | không |
| DP-11-L1 | OWN | SyncRepository.requestSync (mã hiện có), ReceiptImageStore (OWN DP-2-L2), PlixApplication hiện có | không |
| DP-11-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-12-L1 | OWN | SyncRefreshViewModel (OWN DP-10-L1), SwipeRefreshLayout (OWN DP-1-L3) | không |
| DP-13-L1 | OWN | Các tác vụ TN-5 từ DP-9 đến DP-12 (OWN) | không |
| DP-13-L2 | INT | Form đọc prefill từ Vương (DP-7-V2, hoàn tất 6 ngày trước) và màn Quét của Long (OWN DP-7-L1) | DP-7-V2 (cách 6 ngày) |
| DP-13-L3 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-14-L1 | OWN | UserSessionCleaner (OWN DP-1-L1) | không |
| DP-14-L2 | OWN | Số liệu tính tay DP_02 mục 3.4 | không |
| DP-15-L1 | OWN | Mã hiện có: RecurringTransactionWorker (quy tắc MONTHLY:<ngày>, kẹp ngày) chỉ để đối chiếu; TransactionEntity | không |
| DP-15-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-16-L1 | OWN | Mã hiện có: GoalStatusUseCase, GoalEntity (domain/usecase/goal, data/local/entity) | không |
| DP-16-L2 | OWN | Mã hiện có: NotificationHelper (kênh budget_warning, permissionRequestNeeded, KEY_PERMISSION_ASKED), MainActivity xử lý yêu cầu quyền | không |
| DP-17-L1 | OWN | ComputeNextTriggerUseCase, ReminderPreferences (OWN), NotificationHelper (OWN DP-16-L2), mẫu HiltWorker: data/sync/RecurringTransactionWorker.java | không |
| DP-18-L1 | OWN | Use case TN-3 (OWN DP-15-L1, DP-16-L1), ReminderScheduler (OWN DP-17-L1), TransactionDao.getActiveRecurringTemplates (mã hiện có) | không |
| DP-18-L2 | OWN | ReminderPreferences, ReminderScheduler (OWN) | không |
| DP-19-L1 | INT | ReminderSettingsViewModel (OWN DP-18-L2), fragment_settings.xml (Vương sửa hàng Đổi mật khẩu ở DP-16-V1, hoàn tất 3 ngày trước) | DP-16-V1 (cách 3 ngày) |
| DP-20-L1 | OWN | Toàn bộ TN-3 (OWN DP-14 đến DP-19) | không |
| DP-20-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-21-L1 | OWN | Bản app đã tích hợp (OWN DP-13-L2), ảnh và CSV giá trị đúng (OWN DP-2-L1) | không |
| DP-21-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-22-L1 | INT | ket_qua_do_vuong.csv do Vương nộp ở DP-20-V2 (gửi qua kênh nhóm, 2 ngày trước) và CSV của Long (OWN DP-21-L1) | DP-20-V2 (cách 2 ngày) |
| DP-22-L2 | OWN | Các tác vụ TN-2/3/5 (OWN) | không |
| DP-23-L1 | OWN | Bản debug đã ổn định (OWN) | không |
| DP-23-L2 | CON | Danh sách thay đổi ở DP_01 mục 10 và bảng định danh DP_01 mục 3 (hợp đồng, không cần chờ ai) | không |
| DP-24-L1 | CON | DP_02 mục 2.9, 2.10, 3.8, 3.9, 6.8, 6.9 (hợp đồng thiết kế) và mẫu hiện có trong 2 tệp tài liệu | không |
| DP-24-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-25-L1 | CON | DP_01 mục 3 (tên lớp) | không |
| DP-25-L2 | INT | Kết quả TN2-M05, TN2-M06 (OWN DP-13-L2) và tài liệu sau DP-23-V1 | DP-23-V1 (cách 2 ngày) |
| DP-25-L3 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-26-L1 | INT | develop sau DP-24-V1 (Vương, 2 ngày trước) | DP-24-V1 (cách 2 ngày) |
| DP-26-L2 | OWN | Kết quả chạy ở DP-26-L1 (OWN) | không |
| DP-27-L1 | INT | develop sau DP-24-V1 (Vương, 3 ngày trước) | DP-24-V1 (cách 3 ngày) |
| DP-27-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-28-L1 | INT | KICH_BAN_DEMO.md sau DP-25-V2 và bản build develop hết DP-26 | DP-25-V2 (cách 3 ngày) |
| DP-28-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-29-L1 | OWN | Danh sách lỗi diễn tập (OWN DP-28-L1) | không |
| DP-29-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-30-L1 | OWN | Nhánh của Long đã rebase lên develop tính đến hết DP-28 (cách 2 ngày) và mọi tác vụ OWN của Long | không |
| DP-30-L2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-1-V1 | ADM | Tài khoản Supabase của nhóm và tài liệu chính thức đã tra ở DP_02 mục 0 (không phụ thuộc người khác) | không |
| DP-2-V1 | OWN | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN DP-1-V1) và mã hiện có AuthApiService | không |
| DP-2-V2 | OWN | Bảng mã lỗi trong docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN DP-1-V1) | không |
| DP-2-V3 | OWN | Mã hiện có FormValidator (các hàm validate trả Result<Void>, J/domain/validation/FormValidator.java) và kết luận CXM-05 ở docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN) | không |
| DP-3-V1 | OWN | AuthApiService, DTO và ErrorMapper mới (OWN DP-2); mã hiện có AuthManager (SimpleCallback, saveSession) | không |
| DP-3-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-4-V1 | OWN | AuthManager mới (OWN DP-3-V1) và FormValidator mới (OWN DP-2-V3) | không |
| DP-4-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-5-V1 | OWN | Quy tắc đã chốt ở DP_02 mục 7.3 và mã hiện có TransactionEntity (data/local/entity) | không |
| DP-6-V1 | OWN | Phần 1 (OWN DP-5-V1) và số liệu BD1 đến BD20 ở DP_02 mục 7.4 | không |
| DP-6-V2 | OWN | DetectRecurringCandidatesUseCase (OWN DP-5-V1, DP-6-V1) và số liệu DP_02 mục 7.4 | không |
| DP-7-V1 | OWN | Thuật toán (OWN) và số liệu DP_02 mục 7.4 | không |
| DP-7-V2 | CON | TransactionPrefillArgs và nav_graph (Long hoàn tất ở DP-1-L2, cách 6 ngày); mã hiện có AddEditTransactionViewModel | DP-1-L2 (cách 6 ngày) |
| DP-8-V1 | CON | Chữ ký clearForUser(@Nullable String userId) theo hợp đồng C1 ở DP_02 mục 4.2 (Vương chỉ dùng chữ ký đã chốt trong tài liệu, không dùng mã của Long cho tới DP-22-V1) | không |
| DP-8-V2 | ADM | Hoá đơn giấy thật của Vương (không phụ thuộc mã hay người khác) | không |
| DP-9-V1 | OWN | Quy tắc DP_02 mục 7.6 và hằng FormValidator (domain/validation/FormValidator.java) | không |
| DP-9-V2 | OWN | Thuật toán và lớp lưu (OWN DP-5 đến DP-8); khoá Bundle theo hợp đồng DP_02 phần B (Long hoàn tất DP-1-L2) | không |
| DP-10-V1 | OWN | AuthManager (OWN DP-3-V1), FormValidator (OWN DP-2-V3), FakeAuthManagerForRecovery (OWN DP-4-V1) | không |
| DP-10-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-11-V1 | OWN | Mã hiện có AggregateAnalyticsUseCase (domain/usecase/analytics) và số liệu tính tay DP_02 mục 5.5 (bộ T4-1) | không |
| DP-12-V1 | OWN | Mã hiện có CalculateBudgetProgressUseCase (cách tính spent theo kỳ) và số liệu DP_02 mục 5.5 (ví dụ dự báo) | không |
| DP-12-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-13-V1 | OWN | TransactionEntity (mã hiện có) và số liệu DP_02 mục 5.5 (ví dụ gợi ý) | không |
| DP-13-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-14-V1 | OWN | ForgotPasswordViewModel (OWN DP-4-V1), mẫu giao diện: fragment_login.xml và LoginFragment hiện có | không |
| DP-15-V1 | INT | Fragment quên mật khẩu (OWN DP-14-V1); nav_graph sau thay đổi của Long ở DP-7-L1 (cách 8 ngày) | DP-7-L1 (cách 8 ngày) |
| DP-15-V2 | OWN | ChangePasswordViewModel (OWN DP-10-V1) | không |
| DP-16-V1 | OWN | changePasswordFragment trong nav_graph (OWN DP-15-V1) | không |
| DP-16-V2 | OWN | Toàn bộ TN-1 (OWN DP-2 đến DP-15) | không |
| DP-16-V3 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-17-V1 | OWN | CompareMonthlyExpenseUseCase (OWN DP-11-V1); mã hiện có AnalyticsFragment và fragment_analytics.xml | không |
| DP-18-V1 | INT | ProjectBudgetExhaustionUseCase (OWN DP-12-V1); fragment_budget_list.xml và BudgetListFragment sau SwipeRefresh của Long (DP-12-L1, cách 6 ngày) | DP-12-L1 (cách 6 ngày) |
| DP-19-V1 | OWN | SuggestBudgetLimitUseCase (OWN DP-13-V1); mã hiện có AddEditBudgetFragment và id editLimitAmount, toggleScope, chipGroupCategory | không |
| DP-20-V1 | OWN | Toàn bộ TN-4 (OWN DP-11 đến DP-19) | không |
| DP-20-V2 | INT | Bản build có Quét hoá đơn do Long hoàn tất ở DP-8-L1 và DP-13-L2 (cách 7 ngày) và ảnh của Vương (OWN DP-8-V2) | DP-13-L2 (cách 7 ngày) |
| DP-21-V1 | INT | RecurringSuggestionViewModel (OWN DP-9-V2); fragment_home.xml và HomeFragment sau thay đổi của Long (DP-12-L1, cách 9 ngày); form nhận prefill (OWN DP-7-V2) | DP-12-L1 (cách 9 ngày) |
| DP-22-V1 | INT | UserSessionCleaner, UserSessionCleaners, SessionCleanerModule của Long (DP-1-L1, cách 21 ngày) và RecurringSuggestionPreferences (OWN DP-8-V1) | DP-1-L1 (cách 21 ngày) |
| DP-22-V2 | OWN | Toàn bộ TN-6 (OWN DP-5 đến DP-21) | không |
| DP-22-V3 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-23-V1 | CON | docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md (OWN) và DP_01 mục 10 | không |
| DP-23-V2 | OWN | Kết quả ca thủ công của chính mình (OWN) | không |
| DP-24-V1 | OWN | Nhánh của chính mình (OWN) | không |
| DP-24-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-25-V1 | INT | proguard-rules.pro sau DP-23-L1 (cách 2 ngày) và mã của mình | DP-23-L1 (cách 2 ngày) |
| DP-25-V2 | CON | DP_01 mục 3 (tên màn) và kịch bản hiện có docs/KICH_BAN_DEMO.md | không |
| DP-25-V3 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-26-V1 | INT | Tài liệu sau thay đổi của Long ở DP-24-L1 (cách 2 ngày) và DP_02 | DP-24-L1 (cách 2 ngày) |
| DP-26-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-27-V1 | OWN | APK release dựng từ nhánh của chính mình (OWN DP-25-V1) | không |
| DP-27-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-28-V1 | INT | KICH_BAN_DEMO.md sau DP-25-V2 (phần của Vương; phần của Long được thêm ở DP-28-L1 cùng ngày nên không dùng) và bản build develop hết DP-26 (gồm kết quả chạy lại test DP-26-L1 của Long, cách 2 ngày) | DP-26-L1 (cách 2 ngày) |
| DP-28-V2 | INT | Mục tồn đọng của BAO_CAO_KIEM_THU do Long ghi ở DP-26-L1 (cách 2 ngày) và phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | DP-26-L1 (cách 2 ngày) |
| DP-29-V1 | INT | Danh sách lỗi diễn tập (OWN DP-28-V1) và mục tồn đọng do Long ghi ở DP-27-L1 | DP-27-L1 (cách 2 ngày) |
| DP-29-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |
| DP-30-V1 | OWN | Nhánh của Vương đã rebase lên develop tính đến hết DP-28 (cách 2 ngày) và mọi tác vụ OWN của Vương | không |
| DP-30-V2 | OWN | Phần chưa xong của các tác vụ nêu trong tiêu đề (OWN) | không |

### 6.2. Phụ thuộc chéo giữa hai người

Mọi phụ thuộc chéo đều đến từ hợp đồng chốt ở DP-1 hoặc từ sản phẩm của ngày cách ít nhất 2 ngày; bên dùng luôn có việc thay thế nếu bên cung cấp trễ.

| Công việc dùng | Ngày dùng | Công việc cung cấp | Ngày cung cấp | Khoảng cách | Từ 2 ngày trở lên | Việc thay thế nếu bên cung cấp trễ |
|---|---|---|---|---|---|---|
| DP-13-L2 | DP-13 (23/11/2026) | DP-7-V2 | DP-7 (17/11/2026) | 6 ngày | Đạt | Nếu lỗi nằm ở phía form: ghi cho Vương, Long chỉ chạy lại ca sau khi Vương sửa; việc thay thế trong lúc chờ là DP-14-L1 |
| DP-19-L1 | DP-19 (29/11/2026) | DP-16-V1 | DP-16 (26/11/2026) | 3 ngày | Đạt | Nếu trễ: bỏ TimePickerDialog tuỳ biến kiểu, dùng kiểu mặc định của hệ thống (đổi kiểu sau ở DP-20-L2) |
| DP-22-L1 | DP-22 (02/12/2026) | DP-20-V2 | DP-20 (30/11/2026) | 2 ngày | Đạt | Nếu thiếu CSV của Vương: tổng hợp phần của Long trước và ghi rõ số hoá đơn còn thiếu; phần còn lại bổ sung ở DP-24-L2 |
| DP-25-L2 | DP-25 (05/12/2026) | DP-23-V1 | DP-23 (03/12/2026) | 2 ngày | Đạt | Không cắt. Nếu phần của Vương (DP-23-V1) chưa hợp nhất vào develop: Long viết mục TN-2, TN-3 trước trên nhánh dp/long (mục riêng trong cùng tệp) rồi hợp nhất sau khi develop có phần của Vương; phần trễ nhận vào khối dự phòng DP-25-L3 |
| DP-26-L1 | DP-26 (06/12/2026) | DP-24-V1 | DP-24 (04/12/2026) | 2 ngày | Đạt | Nếu có lỗi mới: ghi vào BAO_CAO_KIEM_THU mục tồn đọng, chủ tính năng sửa ở DP-28 (Vương: khối dự phòng DP-28-V2), Long chạy lại phần liên quan ở DP-30-L1. Nếu phần của Vương (DP-24-V1) chưa hợp nhất: chạy toàn bộ test trên develop hiện tại, ghi các test của Vương chưa có kết quả vào mục tồn đọng và chạy lại ở khối dự phòng DP-27-L2 |
| DP-27-L1 | DP-27 (07/12/2026) | DP-24-V1 | DP-24 (04/12/2026) | 3 ngày | Đạt | Lỗi release do mã của Vương: ghi vào mục tồn đọng, Vương sửa ở DP-29-V1 (cách 2 ngày). Nếu phần của Vương (DP-24-V1) chưa hợp nhất: build release từ develop hiện tại, chạy TNX-R05 và các ca của TN-2, TN-3, TN-5 trước; phần của Vương chạy lại ở khối dự phòng DP-27-L2 |
| DP-28-L1 | DP-28 (08/12/2026) | DP-25-V2 | DP-25 (05/12/2026) | 3 ngày | Đạt | Nếu lỗi chặn: ghi vào danh sách cho DP-29. Nếu phần KICH_BAN_DEMO của Vương (DP-25-V2) chưa hợp nhất: Long viết và diễn tập phần TN-2, TN-3, TN-5 trước trên nhánh dp/long rồi hợp nhất sau khi develop có phần của Vương; phần trễ nhận vào khối dự phòng DP-28-L2 |
| DP-7-V2 | DP-7 (17/11/2026) | DP-1-L2 | DP-1 (11/11/2026) | 6 ngày | Đạt | Không cắt (Long cần ở DP-13-L2). Nếu trễ: giữ TNX-U04, TNX-U05, TNX-U06 và hoàn tất 2 test còn lại ở DP-8-V1 |
| DP-15-V1 | DP-15 (25/11/2026) | DP-7-L1 | DP-7 (17/11/2026) | 8 ngày | Đạt | Không cắt. Nếu nav_graph.xml của Long (DP-7-L1) chưa có trong develop: làm trước DP-15-V2; thêm hai đích và các action vào nav_graph.xml trên nhánh dp/vuong rồi hợp nhất khi develop có phần của Long; phần trễ nhận vào khối dự phòng DP-16-V3 |
| DP-18-V1 | DP-18 (28/11/2026) | DP-12-L1 | DP-12 (22/11/2026) | 6 ngày | Đạt | Nếu trễ: hoàn tất ở DP-20-V1 |
| DP-20-V2 | DP-20 (30/11/2026) | DP-13-L2 | DP-13 (23/11/2026) | 7 ngày | Đạt | Không cắt (CXM-07 cần số liệu thật). Nếu bản build của Long chưa quét hoá đơn chạy được: làm trước DP-23-V1 trong giờ này (không cần mã của Long); đo 8 hoá đơn ngay khi có bản build, ở khối dự phòng DP-22-V3; hoá đơn chưa đo ghi vào BAO_CAO_KIEM_THU và CXM-07 còn mở (DP-22-L1 xử lý thiếu CSV như đã nêu) |
| DP-21-V1 | DP-21 (01/12/2026) | DP-12-L1 | DP-12 (22/11/2026) | 9 ngày | Đạt | Không cắt FIN-19. Nếu trễ: giữ thẻ và nút Tạo, dời nút Bỏ qua sang DP-22-V3 |
| DP-22-V1 | DP-22 (02/12/2026) | DP-1-L1 | DP-1 (11/11/2026) | 21 ngày | Đạt | Không cắt. Nếu develop chưa có UserSessionCleaner của Long (DP-1-L1): ghi lỗi hợp đồng C1 cho Long, làm trước DP-22-V2; hoàn tất DP-22-V1 ở khối dự phòng DP-22-V3 sau khi Long hợp nhất, nếu vẫn chưa thì ở khối dự phòng kế tiếp của chính mình (DP-24-V2) |
| DP-25-V1 | DP-25 (05/12/2026) | DP-23-L1 | DP-23 (03/12/2026) | 2 ngày | Đạt | Ba DTO mới đều nằm trong `data/remote/dto` và đã được rule hiện có `-keep class com.longvuong.plix.data.remote.dto.** { *; }` trong proguard-rules.pro bao phủ, nên Vương không sửa tệp này; nếu bản release vẫn lỗi JSON của Supabase: ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, Long (chủ tệp) xử lý ở khối dự phòng DP-27-L2 |
| DP-26-V1 | DP-26 (06/12/2026) | DP-24-L1 | DP-24 (04/12/2026) | 2 ngày | Đạt | Nếu trễ: làm USE_CASE trước, SEQUENCE ở DP-26-V2 |
| DP-28-V1 | DP-28 (08/12/2026) | DP-26-L1 | DP-26 (06/12/2026) | 2 ngày | Đạt | Không cắt. Nếu develop chưa có đủ phần của Long hết DP-26: diễn tập trước kịch bản TN-1, TN-4, TN-6 và ghi các kịch bản chưa chạy; phần còn lại diễn tập ở khối dự phòng DP-28-V2 |
| DP-28-V2 | DP-28 (08/12/2026) | DP-26-L1 | DP-26 (06/12/2026) | 2 ngày | Đạt | Nếu Long chưa ghi mục tồn đọng ở DP-26-L1: hoàn tất phần trễ của DP-28-V1 (đã nêu ở Việc làm) và nhận lỗi ở DP-29-V1. Nếu khối dự phòng đã dùng hết mà phần trễ vẫn còn: ghi vào ghi chú cuối ngày và chuyển phần còn lại sang khối dự phòng kế tiếp của chính mình; không dời ngày tích hợp |
| DP-29-V1 | DP-29 (09/12/2026) | DP-27-L1 | DP-27 (07/12/2026) | 2 ngày | Đạt | Lỗi không chặn ghi vào mục tồn đọng của BAO_CAO_KIEM_THU, không sửa. Nếu mục tồn đọng do Long ghi ở DP-27-L1 chưa có: sửa trước lỗi từ buổi diễn tập DP-28-V1; lỗi release của Long (nếu có) sửa ở khối dự phòng DP-29-V2 |

### 6.3. Tệp chung sửa trong cùng một ngày

Số tệp mà cả hai người cùng nhắc tới trong cùng một ngày: 0.

Các tệp mà cả hai người sửa ở những ngày khác nhau (bảng sở hữu ở DP_02 mục 4.1):

| Tệp | Ngày của Long | Ngày của Vương |
|---|---|---|
| `J/presentation/budget/BudgetListFragment.java` | 12 | 18 |
| `J/presentation/settings/SettingsFragment.java` | 19 | 16 |
| `J/presentation/transaction/HomeFragment.java` | 8, 12 | 21 |
| `R/layout/fragment_home.xml` | 12 | 21 |
| `R/layout/fragment_settings.xml` | 19 | 16 |
| `R/navigation/nav_graph.xml` | 1, 7 | 15 |
| `docs/HUONG_DAN_TRIEN_KHAI.md` | 25 | 23 |
| `docs/KICH_BAN_DEMO.md` | 28 | 25 |
| `docs/SECURITY_REVIEW.md` | 25 | 23 |
| `docs/SEQUENCE_DIAGRAMS.md` | 24 | 26 |
| `docs/USE_CASE_DIAGRAM.md` | 24 | 26 |

## 7. Cổng kiểm tra theo tuần

Cổng được kiểm vào cuối ngày cuối của tuần. Mỗi người kiểm phần của mình trên nhánh của mình bằng đúng các lệnh dưới đây; việc này nằm trong giờ của công việc cuối tuần của người đó, không thêm việc. Cổng không đạt: dùng khối dự phòng của tuần đó; nếu vẫn chưa đạt thì ghi 'Cổng không đạt' kèm nguyên nhân vào cuối ngày và dùng thứ tự cắt ở mục 5; không dời ngày tích hợp đã định. Cột 'Test đến hạn trong tuần' đếm số lượt test ghi ở trường 'Test' của các công việc của người đó trong tuần; một test được chạy ở hai công việc trong cùng tuần thì tính hai lượt (ví dụ TNX-R04 của Long ở DP-23-L1 và DP-27-L1).

Lệnh kiểm chung (trong thư mục `android`): `gradlew.bat assembleDebug` phải thành công; `gradlew.bat testDebugUnitTest` phải đạt toàn bộ test hiện có cùng các test mới đã đến hạn trong bảng dưới; ứng dụng mở được trên emulator.

| Tuần (ngày kiểm) | Người | Test đến hạn trong tuần | Đầu ra phải có (theo từng công việc) |
|---|---|---|---|
| Tuần 1 (DP-7 (17/11/2026)) | Long | 27 unit, 3 instrumented, 0 thủ công hoặc đo lường | DP-1-L1: Hợp đồng C1 có trong nhánh develop; bộ dọn trống không đổi hành vi đăng xuất; DP-1-L2: Hợp đồng C2 có trong develop; mở form từ mọi nơi hiện có không đổi hành vi; DP-1-L3: docs/TN2_TN5_KET_QUA_XAC_MINH.md có mục CXM-10; build debug thành công với 3 thư viện mới; DP-2-L1: 10 ảnh và CSV giá trị đúng trên máy của Long; DP-2-L2: ReceiptImageStore dùng được; Manifest có meta-data ML Kit; DP-3-L1: ReceiptTextParser biên dịch, dùng được từ test; DP-4-L1: 19 test đạt; DP-5-L1: ReceiptRepository inject được; có thể gọi recognize trên ảnh thử; DP-6-L1: ViewModel và 5 test đạt; DP-7-L1: Màn Quét hoá đơn chạy được; điều hướng tới form kèm đối số (form chưa đọc đối số cho tới khi Vương xong DP-7-V2, không ảnh hưởng chạy app) |
| Tuần 1 (DP-7 (17/11/2026)) | Vương | 38 unit, 0 instrumented, 0 thủ công hoặc đo lường | DP-1-V1: docs/TN1_KET_QUA_XAC_MINH_SUPABASE.md với 6 mục CXM; bảng mã lỗi cần ánh xạ cho DP-2-V2; DP-2-V1: 3 DTO và 3 phương thức Retrofit biên dịch được; DP-2-V2: ErrorMapper có thêm 2 ánh xạ; 2 test đạt; DP-2-V3: 3 hàm mới và 5 test đạt; DP-3-V1: 4 phương thức mới; đăng nhập/đăng ký không đổi; DP-4-V1: ViewModel và 5 test đạt; DP-5-V1: Lớp biên dịch được với phần 1 hoàn tất; DP-6-V1: Thuật toán hoàn chỉnh; DP-6-V2: 12 test đạt; DP-7-V1: 9 test đạt; DP-7-V2: Form nhận prefill; 5 test đạt |
| Tuần 2 (DP-14 (24/11/2026)) | Long | 13 unit, 2 instrumented, 13 thủ công hoặc đo lường | DP-8-L1: FAB có mục thứ ba mở màn Quét hoá đơn ở 2 màn; DP-8-L2: Mục CXM-08, CXM-09 có kết quả quan sát; danh sách lỗi (nếu có); DP-9-L1: SyncPreferences có 3 hàm mới; SyncWorker ghi mốc thành công; DP-9-L2: Ba hàm mới có thể gọi từ ViewModel; DP-9-L3: 2 test đạt; DP-10-L1: ViewModel và 5 test đạt; DP-10-L2: Hộp thoại có dòng mới ở 3 trạng thái; DP-11-L1: Foreground sync hoạt động; ảnh tạm sót bị dọn khi mở app; DP-12-L1: 4 màn có kéo để làm mới; DP-13-L1: 5 ca thủ công có kết quả; DP-13-L2: 5 ca thủ công có kết quả; DP-14-L1: ReminderPreferences dùng được; bộ dọn đã đăng ký; DP-14-L2: 4 test đạt |
| Tuần 2 (DP-14 (24/11/2026)) | Vương | 24 unit, 1 instrumented, 0 thủ công hoặc đo lường | DP-8-V1: Lớp lưu danh sách bỏ qua dùng được; DP-8-V2: 8 ảnh và CSV giá trị đúng; DP-9-V1: Lớp và 5 test đạt; DP-9-V2: ViewModel và 3 test đạt; DP-10-V1: ViewModel và 3 test đạt; DP-11-V1: Use case và 4 test đạt; DP-12-V1: Use case và 5 test đạt; DP-13-V1: Use case và 4 test đạt; DP-14-V1: Màn Quên mật khẩu hoạt động khi gắn vào nav (nav ở tác vụ kế) |
| Tuần 3 (DP-21 (01/12/2026)) | Long | 9 unit, 0 instrumented, 9 thủ công hoặc đo lường | DP-15-L1: 4 test đạt; DP-16-L1: 2 test đạt; DP-16-L2: Hàm phát nhắc nhở và kênh mới; DP-17-L1: Nhắc hằng ngày xếp lịch và phát được; DP-18-L1: Nhắc định kỳ và mục tiêu xếp lịch và phát được; DP-18-L2: ViewModel và 3 test đạt; DP-19-L1: Nhóm Nhắc nhở hoạt động; DP-20-L1: 8 ca thủ công có kết quả; CXM-11 có quan sát; DP-21-L1: CSV kết quả đo của Long |
| Tuần 3 (DP-21 (01/12/2026)) | Vương | 3 unit, 0 instrumented, 13 thủ công hoặc đo lường | DP-15-V1: Có thể mở Quên mật khẩu từ Đăng nhập; DP-15-V2: Màn Đổi mật khẩu hoạt động khi gắn vào nav; DP-16-V1: Hàng Đổi mật khẩu mở màn mới; DP-16-V2: 8 ca có kết quả; DP-17-V1: Thẻ so sánh hiển thị trong Phân tích; DP-18-V1: Dòng dự báo trong danh sách ngân sách; DP-19-V1: Chip gợi ý hạn mức hoạt động; DP-20-V1: 4 ca có kết quả; DP-20-V2: ket_qua_do_vuong.csv; DP-21-V1: Thẻ gợi ý hoạt động trên Home |
| Tuần 4 (DP-28 (08/12/2026)) | Long | 1 unit, 1 instrumented, 6 thủ công hoặc đo lường | DP-22-L1: docs/TN2_KET_QUA_DO_OCR.md; DP-22-L2: Không còn lỗi chặn ở TN-2, TN-3, TN-5; DP-23-L1: APK release chạy được 3 tính năng; DP-23-L2: 2 tệp tài liệu cập nhật; DP-24-L1: 2 tệp có thêm luồng và use case; DP-25-L1: Sơ đồ kiến trúc cập nhật; DP-25-L2: 3 tệp tài liệu cập nhật; DP-26-L1: Số liệu chạy thật của 3 bộ test; DP-26-L2: 2 tệp báo cáo cập nhật; DP-27-L1: APK release chạy đủ 6 tính năng; DP-28-L1: Kịch bản demo cập nhật, danh sách lỗi diễn tập |
| Tuần 4 (DP-28 (08/12/2026)) | Vương | 1 unit, 1 instrumented, 13 thủ công hoặc đo lường | DP-22-V1: Bộ dọn đã đăng ký; DP-22-V2: 5 ca có kết quả; DP-23-V1: 2 tệp tài liệu cập nhật; DP-23-V2: Không còn lỗi chặn TN-1, TN-4, TN-6; DP-24-V1: Toàn bộ unit test đạt trên nhánh của Vương; DP-25-V1: Bản release chạy được 3 tính năng; DP-25-V2: Kịch bản demo có phần của Vương; DP-26-V1: 2 tệp có thêm luồng và use case; DP-27-V1: 6 ca thủ công đạt trên bản release; DP-28-V1: Danh sách lỗi và thời lượng diễn tập |
| Tuần 5 (hai ngày cuối) (DP-30 (10/12/2026)) | Long | 0 unit, 0 instrumented, 0 thủ công hoặc đo lường | DP-29-L1: Không còn lỗi chặn trong danh sách; DP-30-L1: Nhánh long đã merge vào develop và có tag freeze-long |
| Tuần 5 (hai ngày cuối) (DP-30 (10/12/2026)) | Vương | 0 unit, 0 instrumented, 0 thủ công hoặc đo lường | DP-29-V1: Không còn lỗi chặn trong danh sách; DP-30-V1: Nhánh vuong đã merge vào develop và có tag freeze-vuong |

Cổng bổ sung ở các mốc quy trình: (1) cuối DP-1: hợp đồng C1 và C2 đã vào `develop` và các bản xác minh CXM-01 đến CXM-06, CXM-10 đã ghi kết quả; (2) cuối DP-26: chạy lại toàn bộ test (TNX-R01, TNX-R02, TNX-R03) và ghi kết quả thật; (3) cuối DP-27: build release R8 đã cài và chạy được 6 tính năng (TNX-R04, TNX-R05); (4) cuối DP-28: diễn tập demo trọn vẹn (TNX-R06); (5) cuối DP-30: tag đóng băng của hai người đã tạo.


## 8. Lịch cập nhật tài liệu hiện có

Danh sách lấy từ DP_01 mục 10, xếp theo ngày; chỉ các tệp thực sự bị ảnh hưởng. Mỗi dòng đã nằm trong một công việc ở mục 3.

| Tệp | Mục | Thay đổi cụ thể | Người | Công việc | Ngày |
|---|---|---|---|---|---|
| docs/MA_TRAN_TRUY_VET.md | Bảng truy vết (dòng AUTH-14, AI-08, AI-09) và mục Tổng hợp | AUTH-14 và AI-08 đổi từ 'Không làm (Could Have)' sang 'Đã làm' kèm tên lớp và test; thêm các dòng AUTH-15, AUTH-16, AI-13, AI-14, SEC-10, FIN-10..FIN-20, SYNC-10..SYNC-12, NF-11, NF-12; cập nhật số tổng; dòng AI-09 thêm ghi chú về ML Kit (M1) | Long | DP-23-L2 | 03/12/2026 |
| README.md | Mục 'Chức năng', 'Tính năng AI', 'Tài liệu', 'Giới hạn đã biết của hệ thống' | Mục Chức năng: sửa dòng 'Tài khoản' thành có quên và đổi mật khẩu, thêm các dòng Quét hoá đơn (OCR trên thiết bị), Nhắc nhở, So sánh chi tiêu và gợi ý ngân sách, Kéo để làm mới, Gợi ý giao dịch định kỳ; mục Tính năng AI: ghi OCR chạy trên thiết bị, không phải mô hình của backend; mục Tài liệu: thêm dòng cho DP_01..DP_04 và 3 tài liệu kết quả, đổi '(75 mã)' ở dòng MA_TRAN_TRUY_VET thành số mã mới; mục Giới hạn đã biết: thêm giới hạn 13 (OCR cần Google Play services và có thể sai với hoá đơn mờ), 14 (nhắc nhở có thể trễ vài phút), 15 (quên mật khẩu bị giới hạn số email của Supabase), nối tiếp 12 giới hạn hiện có; số test ở DP-30-L1 | Long | DP-23-L2, DP-30-L1 | 03/12/2026; 10/12/2026 |
| docs/SECURITY_REVIEW.md | Mục 1 (Tổng hợp theo yêu cầu bảo mật), mục 5 (Bảo vệ khác), mục 7 (Known Limitations) | Thêm SEC-10 (ảnh hoá đơn); ghi cách kiểm chứng luồng quên/đổi mật khẩu không log bí mật (TN1-M08); ghi nhận dữ liệu TN-4 và TN-6 lọc theo user_id; Known Limitations: mã 6 chữ số có hạn mức email của Supabase | Vương, rồi Long | DP-23-V1; DP-25-L2 | 03/12/2026; 05/12/2026 |
| docs/HUONG_DAN_TRIEN_KHAI.md | Mục 2.3 (Cấu hình Auth), mục 4.3 (Cài lên điện thoại), mục 5 (Kiểm tra sau triển khai) | Thêm bước sửa mẫu email 'Reset password' dùng `{{ .Token }}` và lưu ý hạn mức email (Vương); thêm yêu cầu Google Play services và mô hình ML Kit tải lần đầu, quyền thông báo cho nhắc nhở (Long); thêm mục kiểm tra sau triển khai cho quên mật khẩu | Vương, rồi Long | DP-23-V1; DP-25-L2 | 03/12/2026; 05/12/2026 |
| docs/SEQUENCE_DIAGRAMS.md | Thêm mục 5 'Quét hoá đơn', 6 'Nhắc nhở', 7 'Kéo để làm mới' (Long) và mục 8 'Quên mật khẩu', 9 'So sánh chi tiêu', 10 'Gợi ý giao dịch định kỳ' (Vương) | Mermaid sequenceDiagram theo mẫu hiện có (autonumber, dòng 'Nguồn code:'); nội dung lấy từ DP_02 mục 1.9, 2.9, 3.8, 5.8, 6.8, 7.8 | Long, rồi Vương | DP-24-L1; DP-26-V1 | 04/12/2026; 06/12/2026 |
| docs/USE_CASE_DIAGRAM.md | Mục 1 (Tài khoản, cài đặt và đồng bộ), mục 2 (Giao dịch và trợ lý AI), mục 3 (Danh mục, ngân sách, mục tiêu và thống kê) | Thêm use case: Quên mật khẩu, Đổi mật khẩu (mục 1, «extend» Đăng nhập, Quản lý tài khoản); Nhắc nhở, Kéo để làm mới (mục 1); Quét hoá đơn, Gợi ý định kỳ (mục 2, «extend» Thêm giao dịch); So sánh chi tiêu, Dự báo ngân sách, Gợi ý hạn mức (mục 3) | Long, rồi Vương | DP-24-L1; DP-26-V1 | 04/12/2026; 06/12/2026 |
| docs/SO_DO_KIEN_TRUC.md | Sơ đồ và mục Chú giải | Thêm khối ML Kit trên thiết bị, `ReceiptRepository`, workers nhắc nhở, `ForegroundSyncObserver`, `UserSessionCleaner`; ghi chú: ảnh hoá đơn không rời thiết bị | Long | DP-25-L1 | 05/12/2026 |
| docs/KICH_BAN_DEMO.md | Mục 1 (Chuẩn bị), mục 2 (Các bước demo), mục 3 (Khi có sự cố) | Thêm bước demo cho 6 tính năng, dữ liệu chuẩn bị (hoá đơn in sẵn HD1, dữ liệu BD1, dữ liệu T4-1, tài khoản thử) và cách xử lý khi email chậm hoặc ML Kit chưa tải xong | Vương, rồi Long | DP-25-V2; DP-28-L1 | 05/12/2026; 08/12/2026 |
| docs/BAO_CAO_KIEM_THU.md | Mục 2 (Kết quả chạy), mục 3 (Test case theo nhóm), thêm mục mới 'Kiểm thử 6 tính năng bổ sung', mục 11 | Cập nhật bảng Mục 2 (cột 'Số test' của ba hàng Unit test Android, Test instrumented Android, Backend và dòng 'Tổng cộng 817 test tự động') và thêm dòng vào bảng diễn biến theo mốc, theo quy ước DP_03 mục 7; thêm kết quả TN*-M, TN2-Q01, TNX-R01..R06; mục 10 (tồn đọng) | Long | DP-26-L2 | 06/12/2026 |
| docs/PHU_LUC_DANH_SACH_TEST.md | Mục 1 (Unit test Android), mục 2 (instrumented) | Thêm các tệp test mới và hàm @Test mới theo định dạng hiện có (liệt kê tên hàm); cập nhật số đếm trong tiêu đề từng tệp | Long | DP-26-L2 | 06/12/2026 |

Thứ tự hợp nhất để tránh sửa trùng: tài liệu dùng chung do hai người cùng bổ sung (`docs/SEQUENCE_DIAGRAMS.md`, `docs/USE_CASE_DIAGRAM.md`, `docs/KICH_BAN_DEMO.md`, `docs/SECURITY_REVIEW.md`, `docs/HUONG_DAN_TRIEN_KHAI.md`) được sửa theo thứ tự ghi ở cột 'Ngày'; người sửa sau kéo `develop` về, chỉ thêm đoạn của mình và không định dạng lại đoạn của người trước.
