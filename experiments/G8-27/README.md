# Food Delivery · G8-27

[Bài báo hoàn chỉnh](PAPER.md) · [Prompt](prompt.txt) · [Chi tiết 100 lượt](recorded/details.csv) · [Điểm tổng hợp](recorded/scores.json)

**Câu hỏi** — Với 50 ca kiểm thử backend, việc bổ sung kết quả mong đợi vào tên ca có giúp mô hình chọn đúng yêu cầu trong danh sách 37 mã không? F1 của A đạt 38,8%, B đạt 32,6%. B khớp trọn bộ nhãn của 15/50 ca.

## Chấm lại kết quả đã lưu

Dùng Python 3.10 trở lên. Không cần mô hình, tài khoản, Excel hoặc cài gói bổ sung.

```sh
git clone https://github.com/Wisee24/food-delivery-app.git
cd food-delivery-app/experiments/G8-27
python -B verify.py
```

Lệnh kiểm tra đầu vào, tiền tố prompt, cấu hình và mã chạy gốc, kiểm đủ hai phương án cho từng ca, đọc phản hồi thô và chấm lại trong thư mục tạm. Kết quả phải khớp details.csv và scores.json. Dòng cuối phải là “Verified 100 recorded responses. No new inference.”

## Chạy suy luận mới

Cần Ollama trên máy cục bộ. Lần gốc dùng 0.35.0. Đối chiếu digest trong [metadata](recorded/metadata.json) vì cùng tên mô hình có thể trỏ đến bản khác. Từ thư mục G8-27, khi Ollama đang chạy, dùng các lệnh sau.

```sh
ollama pull qwen3:1.7b
python -B run.py --run
```

Lệnh tạo thư mục replay mới. Không chạy run.py trống tham số nếu cần giữ nguyên tệp điểm gốc. So sánh cả điểm tổng và ID sai từng ca. Phần cứng, phiên bản và mẫu chat có thể ảnh hưởng kết quả.

## Dữ liệu và phạm vi

- [catalog.json](catalog.json) chứa 37 mã và tên yêu cầu. [cases.json](cases.json) chứa tên và kết quả mong đợi. [reference.json](reference.json) là chuẩn dùng để chấm, không được đưa vào prompt.
- Prompt của từng lượt là chuỗi `prefix` trong metadata.json nối trực tiếp với `text` ở hàng tương ứng trong [predictions.jsonl](recorded/predictions.jsonl). Đầu ra gốc nằm ở `raw`.
- [sources.json](sources.json) ghi mốc mã nguồn, mã băm dữ liệu và kế hoạch. [settings.json](settings.json) ghi cấu hình Qwen3.
- [revision_stats.py](revision_stats.py) là phép đo phụ về mức chỉnh sửa bảy nhóm tài liệu và mã giữa hai phiên bản Git đã lưu. Chạy trong bản clone đầy đủ bằng `python -B revision_stats.py`. Kết quả không phải tỷ lệ lỗi AI.
- compare.py là tiện ích tùy chọn dành cho phiếu đánh giá độc lập của môn học, cần Excel trên Windows và pywin32. Phiếu cá nhân không được công bố và không cần cho phép chấm lại ở trên.
