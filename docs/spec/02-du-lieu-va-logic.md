# 02 — Dữ liệu và logic

## 1. Cơ sở dữ liệu (Room)
Số tiền lưu `Long` (VNĐ nguyên). Thời gian lưu `Long` (epoch millis) theo múi giờ máy.

**Category**
| Cột | Kiểu | Ghi chú |
|---|---|---|
| id | Long, PK tự tăng | |
| name | String | "Ăn uống"… |
| iconKey | String | khóa icon, ví dụ `food` |
| colorKey | String | khóa màu trong bảng màu danh mục (tối thiểu 20 màu, xem `01` mục 1); duy nhất giữa các danh mục đang hiển thị |
| type | String | `EXPENSE` hoặc `INCOME` |
| sortOrder | Int | thứ tự hiển thị |
| isArchived | Boolean | ẩn thay vì xóa để giữ lịch sử |

**Transaction**
| Cột | Kiểu | Ghi chú |
|---|---|---|
| id | Long, PK tự tăng | |
| type | String | `EXPENSE` / `INCOME` |
| amount | Long | luôn dương, dấu lấy theo `type` |
| categoryId | Long, FK | |
| note | String? | ghi chú tùy chọn |
| occurredAt | Long | ngày giờ phát sinh (mặc định hiện tại, cho phép chọn ngày) |
| createdAt, updatedAt | Long | |

**Budget**
| Cột | Kiểu | Ghi chú |
|---|---|---|
| id | Long, PK | |
| month | String | `yyyy-MM` |
| categoryId | Long? | `null` = ngân sách tổng của tháng |
| limitAmount | Long | |

Ràng buộc duy nhất `(month, categoryId)`.

Quy tắc bảo vệ dữ liệu (chi tiết ở `08`, mục G): bật `exportSchema = true`, **cấm** `fallbackToDestructiveMigration()`, mỗi lần đổi bảng phải có `Migration` kèm test.

Cài đặt (DataStore): `reminderEnabled` (mặc định bật), `reminderTime` (mặc định 20:00), `seededDefaults` (đã tạo danh mục mặc định chưa).

## 2. Danh mục mặc định (tạo lần chạy đầu)
Chi tiêu: Ăn uống, Cà phê, Di chuyển, Mua sắm, Hóa đơn, Sức khỏe, Giải trí, Tiết kiệm (8 ô trong thiết kế) rồi Giáo dục, Quà tặng, Nhà cửa (cuộn thêm). Thu nhập: Lương, Quà tặng, Khác (dùng icon salary, gift, và icon chung).

Icon theo khóa: `food, coffee, transport, shopping, bills, health, entertainment, education, gift, home, salary, savings` (12 icon của style board).

Màu: mỗi trong 14 danh mục mặc định có **một màu riêng, không cái nào trùng**. Bảng gán chính thức nằm trong `data/seed/DefaultCategories.kt`. Gán ban đầu (theo sắc): Ăn uống cam đào; Cà phê nâu be; Di chuyển xanh dương; Mua sắm hồng; Hóa đơn xanh lá; Sức khỏe đỏ san hô; Giải trí tím lavender; Tiết kiệm vàng; Giáo dục xanh ngọc; Quà tặng (chi) hồng tím; Nhà cửa xanh rêu; Lương xanh da trời nhạt; Quà tặng (thu) chàm; Khác xám xanh. Danh mục mặc định chỉ được tạo (seed) ở lần cài đầu.

## 3. Các phép tính (làm trong repository, kiểm thử bằng unit test)
- **Tổng chi tháng**: tổng `amount` của giao dịch `EXPENSE` trong tháng.
- **Tổng thu tháng**: tương tự với `INCOME`.
- **Số dư tháng** = thu − chi.
- **So với tháng trước**: `(chiTháng − chiThángTrước) / chiThángTrước`. Giảm thì hiện chip xanh với mũi tên xuống ("-12,5%"), tăng thì chip hồng với mũi tên lên. Nếu tháng trước bằng 0 thì ẩn chip.
- **Tiết kiệm so với tháng trước** = `chiThángTrước − chiTháng`, chỉ hiển thị khi dương.
- **Chi theo tuần**: chia tháng thành các tuần: Tuần 1 = ngày 1–7, Tuần 2 = 8–14, Tuần 3 = 15–21, Tuần 4 = 22 đến hết tháng.
- **Danh mục chi nhiều nhất**: nhóm theo danh mục, sắp giảm dần, tỉ lệ % trên tổng chi (làm tròn số nguyên, tổng hiển thị có thể lệch 1%, chấp nhận). Hiện tối đa 5 dòng.
- **Ngân sách còn lại** = `limit − đã chi`. Tỉ lệ dùng = `đã chi / limit` (có thể lớn hơn 100%).
- **Kế thừa ngân sách**: nếu tháng đang xem chưa đặt ngân sách mà tháng trước có, tự sao chép sang tháng mới khi mở màn Ngân sách lần đầu của tháng đó.

## 4. Trạng thái ngân sách (một hàm dùng chung cho cả thẻ tổng và từng danh mục)
Các ngưỡng là đề xuất, đặt thành hằng số để dễ chỉnh:

| Tỉ lệ đã dùng | Trạng thái | Nhãn | Thỏ |
|---|---|---|---|
| dưới 70% | Ổn | (không nhãn) | không hiện (ở thẻ tổng hiện thỏ vui) |
| 70% đến dưới 90% | Chú ý | (không nhãn) | không hiện (thẻ tổng hiện thỏ bình thường) |
| 90% đến 100% | Sắp vượt | "Sắp vượt" | thỏ lo lắng |
| trên 100% | Đã vượt | "Đã vượt" | thỏ buồn |

Dòng danh mục ở trạng thái Sắp vượt / Đã vượt có viền `deepPink` (như dòng "Mua sắm 91%" trong thiết kế).

## 5. Tulip theo mức còn lại của ngân sách tổng
Tulip nở dần khi còn nhiều ngân sách (đại diện cho tiết kiệm). Tính theo phần trăm **còn lại**:

| Còn lại | Tulip |
|---|---|
| từ 50% trở lên | nở rộ (`tulip_open`) |
| từ 20% đến dưới 50% | nở một nửa (`tulip_half`) |
| dưới 20% đến 0% | nụ (`tulip_bud`) |
| đã vượt | héo (`tulip_wilted`) |
| chưa đặt ngân sách | nụ, mờ |

## 6. Định dạng CSV
Mã hóa UTF-8 có BOM (để Excel đọc đúng tiếng Việt), phân cách dấu phẩy, ô có dấu phẩy hoặc xuống dòng thì đặt trong dấu nháy kép.

Dòng đầu (header): `ngay,gio,loai,danh_muc,so_tien,ghi_chu`
- `ngay`: `yyyy-MM-dd`, `gio`: `HH:mm`
- `loai`: `chi` hoặc `thu`
- `danh_muc`: tên danh mục (khi nhập, danh mục chưa có sẽ được tạo mới theo `loai`, màu gán theo mục 7)
- `so_tien`: số nguyên dương, không có dấu ngăn
- File xuất tên `tulibun_backup_yyyyMMdd.csv`

Khôi phục: bỏ qua dòng lỗi và đếm số dòng lỗi để báo; bỏ qua dòng trùng hoàn toàn (cùng ngày, giờ, loại, danh mục, số tiền, ghi chú) với dữ liệu đã có. Ngân sách không nằm trong CSV bản 1.0.

## 7. Quy tắc màu danh mục
- Không có hai danh mục **đang hiển thị** (`isArchived = false`), tính chung cả Chi tiêu và Thu nhập, cùng `colorKey`. Danh mục đã ẩn không giữ màu.
- Hàm kiểm tra đặt trong `domain/` (thuần Kotlin, ví dụ `CategoryColorRules.kt`) kèm unit test; hàm trả về danh mục đang dùng màu đó (nếu có) để giao diện nêu đúng tên trong thông báo. Giao diện chỉ gọi lại, không tự kiểm tra.
- **Thêm danh mục**: màu chọn sẵn là màu trống đầu tiên trong bảng. Hết màu trống thì thông báo "Đã dùng hết màu, hãy ẩn hoặc đổi màu một danh mục khác trước" và không cho tạo.
- **Sửa danh mục**: chọn lại đúng màu hiện tại của chính nó thì hợp lệ; chọn màu của danh mục khác thì từ chối kèm thông báo nêu tên danh mục đó (xem `05`).
- **Bỏ ẩn** danh mục (nếu có chức năng này): phải kiểm tra trùng màu lúc bỏ ẩn.
- **Nhập CSV** tạo danh mục mới: gán màu trống đầu tiên; hết màu trống thì dừng và hỏi người dùng cách xử lý, không gán màu trùng.
- Đổi màu danh mục chỉ là đổi chuỗi `colorKey`, không đổi cấu trúc bảng, nên không cần nâng version database hay `Migration`.
