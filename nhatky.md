# Nhật ký thực hiện Bài tập số 2: Vibe coding ứng dụng Android "Boss Đòi Học"

- **Sinh viên thực hiện:** Nguyễn Thị Ngọc Linh
- **Mã sinh viên:** k23540106043
- **Lớp:** K59KTP.K01
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) — Mã TEE0419
- **Tên sản phẩm:** **Boss Đòi Học** (Ứng dụng học từ vựng tiếng Trung HSK 1–5 kết hợp nuôi thú cưng ảo)
- **Repository GitHub:** https://github.com/k235480106043-a11y/Boss-doi-hoc

---

## 1. Ý tưởng ban đầu và các yêu cầu đặt ra

### Ý tưởng
Học từ vựng tiếng Trung (HSK 1–5) thường dễ gây nhàm chán nếu chỉ học thuộc lòng khô khan. Từ đó nảy ra ý tưởng kết hợp việc học từ vựng với cơ chế **nuôi thú cưng ảo** mang tên **Boss Đòi Học**:
- Vừa vào ứng dụng sẽ thấy bé **Mèo** hoặc **Chó** đang đói và nhắc chủ nhân đi học.
- Mỗi lần học là một **nhiệm vụ 10 câu** theo cấp độ **HSK 1 → HSK 5**.
- **Cơ chế thưởng xu:** Mỗi câu trả lời đúng nhận **+1 xu** và ghi nhận từ đã thuộc; đúng trọn **10/10 câu** thưởng thêm **+5 xu** (tổng 15 xu).
- Dùng xu vào **Cửa hàng** mua **đồ ăn thú cưng** (hạt dinh dưỡng, xương gặm/cá hồi, pate gà, súp thưởng), **quần áo/phụ kiện** (nơ, khăn quàng, kính râm, vòng cổ vàng, khuyên tai, vương miện) và **đồ trang trí phòng** (chậu cây, đèn lồng, đèn ngủ, thảm, bóng đồ chơi, tranh thư pháp).
- **Tiến hóa theo số từ đã thuộc:** Mèo/Chó con → Mèo/Chó lớn → Mèo/Chó Hoàng Gia (có vương miện và hào quang).
- Boss có thể **đói hoặc dỗi** nếu lâu không học để tạo động lực cho người học quay lại mỗi ngày.

### Yêu cầu kỹ thuật đặt ra
- Ứng dụng Android chạy hoàn toàn **offline**, viết bằng **Kotlin + Jetpack Compose (Material 3)**, lưu tiến độ bằng `SharedPreferences`.
- Tích hợp kho từ vựng thật **HSK 1–5** kèm phát âm tiếng Trung (`TextToSpeech` locale `zh-CN`).
- Giao diện 100% tiếng Việt, tông màu ấm áp, thân thiện trên màn hình điện thoại.

---

## 2. Quá trình trao đổi với công cụ AI và Prompt cuối cùng

### Quá trình trao đổi & tinh chỉnh
1. Khởi đầu từ mong muốn làm game học từ vựng tiếng Trung, mình trao đổi qua lại với AI để chốt lối chơi nuôi thú cưng **Boss Đòi Học**, chọn công nghệ nhẹ (không dùng thư viện ngoài phức tạp như Room/Retrofit/Hilt để tránh lỗi Gradle khi biên dịch trên Android Studio).
2. Nâng cấp phạm vi từ vựng từ HSK 1 lên đầy đủ **HSK 1–5** có chế độ chọn cấp độ học trực tiếp trên màn hình chính.
3. Chuẩn hóa file từ vựng Excel cá nhân (`tu_vung.xlsx`) thành file `hsk_vocab.json` chuẩn UTF-8 gồm **2.489 từ vựng HSK 1–5** (kèm Pinyin, nghĩa tiếng Việt và câu ví dụ) để nhúng trực tiếp vào ứng dụng.

<img src="images/01-y-tuong-prompt.png" width="700" alt="Quá trình xây dựng ý tưởng và tinh chỉnh prompt">

### Prompt hoàn chỉnh dùng trong Google AI Studio

```text
Hãy xây dựng hoàn chỉnh một ứng dụng Android hoàn toàn offline bằng Kotlin và Jetpack Compose (Material 3) có tên là "Boss Đòi Học" (package: com.bossdoihoc.app) — một trò chơi học từ vựng tiếng Trung từ HSK 1 đến HSK 5 kết hợp nuôi thú cưng ảo.

1. Yêu cầu kỹ thuật & cấu trúc dự án:
- Cung cấp đầy đủ các file của một project Android Studio tiêu chuẩn (settings.gradle.kts, build.gradle.kts, gradle.properties, AndroidManifest.xml, themes/strings, toàn bộ source code Kotlin).
- compileSdk = 34, targetSdk = 34, minSdk = 24, JVM target 17.
- Chỉ dùng Jetpack Compose, Material 3, SharedPreferences lưu offline, và Android TextToSpeech (zh-CN).
- Giao diện 100% tiếng Việt, tông màu ấm áp, bo góc mềm mại.

2. Chức năng chi tiết:
- Chọn thú cưng lần đầu (Mèo hoặc Chó), đặt tên và chọn cấp độ HSK mặc định; mở app lần đầu Boss đang đói (35%) để nhắc học.
- Phòng của Boss: hiển thị Boss, đồ trang trí, phụ kiện đang mặc, bong bóng thoại, thanh Độ no (tự giảm theo thời gian, quá 12h hoặc <30% sẽ đói/dỗi), nút Ngủ/Thức, nút Cho ăn, Tủ đồ và chọn nhanh HSK 1–5.
- Tiến hóa theo số từ đã thuộc: Cấp 1 (0–19 từ: Con) -> Cấp 2 (20–49 từ: Lớn) -> Cấp 3 (>=50 từ: Hoàng Gia có vương miện & hào quang).
- Nhiệm vụ 10 câu (Chọn nghĩa, Chọn chữ), mỗi câu đúng +1 xu, đúng 10/10 thưởng thêm +5 xu. Tách kho từ vựng ra file assets/hsk_vocab.json.
- Cửa hàng & Tủ đồ gồm 3 nhóm: Đồ ăn thú cưng, Quần áo/Phụ kiện, Đồ trang trí phòng.
- Cài đặt hỗ trợ đổi tên, đổi Mèo/Chó, nút "Giả lập qua 1 ngày" để test trạng thái đói/dỗi.

3. Tạo file README.md giới thiệu dự án và tác giả (Nguyễn Thị Ngọc Linh - k23540106043 - K59KTP.K01).
```

---

## 3. Sinh mã nguồn, đẩy lên GitHub và biên dịch trong Android Studio

### Bước 3.1. Sinh mã nguồn bằng Google AI Studio
Dán prompt hoàn chỉnh vào Google AI Studio (`aistudio.google.com/apps`). AI Studio đã sinh trọn bộ dự án Android (Kotlin + Jetpack Compose) cùng bản xem trước trực quan để kiểm tra nhanh giao diện và tương tác. Trong quá trình này mình cũng tiếp tục yêu cầu AI Studio bổ sung nút **Tủ đồ**, đổi danh sách đồ ăn đúng chuẩn thú cưng, nhúng ảnh biểu cảm chó/mèo và nạp file `hsk_vocab.json` (2.489 từ HSK 1–5).

<img src="images/02-aistudio-sinh-code.png" width="700" alt="Google AI Studio sinh mã nguồn và bản xem trước">

### Bước 3.2. Kết nối và đẩy mã nguồn lên GitHub
Kết nối tài khoản GitHub trực tiếp từ Google AI Studio, tạo repository chế độ **Public** tên `Boss-doi-hoc` và push toàn bộ mã nguồn cùng file `README.md` lên GitHub.

<img src="images/03-push-github.png" width="700" alt="Đẩy mã nguồn dự án Boss-doi-hoc lên GitHub">

### Bước 3.3. Clone về máy, biên dịch APK và tinh chỉnh trong Android Studio
1. Clone repository từ GitHub về máy tính và mở thư mục dự án trong **Android Studio**.
2. Xử lý lỗi đường dẫn thư mục chứa ký tự tiếng Việt bằng cách thêm `android.overridePathCheck=true` vào `gradle.properties`, sau đó Gradle Sync hoàn tất không lỗi.
3. Chạy **Build → Generate App Bundles or APKs → Generate APKs** và biên dịch thành công file `app-debug.apk`.
4. Sau khi cài thử trên điện thoại thật, mình phát hiện và tinh chỉnh thêm một số chi tiết để trải nghiệm tốt hơn:
   - Bỏ dạng câu hỏi "tìm từ khác chủ đề" và thay bằng 2 dạng **Chọn nghĩa** & **Chọn chữ** (vẫn đủ 10 câu/nhiệm vụ) cho rõ ràng, bám sát việc học từ vựng.
   - Đồng bộ tỉ lệ vị trí phụ kiện (nơ, khăn), chậu cây (80% chiều cao Boss), bát ăn (45% chiều rộng Boss, thấy rõ hạt thức ăn) và giường ngủ 2 lớp (rộng 1.4 lần Boss, viền trước giường che chân khi Boss ngủ) theo phần trăm khung hình.
   - Thiết kế và thay biểu tượng ứng dụng (**Logo Boss Đòi Học**) chuẩn Adaptive Icon cho điện thoại Android.

<img src="images/04-android-studio-build.jpg" width="700" alt="Biên dịch APK thành công trong Android Studio">

---

## 4. Chạy thử ứng dụng thực tế trên điện thoại Android

File `app-debug.apk` sau khi biên dịch được cài đặt và chạy thử trực tiếp trên điện thoại Android thật. Ứng dụng khởi chạy mượt mà, hiển thị đúng logo, hoạt động hoàn toàn offline với đầy đủ **2.489 từ vựng HSK 1–5**, cho Boss ăn, mặc phụ kiện, trang trí phòng và tiến hóa lên **Cấp 3 (Chó Hoàng Gia)**.

### Biểu tượng ứng dụng trên màn hình điện thoại
<img src="images/05-app-tren-man-hinh-dien-thoai.jpg" width="320" alt="Ứng dụng Boss Đòi Học đã cài đặt trên điện thoại Android">

### Màn hình chính — Phòng của Boss (Chó Hoàng Gia, 55/2489 từ)
<img src="images/06-giao-dien-chinh-phong-boss.jpg" width="320" alt="Giao diện chính Phòng Boss trên điện thoại">

### Màn hình làm nhiệm vụ học từ vựng 10 câu (HSK 2)
<img src="images/07-nhiem-vu-10-cau-hsk.jpg" width="320" alt="Màn hình làm nhiệm vụ học từ vựng 10 câu HSK 2">
