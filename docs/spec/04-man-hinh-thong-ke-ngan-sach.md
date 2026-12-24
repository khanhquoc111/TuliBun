# 04 — Thống kê và Ngân sách

Cả hai màn là tab trên thanh điều hướng, có header ô thỏ + tiêu đề và chip tháng bên phải (đổi tháng thì dữ liệu đổi theo, dùng chung trạng thái "tháng đang xem" với các màn khác).

## 1. Thống kê
Từ trên xuống, theo ảnh thiết kế:

1. **Thẻ tổng chi** (nền gradient hồng nhạt sang kem):
   - Dòng nhỏ "Tổng chi tháng 12"
   - Số lớn `3.150.000 ₫`
   - Chip bên phải: mũi tên xuống + "-12,5%" nền xanh nhạt khi chi giảm so với tháng trước (tăng thì chip hồng, mũi tên lên; ẩn nếu tháng trước bằng 0)
   - Dòng cuối hai bên: "Tháng trước: 3.600.000 ₫" bên trái, "Tiết kiệm 450.000 ₫" bên phải (chỉ hiện khi dương)
2. **Thẻ "Chi tiêu theo tuần"**, góc phải chú thích "Đơn vị: nghìn ₫":
   - Biểu đồ cột 4 cột (Tuần 1 đến Tuần 4, cách chia tuần xem `02`)
   - Cột có chi cao nhất tô `deepPink`, các cột còn lại màu pastel xen kẽ hồng nhạt, tím, xanh lá
   - Số trên đầu cột dạng `680k`, `940k` (làm tròn đến nghìn)
   - Vài đường kẻ ngang mờ làm nền, cột bo tròn đầu trên
   - Vẽ bằng `Canvas` hoặc `Box` có chiều cao tính theo tỉ lệ so với cột cao nhất
3. **Thẻ "Danh mục chi nhiều nhất"**, góc phải "N danh mục" (N là số danh mục có chi, tối đa 5 dòng):
   - Mỗi dòng: icon danh mục, tên, số tiền đậm và `%` bên phải, bên dưới là thanh tiến độ màu tông đậm của danh mục (`01` mục 1) (độ dài theo % trên tổng chi)
   - Sắp theo số tiền giảm dần

Trạng thái trống (tháng chưa có chi): thỏ cầm tulip nhỏ + "Chưa có dữ liệu để thống kê tháng này".

## 2. Ngân sách
Từ trên xuống, theo ảnh thiết kế:

1. **Thẻ ngân sách tổng** (nền gradient hồng nhạt sang kem):
   - "Tổng ngân sách tháng 12"
   - Số lớn: tổng **đã chi** `3.150.000 ₫`
   - Dòng "Hạn mức: 5.000.000 ₫"
   - Bên phải: ô vuông bo tròn chứa tulip theo mức còn lại (mục 5 của `02`)
   - Thanh tiến độ hồng theo tỉ lệ đã dùng, bên dưới trái "Còn lại: 1.850.000 ₫", phải `63%`
   - Bấm vào thẻ hoặc nút bút để **đặt / sửa hạn mức tổng** (hộp nhập số tiền)
2. **Mục "Ngân sách danh mục"**, góc phải "N danh mục": danh sách thẻ, mỗi thẻ:
   - Icon danh mục, tên, (nhãn "Sắp vượt" / "Đã vượt" nếu có), `%` bên phải
   - Dòng phụ `đã chi / hạn mức` ví dụ "820.000 ₫ / 900.000 ₫"
   - Thanh tiến độ màu tông đậm của danh mục (`01` mục 1)
   - Thẻ ở trạng thái Sắp vượt / Đã vượt: viền `deepPink`, hiện thỏ lo lắng / thỏ buồn nhỏ ở góc phải (xem bảng trạng thái ở `02`)
3. Nút "+ Thêm ngân sách danh mục" cuối danh sách, mở hộp chọn danh mục (chỉ danh mục chưa có hạn mức) và nhập số tiền.

Hành vi:
- Bấm thẻ danh mục để sửa hoặc xóa hạn mức.
- Các hộp thoại đặt hạn mức tổng và hạn mức danh mục dùng `TulibunDialog` và `TulibunTextField` (`01` mục 4): ô nhập tiền dùng bàn phím số và luôn có viền nhìn thấy; khi bàn phím mở thì cả hộp thoại, kể cả nút Hủy / Lưu, vẫn nhìn thấy.
- Tổng ngân sách là hạn mức riêng người dùng nhập, **không** tự cộng từ các danh mục. Trong ảnh mẫu hai con số tình cờ bằng nhau (5.000.000 ₫), nhưng không bắt buộc, cứ để độc lập.
- Chưa đặt ngân sách tổng: thẻ tổng hiện lời mời "Đặt ngân sách cho tháng này" với tulip nụ mờ.
- Chi tiêu của danh mục vượt hạn mức thì thanh tiến độ đầy 100% và nhãn "Đã vượt", số `%` vẫn hiển thị thật (ví dụ 112%).
