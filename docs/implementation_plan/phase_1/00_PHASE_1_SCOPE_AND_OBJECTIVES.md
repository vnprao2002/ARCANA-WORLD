# ARCANA WORLD — GIAI ĐOẠN 1: PHẠM VI, MỤC TIÊU VÀ SỨ MỆNH KỸ THUẬT (`00_PHASE_1_SCOPE_AND_OBJECTIVES`)

**Phiên bản tài liệu:** `2.2.0-PLAN`  
**Giai đoạn:** Phase 1 — Core Architecture, Data Pipeline & Migration Foundation  
**Tình trạng tài liệu:** Kế hoạch phân tích và chuẩn bị kiến trúc (Planning Only — Zero Implementation Code Written)  
**Tài liệu tham chiếu SSOT:** `SYSTEM_ARCHITECTURE.md`, `00_MASTER_INDEX.md`, `02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`, `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`, `DESIGN_DECISION_LOG.md`

---

## 1. SỨ MỆNH VÀ TẦM NHÌN KỸ THUẬT CỦA PHASE 1

Arcana World là một **Minecraft Java Mod trên nền tảng Fabric 1.21.1**. Sau khi hoàn tất kiểm toán và dọn dẹp sơ bộ ở Phase 0, dự án đang sở hữu mã nguồn prototype với 38 file Java hoạt động, nhưng bị nghẽn ở lớp kiến trúc nền tảng:
1. Toàn bộ logic lưu trữ dữ liệu, trạng thái tu luyện, mana, cooldown, party và máy móc đang bị dồn vào một God Class duy nhất: [`ArcanaServerState.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/state/ArcanaServerState.java) (1.849 dòng).
2. Chưa có cấu trúc phân tầng gói (package layering) chính quy, các class server và client dễ bị phụ thuộc chéo.
3. Chưa có cơ chế bảo vệ máy chủ (Server tick budget watchdog, Throttled Logger, Packet Rate Limiter).
4. Chưa tận dụng hệ thống **Data Component** chuẩn mực của Minecraft 1.21+ (`DataComponentType<T>`) trên ItemStack mà vẫn dùng NBT thô hoặc trường dữ liệu tĩnh.

**Sứ mệnh của Phase 1:**  
Xây dựng toàn bộ **Tầng 1 (Lớp Nền Tảng - Foundation)** và **Tầng 2 (Lớp Dữ Liệu & Thành Phần - Data & Component)** theo đúng thiết kế của `SYSTEM_ARCHITECTURE.md`, tạo bệ phóng kỹ thuật vững chắc và an toàn cho toàn bộ các hệ thống gameplay (Tu luyện 3 trục, 17 hệ ma pháp, 28 vũ khí, 19 máy móc) được triển khai ở các Phase sau, mà **hoàn toàn không làm gãy mã nguồn hiện có**.

---

## 2. PHẠM VI KỸ THUẬT CHI TIẾT (EXACT SCOPE)

### 2.1. Các Hạng Mục Nằm Trong Phạm Vi Phase 1 (In Scope)
1. **Khởi tạo Khung 14 Package Chính Quy:**
   - Xây dựng cấu trúc thư mục 14 package chuẩn mực trong `com.arcanaworld.*`:
     - `registry`: Quản lý các Fabric / Vanilla Registries.
     - `data`: Nạp dữ liệu JSON, schema validation, data migration (`schema_version: 220`).
     - `component`: Quản lý các `DataComponentType<T>` trên ItemStack theo chuẩn Minecraft 1.21.1.
     - `mana`: Gốc của hệ thống kinh tế Mana (khung giao diện & interface).
     - `magic`: Trường phái ma pháp & kỹ năng (khung giao diện & engine interface).
     - `combat`: Pipeline tính toán sát thương độc lập (khung interface).
     - `enchant`: Hệ thống rèn và phụ gia Magitech (khung interface).
     - `entity`: Thực thể, Boss và Quái (khung interface).
     - `spiritbeast`: Hệ thống Linh Thú (khung interface).
     - `machine`: Quản lý khối máy móc Magitech và FSM (khung interface).
     - `profession`: Hệ thống 4 nghề nghiệp đô thị (khung interface).
     - `worldgen`: Sinh quặng, biome và cấu trúc (khung interface).
     - `network`: Quản lý gói tin mạng Fabric Networking v1, PacketRateLimiter.
     - `config`: Quản lý cấu hình server (`ArcanaServerConfig`), profiling (`DebugAndProfilingConfig`).
2. **Hệ Thống Ghi Log Kiểm Soát Tần Suất (`ThrottledLogger`):**
   - Triển khai bộ ghi log an toàn với mã định danh `ARC-ERR-*`.
   - Giới hạn tần suất: Tối đa 1 log / 60 giây cho cùng một mã lỗi, triệt tiêu nguy cơ spam log nghẽn console khi một lỗi xảy ra trong vòng lặp tick 20 TPS.
3. **Cấu Hình Máy Chủ & Giám Sát Hiệu Năng (`ArcanaServerConfig` & `DebugAndProfilingConfig`):**
   - Cấu hình server đọc/ghi JSON độc lập, hỗ trợ lệnh `/arcanadebug profile` đo đạc thời gian xử lý `nanoTime` của 6 phân hệ con với ngưỡng ngân sách tick **`<= 3.50 ms/tick`**.
   - Khai báo các tham số cấu hình cho các mục `TBD-02-01` đến `TBD-02-04` dưới dạng tham số chờ duyệt, không hardcode gameplay values.
4. **Đăng Ký 6 `DataComponentType<T>` Chuẩn Minecraft 1.21.1 (`ArcanaDataComponents`):**
   - Triển khai 6 thành phần dữ liệu bất biến gắn trên `ItemStack`:
     - `forging_heat`: Nhiệt độ rèn phôi thép.
     - `arcana_infusions`: Danh sách phụ gia Magitech được truyền vào trang bị.
     - `weapon_combo_state`: Trạng thái chuỗi đòn đánh của vũ khí.
     - `machine_modules`: Danh sách mô-đun nâng cấp trong máy móc.
     - `spirit_beast_record`: Hồ sơ khế ước Linh Thú lưu trong ngọc triệu hồi.
     - `crafted_by_master_apothecary`: Dấu ấn phẩm cấp chế tác đan dược/thuốc.
5. **Đường Ống Nạp Dữ Liệu & Di Chuyển Bản Lưu (`ArcanaDataLoaders` & `ArcanaDataMigration`):**
   - Triển khai `IdentifiableResourceReloadListener` nạp và kiểm tra tính hợp lệ của các tệp JSON dữ liệu khi server khởi động hoặc khi gõ lệnh `/reload`.
   - Triển khai `ArcanaDataMigration` với `schema_version: 220`, cung cấp bảng ánh xạ `LEGACY_ID_ALIASES` để tự động nâng cấp dữ liệu bản lưu cũ sang định danh chuẩn `v2.2.0`.
6. **Bảo Vệ Hạ Tầng Mạng (`PacketRateLimiter`):**
   - Triển khai bộ điều tiết gói tin C2S từ client gửi lên, chặn đứng các hành vi spam packet gây crash server hoặc khai thác tràn bộ đệm.

---

### 2.2. Các Hạng Mục Nằm Ngoài Phạm Vi Phase 1 (Out of Scope / Non-Goals)
- **KHÔNG** chỉnh sửa logic gameplay tu luyện, không đổi cách tính Qi hay cảnh giới của người chơi (thuộc Phase 2).
- **KHÔNG** triển khai logic cast chiêu, animation hay hiệu ứng 68 kỹ năng (thuộc Phase 3 & Phase 4).
- **KHÔNG** thay đổi chỉ số vũ khí, công cụ hay giáp (thuộc Phase 5).
- **KHÔNG** sửa logic hoạt động của máy móc Magitech (thuộc Phase 7).
- **KHÔNG** thay đổi AI thực thể hay triệu hồi Linh Thú (thuộc Phase 8).
- **KHÔNG** thay đổi thuật toán sinh thế giới, quặng hay biome (thuộc Phase 10).
- **KHÔNG** chỉnh sửa giao diện GUI/HUD (thuộc Phase 11).

---

## 3. TIÊU CHÍ HOÀN THÀNH VÀ NGHIỆM THU PHASE 1 (DEFINITION OF DONE)

Phase 1 chỉ được coi là hoàn tất khi đáp ứng đầy đủ 5 tiêu chí cứng sau:
1. **`ARCH-VALIDATED`:** Cấu trúc 14 package được khởi tạo hoàn chỉnh, 0 class server nào import nhầm package client (`net.minecraft.client.*`).
2. **`CODEC-VALIDATED`:** Toàn bộ 6 `DataComponentType<T>` vượt qua các bài kiểm thử tuần tự hóa / giải tuần tự hóa NBT và PacketCodec hai chiều với 100% độ chính xác.
3. **`MIGRATE-VALIDATED`:** Bộ di chuyển dữ liệu `ArcanaDataMigration` tự động chuyển đổi thành công NBT bản lưu cũ (`schema < 220`) sang `schema_version: 220` và ánh xạ chính xác 100% ID cũ sang ID mới.
4. **`SECURITY-VALIDATED`:** `ThrottledLogger` chặn đúng tần suất 60s/lỗi và `PacketRateLimiter` ngắt chính xác các chuỗi gửi gói tin vượt ngưỡng thiết kế.
5. **`BUILD-VALIDATED`:** Lệnh `./gradlew clean build` biên dịch thành công 100% với 0 lỗi, toàn bộ Unit Test và GameTest mới chạy thành công.
