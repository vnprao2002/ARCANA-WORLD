# ARCANA WORLD (`v2.2.0`) — KẾ HOẠCH TRIỂN KHAI KIẾN TRÚC VFX KỸ NĂNG ĐA TẦNG (`07_SKILL_VFX_IMPLEMENTATION_PLAN`)

**Phiên bản tài liệu:** `2.2.0` — Multi-Layered Procedural 3D VFX Implementation Plan  
**Mục tiêu nền tảng:** Minecraft Java Edition `1.21.1` · Fabric Client Rendering API (`WorldRenderEvents.AFTER_ENTITIES`) · JOML · Java `21`  
**Package mục tiêu:** `com.arcanaworld.client.vfx`  
**Phạm vi áp dụng:** **17 Hệ Ma Pháp (`68 Kỹ Năng Chủ Động` + `17 Nội Tại Type A/B/C/D`)**, **6 Phản Ứng Nguyên Tố** và **Vòng Cảnh Báo Đòn Đánh Boss (`s2c_boss_telegraph_decal`)**  
**Tài liệu gốc tham chiếu:** `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`, `SYSTEM_ARCHITECTURE.md`, `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`

---

## 1. PHÂN TÍCH KỸ THUẬT HIỆN TRẠNG VFX TRONG MÃ NGUỒN (`CURRENT CODEBASE VFX AUDIT`)

Qua kiểm toán toàn diện mã nguồn tại `src/client/java/com/arcanaworld/client/vfx/` và tài nguyên tại `src/main/resources/assets/arcanaworld/`, hệ thống VFX hiện tại có nền tảng toán học 3D rất mạnh nhưng đang bị bó cứng trong một file đơn khối cho 24 kỹ năng Hỏa cũ và tồn tại 2 file texture Thủy quá khổ:

### 1.1. Bảng Đánh Giá Chi Tiết Các Class & Công Cụ VFX Hiện Có

| File Mã Nguồn / Công Cụ | Quy Mô | Điểm Mạnh Kỹ Thuật Cần Bảo Toàn (`KEEP` / `EXTRACT`) | Vấn Đề Kỹ Thuật & Xung Đột Với Chuẩn `v2.2.0` (`REFACTOR` / `REPLACE`) |
| :--- | :---: | :--- | :--- |
| **`FireClientVfxRenderer.java`**<br>`src/client/java/com/arcanaworld/client/vfx/` | `4,117 dòng`<br>(`268,733 B`) | • Chứa **7 hàm dựng hình học 3D thủ tục (`Procedural 3D Mesh Primitives`)** chất lượng cao, phát sáng toàn phần (`LightmapTextureManager.MAX_LIGHT_COORDINATE`) với bảng lượng giác tính sẵn `UNIT_COS_32` / `UNIT_SIN_32` và mảng đệm tái sử dụng (`SPINE_SCRATCH`, `RING_SCRATCH`, `BOX_VERTS_SCRATCH`) không cấp phát rác GC mỗi frame:<br>  1. `draw3DSphere` (Khối cầu năng lượng đa vĩ tuyến/kinh tuyến)<br>  2. `draw3DVoxelBox` (Khối hộp 3D xoay 3 trục Yaw/Pitch/Roll)<br>  3. `draw3DTaperedTube` (Ống trụ/tia năng lượng thuôn nhọn 2 đầu màu chuyển sắc)<br>  4. `draw3DTorusRing` (Vòng xuyến 3D nằm ngang có độ dày tiết diện thật)<br>  5. `draw3DOrientedTorusRing` (Vòng xuyến 3D định hướng theo vector pháp tuyến bất kỳ)<br>  6. `drawVerticalCylinder` (Trụ năng lượng thẳng đứng không đáy)<br>  7. `drawGroundDecal` (Ấn ký pháp trận bám sát mặt đất chống Z-fighting `Y + 0.035`).<br>• Hệ thống `GroundFirePatch` lấy mẫu đĩa đồng đều (`r = R * sqrt(u)`) bám theo độ cao địa hình thực tế `resolveGroundY()`.<br>• Liên kết hoàn chỉnh với 30 texture pixel-art sắc nét trong `textures/vfx/fire/`. | • **Monolithic File (`4,117 dòng`):** Toàn bộ 7 hàm dựng 3D và `VFX_ALLOCATOR` (`1 MB`) bị để `private static` bên trong `FireClientVfxRenderer`, khiến 16 hệ ma pháp còn lại và hệ thống Telegraph của Boss không thể gọi lại.<br>• **Hardcoded cho 24 kỹ năng Hỏa cũ:** Các câu lệnh `switch (skillPath)` đang kiểm tra 24 ID cũ (`fire_bolt`, `ember_needle`, `flame_breath`, `solar_core`, `law_of_flame`, `infernal_prison`, v.v.) thay vì 4 kỹ năng Hỏa chuẩn của `v2.2.0` (`fire_spark_slash`, `fire_thermal_vortex`, `fire_serpent_surge`, `fire_meteor_cataclysm`).<br>• **Thiếu điều tiết LOD & FPS (`ClientParticleLimitConfig`):** Chưa có cơ chế tự động giảm `50%` mật độ hạt và giảm số đoạn chia lưới 3D khi `FPS < 45` hoặc khi có $>4$ Ultimate nổ cùng lúc. |
| **`FlameSerpentBbModel.java`**<br>`src/client/java/com/arcanaworld/client/vfx/` | `731 dòng`<br>(`33,963 B`) | • Bộ đọc và kết xuất trực tiếp định dạng Blockbench 5.0 (`models/vfx/flame_serpent_projectile.bbmodel` — `242 khối hộp` phân bổ trên `61 nhóm xương phân cấp` kèm atlas `flame_serpent_atlas.png` `256×256`).<br>• Hỗ trợ nội suy mượt mà 4 hoạt ảnh keyframe nhúng sẵn (`Launch`, `Travel`, `Impact`, `Dissipate`) và uốn thân rồng lửa dọc theo đường cong quỹ đạo 18 đốt (`SERPENT_SEGMENTS = 18`, `SERPENT_SPACING = 0.62`). | • **Phân loại: `KEEP` (Giữ nguyên 100%).**<br>• Chỉ cần đổi khóa nhận diện từ `"flame_serpent"` sang ID chính thức **`"fire_serpent_surge"`** (Kỹ năng 3 hệ Hỏa) và mở phương thức public để tái sử dụng cho World Boss Rift Tier 4 **`arcanaworld:flame_serpent_sovereign`** (*Hắc Hỏa Cự Xà* — File `08` Mục 4.2). |
| **`WaterClientVfxRenderer.java`**<br>`src/client/java/com/arcanaworld/client/vfx/` | `224 dòng`<br>(`12,914 B`) | • Gọn nhẹ, tách biệt rõ ngôn ngữ thị giác của hệ Thủy (dải lụa nước `drawRibbon`, vòng xoáy maelstrom, tường nước và pháp trận xanh lam) không bị lẫn với màu cam của Hỏa.<br>• Hỗ trợ vẽ vùng ngắm trước (`Hold-to-Preview`) khớp hướng nhìn. | • **Đang tải 2 file texture quá khổ (`3.32 MB` tổng):**<br>  1. `water_formation_runes.png`: **`1254×1254` (`2,239,191 B` = `2.24 MB`)**<br>  2. `water_ribbon.png`: **`2172×724` (`1,077,785 B` = `1.08 MB`)**.<br>• Cấp phát riêng một `BufferAllocator(1 << 18)` thứ hai thay vì dùng chung `VfxBufferPool`.<br>• Đang kiểm tra `behaviorKey` của 24 kỹ năng Thủy cũ thay vì 4 kỹ năng Thủy chuẩn (`water_jet_needle`, `water_bubble_prison`, `water_tidal_wave`, `water_leviathan_maelstrom`). |
| **`tools/GenerateVfxTextures.java`** | `642 dòng`<br>(`34,286 B`) | • Công cụ Java độc lập sinh toàn bộ **30 texture VFX pixel-art hệ Hỏa** (`32×32` đến `256×256`, tổng dung lượng 30 file chỉ `181 KB`!) bằng thuật toán bảng màu 6 bậc (`#2E0606` $\to$ `#FFFFFF`), dithering bàn cờ (`BAYER_2X2`) và phóng đại số nguyên `2x Nearest-Neighbor`. | • **Phân loại: `KEEP`.** Đây là hình mẫu chuẩn mực cho toàn bộ texture VFX của dự án (nhẹ, sắc nét, không bị mờ nhoè kiểu AI downscale). |

---

## 2. KIẾN TRÚC VFX ĐA TẦNG MỤC TIÊU (`com.arcanaworld.client.vfx`)

### 2.1. Sơ Đồ Kiến Trúc Tách Thư Viện Hình Học 3D Dùng Chung (`Shared Procedural 3D Architecture`)

Thay vì viết 17 file renderer khổng lồ lặp lại code dựng hình, toàn bộ các hàm dựng hình học 3D từ `FireClientVfxRenderer.java` được tách ra thành thư viện nền tảng **`ProceduralVfxPrimitives`** và **`VfxBufferPool`** phục vụ cho cả 17 Hệ Ma Pháp và Boss Telegraph:

```mermaid
flowchart TD
    S2C_SKILL["Server: SkillExecutionEngine<br/>s2c_spawn_procedural_vfx (SkillVfxPayload)"]
    S2C_BOSS["Server: Boss AI / Arena<br/>s2c_boss_telegraph_decal"]
    S2C_STATE["Server: ArcanaPassiveHandler<br/>s2c_sync_player_arcana (Stance / Charge)"]

    MGR["ClientVfxManager<br/>(Lifecycle, Frustum/Distance Culling, World-Change Cleanup)"]
    LIMIT["ClientParticleLimitConfig<br/>(FPS Monitor < 45 FPS -> 50% Throttle, 3-Tier LOD)"]
    POOL["VfxBufferPool<br/>(Shared BufferAllocator & Immediate Layer Flushing)"]
    PRIM["ProceduralVfxPrimitives<br/>(7 Shared 3D Mesh Builders + Ribbon + Spline + BbModel)"]

    R_FIRE["FireSchoolVfxRenderer<br/>(4 Fire Skills + FlameSerpentBbModel)"]
    R_WATER["WaterSchoolVfxRenderer<br/>(4 Water Skills)"]
    R_15["15 Remaining School Renderers<br/>(Earth, Wind, Plant, Lightning, Ice, Metal,<br/>Poison, Light, Shadow, Sound, Blood,<br/>Gravity, Spatial, Chrono, Chaos)"]
    R_BOSS["BossTelegraphDecalRenderer<br/>(Circle / Cone / Line Ground Warning)"]
    R_AURA["PassiveStanceAuraRenderer<br/>(Type B Stance Rings & Type D Charge Orbs)"]

    S2C_SKILL --> MGR
    S2C_BOSS --> R_BOSS
    S2C_STATE --> R_AURA

    MGR --> LIMIT
    LIMIT --> R_FIRE
    LIMIT --> R_WATER
    LIMIT --> R_15
    R_BOSS --> LIMIT
    R_AURA --> LIMIT

    R_FIRE --> PRIM
    R_WATER --> PRIM
    R_15 --> PRIM
    R_BOSS --> PRIM
    R_AURA --> PRIM

    PRIM --> POOL
```

### 2.2. Đặc Tả Thư Viện `ProceduralVfxPrimitives` & `VfxBufferPool`

1. **`ProceduralVfxPrimitives.java` — 8 Hàm Dựng Hình Học 3D Chuẩn Hóa (Có Tham Số `lodLevel`):**
   - `draw3DSphere(VertexConsumer buf, MatrixStack ms, Vec3d center, float radius, int baseRings, int baseSegments, float yaw, float pitch, int argb, float alpha, int lodLevel)`:
     - Ở `LOD 0` (`< 24m`, `FPS >= 45`): Giữ nguyên `baseRings × baseSegments` (ví dụ `10 × 16`).
     - Ở `LOD 1` (`24m..48m` hoặc `FPS < 45`): Giảm còn `60%` số đoạn (`6 × 10`).
     - Ở `LOD 2` (`> 48m`): Giảm còn `40%` số đoạn (`4 × 6`).
   - `draw3DVoxelBox(VertexConsumer buf, MatrixStack ms, Vec3d center, float sx, float sy, float sz, float yaw, float pitch, float roll, int argb, float alpha)`: Dựng khối hộp 3D xoay 3 trục (dùng cho mảnh tinh thể băng/đá, hạt tia lửa 3D, mảnh vỡ không gian).
   - `draw3DTaperedTube(VertexConsumer buf, MatrixStack ms, Vec3d start, Vec3d end, float rStart, float rEnd, int sides, float twistRad, int argbStart, int argbEnd, float alphaStart, float alphaEnd, int lodLevel)`: Dựng ống năng lượng 3D thuôn nhọn hai đầu, hỗ trợ xoắn UV (dùng cho tia laze Quang, tia sét Lôi, mũi giáo Huyết, dây xích Trọng Lực).
   - `draw3DTorusRing(VertexConsumer buf, MatrixStack ms, Vec3d center, float majorRadius, float tubeRadius, int segments, float rotRad, int argb, float alpha, int lodLevel)`: Dựng vòng xuyến 3D nằm ngang (dùng cho sóng xung kích `Impact Shockwave`, vòng xoáy nhiệt, lốc gió).
   - `draw3DOrientedTorusRing(VertexConsumer buf, MatrixStack ms, Vec3d center, Vec3d normalDir, float majorRadius, float tubeRadius, int segments, float rotRad, int argb, float alpha, int lodLevel)`: Dựng vòng xuyến 3D vuông góc với hướng bay của đạn hoặc hướng chém (dùng cho vòng sóng âm `sound_ripple_dart`, cổng không gian `spatial_gate_barrage`, quỹ đạo chém kiếm).
   - `drawVerticalCylinder(VertexConsumer buf, MatrixStack ms, Vec3d baseCenter, float radius, float height, int segments, float rotRad, int argbBottom, int argbTop, float alphaBottom, float alphaTop, int lodLevel)`: Dựng cột trụ 3D thẳng đứng (dùng cho cột phán quyết `light_divine_retribution`, vùng xoáy `water_leviathan_maelstrom`, vùng trọng trường `gravity_event_horizon`).
   - `drawGroundDecal(VertexConsumer buf, MatrixStack ms, Vec3d center, float radius, float yawRad, int argb, float alpha)`: Dựng đĩa pháp trận/vết nứt nằm phẳng trên mặt đất (`Y + 0.035`), hỗ trợ xoay tròn mượt theo `tickDelta`.
   - `drawRibbonTrail(VertexConsumer buf, MatrixStack ms, List<Vec3d> spinePoints, float width, int argbHead, int argbTail, float alpha)`: Dựng dải lụa/vệt chém 3D nối liền chuỗi điểm lịch sử đường bay.

2. **`VfxBufferPool.java` — Quản Lý Bộ Nhớ Đệm Cố Định Không Rò Rỉ:**
   - Gộp bộ cấp phát của Hỏa và Thủy thành một `BufferAllocator` dùng chung được quản lý tập trung, đăng ký các `RenderLayer.getEntityTranslucentEmissive(texture)` theo từng nhóm nguyên tố và gọi `consumers.draw()` đúng 1 lần trong khối `try ... finally` ở cuối `WorldRenderEvents.AFTER_ENTITIES`.

---

### 2.3. Cấu Trúc 8 Lớp VFX Đa Tầng (`8-Layer Multi-Layered VFX Composition`)

Mọi kỹ năng trong 68 kỹ năng (đặc biệt là các kỹ năng Skill 3 và Ultimate) không bao giờ chỉ vẽ một hình cầu hay một mặt phẳng đơn điệu, mà được tổ hợp từ **8 lớp thị giác đồng bộ theo pha thời gian (`age / durationTicks`)**:

| Thứ Tự Lớp | Tên Lớp (`VFX Layer`) | Thành Phần Hình Học 3D Sử Dụng | Vai Trò Thị Giác & Quy Tắc Hoạt Hoạt (`Animation Curve`) |
| :-: | :--- | :--- | :--- |
| **Lớp 1** | **`Core Visual`**<br>*(Lõi Năng Lượng Chính)* | `draw3DSphere`, `draw3DTaperedTube`, `draw3DVoxelBox` hoặc `FlameSerpentBbModel` | Thể hiện hình khối vật lý cốt lõi của chiêu thức (lõi cầu lửa trắng-vàng `#FFFFFF` $\to$ `#FFD56A`, đầu rồng lửa `.bbmodel`, mũi thương băng, lưỡi kiếm không gian). Độ sáng `MAX_LIGHT_COORDINATE`, độ đục `alpha = 0.95..1.0`. |
| **Lớp 2** | **`Outer Energy Layer`**<br>*(Vỏ Hào Quang / Vòng Xoáy)* | `draw3DOrientedTorusRing`, `draw3DTorusRing`, hoặc lớp cầu ngoài bán kính `1.35x` xoay ngược chiều | Tạo chiều sâu 3D bao quanh lõi chính (2 vòng xuyến xoay lệch trục hoặc lớp vỏ plasma bán trong suốt `alpha = 0.55..0.75` co giãn nhịp thở `sin(age * 0.25)`). |
| **Lớp 3** | **`Motion Trail`**<br>*(Vệt Quỹ Đạo Chuyển Động)* | `drawRibbonTrail`, `draw3DTaperedTube` nối đuôi, hoặc `Afterimage Silhouette` | Lưu vết đường bay của đạn đạo (`projectile_update`) hoặc đường lướt (`wind_slipstream_dash`, `lightning_flash_step`), thuôn nhỏ dần về phía đuôi và mờ dần trong `6–10 ticks`. |
| **Lớp 4** | **`Secondary Particles`**<br>*(Hạt Vi Mô Phụ Trợ)* | `draw3DVoxelBox` kích thước `0.06m..0.12m` + hạt Vanilla chọn lọc (`spawnVanillaImpactAccents`) | Các tia lửa pixel (`fire_spark`), giọt nước bắn tung, mảnh băng vỡ, ký tự cổ ngữ (`rune_atlas`) bay lơ lửng quanh quỹ đạo. *Lớp này sẽ tự động giảm `50%` số lượng khi `FPS < 45`.* |
| **Lớp 5** | **`Impact Effect`**<br>*(Chớp Nổ & Sóng Xung Kích)* | `draw3DSphere` chớp sáng (`0..4 ticks` đầu) + `draw3DTorusRing` bung rộng nhanh (`impact_shockwave`) | Phản hồi thị giác tức thì tại thời điểm va chạm (`phase == "impact"`): chớp sáng trắng `impact_flash` trong `3 ticks` kèm vòng sóng xung kích nở từ `0.2R` ra `1.0R` theo hàm `1 - (1 - t)^3` (Ease-Out Cubic). |
| **Lớp 6** | **`Ground Effect`**<br>*(Pháp Trận Mặt Đất & Vết Cháy)* | `drawGroundDecal` (`magic_formation_runes`, `ground_telegraph`) + `GroundFirePatch` / Overlay trên `TemporaryBlockEntity` | Định vị rõ ranh giới vùng sát thương/khống chế trên mặt đất (`resolveGroundY`). Với kỹ năng có Cast Time dài (`Skyfall`), hiển thị vòng Telegraph cảnh báo khớp đúng bán kính Hitbox trên Server. |
| **Lớp 7** | **`Ambient / Stance Aura`**<br>*(Hào Quang Nội Tại & Tích Lũy)* | `PassiveStanceAuraRenderer`: Vòng ấn ký nhỏ `r = 0.85m` dưới chân hoặc quả cầu nhỏ quay quanh cổ tay | Hiển thị trạng thái **Nội tại `Type B Manual Stance`** (Kim: `Guard` vàng đồng vs `Piercing` bạc sắc; Ám: `Veil` tím khói vs `Ambush` đỏ thẫm; Âm Thanh: `Echo` xanh ngọc vs `Disrupt` vàng cam; Trọng Lực: `Anchor` tím đậm vs `Orbit` xanh thiên hà) và mức tích lũy **`Type D Charge`** (`Voltage`, `Temporal Charge`, `Entropy`). |
| **Lớp 8** | **`Dissipation Effect`**<br>*(Hiệu Ứng Tan Biến)* | `fire_dissipation`, giảm dần `alpha` theo đường cong mượt + tàn tro bay lên | Trong `20%` thời lượng cuối của sự kiện (`age > 0.8 * duration`), hình khối chính co nhẹ hoặc nứt vỡ thành các mảnh voxel nhỏ bay lên cao rồi tắt hẳn (`alpha -> 0`), không bao giờ biến mất đột ngột kiểu cắt khung hình. |

---

## 3. NGUYÊN TẮC TÁCH BIỆT TUYỆT ĐỐI GAMEPLAY (SERVER) VÀ PRESENTATION (CLIENT)

Tuân thủ **Mục 10.1 File `11` (`IMP-020` — 100% Server Authority)** và **Mục 5.2 `SYSTEM_ARCHITECTURE.md`**:

### 3.1. Trách Nhiệm Độc Quyền Của Server (`SkillExecutionEngine`)
1. Server thực hiện 100% tính toán Raycast, kiểm tra va chạm hộp định hướng (`ORIENTED_BOX`), hình nón (`CONE`), hình cầu (`SPHERE`), hình trụ (`CYLINDER`), kiểm tra tầm nhìn (`Line of Sight`), trừ Mana, áp dụng Cooldown theo `ServerWorld.getTime()`, tính sát thương qua `RoleBasedDamageCalculator`, gắn `StatusEffect`, kích hoạt `ElementalReactionManager` và đặt/thu hồi `TemporaryBlockEntity`.
2. Server phát gói tin một chiều `S2C` **`arcanaworld:s2c_spawn_procedural_vfx` (`SkillVfxPayload`)** tới những người chơi trong bán kính theo dõi thông qua `PlayerLookup.tracking`:
   - `Identifier skillId`: Định danh kỹ năng hoặc phản ứng nguyên tố (`arcanaworld:fire_spark_slash`, `arcanaworld:reaction_conductive_arc`).
   - `String phase`: Pha sự kiện chuẩn (`"cast_start"`, `"telegraph"`, `"projectile_spawn"`, `"projectile_update"`, `"area_start"`, `"impact"`, `"dissipate"`).
   - `Vec3d position`: Tọa độ gốc xác thực từ Server.
   - `Vec3d direction`: Vector hướng chuẩn hóa từ Server.
   - `float radius`: Bán kính hoặc chiều dài vùng tác động chính xác theo `SkillDefinition`.
   - `int durationTicks`: Thời lượng hiển thị tính bằng tick.
   - `int entityId`: ID thực thể liên kết (người thi triển hoặc mục tiêu bị trói dây máu `blood_tether_curse`).
   - `long instanceId`: Khóa định danh duy nhất của viên đạn/vùng hiệu ứng để Client cập nhật vị trí mà không vẽ chồng 2 viên đạn trùng nhau.

### 3.2. Các Điều Cấm Tuyệt Đối Ở Phía Client (`ClientVfxManager`)
1. **Cấm tự sinh hiệu ứng gameplay ngoài đặc tả File `03`:** Bộ dựng VFX ở Client chỉ được phép đọc `SkillVfxPayload` để vẽ lưới 3D và hạt thị giác. Client **tuyệt đối không được** gọi `world.createExplosion()`, không đặt block, không thay đổi vận tốc (`setVelocity`) của thực thể khác, và không gửi gói tin ngược lên Server báo "VFX đã chạm mục tiêu".
2. **Cấm vẽ sai kích thước Hitbox:** Bán kính vòng pháp trận mặt đất (`drawGroundDecal`) và vòng sóng xung kích (`draw3DTorusRing`) phải bám sát `payload.radius()` do Server gửi xuống (sai số thẩm mỹ lớp vỏ ngoài $\le +5\%$), giúp người chơi trong PvE/PvP nhìn hiệu ứng đoán chính xác 100% vùng an toàn để né đòn.
3. **Cấm phát hạt Vanilla trong vòng lặp `render()` mỗi frame:** Hạt Vanilla (`ParticleTypes.*`) chỉ được phát **đúng 1 lần** khi gói tin `accept(payload)` vừa đến từ Server (như cách `spawnVanillaImpactAccents` trong `FireClientVfxRenderer:132` đã làm chuẩn), tránh lỗi người chơi có `240 FPS` sinh ra lượng hạt gấp 4 lần người chơi có `60 FPS`.

---

## 4. QUẢN LÝ HIỆU NĂNG, CULLING, LOD 3 MỨC & DỌN DẸP MULTIPLAYER (`ClientParticleLimitConfig`)

Để đảm bảo Client giữ vững tốc độ khung hình mượt mà ngay cả khi 10–20 người chơi cùng giao chiến trong `arcanaworld:rift_arena`:

### 4.1. Bảng Quy Tắc Culling & LOD 3 Mức (`Culling & 3-Tier LOD Matrix`)

| Cơ Chế Tối Ưu Hóa | Ngưỡng Kích Hoạt Chuẩn (`FINAL`) | Hành Vi Xử Lý Trong `ClientVfxManager` & `ClientParticleLimitConfig` |
| :--- | :---: | :--- |
| **1. Distance Culling**<br>*(Cắt theo khoảng cách)* | • Kỹ năng thường (Skill 1–3) & Nội tại: **`64.0 blocks`** (`distSq <= 4096.0`)<br>• Kỹ năng Ultimate (Skill 4) & Boss Telegraph: **`96.0 blocks`** (`distSq <= 9216.0`) | Nếu khoảng cách từ `Camera.getPos()` đến `event.position()` vượt quá ngưỡng trên, bỏ qua hoàn toàn việc dựng lưới 3D và hạt phụ trợ của sự kiện đó trong frame hiện tại. |
| **2. Frustum Culling**<br>*(Cắt ngoài khung nhìn camera)* | Hộp bao `Box.of(event.position(), 2*R, 2*R, 2*R)` nằm ngoài `WorldRenderContext.frustum()` | Kiểm tra `context.frustum().isVisible(boundingBox)` trước khi gọi bất kỳ hàm `draw3D*` nào (ngoại trừ các tia beam dài hoặc dây `blood_tether_curse` nối giữa 2 điểm thì dùng hộp bao nối `start` và `end`). |
| **3. LOD 3 Mức Theo Khoảng Cách & FPS**<br>*(Dynamic Geometry & Particle LOD)* | • **`LOD 0 (High)`:** Khoảng cách `< 24m` VÀ `FPS >= 45` VÀ số Ultimate đang nổ $\le 4$.<br>• **`LOD 1 (Medium)`:** Khoảng cách `24m..48m` HOẶC **`FPS < 45`** HOẶC có `> 4` Ultimate đồng thời.<br>• **`LOD 2 (Low)`:** Khoảng cách `> 48m` HOẶC `FPS < 30`. | • **Ở `LOD 0`:** Vẽ đủ 8 lớp VFX; trần hạt tối đa `150 particles/skill thường`, `400 particles/Ultimate`; số phân đoạn lưới 3D `100%`.<br>• **Ở `LOD 1` (`FPS < 45` Throttle):** **Tự động cắt giảm `50%` mật độ hạt phụ trợ (Lớp 4)** (`75 particles/skill thường`, `200 particles/Ult`) và giảm `40%` số phân đoạn `segments/rings` của hình cầu/vòng xuyến; **giữ nguyên 100% Lớp 1 (Core), Lớp 5 (Impact) và Lớp 6 (Ground Telegraph)** để không ảnh hưởng khả năng nhận biết chiêu thức.<br>• **Ở `LOD 2`:** Tắt hoàn toàn Lớp 4 (Secondary Particles) và các mảng `GroundFirePatch` nhỏ; chỉ vẽ Lớp 1, Lớp 5, Lớp 6 với số phân đoạn `40%`. |
| **4. Giới Hạn Tổng Sự Kiện Đồng Thời**<br>*(Active Event Cap)* | Tối đa **`256 Events`** hoạt động trong `ClientVfxManager` | Nếu danh sách sự kiện vượt quá `256`, tự động thu hồi sự kiện kỹ năng thường cũ nhất (ưu tiên giữ lại sự kiện Ultimate và `s2c_boss_telegraph_decal`). |

### 4.2. Quy Tắc Tự Động Dọn Dẹp Bộ Nhớ (`Deterministic Lifecycle Cleanup`)
1. **Khi Projectile va chạm hoặc bị hủy (`Projectile Removal`):** Khi gói tin `"impact"` hoặc `"dissipate"` có cùng `instanceId` gửi tới, xóa ngay sự kiện `"projectile_spawn"` / `"projectile_update"` của `instanceId` đó để không bị bóng ma đạn bay xuyên qua mục tiêu.
2. **Khi Người chơi Chết, Đổi Dimension hoặc Ngắt kết nối (`World / Dimension Transition`):**
   - Trong mỗi frame tại `ClientVfxManager.render(context)`, kiểm tra `if (renderedWorld != context.world() || client.player == null || client.player.isDead())` $\rightarrow$ xóa sạch danh sách `ACTIVE_EVENTS`, `ACTIVE_SERPENTS`, `BOSS_TELEGRAPHS` để giải phóng bộ nhớ ngay lập tức.
3. **Khi Mục tiêu gắn Dấu ấn / Dây nối chết (`Entity Target Cleanup`):**
   - Với các hiệu ứng bám theo `entityId` (như `blood_tether_curse`, `chrono_paradox_reversal`), nếu `client.world.getEntityById(entityId) == null || !entity.isAlive()`, tự động chuyển hiệu ứng sang pha `dissipate` (`6 ticks`) rồi xóa bỏ.

---

## 5. QUY TẮC CÔNG CỤ TẠO TEXTURE VFX & DANH MỤC TEXTURE CẦN CHUẨN HÓA

### 5.1. Quy Tắc Bắt Buộc Về Công Cụ & Phong Cách Nghệ Thuật (`VFX Texture Authoring Rules` — `LOCKED`)
1. **Cấm tuyệt đối dùng script Python (`PIL`/`matplotlib`) hoặc ảnh AI thu nhỏ trực tiếp làm texture VFX:** Các ảnh AI thu nhỏ hoặc vẽ mờ bằng Python tạo ra hàng nghìn màu nhiễu và dung lượng hàng Megabyte (như lỗi của 2 file `water_formation_runes.png` `2.24 MB` và `water_ribbon.png` `1.08 MB` hiện tại).
2. **Chuẩn mực kỹ thuật cho mọi Texture VFX:**
   - Định dạng: `PNG Format32bppArgb` (có kênh Alpha trong suốt chuẩn xác).
   - Độ phân giải chuẩn: **`32×32`**, **`64×64`**, **`96×96`**, **`128×32`** (cho ribbon/trail), **`128×128`** hoặc **`256×256`** (cho pháp trận Ultimate & UV Atlas). Dung lượng mỗi file phải nằm trong khoảng **`200 Bytes – 35 KB`**.
   - Bảng màu: Mỗi hệ ma pháp sử dụng một **bảng màu Pixel-Art 6 bậc (`6-Step Color Ramp`)** từ màu viền tối đậm $\to$ màu thân nguyên tố $\to$ lõi sáng trắng/vàng nhạt, kết hợp dithering bàn cờ (`Bayer 2×2`) tương tự chuẩn của `tools/GenerateVfxTextures.java`.
3. **Tái sử dụng thông minh bằng Nhuộm Màu Đỉnh (`Vertex Color Tinting`) kết hợp Texture Nguyên Tố Đặc Trưng:**
   - Trong số **30 texture trong `textures/vfx/fire/`**, các texture có sắc độ trắng-vàng-cam trung tính như `impact_flash.png` (`64×64`), `impact_shockwave.png` (`128×128`), `energy_beam.png` (`64×128`), `ground_telegraph.png` (`128×128`), `magic_formation_core.png` (`192×192`), `rune_atlas.png` (`128×128`) có thể được tái sử dụng làm lớp nền hoặc nhân màu đỉnh (`ARGB Vertex Color`) cho các pha chớp sáng/xung kích, đồng thời bổ sung các texture đặc trưng riêng cho từng hệ trong `textures/vfx/<school>/`.

### 5.2. Danh Mục Thay Thế & Bổ Sung Texture VFX Pixel-Art Cho 17 Hệ

| Nhóm Tài Nguyên VFX | Trạng Thái Hiện Tại | Hành Động Chuẩn Hóa Cần Thực Hiện | Kích Thước & Bảng Màu 6 Bậc Chuẩn |
| :--- | :--- | :--- | :--- |
| **1. Hệ Hỏa (`textures/vfx/fire/`)** | Đã có đủ **30 PNG** (`181 KB`) + `flame_serpent_projectile.bbmodel` (`409 KB`). | **`KEEP` 100%** bộ 30 PNG và `.bbmodel` (chỉ xóa 4 file `.bak` ở Phase 0). | Đỏ thẫm `#2E0606` $\to$ Đỏ lửa `#B51B1B` $\to$ Cam `#FF6A00` $\to$ Vàng `#FFD541` $\to$ Trắng `#FFFFFF`. |
| **2. Hệ Thủy (`textures/vfx/water/`)** | Đang có 2 file quá khổ: `water_formation_runes.png` (`1254×1254`, `2.24 MB`) & `water_ribbon.png` (`2172×724`, `1.08 MB`). | **`REPLACE`** cả 2 file bằng bản pixel-art gọn nhẹ + thêm `water_bubble_shell.png` (`64×64`) và `water_splash_crest.png` (`96×96`). | Xanh vực thẳm `#071A3E` $\to$ Xanh biển `#145DA0` $\to$ Lam ngọc `#2ED1FF` $\to$ Bọt trắng `#E8FFFF`. |
| **3. Cụm 1 Còn Lại (`earth`, `wind`, `plant`)** | Chưa có thư mục riêng trong `textures/vfx/`. | Tạo bộ texture đặc trưng: `earth_rock_fracture.png` (`128×128`), `wind_slipstream_ribbon.png` (`128×32`), `plant_thorn_vine.png` (`128×32`), `plant_spore_leaf.png` (`32×32`). | • **Thổ:** Nâu đá `#2B1D14` $\to$ Hổ phách `#D48B28`<br>• **Phong:** Xanh lục nhạt `#1C4B42` $\to$ Bạc gió `#D8FFF5`<br>• **Mộc:** Xanh rêu `#143818` $\to$ Lục bảo `#52E868`. |
| **4. Cụm 2 (`lightning`, `ice`, `metal`, `poison`, `light`)** | Chưa có thư mục riêng trong `textures/vfx/`. | Tạo: `lightning_jagged_arc.png` (`128×32`), `ice_crystal_facet.png` (`64×64`), `ice_frost_ring.png` (`128×128`), `metal_blade_glint.png` (`64×64`), `poison_acid_bubble.png` (`64×64`), `light_holy_halo.png` (`192×192`). | • **Lôi:** Tím điện `#1E0B45` $\to$ Lam điện `#5CE1FF`<br>• **Băng:** Lam băng `#10345C` $\to$ Trắng băng `#E5F9FF`<br>• **Kim:** Xám thép `#2A2F38` $\to$ Vàng kim `#FFE082`<br>• **Độc:** Tím độc `#280E3B` $\to$ Lục axit `#76FF03`<br>• **Quang:** Vàng đồng `#6E470B` $\to$ Vàng thánh `#FFF9C4`. |
| **5. Cụm 3 (`shadow`, `sound`, `blood`, `gravity`)** | Chưa có thư mục riêng trong `textures/vfx/`. | Tạo: `shadow_umbral_smoke.png` (`96×96`), `sound_wave_rings.png` (`128×128`), `blood_crimson_tether.png` (`128×32`), `gravity_horizon_grid.png` (`192×192`). | • **Ám:** Đen tím `#0D0614` $\to$ Tím khói `#7E3FF2`<br>• **Âm Thanh:** Lam trầm `#0F2A3D` $\to$ Ngọc cộng hưởng `#4FFFB0`<br>• **Huyết:** Đỏ máu đông `#260309` $\to$ Đỏ tươi `#FF1744`<br>• **Trọng Lực:** Đen lỗ đen `#05020A` $\to$ Tím chân trời `#B388FF`. |
| **6. Cụm 4 (`spatial`, `chrono`, `chaos`) & Boss Telegraph** | Chưa có thư mục riêng trong `textures/vfx/`. | Tạo: `spatial_rift_crack.png` (`128×64`), `chrono_clockwork_dial.png` (`256×256`), `chaos_entropy_fractal.png` (`192×192`), `boss_telegraph_sector.png` (`128×128`), `boss_telegraph_line.png` (`64×128`). | • **Không Gian:** Xanh đêm `#080C24` $\to$ Bạc không gian `#82B1FF`<br>• **Thời Gian:** Nâu đồng hồ `#2B1E0D` $\to$ Vàng cát `#FFD740`<br>• **Hỗn Mang:** Đen hư vô `#0A000E` $\to$ Đỏ tím hỗn loạn `#FF0055` & `#AA00FF`. |

---

## 6. MẪU ĐẶC TẢ VFX CHUẨN (`VFX IMPLEMENTATION SPECIFICATION TEMPLATE`) & ÁNH XẠ CHI TIẾT HỆ HỎA / HỆ THỦY

### 6.1. Mẫu Đặc Tả VFX Chuẩn Cho Mọi Kỹ Năng (`VFX Implementation Specification Template`)

Khi lập trình bất kỳ kỹ năng nào trong 68 kỹ năng, AI / kỹ sư bắt buộc điền và tuân thủ cấu trúc 10 trường dưới đây:

```yaml
Skill_ID: "arcanaworld:<school>_<skill_name>"
School_And_Slot: "<School ID> — Slot <1..4> (<Role>)"
Server_Geometry_Contract:
  Cast_Type: "<INSTANT / SEQUENTIAL / ERUPTION / SKYFALL / TRANSFORMATION / ZONE>"
  Hitbox_Shape_And_Dimensions: "<ORIENTED_BOX / CONE / SPHERE / CYLINDER / LINE + kích thước mét>"
  Cast_Time_And_Duration_Ticks: "Cast <N> ticks · Active/VFX <M> ticks"
Multi_Layered_VFX_Composition:
  Layer_1_Core_Visual: "<Hàm dựng 3D + Texture + Kích thước + Màu ARGB>"
  Layer_2_Outer_Energy: "<Vòng xuyến / Vỏ cầu phụ + Tốc độ xoay>"
  Layer_3_Motion_Trail: "<Dải lụa / Ống nối đuôi + Thời gian lưu vết>"
  Layer_4_Secondary_Particles: "<Voxel 3D / Hạt Vanilla (Max 150 thường / 400 Ult; giảm 50% khi FPS < 45)>"
  Layer_5_Impact_Effect: "<Chớp sáng + Sóng xung kích Ease-Out Cubic>"
  Layer_6_Ground_Effect: "<Pháp trận / Telegraph Decal / GroundFirePatch / TemporaryBlockEntity Overlay>"
  Layer_7_Passive_Interaction: "<Hiệu ứng cộng hưởng với Nội tại Type A/B/C/D của hệ>"
  Layer_8_Dissipation: "<Hiệu ứng tan biến trong 20% thời gian cuối>"
Reusable_Code_Source: "<Phương thức / dòng code trong FireClientVfxRenderer / WaterClientVfxRenderer / FlameSerpentBbModel được tái sử dụng>"
Server_Client_Boundary_Check: "100% Visual-Only trên Client; không tự ý gây nổ/đốt block/đẩy lùi ngoài gói tin Server."
```

---

### 6.2. Bảng Ánh Xạ Chi Tiết Từ Code `FireClientVfxRenderer.java` Hiện Tại Sang 4 Kỹ Năng Chuẩn Hệ Hỏa (`arcanaworld:fire`)

Thay vì bỏ phí `4,117 dòng` code trong `FireClientVfxRenderer.java`, chúng ta trích xuất các tổ hợp hình học 3D đẹp nhất của 24 kỹ năng Hỏa cũ để kết tinh vào **4 Kỹ năng Hỏa chính thức** của `v2.2.0`:

| Kỹ Năng Chuẩn (`v2.2.0` File `03`) | Thông Số Server (`Cast · Range · Hitbox`) | Nguồn Code Tái Sử Dụng Trong `FireClientVfxRenderer.java` | Cấu Trúc 8 Lớp VFX Đa Tầng Khi Thực Thi (`Multi-Layered Composition`) |
| :--- | :--- | :--- | :--- |
| **1. `fire_spark_slash`**<br>*(Hỏa Thiểm Kiếm — Skill 1)* | • Cast: `4 ticks`<br>• Range: `4.0m`<br>• Hitbox: `ORIENTED_BOX` `1.5×1.5×4.0m`<br>• Max Target: `3` | Tái sử dụng cung chém lưỡi liềm 3D của `"thermal_edge"` / `"cinder_reversal"` kết hợp tia lửa của `"fire_bolt"`. | • **L1 (Core):** 3 ống cong `draw3DTaperedTube` ghép thành lưỡi kiếm lửa hình bán nguyệt quét góc `110°` dài `4.0m` (`flame_slash.png`, màu `#FFFFFF` $\to$ `#FF6A00`).<br>• **L2 (Outer):** Vòng xuyến nghiêng `draw3DOrientedTorusRing` bám theo mặt phẳng nhát chém (`flame_ribbon.png`).<br>• **L3 (Trail):** Vệt lụa lửa `drawRibbonTrail` lưu ảnh `6 ticks` sau lưng lưỡi kiếm.<br>• **L4 (Particles):** `8` khối `draw3DVoxelBox` (`fire_spark.png`, `0.08m`) bắn văng theo hướng chém.<br>• **L5 (Impact):** Chớp sáng `impact_flash.png` (`r = 0.6m`, `3 ticks`) trên từng mục tiêu trúng đòn.<br>• **L6 (Ground):** Vệt xém mặt đất ngắn dọc theo `4.0m` trước mặt (`ground_telegraph.png`).<br>• **L7 (Passive):** Mục tiêu trúng đòn hiện vòng `burn_status.png` mỏng quanh thân (`fire_ember_affinity` `2.0s`).<br>• **L8 (Dissipation):** Lưỡi kiếm tan thành tàn lửa `fire_dissipation.png` trong `4 ticks` cuối. |
| **2. `fire_thermal_vortex`**<br>*(Vòng Xoáy Hỏa Tụ — Skill 2)* | • Cast: `10 ticks`<br>• Range: `8.0m`<br>• Hitbox: `SPHERE` `r = 5.0m` (`3.0s` / `60 ticks`)<br>• Hiệu ứng: Kéo nhẹ về tâm · Max `8` | Tái sử dụng vòng xoáy hút hướng tâm của `"molten_core"` / `"ember_snare"` + cột lốc của `"flame_domain"` + `GroundFirePatch`. | • **L1 (Core):** Quả cầu lõi nhiệt `draw3DSphere` (`solar_core.png`, `r = 0.9m`) xoay tốc độ cao ở tâm điểm cách mặt đất `1.0m`.<br>• **L2 (Outer):** 3 vòng xuyến `draw3DTorusRing` (`infernal_ring.png`) có bán kính thu dần từ `5.0m` $\to$ `1.2m` theo hàm xoắn ốc hướng tâm (`inward spiral`), thể hiện trực quan lực hút kéo quái vào tâm!<br>• **L3 (Trail):** 6 dải lụa `flame_ribbon.png` uốn cong từ rìa `5.0m` hút vào lõi.<br>• **L4 (Particles):** `20` hạt `fire_spark.png` chuyển động xoắn ốc vào tâm (`giảm còn 10 hạt nếu FPS < 45`).<br>• **L5 (Impact):** Mỗi nhịp gây sát thương mỗi giây (`20 ticks`) phát 1 sóng xung kích ngược vào tâm.<br>• **L6 (Ground):** Pháp trận `magic_formation_runes.png` bán kính chuẩn `5.0m` xoay dưới đất + `16` mảng `GroundFirePatch`.<br>• **L8 (Dissipation):** Khi hết `3.0s`, vòng xoáy co rút về `0.2m` rồi bung nhẹ tàn tro. |
| **3. `fire_serpent_surge`**<br>*(Hỏa Xà Trùng Kích — Skill 3)* | • Cast: `8 ticks`<br>• Range: `22.0m`<br>• Hitbox: Rồng lửa 3D $\to$ Vòng nổ `r = 4.0m`<br>• Max Target: `8` | **Tái sử dụng 100% `FlameSerpentBbModel.java`** (`flame_serpent_projectile.bbmodel` 242 khối + `SerpentTrail` 18 đốt trong `FireClientVfxRenderer:139-290`) kết hợp vòng nổ `"infernal_ring"`. | • **L1 (Core):** Mô hình 3D **Hỏa Xà (`FlameSerpentBbModel`)** uốn lượn 18 đốt xương dọc theo đường bay `22.0m` với hoạt ảnh `Launch` $\to$ `Travel`.<br>• **L2 (Outer):** Các vòng lửa `draw3DOrientedTorusRing` (`flame_serpent_body.png`) bao quanh cổ và thân rồng.<br>• **L3 (Trail):** Chuỗi cột lửa thấp và vệt `fire_trail.png` cháy âm ỉ dọc theo đường rồng trườn qua.<br>• **L4 (Particles):** Vảy lửa 3D (`draw3DVoxelBox`) rơi ra từ bờm và đuôi Hỏa Xà.<br>• **L5 (Impact — Biến đổi `11. Transformation`):** Khi chạm đích, `FlameSerpentBbModel` chạy hoạt ảnh `Impact`, đồng thời biến đổi thành vòng sóng lửa bán kính `4.0m` (`draw3DTorusRing` + `explosion_burst.png`) gây sát thương phụ.<br>• **L6 (Ground):** Pháp trận `infernal_ring.png` (`r = 4.0m`) + `20` mảng `GroundFirePatch` tại điểm nổ.<br>• **L8 (Dissipation):** Chạy hoạt ảnh `Dissipate` của `.bbmodel`, thân rồng hóa thành tro sáng bay lên. |
| **4. `fire_meteor_cataclysm`**<br>*(Hỏa Ngục Thiên Tai — Skill 4 Ultimate)* | • Cast: `30 ticks` (`1.5s`)<br>• Range: `30.0m`<br>• Hitbox: `SPHERE` `r = 10.0m` + Vùng đất cháy `5.0s`<br>• Max Target: `16` | Tái sử dụng thiên thạch giáng trần của `"falling_ember"` + đa tầng pháp trận của `"law_of_flame"` / `"final_ember"` (nhưng **bỏ hoàn toàn việc phá hủy block** và khóa bán kính chuẩn `10.0m`). | • **Pha Niệm (`0..30 ticks` — Telegraph):**<br>  - **L6 (Ground Telegraph):** Vẽ pháp trận kép `magic_formation_runes.png` + `ground_telegraph.png` bán kính đúng **`10.0m`** trên mặt đất và 1 vòng cổ ngữ trên bầu trời ở độ cao `Y + 18.0m`.<br>• **Pha Giáng Trần & Nổ (`Impact` + `5.0s`):**<br>  - **L1 (Core):** Khối cầu thiên thạch 3D `draw3DSphere` (`meteor_core.png`, `r = 2.8m`) bọc đá nóng chảy lao chéo từ độ cao `+18m` xuống tâm.<br>  - **L2 (Outer):** Vỏ hào quang `solar_core.png` (`r = 3.5m`) và đuôi trụ lửa `draw3DTaperedTube` kéo dài phía sau thiên thạch.<br>  - **L5 (Impact):** Chớp sáng trắng `impact_flash.png` + 2 sóng xung kích `draw3DTorusRing` nở rộng từ `1.0m` ra **`10.0m`** + cột lửa `drawVerticalCylinder` cao `12.0m`.<br>  - **L6 (Ground & `TemporaryBlockEntity`):** Phủ lớp decal dung nham nóng chảy lên tối đa `24` khối `TemporaryBlockEntity` và `36` mảng `GroundFirePatch` trong `5.0s` (`100 ticks`), tự động mờ dần khi khối tạm hoàn nguyên về block gốc! |

---

### 6.3. Bảng Ánh Xạ Chi Tiết Từ Code `WaterClientVfxRenderer.java` Hiện Tại Sang 4 Kỹ Năng Chuẩn Hệ Thủy (`arcanaworld:water`)

Sau khi thay thế 2 file `water_formation_runes.png` và `water_ribbon.png` bằng bản pixel-art gọn nhẹ, `WaterClientVfxRenderer.java` được nâng cấp để kết xuất **4 Kỹ năng Thủy chính thức**:

| Kỹ Năng Chuẩn (`v2.2.0` File `03`) | Thông Số Server (`Cast · Range · Hitbox`) | Nguồn Code Tái Sử Dụng Trong `WaterClientVfxRenderer` + `ProceduralVfxPrimitives` | Cấu Trúc 8 Lớp VFX Đa Tầng Khi Thực Thi (`Multi-Layered Composition`) |
| :--- | :--- | :--- | :--- |
| **1. `water_jet_needle`**<br>*(Tiễn Thủy Áp — Skill 1)* | • Cast: `2 ticks` (`03. Sequential`)<br>• Range: `20.0m`<br>• Hitbox: 3 tia Ray `r = 0.3m`<br>• Hiệu ứng: Gắn `Wet` `4.0s` · Max `2/tia` | Tái sử dụng đường ngắm đa làn trong `WaterClientVfxRenderer:120` kết hợp `draw3DTaperedTube` từ `ProceduralVfxPrimitives`. | • **L1 (Core):** 3 mũi kim nước áp suất cao phóng tuần tự (cách nhau `2 ticks`), mỗi tia là một `draw3DTaperedTube` dài `20.0m`, bán kính gốc `0.18m` thuôn nhọn về `0.04m` (`#FFFFFF` $\to$ `#2ED1FF`).<br>• **L2 (Outer):** Vòng xoắn ốc mảnh bằng `water_ribbon.png` cuốn quanh trục của từng tia nước.<br>• **L4 (Particles):** Hạt bọt nước pixel (`water_splash_crest.png`) bắn dọc theo tia.<br>• **L5 (Impact):** Vòng gợn sóng nước `draw3DOrientedTorusRing` (`r = 0.8m`) bung ra tại điểm xuyên qua mục tiêu.<br>• **L7 (Passive):** Mục tiêu đang có `Wet` trúng đòn phát sóng áp lực xanh ngọc (`water_tidal_response` đẩy lùi `1.5m`). |
| **2. `water_bubble_prison`**<br>*(Thủy Ngục Trọng Áp — Skill 2)* | • Cast: `6 ticks`<br>• Range: `12.0m`<br>• Hitbox: `SPHERE` `r = 1.5m` (`2.5s`)<br>• Hiệu ứng: Treo quái thường `2.5s` (Boss: Slow `40%`) | Tái sử dụng `draw3DSphere` + `draw3DOrientedTorusRing` từ `ProceduralVfxPrimitives` với texture `water_bubble_shell.png`. | • **L1 (Core):** Quả cầu nước 3D bán trong suốt `draw3DSphere` (`water_bubble_shell.png`, `r = 1.5m`, `alpha = 0.55`) bao bọc quanh mục tiêu, co giãn nhẹ theo hàm `sin(age * 0.3)`.<br>• **L2 (Outer):** 2 vòng đai dòng chảy `draw3DOrientedTorusRing` (`water_ribbon.png`, `r = 1.65m`) quay chéo góc `45°` giữ chặt quả cầu.<br>• **L4 (Particles):** Các bong bóng nhỏ (`textures/particle/bubble.png`) nổi từ đáy lên đỉnh quả cầu.<br>• **L6 (Ground):** Đĩa pháp trận nước `water_formation_runes.png` (`r = 1.5m`) xoay dưới chân mục tiêu bị giam.<br>• **L8 (Dissipation):** Khi hết `2.5s`, quả cầu vỡ tung thành vòng sóng xung kích nước và hạt bọt bắn ra xung quanh. |
| **3. `water_tidal_wave`**<br>*(Sóng Thần Xuyên Phá — Skill 3)* | • Cast: `12 ticks`<br>• Range: `16.0m`<br>• Hitbox: Sóng rộng `6.0m × cao 3.5m`<br>• Hiệu ứng: Đẩy lùi `4.0m`, xóa cháy đồng minh | Tái sử dụng hàm dựng tường/dải lụa `drawWallPreview` & `drawRibbon` trong `WaterClientVfxRenderer:165-195` nâng cấp thành đầu sóng cong 3D. | • **L1 (Core):** Khối sóng thần 3D rộng `6.0m`, cao `3.5m` ghép từ chuỗi mặt cong `water_ribbon.png` uốn vòm về phía trước (`crest curve`), lướt dọc theo `16.0m`.<br>• **L2 (Outer):** Bờm bọt sóng trắng xóa (`water_splash_crest.png`, `#E8FFFF`) cuộn tròn trên đỉnh sóng ở độ cao `3.2m–3.5m`.<br>• **L3 (Trail):** Vệt nước chảy tràn trên mặt đất phía sau lưng con sóng (`drawGroundDecal` kéo dài).<br>• **L4 (Particles):** Màn sương nước và giọt bắn tung tóe hai bên sườn sóng (khi chạm đồng minh đang bị `Burn`, phát hiệu ứng hơi nước trắng xóa lửa).<br>• **L5 & L8:** Khi đi hết `16.0m`, con sóng đổ ập xuống tạo vòng sóng lan rộng rồi rút xuống đất. |
| **4. `water_leviathan_maelstrom`**<br>*(Vực Sâu Thôn Tính — Skill 4 Ultimate)* | • Cast: `25 ticks`<br>• Range: `24.0m`<br>• Hitbox: `CYLINDER` `r = 12.0m` (`4.0s` / `80 ticks`)<br>• Hiệu ứng: Kéo xoáy nước `4.0s`, gắn `Wet` · Max `16` | Tái sử dụng vòng xoáy maelstrom trong `WaterClientVfxRenderer:160` kết hợp `drawVerticalCylinder` và `draw3DTorusRing` từ `ProceduralVfxPrimitives`. | • **Pha Niệm (`0..25 ticks`):** Vẽ pháp trận vực thẳm `water_formation_runes.png` bán kính đúng **`12.0m`** màu xanh lam thẫm `#071A3E` $\to$ `#2ED1FF`.<br>• **Pha Xoáy Nước (`4.0s` / `80 ticks`):**<br>  - **L1 (Core):** Phễu xoáy nước 3D khổng lồ tạo bởi 6 tầng `draw3DTorusRing` xếp chồng từ mặt đất (`r = 3.0m`) mở rộng lên cao `4.5m` (`r = 12.0m`), quay xoáy ngược chiều kim đồng hồ với tốc độ tăng dần về tâm.<br>  - **L2 (Outer):** Thành tường nước `drawVerticalCylinder` (`r = 12.0m`, cao `3.0m`, `water_ribbon.png`, `alpha = 0.45`) bao quanh biên.<br>  - **L3 (Motion Trail):** 8 dải dòng chảy ngầm cuốn từ rìa `12.0m` hút thẳng vào mắt bão ở tâm.<br>  - **L4 (Particles):** Cột bọt nước và bóng Leviathan ẩn hiện trong lòng xoáy (`cắt 50% hạt phụ nếu FPS < 45`).<br>  - **L8 (Dissipation):** Cột nước sụp xuống ở tick `70..80`, để lại mặt đất ướt đẫm mờ dần. |

---

## 7. BẢNG PHÂN NHÓM KIẾN TRÚC VFX ĐA LỚP CHO 15 HỆ MA PHÁP CÒN LẠI (60 KỸ NĂNG) & BOSS TELEGRAPH

Toàn bộ 15 hệ còn lại (60 kỹ năng chủ động) sử dụng chung thư viện `ProceduralVfxPrimitives` và `VfxBufferPool` theo bảng thiết kế dưới đây:

### 7.1. Cụm 1 Còn Lại: Thổ (`earth`), Phong (`wind`), Mộc (`plant`)

| Hệ Ma Pháp | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **3. Hệ Thổ**<br>(`earth`)<br>*Màu: Nâu đá `#2B1D14` $\to$ Hổ phách `#D48B28`* | **`earth_pebble_burst`**<br>• Core: Khối đá đa diện `draw3DVoxelBox` (`0.8m`) xoay nhanh.<br>• Impact: Vỡ thành 6 mảnh đá nhỏ + vòng bụi đất `r = 1.2m`. | **`earth_bulwark_wall`**<br>• Eruption: Đặt $\le 15$ `TemporaryBlockEntity` (`5×3×1m`) trồi lên từ mặt đất.<br>• Ground: Vết nứt `earth_rock_fracture.png` dọc chân tường + chữ rune vàng hổ phách bảo vệ trong `5.0s`. | **`earth_spike_line`**<br>• Chain Eruption: Chuỗi 8 mũi gai đá hình chóp `draw3DTaperedTube` (4 cạnh) trồi tuần tự dọc đường thẳng `15.0m × 2.0m`, hất tung mục tiêu `2.0m`. | **`earth_continental_fracture`**<br>• Telegraph `20 ticks`: Pháp trận địa chấn `r = 14.0m`.<br>• Impact: Mặt đất nứt toạc thành 12 đường khe vực phát sáng vàng cam + 3 vòng sóng chấn động `draw3DTorusRing` (`r = 14.0m`) làm choáng `2.0s`. |
| **4. Hệ Phong**<br>(`wind`)<br>*Màu: Lục gió `#1C4B42` $\to$ Bạc `#D8FFF5`* | **`wind_razor_blade`**<br>• Core: Lưỡi gió hình trăng khuyết `1.8m` (`wind_slipstream_ribbon.png`) bay nhanh `18.0m`.<br>• Trail: 2 dải khí mảnh cắt không khí hai bên. | **`wind_slipstream_dash`**<br>• Mobility: Ống khí động học `draw3DTaperedTube` bao quanh người chơi khi lướt `10.0m`, để lại 3 vòng gió `draw3DOrientedTorusRing` làm chậm kẻ bám đuôi `25%`. | **`wind_typhoon_vortex`**<br>• Recursive AoE: Cột lốc chính `r = 3.0m` ghép từ các vòng xuyến nghiêng, sau đó tách làm 4 lốc xoáy con `r = 2.0m` quét xoay tròn trong `4.0s`. | **`wind_vacuum_tempest`**<br>• Constellation Ult: Pháp trận lục giác `r = 12.0m` + lồng cầu chân không `draw3DSphere` kết hợp 20 vệt kiếm gió `drawRibbonTrail` chém chéo liên hoàn khắp vùng trong `4.0s`. |
| **5. Hệ Mộc**<br>(`plant`)<br>*Màu: Rêu `#143818` $\to$ Lục bảo `#52E868`* | **`plant_thorn_dart`**<br>• Core: Mũi tên gai gỗ `draw3DTaperedTube` (`0.4m`) kèm hạt bào tử xanh lục; khi trúng quái thật có tia sáng lục bảo bay về hồi `1.0 HP`. | **`plant_grasping_roots`**<br>• Organic Root: 8 dây leo 3D (`plant_thorn_vine.png`) trồi lên từ vòng tròn `r = 3.5m` quấn quanh chân tối đa 4 mục tiêu trong `2.2s`. | **`plant_bramble_patch`**<br>• Hazard Zone: Thảm gai `8.0×8.0m` trên mặt đất với các vòm dây gai 3D đan chéo và bào tử bay lơ lửng trong `4.0s`. | **`plant_primeval_grove`**<br>• Ultimate Support: Triệu hồi thân Cây Thần 3D ở tâm (`drawVerticalCylinder` + tán lá sáng) và vòng sóng sinh mệnh lục-vàng `r = 14.0m` hồi `20% Max HP` đồng minh trong `5.0s`. |

### 7.2. Cụm 2: Lôi (`lightning`), Băng (`ice`), Kim (`metal`), Độc (`poison`), Quang (`light`)

| Hệ Ma Pháp | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **6. Hệ Lôi**<br>(`lightning`)<br>*Màu: Tím điện `#1E0B45` $\to$ Lam điện `#5CE1FF`* | **`lightning_jolt`**<br>• Chain Ray: Tia sét gấp khúc 8 đoạn `draw3DTaperedTube` (`18.0m`), tự động vẽ tia nảy (`5.0m`) sang tối đa 2 mục tiêu phụ + nạp hạt điện vào vòng `Voltage` của người chơi. | **`lightning_flash_step`**<br>• Blink: Để lại bóng ảnh điện (`afterimage_silhouette.png` nhuộm lam điện) tại điểm xuất phát và tia chớp nối thẳng tới đích `11.0m`. | **`lightning_pylon_array`**<br>• Multi-Point Cage: 4 cột thu lôi 3D cắm ở 4 góc hình vuông `6.0×6.0m`, phóng các tia lưới điện ngang nối liền 4 cột trong `4.0s`. | **`lightning_thunder_lance`**<br>• Skyfall EMP: Pháp trận `r = 10.0m` (`24 ticks`) $\to$ Ngọn giáo Thiên Lôi khổng lồ giáng từ độ cao `+24m` xuống đất, bung vòm cầu EMP `draw3DSphere` (`r = 10.0m`) làm choáng `1.8s`. |
| **7. Hệ Băng**<br>(`ice`)<br>*Màu: Lam băng `#10345C` $\to$ Trắng băng `#E5F9FF`* | **`ice_shard_flurry`**<br>• Sequential: 3 mũi tinh thể băng 6 cạnh (`draw3DTaperedTube` `sides=6`, `ice_crystal_facet.png`) phóng liên tiếp, để lại đuôi tuyết lấp lánh. | **`ice_glacial_wall`**<br>• Barrier: Dựng tường băng `TemporaryBlockEntity` (`5×3×1m`) trong `5.0s` với lớp vỏ tinh thể trong suốt phát sáng và sương lạnh tỏa ra ở chân tường. | **`ice_blizzard_nova`**<br>• Suspension AoE: 12 khối tinh thể băng treo lơ lửng trên cao hội tụ đồng loạt vào tâm vùng `r = 5.0m`, đóng băng mục tiêu `1.2s` (hiện lồng băng 3D quanh mục tiêu). | **`ice_absolute_zero`**<br>• Ultimate Freeze: Pháp trận bông tuyết 6 cánh `r = 12.0m` (`25 ticks`) $\to$ Đóng băng tức thời toàn vùng (`18.0 Ice Dmg`), sau đó vòm băng nứt vỡ tạo sóng xung kích mảnh băng (`24.0 Ice Dmg`). |
| **8. Hệ Kim**<br>(`metal`)<br>*Màu: Thép `#2A2F38` $\to$ Vàng kim `#FFE082`* | **`metal_shrapnel_needle`**<br>• Core: Thanh phi kiếm thép 3D sắc lẹm (`metal_blade_glint.png`) xoay trục dọc bay `20.0m`, xuyên qua 2 mục tiêu kèm tia lửa kim loại khi va chạm. | **`metal_magnetic_grasp`**<br>• Cone Pull: Sóng từ trường hình quạt `60°` dài `10.0m` với các vòng cung kim loại kéo mục tiêu về phía trước và khóa chân bằng vòng kiềng thép `1.8s`. | **`metal_sword_storm`**<br>• Blade Storm: 16 thanh kiếm ánh kim 3D bay lượn thành vòng xoáy bán kính `4.5m` chém liên hoàn trong `3.0s`. | **`metal_colossus_aegis`**<br>• Ultimate Cleave & Shield: Cự kiếm Colossus 3D bổ xuống vùng hình nón `8.0×10.0m` đồng thời dựng vòm khiên lục giác vàng kim (`15% Max HP`) quanh người chơi trong `4.0s`. |
| **9. Hệ Độc**<br>(`poison`)<br>*Màu: Tím độc `#280E3B` $\to$ Lục axit `#76FF03`* | **`poison_acid_spit`**<br>• Core: Khối cầu axit sủi bọt `draw3DSphere` (`poison_acid_bubble.png`), nổ văng giọt ăn mòn `r = 1.5m` làm bốc khói xanh trên giáp mục tiêu. | **`poison_miasma_veil`**<br>• Smoke Zone: Vòm sương độc `r = 4.5m` gồm 3 lớp vòng khí tím-lục xoay chậm và hạt bào tử làm mù tầm nhìn AI trong `4.0s`. | **`poison_epidemic_burst`**<br>• Chain Contagion: Gắn ấn ký sinh học xoay tròn trên ngực mục tiêu; khi mục tiêu mất `15% HP`, ấn ký phát nổ phóng tia độc lan sang `5.0m`. | **`poison_plague_deluge`**<br>• Skyfall Rain: Đám mây độc tím đen ở độ cao `+12m` trút hàng chục tia mưa axit `draw3DTaperedTube` xuống vùng trụ `r = 10.0m` suốt `5.0s`. |
| **10. Hệ Quang**<br>(`light`)<br>*Màu: Vàng đồng `#6E470B` $\to$ Vàng thánh `#FFF9C4`* | **`light_beam_lance`**<br>• Instant Beam: Tia laze ánh sáng thẳng tắp `0.5×24.0m` (`draw3DTaperedTube` lõi trắng `#FFFFFF`, vỏ vàng `#FFF176`) kèm vòng halo tại đầu nòng tay. | **`light_purifying_bloom`**<br>• Cleanse & Heal: Đóa sen/vòng hào quang thánh khiết `light_holy_halo.png` bung nở bán kính `6.0m` quanh người chơi, cột sáng nhỏ bao lấy từng đồng minh được xóa debuff và hồi `6.0 HP`. | **`light_solar_flare`**<br>• Constellation Burst: Quả cầu thái dương `draw3DSphere` (`solar_core.png`) treo giữa không trung tỏa 8 tia nắng chói lòa trong vùng `r = 5.0m` làm mù quái `2.0s`. | **`light_divine_retribution`**<br>• Ultimate Pillar: Pháp trận thánh giá `r = 8.0m` (`24 ticks`) $\to$ Cột sáng Thánh Phạt `drawVerticalCylinder` đường kính `8.0m`, cao `20.0m` giáng xuống, vừa gây `38.0 Light Dmg` vừa bảo hộ đồng minh bên trong. |

### 7.3. Cụm 3 & Cụm 4: Ám (`shadow`), Âm Thanh (`sound`), Huyết (`blood`), Trọng Lực (`gravity`), Không Gian (`spatial`), Thời Gian (`chrono`), Hỗn Mang (`chaos`)

| Hệ Ma Pháp | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **11. Hệ Ám**<br>(`shadow`) | **`shadow_dagger_strike`**<br>Mũi gai bóng tối trồi xiên từ cái bóng dưới chân mục tiêu (`15.0m`), bùng khói tím đen khi đang ở `Ambush Stance`. | **`shadow_grave_grasp`**<br>Đầm lầy bóng tối `r = 4.0m` (`shadow_umbral_smoke.png`) với các bàn tay/dây xích bóng đêm giữ chặt chân `2.0s`. | **`shadow_mirage_slash`**<br>3 phân thân bóng tối (`afterimage_silhouette.png` nhuộm đen tím) lao chéo từ 3 đỉnh tam giác hội tụ vào tâm `r = 4.5m`. | **`shadow_eclipse_annihilation`**<br>Vòm cầu Nhật Thực `r = 14.0m` nhuộm tối bầu trời cục bộ kèm 6 đường kiếm khí đen-tím chém ngang dọc trong `3.0s`. |
| **12. Hệ Âm Thanh**<br>(`sound`) | **`sound_ripple_dart`**<br>Chuỗi 5 vòng sóng siêu tần `draw3DOrientedTorusRing` nở rộng dọc hình nón `45°` dài `12.0m`, làm méo không khí và ngắt chiêu. | **`sound_barrier_wall`**<br>Vòm cầu sóng âm `draw3DSphere` (`r = 3.5m`, `sound_wave_rings.png`) rung động quanh người chơi trong `3.0s`, làm lệch đạn đạo. | **`sound_resonance_shatter`**<br>Đặt quả cầu âm thoa tại đích `16.0m`, rung 3 nhịp rồi nổ sóng xung kích cộng hưởng `r = 5.0m` phá khiên/phá băng. | **`sound_cacophony_ruin`**<br>Trận đồ giao hưởng `r = 14.0m` với 8 cột sóng tần số đứng xung quanh và sóng âm 3D dội vào tâm làm choáng `1.8s`. |
| **13. Hệ Huyết**<br>(`blood`) | **`blood_spike_lance`**<br>Mũi giáo huyết tinh `0.6×2.5m` phóng thẳng `18.0m` để lại vệt giọt máu đỏ thẫm và hiệu ứng `bleeding` quanh mục tiêu. | **`blood_tether_curse`**<br>Dây xích máu 3D `draw3DTaperedTube` (`blood_crimson_tether.png`) nối trực tiếp từ ngực người chơi tới mục tiêu (`<=16m`), xung nhịp đỏ mỗi khi truyền `20%` sát thương. | **`blood_boiling_surge`**<br>Hồ máu sôi trào `r = 5.0m` trên mặt đất với các cột máu phun trào giữ chậm mục tiêu `40%` trong `2.5s`. | **`blood_crimson_dragon`**<br>Triệu hồi Huyết Long 3D (tái sử dụng `FlameSerpentBbModel` với bảng màu đỏ huyết `#260309` $\to$ `#FF1744`) càn quét đường thẳng `4.5×24.0m`. |
| **14. Hệ Trọng Lực**<br>(`gravity`) | **`gravity_pulse_blast`**<br>Sóng nén trọng trường hình nón `60°` dài `8.0m` gồm các mặt phẳng lưới tím đen đẩy văng mục tiêu `5.0m`. | **`gravity_zero_field`**<br>Vòm cầu Vô Trọng Lực `r = 5.0m` (`gravity_horizon_grid.png`) với các viên đá cuội và hạt sáng bay lơ lửng lên cao trong `2.5s`. | **`gravity_singularity_pull`**<br>Quả cầu Lỗ Đen tuyệt đối (`lõi đen #000000`, đĩa bồi tụ tím sáng `draw3DTorusRing`) hút quái và bẻ cong đường bay đạn đạo trong `r = 6.0m`. | **`gravity_event_horizon`**<br>Trụ trọng lực siêu nặng `r = 12.0m` ép bẹp không gian từ trên cao xuống sàn (`14.0 Dmg` + `Grounded 2.5s`) rồi sụp nổ vào tâm (`30.0 Dmg`). |
| **15. Hệ Không Gian**<br>(`spatial`) | **`spatial_rift_blade`**<br>Lưỡi cắt không gian `2.5×0.8m` (`spatial_rift_crack.png`) để lại vết nứt kính vỡ xanh bạc tồn tại `8 ticks` giữa không trung. | **`spatial_swap_matrix`**<br>2 khung cổng ma trận hình thoi xoay ngược chiều xuất hiện đồng thời tại vị trí người chơi và mục tiêu (`20.0m`), chớp sáng hoán đổi tọa độ. | **`spatial_gate_barrage`**<br>Mở 8 vòng cổng không gian vàng-bạc (`draw3DOrientedTorusRing`) lơ lửng trên đầu, bắn 8 tia năng lượng hội tụ vào vùng `r = 5.0m`. | **`spatial_reality_severance`**<br>Vết rách thực tại khổng lồ rộng `8.0m × dài 22.0m` tách đôi mặt đất và bầu trời bằng hiệu ứng lăng kính không gian đen-bạc. |
| **16. Hệ Thời Gian**<br>(`chrono`) | **`chrono_velocity_arrow`**<br>Vòng đồng hồ La Mã hiện trước tay (`6 ticks`) rồi bắn tia sáng vàng kim tốc độ cực cao dài `26.0m` xuyên qua không gian. | **`chrono_deceleration_zone`**<br>Mặt đồng hồ cổ ngữ `chrono_clockwork_dial.png` (`r = 6.0m`) quay chậm từng nấc dưới mặt đất cùng vòm cầu làm chậm đạn đạo `50%`. | **`chrono_paradox_reversal`**<br>Bánh răng thời gian 3D treo trên đầu mục tiêu trong `4.0s`, đổi màu từ vàng sang đỏ theo lượng sát thương tích lũy rồi quay ngược phát nổ. | **`chrono_absolute_stasis`**<br>Đại pháp trận Thời Không `r = 15.0m` (`30 ticks`) $\to$ Khóa đứng thời gian `3.0s` với các kim đồng hồ 3D khổng lồ quay quanh biên rồi vỡ tung khi hết Stasis. |
| **17. Hệ Hỗn Mang**<br>(`chaos`) | **`chaos_entropy_bolt`**<br>Mũi đạn biến thiên hình thái liên tục giữa khối cầu, khối lập phương và vòng xoắn đỏ-tím (`#FF0055` / `#AA00FF`) dọc đường bay `20.0m`. | **`chaos_rift_trap`**<br>Bẫy dị điểm fractal `chaos_entropy_fractal.png` (`r = 4.0m`) nằm phục dưới đất, bung lồng tia hỗn loạn khi kẻ địch bước vào. | **`chaos_entropy_nova`**<br>Quả cầu Hỗn Mang nổ tại tâm `r = 4.0m` rồi phóng tiếp 8 tia năng lượng đệ quy ra xung quanh (`r = 3.0m` mỗi tia). | **`chaos_genesis_collapse`**<br>Trận đồ Khởi Nguyên Diệt Thế `r = 14.0m` (`35 ticks`): kết hợp chòm sao trên không, lỗ đen hỗn mang ở tâm và lớp `TemporaryBlockEntity` hóa thạch tím đen trong `5.0s`. |

---

### 7.4. Đặc Tả Bộ Dựng Vòng Cảnh Báo Đòn Đánh Boss (`BossTelegraphDecalRenderer` — `s2c_boss_telegraph_decal`)

Để đảm bảo tính công bằng trong các trận chiến với Mini-Boss (`void_stalker`) và 2 World Boss 3-Phase (`flame_serpent_sovereign`, `entropy_sovereign`), gói tin `s2c_boss_telegraph_decal` (`bossId`, `shapeType`, `pos`, `yaw`, `width`, `length`, `warnTicks`) được kết xuất bằng `BossTelegraphDecalRenderer`:
1. **`SHAPE_CIRCLE (0)`:** Vẽ vòng tròn giới hạn ngoài cố định ở bán kính `width` (`alpha = 0.85`, màu đỏ cam `#FF2A00` cho Hỏa Xà hoặc tím hồng `#D500F9` cho Chúa Tể Hỗn Mang) + một vòng tròn bên trong nở dần từ `0.0` ra `width` khớp đúng tiến độ `progress = currentAge / warnTicks`. Khi vòng trong chạm viền vòng ngoài (`progress == 1.0`) là đúng tick Server phát đòn!
2. **`SHAPE_CONE (1)`:** Vẽ hình quạt góc mở `width` độ, bán kính `length` mét hướng theo góc `yaw` cho các đòn quét đuôi / phun hơi thở.
3. **`SHAPE_LINE_BOX (2)`:** Vẽ hành lang chữ nhật rộng `width` mét, dài `length` mét hướng theo `yaw` với các mũi tên chạy dọc hành lang cho các đòn lao thẳng hoặc chém không gian.
4. **Ưu tiên hiển thị tuyệt đối:** `BossTelegraphDecalRenderer` không bao giờ bị cắt bỏ bởi `ClientParticleLimitConfig` khi `FPS < 45` (chỉ áp dụng Distance Culling ở `96.0 blocks`), đảm bảo người chơi luôn nhìn thấy vùng nguy hiểm của Boss trong mọi điều kiện cấu hình máy.

---

## 8. CÁC ĐIỂM CẦN XÁC NHẬN THÊM VỚI CHỦ DỰ ÁN & KẾ HOẠCH KIỂM THỬ NGHIỆM THU VFX

### 8.1. Các Điểm Cần Chủ Dự Án Xác Nhận (`Owner Confirmation Points`)
1. **Tái sử dụng Mô hình 3D `.bbmodel` của Hỏa Xà cho Hệ Huyết (`blood_crimson_dragon`):**
   - Kỹ năng Ultimate hệ Huyết (`blood_crimson_dragon` — *Huyết Long Bộc Phát*) có cùng bản chất triệu hồi Rồng năng lượng càn quét đường thẳng `4.5×24.0m`. Kế hoạch đề xuất tái sử dụng bộ khung xương 242 khối của `FlameSerpentBbModel.java` kết hợp bộ texture atlas đổi sang tông **Đỏ Huyết Tinh (`crimson_dragon_atlas.png`)** để đạt độ chi tiết 3D cao nhất mà không làm phình dung lượng mod. *(Chờ Chủ dự án xác nhận đồng ý hoặc yêu cầu tạo model `.bbmodel` riêng).*
2. **Tùy chọn Cài đặt Đồ họa VFX cho Máy Cấu Hình Yếu (`Client VFX Quality Setting`):**
   - Bên cạnh cơ chế tự động giảm `50%` hạt phụ trợ khi `FPS < 45` (`ClientParticleLimitConfig`), có cần thêm một nút chỉnh nhanh `VFX Quality: High / Medium / Low (Competitive)` ngay trong tab cài đặt của `ArcanaHubScreen` để người chơi PvP/Laptop yếu chủ động khóa ở mức `LOD 1` không?

### 8.2. Ma Trận Kiểm Thử Nghiệm Thu VFX (`VFX-TEST-01` Đến `VFX-TEST-05`)

| Mã Test | Kịch Bản Kiểm Thử | Điều Kiện Đạt Chuẩn (`Acceptance Criteria`) |
| :---: | :--- | :--- |
| **`VFX-TEST-01`** | **Kiểm tra khớp Hitbox Server vs. Decal Client (68 Kỹ năng)** | Bật chế độ hiển thị Hitbox debug (`/arcanadebug vfx_hitbox on`) và thi triển lần lượt 68 kỹ năng: xác nhận bán kính `drawGroundDecal` và `BossTelegraphDecalRenderer` khớp 100% với hộp quét mục tiêu trên Server. |
| **`VFX-TEST-02`** | **Kiểm tra tách biệt Server/Client (Zero Client Gameplay Mutation)** | Xác nhận 100% class trong `com.arcanaworld.client.vfx` không chứa lệnh sửa máu, sửa block, tạo vụ nổ Server hay thay đổi vận tốc thực thể. |
| **`VFX-TEST-03`** | **Kiểm tra Distance Culling (`64m / 96m`) & Frustum Culling** | Đặt nguồn phát VFX ở khoảng cách `70m` (kỹ năng thường) và `100m` (Ultimate) hoặc quay lưng camera `180°` $\to$ xác nhận số đỉnh (`vertex count`) gửi vào `VfxBufferPool` của sự kiện đó bằng `0`. |
| **`VFX-TEST-04`** | **Kiểm tra `ClientParticleLimitConfig` khi `FPS < 45` & `>4 Ultimates`** | Giả lập ngưỡng `FPS = 38` và kích hoạt đồng thời 6 kỹ năng Ultimate $\to$ xác nhận hệ thống tự động chuyển sang `LOD 1`, giảm `50%` hạt Lớp 4 và giảm `40%` số đoạn chia cầu/vòng xuyến nhưng giữ nguyên 100% vòng Telegraph mặt đất. |
| **`VFX-TEST-05`** | **Kiểm tra Dọn dẹp Bộ nhớ khi Đổi Dimension / Chết / Disconnect** | Đang có 10 projectile bay và 2 vùng Ultimate hoạt động thì dịch chuyển sang `arcanaworld:rift_arena` hoặc tự sát $\to$ xác nhận `ACTIVE_EVENTS` và `SERPENTS` về `0` ngay trong frame kế tiếp, không rò rỉ `BufferAllocator`. |
