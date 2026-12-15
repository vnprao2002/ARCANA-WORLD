# ARCANA WORLD — PHÂN TÍCH HỆ THỐNG MÃ NGUỒN HIỆN HÀNH VÀ KẾ HOẠCH BẢO TỒN/CÔ LẬP TRONG PHASE 1 (`01_PHASE_1_SYSTEM_ANALYSIS`)

**Phiên bản tài liệu:** `2.2.0-VALIDATED`  
**Giai đoạn:** Phase 1 — Technical System & Legacy Isolation Analysis  
**Tài liệu tham chiếu SSOT:** `01_CODE_REUSE_AND_REPLACEMENT_MATRIX.md`, `04_SYSTEM_DEPENDENCY_MAP.md`, `SYSTEM_ARCHITECTURE.md`

---

## 1. PHÂN TÍCH THỰC TẾ HAI CLASS LƯU TRỮ VÀ TRẠNG THÁI SERVER

Qua kiểm tra trực tiếp mã nguồn Java thực tế trong `src/main/java/com/arcanaworld/server/`:

### 1.1. `ArcanaServerState.java` (1.849 Dòng — Trạng Thái In-Memory)
- **Vị trí thực tế:** [`src/main/java/com/arcanaworld/server/ArcanaServerState.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/server/ArcanaServerState.java).
- **Bản chất kỹ thuật:** Đây là một bộ điều phối **hoàn toàn trên bộ nhớ RAM (In-Memory)** thông qua các `private static final Map<UUID, ...>`.
- **Trách nhiệm thực tế:**
  1. Quản lý trạng thái chiến đấu tức thời: `BURNS`, `PENDING_CASTS`, `ACTIVE_VFX`, `PROJECTILES`, `SERPENTS`, `DELAYED_AREAS`, `BREATH_CHANNELS`, `TICK_ZONES`, `SNARES`, `COUNTERS`, `GUARDS`, `WALLS`.
  2. Không trực tiếp đọc/ghi NBT ra đĩa cứng (toàn bộ dữ liệu in-memory này sẽ tự giải phóng khi khởi động lại server).
- **Chiến lược Phase 1:** **GIỮ NGUYÊN VẸN 100%.** Phase 1 không sửa đổi hay xóa bỏ bất kỳ dòng code nào trong `ArcanaServerState.java` để bảo đảm toàn bộ hệ thống đạn đạo, hiệu ứng và tick chiến đấu hiện có tiếp tục biên dịch và chạy bình thường.

### 1.2. `ArcanaPersistentData.java` (143 Dòng — Lưu Trữ NBT Trên Đĩa Cứng)
- **Vị trí thực tế:** [`src/main/java/com/arcanaworld/server/ArcanaPersistentData.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/server/ArcanaPersistentData.java).
- **Bản chất kỹ thuật:** Kế thừa `net.minecraft.world.PersistentState`, lưu trữ dưới key `"arcanaworld_players"` trong thư mục lưu thế giới `data/`.
- **Cấu trúc NBT hiện tại (`SavedPlayerRecord`):**
  - `mana` (int, mặc định 100)
  - `maxMana` (int, mặc định 100)
  - `heat` (int, 0..100) & `waterFlow` (int, 0..100) — *Các trường đo lường lỗi thời*.
  - `realmIndex` (int, 0..7) — *Cảnh giới 1 trục đơn giản kiểu cũ*.
  - `cultivationProgress` (float, 0.0..1.0)
  - `loadout` (NbtList chứa 5 chuỗi ID kỹ năng).
- **Phát hiện quan trọng:** Trong NBT hiện tại **HOÀN TOÀN CHƯA CÓ TRƯỜNG `schema_version`**.
- **Căn cứ di chuyển dữ liệu (`ArcanaDataMigration`):**
  - Khi `ArcanaDataMigration` đọc NBT cũ, việc thiếu `schema_version` là cơ sở định danh chuẩn xác để nhận biết đây là bản lưu cũ (Legacy Schema 0 / 100).
  - Tự động bổ sung `schema_version: 220`, chuyển đổi `realmIndex` sang `coreRealm` (1..6), loại bỏ an toàn các trường `heat`/`waterFlow` đã bãi bỏ, và ánh xạ các ID kỹ năng/vật phẩm cũ mà không làm mất dữ liệu nhân vật.

---

## 2. PHÂN TÍCH CÁC GÓI TIN MẠNG HIỆN HÀNH (NETWORK PAYLOAD AUDIT)

Dự án hiện có 5 gói tin mạng Fabric Networking v1 trong `src/main/java/com/arcanaworld/network/`:

| Tên Gói Tin | Hướng Truyền | Kích Thước & Dữ Liệu | Đánh Giá Tương Thích v2.2.0 | Kế Hoạch Phase 1 |
| :--- | :---: | :--- | :--- | :--- |
| **`CastSkillPayload`** | C2S (Client $\to$ Server) | Gửi `slotIndex` (`0..4`), `aimPoint` (`Vec3d`), `lookDirection` (`Vec3d`) | **Cần Bảo Tồn & Tinh Chỉnh**: Cấu trúc rất tốt, hỗ trợ snapshot ngắm bắn tại tick thi triển. | Trong Phase 1, gói tin này được giữ nguyên hoạt động, nhưng sẽ được bao bọc bởi bộ điều tiết `PacketRateLimiter` (ngưỡng an toàn 20 gói/giây) để chống hack/spam. |
| **`CultivationActionPayload`** | C2S (Client $\to$ Server) | Gửi `actionType` (`MEDITATE`, `BREAKTHROUGH`) | **Cũ (Lệch chuẩn)**: Bấm nút tăng 15% Qi vi phạm cơ chế Anti-AFK và 3 trục độc lập của File `02`. | Giữ nguyên class để không làm hỏng GUI hiện tại; Phase 1 chỉ kiểm soát tần suất gói tin (5 gói/giây). |
| **`UpdateLoadoutPayload`** | C2S (Client $\to$ Server) | Gửi danh sách tùy biến 5 ô kỹ năng tự do từ 28 hệ | **Vi Phạm Thiết Kế Dual-Gate**: Thiết kế `v2.2.0` cố định 4 ô chiêu cho từng hệ và dùng Vòng Chọn Hệ để đổi. | Giữ nguyên trong Phase 1 (kiểm soát 2 gói/giây); chuẩn bị gói tin `c2s_select_active_school` ở Phase 2. |
| **`ArcanaStatePayload`** | S2C (Server $\to$ Client) | Đồng bộ Mana, MaxMana, Qi, Realm, Heat, Flow | **Cần Nâng Cấp**: Thiếu 3 trục tiến trình, mang các trường lỗi thời `heat` và `waterFlow`. | Giữ nguyên trong Phase 1; chuẩn bị codec cho `s2c_sync_player_arcana` ở Phase 2. |
| **`FireVfxPayload`** | S2C (Server $\to$ Client) | Gửi thông tin VFX kỹ năng Hỏa (`skillId`, `origin`, `target`) | **Cần Tái Cấu Trúc**: Hardcode cho hệ Hỏa, chưa hỗ trợ 17 hệ và Telegraph Boss. | Giữ nguyên trong Phase 1; chuẩn bị `SkillVfxPayload` dùng chung ở Phase 4. |

---

## 3. PHÂN TÍCH HỆ THỐNG KỸ NĂNG & TU LUYỆN CŨ (SKILL & CULTIVATION AUDIT)

### 3.1. Hệ Thống Kỹ Năng Cũ (`SkillRegistry.java`)
- **Hiện trạng:** Đang hardcode 49 kỹ năng (24 Hỏa + 24 Thủy + 1 Thổ) bằng các phương thức Java tĩnh. Mỗi kỹ năng là một chuỗi xử lý cứng nhắc, phân loại theo Tier 1..4 cũ.
- **Mâu thuẫn với `v2.2.0`:** Tài liệu thiết kế khóa chính thức **17 hệ ma pháp** (mỗi hệ 1 nội tại Type A/B/C/D + 4 kỹ năng chủ động = 68 kỹ năng). Mọi thông số sát thương, hồi chiêu, tiêu hao Mana phải được nạp động từ tệp dữ liệu JSON theo schema chuẩn (`docs/schemas/skill_definition.schema.json`).
- **Chiến lược Phase 1:**  
  Phase 1 xây dựng `ArcanaDataLoaders` đọc và xác thực schema JSON kỹ năng trong nền tảng, hoàn toàn không đụng vào `SkillRegistry.java` cũ để các màn hình chọn kỹ năng hiện tại (`SkillSelectionScreen.java`) vẫn mở được bình thường.

### 3.2. Hệ Thống Tu Luyện Cũ (`CultivationScreen.java`)
- **Hiện trạng:** Người chơi mở GUI bấm nút "Meditate" là lập tức tăng 15% Qi và trừ 20 Mana, không có sự ràng buộc vị trí trong thế giới, không có nồng độ linh khí theo biome.
- **Quy chuẩn `v2.2.0`:** Yêu cầu **3 trục tiến trình độc lập** (Core Realm 1–6, Elemental Realm 1–4, Mastery 1–1000) cùng cơ chế Anti-AFK.
- **Chiến lược Phase 1:**  
  Phase 1 chuẩn bị lớp dữ liệu nạp `awakening_costs` và `ArcanaServerConfig` chứa các cờ cấu hình. Toàn bộ logic toán học 3 trục sẽ được chuyển giao sạch sẽ vào `ArcanaPlayerComponent` ở Phase 2.

---

## 4. TỔNG KẾT PHẠM VI AN TOÀN TRONG PHASE 1

```mermaid
graph TD
    subgraph Phase1_New_Layer["TẦNG NỀN TẢNG MỚI (PHASE 1)"]
        CONF["ArcanaServerConfig & DebugAndProfilingConfig"]
        LOG["ThrottledLogger (ARC-ERR-*)"]
        COMP["ArcanaDataComponents (Thành phần dữ liệu ItemStack)"]
        LOAD["ArcanaDataLoaders (ResourceReloadListener)"]
        MIG["ArcanaDataMigration (schema_version: 220)"]
        NET["PacketRateLimiter"]
    end

    subgraph Legacy_Layer["LỚP CODE CŨ ĐƯỢC BẢO TỒN NGUYÊN TRẠNG TRONG PHASE 1"]
        STATE["ArcanaServerState.java (In-memory combat)"]
        PERSIST["ArcanaPersistentData.java (NBT World persistence)"]
        SKILL["SkillRegistry.java (49 skill cũ)"]
        VFX["FireClientVfxRenderer.java (4.117 dòng)"]
        GUI["ArcanaHubScreen.java / CultivationScreen.java"]
    end

    Phase1_New_Layer -.->|"Xây dựng độc lập, không làm gãy"| Legacy_Layer
```
