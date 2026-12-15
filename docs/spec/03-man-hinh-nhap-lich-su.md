# 03 — Trang chủ, Thêm giao dịch, Lịch sử

Dùng token và component ở `01-design-system.md`, dữ liệu ở `02-du-lieu-va-logic.md`.

## 1. Trang chủ
**Thiết kế có sẵn:** trạng thái trống. **Khi có dữ liệu chưa có ảnh**, dựng theo bố cục dưới đây bằng các component có sẵn.

Từ trên xuống:
1. Header: logo chữ "Tulibun" (Tuli màu ink, bun màu deepPink) bên trái, chip tháng bên phải.
2. Thẻ tổng quan 3 cột: `Số dư`, `Chi tiêu`, `Thu nhập` (nhãn nhỏ inkSoft, số đậm Fredoka). Nền thẻ gradient hồng nhạt sang kem.
3. Thẻ ngân sách thu gọn (nếu đã đặt ngân sách tháng): tiêu đề "Ngân sách tháng này", thanh tiến độ, "Còn lại ... ₫", tulip theo mục 5 của `02`, thỏ theo trạng thái. Bấm để mở tab Ngân sách. Chưa đặt thì hiện lời mời "Đặt ngân sách tháng này" với nút nhỏ.
4. Mục "Giao dịch gần đây": 5 giao dịch mới nhất (dòng giao dịch), kèm nút "Xem tất cả" mở màn Lịch sử.

**Trạng thái trống** (đúng như ảnh): thay phần 3 và 4 bằng một thẻ lớn giữa màn hình: vòng tròn nền hồng nhạt chứa thỏ cầm tulip, tiêu đề "Chưa có giao dịch nào", dòng phụ "Chạm nút + bên dưới để bắt đầu ghi chép cùng Tulibun", nút "+ Thêm giao dịch". Hiển thị khi cả app chưa có giao dịch nào trong tháng đang xem.

## 2. Thêm giao dịch (màn quan trọng nhất)
Mở bằng nút `+` giữa thanh điều hướng. Là một màn đầy đủ (không phải hộp thoại), có nút quay lại. Cũng dùng cho **sửa giao dịch** (tiêu đề đổi thành "Sửa giao dịch", điền sẵn dữ liệu, thêm nút xóa).

Từ trên xuống:
1. Header: ô thỏ + "Thêm giao dịch"; bên phải biểu tượng tulip nhỏ (trang trí, không bấm).
2. Công tắc 2 trạng thái `Chi tiêu` / `Thu nhập`: mặc định Chi tiêu; mục đang chọn nền `deepPink` chữ trắng, mục kia nền kem.
3. Thẻ "Số tiền": nhãn nhỏ "Số tiền", số lớn `1.250.000 ₫` (Fredoka 32sp, tự định dạng ngăn hàng nghìn khi gõ), con trỏ nhấp nháy màu deepPink, bên phải một nút tròn có tulip. Số tối đa 12 chữ số.
4. "Danh mục": lưới 4 cột các ô danh mục (icon + tên). Ô đang chọn có viền deepPink. Danh mục của Chi tiêu và Thu nhập khác nhau, đổi công tắc thì đổi lưới. Lưới cuộn được khi nhiều hơn 8 ô. Mặc định chọn danh mục đầu tiên.
5. Một hàng 2 phần: chip ngày `Hôm nay, 14/12` (bấm mở chọn ngày, không cho chọn ngày ở tương lai) và ô nhập "Ghi chú..." có icon bút.
6. Bàn phím số tự vẽ (không dùng bàn phím hệ thống cho số tiền): `1–9`, `000`, `0`, phím xóa (nhấn giữ để xóa hết).
7. Nút "Lưu" lớn, nền deepPink, icon dấu tích. **Vô hiệu hóa** khi số tiền bằng 0.

Hành vi:
- Lưu xong: quay lại màn trước, hiện một thông báo nhỏ (snackbar) "Đã lưu", có nút "Hoàn tác" trong 5 giây.
- Giờ giao dịch lấy giờ hiện tại nếu chọn "Hôm nay"; chọn ngày khác thì lấy 12:00.
- Mở màn này nhanh: không tải gì nặng, ô số tiền ở trạng thái sẵn nhập.

## 3. Lịch sử
Mở từ "Xem tất cả" ở Trang chủ. Có nút quay lại. Theo ảnh thiết kế:

1. Header: ô thỏ + "Lịch sử", chip tháng bên phải (đổi tháng thì danh sách đổi theo).
2. Ô tìm kiếm "Tìm kiếm giao dịch..." có icon kính lúp và icon bộ lọc. Tìm theo ghi chú và tên danh mục (không phân biệt dấu và hoa thường).
3. Hàng chip danh mục cuộn ngang: `Tất cả`, rồi từng danh mục chi tiêu. Chọn một chip để lọc theo danh mục đó.
4. Danh sách nhóm theo ngày. Mỗi nhóm là một thẻ: dòng đầu "Hôm nay · 14/12" (hoặc "Hôm qua · 13/12", các ngày cũ hơn ghi thứ hoặc ngày) cùng **tổng chi của ngày** bên phải, màu expenseText ("-165.000 ₫"). Bên trong là các dòng giao dịch: icon, tên, dòng phụ `ghi chú · giờ`, số tiền ("-45.000 ₫" chi, "+..." thu màu incomeText).
5. Tên dòng giao dịch: lấy `ghi chú` nếu có, nếu không có thì tên danh mục. Dòng phụ khi có ghi chú: `tên danh mục · giờ`.

Hành vi:
- Bấm một dòng: mở màn Thêm giao dịch ở chế độ sửa.
- Vuốt ngang để xóa, có hộp xác nhận kiểu dễ thương (thỏ + "Xóa giao dịch này?" + hai nút Hủy / Xóa) hoặc snackbar hoàn tác. Chọn snackbar hoàn tác cho nhanh.
- Khi không có kết quả (tìm kiếm hoặc lọc): thỏ buồn nhỏ + "Không tìm thấy giao dịch nào".
- Dùng `LazyColumn`, tải theo tháng, không tải cả lịch sử một lần.
