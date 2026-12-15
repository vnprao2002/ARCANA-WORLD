# ARCANA WORLD — THIẾT KẾ KIẾN TRÚC MÃ NGUỒN GIAI ĐOẠN 1 (`02_PHASE_1_CODE_ARCHITECTURE`)

**Phiên bản tài liệu:** `2.2.0-PLAN`  
**Giai đoạn:** Phase 1 — Code Architecture & Technical Pipelines  
**Tài liệu tham chiếu SSOT:** `SYSTEM_ARCHITECTURE.md` (Mục 1, 2, 5, 6, 7), `docs/schemas/`

---

## 1. SƠ ĐỒ KIẾN TRÚC PHÂN TẦNG CỦA PHASE 1 (LAYER 1 & LAYER 2)

Phase 1 chịu trách nhiệm hiện thực hóa 2 tầng nền tảng thấp nhất trong kiến trúc 8 tầng của Arcana World theo chuẩn `SYSTEM_ARCHITECTURE.md`:

```mermaid
flowchart TD
    subgraph Layer2["TẦNG 2: DỮ LIỆU & THÀNH PHẦN (DATA & COMPONENT LAYER)"]
        COMP["com.arcanaworld.component<br/>(Khung package ranh giới - DataComponents hoãn [DEFERRED])"]
        LOAD["ArcanaDataLoaders<br/>(ResourceReloadListener nạp JSON)"]
        MIG["ArcanaDataMigration<br/>(SCHEMA_VERSION = 2 & 5 Verified Aliases)"]
    end

    subgraph Layer1["TẦNG 1: HẠ TẦNG NỀN TẢNG (FOUNDATION & SECURITY LAYER)"]
        LOG["ThrottledLogger<br/>(Kiểm soát log 60s/lỗi ARC-ERR-*)"]
        CONF["ArcanaServerConfig<br/>(Cấu hình JSON máy chủ & Global Caps)"]
        PROF["DebugAndProfilingConfig<br/>(Ngân sách tick <= 3.50 ms/tick)"]
        LIMIT["PacketRateLimiter<br/>(Điều tiết lưu lượng gói tin C2S)"]
    end

    subgraph Fabric_Vanilla["NỀN TẢNG FABRIC 1.21.1 & MINECRAFT CORE"]
        REG["Registries.DATA_COMPONENT_TYPE"]
        NET["ServerPlayNetworking & PayloadTypeRegistry"]
        RELOAD["ResourceManagerHelper / IdentifiableResourceReloadListener"]
        TICK["ServerTickEvents.END_SERVER_TICK"]
    end

    COMP --> REG
    LOAD --> RELOAD
    LIMIT --> NET
    PROF --> TICK
    MIG --> LOAD
    CONF --> Layer2
    LOG --> Layer1
    LOG --> Layer2
```

---

## 2. ĐƯỜNG ỐNG NẠP DỮ LIỆU & KIỂM TRA SCHEMA (DATA PIPELINE)

Hệ thống nạp dữ liệu trong Phase 1 chuyển đổi toàn bộ cơ chế đăng ký hardcode cũ sang mô hình nạp dữ liệu động (Data-Driven Architecture) với khả năng nạp lại thời gian thực qua lệnh `/reload`:

```mermaid
sequenceDiagram
    autonumber
    participant Server as Minecraft Server / /reload
    participant Listener as ArcanaDataLoaders
    participant Codec as Record Codec<T>
    participant Registry as In-Memory Immutable Cache
    participant Logger as ThrottledLogger

    Server->>Listener: reload(ResourceManager)
    Listener->>Listener: Quét tệp JSON trong thư mục data/arcanaworld/
    loop Từng tệp JSON
        Listener->>Codec: parse(JsonElement)
        alt Hợp lệ (Valid Schema)
            Codec-->>Registry: Đăng ký Record bất biến (Immutable Record)
        else Sai định dạng / Thiếu trường bắt buộc
            Codec-->>Logger: Báo lỗi với mã định danh ARC-ERR-DATA-001
            Logger->>Logger: Kiểm tra tần suất (Chặn spam log 60s)
            Note over Registry: Giữ nguyên cache cũ hoặc gán giá trị mặc định an toàn
        end
    end
    Listener-->>Server: Hoàn tất nạp dữ liệu (0 Crash Server)
```

### Đặc tả kỹ thuật của Pipeline:
1. **Tính Bất Biến (Immutability):** Dữ liệu sau khi nạp được lưu trữ dưới dạng Java `record` không thể chỉnh sửa, đảm bảo tính an toàn đa luồng (Thread-Safety).
2. **Khả Năng Chịu Lỗi (Fault-Tolerance):** Nếu người quản trị hoặc tác giả datapack gõ sai một file JSON, parser sẽ bỏ qua file đó và ghi nhận mã `ARC-ERR-DATA-*`, server tuyệt đối không bị sập (`zero-crash on invalid JSON`).

---

## 3. PHÂN ĐỊNH 4 CƠ CHẾ LƯU TRỮ VÀ HOÃN ĐĂNG KÝ DATA COMPONENT (`[DEFERRED]`)

Để tránh nhầm lẫn giữa các cơ chế lưu trữ của Minecraft 1.21.1, Phase 1 phân định ranh giới kỹ thuật rõ ràng giữa 4 cơ chế:

| Cơ Chế Lưu Trữ | Vị Trí / Vòng Đời | Trách Nhiệm Kỹ Thuật | Tình Trạng Phase 1 |
| :--- | :--- | :--- | :---: |
| **World Persistent Data** | `PersistentState` đính kèm `ServerWorld` (`arcanaworld_players`) | Lưu trữ trạng thái toàn cục của thế giới, dữ liệu ngoại tuyến của người chơi khi rời server | **`ACTIVE`** (Được tái cấu trúc qua Schema Migration) |
| **Player Persistent Data** | In-Memory (`ArcanaServerState`) / CCA / Attachment API | Quản lý bể Mana, Cooldown, Cảnh giới tu luyện trong phiên chơi thời gian thực | **`ISOLATED`** (Giữ nguyên không sửa logic gameplay) |
| **ItemStack Data Components** | `DataComponentType<T>` gắn trên từng `ItemStack` | Lưu trữ dữ liệu gắn liền với vật phẩm trong túi đồ (độ bền, phụ gia, phôi rèn) | **`DEFERRED`** (Toàn bộ 6 Component hoãn sang Phase 5–9) |
| **Legacy NBT Migration** | NBT Adapter trong `ArcanaDataMigration` | Nâng cấp bản lưu NBT cũ sang chuẩn mới một cách lũy thừa và không phá hủy | **`ACTIVE`** (Triển khai `SCHEMA_VERSION = 2`) |

### 3.1. Quyết Định Hoãn Đăng Ký 6 ItemStack Data Components (`[DEFERRED]`)
- `arcana_infusions`: Hoãn sang **Phase 5** (Vũ khí, Công cụ & Hệ thống Phụ gia Magitech). Việc đăng ký sớm trong Phase 1 khi chưa có bất kỳ vũ khí hay công cụ nào là không cần thiết và tiềm ẩn rủi ro đăng ký rác.
- `forging_heat`: Hoãn sang **Phase 7** (Máy móc Magitech & QTE Đe rèn).
- `weapon_combo_state`: Hoãn sang **Phase 5** (Archetypes vũ khí và Combo).
- `machine_modules`: Hoãn sang **Phase 7** (Mô-đun nâng cấp máy móc).
- `spirit_beast_record`: Hoãn sang **Phase 8** (Thực thể & Linh Thú).
- `crafted_by_master_apothecary`: Hoãn sang **Phase 9** (Nghề nghiệp & Đan dược).
- **Kết luận:** Trong Phase 1, package `com.arcanaworld.component` được thiết lập làm ranh giới cấu trúc, nhưng **tuyệt đối không đăng ký Component nào vào Fabric Registry** chỉ để chạy các bài test giả định.

### 3.2. Thiết Kế Di Chuyển Bản Lưu Độc Lập (`SCHEMA_VERSION = 2`)
- **Tách biệt phiên bản:** Không sử dụng chuỗi `schema_version: 220` (gắn cứng với phiên bản mod 2.2.0). Thay vào đó, áp dụng số nguyên đơn điệu độc lập `SCHEMA_VERSION = 2`.
- **Nguyên tắc lũy thừa (Idempotent):**
  - Dữ liệu NBT cũ không có tag `schema_version`: Xác định là Schema 1 (Bản lưu prototype cũ). Thực hiện di chuyển cấu trúc sang Schema 2 và gắn tag `schema_version = 2`.
  - Dữ liệu NBT đã có `schema_version == 2`: Bỏ qua (No-Op), không can thiệp.
  - Dữ liệu NBT có `schema_version > 2`: Phiên bản tương lai, không ghi đè hạ cấp, giữ nguyên toàn vẹn và log cảnh báo.
  - Xử lý dữ liệu không rõ nguồn gốc (Corrupted / Unmapped Data): Tuyệt đối không ghi đè xóa bỏ. Mọi key không nằm trong bảng ánh xạ được sao lưu nguyên vẹn vào thẻ compound `legacy_unrecognized_data`.
- **5 Định danh cũ đã được kiểm chứng (Verified Aliases):**
  1. `space` -> `spatial` (Registry: `MagicSchool` — kiểm chứng tại `MagicSchoolRegistry.java:18`).
  2. `ancestral_blood` -> `blood` (Registry: `MagicSchool` — kiểm chứng tại `MagicSchoolRegistry.java:19`).
  3. `arcana_induction_smelter` -> `induction_smelter` (Registry: `Block` — kiểm chứng tại `ArcanaMachineRegistry.java:16`).
  4. `hydraulic_crystal_densifier` -> `hydraulic_densifier` (Registry: `Block` — kiểm chứng tại `ArcanaMachineRegistry.java:18`).
  5. `mana_pylon_node` -> `mana_pylon` (Registry: `Block` — kiểm chứng tại `ArcanaMachineRegistry.java:20`).
  *(Lưu ý: `unbreakable_dragon_scale` chưa từng tồn tại trong mã Java cũ, bị loại khỏi bản đồ ánh xạ).*

---

## 4. BẢO VỆ MẠNG & ĐIỀU TIẾT GÓI TIN (`PacketRateLimiter`) (`[PROPOSED / REQUIRES OWNER APPROVAL]`)

Để bảo vệ Server trước các hành vi giả mạo gói tin (Packet Flooding) hoặc spam packet do lag mạng:
1. **Phạm Vi Kiểm Soát (Per-Player Scope):**
   - Mỗi người chơi (`ServerPlayerEntity`) được cấp một phiên bản `TokenBucket` riêng biệt gắn với `UUID` trong `ConcurrentHashMap<UUID, TokenBucket>`.
   - Ngăn chặn hoàn toàn hiện tượng một người chơi bị lag/spam làm ảnh hưởng đến người chơi khác.
2. **Thuật Toán Token Bucket & Dung Sai Bùng Nổ (Burst Allowance):**
   - Tham số đề xuất: Dung lượng thùng $C = 10$ tokens, Tốc độ hồi $R = 20$ tokens/giây.
   - Cơ chế này cho phép các đợt bùng nổ gói tin tự nhiên (do độ trễ Wi-Fi hoặc gộp gói TCP/IP) mà không làm rớt thao tác của người chơi bình thường.
3. **Xử Lý Gói Vượt Ngưỡng (Rejection Handling):**
   - Khi hết token, gói tin bị hủy âm thầm trên server (không thực thi logic chiêu hay trừ mana), bảo vệ luồng tick của server.
   - Báo lỗi qua `ThrottledLogger` với mã `ARC-ERR-NET-002` ở tần suất tối đa 1 log/60s cho mỗi người chơi.
4. **Dọn Dẹp Bộ Nhớ Khi Ngắt Kết Nối (Disconnect Cleanup):**
   - Lắng nghe sự kiện `ServerPlayConnectionEvents.DISCONNECT` để lập tức xóa `UUID` khỏi bộ nhớ RAM, triệt tiêu nguy cơ rò rỉ bộ nhớ (Memory Leak).

---

## 5. BỘ GHI LOG AN TOÀN & CHỈ TIÊU HIỆU NĂNG (`[PROPOSED]`)

### 5.1. `ThrottledLogger` (Đề Xuất Kiểm Soát Log Console)
- Khoảng thời gian kiểm soát 60 giây (`THROTTLE_WINDOW_MS = 60_000L`) là **mốc chuẩn đề xuất (`[PROPOSED]`)**, có thể cấu hình được qua `ArcanaServerConfig`.
- Mọi mã lỗi bắt buộc là hằng số tĩnh (`ARC-ERR-*`), tuyệt đối không nối chuỗi động tránh làm phình to map nhớ.

### 5.2. Chỉ Tiêu Hiệu Năng Ngân Sách Tick (Tick Budget Proposal)
- Ngưỡng **`<= 3.50 ms/tick`** là **mốc chuẩn tối ưu hóa mục tiêu (`[PROPOSED Benchmark]`)**, không phải luật bất biến cưỡng bức làm gián đoạn trò chơi.
- Được đo đạc thông qua lệnh debug `/arcanadebug profile` tích hợp trong package `com.arcanaworld.config`.
