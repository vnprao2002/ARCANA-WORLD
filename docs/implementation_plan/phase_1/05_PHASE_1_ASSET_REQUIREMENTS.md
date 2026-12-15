# ARCANA WORLD — ĐẶC TẢ YÊU CẦU TÀI NGUYÊN GIAI ĐOẠN 1 (`05_PHASE_1_ASSET_REQUIREMENTS`)

**Phiên bản tài liệu:** `2.2.0-PLAN`  
**Giai đoạn:** Phase 1 — Mod Resources & Mod Data Resources Assessment  
**Tài liệu tham chiếu SSOT:** `06_ASSET_CREATION_PLAN.md`, `SYSTEM_ARCHITECTURE.md`

---

## 1. ĐÁNH GIÁ TỔNG QUAN TÀI NGUYÊN TRONG PHASE 1

Phase 1 là giai đoạn tập trung 100% vào **Hạ Tầng Mã Nguồn (Source Code Architecture)** và **Đường Ống Dữ Liệu (Data Pipelines)**. Do đó:

> [!IMPORTANT]
> **CAM KẾT TÀI NGUYÊN CỦA PHASE 1:**
> - **ZERO Texture mới:** Phase 1 không yêu cầu tạo bất kỳ texture PNG, item icon hay block texture mới nào.
> - **ZERO Mô hình 3D mới:** Phase 1 không yêu cầu dựng thêm bất kỳ mô hình 3D Blockbench `.bbmodel` hay `.geo.json` nào.
> - **ZERO Âm thanh / VFX Shader mới:** Toàn bộ hệ thống client presentation được giữ nguyên hiện trạng.

---

## 2. YÊU CẦU VỀ MOD DATA RESOURCES TRONG PHASE 1

Phase 1 chỉ tương tác và yêu cầu các tệp dữ liệu JSON phục vụ việc kiểm tra và nạp cấu trúc:

### 2.1. Bộ JSON Schemas Xác Thực Runtime (`docs/schemas/`)
Hệ thống `ArcanaDataLoaders` sử dụng 3 bộ JSON schema chính thức đã được kiểm chứng ở Phase 0 để xác thực dữ liệu khi server khởi động:
1. `docs/schemas/skill_definition.schema.json`: Cấu trúc 68 kỹ năng ma pháp.
2. `docs/schemas/item_definition.schema.json`: Cấu trúc 216 vật phẩm canonical.
3. `docs/schemas/machine_definition.schema.json`: Cấu trúc 19 máy móc và 8 trạng thái FSM.

### 2.2. Tệp Cấu Hình Máy Chủ Mẫu (`config/arcanaworld/server.json`)
Một tệp cấu hình JSON mặc định được sinh ra tự động nếu chưa tồn tại:
```json
{
  "schema_version": 220,
  "tick_profiling": {
    "enabled": false,
    "max_tick_budget_ms": 3.50,
    "warning_threshold_ms": 3.00
  },
  "security": {
    "packet_rate_limit_per_second": 20,
    "log_throttle_window_seconds": 60
  },
  "gameplay_caps": {
    "max_out_of_combat_regen_percent": 150.0,
    "max_damage_reduction_percent": 75.0,
    "pvp_damage_scaling": 0.50
  },
  "tbd_flags": {
    "innate_five_school_chance_tbd": "PENDING_OWNER_DECISION",
    "awakening_cost_scaling_tbd": "PENDING_OWNER_DECISION",
    "multi_school_burden_tbd": "PENDING_OWNER_DECISION"
  }
}
```

---

## 3. TÀI NGUYÊN BẢN SAO PHỤC VỤ KIỂM THỬ MIGRATION

Để phục vụ việc kiểm tra bộ chuyển đổi `ArcanaDataMigration` (`schema_version: 220`), một bộ dữ liệu thử nghiệm dạng NBT thô giả lập người chơi cũ sẽ được tạo trong bộ kiểm thử đơn vị (`src/test/resources/migration_fixtures/`):
- `legacy_player_v1.nbt`: Chứa các trường cũ `space`, `ancestral_blood`, `heat`, `waterFlow`.
- `legacy_itemstack_v1.nbt`: Chứa ItemStack cũ với NBT thô chưa qua `DataComponentType`.

Toàn bộ các tệp thử nghiệm này chỉ nằm trong phạm vi sourceSet `test`, không bị đóng gói vào file JAR phát hành của Mod.
