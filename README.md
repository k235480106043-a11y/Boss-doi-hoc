# Boss Đòi Học

<p align="center">
  <img src="images/logo-boss-doi-hoc.png" width="160" alt="Logo Boss Đòi Học">
</p>

Ứng dụng Android hoàn toàn **offline** được xây dựng bằng **Kotlin** và **Jetpack Compose (Material 3)** — kết hợp trò chơi học từ vựng tiếng Trung từ **HSK 1 đến HSK 5** với mô hình nuôi thú cưng ảo đáng yêu.

## 1. Ý tưởng & Mục tiêu

Việc học từ vựng ngoại ngữ dễ gây nhàm chán nếu thiếu động lực duy trì hằng ngày. **Boss Đòi Học** biến mỗi bài ôn từ vựng thành một nhiệm vụ chăm sóc thú cưng: vừa vào app thấy Boss Mèo hoặc Boss Chó đang đói đòi ăn, người học hoàn thành nhiệm vụ 10 câu để kiếm xu mua đồ ăn, quần áo, phụ kiện và đồ trang trí phòng. Càng thuộc nhiều từ, Boss càng lớn dần và tiến hóa lên cấp Hoàng Gia; nếu lâu không học, Boss sẽ đói và dỗi để nhắc người học quay lại ôn bài.

## 2. Kho từ vựng HSK 1–5 (2.489 từ offline)

Ứng dụng tích hợp sẵn **2.489 từ vựng tiếng Trung chuẩn từ HSK 1 đến HSK 5** (kèm Chữ Hán, Pinyin, Nghĩa tiếng Việt và Câu ví dụ) lưu trong `app/src/main/assets/hsk_vocab.json`, hoạt động hoàn toàn không cần kết nối mạng:

- **HSK 1:** 149 từ
- **HSK 2:** 150 từ
- **HSK 3:** 295 từ
- **HSK 4:** 600 từ
- **HSK 5:** 1.295 từ
- Hỗ trợ nhập thêm bộ từ vựng tùy chỉnh định dạng `.json` / `.csv` ngay trong ứng dụng.

## 3. Các tính năng chính

- **Chọn thú cưng lần đầu (Onboarding):** Chọn nuôi **Mèo** hoặc **Chó**, đặt tên cho Boss và chọn cấp độ HSK mặc định.
- **Phòng của Boss (Màn hình chính):**
  - Hiển thị Boss với nhiều biểu cảm sinh động (*Vui vẻ, Tò mò, Hào hứng, Đói bụng, Dỗi, Ngủ*) cùng phụ kiện mặc trực tiếp lên người Boss và đồ trang trí trong phòng.
  - Có nút chuyển đổi chế độ **Thức / Ngủ** (khi ngủ Boss nằm gọn trong giường êm).
  - Thanh **Độ no (0–100%)** tự động giảm theo thời gian; nếu lâu không học hoặc độ no thấp, Boss chuyển sang trạng thái **Đói / Dỗi** kèm bong bóng thoại nhắc học.
  - Chọn nhanh cấp độ **HSK 1 → HSK 5** ngay trước khi vào làm nhiệm vụ.
- **Tiến hóa theo số từ đã thuộc:**
  - **Cấp 1 (0–19 từ):** Mèo con / Chó con.
  - **Cấp 2 (20–49 từ):** Mèo lớn / Chó lớn.
  - **Cấp 3 (từ 50 từ trở lên):** Mèo Hoàng Gia / Chó Hoàng Gia (vương miện & hào quang).
- **Nhiệm vụ học 10 câu:**
  - Trộn ngẫu nhiên 2 dạng câu hỏi: **Chọn nghĩa** (có bật/tắt Pinyin & phát âm tiếng Trung `zh-CN`) và **Chọn chữ Hán**.
  - **Thưởng xu:** Mỗi câu đúng **+1 xu** và ghi nhận từ đã thuộc; đúng trọn **10/10 câu** thưởng thêm **+5 xu** (tổng 15 xu).
- **Cửa hàng & Tủ đồ:**
  - **Đồ ăn thú cưng:** Hạt dinh dưỡng, Xương gặm / Cá hồi tươi, Pate thịt gà, Súp thưởng dinh dưỡng → dùng trong túi **Cho ăn** để tăng độ no & hết dỗi.
  - **Quần áo & Phụ kiện:** Nơ cổ, Khăn quàng đỏ, Kính râm, Vòng cổ vàng, Khuyên tai, Vương miện → bật/tắt trực tiếp trong **Tủ đồ**.
  - **Đồ trang trí phòng:** Chậu cây xanh, Đèn lồng đỏ, Đèn ngủ ấm áp, Thảm lông, Bóng đồ chơi, Tranh thư pháp "学".
- **Sổ từ vựng:** Tra cứu toàn bộ 2.489 từ theo từng cấp độ HSK 1–5, xem tiến độ đã thuộc và bấm nghe phát âm.
- **Cài đặt:** Đổi tên Boss, chuyển đổi Mèo/Chó, nút **Giả lập qua 1 ngày** để kiểm thử trạng thái đói/dỗi, và đặt lại từ đầu.

## 4. Ảnh chụp màn hình ứng dụng

| Cài đặt trên điện thoại | Phòng Boss (Chó Hoàng Gia) | Nhiệm vụ 10 câu (HSK 2) |
| :---: | :---: | :---: |
| <img src="images/05-app-tren-man-hinh-dien-thoai.jpg" width="220" alt="Ứng dụng Boss Đòi Học trên điện thoại"> | <img src="images/06-giao-dien-chinh-phong-boss.jpg" width="220" alt="Giao diện chính Phòng Boss"> | <img src="images/07-nhiem-vu-10-cau-hsk.jpg" width="220" alt="Làm nhiệm vụ 10 câu HSK"> |

## 5. Tải file APK cài đặt ngay

Bạn có thể tải trực tiếp file APK đã biên dịch sẵn tại mục **Releases** mà không cần tự build:

- 👉 **[Tải BossDoiHoc-v1.0.0.apk (GitHub Releases)](https://github.com/k235480106043-a11y/Boss-doi-hoc/releases/latest)**

## 6. Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin 1.9.23
- **Giao diện:** Jetpack Compose & Material 3 (Compose BOM `2024.04.01`)
- **Lưu trữ offline:** `SharedPreferences` & dữ liệu JSON nội bộ (`assets/hsk_vocab.json`)
- **Phát âm tiếng Trung:** Android `TextToSpeech` (locale `zh-CN`)
- **Cấu hình Gradle:** `compileSdk = 34`, `targetSdk = 34`, `minSdk = 24`, JVM Target `17`

## 7. Hướng dẫn mở và biên dịch bằng Android Studio

1. Clone repo về máy:
   ```bash
   git clone https://github.com/k235480106043-a11y/Boss-doi-hoc.git
   ```
2. Mở **Android Studio** → chọn **File → Open** → chọn thư mục `Boss-doi-hoc`.
3. Chờ **Gradle Sync** hoàn tất.
4. Chọn **Build → Generate App Bundles or APKs → Generate APKs** để biên dịch file `app-debug.apk`, hoặc nhấn **Run ▶** để chạy trực tiếp trên điện thoại Android / máy ảo.

## 8. Nhật ký thực hiện

Xem chi tiết quá trình từ lên ý tưởng, viết prompt, sinh mã nguồn với Google AI Studio, biên dịch APK và kiểm thử thực tế tại [nhatky.md](nhatky.md).

## 9. Thông tin tác giả

- **Họ và tên:** Nguyễn Thị Ngọc Linh
- **Mã sinh viên:** k23540106043
- **Lớp:** K59KTP.K01
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) - TEE0419
