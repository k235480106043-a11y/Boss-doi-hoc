# Boss Đòi Học

Ứng dụng Android hoàn toàn **offline** được xây dựng bằng **Kotlin** và **Jetpack Compose (Material 3)** — kết hợp trò chơi học từ vựng tiếng Trung từ **HSK 1 đến HSK 5** với mô hình nuôi thú cưng ảo đáng yêu.

## 1. Ý tưởng & Mục tiêu

Việc học từ vựng ngoại ngữ dễ gây nhàm chán nếu thiếu động lực duy trì hằng ngày. **Boss Đòi Học** biến mỗi bài ôn từ vựng thành một nhiệm vụ nuôi thú cưng: bạn học càng chăm, Boss càng no, càng vui, mở khóa thêm phụ kiện, đồ trang trí phòng và tiến hóa lên cấp Hoàng Gia.

## 2. Hệ thống từ vựng HSK 1–5

Ứng dụng tích hợp sẵn **150 từ vựng tiếng Trung chuẩn từ HSK 1 đến HSK 5** trong `VocabData.kt`, hoàn toàn không cần kết nối mạng:

- **5 cấp độ:** HSK 1, HSK 2, HSK 3, HSK 4, HSK 5 (**30 từ/cấp độ**).
- **5 chủ đề trong mỗi cấp độ (6 từ/chủ đề):**
  1. Giao tiếp
  2. Đời sống
  3. Học tập & Công việc
  4. Cảm xúc & Tính cách
  5. Xã hội & Tự nhiên
- Mỗi từ gồm đầy đủ: `id`, `hanzi`, `pinyin`, `meaning` (tiếng Việt), `hskLevel`, `topic`.

## 3. Các tính năng chính

- **Chọn thú cưng lần đầu (Onboarding):** Chọn nuôi **Mèo** hoặc **Chó**, đặt tên cho Boss và chọn cấp độ HSK mặc định. Vừa vào màn hình chính lần đầu, Boss ở trạng thái đói (35%) để nhắc người chơi đi học kiếm xu.
- **Phòng của Boss (Màn hình chính):**
  - Toàn bộ thú cưng, 4 biểu cảm (*Vui vẻ, Bình thường, Đói bụng, Dỗi*), quần áo/phụ kiện và đồ trang trí phòng được vẽ trực tiếp bằng **Jetpack Compose Canvas**, không phụ thuộc ảnh rời bên ngoài.
  - Tự động giảm độ no theo thời gian dựa trên mốc học/cho ăn gần nhất; nếu quá 12 giờ chưa học hoặc độ no < 30%, Boss chuyển sang Đói hoặc Dỗi.
  - Bộ chọn nhanh cấp độ học (**HSK 1 → HSK 5 / Trộn tất cả**) ngay trên màn hình chính.
- **Tiến hóa theo số từ đã thuộc:**
  - **Cấp 1 (0–19 từ):** Mèo con / Chó con.
  - **Cấp 2 (20–49 từ):** Mèo lớn / Chó lớn.
  - **Cấp 3 (từ 50 từ trở lên):** Mèo Hoàng Gia / Chó Hoàng Gia (có vương miện vàng & hào quang lấp lánh).
- **Nhiệm vụ học 10 câu:** Trộn ngẫu nhiên 3 dạng bài:
  1. **Chọn nghĩa** (có công tắc bật/tắt Pinyin & nút loa phát âm `zh-CN`).
  2. **Chọn chữ** từ nghĩa tiếng Việt.
  3. **Kẻ lạc loài** (tìm 1 từ khác chủ đề với 3 từ còn lại, kèm giải thích chủ đề sau khi chọn).
  - **Thưởng xu:** +1 xu mỗi câu đúng (và đánh dấu đã thuộc), thưởng thêm **+5 xu** nếu đúng trọn 10/10 câu (tổng 15 xu).
- **Cửa hàng & Tủ đồ (3 tab):**
  - **Đồ ăn:** Hạt/Cá khô (3 xu, +20%), Bánh bao hấp (5 xu, +35%), Trà sữa trân châu (8 xu, +55%, hết dỗi ngay).
  - **Quần áo / Phụ kiện:** Mũ len (10 xu), Kính râm (15 xu), Khăn quàng đỏ (18 xu), Áo choàng siêu nhân (25 xu).
  - **Đồ trang trí phòng:** Chậu cây xanh (12 xu), Đèn lồng đỏ (15 xu), Thảm lông êm (20 xu), Tranh thư pháp "Học" (25 xu).
- **Sổ từ vựng:** Lọc theo HSK 1 → HSK 5, hiển thị trạng thái đã thuộc/chưa thuộc, chạm vào từng từ để nghe phát âm.
- **Cài đặt (hỗ trợ kiểm thử & demo):** Đổi tên Boss, đổi Mèo/Chó, nút **Giả lập qua 1 ngày (Test đói/dỗi)** và nút **Chơi lại từ đầu**.

## 4. Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin 1.9.23
- **Giao diện:** Jetpack Compose & Material 3 (Compose BOM `2024.04.01`)
- **Lưu trữ offline:** `SharedPreferences` (không dùng Room/Retrofit/Hilt/Coil/Glide/Lottie)
- **Phát âm tiếng Trung:** Android `TextToSpeech` (locale `zh-CN`, có xử lý an toàn khi thiết bị chưa cài gói giọng)
- **Cấu hình Gradle:** `compileSdk = 34`, `targetSdk = 34`, `minSdk = 24`, JVM Target `17`

## 5. Hướng dẫn build bằng Android Studio

1. Mở **Android Studio** (khuyến nghị bản Hedgehog / Iguana / Jellyfish hoặc mới hơn).
2. Chọn **File → Open** và trỏ tới thư mục gốc của dự án (`BossDoiHoc`).
3. Chờ Android Studio đồng bộ Gradle (**Sync Project with Gradle Files**).
4. Chọn máy ảo Android (API 24+) hoặc thiết bị thật đã bật USB Debugging.
5. Nhấn **Run ▶** để chạy ứng dụng, hoặc vào **Build → Build Bundle(s) / APK(s) → Build APK(s)** để xuất file APK.

> **Lưu ý:** Để nghe phát âm tiếng Trung ổn định trên máy ảo hoặc điện thoại, hãy kiểm tra thiết bị đã tải gói giọng *Chinese (China)* trong **Cài đặt → Text-to-Speech**. Nếu chưa có, ứng dụng vẫn chạy bình thường và hiển thị thông báo nhắc nhẹ thay vì bị crash.

## 6. Cấu trúc mã nguồn Android chính

```text
app/src/main/java/com/bossdoihoc/app/
├── MainActivity.kt              # Điều hướng màn hình & kết nối trạng thái
├── model/Models.kt              # PetType, PetMood, EvolutionStage, VocabWord, GameState...
├── data/
│   ├── VocabData.kt             # 150 từ vựng HSK 1–5 (5 chủ đề/cấp độ)
│   ├── ShopData.kt              # Danh sách đồ ăn, phụ kiện, đồ trang trí
│   ├── QuizGenerator.kt         # Bộ sinh nhiệm vụ 10 câu (3 dạng bài)
│   └── GameStorage.kt           # Lưu & đọc SharedPreferences, tính giảm độ no
├── audio/TtsHelper.kt           # Hỗ trợ phát âm zh-CN an toàn
└── ui/
    ├── theme/Theme.kt           # Bảng màu ấm áp & typography Material 3
    ├── components/
    │   ├── PetCanvas.kt         # Vẽ phòng, Boss Mèo/Chó, biểu cảm, phụ kiện, hào quang
    │   └── SettingsDialog.kt    # Hộp thoại Cài đặt & giả lập qua 1 ngày
    └── screens/
        ├── OnboardingScreen.kt
        ├── HomeScreen.kt
        ├── QuizScreen.kt
        ├── ShopScreen.kt
        └── VocabBookScreen.kt
```

## 7. Thông tin tác giả

- **Họ và tên:** Nguyễn Thị Ngọc Linh
- **Mã sinh viên:** k23540106043
- **Lớp:** K59KTP.K01
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) - TEE0419
