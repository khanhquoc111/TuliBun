# Tulibun — Tổng quan dự án

App chi tiêu cá nhân cho Android, phong cách dễ thương (thỏ + hoa tulip), dùng offline, cài thẳng bằng file APK. Chỉ một người dùng, không đăng nhập, không server.

## Cách dùng bộ tài liệu này
Đọc theo thứ tự. Mỗi file là một chủ đề riêng, làm xong chủ đề nào thì đọc tiếp file kế.

| File | Nội dung |
|---|---|
| `00-tong-quan.md` | Phạm vi, công nghệ, quyết định đã chốt (file này) |
| `01-design-system.md` | Màu, font, hình khối, component dùng chung, asset thỏ/tulip/icon |
| `02-du-lieu-va-logic.md` | Cơ sở dữ liệu, quy tắc tính ngân sách, biểu cảm thỏ, tulip |
| `03-man-hinh-nhap-lich-su.md` | Trang chủ, Thêm giao dịch, Lịch sử |
| `04-man-hinh-thong-ke-ngan-sach.md` | Thống kê, Ngân sách |
| `05-cai-dat-sao-luu-nhac-nho.md` | Cài đặt, sao lưu CSV, nhắc nhở hằng ngày |
| `06-ke-hoach-xay-dung.md` | Các giai đoạn làm, prompt mẫu cho từng giai đoạn, cách xuất APK |
| `07-cau-truc-du-an.md` | Cây thư mục mã nguồn, quy ước, thư viện cần dùng |
| `08-quy-tac-cho-ai.md` | Quy tắc bắt buộc cho AI: bí mật, Git, bảo mật, dữ liệu, chất lượng (**đọc trước khi viết code**) |
| `09-mau-cau-hinh-bao-mat.md` | Mẫu `.gitignore`, `keystore.properties.example`, cấu hình ký APK, `AGENTS.md`, lệnh kiểm tra trước commit |

Nguồn thiết kế (theo thứ tự ưu tiên): file HTML xuất từ Stitch của từng màn hình (`docs/design/stitch/`) cho số đo và bố cục; ảnh chụp cùng tên để đối chiếu; `tulibun_style_board.html` cho asset SVG (thỏ, icon, tulip) và bảng màu gốc. Chi tiết thứ tự ưu tiên khi các nguồn khác nhau nằm ở `06-ke-hoach-xay-dung.md`.

## Phạm vi bản 1.0
Có:
- Thêm / sửa / xóa giao dịch chi và thu
- Danh mục có sẵn, thêm / sửa / ẩn danh mục
- Lịch sử theo ngày, tìm kiếm, lọc theo danh mục và theo tháng
- Thống kê tháng: tổng chi, so với tháng trước, chi theo tuần, danh mục chi nhiều nhất
- Ngân sách tổng và theo danh mục, cảnh báo sắp vượt / đã vượt
- Nhắc ghi chép hằng ngày
- Sao lưu / khôi phục bằng file CSV

Chưa làm (để sau): chế độ tối, nhiều ví, chi tiêu định kỳ, widget, đọc thông báo ngân hàng, mục tiêu tiết kiệm, đa tiền tệ.

## Công nghệ
- Kotlin, Jetpack Compose + Material 3
- Room (SQLite) cho dữ liệu, DataStore cho cài đặt
- Navigation Compose, ViewModel + StateFlow (không cần Hilt, dự án nhỏ, truyền repository thủ công)
- WorkManager cho nhắc nhở
- Biểu đồ tự vẽ bằng Compose (cột và thanh tiến độ rất đơn giản, không cần thư viện biểu đồ)
- minSdk 26, targetSdk 34 trở lên, chỉ hỗ trợ dọc (portrait)
- Gói: `com.tulibun.app`, tên hiển thị "Tulibun", ngôn ngữ giao diện duy nhất: tiếng Việt, tiền tệ VNĐ

## Quyết định đã chốt (vì thiết kế có chỗ chưa thống nhất)
1. **Thanh điều hướng dưới** gồm 4 mục + nút `+` ở giữa: `Trang chủ`, `Thống kê`, `+`, `Ngân sách`, `Cài đặt`. Ảnh thiết kế ghi nhãn tab cuối là "Cá nhân" ở một số màn nhưng tiêu đề màn là "Cài đặt", nên thống nhất dùng **"Cài đặt"**.
2. **Lịch sử không có tab riêng** (ảnh màn Lịch sử có tab Lịch sử thay chỗ Thống kê, đó là chỗ thiết kế lệch). Lịch sử mở từ nút "Xem tất cả" ở Trang chủ, và có nút quay lại. Khi ở màn Lịch sử, tab `Trang chủ` được tô sáng.
3. **Trang chủ khi có dữ liệu chưa được thiết kế.** Dùng lại header, thẻ tổng quan của màn "Trạng thái trống" và các component của màn Ngân sách, Lịch sử. Chi tiết ở `03`.
4. **Chưa làm chế độ tối.** Dòng "Giao diện: Pastel Hồng & Kem" trong Cài đặt chỉ hiển thị, chưa bấm được.
5. Số tiền lưu bằng số nguyên (VNĐ, không có phần lẻ).
6. **Dữ liệu chỉ nằm trên máy:** app không có quyền `INTERNET`, không sao lưu đám mây tự động (`allowBackup=false`), việc sao lưu do người dùng làm bằng CSV.
7. **Không có bí mật nào trong mã nguồn.** Mật khẩu keystore nằm trong `keystore.properties` (không commit). Chi tiết ở `08` và `09`.
