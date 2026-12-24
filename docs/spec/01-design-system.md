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

### Màu danh mục
Các màu `softPink`, `cream`, `leafGreen`, `lavender` ở bảng trên là màu giao diện chung, **không còn là bộ màu của danh mục**. Danh mục có bảng màu riêng:
- Bảng màu danh mục có **tối thiểu 20 màu**, khác nhau rõ về sắc (không chỉ khác độ đậm nhạt), giữ phong cách pastel của Tulibun. Giá trị mã màu cụ thể nằm trong code (`ui/theme/CategoryColors.kt`), không lặp lại ở tài liệu.
- Mỗi màu có một khóa `colorKey` ổn định (lưu trong database) và **2 tông**: tông **nhạt** làm nền icon trong ô danh mục và dòng giao dịch; tông **đậm** dùng cho thanh tiến độ, cột biểu đồ, lát biểu đồ tròn, chấm chú thích.
- Mọi nơi hiển thị màu danh mục (ô danh mục, dòng giao dịch, biểu đồ tròn Trang chủ, thanh Thống kê, thanh Ngân sách, bộ chọn màu ở Cài đặt) dùng chung bảng này.
- Khi đọc một `colorKey` không có trong bảng thì dùng màu dự phòng, tuyệt đối không để app bị crash.
- Có unit test kiểm tra mọi cặp tông đậm cách nhau đủ xa về màu (khoảng cách CIE Lab ΔE tối thiểu một ngưỡng, gợi ý 15; ngưỡng thực tế và giá trị nhỏ nhất đạt được ghi trong code hoặc báo cáo).
- Quy tắc không trùng màu giữa các danh mục và cách gán màu cho 14 danh mục mặc định: xem `02` mục 7 và `05`.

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
- **Header màn hình**: ô vuông bo 16dp 44dp chứa đầu thỏ (viền `softPink`, nền `softPinkTint`) + tiêu đề; bên phải là chip (xem bên dưới). Màn Trang chủ dùng ô thỏ + lời chào theo giờ trong ngày và một dòng phụ thay cho tiêu đề.
- **Chip tháng**: viền `softPink`, nền `softPinkTint`, chữ `deepPink`, có icon tulip nhỏ, ví dụ "Tháng 12". Bấm để chọn tháng.
- **Chip lọc**: chưa chọn nền trắng viền `border`; đang chọn nền `deepPink` chữ trắng.
- **Thẻ**: nền `milkWhite`, quy tắc ở mục 3.
- **Thanh tiến độ**: cao 8–10dp, nền `#F3E9EE`, phần đầy bo tròn; thanh của một danh mục dùng tông đậm của danh mục đó, thanh ngân sách tổng dùng `deepPink`.
- **Thẻ trạng thái / nhãn nhỏ**: ví dụ "Sắp vượt" nền hồng đậm chữ trắng, bo tròn.
- **Nút chính**: nền `deepPink`, chữ trắng Fredoka, cao 52dp, bo tròn, có icon.
- **Thanh điều hướng dưới**: nền trắng, bo góc trên lớn, 4 mục (icon nét + nhãn), tab đang chọn chữ và icon `deepPink`. Nút `+` tròn 56dp `deepPink` nổi ở giữa, nhô lên khỏi thanh, viền trắng dày, bóng hồng. Nền thanh phủ sát đáy màn hình (edge-to-edge, phủ cả vùng thanh cử chỉ / nút hệ thống), icon và nhãn nằm ngay trên vùng hệ thống, không có dải trống. Chuyển động và hành vi khi mở bàn phím: mục 4.1.
- **Dòng giao dịch**: icon danh mục trong ô bo 14dp nền tông nhạt của danh mục, tên (Nunito 700), dòng phụ `ghi chú · giờ` (inkSoft 12sp), số tiền bên phải căn phải.
- **Bàn phím số**: lưới 3 cột, phím trắng bo 16dp; hàng cuối gồm `000`, `0`, phím xóa (nền hồng nhạt).
- **Ô nhập văn bản** (`TulibunTextField`, `ui/components/`): luôn có viền nhìn thấy ngay cả khi chưa bấm vào (màu `border` / `softPink`, bo 16dp, nền `milkWhite`); khi đang nhập đổi viền sang `deepPink`; khi lỗi dùng màu lỗi của theme. Mọi ô nhập văn bản trong app dùng chung component này, trừ ô đã có thiết kế riêng trong Stitch HTML (ví dụ ô ghi chú dạng viên thuốc ở màn Thêm giao dịch, ô tìm kiếm ở Lịch sử). Ô nhập tiền trong hộp thoại dùng bàn phím số và chỉ nhận chữ số.
- **Hộp thoại** (`TulibunDialog`, `ui/components/`): nền `milkWhite`, bo 28dp, viền `border`, nút "Hủy" (chữ phụ) và nút chính `deepPink` (nút xóa dùng màu nhấn mạnh), thay cho kiểu mặc định của Material 3. Mọi hộp thoại (hạn mức, thêm / sửa danh mục, xác nhận xóa) dùng chung.

### 4.1 Thanh điều hướng: chuyển động và bàn phím
**Chuyển động** (chỉ giao diện, không đổi logic điều hướng):
1. **Viên thuốc hồng trượt**: một nền bo tròn hoàn toàn màu hồng nhạt (`softPinkTint` / `softPink`) phía sau tab đang chọn. Chỉ có MỘT viên thuốc; đổi tab thì nó trượt (cả vị trí lẫn chiều rộng) sang tab mới bằng chuyển động lò xo, hơi nảy. Icon của tab vừa chọn phóng nhẹ rồi về chỗ; màu icon và nhãn chuyển mượt (khoảng 200 ms) giữa màu thường và `deepPink`.
2. **Thỏ ló đầu**: một chú thỏ nhỏ (khoảng 30 đến 34dp, dùng lại `bunny_happy`, một biểu cảm cố định) ló đầu lên mép trên thanh, ngay trên tab đang chọn, phần dưới ẩn sau thanh. Đổi tab thì thỏ nhảy theo vòng cung (không quá 350 ms), tiếp đất hơi bẹp rồi bật lại, đầu lắc nhẹ. Khi nhảy ngang qua nút `+` thì đi phía sau nút. Lần hiển thị đầu tiên thỏ đứng sẵn đúng chỗ, không chạy hiệu ứng nhảy.
3. **Nút `+` nảy và xoay**: giữ nhấn thì thu nhỏ nhẹ; bấm thì nảy lò xo kèm xoay 90°. Việc mở màn Thêm giao dịch không được bị trễ vì hiệu ứng.

Nguyên tắc: chỉ dùng animation có sẵn của Jetpack Compose (không thêm thư viện, không Lottie); vị trí viên thuốc và thỏ tính từ kích thước đo thật của từng tab, không gõ cứng dp; bấm nhiều tab thật nhanh vẫn mượt và kết quả cuối đúng tab; tab đổi do điều hướng (ví dụ Back từ Lịch sử về Trang chủ) cũng di chuyển mượt; các hằng số chuyển động đặt thành hằng số có tên ở một chỗ (ví dụ `ui/theme/Motion.kt`); tôn trọng cài đặt tắt hiệu ứng của hệ thống (khi tắt thì không treo, tab vẫn chọn đúng); giữ nguyên thông tin trợ năng (contentDescription, trạng thái được chọn, vai trò tab).

**Bàn phím và inset hệ thống:**
- Thanh điều hướng luôn nằm ở đáy màn hình. Khi bàn phím hệ thống mở, bàn phím phủ lên trên thanh (thanh nằm sau bàn phím), thanh **không** bị đẩy lên.
- Ô đang nhập luôn nhìn thấy, nằm ngay trên bàn phím, không bị bàn phím hay thanh che; nội dung màn hình tự cuộn để làm được điều đó. Với hộp thoại có ô nhập, cả hộp thoại kể cả nút Hủy / Lưu phải nhìn thấy khi bàn phím mở.
- Inset của bàn phím chỉ áp dụng cho vùng nội dung, không áp dụng cho thanh điều hướng.

## 5. Asset (thỏ, tulip, icon)


Tất cả đã vẽ sẵn bằng SVG nằm trong `tulibun_style_board.html`. **Không vẽ lại.** Trích ra rồi đổi sang VectorDrawable (Android Studio: *New > Vector Asset > Local file* hoặc công cụ svg2vector).

| Asset | Vị trí trong HTML | Tên file đề xuất |
|---|---|---|
| Thỏ vui / bình thường / lo lắng / buồn | mục "Mascot Expressions" (dòng ~441–590) | `bunny_happy`, `bunny_neutral`, `bunny_worried`, `bunny_sad` |
| Icon ứng dụng | "App Launcher Icon" (~595–635) | adaptive icon, nền `softPink`; toàn bộ hình thỏ (tai, mặt, má, tulip) nằm gọn trong hình tròn 66dp ở giữa canvas 108dp (vùng an toàn, chừa lề), có lớp monochrome tùy chọn cho icon theo chủ đề |
| 12 icon danh mục | "Expense Category Icons" (~680–828) | `ic_cat_food`, `ic_cat_coffee`, `ic_cat_transport`, `ic_cat_shopping`, `ic_cat_bills`, `ic_cat_health`, `ic_cat_entertainment`, `ic_cat_education`, `ic_cat_gift`, `ic_cat_home`, `ic_cat_salary`, `ic_cat_savings` |
| Tulip 4 giai đoạn | "Budget Progress" (~830–911) | `tulip_bud`, `tulip_half`, `tulip_open`, `tulip_wilted` |

Lưu ý khi chuyển: SVG dùng `stroke-linecap/linejoin`, bóng ellipse và vài phần có `transform="rotate"` (tulip héo). Kiểm tra từng icon sau khi nhập, nếu công cụ làm mất nét thì chỉnh tay trong file XML. Một số SVG dùng `fill="none"` cho nét, giữ nguyên.

Các icon nhỏ của thanh điều hướng, nút tìm kiếm, lọc, xóa, lịch, bút, chuông, tải xuống / tải lên: dùng Material Icons Rounded hoặc Lucide dạng nét tròn cho khớp phong cách. Icon "tulip" nhỏ ở chip tháng và nhãn Ngân sách: trích từ `tulip_open`, thu nhỏ.

**Splash lúc khởi động** (Android 12 trở lên): dùng một drawable riêng (ví dụ `res/drawable/splash_icon.xml`), không dùng thẳng lớp foreground của icon ứng dụng. Hình thỏ phải nằm gọn trong hình tròn che: canvas 240dp và hình tròn 160dp khi có nền icon; canvas 288dp và hình tròn 192dp khi không có nền icon. Nền splash dùng màu kem / hồng nhạt của theme. Cấu hình theo cách dự án đang dùng (theme platform hoặc thư viện splash đã có), không thêm thư viện mới nếu chưa hỏi.

Màu nền icon danh mục lấy theo bảng màu danh mục (mục 1, "Màu danh mục"), mỗi danh mục một màu riêng; không còn quy ước 4 màu cũ.
