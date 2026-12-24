# 06 — Kế hoạch xây dựng và xuất APK

Làm theo giai đoạn nhỏ, mỗi giai đoạn chạy được trước khi sang giai đoạn sau, xong là commit. Mỗi giai đoạn có prompt mẫu để dán cho AI viết code.

## Giai đoạn 0 — Chuẩn bị repo và môi trường (bạn tự làm)
Bố trí tài liệu trong repo như sau (cấu trúc mã nguồn đầy đủ xem `07-cau-truc-du-an.md`):
```
docs/
├── spec/                       ← các file md 00 đến 09
└── design/
    ├── tulibun_style_board.html   ← nguồn của SVG thỏ, icon, tulip, mã màu
    └── stitch/                    ← HTML xuất từ Stitch của từng màn + ảnh chụp cùng tên
        ├── home-empty.html / .png
        ├── add-transaction.html / .png
        ├── history.html / .png
        ├── stats.html / .png
        ├── budget.html / .png
        └── settings.html / .png
```
Nếu Stitch có thêm màn Trang chủ có dữ liệu hoặc màn quản lý danh mục, thêm vào cùng thư mục (`home.html`, `categories.html`).

Môi trường: cài Android Studio bản mới; chuẩn bị điện thoại thật bật *Gỡ lỗi USB* (hoặc một máy ảo).

Bảo mật (làm **trước khi commit lần đầu**, mẫu ở `09`):
1. Tạo repo GitHub ở chế độ **Private**.
2. Chép vào thư mục gốc repo: `.gitignore`, `keystore.properties.example`, `AGENTS.md` (có sẵn trong thư mục `repo-root/`).
3. Chạy `git status` kiểm tra không có file nhạy cảm trước khi `git add`.

Công cụ AI code: nên dùng loại đọc và ghi thẳng vào thư mục repo (Claude Code, Cursor...). Nếu dùng AI chỉ chat thì mỗi cuộc trò chuyện phải đính kèm lại các file cần cho giai đoạn đó.

## Nguồn thiết kế và thứ tự ưu tiên
Khi các nguồn khác nhau, theo thứ tự này:
1. **HTML xuất từ Stitch** (`docs/design/stitch/*.html`): lấy số đo, màu, cỡ chữ, bo góc, khoảng cách, bố cục chính xác. HTML là web (Tailwind / CSS), **không sao chép** sang Compose mà đọc để lấy thông số rồi viết lại. Khung 360 rộng thì 1px bằng 1dp.
2. **Ảnh chụp** cùng tên: để đối chiếu bằng mắt.
3. **`tulibun_style_board.html`**: asset SVG (thỏ, icon, tulip) và bảng màu gốc.
4. **File spec md (00 đến 09)**: hành vi, dữ liệu, logic, các quy tắc không nhìn thấy được trên ảnh.

Chỗ nào HTML khác spec về giao diện thì theo HTML và báo cho bạn biết; chỗ nào khác về hành vi và dữ liệu thì theo spec.

## Prompt mở đầu (dán một lần ở đầu cuộc trò chuyện)
```
Bạn là lập trình viên Android. Hãy xây dựng app chi tiêu cá nhân "Tulibun" bằng Kotlin + Jetpack Compose (Material 3) + Room, theo bộ tài liệu trong docs/spec/ (00 đến 09). Bắt buộc đọc và tuân thủ docs/spec/08-quy-tac-cho-ai.md trước khi viết code; nếu một yêu cầu xung đột với quy tắc đó thì dừng lại và hỏi tôi.

Nguồn thiết kế: các file HTML xuất từ Stitch trong docs/design/stitch/ (lấy số đo, màu, bố cục, khoảng cách chính xác từ đây rồi viết lại bằng Jetpack Compose, không sao chép HTML) và ảnh chụp cùng tên để đối chiếu bằng mắt. Asset thỏ, icon, tulip lấy từ docs/design/tulibun_style_board.html. Khi HTML và spec mâu thuẫn về giao diện thì theo HTML và báo cho tôi biết.

Tổ chức mã nguồn đúng theo docs/spec/07-cau-truc-du-an.md. Làm theo từng giai đoạn tôi giao, mỗi lần chỉ làm đúng giai đoạn đó, code phải biên dịch và chạy được. Không tự thêm tính năng ngoài tài liệu. Trả lời bằng tiếng Việt, ghi rõ đường dẫn từng file khi tạo hoặc sửa.
```

## Giai đoạn 1 — Khung dự án và giao diện nền
Việc làm:
1. Đọc các file HTML Stitch, lập bảng đối chiếu màu, font, cỡ chữ, bo góc với `01-design-system.md`, nêu các chỗ chênh lệch **trước khi viết code** (bạn quyết, rồi mới theo).
2. Tạo dự án Android Studio (Compose, minSdk 26) theo cấu trúc ở `07`.
3. Cấu hình token màu / font / hình khối (`01`), bỏ font vào `res/font/`.
4. Chuyển SVG thành VectorDrawable: thỏ 4 biểu cảm, 12 icon danh mục, 4 tulip, icon ứng dụng.
5. Dựng component dùng chung và thanh điều hướng dưới có nút `+`. Các màn chỉ là khung trống có tiêu đề.

Kiểm tra: chạy được, chuyển tab được, màu / font / bo góc giống HTML và ảnh thiết kế; icon và thỏ không bị mất nét.
```
Thực hiện giai đoạn 1 theo file 06 và 01: đối chiếu thiết kế với spec trước (liệt kê chênh lệch), rồi dựng khung dự án, theme, asset, component dùng chung, thanh điều hướng. Chưa làm dữ liệu.
```

## Giai đoạn 2 — Dữ liệu
Việc làm: Room (Category, Transaction, Budget), DAO, repository, danh mục mặc định, DataStore, các phép tính trong `02` đặt trong `domain/`, kèm unit test cho phần trăm, tuần, trạng thái ngân sách, tulip, định dạng tiền.
Kiểm tra: unit test chạy qua.
```
Thực hiện giai đoạn 2 theo file 02: cơ sở dữ liệu, repository, các phép tính trong domain/ và unit test.
```

## Giai đoạn 3 — Thêm giao dịch, Trang chủ, Lịch sử
Việc làm: màn Thêm giao dịch (kể cả chế độ sửa), Trang chủ có dữ liệu và trạng thái trống, Lịch sử có tìm kiếm / lọc / xóa hoàn tác (`03`). Màn nào có HTML riêng thì theo HTML đó.
Kiểm tra: thêm một giao dịch trong dưới 3 giây, hiện lên Trang chủ và Lịch sử, sửa và xóa được.
```
Thực hiện giai đoạn 3 theo file 03: Thêm giao dịch, Trang chủ, Lịch sử, đối chiếu với HTML Stitch tương ứng.
```

## Giai đoạn 4 — Thống kê và Ngân sách
Việc làm: hai màn trong `04`, biểu đồ cột tự vẽ, đặt / sửa ngân sách, trạng thái Sắp vượt / Đã vượt kèm thỏ, tulip.
Kiểm tra: số liệu khớp dữ liệu thật; thử đặt ngân sách nhỏ để thấy các trạng thái cảnh báo.
```
Thực hiện giai đoạn 4 theo file 04: Thống kê và Ngân sách, đối chiếu với HTML Stitch tương ứng.
```

## Giai đoạn 5 — Cài đặt, danh mục, sao lưu, nhắc nhở
Việc làm: màn Cài đặt, quản lý danh mục, xuất / nhập CSV, nhắc nhở hằng ngày (`05`).
Kiểm tra: xuất CSV rồi nhập lại vào app đã xóa dữ liệu thì giữ nguyên; thông báo tới đúng giờ (thử đặt giờ gần).
```
Thực hiện giai đoạn 5 theo file 05: Cài đặt, danh mục, CSV, nhắc nhở.
```

## Giai đoạn 6 — Hoàn thiện và xuất APK
Việc làm: đặt tên và icon ứng dụng, kiểm tra các trạng thái trống và lỗi, thử trên máy thật (nhiều cỡ màn hình, chữ lớn), tối ưu cuộn danh sách, xuất APK.

### Xuất APK để cài vào điện thoại
Cách nhanh (APK debug, đủ dùng cá nhân): trong thư mục dự án chạy `./gradlew assembleDebug`, file ra ở `app/build/outputs/apk/debug/app-debug.apk`.

Cách nên dùng nếu dùng lâu dài (APK release có ký):
1. Android Studio: *Build > Generate Signed App Bundle / APK > APK*, tạo keystore mới.
2. **Giữ kỹ file keystore và mật khẩu, không đưa lên repo.** Cất keystore ngoài thư mục dự án, mật khẩu ghi trong `keystore.properties` (đã bị `.gitignore`), cấu hình ký đọc từ file đó (mẫu ở `09`, quy tắc E ở `08`). Mất keystore thì lần cập nhật sau không cài đè được, phải gỡ app (mất dữ liệu nếu chưa sao lưu CSV).
3. Chọn bản `release`, lấy file `app-release.apk`.

Cài vào điện thoại: chép file APK vào máy, mở lên, cho phép "cài từ nguồn không xác định" cho ứng dụng quản lý file khi máy hỏi.

```
Thực hiện giai đoạn 6 theo file 06: hoàn thiện, icon, kiểm tra các trạng thái, và hướng dẫn xuất APK release có ký.
```

## Giai đoạn 7 — Tinh chỉnh giao diện (sau khi app đã chạy)
Sau giai đoạn 5, app chạy được trên Android Studio. Các lỗi và cải tiến giao diện phát hiện khi chạy thử được giao cho AI theo từng vòng nhỏ, mỗi vòng một prompt. Spec được cập nhật ngay sau mỗi vòng để luôn khớp với mã nguồn.

Cách chạy thử khi chưa xuất APK: chạy từ Android Studio (nút Run) trên máy ảo hoặc điện thoại qua USB. Bản debug trên điện thoại chỉ là bản thử, dữ liệu có thể xóa. Sau khi đổi dữ liệu mặc định (seed) như màu danh mục, hãy gỡ app hoặc xóa dữ liệu ứng dụng rồi chạy lại, nếu không dữ liệu cũ vẫn giữ giá trị cũ.

Các vòng tinh chỉnh:
1. **Điều hướng và icon**: nút quay lại ở Lịch sử; chuyển tab từ màn Thêm giao dịch sang mọi tab (kể cả Trang chủ); thanh điều hướng sát đáy; icon ứng dụng và splash nằm trong vùng an toàn. Xem `01` (mục 4, mục 5), `03`.
2. **Ô nhập và dữ liệu**: ô nhập luôn có viền, hộp thoại dùng chung; bàn phím không đẩy thanh điều hướng; mỗi danh mục một màu riêng và Cài đặt chặn trùng màu; xóa giao dịch có xác nhận. Xem `01`, `02` mục 7, `03` mục 4, `04`, `05`.
3. **Hiệu ứng thanh điều hướng**: viên thuốc hồng trượt, thỏ ló đầu, nút + nảy xoay. Xem `01` mục 4.1.

Mẫu một prompt tinh chỉnh: (1) phạm vi, chỉ làm đúng các việc nêu; (2) các file spec cần đọc; (3) với mỗi việc: thực tế (cách tái hiện), mong muốn, nguyên nhân gợi ý (không coi là chắc chắn, phải đọc code và chạy thử để xác minh); (4) danh sách kiểm tra chạy thử; (5) ràng buộc (`08`, không commit, không thêm thư viện, không sửa `docs/`); (6) nội dung báo cáo cuối, gồm danh sách các câu trong spec đã lỗi thời để cập nhật.

## Quy trình git cho mỗi giai đoạn
- **AI không tự commit và không tự push** (quy tắc D ở `08`): AI đề xuất danh sách file và tên commit, bạn tự chạy lệnh. Trước khi `git add` luôn chạy `git status`, không dùng `git add .` khi chưa xem.
- Làm trên nhánh riêng (`stage-1-skeleton`, `stage-2-data`...) hoặc ít nhất commit riêng cho từng giai đoạn, ví dụ `feat: giai đoạn 2 - cơ sở dữ liệu Room và logic ngân sách`.
- Trước mỗi lần commit chạy bộ lệnh kiểm tra ở mục 7 của `09`.
- Chạy thử trên máy trước khi commit; lỗi thì quay lại commit trước được.
- Gắn tag khi có bản dùng được (`v1.0`).

## Lưu ý chung cho AI viết code
- Tuân thủ `08-quy-tac-cho-ai.md`. Cuối mỗi giai đoạn AI chạy danh sách kiểm tra ở mục J của file đó và báo kết quả từng mục.
- Mọi chuỗi hiển thị bằng tiếng Việt, đặt trong `strings.xml`.
- Không dùng mạng (không quyền `INTERNET`), không xin quyền thừa (chỉ có `POST_NOTIFICATIONS`).
- Không ghi cứng mật khẩu, khóa, token; không đưa file nhạy cảm lên GitHub.
- Số tiền luôn xử lý bằng `Long`, không dùng số thực.
- Chỗ nào tài liệu chưa nói rõ thì chọn phương án đơn giản nhất và ghi chú lại, không hỏi dài dòng.
