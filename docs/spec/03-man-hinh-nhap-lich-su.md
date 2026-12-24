# 03 — Trang chủ, Thêm giao dịch, Lịch sử

Dùng token và component ở `01-design-system.md`, dữ liệu ở `02-du-lieu-va-logic.md`.

## 1. Trang chủ
Bố cục theo bản app đã dựng; trạng thái trống theo ảnh thiết kế Stitch.

Từ trên xuống:
1. Header: ô thỏ + lời chào theo giờ trong ngày (ví dụ "Chào buổi sáng!") và một dòng phụ ngắn; chip tháng bên phải.
2. Thẻ "Số dư hiện tại": số lớn, tulip nhỏ bên phải, nền gradient hồng nhạt sang kem.
3. Hai thẻ nhỏ cạnh nhau: `Chi tiêu` (mũi tên lên, nền hồng nhạt) và `Thu nhập` (mũi tên xuống, nền xanh nhạt), mỗi thẻ có số tiền đậm.
4. Thẻ "Ngân sách tháng" (nếu đã đặt ngân sách): tulip theo mục 5 của `02`, phần trăm đã dùng bên phải, thanh tiến độ, dòng `đã chi / hạn mức`, dòng "Còn lại ... ₫". Bấm để mở tab Ngân sách. Chưa đặt ngân sách thì hiện thẻ mời "Đặt ngân sách tháng này" kèm nút "Đặt ngay".
5. Thẻ "Theo danh mục": biểu đồ tròn (mỗi lát dùng tông đậm của màu danh mục, giữa vòng ghi tổng chi dạng rút gọn như "675k" và nhãn "Đã chi"), bên phải là chú thích gồm chấm màu, tên danh mục và phần trăm, theo thứ tự chi nhiều nhất.
6. Mục "Giao dịch gần đây": 5 giao dịch mới nhất (dòng giao dịch), kèm nút "Xem tất cả" mở màn Lịch sử.

**Trạng thái trống** (theo ảnh Stitch): các thẻ tổng quan hiển thị `0 ₫`; các thẻ ngân sách, theo danh mục và giao dịch gần đây được thay bằng một thẻ lớn giữa màn hình: vòng tròn nền hồng nhạt chứa thỏ cầm tulip, tiêu đề "Chưa có giao dịch nào", dòng phụ "Chạm nút + bên dưới để bắt đầu ghi chép cùng Tulibun", nút "+ Thêm giao dịch". Hiển thị khi chưa có giao dịch nào trong tháng đang xem.

## 2. Thêm giao dịch (màn quan trọng nhất)
Mở bằng nút `+` giữa thanh điều hướng. Là một màn đầy đủ (không phải hộp thoại), có nút quay lại. Cũng dùng cho **sửa giao dịch** (tiêu đề đổi thành "Sửa giao dịch", điền sẵn dữ liệu, thêm nút "Xóa giao dịch" ở cuối màn, luôn có hộp thoại xác nhận trước khi xóa, xem mục 4).

Từ trên xuống:
1. Header: ô thỏ + "Thêm giao dịch"; bên phải biểu tượng tulip nhỏ (trang trí, không bấm).
2. Công tắc 2 trạng thái `Chi tiêu` / `Thu nhập`: mặc định Chi tiêu; mục đang chọn nền `deepPink` chữ trắng, mục kia nền kem.
3. Thẻ "Số tiền": nhãn nhỏ "Số tiền", số lớn `1.250.000 ₫` (Fredoka 32sp, tự định dạng ngăn hàng nghìn khi gõ), con trỏ nhấp nháy màu deepPink, bên phải một nút tròn có tulip. Số tối đa 12 chữ số.
4. "Danh mục": lưới 4 cột các ô danh mục (icon + tên). Ô đang chọn có viền deepPink. Danh mục của Chi tiêu và Thu nhập khác nhau, đổi công tắc thì đổi lưới. Lưới cuộn được khi nhiều hơn 8 ô. Mặc định chọn danh mục đầu tiên. Mỗi danh mục có màu riêng, không trùng (`01` mục 1, `02` mục 7).
5. Một hàng 2 phần: chip ngày `Hôm nay, 14/12` (bấm mở chọn ngày, không cho chọn ngày ở tương lai) và ô nhập "Ghi chú..." có icon bút.
6. Bàn phím số tự vẽ (không dùng bàn phím hệ thống cho số tiền): `1–9`, `000`, `0`, phím xóa (nhấn giữ để xóa hết).
7. Nút "Lưu" lớn, nền deepPink, icon dấu tích. **Vô hiệu hóa** khi số tiền bằng 0.

Hành vi:
- Lưu xong: quay lại màn trước, hiện một thông báo nhỏ (snackbar) "Đã lưu", có nút "Hoàn tác" trong 5 giây.
- Giờ giao dịch lấy giờ hiện tại nếu chọn "Hôm nay"; chọn ngày khác thì lấy 12:00.
- Mở màn này nhanh: không tải gì nặng, ô số tiền ở trạng thái sẵn nhập.
- Bấm vào ô Ghi chú thì mở bàn phím hệ thống: thanh điều hướng vẫn ở đáy và nằm sau bàn phím (không bị đẩy lên), ô Ghi chú nằm ngay trên bàn phím và nhìn thấy khi gõ, nội dung tự cuộn (`01` mục 4.1). Đóng bàn phím thì giao diện trở về như cũ.
- Khi đang ở màn này, bấm bất kỳ tab nào trên thanh điều hướng đều rời màn và chuyển sang đúng tab đó (kể cả Trang chủ).

## 3. Lịch sử
Mở từ "Xem tất cả" ở Trang chủ. Có nút quay lại (mũi tên bên trái header, cùng nút Back hệ thống) để về Trang chủ. Theo ảnh thiết kế:

1. Header: ô thỏ + "Lịch sử", chip tháng bên phải (đổi tháng thì danh sách đổi theo).
2. Ô tìm kiếm "Tìm kiếm giao dịch..." có icon kính lúp và icon bộ lọc. Tìm theo ghi chú và tên danh mục (không phân biệt dấu và hoa thường).
3. Hàng chip danh mục cuộn ngang: `Tất cả`, rồi từng danh mục chi tiêu. Chọn một chip để lọc theo danh mục đó.
4. Danh sách nhóm theo ngày. Mỗi nhóm là một thẻ: dòng đầu "Hôm nay · 14/12" (hoặc "Hôm qua · 13/12", các ngày cũ hơn ghi thứ hoặc ngày) cùng **tổng chi của ngày** bên phải, màu expenseText ("-165.000 ₫"). Bên trong là các dòng giao dịch: icon, tên, dòng phụ `ghi chú · giờ`, số tiền ("-45.000 ₫" chi, "+..." thu màu incomeText).
5. Tên dòng giao dịch: lấy `ghi chú` nếu có, nếu không có thì tên danh mục. Dòng phụ khi có ghi chú: `tên danh mục · giờ`.

Hành vi:
- Bấm một dòng: mở màn Thêm giao dịch ở chế độ sửa.
- Vuốt ngang để xóa: hiện hộp thoại xác nhận (mục 4). Bấm Hủy hoặc bấm ra ngoài thì dòng giao dịch quay về vị trí cũ.
- Khi không có kết quả (tìm kiếm hoặc lọc): thỏ buồn nhỏ + "Không tìm thấy giao dịch nào".
- Dùng `LazyColumn`, tải theo tháng, không tải cả lịch sử một lần.

## 4. Xóa giao dịch (áp dụng mọi nơi)
- **Mọi** cách xóa một giao dịch (nút "Xóa giao dịch" ở màn Sửa giao dịch, vuốt để xóa ở Lịch sử, và bất kỳ chỗ nào khác gọi xóa giao dịch) đều phải qua hộp thoại xác nhận trước khi xóa.
- Hộp thoại dùng `TulibunDialog` (`01` mục 4): tiêu đề "Xóa giao dịch này?", mô tả ngắn có tên danh mục, số tiền và ghi chú (nếu có) để nhận ra đúng khoản, nút "Hủy" và nút "Xóa" (màu nhấn mạnh); có thể kèm thỏ buồn nhỏ.
- Bấm "Hủy" hoặc bấm ra ngoài: không xóa gì; với thao tác vuốt thì dòng giao dịch phải trở về vị trí cũ (đặt lại trạng thái vuốt), không bị ẩn hay kẹt nửa chừng.
- Bấm "Xóa": xóa, rồi quay lại màn trước (với màn Sửa giao dịch); hiện snackbar "Đã xóa" kèm nút "Hoàn tác" trong 5 giây.
- Quy tắc này chỉ áp dụng cho giao dịch. Các chỗ xóa dữ liệu khác (ví dụ hạn mức ngân sách) theo `08` mục G3.
