# Thêm kết quả mong đợi có giúp mô hình ngôn ngữ truy vết yêu cầu chính xác hơn?

**Nhóm 08 · SE113.R12 · Food Delivery · G8-27**
Thực nghiệm ngày 18/12/2026 · Đối chiếu dữ liệu ngày 24/12/2026
[Bộ thực nghiệm và hướng dẫn tái lập](https://github.com/Wisee24/food-delivery-app/tree/main/experiments/G8-27)

## Tóm tắt

Khi thay đổi một yêu cầu phần mềm, người kiểm thử cần biết những ca nào phải xem lại. Nghiên cứu này đo khả năng khôi phục liên kết từ ca kiểm thử về yêu cầu của Qwen3 1.7B trên 50 ca kiểm thử backend của Food Delivery. Mỗi ca được truy vấn hai lần, một lần chỉ có tên ca và một lần có thêm kết quả mong đợi. Ma trận tham chiếu có 51 liên kết. Khi thêm kết quả mong đợi, số ca khớp hoàn toàn tăng từ 13 lên 15 nhưng số liên kết đúng giảm từ 26 xuống 21. F1 tính trên toàn bộ liên kết giảm từ 38,8% xuống 32,6%. Trên tập dữ liệu này, một số ca được cải thiện trong khi mô hình bỏ sót nhiều liên kết đúng hơn. Kết quả cho thấy cần kiểm tra các gợi ý trước khi đưa vào ma trận truy vết.

**Từ khóa** · kiểm thử phần mềm, truy vết yêu cầu, RTM, mô hình ngôn ngữ, Food Delivery.

## 1. Vấn đề nghiên cứu

Trong mô hình chữ V, một phép thử có giá trị khi người đọc có thể chỉ ra hành vi được đặc tả và cách xác nhận hành vi đó. Ví dụ, một ca hủy đơn có thể nhắc đến việc đặt món, lấy đơn và cập nhật kho. Chỉ dựa vào sự xuất hiện của các từ này dễ dẫn đến việc gán cả các yêu cầu tiền điều kiện.

Nghiên cứu đặt hai câu hỏi. Thứ nhất, tỷ lệ liên kết đúng và tỷ lệ ca khớp hoàn toàn thay đổi thế nào khi bổ sung kết quả mong đợi? Thứ hai, bao nhiêu ca chỉ cần bỏ gợi ý thừa và bao nhiêu ca phải tìm lại yêu cầu bị bỏ sót? Đây là bài toán gán nhãn cho ca **đã có**. Năng lực sinh ca mới từ SRS là một bài toán khác.

## 2. Dữ liệu và thiết kế

Nguồn là [SRS và Lab 1 tại mốc ac6d6c8](https://github.com/Wisee24/food-delivery-app/tree/ac6d6c84e588b9f080059952dd41610fe59fa69a/food-delivery-backend/docs). Bộ danh mục chứa 24 yêu cầu chức năng và 13 yêu cầu phi chức năng của backend. Dữ liệu gồm TC-01 đến TC-50. TC-32 liên kết với cả FR-19 và FR-20. Mỗi ca còn lại có một liên kết. Tập tham chiếu có 26 mã yêu cầu khác nhau, trong đó 23 mã chức năng và 3 mã phi chức năng. Các ca giao diện và kịch bản MU bổ sung sau không thuộc mẫu.

Ma trận truy vết yêu cầu (RTM) được cố định trước lần chạy. [Kế hoạch lưu trước](sources.json) xác định B là phương án chính. Không đổi nhãn sau khi xem dự đoán. RTM là chuẩn đối chiếu của dự án, chưa được một người độc lập đánh giá mù. Vì vậy, “đúng” trong bài nghĩa là trùng với RTM.

| Thành phần | Thiết lập |
|---|---|
| Mô hình | Qwen3 1.7B qua Ollama 0.35.0, tên cục bộ qwen3:1.7b |
| Tham số | temperature 0, seed 27, num_ctx 2048, num_predict 80, think tắt |
| Đầu vào chung | Chỉ dẫn tiếng Anh, 37 mã và tên yêu cầu, tên một ca |
| A | Chỉ dùng đầu vào chung |
| B | Thêm kết quả mong đợi của ca đó |
| Đầu ra | JSON gồm trường links, cho phép từ 0 đến 2 mã thuộc danh mục |
| Số lần chạy | 50 lượt A rồi 50 lượt B. Mỗi yêu cầu dùng một hội thoại riêng |

Không cung cấp mã ca, nhãn chuẩn hay trạng thái thực thi. Mô hình chỉ nhận tên yêu cầu, không đọc toàn văn SRS. Chỉ dẫn yêu cầu ưu tiên hành vi chính, tránh gán cả tiền điều kiện. [Prompt gốc](prompt.txt), [đầu vào từng ca](cases.json) và [thông tin mô hình, tiền tố, lược đồ](recorded/metadata.json) đủ để dựng lại nội dung truy vấn.

## 3. Phương pháp đánh giá

Với từng ca, gọi R là tập mã trong RTM và P là tập dự đoán. Đếm TP là số phần tử chung, FP là số mã chỉ có ở P, FN là số mã chỉ có ở R. Gộp các số đếm trên 50 ca trước khi tính chỉ số.

- Precision = TP / (TP + FP), tỷ lệ gợi ý đúng.
- Recall = TP / (TP + FN), tỷ lệ liên kết chuẩn tìm lại được.
- F1 = 2TP / (2TP + FP + FN).
- Tỷ lệ khớp hoàn toàn = số ca có P = R chia 50. Thứ tự mã trong một ca không ảnh hưởng điểm.
- Tỷ lệ gợi ý cần loại theo RTM = FP / (TP + FP). Mẫu số là số liên kết dự đoán, khác số ca và số liên kết chuẩn.

## 4. Kết quả

| Phương án | Gợi ý | TP | FP | FN | Precision | Recall | F1 | Khớp trọn ca |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| A | 83 | 26 | 57 | 25 | 31,3% | 51,0% | 38,8% | 13/50 (26%) |
| B | 78 | 21 | 57 | 30 | 26,9% | 41,2% | 32,6% | 15/50 (30%) |

Nguồn gồm [100 phản hồi thô](recorded/predictions.jsonl), [đối chiếu từng ca](recorded/details.csv) và [tổng hợp chỉ số](recorded/scores.json).

### 4.1. Vì sao số ca khớp tăng nhưng F1 giảm?

Cả hai phương án cùng khớp 12 ca và cùng không khớp 34 ca. Ba ca chuyển từ sai toàn bộ tập nhãn sang khớp hoàn toàn khi dùng B, còn một ca chuyển theo hướng ngược lại. Tổng số FP vẫn là 57. B tạo ít hơn năm liên kết đúng và bỏ sót thêm năm liên kết chuẩn. Chỉ nhìn số ca khớp hoàn toàn sẽ bỏ qua tổn thất này.

| Hành động để khớp RTM | A | B |
|---|---:|---:|
| Giữ nguyên | 13 (26%) | 15 (30%) |
| Chỉ bỏ phần thừa | 13 (26%) | 6 (12%) |
| Chỉ thêm phần thiếu | 0 | 0 |
| Vừa bỏ vừa bổ sung | 24 (48%) | 29 (58%) |

A có 57/83 gợi ý ngoài chuẩn (68,7%). B có 57/78 (73,1%). Với B, chỉ bỏ phần thừa vẫn chưa đủ cho 29 ca. Người rà soát phải trở lại đặc tả để tìm hành vi chính.

### 4.2. Phân tích trường hợp

- **TC-20.** B dự đoán FR-12 và NFR-05. Theo RTM, giữ FR-12 và loại NFR-05. Ca có một liên kết đúng nhưng không khớp toàn bộ.
- **TC-43.** B dự đoán FR-18 và NFR-07, bỏ sót FR-23. Điều kiện quyết định là khi hủy đơn, kho tăng theo từng phần đã giữ. Hai phần cùng một món phải được hoàn hai lần. Đó là lý do đối chiếu FR-23 thay vì chỉ nhìn từ khóa liên quan đến đơn.
- **Danh mục món ăn.** Trong 11 ca TC-20–30, B có 8 TP, 10 FP, 3 FN, F1 đạt 55,2% và 4 ca khớp hoàn toàn. Đây là tập con của 50 ca, không phải một bộ kiểm thử độc lập.

## 5. Thảo luận và giới hạn

Một cách giải thích có thể kiểm tra ở lần sau là kết quả mong đợi chứa thêm trạng thái HTTP hoặc dữ liệu phụ khiến mô hình ưu tiên nhầm một quy tắc chung. Hai ví dụ trên không chứng minh quan hệ nhân quả. Cần thay đổi từng yếu tố trong prompt và lặp lại trên dữ liệu khác để kiểm tra giả thuyết này.

Trong quy trình thực tế, có thể hiển thị gợi ý cạnh điều kiện kiểm tra, yêu cầu người duyệt giải thích từng mã trước khi lưu. Một liên kết ngoài chuẩn đôi khi mô tả tác động phụ có ích. Các liên kết phụ nên nằm trong bản rà soát riêng để không sửa chuẩn sau khi biết điểm.

Thí nghiệm chỉ có một dự án, một cấu hình mô hình nhỏ và một lần chạy mỗi biến thể. Mười một yêu cầu không có nhãn dương trực tiếp trong RTM. Các ca cùng chức năng có thể phụ thuộc nhau. Không có dữ liệu đo thời gian của người lập RTM thủ công, nên không suy ra mức tiết kiệm công sức. Chưa đo chất lượng sinh test mới hay khả năng phát hiện lỗi bằng mô hình này.

## 6. Kết luận

Trên Food Delivery, bổ sung kết quả mong đợi làm tăng tỷ lệ khớp trọn ca 4 điểm phần trăm, trong khi F1 giảm khoảng 6,25 điểm phần trăm khi tính bằng số chưa làm tròn. Với phương án chính B, 35/50 ca cần sửa nếu áp dụng đúng RTM. Nên giữ bước duyệt liên kết trước khi sử dụng để quyết định phạm vi kiểm thử hồi quy.

## 7. Tái lập và nguồn

1. [Bộ thực nghiệm G8-27](https://github.com/Wisee24/food-delivery-app/tree/main/experiments/G8-27) chứa mã, dữ liệu và hướng dẫn. Chạy `python -B verify.py` trong thư mục này để chấm lại mà không gọi mô hình.
2. [Mã thực nghiệm gốc](run.py) quy định cách ghép prompt, giới hạn JSON và cách tính điểm. Mã định danh bản mô hình được lưu trong metadata.json.
3. [Đặc tả dự án](https://github.com/Wisee24/food-delivery-app/blob/ac6d6c84e588b9f080059952dd41610fe59fa69a/food-delivery-backend/docs/SRS.md) và [danh sách ca](https://github.com/Wisee24/food-delivery-app/blob/ac6d6c84e588b9f080059952dd41610fe59fa69a/food-delivery-backend/docs/TestCases.md) là nguồn nghiệp vụ.

**Công khai sử dụng AI.** Codex hỗ trợ chuẩn bị tài liệu và mã, phân tích dữ liệu đã lưu và soạn bài này. Mô hình được đánh giá trong thí nghiệm là Qwen3 1.7B. Bảng rà soát sau thực nghiệm không phải kết quả chấm độc lập của con người.
