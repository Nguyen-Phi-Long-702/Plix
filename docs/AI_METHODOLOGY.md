# AI Methodology — phương pháp AI và đánh giá độ chính xác

> Hoàn thiện Ngày 55 (từ bản nháp Ngày 25, cập nhật Ngày 27 và Ngày 46). Chỉ mô tả những gì đã có trong code hoặc đã đo thật; phần nào chưa làm thì ghi rõ là chưa triển khai.
## 1. Hai loại kỹ thuật AI trong dự án

| Tiêu chí | Machine Learning cổ điển (TF-IDF + Naive Bayes) | Mô hình ngôn ngữ lớn — LLM (Gemini) |
|---|---|---|
| Dùng để làm gì | Gợi ý danh mục giao dịch từ ghi chú (`POST /api/v1/categorize`, AI-01) và học lại từ các lần người dùng sửa gợi ý (`/correction` + `/retrain`, AI-02) | Chỉ là phương án dự phòng cho nhập nhanh bằng ngôn ngữ tự nhiên (`/parse-nl`, AI-07) khi parser tự viết có confidence thấp. Không tham gia phân loại danh mục |
| Trạng thái | Đã triển khai | Đã triển khai (Could Have). Chỉ được gọi khi parser tự viết không xử lý được cả câu (mọi phần đều có confidence dưới 0,4) và app gửi `allow_gemini = true` (công tắc "Cho phép dùng Gemini dự phòng" trong Cài đặt, mặc định tắt); thiếu trường này được hiểu là `false` |
| Ai viết và huấn luyện | Nhóm tự viết thuật toán (không dùng thư viện ML) và tự huấn luyện trên seed dataset `data/seed_categorization.csv` | Mô hình do Google huấn luyện sẵn, nhóm chỉ gọi qua API (Google AI Studio); nhóm không huấn luyện hay tinh chỉnh |
| Chạy ở đâu | Trên backend FastAPI của nhóm; tham số lưu ở bảng `ai_model_params` | Ở phía Google, được gọi từ backend; API key chỉ nằm ở backend |
| Dữ liệu người dùng | Ghi chú chỉ đi qua backend của nhóm | Chỉ gửi câu text người dùng nhập và tên các danh mục của họ (để Gemini chọn đúng danh mục), không gửi lịch sử giao dịch; free tier có thể dùng dữ liệu prompt để cải thiện sản phẩm nên có toggle tắt |
| Cá nhân hoá | Mỗi người dùng có bộ tham số riêng; dùng model riêng khi `training_sample_count` ≥ 10, trước đó dùng model seed dùng chung (`user_id = '__seed__'`) | Không: mỗi lần gọi chỉ gửi câu người dùng vừa nhập |
| Đầu ra | Danh mục kèm `confidence` (normalized score, xem mục 3) | Văn bản JSON theo schema cố định; `ValidationService` kiểm tra schema và whitelist danh mục, loại item sai |
| Kiểm tra được bên trong | Có: công thức tường minh, tham số lưu trong database | Không: nhóm chỉ thấy đầu vào và đầu ra qua API |
| Giới hạn vận hành | Cần backend đang chạy (Render free tier có cold start) | Có quota; timeout tổng 8 giây (`GEMINI_TIMEOUT_SECONDS`); mọi lỗi không dùng được Gemini (429, quá thời gian chờ, lỗi mạng/máy chủ, thiếu `GEMINI_API_KEY`) đều trả HTTP 503 với `error_code = AI_BUSY` để app báo "AI đang bận, vui lòng nhập tay"; chỉ dùng Gemini Flash hoặc Flash-Lite, không dùng Pro |
## 2. ML cổ điển trong dự án: phân loại danh mục

Code: `backend/app/services/ai/tfidf.py`, `naive_bayes.py`, `categorize_service.py`.

1. Tiền xử lý (`tokenize`): chuyển chữ thường, thay dấu câu bằng khoảng trắng, tách từ theo khoảng trắng.
2. Huấn luyện trên tập (ghi chú, danh mục); `log` bên dưới là logarit tự nhiên (`math.log`):
   - TF-IDF: `TF = số lần từ xuất hiện trong note / tổng số từ của note`; `IDF = log(tổng số note / số note chứa từ đó)`. Khi huấn luyện, IDF được tính và lưu vào cột `idf` của `ai_model_params`.
   - Naive Bayes: `log-prior(category) = log(số note của category / tổng số note)`; `log-likelihood(từ, category) = log((số lần từ xuất hiện trong các note của category + 1) / (tổng số từ của category + kích thước vocabulary))` (Laplace smoothing +1).
3. Dự đoán (`NaiveBayesClassifier.predict`): bỏ các từ không có trong vocabulary; điểm của mỗi category = `log-prior + Σ log-likelihood(từ)` (mỗi lần từ xuất hiện đều được cộng); chọn category có điểm cao nhất.
4. Đổi tên category thành `category_id`: tra bảng `categories` trong danh sách hợp lệ của người dùng (category hệ thống và category riêng); không tìm thấy thì trả `category_id = null`.
5. Chọn model: dùng model riêng của người dùng nếu `training_sample_count` ≥ 10, ngược lại dùng model seed.

Ghi chú kỹ thuật: hiện `/categorize` gọi trực tiếp `NaiveBayesClassifier.predict()` trên số lần xuất hiện của từ; hàm `TfidfVectorizer.transform()` (trọng số TF-IDF) chưa được gọi ở bước dự đoán. TF-IDF hiện chỉ được tính và lưu khi huấn luyện.

## 3. Thuật ngữ `confidence`: normalized score, không phải calibrated probability

- Cách tính: điểm của từng category (`log-prior + Σ log-likelihood`) được đưa qua softmax thành các số trong khoảng 0–1 có tổng bằng 1; `confidence` là số của category được chọn.
- Đây là điểm chuẩn hoá (normalized score) để so sánh tương đối giữa các category, không phải xác suất đã hiệu chỉnh (calibrated probability). Nhóm không có bước hiệu chỉnh nào nên không thể nói "confidence 0,8 nghĩa là đúng khoảng 80%". Naive Bayes còn giả định các từ độc lập với nhau nên điểm số càng không nên đọc như xác suất thật.
- Cách viết trong báo cáo, README và giao diện: dùng "confidence" hoặc "điểm tin cậy tương đối", không viết "xác suất chính xác X%". Giao diện Android hiển thị confidence dạng phần trăm (ví dụ "Ăn uống · 62%") chỉ là cách định dạng số trong khoảng 0–1, không mang nghĩa xác suất đúng 62%.
- Ngưỡng 0,4: dưới ngưỡng này giao diện hiển thị "Độ tin cậy thấp" và không điền danh mục (để người dùng chọn tay). Đây là ngưỡng do nhóm chọn cho giao diện, không suy ra từ việc hiệu chỉnh xác suất.
- Ví dụ minh hoạ (model seed hiện tại): có 10 category, mỗi category có cùng số ví dụ nên prior bằng nhau. Một ghi chú không chứa từ nào có trong vocabulary khiến 10 category bằng điểm nhau, confidence ra đúng 0,1000. Con số này chỉ phản ánh việc chia đều, không phản ánh mức chắc chắn.

## 4. Đánh giá độ chính xác phân loại danh mục

### 4.1 Cách đo

- Chỉ số: accuracy = số ghi chú được dự đoán đúng danh mục / tổng số ghi chú kiểm tra, tính cả tổng thể lẫn theo từng danh mục.
- Tập kiểm tra độc lập: `backend/data/test_categorization_holdout.csv`, gồm 50 ghi chú (5 ghi chú mỗi danh mục, 10 danh mục). Không có ghi chú nào trùng với seed hiện tại (so khớp nguyên ghi chú, bỏ khác biệt chữ hoa, chữ thường và dấu câu).
- Model được đo: model seed dùng chung (`user_id = '__seed__'`), huấn luyện trên `backend/data/seed_categorization.csv`. Seed hiện tại có 600 dòng, mỗi danh mục 60 dòng.
- Cách gọi: gọi thật `POST /api/v1/categorize` cho từng ghi chú (backend chạy local bằng uvicorn, kết nối Postgres Supabase thật), đối chiếu tên danh mục trả về qua `GET /api/v1/categories`. Script: `backend/app/services/ai/evaluate_holdout_accuracy.py`. Kết quả từng dòng: `backend/data/day26_holdout_results.csv`.

### 4.2 Kết quả tổng thể

Model hiện tại (seed 600 dòng, đo Ngày 26): **43/50 = 86,0%**. Mốc nhóm đã xác nhận là từ 80% trở lên: đạt.

### 4.3 Độ chính xác theo từng danh mục

Cùng một tập kiểm tra 50 ghi chú, đo trên hai phiên bản seed:

| Danh mục | Seed 500 dòng (Ngày 25) | Seed 600 dòng (Ngày 26) | Tỷ lệ (seed 600 dòng) |
|---|---|---|---|
| Di chuyển | 4/5 | 4/5 | 80% |
| Ăn uống | 3/5 | 4/5 | 80% |
| Nhu yếu phẩm | 3/5 | 5/5 | 100% |
| Hoá đơn (điện/nước/internet) | 5/5 | 5/5 | 100% |
| Giải trí | 3/5 | 4/5 | 80% |
| Sức khoẻ | 4/5 | 5/5 | 100% |
| Giáo dục | 5/5 | 5/5 | 100% |
| Nhà ở/Thuê nhà | 3/5 | 3/5 | 60% |
| Mua sắm | 3/5 | 3/5 | 60% |
| Lương | 5/5 | 5/5 | 100% |
| **Tổng** | **38/50** | **43/50** | **86,0%** |

### 4.4 Nhận xét

- Theo seed 600 dòng: 5 danh mục đúng 5/5 (Nhu yếu phẩm, Hoá đơn (điện/nước/internet), Sức khoẻ, Giáo dục, Lương); 3 danh mục đúng 4/5 (Di chuyển, Ăn uống, Giải trí); 2 danh mục đúng 3/5 (Nhà ở/Thuê nhà, Mua sắm).
- Hai danh mục thấp nhất là Nhà ở/Thuê nhà và Mua sắm: cùng 3/5 ở cả hai lần đo, và chiếm 4 trong 7 ghi chú dự đoán sai. Cả 2 ghi chú Mua sắm sai đều bị dự đoán thành Nhu yếu phẩm.
- Seed cân bằng (mỗi danh mục 60 dòng) nên chênh lệch giữa các danh mục không đến từ việc có danh mục ít ví dụ hơn danh mục khác. Nhóm chưa điều tra nguyên nhân cụ thể khiến hai danh mục trên thấp hơn.
- So với Ngày 25: 6 ghi chú sai ở Ngày 25 đã được dự đoán đúng, 1 ghi chú mới bị sai (`mua kính râm đi biển`); số ghi chú sai giảm từ 12 xuống 7.
- Mỗi danh mục chỉ có 5 ghi chú, nên 86,0% và tỷ lệ theo từng danh mục chỉ là ước lượng thô để so sánh tương đối, không phải cam kết độ chính xác.

7 ghi chú dự đoán sai (đo Ngày 26, nguồn `backend/data/day26_holdout_results.csv`):

| Ghi chú | Danh mục đúng | Model dự đoán | Confidence |
|---|---|---|---|
| `nạp tiền vào ví grab` | Di chuyển | Hoá đơn (điện/nước/internet) | 0,4087 |
| `mua bánh sinh nhật` | Ăn uống | Nhu yếu phẩm | 0,5589 |
| `đặt phòng karaoke sinh nhật bạn` | Giải trí | Nhà ở/Thuê nhà | 0,7668 |
| `thanh toán tiền nhà tháng 11` | Nhà ở/Thuê nhà | Hoá đơn (điện/nước/internet) | 0,5846 |
| `phí gửi xe máy khu trọ` | Nhà ở/Thuê nhà | Di chuyển | 0,5368 |
| `mua bàn ủi hơi nước` | Mua sắm | Nhu yếu phẩm | 0,8262 |
| `mua kính râm đi biển` | Mua sắm | Nhu yếu phẩm | 0,3066 |

### 4.5 Các lần đo đã thực hiện

Tất cả các lần đo đều gọi thật `POST /api/v1/categorize`; lần đo của Vương gọi API trên Render, lần đo của Long gọi backend chạy local bằng uvicorn với Postgres Supabase thật:

| Lần đo | Seed | Tập kiểm tra (50 ghi chú, 5 ghi chú mỗi danh mục) | Kết quả | Nguồn |
|---|---|---|---|---|
| Ngày 25 | 500 dòng | `backend/data/eval_categorization_test.csv` | 40/50 = 80,0% | `backend/data/eval_categorization_result.md` |
| Ngày 25 | 500 dòng | `backend/data/test_categorization_holdout.csv` | 38/50 = 76,0% | `backend/docs/ngay25-ket-qua-do-chinh-xac.md` |
| Ngày 26 | 600 dòng (60 dòng mỗi danh mục) | `backend/data/test_categorization_holdout.csv` | 43/50 = 86,0% | `backend/docs/ngay26-xu-ly-van-de-phat-sinh.md` |

- Hai tập kiểm tra là hai tập khác nhau nên 80,0% và 76,0% không so sánh trực tiếp với nhau. Mỗi danh mục chỉ có 5 ghi chú nên chỉ cần sai 1 ghi chú là tỷ lệ theo danh mục đổi 20 điểm phần trăm.
- Sau khi seed tăng lên 600 dòng, 3 ghi chú của `eval_categorization_test.csv` (`mua nước lau kính`, `đi công viên nước`, `phí quản lý toà nhà`) trùng với ghi chú trong seed (so khớp nguyên ghi chú, bỏ khác biệt chữ hoa, chữ thường và dấu câu), nên tập này chỉ còn hợp lệ cho lần đo trên seed 500 dòng. Với cùng cách so khớp, `test_categorization_holdout.csv` không có ghi chú nào trùng với seed 600 dòng.
- Chỉ lần đo Ngày 26 được đo trên model hiện tại (seed 600 dòng) với tập kiểm tra không trùng seed, nên là kết quả dùng ở mục 4.2 và 4.3.

### 4.6 Thời gian huấn luyện lại

- Thời gian huấn luyện lại: đo bằng `python -m app.services.ai.benchmark_retrain` với 5000 giao dịch giả lập của 1 người dùng, chạy từ máy cá nhân tới Supabase thật (chưa đo trực tiếp trên Render). `retrain_user_model` mất 1,037 giây; ước tính một lần gọi `/retrain` khoảng 1,470 giây (chưa gồm xác thực JWT). Nguồn: `backend/docs/ngay26-xu-ly-van-de-phat-sinh.md`.

## 5. Huấn luyện lại (`/retrain`) và giới hạn tần suất

Code: `backend/app/routers/retrain.py`, `backend/app/services/ai/retrain_service.py`, `backend/app/core/rate_limit.py`.

- Dữ liệu huấn luyện: các giao dịch chưa xoá của người dùng có danh mục chưa xoá trên Postgres (ghi chú → tên danh mục). Model được huấn luyện lại từ đầu trên tập này rồi ghi đè `ai_model_params` của đúng người dùng đó.
- `training_sample_count` là số dòng `corrections` chưa xoá của người dùng, không phải số giao dịch.
- Giới hạn tần suất: dựa trên `trained_at` của model, mặc định 3600 giây (biến `RETRAIN_COOLDOWN_SECONDS`). Gọi sớm hơn trả 429 kèm số phút còn phải chờ.
- Khoá chống chạy đồng thời: cột `is_training`. Khi đang huấn luyện, request thứ hai trả 409.
- Người dùng chưa có giao dịch nào có danh mục trên máy chủ: trả 400 và không làm thay đổi `trained_at` nên không kích hoạt giới hạn tần suất.
- Mọi lỗi trả body `{error_code, message}`.

## 6. Các tính năng còn lại: thống kê thuần và parser rule-based (AI-04, AI-05, AI-06)

| Tính năng | Loại kỹ thuật | Code |
|---|---|---|
| Gợi ý danh mục, học từ lần sửa (AI-01, AI-02) | Machine learning cổ điển | `tfidf.py`, `naive_bayes.py`, `categorize_service.py` |
| Phát hiện giao dịch bất thường (AI-04) | Thống kê thuần, không phải machine learning | `anomaly_stats.py` |
| Dự báo net thu − chi cuối tháng (AI-05) | Thống kê thuần (làm mượt theo cấp số mũ), không phải machine learning | `forecast.py` |
| Nhập nhanh bằng ngôn ngữ tự nhiên (AI-06) | Rule-based: regex tiền và từ điển từ khoá, không phải machine learning hay LLM | `nl_parser.py` |
| Gemini dự phòng cho nhập nhanh (AI-07) | LLM ngoài (Google) | `gemini_fallback.py` |

**Phát hiện bất thường (`/anomaly`).** So số tiền gửi lên với các giao dịch chưa xoá của cùng người dùng trong cùng danh mục trên máy chủ. Dưới 5 giao dịch: trả `insufficient_data`. Từ 5 đến 9 giao dịch: dùng median và IQR, gắn cờ cao nếu lớn hơn `Q3 + 1,5 × IQR`, gắn cờ thấp nếu nhỏ hơn `Q1 − 1,5 × IQR`. Từ 10 giao dịch trở lên: dùng mean và độ lệch chuẩn tổng thể, gắn cờ cao nếu lớn hơn `mean + 2 × std`, gắn cờ thấp nếu nhỏ hơn `mean − 2 × std`. Q1 và Q3 tính theo phương pháp `inclusive` của `statistics.quantiles`; std là độ lệch chuẩn tổng thể (`statistics.pstdev`). Ở cả hai trường hợp, ngưỡng thấp còn được nâng lên tối thiểu bằng 10% median của danh mục (`lower_bound = max(lower_bound, median × 0,1)`), nên số tiền nhỏ hơn 10% median luôn bị gắn cờ thấp. Giới hạn đã biết: do kiến trúc local-first, chỉ chính xác với dữ liệu danh mục đã đồng bộ lên máy chủ; đây là thống kê đơn giản nên chấp nhận tỷ lệ gắn cờ nhầm nhất định ở dữ liệu ít, nhóm không cam kết độ chính xác cụ thể.

**Dự báo (`/forecast`).** Tính net (thu − chi) theo tuần (Thứ Hai đến Chủ Nhật, giờ Việt Nam, chỉ các tuần đã trọn vẹn), làm mượt theo cấp số mũ với hệ số 0,3: `forecast = 0,3 × net tuần gần nhất + 0,7 × forecast tuần trước`, forecast khởi đầu bằng net của tuần đầu tiên; kết quả là net dự báo mỗi tuần. Chuỗi tuần chạy liên tục từ tuần có giao dịch đầu tiên, tuần không có giao dịch tính net = 0. Net dự kiến của tháng = net thực tế từ đầu tháng đến hiện tại + net dự báo mỗi tuần × số tuần còn lại của tháng (thời gian còn lại của tháng chia 7 ngày, có thể là số lẻ). Dưới 4 tuần trọn vẹn: trả `insufficient_data`. Đây là số liệu ước tính trong phạm vi dữ liệu ứng dụng theo dõi, không phải số dư ngân hàng thật.

**Nhập nhanh (`/parse-nl`).** Tách câu theo dấu phẩy (trừ dấu phẩy nằm giữa hai chữ số như "35,000đ", "12,5k"), dấu cộng và liên từ "và", "rồi"; nhận diện số tiền trong mỗi phần: ưu tiên số có đơn vị đi kèm ("50k", "50 nghìn", "3 triệu", "1.5tr", "500.000đ") và lấy số có đơn vị đầu tiên, bỏ qua số lượng và ngày ("2 tô", "16/12"); chỉ khi không có số nào kèm đơn vị mới nhận đúng 1 số trần đứng riêng (không có chữ ngay sau) là VNĐ nguyên; khớp từ khoá còn lại với từ điển xây từ `seed_categorization.csv` (dùng chung seed với mục 2): mỗi từ khoá khớp chia 1 điểm cho các danh mục theo tỷ lệ số ghi chú của danh mục đó có chứa từ này, danh mục có tổng điểm cao nhất được chọn, `confidence = điểm của danh mục được chọn / số từ khớp` (bằng 1,0 khi mọi từ khớp chỉ xuất hiện trong ghi chú của danh mục được chọn, thấp hơn khi có từ khớp xuất hiện ở nhiều danh mục hoặc ở danh mục khác; không từ nào khớp thì không có danh mục và confidence 0); sau đó đổi tên danh mục sang `category_id` theo danh mục của người dùng. Phần câu không có số tiền, hoặc có nhưng không rõ nghĩa (nhiều số trần, số trần dính chữ như "2 kem", định dạng lạ như "1.500k"), được trả với `amount = null` để người dùng nhập tay. Mỗi khoản của nhánh rule-based kèm `text` là đoạn câu gốc để đối chiếu (Gemini không trả `text`). `confidence` chỉ phản ánh mức chắc chắn khi chọn danh mục, không phản ánh số tiền đúng hay sai. Kết quả luôn là đề xuất, app hiển thị để người dùng xác nhận trước khi lưu.