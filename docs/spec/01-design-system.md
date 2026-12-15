# 01 — Design system

Lấy từ `tulibun_style_board.html`. Khi code, tạo một chỗ duy nhất chứa token (ví dụ `ui/theme/Color.kt`, `Type.kt`, `Shape.kt`) rồi mọi màn hình chỉ dùng token, không gõ mã màu trực tiếp.

## 1. Màu
| Token | Hex | Dùng cho |
|---|---|---|
| softPink | `#F9C6D4` | Viền chip, thanh tiến độ hồng, nền icon |
| softPinkTint | `#FFF3F7` | Nền thẻ, chip nhẹ |
| cream | `#FFF6E8` | Nền chip, icon cà phê |
| milkWhite | `#FFFCF8` | Nền thẻ chính |
| leafGreen | `#B8E0B4` | Icon, thanh tiến độ xanh |
| leafGreenTint | `#F1FAF0` | Nền badge xanh |
| lavender | `#D8C7F2` | Icon, thanh tiến độ tím |
| lavenderTint | `#F5F1FC` | Nền badge tím |
| deepPink | `#E86A92` | Nút chính, tab đang chọn, nhấn mạnh |
| ink | `#4A3B42` | Chữ chính, nét vẽ icon |
| inkSoft | `#8D7A83` | Chữ phụ |
| border | `#F5E6EC` | Viền thẻ 1.5dp |

Nền màn hình: gradient dọc rất nhẹ từ `#FFF3F7` (trên) xuống `#FFFCF8` (dưới), như trong ảnh thiết kế.

Màu bổ sung (đề xuất, vì chữ hồng `#E86A92` trên nền trắng chưa đủ tương phản cho chữ nhỏ):
- `expenseText` `#D14B78` cho số tiền chi (ví dụ "-45.000 ₫")
- `incomeText` `#4E9A58` cho số tiền thu
- `positiveGreen` nền nhạt + chữ xanh cho chip "-12,5%" (giảm chi)

## 2. Chữ
- Tiêu đề, số tiền, nhãn chip, nút: **Fredoka** (500, 600, 700)
- Nội dung, ghi chú, mô tả: **Nunito** (600, 700, 800)
- Tải file `.ttf` từ Google Fonts bỏ vào `res/font/` (app offline nên không dùng font tải từ mạng). Cả hai font đều có tiếng Việt đầy đủ.

| Vai trò | Font | Cỡ | Đậm |
|---|---|---|---|
| Số tiền lớn (màn thêm) | Fredoka | 32sp | 700 |
| Số tiền thẻ tổng quan | Fredoka | 28sp | 700 |
| Tiêu đề màn hình | Fredoka | 22sp | 600 |
| Tiêu đề thẻ / mục | Fredoka | 18sp | 600 |
| Dòng giao dịch (tên) | Nunito | 15sp | 700 |
| Chữ phụ, nhãn nhỏ | Nunito | 12sp | 600 |
| Nhãn chip, nút | Fredoka | 13–16sp | 600 |

Số tiền định dạng `1.250.000 ₫` (dấu chấm ngăn hàng nghìn, dấu cách, ký hiệu ₫ ở cuối).

## 3. Hình khối
- Thẻ: bo 24–30dp, viền 1.5dp `border`, bóng mềm hồng nhạt (gợi ý elevation 6–8dp, màu bóng `#E86A92` độ mờ thấp)
- Chip và nút: bo tròn hoàn toàn (999dp)
- Ô danh mục: bo 18dp, đang chọn thì viền `deepPink` 2dp và nền hồng nhạt
- Lề ngang màn hình 16dp, khoảng cách giữa các thẻ 12–16dp
- Vùng chạm tối thiểu 48dp

## 4. Component dùng chung
- **Header màn hình**: ô vuông bo 16dp 44dp chứa đầu thỏ (viền `softPink`, nền `softPinkTint`) + tiêu đề; bên phải là chip (xem bên dưới). Màn Trang chủ dùng chữ logo "Tuli" (ink) + "bun" (deepPink) thay cho ô thỏ + tiêu đề.
- **Chip tháng**: viền `softPink`, nền `softPinkTint`, chữ `deepPink`, có icon tulip nhỏ, ví dụ "Tháng 12". Bấm để chọn tháng.
- **Chip lọc**: chưa chọn nền trắng viền `border`; đang chọn nền `deepPink` chữ trắng.
- **Thẻ**: nền `milkWhite`, quy tắc ở mục 3.
- **Thanh tiến độ**: cao 8–10dp, nền `#F3E9EE`, phần đầy bo tròn, màu theo danh mục.
- **Thẻ trạng thái / nhãn nhỏ**: ví dụ "Sắp vượt" nền hồng đậm chữ trắng, bo tròn.
- **Nút chính**: nền `deepPink`, chữ trắng Fredoka, cao 52dp, bo tròn, có icon.
- **Thanh điều hướng dưới**: nền trắng, bo góc trên lớn, 4 mục (icon nét + nhãn), tab đang chọn chữ và icon `deepPink`. Nút `+` tròn 56dp `deepPink` nổi ở giữa, nhô lên khỏi thanh, viền trắng dày, bóng hồng.
- **Dòng giao dịch**: icon danh mục trong ô bo 14dp nền theo danh mục, tên (Nunito 700), dòng phụ `ghi chú · giờ` (inkSoft 12sp), số tiền bên phải căn phải.
- **Bàn phím số**: lưới 3 cột, phím trắng bo 16dp; hàng cuối gồm `000`, `0`, phím xóa (nền hồng nhạt).

## 5. Asset (thỏ, tulip, icon)
Tất cả đã vẽ sẵn bằng SVG nằm trong `tulibun_style_board.html`. **Không vẽ lại.** Trích ra rồi đổi sang VectorDrawable (Android Studio: *New > Vector Asset > Local file* hoặc công cụ svg2vector).

| Asset | Vị trí trong HTML | Tên file đề xuất |
|---|---|---|
| Thỏ vui / bình thường / lo lắng / buồn | mục "Mascot Expressions" (dòng ~441–590) | `bunny_happy`, `bunny_neutral`, `bunny_worried`, `bunny_sad` |
| Icon ứng dụng | "App Launcher Icon" (~595–635) | adaptive icon, nền `softPink` |
| 12 icon danh mục | "Expense Category Icons" (~680–828) | `ic_cat_food`, `ic_cat_coffee`, `ic_cat_transport`, `ic_cat_shopping`, `ic_cat_bills`, `ic_cat_health`, `ic_cat_entertainment`, `ic_cat_education`, `ic_cat_gift`, `ic_cat_home`, `ic_cat_salary`, `ic_cat_savings` |
| Tulip 4 giai đoạn | "Budget Progress" (~830–911) | `tulip_bud`, `tulip_half`, `tulip_open`, `tulip_wilted` |

Lưu ý khi chuyển: SVG dùng `stroke-linecap/linejoin`, bóng ellipse và vài phần có `transform="rotate"` (tulip héo). Kiểm tra từng icon sau khi nhập, nếu công cụ làm mất nét thì chỉnh tay trong file XML. Một số SVG dùng `fill="none"` cho nét, giữ nguyên.

Các icon nhỏ của thanh điều hướng, nút tìm kiếm, lọc, xóa, lịch, bút, chuông, tải xuống / tải lên: dùng Material Icons Rounded hoặc Lucide dạng nét tròn cho khớp phong cách. Icon "tulip" nhỏ ở chip tháng và nhãn Ngân sách: trích từ `tulip_open`, thu nhỏ.

Màu nền icon danh mục (theo ảnh thiết kế): Ăn uống hồng, Cà phê kem, Di chuyển tím, Mua sắm hồng, Hóa đơn xanh lá, Sức khỏe hồng, Giải trí tím, Tiết kiệm xanh lá; các danh mục còn lại theo lớp `bg-*` của style board.
