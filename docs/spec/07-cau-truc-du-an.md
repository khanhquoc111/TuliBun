# 07 — Cấu trúc dự án

Chia theo **tầng dữ liệu** và **từng màn hình**, đủ gọn cho app cá nhân (không dùng Hilt, không chia nhiều module).

## 1. Cây thư mục
```
tulibun/                                  ← thư mục gốc repo
├── docs/
│   ├── spec/                             ← các file md 00 đến 09
│   └── design/
│       ├── tulibun_style_board.html      ← nguồn SVG thỏ, icon, tulip, bảng màu
│       └── stitch/                       ← HTML xuất từ Stitch + ảnh chụp từng màn
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/tulibun/app/
│       │   │   ├── TulibunApp.kt                 ← Application: khởi tạo database, repository, kênh thông báo
│       │   │   ├── MainActivity.kt               ← setContent + NavHost
│       │   │   │
│       │   │   ├── data/
│       │   │   │   ├── db/
│       │   │   │   │   ├── TulibunDatabase.kt
│       │   │   │   │   ├── entity/               ← CategoryEntity, TransactionEntity, BudgetEntity
│       │   │   │   │   └── dao/                  ← CategoryDao, TransactionDao, BudgetDao
│       │   │   │   ├── repository/               ← TransactionRepository, CategoryRepository, BudgetRepository
│       │   │   │   ├── prefs/SettingsStore.kt    ← DataStore (nhắc nhở, giờ nhắc)
│       │   │   │   ├── csv/CsvBackup.kt          ← xuất / nhập CSV
│       │   │   │   └── seed/DefaultCategories.kt ← danh mục mặc định
│       │   │   │
│       │   │   ├── domain/                       ← logic thuần Kotlin, không import Android
│       │   │   │   ├── model/                    ← Transaction, Category, Budget, TransactionType
│       │   │   │   ├── BudgetStatus.kt           ← Ổn / Chú ý / Sắp vượt / Đã vượt
│       │   │   │   ├── TulipStage.kt             ← tulip theo mức còn lại
│       │   │   │   ├── WeekBuckets.kt            ← chia tuần trong tháng
│       │   │   │   ├── MonthStats.kt             ← tổng chi, so tháng trước, top danh mục
│       │   │   │   └── CategoryColorRules.kt ← không cho trùng màu danh mục
│       │   │   │
│       │   │   ├── ui/
│       │   │   │   ├── theme/                    ← Color.kt, Type.kt, Shape.kt, Theme.kt, CategoryColors.kt, Motion.kt
│       │   │   │   ├── components/               ← dùng chung từ hai màn trở lên
│       │   │   │   │   ├── TulibunHeader.kt
│       │   │   │   │   ├── MonthChip.kt
│       │   │   │   │   ├── FilterChip.kt
│       │   │   │   │   ├── SoftCard.kt
│       │   │   │   │   ├── ProgressBar.kt
│       │   │   │   │   ├── TransactionRow.kt
│       │   │   │   │   ├── CategoryTile.kt
│       │   │   │   │   ├── NumberPad.kt
│       │   │   │   │   ├── BunnyImage.kt         ← chọn thỏ theo biểu cảm
│       │   │   │   │   ├── BottomNavBar.kt       ← 4 tab + nút +, viên thuốc trượt, nút + nảy xoay
│       │   │   │   │   ├── BunnyPeek.kt          ← thỏ ló đầu nhảy theo tab
│       │   │   │   │   ├── TulibunTextField.kt   ← ô nhập luôn có viền
│       │   │   │   │   └── TulibunDialog.kt      ← hộp thoại dùng chung
│       │   │   │   ├── navigation/               ← Routes.kt, AppNavHost.kt
│       │   │   │   ├── home/                     ← HomeScreen.kt, HomeViewModel.kt
│       │   │   │   ├── addtransaction/           ← AddTransactionScreen.kt, AddTransactionViewModel.kt
│       │   │   │   ├── history/                  ← HistoryScreen.kt, HistoryViewModel.kt
│       │   │   │   ├── stats/                    ← StatsScreen.kt, StatsViewModel.kt, WeeklyBarChart.kt
│       │   │   │   ├── budget/                   ← BudgetScreen.kt, BudgetViewModel.kt
│       │   │   │   └── settings/                 ← SettingsScreen.kt, CategoryManageScreen.kt, SettingsViewModel.kt
│       │   │   │
│       │   │   ├── reminder/                     ← ReminderWorker.kt, ReminderScheduler.kt
│       │   │   └── util/                         ← MoneyFormat.kt, DateFormat.kt
│       │   │
│       │   └── res/
│       │       ├── drawable/                     ← VectorDrawable: bunny_*, ic_cat_*, tulip_*
│       │       ├── font/                         ← fredoka_*.ttf, nunito_*.ttf
│       │       ├── mipmap-anydpi-v26/            ← icon ứng dụng (adaptive)
│       │       └── values/                       ← strings.xml, themes.xml
│       │
│       ├── test/java/com/tulibun/app/            ← unit test cho domain/ và util/
│       │   ├── domain/BudgetStatusTest.kt
│       │   ├── domain/WeekBucketsTest.kt
│       │   └── util/MoneyFormatTest.kt
│       └── androidTest/                          ← (tùy chọn) test Room trên máy
│
├── gradle/libs.versions.toml                     ← khai báo phiên bản thư viện một chỗ
├── build.gradle.kts
├── settings.gradle.kts
├── AGENTS.md                                     ← tóm tắt quy tắc cho AI (mẫu ở 09)
├── .gitignore                                    ← mẫu ở 09
├── keystore.properties.example                   ← mẫu, chỉ có giá trị giả, được commit
└── README.md

(Trên máy bạn còn có `keystore.properties` và `local.properties` ở thư mục gốc, nhưng hai file này
 bị `.gitignore` loại, không bao giờ lên GitHub. Keystore `.jks` cất ngoài thư mục dự án.)
```

## 2. Quy ước
- **Mỗi màn hình một thư mục** trong `ui/`, gồm `Screen` (giao diện) và `ViewModel` (dữ liệu, trạng thái). Giao diện không gọi thẳng database, chỉ nói chuyện với ViewModel.
- **`domain/` không import gì của Android**, test bằng JUnit thường rất nhanh. Các phép tính ở `02` đặt ở đây.
- **`components/`** chỉ chứa thứ dùng từ hai màn trở lên; thứ chỉ một màn dùng thì để trong thư mục màn đó.
- Ô nhập văn bản và hộp thoại luôn dùng `TulibunTextField` / `TulibunDialog`, không tự dựng lại ở từng màn.
- Xử lý inset của bàn phím (`imePadding`) chỉ đặt ở vùng nội dung, không đặt ở `BottomNavBar` (`01` mục 4.1).
- **Dòng phụ thuộc đi một chiều:** `ui` gọi `domain` và `data`; `data` không biết gì về `ui`.
- Mỗi ViewModel phơi ra **một** `StateFlow<UiState>` (trạng thái màn hình), giao diện chỉ đọc và gửi sự kiện lên.
- Chuỗi hiển thị nằm trong `strings.xml`; mã màu, cỡ chữ chỉ nằm trong `ui/theme/`.
- Mật khẩu, khóa, token không bao giờ nằm trong mã nguồn; bí mật chỉ ở `keystore.properties` / `local.properties` (xem `08` mục B, `09`).
- Tên: lớp `PascalCase`, hàm và biến `camelCase`, file VectorDrawable `snake_case` (`bunny_happy.xml`).

## 3. Spec nào nằm ở đâu trong mã nguồn
| Nội dung spec | Vị trí mã nguồn |
|---|---|
| `01` màu, font, hình khối | `ui/theme/`, `res/font/` |
| `01` component dùng chung | `ui/components/` |
| `01` asset thỏ, icon, tulip | `res/drawable/` |
| `02` bảng dữ liệu | `data/db/entity/`, `data/db/dao/` |
| `02` danh mục mặc định | `data/seed/DefaultCategories.kt` |
| `02` phép tính, ngưỡng, tulip | `domain/` |
| `02` định dạng CSV; `05` sao lưu | `data/csv/CsvBackup.kt` |
| `03` Trang chủ, Thêm giao dịch, Lịch sử | `ui/home/`, `ui/addtransaction/`, `ui/history/` |
| `04` Thống kê, Ngân sách | `ui/stats/`, `ui/budget/` |
| `05` Cài đặt, quản lý danh mục | `ui/settings/` |
| `05` nhắc nhở hằng ngày | `reminder/` |
| `01` bảng màu danh mục | `ui/theme/CategoryColors.kt` |
| `01` ô nhập, hộp thoại dùng chung | `ui/components/TulibunTextField.kt`, `TulibunDialog.kt` |
| `01` mục 4.1 chuyển động thanh điều hướng | `ui/components/BottomNavBar.kt`, `BunnyPeek.kt`, `ui/theme/Motion.kt` |
| `02` mục 7 quy tắc màu danh mục | `domain/CategoryColorRules.kt` |
| `08` quy tắc cho AI | áp dụng cho toàn bộ mã nguồn; tóm tắt ở `AGENTS.md` |
| `09` mẫu cấu hình | `.gitignore`, `keystore.properties.example`, `app/build.gradle.kts`, `AndroidManifest.xml` |

## 4. Thư viện cần (khai báo trong `libs.versions.toml`)
- Compose BOM, Material 3, `activity-compose`, `navigation-compose`
- `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`
- Room (`room-runtime`, `room-ktx`, trình biên dịch `ksp`)
- `datastore-preferences`
- `work-runtime-ktx` (nhắc nhở)
- Test: `junit`, `kotlinx-coroutines-test`

Không thêm thư viện biểu đồ, thư viện tải ảnh hay thư viện mạng.

## 5. Quyền trong `AndroidManifest.xml`
Manifest của app chỉ khai báo `POST_NOTIFICATIONS`. **Không** khai báo `INTERNET`, và `INTERNET` không được xuất hiện trong manifest đã gộp. Các quyền thông thường do WorkManager tự thêm khi gộp manifest (`WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`) được chấp nhận. Đặt `android:allowBackup="false"`, và chỉ `MainActivity` được `android:exported="true"` (xem `08` mục F, mẫu ở `09`). Sao lưu CSV dùng Storage Access Framework nên không cần quyền lưu trữ.
