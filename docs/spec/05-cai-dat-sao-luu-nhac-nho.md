# 05 — Cài đặt, sao lưu CSV, nhắc nhở

## 1. Màn Cài đặt
Header: ô thỏ + "Cài đặt", chip "Tulibun" bên phải (trang trí, có icon tulip). Theo ảnh thiết kế:

**Nhóm "Tiện ích & Nhắc nhở"** (một thẻ, các dòng cách nhau bằng đường kẻ mảnh):
- 🔔 **Nhắc nhở hằng ngày**: dòng phụ "20:00 mỗi tối", công tắc bật/tắt bên phải (màu bật `deepPink`). Bấm vào dòng (không phải công tắc) để chọn giờ nhắc.
- **Đơn vị tiền tệ**: dòng phụ "VND · 1.250.000 ₫", mũi tên `>`. Bản 1.0 chỉ có VND, bấm vào chỉ hiện thông báo nhỏ "Hiện chỉ hỗ trợ VND".
- **Giao diện**: dòng phụ "Pastel Hồng & Kem", mũi tên `>`. Chưa làm gì khi bấm (chờ bản có chế độ tối).

**Nhóm "Dữ liệu CSV"**:
- **Sao lưu CSV**: "Xuất toàn bộ giao dịch"
- **Khôi phục CSV**: "Nhập dữ liệu từ tệp"

**Chân màn hình**: thỏ cầm tulip nhỏ và chip "Tulibun · Phiên bản 1.0" (lấy số phiên bản từ `BuildConfig.VERSION_NAME`).

Mỗi dòng có icon trong ô bo tròn nền pastel (chuông hồng, tiền kem, bảng màu tím, tải xuống xanh lá, tải lên hồng).

**Quản lý danh mục** (chưa có trong ảnh, thêm một dòng vào nhóm "Tiện ích & Nhắc nhở"): "Danh mục" dòng phụ "Thêm, sửa, ẩn danh mục", mở một màn danh sách:
- Hai tab nhỏ Chi tiêu / Thu nhập
- Mỗi dòng: icon, tên, nút sửa; nút "+ Thêm danh mục" ở cuối
- Hộp thêm/sửa (dùng `TulibunDialog`, `TulibunTextField`): nhập tên, chọn 1 trong 12 icon, chọn màu từ bảng màu danh mục (tối thiểu 20 màu, `01` mục 1)
- **Không được trùng màu** (quy tắc đầy đủ ở `02` mục 7): bộ chọn màu cho thấy màu nào đã được danh mục khác dùng (làm mờ hoặc gắn dấu nhỏ). Bấm vào màu đang bị dùng thì không chọn được và hiện thông báo nêu **tên** danh mục đang dùng, ví dụ: "Màu này đang dùng cho danh mục «Ăn uống». Hãy chọn màu khác." Nút Lưu cũng kiểm tra lại. Danh mục đang sửa chọn lại màu hiện tại của chính nó thì hợp lệ.
- Thêm danh mục mới: màu chọn sẵn là màu trống đầu tiên; hết màu trống thì hiện "Đã dùng hết màu, hãy ẩn hoặc đổi màu một danh mục khác trước" và không cho tạo.
- Danh mục đã có giao dịch thì chỉ cho **ẩn** (đánh dấu `isArchived`), không cho xóa thật

## 2. Sao lưu CSV
- Dùng Storage Access Framework: `ActivityResultContracts.CreateDocument("text/csv")` để người dùng chọn nơi lưu, tên gợi ý `tulibun_backup_yyyyMMdd.csv`. Không cần xin quyền lưu trữ.
- Định dạng file theo mục 6 của `02`.
- Xong thì hiện thông báo "Đã xuất N giao dịch".
- File CSV chứa dữ liệu tài chính thật: không đưa lên GitHub (tên `tulibun_backup_*.csv` đã nằm trong `.gitignore`), không dùng làm dữ liệu mẫu trong test hay ảnh chụp (quy tắc C ở `08`).

## 3. Khôi phục CSV
- `ActivityResultContracts.OpenDocument` chọn file `.csv`.
- Đọc từng dòng, kiểm tra từng cột, bỏ dòng lỗi.
- Hiện hộp xác nhận trước khi nhập: "Tìm thấy N giao dịch. Nhập vào Tulibun?" (kiểu gộp, không xóa dữ liệu hiện có).
- Xong thì báo: "Đã nhập X giao dịch, bỏ qua Y dòng trùng, Z dòng lỗi".
- Danh mục mới được tạo khi nhập sẽ gán màu trống đầu tiên (`02` mục 7); nếu hết màu trống thì dừng lại và hỏi người dùng cách xử lý, không gán màu trùng.

## 4. Nhắc nhở hằng ngày
- Kênh thông báo `daily_reminder` ("Nhắc ghi chép hằng ngày"), độ quan trọng mặc định.
- Nội dung ví dụ: tiêu đề "Tulibun nhắc bạn nè 🐰", nội dung "Hôm nay bạn đã ghi chi tiêu chưa?". Bấm vào thông báo mở thẳng màn Thêm giao dịch.
- Lập lịch bằng `WorkManager`: tính thời điểm 20:00 (hoặc giờ người dùng chọn) kế tiếp, đặt `OneTimeWorkRequest` với độ trễ tương ứng; khi chạy xong thì tự lập lịch cho ngày hôm sau. Hệ thống có thể lệch vài phút, chấp nhận được.
- Android 13 trở lên: xin quyền `POST_NOTIFICATIONS` khi người dùng bật công tắc lần đầu. Nếu bị từ chối thì công tắc quay về tắt và hiện thông báo hướng dẫn vào cài đặt hệ thống.
- Nếu hôm nay đã có ít nhất một giao dịch trước giờ nhắc thì **bỏ qua** thông báo (không nhắc người đã ghi rồi).
- Tắt công tắc thì hủy công việc đã lập.
