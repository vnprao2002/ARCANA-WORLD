# ARCANA WORLD — QUẢN TRỊ RỦI RO VÀ CÁC QUYẾT ĐỊNH CHỜ DUYỆT TRONG GIAI ĐOẠN 1 (`08_PHASE_1_RISKS_AND_UNRESOLVED_DECISIONS`)

**Phiên bản tài liệu:** `2.2.0-VALIDATED`  
**Giai đoạn:** Phase 1 — Risk Register & Decision Governance  
**Tài liệu tham chiếu SSOT:** `08_RISKS_AND_OWNER_DECISIONS.md`, `SYSTEM_ARCHITECTURE.md`, `01_CODE_REUSE_AND_REPLACEMENT_MATRIX.md`

---

## 1. MA TRẬN RỦI RO KỸ THUẬT GIAI ĐOẠN 1 (TECHNICAL RISK REGISTER)

| Mã Rủi Ro | Mức Độ | Hệ Thống Liên Quan | Mô Tả Rủi Ro Kỹ Thuật | Biện Pháp Phòng Ngừa & Giảm Thiểu |
| :---: | :---: | :--- | :--- | :--- |
| **`RISK-P1-01`** | **HIGH** | `Registries.DATA_COMPONENT_TYPE` (Minecraft 1.21.1) | Nếu đăng ký ComponentType sau khi Item Registry đã khởi tạo, các ItemStack mặc định sẽ không nhận diện được component, gây lỗi `IllegalArgumentException` khi khởi tạo world. | Đăng ký `ArcanaDataComponents` ngay ở dòng đầu tiên của `ModInitializer.onInitialize()` trước khi khởi tạo `ArcanaItems` và `ArcanaBlocks`. |
| **`RISK-P1-02`** | **MEDIUM** | `ArcanaDataLoaders` & Fabric Resource Reload | Lệnh `/reload` chạy đa luồng trên worker pool của Minecraft. Nếu người chơi gọi reload liên tục, việc nạp file JSON có thể gây xung đột truy cập bộ nhớ đệm (Race Condition). | Sử dụng tham chiếu bất biến dạng `AtomicReference<Map<Identifier, SkillDefinition>>` để hoán đổi con trỏ bộ đệm nguyên tử (Atomic Pointer Swap) chỉ sau khi toàn bộ tệp JSON đã được nạp và xác thực thành công. |
| **`RISK-P1-03`** | **MEDIUM** | `ThrottledLogger` & Bộ Nhớ RAM | Nếu mã lỗi `ARC-ERR-*` được sinh động theo chuỗi ngẫu nhiên (ví dụ chứa tọa độ hoặc UUID), bản đồ `ConcurrentHashMap` sẽ phình to vô hạn theo thời gian. | **Quy chuẩn mã tĩnh:** Mọi mã lỗi bắt buộc phải là hằng số chuỗi định danh tĩnh (ví dụ: `ARC-ERR-DATA-001`, `ARC-ERR-NET-002`), tuyệt đối không ghép biến động vào tham số `errorCode`. Khoảng thời gian 60 giây là **đề xuất kỹ thuật kiểm soát console**, có thể điều chỉnh qua config. |
| **`RISK-P1-04`** | **MEDIUM** | Rủi ro Mất Dữ Liệu Khi Di Chuyển NBT (`Data Loss`) | Bản lưu từ phiên bản cũ hoàn toàn không có trường `schema_version`. Nếu file save chứa các ID kỹ năng hoặc item cũ không có trong danh mục mới, việc ép kiểu có thể gây mất đồ của người chơi. | **Cơ chế Fallback An Toàn:**<br>1. Nếu `!nbt.contains("schema_version")` $\to$ Nhận diện là schema 0/100 và kích hoạt nâng cấp tuần tự lên `220`.<br>2. Bảng `LEGACY_ID_ALIASES` chỉ ánh xạ các định danh đã xác thực trong SSOT:<br>   • `space` $\to$ `spatial` (File `03` Mục 3)<br>   • `ancestral_blood` $\to$ `blood` (File `03` Mục 3)<br>   • `arcana_induction_smelter` $\to$ `induction_smelter` (File `06` Mục 2)<br>   • `hydraulic_crystal_densifier` $\to$ `hydraulic_densifier` (File `06` Mục 2)<br>   • `mana_pylon_node` $\to$ `mana_pylon` (File `06` Mục 2)<br>3. Mọi item hoặc skill cũ không có ánh xạ sẽ được đưa vào thẻ `legacy_unrecognized_data` để bảo toàn NBT thô, tuyệt đối không tự ý xóa bỏ. |
| **`RISK-P1-05`** | **LOW** | Chặn Nhầm Gói Tin Hợp Lệ (`False Positive`) | Nếu `PacketRateLimiter` đặt ngưỡng quá thấp, người chơi thao tác nhanh hoặc lag mạng dồn gói tin có thể bị hủy chiêu oan. | **Ngưỡng kiểm soát rộng rãi:**<br>• `CastSkillPayload`: 20 gói/giây (bằng đúng tickrate 20 TPS).<br>• `CultivationActionPayload`: 5 gói/giây.<br>• `UpdateLoadoutPayload`: 2 gói/giây.<br>Các ngưỡng này cao gấp 3–5 lần tốc độ bấm phím tối đa của người chơi thông thường, bảo đảm không làm thay đổi trải nghiệm gameplay bình thường. |

---

## 2. QUẢN TRỊ CÁC QUYẾT ĐỊNH CHỜ CHỦ DỰ ÁN PHÊ DUYỆT TRONG PHASE 1 (`UNRESOLVED TBD`)

Tuân thủ nghiêm ngặt chỉ thị của Chủ dự án (Directive #1):

1. **`OWN-DEC-01` (`TBD-02-01` — Tỷ lệ bẩm sinh 5 hệ):**
   - **Xử lý trong Phase 1:** Trong `ArcanaServerConfig`, tham số này được định danh là `innate_five_school_chance_tbd`. Phase 1 **KHÔNG** gán giá trị `0.1%` vào mã nguồn, mà lưu cờ chuỗi `"PENDING_OWNER_DECISION"` hoặc giá trị mặc định vô hiệu hóa (`0.0`), chờ quyết định chính thức trước khi Phase 2 bắt đầu.
2. **`OWN-DEC-02` (`TBD-02-02` — Biểu phí Credit và vật liệu thức tỉnh):**
   - **Xử lý trong Phase 1:** Cấu trúc schema nạp dữ liệu từ `data/arcanaworld/awakening_costs/` được thiết lập sẵn, nhưng các giá trị cụ thể được để trống ở dạng chờ nạp dữ liệu.
3. **`OWN-DEC-03` (`TBD-02-03` — Hệ số nhân EXP tu luyện Multi-School):**
   - **Xử lý trong Phase 1:** Thiết lập interface `CultivationBurdenCalculator` với hàm tính toán tổng quát, không hardcode công thức tuyến tính `+0.5x`.
4. **`OWN-DEC-04` (`TBD-02-04` — Gán phím mặc định):**
   - **Xử lý trong Phase 1:** Phase 1 là tầng server/data, chưa đụng tới gán phím client (`ArcanaWorldClient`).

---

## 3. LÀM RÕ CÁC CHỈ TIÊU KỸ THUẬT: ĐỀ XUẤT PROFILING VS QUY TẮC THIẾT KẾ BẮT BUỘC

Theo chỉ thị của Chủ dự án (Directive #6):
1. **Khoảng thời gian nén log 60 giây (`ThrottledLogger`):**  
   Được xác định là **Mục tiêu Ổn định Vận hành (Operational Stability Target)** nhằm chống tràn đĩa cứng máy chủ khi phát sinh lỗi ngoại lệ liên tục. Giá trị 60s có thể tùy chỉnh tự do trong `ArcanaServerConfig` và không phải là quy tắc thiết kế gameplay.
2. **Ngân sách tick 3.50 ms/tick (`DebugAndProfilingConfig`):**  
   Được xác định là **Chỉ tiêu Đo lường Hiệu năng (Profiling Benchmark Target)** dựa trên phân rã thời gian tick của Minecraft (1 tick = 50ms, vanilla chiếm 15–35ms). Mục tiêu 3.50ms giúp đảm bảo server đạt 20.0 TPS ổn định ngay cả khi có 20 người chơi và 100 máy móc hoạt động đồng thời. Đây là công cụ đo đạc kiểm thử, không phải quy tắc gameplay cứng nhắc.
