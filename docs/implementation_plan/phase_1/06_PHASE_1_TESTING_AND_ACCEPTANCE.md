# ARCANA WORLD — KẾ HOẠCH KIỂM THỬ VÀ TIÊU CHÍ NGHIỆM THU GIAI ĐOẠN 1 (`06_PHASE_1_TESTING_AND_ACCEPTANCE`)

**Phiên bản tài liệu:** `2.2.0-PLAN`  
**Giai đoạn:** Phase 1 — Verification Suites & Acceptance Matrix  
**Tài liệu tham chiếu SSOT:** `DOCUMENT_VALIDATION_REPORT.md` (Mục 1, 2, 3), `SYSTEM_ARCHITECTURE.md`

---

## 1. CHIẾN LƯỢC KIỂM THỬ CỦA PHASE 1 (TESTING STRATEGY)

Toàn bộ các thành phần mới trong Phase 1 phải được bao phủ bởi các bài kiểm thử tự động (Automated Tests) theo 3 cấp độ:
1. **Kiểm Thử Đơn Vị (Unit Tests — JUnit 5):** Kiểm tra logic toán học, tuần tự hóa Codec, điều tiết log và giới hạn tần suất gói tin mà không cần khởi động Minecraft Server.
2. **Kiểm Thử Tích Hợp Dữ Liệu (Data Integration Tests):** Kiểm tra khả năng nạp và xác thực các tệp JSON dựa trên schema chuẩn của Fabric Resource Loader.
3. **Kiểm Thử Biên Dịch Sạch (Clean Build Gate):** Chạy `./gradlew clean build` xác nhận không có xung đột class hay lỗi remapping.

---

## 2. MA TRẬN KỊCH BẢN KIỂM THỬ CHI TIẾT (TEST CASES MATRIX)

| Mã Test | Hệ Thống Kiểm Tra | Kịch Bản Kiểm Thử Cụ Thể | Kết Quả Mong Đợi (Pass Criteria) |
| :---: | :--- | :--- | :--- |
| **`TC-P1-01`** | `ThrottledLogger` | Gọi liên tục 100 lần hàm `warn("ARC-ERR-NET-001", "Spam packet")` trong vòng `1.0s` với cùng 1 mã lỗi. | • Chỉ có duy nhất **1 log line** được xuất ra console.<br>• 99 lần gọi còn lại bị nén lại.<br>• Sau 60s giả lập, lần gọi thứ 101 xuất hiện kèm thông báo `"(đã chặn 99 thông báo lặp lại)"`. |
| **`TC-P1-02`** | `ThrottledLogger` | Gọi đồng thời 2 mã lỗi khác nhau: `ARC-ERR-NET-001` và `ARC-ERR-DATA-002` trong cùng 1 tick. | Cả 2 mã lỗi đều được xuất ra lần đầu tiên độc lập nhau (không bị chặn chéo mã). |
| **`TC-P1-03`** | `ArcanaServerConfig` | Khởi động khi chưa có tệp `config/arcanaworld/server.json`, sau đó chỉnh sửa giá trị và gọi `save()`. | • Tệp JSON mặc định được sinh ra với cấu trúc chuẩn.<br>• Giá trị chỉnh sửa được lưu đúng, đọc lại nguyên vẹn khi gọi `load()`. |
| **`TC-P1-04`** | `ArcanaDataComponents` (NBT Codec) | Tạo một `ItemStack` gắn cả 6 Data Components (`forging_heat = 450.5`, `arcana_infusions = ["ignis", "terran"]`, v.v.), sau đó ghi ra NBT và giải tuần tự hóa lại. | • 100% dữ liệu phục hồi nguyên vẹn từng byte.<br>• Không có trường nào bị `null` hoặc sai kiểu dữ liệu. |
| **`TC-P1-05`** | `ArcanaDataComponents` (PacketCodec) | Ghi 6 Data Components vào `PacketByteBuf` mạng và giải mã lại từ buffer. | Dữ liệu giải mã từ byte buffer khớp 100% với đối tượng gốc trước khi gửi qua mạng. |
| **`TC-P1-06`** | `ArcanaDataMigration` (Schema 220) | Nạp NBT của một người chơi cũ mang `schema_version: 100` chứa các trường cũ `space`, `ancestral_blood`, `heat`. | • NBT được nâng cấp lên `SCHEMA_VERSION = 2`.<br>• Trường `space` được tự động ánh xạ thành `spatial`.<br>• Trường `ancestral_blood` được ánh xạ thành `blood`.<br>• Không làm mất điểm kinh nghiệm tu luyện. |
| **`TC-P1-07`** | `PacketRateLimiter` | Gửi liên tiếp 25 gói tin `CastSkillPayload` từ 1 `UUID` người chơi trong vòng 1 giây (`20 ticks`). | • 20 gói tin đầu tiên trả về `true` (chấp thuận xử lý).<br>• 5 gói tin cuối cùng trả về `false` (hủy bỏ an toàn) và ghi log cảnh báo `ARC-ERR-NET-002`. |
| **`TC-P1-08`** | `ArcanaDebugCommand` | Thực thi lệnh `/arcanadebug profile` trong môi trường server test. | Lệnh thực thi thành công, trả về bảng tóm tắt thời gian thực thi của các hệ thống con mà không gây crash server. |

---

## 3. TIÊU CHÍ NGHIỆM THU XUẤT XƯỞNG (PHASE 1 ACCEPTANCE GATE)

Phase 1 chỉ được đánh giá là hoàn thành khi vượt qua toàn bộ các cổng kiểm soát sau:
1. **100% Unit Tests Passed:** Toàn bộ 8 kịch bản kiểm thử từ `TC-P1-01` đến `TC-P1-08` chạy thành công không có lỗi.
2. **Zero Architecture Violation:** Chạy script kiểm tra tĩnh xác nhận không có class server nào import `net.minecraft.client.*`.
3. **Clean Build:** Lệnh `./gradlew clean build` vượt qua với exit code `0`, sinh ra file JAR phát hành `build/libs/arcanaworld-0.1.0.jar`.
4. **Codebase Stability:** Các class cũ (`ArcanaServerState.java`, `SkillRegistry.java`) vẫn hoạt động bình thường, không bị phá vỡ phụ thuộc.
