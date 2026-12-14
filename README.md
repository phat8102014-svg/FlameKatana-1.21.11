# Fire Katana (Fabric 1.21.11)

## Build ra file .jar
**Trên GitHub (không cần cài gì):** tạo repo mới, đưa toàn bộ nội dung thư mục này lên (gồm cả thư mục ẩn `.github`),
mở tab **Actions**, đợi build xong rồi tải **Artifacts**. Lấy file `.jar` không có chữ `sources`.

**Trên máy:** cài JDK 21 trở lên, chạy `gradlew.bat build` (Windows) hoặc `./gradlew build`. File ở `build/libs/`.

## Cài
Cài Fabric Loader cho 1.21.11, bỏ Fabric API và file jar của mod vào thư mục `mods`.

## Lấy kiếm
Tab Combat trong Creative, hoặc `/give @s firekatana:fire_katana`

## Chiêu
- Chuột trái: chém lửa, đốt 4 giây
- Chuột phải: Hơi Thở Của Lửa, hồi 10 giây
- G (đang cầm kiếm): khiên lửa 5 giây, hồi 10 giây sau khi vỡ

Chỉnh sát thương, tầm, hồi chiêu ở đầu file `FlameWave.java` và `FireShield.java`.
