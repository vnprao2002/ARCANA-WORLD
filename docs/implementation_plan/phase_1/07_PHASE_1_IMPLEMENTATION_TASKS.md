# ARCANA WORLD — BẢNG NHIỆM VỤ TRIỂN KHAI CHI TIẾT GIAI ĐOẠN 1 (`07_PHASE_1_IMPLEMENTATION_TASKS`)

**Phiên bản tài liệu:** `2.2.0-PLAN`  
**Giai đoạn:** Phase 1 — Work Breakdown Structure & Task Specifications  
**Trạng thái toàn bộ Task:** **100% `PLANNED`** (Tuân thủ tuyệt đối quy tắc `A-06` — `LOCKED`)  
**Tài liệu tham chiếu SSOT:** `09_IMPLEMENTATION_TASK_TRACKER.md` (Mục 2), `05_FULL_IMPLEMENTATION_ROADMAP.md`

---

## 1. TỔNG HỢP NHIỆM VỤ PHASE 1 (4 NHIỆM VỤ CHÍNH — 8 TIỂU NHIỆM VỤ)

| Task ID | Tên Nhiệm Vụ | Mức Ưu Tiên | Phụ Thuộc | Trạng Thái | Điều Kiện Bắt Đầu |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **`TASK-P1-01`** | Khởi tạo Khung 14 Package Chuẩn & `ArcanaServerConfig` | `P0 - Blocker` | `Phase 0 hoàn tất` | **`PLANNED`** | Chủ dự án phê duyệt kế hoạch Phase 1 |
| **`TASK-P1-02`** | Triển khai `ThrottledLogger`, `DebugAndProfilingConfig` & `/arcanadebug` | `P0 - Blocker` | `TASK-P1-01` | **`PLANNED`** | `TASK-P1-01` đạt `BUILD_VALIDATED` |
| **`TASK-P1-03`** | Đăng ký 6 `DataComponentType<T>` trên ItemStack & `ArcanaDataLoaders` | `P0 - Blocker` | `TASK-P1-01` | **`PLANNED`** | `TASK-P1-01` đạt `BUILD_VALIDATED` |
| **`TASK-P1-04`** | Triển khai `ArcanaDataMigration` (`schema: 220`) & `PacketRateLimiter` | `P0 - Blocker` | `TASK-P1-02`, `P1-03` | **`PLANNED`** | `TASK-P1-02` & `P1-03` đạt `BUILD_VALIDATED` |

---

## 2. ĐẶC TẢ CHI TIẾT TỪNG NHIỆM VỤ (TASK SPECIFICATIONS)

### 2.1. `TASK-P1-01`: Khởi tạo Khung 14 Package Chuẩn & `ArcanaServerConfig`
- **Mục tiêu:** Tạo dựng cấu trúc thư mục 14 package trong `com.arcanaworld.*` và class quản trị cấu hình server độc lập.
- **Tiểu nhiệm vụ:**
  - `Subtask P1-01.1`: Tạo 14 package và các hợp đồng interface ranh giới (`IManaReceiver`, `ISkillExecutor`, `IDamagePipelineStep`, `IMagitechNode`, `ISpiritBeast`).
  - `Subtask P1-01.2`: Lập trình `ArcanaServerConfig.java` đọc/ghi JSON từ `config/arcanaworld/server.json`, lưu trữ các cờ `TBD` ở trạng thái chờ duyệt.
- **Tiêu chí hoàn thành (DoD):**
  - Đủ 14 package chuẩn, 0 class server import `net.minecraft.client.*`.
  - Unit test `ArcanaServerConfigTest` kiểm tra đọc/ghi JSON và giá trị fallback đạt 100%.

---

### 2.2. `TASK-P1-02`: Triển khai `ThrottledLogger`, `DebugAndProfilingConfig` & Lệnh `/arcanadebug`
- **Mục tiêu:** Xây dựng hạ tầng bảo vệ máy chủ khỏi spam log và cung cấp công cụ đo đạc tick budget.
- **Tiểu nhiệm vụ:**
  - `Subtask P1-02.1`: Lập trình `ThrottledLogger.java` sử dụng `ConcurrentHashMap` và `LongAdder` để giới hạn 1 log / 60s cho mỗi mã `ARC-ERR-*`.
  - `Subtask P1-02.2`: Lập trình `DebugAndProfilingConfig.java` đo nanoTime của 6 hệ thống con và đăng ký lệnh `/arcanadebug profile` qua Fabric Command Registration.
- **Tiêu chí hoàn thành (DoD):**
  - Unit test `ThrottledLoggerTest` xác nhận nén 99 log lặp lại thành công.
  - Lệnh `/arcanadebug profile` thực thi trả về báo cáo tick budget hợp lệ.

---

### 2.3. `TASK-P1-03`: Đăng ký 6 `DataComponentType<T>` trên ItemStack & `ArcanaDataLoaders`
- **Mục tiêu:** Hiện đại hóa cơ chế lưu dữ liệu trên trang bị theo chuẩn Minecraft 1.21.1 và thiết lập bộ nạp JSON.
- **Tiểu nhiệm vụ:**
  - `Subtask P1-03.1`: Lập trình `ArcanaDataComponents.java` và đăng ký 6 `DataComponentType<T>` vào `Registries.DATA_COMPONENT_TYPE` kèm `Codec` và `PacketCodec`.
  - `Subtask P1-03.2`: Lập trình `ArcanaDataLoaders.java` kế thừa `IdentifiableResourceReloadListener` để nạp dữ liệu từ `data/arcanaworld/` khi server khởi động hoặc `/reload`.
- **Tiêu chí hoàn thành (DoD):**
  - Unit test `ArcanaDataComponentsCodecTest` kiểm tra mã hóa/giải mã NBT và buffer mạng cho cả 6 thành phần đạt 100%.
  - Sự kiện `/reload` nạp dữ liệu không gây crash server khi gặp file JSON lỗi.

---

### 2.4. `TASK-P1-04`: Triển khai `ArcanaDataMigration` (`schema: 220`) & `PacketRateLimiter`
- **Mục tiêu:** Đảm bảo tương thích bản lưu cũ và bảo vệ kênh truyền mạng C2S.
- **Tiểu nhiệm vụ:**
  - `Subtask P1-04.1`: Lập trình `ArcanaDataMigration.java` nhận diện `schema_version` trong NBT và tự động nâng cấp lên `220`, áp dụng bảng `LEGACY_ID_ALIASES` (`space` $\to$ `spatial`, `ancestral_blood` $\to$ `blood`, v.v.).
  - `Subtask P1-04.2`: Lập trình `PacketRateLimiter.java` kiểm soát tần suất nhận gói tin C2S (tối đa 20 gói/giây cho cast chiêu).
- **Tiêu chí hoàn thành (DoD):**
  - Unit test `ArcanaDataMigrationTest` kiểm tra nâng cấp NBT cũ sang 220 và đổi tên ID thành công.
  - Unit test `PacketRateLimiterTest` kiểm tra chặn đúng gói tin thứ 21 trở đi.
  - Chạy `./gradlew clean build` vượt qua 100% với 0 lỗi.
