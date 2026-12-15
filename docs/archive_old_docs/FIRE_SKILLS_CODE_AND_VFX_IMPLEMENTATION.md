# ARCANA WORLD — TÀI LIỆU KỸ THUẬT CODE & HỆ THỐNG VFX 3D CỦA 24 KỸ NĂNG HỎA (FIRE SKILLS)

Tài liệu này mô tả chi tiết **cách từng kỹ năng trong 24 kỹ năng hệ Hỏa (`arcanaworld:fire`) hoạt động thực tế trong source code hiện tại** (Minecraft Java Edition 1.21.1, Fabric, Java 21), bao gồm:
- Kiến trúc luồng xử lý từ **Hold-to-Preview (giữ nút xem trước vùng)** → **Cast Target Context (khóa tọa độ thế giới)** → **Server Tick Engine** → **Client 3D Mesh VFX**.
- Các lớp hình học 3D (`draw3DSphere`, `draw3DVoxelBox`, `draw3DTaperedTube`, `draw3DTorusRing`, `draw3DOrientedTorusRing`, `drawVerticalCylinder`, `drawGroundDecal`).
- Toàn bộ **29 file texture VFX PNG** (`textures/vfx/fire/*.png`) và **24 icon kỹ năng (`64x64`)** được từng chiêu sử dụng.

---

## 1. Tổng Quan Kiến Trúc Thực Thi Trên Code

### 1.1. Các Class Cốt Lõi
| Thành phần | Đường dẫn file | Vai trò trên code |
| :--- | :--- | :--- |
| **Skill Registry & Tuning** | `src/main/java/com/arcanaworld/skill/SkillRegistry.java` | Đăng ký 24 `ArcanaSkill` hệ Hỏa cùng bảng thông số `SkillTuning` (tầm, tốc độ, bán kính, độ rộng, thời lượng, sát thương cơ bản). |
| **Fire Balance Overlay** | `src/main/java/com/arcanaworld/skill/FireBalance.java` | Lớp cân bằng: nhân bán kính/độ rộng vùng thêm `AREA_RADIUS_SCALE = 2.25f` (~5× diện tích), đặt bán kính `Law of Flame = 32.0m` (đường kính 64 block), thời lượng Buff `1200 ticks (60s)` / Cooldown `1800 ticks (90s)`, và hệ số nhân sát thương `1.5× – 3.0×`. |
| **Cast Target Context** | `src/main/java/com/arcanaworld/skill/CastTargetContext.java` | Record bất biến lưu tọa độ xác nhận lúc tung chiêu (`worldKey`, `castOrigin`, `castEyeOrigin`, `confirmedTarget`, `lookDirection`, `moveDirection`). Phân tách rõ chiêu khóa mục tiêu mặt đất (`isGroundTargetedSkill`) và chiêu bám theo người chơi (`isPlayerFollowingSkill`). |
| **Hold-to-Preview Input** | `src/client/java/com/arcanaworld/client/input/SkillInputHandler.java` | Khi giữ phím kỹ năng (`Q`, `R`, `F`): hiển thị vùng hoạt động 3D trước cho các chiêu vùng/hướng/lướt; khi **thả phím** mới gửi `CastSkillPayload` kèm tọa độ mặt đất `targetPos` lên server. Riêng 4 chiêu đạn tia (`fire_bolt`, `ember_needle`, `ember_volley`, `molten_core`) bắn ngay khi nhấn. |
| **Server Skill Engine** | `src/main/java/com/arcanaworld/server/FireSkillEngine.java` | Thực thi hành vi của 24 `behaviorKey`, tính sát thương (`applyHit`), xuyên giáp, cộng Nhiệt (`Heat`), cộng tiến độ Tu Luyện (`+1.5% Qi` mỗi đòn trúng), và phát gói tin VFX. |
| **Server State & Tick Loops** | `src/main/java/com/arcanaworld/server/ArcanaServerState.java` | Quản lý vòng đời mỗi tick trên server: `PENDING_CASTS`, `PROJECTILES`, `SERPENTS`, `DELAYED_AREAS`, `METEORS`, `BREATH_CHANNELS`, `TICK_ZONES`, `SNARES`, `COUNTERS`, `GUARDS` (cho phép cộng dồn nhiều khiên/giáp cùng lúc), `WEAPON_BUFFS`, `FIREWALLS`, `AFTERIMAGES`, `DASH_TRAILS`, `MARKS`, `VOLLEYS`, `LAW_STATES`, `BURNS`. |
| **Client 3D VFX Renderer** | `src/client/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java` | Bộ dựng hình 3D phát sáng (`RenderLayer.getEntityTranslucentEmissive`) với `BufferAllocator` riêng cho 29 layer texture, vẽ cả **Hold Preview** lẫn **Active/Impact VFX 3D**. |

---

### 1.2. Các Hàm Dựng Mesh 3D Trong `FireClientVfxRenderer`
Thay vì chỉ vẽ ảnh phẳng 2D bay trong thế giới, `FireClientVfxRenderer` xây dựng trực tiếp các lưới đa giác 3D (3D procedural meshes) có UV, màu đỉnh và độ sáng tối đa (`MAX_LIGHT_COORDINATE`):
1. **`draw3DSphere(...)`**: Khối cầu 3D đa giác (`rings × sectors`) xoay theo 2 trục `yawRot`, `pitchRot` — dùng cho lõi cầu lửa, lõi mặt trời **Solar Core**, tâm siêu tân tinh **Final Ember**, vòm vụ nổ.
2. **`draw3DVoxelBox(...)`**: Khối hộp 3D 6 mặt xoay tự do theo 3 trục (`yaw`, `pitch`, `roll`) — dùng cho đầu/hàm/mắt/vây rồng **Flame Serpent**, giáp vai/ngực **Inferno Mantle**, thiên thạch **Falling Ember**, phân thân **Blazing Afterimage**, khiên **Flame Guard**, trụ ngục **Infernal Prison**.
3. **`draw3DTaperedTube(...)`**: Ống/phễu/nón 3D định hướng dọc theo vector từ điểm `start` đến `end` với bán kính đầu `startRadius` và bán kính đuôi `endRadius` (vẽ cả mặt trong và mặt ngoài) — dùng cho các đốt thân và sừng/râu rồng **Flame Serpent**, 3 lớp phễu lửa **Flame Breath**, đuôi sao băng **Falling Ember**, lưỡi kiếm **Thermal Edge**, xích lửa **Infernal Prison**.
4. **`draw3DTorusRing(...)`**: Vòng xuyến 3D (Torus) nằm ngang có độ dày vát cạnh (`majorRadius`, `tubeRadius`) — dùng cho sóng xung kích 3D, vòng đai lửa.
5. **`draw3DOrientedTorusRing(...)`**: Vòng xuyến 3D nghiêng theo **bất kỳ vector trục 3D `axisDir` nào** (vẽ cả 2 mặt) — dùng cho vòng Hỗn Thiên Nghi xoay lệch trục của **Solar Core**, cổng Long Môn thẳng đứng và vết cắn chữ X của **Flame Serpent**, ấn chú họng rồng của **Flame Breath**.
6. **`drawVerticalCylinder(...)`**: Trụ tròn 3D thẳng đứng mờ dần lên đỉnh — dùng cho cột thiên hỏa, trụ lồng ngục, cột trụ trận pháp.
7. **`drawGroundDecal(...)`**: Ấn chú/vòng ma pháp phẳng貼 sát mặt đất, tự động xoay theo góc `rotAngle`.

---

### 1.3. Danh Sách 29 Texture VFX PNG (`assets/arcanaworld/textures/vfx/fire/`)
| STT | Tên hằng trong Code | Đường dẫn file Asset | Công dụng chính |
| :-- | :--- | :--- | :--- |
| 1 | `TEX_FORMATION_RUNES` | `textures/vfx/fire/magic_formation_runes.png` | Vòng cổ ngữ ma pháp阵 (Law of Flame, Solar Core, Infernal Prison, Hold Preview) |
| 2 | `TEX_FORMATION_CORE` | `textures/vfx/fire/magic_formation_core.png` | Tâm trận pháp, vòng Hỗn Thiên Nghi, khóa trụ ngục, ấn chú Molten Core |
| 3 | `TEX_SERPENT_HEAD` | `textures/vfx/fire/flame_serpent_head.png` | Sọ rồng, mõm rồng và hàm dưới của Flame Serpent |
| 4 | `TEX_SERPENT_BODY` | `textures/vfx/fire/flame_serpent_body.png` | 16 đốt thân rồng, sừng rồng và chân vuốt của Flame Serpent |
| 5 | `TEX_INFERNO_MANTLE` | `textures/vfx/fire/inferno_mantle.png` | Giáp vai, giáp ngực, giáp lưng và vương miện lửa 3D của Inferno Mantle |
| 6 | `TEX_FLAME_GUARD` | `textures/vfx/fire/flame_guard.png` | 4 tấm khiên lửa 3D xoay quanh người của Flame Guard |
| 7 | `TEX_FIRE_PROJECTILE` | `textures/vfx/fire/fire_projectile.png` | Lõi cầu lửa 3D của Fire Bolt, Ember Volley, vệ tinh Solar Core, Infernal Ring |
| 8 | `TEX_EMBER_NEEDLE` | `textures/vfx/fire/ember_needle.png` | Mũi giáo xuyên giáp 3D của Ember Needle và kiếm khí Thermal Edge |
| 9 | `TEX_FLAME_BREATH` | `textures/vfx/fire/flame_breath.png` | Lớp phễu lửa ngoài cùng của Flame Breath |
| 10 | `TEX_FIREWALL` | `textures/vfx/fire/firewall.png` | Các khối tường thành lửa 3D của Firewall |
| 11 | `TEX_EMBER_SNARE` | `textures/vfx/fire/ember_snare.png` | Ấn bẫy mặt đất và vòng răng cưa của Ember Snare |
| 12 | `TEX_SOLAR_CORE` | `textures/vfx/fire/solar_core.png` | Quả cầu mặt trời 3D của Solar Core, mây nấm Final Ember, hào quang Falling Ember |
| 13 | `TEX_FLAME_SLASH` | `textures/vfx/fire/flame_slash.png` | Vòng kiếm khí 3D của Thermal Edge và vết cắn chữ X của Flame Serpent |
| 14 | `TEX_IMPACT_SHOCKWAVE` | `textures/vfx/fire/impact_shockwave.png` | Vòng sóng xung kích Torus 3D của hầu hết các chiêu |
| 15 | `TEX_FIRE_TRAIL` | `textures/vfx/fire/fire_trail.png` | Đuôi phễu 3D của Fire Bolt, Flame Serpent, Flame Breath, Falling Ember |
| 16 | `TEX_FIRE_SPARK` | `textures/vfx/fire/fire_spark.png` | Hạt tàn lửa voxel 3D, vây lưng & mắt/nanh rồng Flame Serpent |
| 17 | `TEX_HEAT_DISTORTION` | `textures/vfx/fire/heat_distortion.png` | Cầu biến dạng nhiệt 3D ngoài cùng của Thermal Overload và Solar Core |
| 18 | `TEX_IMPACT_FLASH` | `textures/vfx/fire/impact_flash.png` | Lõi chớp sáng trắng lóa ở tâm điểm va chạm/nổ |
| 19 | `TEX_GROUND_TELEGRAPH` | `textures/vfx/fire/ground_telegraph.png` | Vòng cảnh báo mặt đất, vệt cháy dưới thân rồng/tường lửa/hơi thở |
| 20 | `TEX_RUNE_ATLAS` | `textures/vfx/fire/rune_atlas.png` | Bảng ký tự cổ ngữ phụ trợ |
| 21 | `TEX_BURN_STATUS` | `textures/vfx/fire/burn_status.png` | Vòng lửa trạng thái Thiêu Đốt (`burn`) và cột lửa đường lướt |
| 22 | `TEX_FLAME_RIBBON` | `textures/vfx/fire/flame_ribbon.png` | Dải lụa lửa xoắn 3D (râu & dải quấn Flame Serpent, xích Infernal Prison, luồng hút Final Ember) |
| 23 | `TEX_AFTERIMAGE_SILHOUETTE` | `textures/vfx/fire/afterimage_silhouette.png` | Tượng phân thân lửa 3D 6 bộ phận của Blazing Afterimage |
| 24 | `TEX_METEOR_CORE` | `textures/vfx/fire/meteor_core.png` | Khối thiên thạch 3D của Falling Ember, lõi Molten Core, gai nham thạch Final Ember |
| 25 | `TEX_EXPLOSION_BURST` | `textures/vfx/fire/explosion_burst.png` | Vòm cầu lửa bùng nổ 3D khi va chạm |
| 26 | `TEX_ENERGY_BEAM` | `textures/vfx/fire/energy_beam.png` | Cột trụ ánh sáng 3D, lõi xương sống rồng, lõi phễu trắng của Flame Breath |
| 27 | `TEX_FIRE_DISSIPATION` | `textures/vfx/fire/fire_dissipation.png` | Vỏ tàn khói lửa 3D của Flame Breath và siêu tân tinh Final Ember |
| 28 | `TEX_INFERNAL_RING` | `textures/vfx/fire/infernal_ring.png` | Vòng đại hỏa luân của Infernal Ring và 3 tầng vòng cổ ngục Infernal Prison |
| 29 | `TEX_INFERNAL_PRISON_CAGE` | `textures/vfx/fire/infernal_prison_cage.png` | Trụ cột ngục tối, bệ đá và đỉnh giáo của Infernal Prison |

---

## 2. Chi Tiết Code & VFX 3D Của Từng Kỹ Năng (01 – 24)

---

### 01. Fire Bolt — Hỏa Đạn (`arcanaworld:fire_bolt`)
- **Phân loại & Tier**: Tier 1 | `projectile` | `behaviorKey = "fire_projectile_single"`
- **Thông số trên Code**:
  - Mana: `9` | Cooldown: `32 ticks (1.6s)` | Cast Time: `4 ticks (0.2s)`
  - Tầm bay: `16.0 blocks` | Tốc độ: `1.6 blocks/tick` | Hitbox mở rộng: `0.35m`
  - Sát thương: `2.5 hearts × 1.8 (FireBalance) = 4.5 hearts (9.0 HP)` + gây `Burn Tier 1` (`40 ticks`, `0.25 hearts/s`).
  - Nhiệt (`Heat`): `+8 Heat` khi trúng mục tiêu.
- **Cách Code Hoạt Động**:
  - Thuộc nhóm đạn tia nên bắn ngay khi nhấn phím (`SkillInputHandler.isRayProjectileSkill` trả về `true`).
  - Sau `4 ticks` niệm (`PendingCast`), `FireSkillEngine.projectile` gọi `ArcanaServerState.scheduleProjectile` tạo `ProjectileState`.
  - Mỗi tick, `tickProjectiles` chia bước di chuyển (`steps = ceil(distance / 0.5)`), kiểm tra va chạm block và thực thể sống (`LivingEntity`), phát gói `"projectile_update"` trên đường bay và `"impact"` khi trúng đích.
- **Hiệu Ứng VFX 3D (`drawFireBolt`)**:
  - **Đường bay (`projectile_spawn` / `projectile_update`)**:
    - 2 khối cầu 3D (`draw3DSphere` dùng `TEX_FIRE_PROJECTILE`) lồng nhau xoay ngược chiều: lõi trắng nóng bên trong (`corePulse`) và vỏ magma cam bên ngoài (`1.45×`).
    - Đuôi tên lửa hình nón cụt 3D (`draw3DTaperedTube` dùng `TEX_FIRE_TRAIL`) dài `1.95m` thuôn nhọn về sau.
    - 2 khối tàn lửa voxel 3D (`draw3DVoxelBox` dùng `TEX_FIRE_SPARK`) bay xoắn ốc quanh đuôi đạn.
  - **Va chạm (`impact`)**: Vòng sóng xung kích 3D (`draw3DTorusRing` với `TEX_IMPACT_SHOCKWAVE`), cầu nổ (`TEX_EXPLOSION_BURST`) và lõi chớp trắng (`TEX_IMPACT_FLASH`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/fire_bolt.png`
  - VFX: `fire_projectile.png`, `fire_trail.png`, `fire_spark.png`, `explosion_burst.png`, `impact_flash.png`, `impact_shockwave.png`.

---

### 02. Ember Needle — Hỏa Châm (`arcanaworld:ember_needle`)
- **Phân loại & Tier**: Tier 1 | `precision_projectile` | `behaviorKey = "fire_projectile_precision"`
- **Thông số trên Code**:
  - Mana: `8` | Cooldown: `26 ticks (1.3s)` | Cast Time: `5 ticks (0.25s)`
  - Tầm bay: `20.0 blocks` | Tốc độ: `2.5 blocks/tick` | Hitbox hẹp chính xác: `0.20m`
  - Sát thương: `2.0 hearts × 2.0 (FireBalance) = 4.0 hearts`, nhân thêm **`×1.25` xuyên giáp (`armorPierce = true`)** trong `FireSkillEngine.applyHit` → `5.0 hearts (10.0 HP)` + `Burn Tier 1`.
  - Nhiệt: `+6 Heat` khi trúng.
- **Cách Code Hoạt Động**:
  - Bắn ngay khi nhấn phím. `ProjectileState` bật cờ `precision = true` (hitbox `0.2m` thay vì `0.35m`).
  - Khi trúng mục tiêu, `FireSkillEngine.projectileHit` truyền `precision = true` vào `applyHit` để kích hoạt sát thương xuyên giáp `+25%`.
- **Hiệu Ứng VFX 3D (`drawEmberNeedle`)**:
  - **Đường bay**: Dựng mũi thương kim hỏa 3D gồm 2 ống côn ngược đầu (`draw3DTaperedTube` dùng `TEX_EMBER_NEEDLE`): phần mũi kim sắc nhọn dài `0.46m` phía trước và phần thân kim dài `1.25m` phía sau, tự xoay quanh trục bay với tốc độ cao (`worldTime * 0.65`).
  - **Va chạm (`impact`)**: Cầu chớp trắng xuyên thấu (`TEX_IMPACT_FLASH`) kèm khối tia lửa sắc cạnh (`TEX_FIRE_SPARK`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/ember_needle.png`
  - VFX: `ember_needle.png`, `impact_flash.png`, `fire_spark.png`.

---

### 03. Ember Step — Hỏa Bộ (`arcanaworld:ember_step`)
- **Phân loại & Tier**: Tier 1 | `mobility` | `behaviorKey = "fire_dash_contact"`
- **Thông số trên Code**:
  - Mana: `12` | Cooldown: `100 ticks (5.0s)` | Cast Time: `2 ticks (0.1s)`
  - Cự ly lướt: `4.0 blocks` | Bán kính va chạm dọc đường lướt: `0.9m` (vệt lửa tồn tại `30 ticks`)
  - Sát thương: `0.5 hearts × 1.5 (FireBalance) = 0.75 hearts` + cấp `Speed I` trong `30 ticks (1.5s)`.
- **Cách Code Hoạt Động**:
  - **Hold-to-Preview**: Khi giữ phím, hiển thị 4 ấn chỉ đường trên mặt đất theo hướng di chuyển WASD (hoặc hướng nhìn nếu đứng yên) cùng vòng đích 3D.
  - Khi thả phím: `FireSkillEngine.emberStep` dùng `FireSkillSupport.dash` tính điểm đầu/cuối không xuyên tường, dịch chuyển người chơi (`applyDash`), gây sát thương tiếp xúc tức thời (`contactAlongDash`), và tạo `DashTrailState` tồn tại `30 ticks` đốt kẻ địch bước vào vệt than.
- **Hiệu Ứng VFX 3D (`drawDashSkill`)**:
  - **`dash_start`**: Vòng xung kích 3D tại điểm xuất phát (`TEX_IMPACT_SHOCKWAVE`) và đường hầm gió lửa 3D (`draw3DTaperedTube` với `TEX_FLAME_RIBBON`).
  - **`dash_update`**: Trải dọc đường lướt các ấn lửa mặt đất (`TEX_FLAME_RIBBON`), cột lửa 3D (`drawVerticalCylinder` với `TEX_BURN_STATUS`) và các hạt than hồng voxel 3D bay lên (`TEX_FIRE_SPARK`).
  - **`dash_end`**: Vòng sóng lửa 3D dưới chân tại điểm đáp.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/ember_step.png`
  - VFX: `flame_ribbon.png`, `impact_shockwave.png`, `burn_status.png`, `fire_spark.png`, `ground_telegraph.png`.

---

### 04. Flame Breath — Hỏa Tức (`arcanaworld:flame_breath`)
- **Phân loại & Tier**: Tier 1 | `cone_channel` | `behaviorKey = "fire_cone_channel"`
- **Thông số trên Code**:
  - Mana: `16` | Cooldown: `100 ticks (5.0s)` | Cast Time: `7 ticks (0.35s)`
  - Kích thước hình nón (đã nhân `FireBalance.AREA_RADIUS_SCALE = 2.25`): Dài `9.0 blocks` (`4 × 2.25`), rộng `6.75 blocks` (`3 × 2.25`), tối đa `6 mục tiêu/nhịp`.
  - Kênh dẫn (`BreathChannel`): Kéo dài `18 ticks`, phát **3 nhịp sát thương** (mỗi `6 ticks`), mỗi nhịp `0.75 hearts × 1.8 = 1.35 hearts` + cộng `+4 Heat` ở nhịp thứ 2 và thứ 3 (tối đa `+20 Heat` tính cả khởi tạo).
- **Cách Code Hoạt Động**:
  - **Hold-to-Preview**: Khi giữ phím, vẽ phễu 3D bán trong suốt trước mặt người chơi.
  - Khi thả phím: `ArcanaServerState.startBreathChannel` tạo `BreathChannel` và gọi `FireSkillEngine.breathPulse` mỗi `6 ticks`. Mỗi mục tiêu trúng đòn trong hình nón (`FireSkillSupport.inCone`) nhận sát thương, `Burn Tier 1` và phát gói VFX `"impact"` ngay tại vị trí mục tiêu.
- **Hiệu Ứng VFX 3D Nâng Cấp (`drawFlameBreath`)**:
  - **Ấn Chú Họng Rồng**: Vòng cổ ngữ 3D vuông góc với hướng nhìn (`draw3DOrientedTorusRing` dùng `TEX_FORMATION_RUNES`) + quả cầu nén plasma trắng (`TEX_ENERGY_BEAM`) ngay trước tay/miệng người chơi.
  - **4 Lớp Phễu Lửa 3D Lồng Nhau Xoay Ngược Chiều**:
    1. Lõi tia plasma trắng (`TEX_ENERGY_BEAM`).
    2. Phễu xoáy lửa vàng cam (`TEX_FIRE_TRAIL`).
    3. Phễu đại hỏa tức rộng (`TEX_FLAME_BREATH`).
    4. Vỏ khói tàn nhiệt đỏ sẫm ở rìa (`TEX_FIRE_DISSIPATION`).
  - **Vòng Áp Suất Trượt Dọc + Dải Xoắn Ốc + Quạt Đất Cháy**:
    - 4 vòng Torus định hướng (`TEX_IMPACT_SHOCKWAVE`) trượt liên tục từ họng ra đầu phễu.
    - Dải lụa lửa xoắn ốc 8 đoạn (`TEX_FLAME_RIBBON`) quấn quanh luồng thở + hạt tàn lửa voxel 3D (`TEX_FIRE_SPARK`) + 3 ấn đất cháy hình quạt (`TEX_GROUND_TELEGRAPH`) bên dưới.
  - **Va Chạm Trúng Địch (`impact`)**: Vòng lửa định hướng văng tung tóe (`draw3DOrientedTorusRing`) + cầu nổ (`TEX_EXPLOSION_BURST`) + chớp trắng (`TEX_IMPACT_FLASH`) ngay trên thân kẻ địch.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/flame_breath.png`
  - VFX: `flame_breath.png`, `fire_trail.png`, `energy_beam.png`, `fire_dissipation.png`, `flame_ribbon.png`, `formation_runes.png`, `impact_shockwave.png`, `fire_spark.png`, `ground_telegraph.png`, `explosion_burst.png`, `impact_flash.png`.

---

### 05. Blazing Burst — Liệt Viêm (`arcanaworld:blazing_burst`)
- **Phân loại & Tier**: Tier 2 | `area` | `behaviorKey = "fire_aoe_instant"`
- **Thông số trên Code**:
  - Mana: `24` | Cooldown: `140 ticks (7.0s)` | Cast Time: `9 ticks (0.45s)`
  - Bán kính nổ (đã nhân `2.25`): `4.5 blocks` (`2.0 × 2.25`), tối đa `8 mục tiêu`.
  - Sát thương rơi dần từ tâm ra rìa (`aoeFalloff`): Tâm `3.0 hearts × 2.0 = 6.0 hearts (12 HP)`, rìa `1.75 hearts × 2.0 = 3.5 hearts (7 HP)` + `Burn Tier 2`.
- **Cách Code Hoạt Động**:
  - **Hold-to-Preview**: Hiển thị vòng AoE quanh chân người chơi.
  - Khi thả phím: Sau `9 ticks` niệm (`"prepare"`), `FireSkillEngine.blazingBurst` nổ tức thời tại `player.getPos()`, gọi `aoeFalloff` và `vfxImpact`.
- **Hiệu Ứng VFX 3D (`drawBlazingBurst`)**:
  - **`prepare`**: Ấn cảnh báo đỏ (`TEX_GROUND_TELEGRAPH`) và vòng Torus tích tụ (`TEX_IMPACT_SHOCKWAVE`).
  - **`cast` / `impact`**: 2 tầng vòng sóng xung kích Torus 3D nở rộng ở độ cao `0.25m` và `0.85m`, vòm cầu nổ 3D (`TEX_EXPLOSION_BURST`), lõi chớp sáng (`TEX_IMPACT_FLASH`) và cột lửa cao `7.5m` (`TEX_ENERGY_BEAM`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/blazing_burst.png`
  - VFX: `ground_telegraph.png`, `impact_shockwave.png`, `explosion_burst.png`, `impact_flash.png`, `energy_beam.png`.

---

### 06. Flame Guard — Hỏa Thuẫn (`arcanaworld:flame_guard`)
- **Phân loại & Tier**: Tier 2 | `defense` | `behaviorKey = "fire_guard_reflect"`
- **Thông số trên Code**:
  - Mana: `22` | Cooldown: `1800 ticks (1 phút 30 giây)` | Cast Time: `5 ticks (0.25s)`
  - Thời lượng: **`1200 ticks (60 giây)`** (`FireBalance.BUFF_DURATION_TICKS`).
  - Hiệu ứng phòng thủ đa tầng:
    1. Giảm `25%` sát thương nhận vào (`reduction = 0.25f`) và phản sát thương lửa (`0.75 × 1.6 = 1.2 hearts`) tối đa `6 lần` trong `ArcanaServerState.GUARDS`.
    2. **Thanh tẩy toàn bộ hiệu ứng xấu (`purgeHarmfulEffects`)** ngay khi bật và **cứ mỗi `10 ticks (0.5s)` một lần** trong suốt 60 giây (dập lửa, xóa đóng băng, xóa mọi potion có hại như Poison, Wither, Slowness, Weakness...).
    3. Cấp thêm `Resistance I` và `Fire Resistance I` trong 60 giây.
    4. **Cộng dồn độc lập**: Lưu trong `Map<UUID, Map<Identifier, GuardState>>` nên dùng chung được với **Inferno Mantle** và **Thermal Edge** mà không ghi đè nhau.
- **Hiệu Ứng VFX 3D (`drawFlameGuard`)**:
  - Bám theo người chơi (`isPlayerFollowingSkill = true`, `entityId = player.getId()`).
  - Vẽ vòng cổ ngữ hộ vệ dưới chân (`TEX_FORMATION_RUNES`), vòng đai sóng lửa ngang hông (`TEX_IMPACT_SHOCKWAVE`), và **4 tấm khiên lửa 3D (`draw3DVoxelBox` dùng `TEX_FLAME_GUARD`)** bay xoay tròn ở bán kính `1.38m` quanh thân người chơi.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/flame_guard.png`
  - VFX: `flame_guard.png`, `impact_shockwave.png`, `magic_formation_runes.png`.

---

### 07. Thermal Edge — Xích Nhiệt (`arcanaworld:thermal_edge`)
- **Phân loại & Tier**: Tier 2 | `weapon_buff` | `behaviorKey = "fire_weapon_buff"`
- **Thông số trên Code**:
  - Mana: `18` | Cooldown: `1800 ticks (1 phút 30 giây)` | Cast Time: `5 ticks (0.25s)`
  - Thời lượng: **`1200 ticks (60 giây)`**.
  - Hiệu ứng cường hóa vũ khí & cận chiến (xử lý tại `ArcanaWorld.java` trong `AttackEntityCallback`):
    1. Cấp `Strength II`, `Haste I`, `Fire Resistance I` trong 60 giây.
    2. Mọi đòn đánh cận chiến gây thêm sát thương lửa (`1.0 heart × 1.6`), cộng `+4 Heat`, đốt cháy mục tiêu `6 giây` và áp `Burn Tier 2`.
    3. **Tương tác Enchantment `Fire Aspect` / `Flame`**: Nếu vũ khí trên tay đã có sẵn phù phép lửa (`fireAspectLevel > 0`), đòn đánh được **khuếch đại sát thương lửa thêm `+0.75 × level`**, kéo dài thời gian cháy (`6 + level × 4` giây), nâng cấp `Burn` lên `Tier 3 + level`, và nổ lan xung nhiệt (`aoeFalloff` bán kính `2.2m`) ra các kẻ địch xung quanh!
- **Hiệu Ứng VFX 3D (`drawThermalEdge`)**:
  - **Duy trì trên người chơi**: Vòng hào quang kiếm khí 3D (`TEX_FLAME_SLASH`) xoay nhanh ở độ cao `y + 1.52m`, bán kính `1.68m` (tách biệt hoàn toàn với khiên của Flame Guard và giáp của Inferno Mantle), kèm **2 lưỡi kiếm lửa 3D (`draw3DTaperedTube` dùng `TEX_EMBER_NEEDLE`)** bay lượn quanh vòng.
  - **Khi chém trúng mục tiêu (`impact`)**: Bùng vòng chém 3D (`TEX_FLAME_SLASH`) và cầu nổ đỏ rực (`TEX_EXPLOSION_BURST`) ngay trên mục tiêu.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/thermal_edge.png`
  - VFX: `flame_slash.png`, `ember_needle.png`, `explosion_burst.png`.

---

### 08. Ember Volley — Hỏa Liên (`arcanaworld:ember_volley`)
- **Phân loại & Tier**: Tier 2 | `volley` | `behaviorKey = "fire_projectile_volley"`
- **Thông số trên Code**:
  - Mana: `21` | Cooldown: `140 ticks (7.0s)` | Cast Time: `7 ticks (0.35s)`
  - Tầm bay: `14.0 blocks` | Tốc độ: `2.1 blocks/tick` | Số lượng: `3 viên liên tiếp` (cách nhau `4 ticks`, lệch góc nhẹ `-0.08`, `0`, `+0.08`).
  - Sát thương mỗi viên: `1.25 hearts × 1.8 = 2.25 hearts (4.5 HP)` + `Burn Tier 2`.
- **Cách Code Hoạt Động**:
  - Bắn ngay khi nhấn phím. `ArcanaServerState.startVolley` xếp lịch 3 `VolleyShot` với `delayTicks = 0, 4, 8` từ tọa độ mắt đã khóa lúc bắn.
- **Hiệu Ứng VFX 3D (`drawEmberVolley`)**:
  - Mỗi viên đạn là một khối kim cương lửa 3D xoay tròn (`draw3DVoxelBox` dùng `TEX_FIRE_PROJECTILE`), kéo theo đuôi dải lụa lửa (`draw3DTaperedTube` dùng `TEX_FLAME_RIBBON`) và 3 hạt tàn lửa 3D (`TEX_FIRE_SPARK`) xoay quanh trục.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/ember_volley.png`
  - VFX: `fire_projectile.png`, `flame_ribbon.png`, `fire_spark.png`, `explosion_burst.png`, `impact_flash.png`, `impact_shockwave.png`.

---

### 09. Inferno Impact — Viêm Bạo (`arcanaworld:inferno_impact`)
- **Phân loại & Tier**: Tier 3 | `area` | `behaviorKey = "fire_aoe_telegraph"`
- **Thông số trên Code**:
  - Mana: `34` | Cooldown: `200 ticks (10.0s)` | Cast Time: `13 ticks (0.65s)` + Độ trễ cảnh báo: `10 ticks (0.5s)`
  - Tầm đặt tâm: `4.0 blocks` | Bán kính nổ (đã nhân `2.25`): `5.625 blocks` (`2.5 × 2.25`), tối đa `10 mục tiêu`.
  - Sát thương: Tâm `4.0 hearts × 2.2 = 8.8 hearts (17.6 HP)`, rìa `2.0 hearts × 2.2 = 4.4 hearts` + `Burn Tier 3`.
- **Cách Code Hoạt Động**:
  - **Hold-to-Preview & Target Lock**: Khi giữ phím, hiển thị vòng AoE trên mặt đất phía trước. Khi thả phím, `CastTargetContext` khóa cứng tọa độ `confirmedTarget` trên mặt đất — dù người chơi chạy đi chỗ khác trong lúc niệm (`13 ticks`) hay lúc chờ nổ (`10 ticks`), vụ nổ vẫn giữ nguyên tại vị trí đã chọn.
- **Hiệu Ứng VFX 3D (`drawInfernoImpact`)**:
  - **`prepare`**: Ấn cảnh báo (`TEX_GROUND_TELEGRAPH`) cùng vòng cổ ngữ (`TEX_FORMATION_RUNES`) và vòng Torus 3D (`TEX_IMPACT_SHOCKWAVE`) co rút dần vào tâm để báo hiệu thời điểm phát nổ.
  - **`impact`**: 2 tầng vòng xung kích Torus 3D nở rộng, cầu nổ nham thạch (`TEX_EXPLOSION_BURST`), lõi chớp trắng (`TEX_IMPACT_FLASH`) và cột mạch phun magma cao `10.5m` (`TEX_ENERGY_BEAM`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/inferno_impact.png`
  - VFX: `ground_telegraph.png`, `magic_formation_runes.png`, `impact_shockwave.png`, `explosion_burst.png`, `impact_flash.png`, `energy_beam.png`.

---

### 10. Ember Snare — Hỏa Võng (`arcanaworld:ember_snare`)
- **Phân loại & Tier**: Tier 3 | `trap` | `behaviorKey = "fire_trap_area"`
- **Thông số trên Code**:
  - Mana: `27` | Cooldown: `240 ticks (12.0s)` | Cast Time: `10 ticks (0.5s)`
  - Tầm đặt bẫy: `12.0 blocks` | Bán kính bẫy (đã nhân `2.25`): `3.375 blocks` (`1.5 × 2.25`) | Thời gian tồn tại: `160 ticks (8.0s)`.
  - Khi kích hoạt: Gây `1.0 heart × 2.0 = 2.0 hearts` sát thương + `Slowness I` trong `30 ticks (1.5s)` + `Burn Tier 3`.
- **Cách Code Hoạt Động**:
  - Khóa tọa độ mặt đất bằng `CastTargetContext`. Mỗi người chơi có tối đa 1 bẫy hoạt động (đặt bẫy mới sẽ thay bẫy cũ của người đó).
  - Trong `tickSnares`, khi có `LivingEntity` bước vào hộp va chạm của bẫy, bẫy phát nổ (`"impact"`) và tự hủy.
- **Hiệu Ứng VFX 3D (`drawEmberSnare`)**:
  - **`area_start` (Đang chờ trên mặt đất)**: Ấn bẫy bánh răng lửa (`TEX_EMBER_SNARE`) và vòng Torus răng cưa 3D xoay chậm sát mặt đất.
  - **`impact` (Khi sập bẫy)**: 2 vòng Torus khóa mục tiêu ở độ cao `0.35m` và `2.2m` (`TEX_IMPACT_SHOCKWAVE`) cùng **8 cột trụ giam cầm 3D (`drawVerticalCylinder` dùng `TEX_ENERGY_BEAM`)** phóng vọt lên cao `4.2m` quanh nạn nhân.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/ember_snare.png`
  - VFX: `ember_snare.png`, `impact_shockwave.png`, `energy_beam.png`.

---

### 11. Molten Core — Dung Tâm (`arcanaworld:molten_core`)
- **Phân loại & Tier**: Tier 3 | `mark` | `behaviorKey = "fire_mark_detonate"`
- **Thông số trên Code**:
  - Mana: `26` | Cooldown: `180 ticks (9.0s)` | Cast Time: `7 ticks (0.35s)`
  - Đạn đánh dấu: Tầm `12.0 blocks`, tốc độ `1.4 blocks/tick`, sát thương trúng đích `1.5 hearts × 2.2 = 3.3 hearts` + `+15 Heat`.
  - Ấn Dung Tâm (`MoltenMark`): Gắn lên mục tiêu trong `100 ticks (5.0s)`, sau đó tự kích nổ gây thêm `2.5 hearts × 2.2 = 5.5 hearts (11 HP)` + cộng thêm `+15 Heat`.
- **Cách Code Hoạt Động**:
  - Khi đạn trúng mục tiêu, `FireSkillEngine.projectileHit` gọi `ArcanaServerState.armMoltenMark` gắn `MoltenMark` kèm `entityId = target.getId()` để VFX bám theo đỉnh đầu mục tiêu đó.
  - Sau `100 ticks`, `tickMarks` gọi `detonateMark` kích nổ ấn.
- **Hiệu Ứng VFX 3D (`drawMoltenMark`)**:
  - **Đạn bay (`projectile_update`)**: Khối lập phương nham thạch 3D xoay 3 trục (`TEX_METEOR_CORE`) kèm đuôi lửa (`TEX_FIRE_TRAIL`).
  - **Ấn treo trên đầu mục tiêu (`cast`)**: Lơ lửng ở `y + 2.38m` gồm lõi cầu trắng (`TEX_FORMATION_CORE`), khối lập phương magma nứt nẻ xoay 3 chiều (`TEX_METEOR_CORE`), vòng áp suất vàng (`TEX_FORMATION_CORE`) và 3 hạt lửa 3D (`TEX_FIRE_SPARK`) bay quanh.
  - **Kích nổ (`impact`)**: Sóng xung kích rộng `4.8m`, cầu nổ (`TEX_EXPLOSION_BURST`), lõi chớp (`TEX_IMPACT_FLASH`) và cột lửa cao `7.5m` (`TEX_ENERGY_BEAM`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/molten_core.png`
  - VFX: `meteor_core.png`, `magic_formation_core.png`, `fire_trail.png`, `fire_spark.png`, `explosion_burst.png`, `impact_shockwave.png`, `impact_flash.png`, `energy_beam.png`.

---

### 12. Cinder Reversal — Phản Chấn Viêm (`arcanaworld:cinder_reversal`)
- **Phân loại & Tier**: Tier 3 | `counter` | `behaviorKey = "fire_counter_burst"`
- **Thông số trên Code**:
  - Mana: `29` | Cooldown: `260 ticks (13.0s)` | Cast Time: `5 ticks (0.25s)`
  - Khung thời gian đỡ đòn (`CounterWindow`): `25 ticks (1.25s)`.
  - Bán kính nổ phản đòn (đã nhân `2.25`): `4.5 blocks` (`2.0 × 2.25`).
  - Sát thương phản chấn: Tâm `2.5 hearts × 2.2 = 5.5 hearts`, rìa `2.0 hearts × 2.2 = 4.4 hearts` + giảm `60%` sát thương đòn đánh kích hoạt (trong `PlayerEntityDamageMixin`).
- **Cách Code Hoạt Động**:
  - Khi kích hoạt, mở `CounterWindow` trong `25 ticks`. Nếu người chơi bị tấn công trong thời gian này, `PlayerEntityDamageMixin` giảm `60%` sát thương nhận vào, xóa trạng thái chờ và gọi `FireSkillEngine.triggerCounterBurst` phát nổ ngay lập tức.
- **Hiệu Ứng VFX 3D (`drawCinderReversal`)**:
  - **Thế thủ (`cast`)**: 2 vòng Torus bảo hộ xoay ngược chiều quanh chân (`y + 0.25m`) và vai (`y + 1.75m`) người chơi.
  - **Phản chấn (`impact`)**: Sóng xung kích trắng-vàng mở rộng, cầu nổ (`TEX_EXPLOSION_BURST`), lõi chớp (`TEX_IMPACT_FLASH`) và cột sáng phản chấn cao `8.0m` (`TEX_ENERGY_BEAM`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/cinder_reversal.png`
  - VFX: `impact_shockwave.png`, `explosion_burst.png`, `impact_flash.png`, `energy_beam.png`.

---

### 13. Flame Domain — Hỏa Vực (`arcanaworld:flame_domain`)
- **Phân loại & Tier**: Tier 4 | `area` | `behaviorKey = "fire_area_tick"`
- **Thông số trên Code**:
  - Mana: `46` | Cooldown: `380 ticks (19.0s)` | Cast Time: `16 ticks (0.8s)`
  - Tầm đặt vùng: `12.0 blocks` | Bán kính vùng (đã nhân `2.25`): `6.75 blocks` (`3.0 × 2.25`) | Thời lượng: `80 ticks (4.0s)`.
  - Sát thương theo nhịp (`TickZone`): 4 nhịp (mỗi `20 ticks`), mỗi nhịp `1.0 heart × 2.0 = 2.0 hearts` + làm chậm `Slowness I` + `Burn Tier 4`.
- **Cách Code Hoạt Động**:
  - Khóa tọa độ mặt đất qua `CastTargetContext` (`entityId = -1`), đảm bảo Hỏa Vực đứng yên tuyệt đối tại nơi đã chọn.
  - Khi hết `80 ticks`, gửi `"area_end"` để xóa ngay VFX trên client.
- **Hiệu Ứng VFX 3D (`drawFlameDomain`)**:
  - 2 tầng ấn cổ ngữ xoay ngược chiều dưới mặt đất (`TEX_FORMATION_RUNES`), vành đai Torus 3D bao quanh rìa (`TEX_IMPACT_SHOCKWAVE`) và **6 cột trụ lửa 3D cao `6.2m` (`TEX_ENERGY_BEAM`)** xoay chậm dọc theo chu vi Hỏa Vực.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/flame_domain.png`
  - VFX: `magic_formation_runes.png`, `impact_shockwave.png`, `energy_beam.png`.

---

### 14. Flame Serpent — Viêm Long (`arcanaworld:flame_serpent`)
- **Phân loại & Tier**: Tier 4 | `line_projectile` | `behaviorKey = "fire_line_projectile"`
- **Thông số trên Code**:
  - Mana: `44` | Cooldown: `320 ticks (16.0s)` | Cast Time: `13 ticks (0.65s)`
  - Tầm bay: `12.0 blocks` | Tốc độ: `1.2 blocks/tick` | Độ rộng hành lang (đã nhân `2.25`): `3.375 blocks` (`1.5 × 2.25`), xuyên tối đa `8 mục tiêu` (dừng lại nếu đâm vào tường đặc).
  - Sát thương: Mục tiêu đầu tiên nhận `4.5 hearts × 2.3 = 10.35 hearts (20.7 HP)`, các mục tiêu xuyên qua tiếp theo nhận `2.5 hearts × 2.3 = 5.75 hearts (11.5 HP)` + `Burn Tier 4`.
- **Cách Code Hoạt Động**:
  - **Hold-to-Preview**: Khi giữ phím, hiển thị hành lang 6 bước trên mặt đất cùng vòng Torus đích và cột trụ báo vị trí cuối.
  - Khi thả phím: Sau `13 ticks` dựng cổng Long Môn (`"prepare"`), `ArcanaServerState.startSerpent` tạo `SerpentState` bay thẳng theo hướng đã khóa. Mỗi khi chạm mục tiêu mới (`FireSkillEngine.serpentHit`), gây sát thương và phát gói `"impact"` ngay tại vị trí mục tiêu đó.
- **Hiệu Ứng VFX 3D Đa Lớp Nâng Cấp (`drawFlameSerpent`)**:
  - **Khi niệm (`prepare`)**: Cổng triệu hồi Long Môn 3D thẳng đứng gồm 2 vòng `draw3DOrientedTorusRing` xoay ngược chiều (`TEX_IMPACT_SHOCKWAVE` + `TEX_FORMATION_RUNES`) và cột sáng triệu hồi.
  - **Đầu Rồng 3D Điêu Khắc Chi Tiết**:
    - Cầu lò phản ứng nhiệt trắng sáng trong họng (`TEX_ENERGY_BEAM`) + cầu hào quang đầu (`TEX_SERPENT_HEAD`).
    - Hộp sọ trên + mõm rồng (`TEX_SERPENT_HEAD`) + **hàm dưới cử động há/ngậm gầm theo thời gian (`jawRoar`)**.
    - **2 mắt rồng phát sáng trắng-vàng** (`TEX_FIRE_SPARK`) + **cặp nanh rồng 3D sắc nhọn** (`draw3DTaperedTube`).
    - **Cặp sừng rồng 3D vuốt ngược** (`TEX_SERPENT_BODY`) + **2 dải râu rồng uốn lượn mềm mại theo sóng sin** (`TEX_FLAME_RIBBON`).
  - **Thân Rồng 16 Đốt Xoắn Ốc + Lõi Xương Sống + Chân Vuốt + Vệt Đất Cháy**:
    - 16 đốt ống 3D nối tiếp (`TEX_SERPENT_BODY`) uốn lượn 3 chiều theo hàm `sin/cos(worldTime * 0.48 - i * 0.60)`.
    - **Lõi cột sống plasma trắng-vàng** chạy xuyên bên trong cả 16 đốt (`TEX_ENERGY_BEAM`).
    - **Vây lưng lửa 3D** (`TEX_FIRE_SPARK`) trên mỗi đốt + **dải lụa lửa xoắn ốc** (`TEX_FLAME_RIBBON`) quấn quanh toàn thân.
    - **2 cặp chân vuốt rồng 3D** tại đốt thứ 3 (chi trước) và đốt thứ 9 (chi sau) + **vệt đất cháy đỏ rực** (`TEX_GROUND_TELEGRAPH`) trải dưới gầm rồng + đuôi lửa thuôn nhọn (`TEX_FIRE_TRAIL`).
  - **Va Chạm Đặc Trưng (`impact`)**: Vết cắn nanh rồng 3D chéo chữ X (`draw3DOrientedTorusRing` đôi dùng `TEX_FLAME_SLASH`), vòng xung kích, cầu nổ (`TEX_EXPLOSION_BURST`) và cột lửa bốc cao.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/flame_serpent.png`
  - VFX: `flame_serpent_head.png`, `flame_serpent_body.png`, `flame_ribbon.png`, `energy_beam.png`, `fire_spark.png`, `fire_trail.png`, `ground_telegraph.png`, `magic_formation_runes.png`, `impact_shockwave.png`, `flame_slash.png`, `explosion_burst.png`, `impact_flash.png`.

---

### 15. Falling Ember — Thiên Hỏa (`arcanaworld:falling_ember`)
- **Phân loại & Tier**: Tier 4 | `delayed_area` | `behaviorKey = "fire_delayed_ground_impact"`
- **Thông số trên Code**:
  - Mana: `52` | Cooldown: `440 ticks (22.0s)` | Cast Time: `20 ticks (1.0s)` + Thời gian thiên thạch rơi: `20 ticks (1.0s)`
  - Tầm chỉ định: `14.0 blocks` | Bán kính nổ (đã nhân `2.25`): `5.06 blocks` (`2.25 × 2.25`), tối đa `10 mục tiêu`.
  - Sát thương: Tâm `5.5 hearts × 2.4 = 13.2 hearts (26.4 HP)`, rìa `2.5 hearts × 2.4 = 6.0 hearts (12 HP)` + phá hủy địa hình hố thiên thạch (`FireBlockInteractionPolicy`, bán kính hố `2.5m`, tối đa `40 blocks`).
- **Cách Code Hoạt Động**:
  - Tọa độ mặt đất `confirmedGroundCenter` được khóa cứng lúc xác nhận.
  - `ArcanaServerState.scheduleMeteor` tạo `MeteorState` xuất phát từ trên bầu trời cách tâm `22m` по trục Y và lệch `5m` theo phương ngang, lao chéo xuống tâm đã khóa trong `20 ticks`.
- **Hiệu Ứng VFX 3D (`drawFallingEmber`)**:
  - **`prepare`**: Vòng cảnh báo mặt đất (`TEX_GROUND_TELEGRAPH`), cổ ngữ (`TEX_FORMATION_RUNES`) và cột tia định vị bắn thẳng lên trời cao `24m` (`TEX_ENERGY_BEAM`).
  - **Thiên thạch đang rơi (`projectile_update`)**: Khối tảng thiên thạch kép 3D (`draw3DVoxelBox` dùng `TEX_METEOR_CORE`) tự xoay quanh 3 trục, bọc trong cầu nhật hoa (`TEX_SOLAR_CORE`), kéo theo **đuôi khí quyển hình nón 3D khổng lồ dài `9.5m` (`TEX_FIRE_TRAIL`)** và 4 mảnh thiên thạch con (`TEX_FIRE_SPARK`) bay quanh.
  - **Va chạm mặt đất (`impact`)**: 2 tầng sóng xung kích Torus 3D, vòm cầu nổ (`TEX_EXPLOSION_BURST`), lõi chớp (`TEX_IMPACT_FLASH`) và cột trụ magma cao `16.0m`.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/falling_ember.png`
  - VFX: `meteor_core.png`, `solar_core.png`, `fire_trail.png`, `fire_spark.png`, `ground_telegraph.png`, `magic_formation_runes.png`, `energy_beam.png`, `impact_shockwave.png`, `explosion_burst.png`, `impact_flash.png`.

---

### 16. Firewall — Tường Viêm (`arcanaworld:firewall`)
- **Phân loại & Tier**: Tier 4 | `barrier` | `behaviorKey = "fire_barrier_crossing"`
- **Thông số trên Code**:
  - Mana: `42` | Cooldown: `420 ticks (21.0s)` | Cast Time: `15 ticks (0.75s)`
  - Tầm đặt: `6.0 blocks` | Chiều rộng tường (đã nhân `2.25`): `13.5 blocks` (`6.0 × 2.25`), cao `2.0m`, dày `3.375m` | Thời lượng: `100 ticks (5.0s)`.
  - Sát thương khi kẻ địch vượt tường: `1.0 heart × 2.0 = 2.0 hearts` mỗi lần chạm (tối đa `2 lần/mục tiêu`) + `Burn Tier 4`.
- **Cách Code Hoạt Động**:
  - **Hold-to-Preview**: Hiển thị bức tường hộp 3D bán trong suốt vuông góc với hướng nhìn.
  - Khi thả phím: `ArcanaServerState.placeFirewall` khóa tâm và hướng tường. Trong `tickFirewalls`, mỗi khi kẻ địch cắt qua mặt phẳng tường, gây sát thương và phát gói `"impact"` ngay tại vị trí kẻ địch.
- **Hiệu Ứng VFX 3D (`drawFirewall`)**:
  - **Tường duy trì**: 7 phân đoạn tường thành 3D (`draw3DVoxelBox` dùng `TEX_FIREWALL`) nhấp nhô theo sóng sin, 5 cột trụ tháp lửa 3D (`TEX_ENERGY_BEAM`) cao `4.2m`, các hạt tàn lửa voxel 3D bay lên (`TEX_FIRE_SPARK`) và chân tường cháy rực (`TEX_GROUND_TELEGRAPH`).
  - **Khi kẻ địch vượt tường (`impact`)**: Bùng vòng sóng xung kích định hướng (`draw3DOrientedTorusRing`), cầu nổ (`TEX_EXPLOSION_BURST`) và cột lửa trừng phạt ngay trên mục tiêu.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/firewall.png`
  - VFX: `firewall.png`, `energy_beam.png`, `fire_spark.png`, `ground_telegraph.png`, `impact_shockwave.png`, `explosion_burst.png`.

---

### 17. Blazing Afterimage — Hỏa Ảnh (`arcanaworld:blazing_afterimage`)
- **Phân loại & Tier**: Tier 5 | `mobility_burst` | `behaviorKey = "fire_dash_delayed_burst"`
- **Thông số trên Code**:
  - Mana: `48` | Cooldown: `340 ticks (17.0s)` | Cast Time: `7 ticks (0.35s)`
  - Cự ly lướt: `6.0 blocks` | Bán kính nổ tàn ảnh (đã nhân `2.25`): `3.375 blocks` (`1.5 × 2.25`) sau `14 ticks (0.7s)`.
  - Sát thương: Đường lướt gây `1.5 hearts × 2.0 = 3.0 hearts`; tàn ảnh phát nổ gây thêm `2.0 hearts × 2.0 = 4.0 hearts` ở tâm (`3.0 hearts` ở rìa) + cấp `Haste I` trong `40 ticks`.
- **Cách Code Hoạt Động**:
  - Người chơi lướt đi theo hướng di chuyển WASD/camera, để lại một `AfterimageBurst` khóa cố định tại tọa độ xuất phát `dash.start()`. Sau `14 ticks`, phân thân phát nổ (`tickAfterimages`).
- **Hiệu Ứng VFX 3D (`drawDashSkill` — nhánh `blazing_afterimage`)**:
  - Tại vị trí xuất phát, dựng **tượng phân thân người lửa 3D gồm đủ 6 khối cơ thể (`draw3DVoxelBox` dùng `TEX_AFTERIMAGE_SILHOUETTE`)**: Đầu, Thân trên, Tay trái, Tay phải, Chân trái, Chân phải đang trong tư thế lao tới, bao quanh bởi vòng Torus đỏ rực (`TEX_IMPACT_SHOCKWAVE`), trước khi phát nổ thành cầu lửa 3D ở tick thứ 14.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/blazing_afterimage.png`
  - VFX: `afterimage_silhouette.png`, `flame_ribbon.png`, `burn_status.png`, `fire_spark.png`, `impact_shockwave.png`, `explosion_burst.png`, `impact_flash.png`.

---

### 18. Infernal Ring — Phần Thiên Luân (`arcanaworld:infernal_ring`)
- **Phân loại & Tier**: Tier 5 | `ring_area` | `behaviorKey = "fire_ring_tick"`
- **Thông số trên Code**:
  - Mana: `62` | Cooldown: `500 ticks (25.0s)` | Cast Time: `20 ticks (1.0s)`
  - Bán kính vòng (đã nhân `2.25`): `9.0 blocks` (`4.0 × 2.25`) | Thời lượng: `60 ticks (3.0s)`.
  - Sát thương: Nhịp đầu lúc mở vòng + 3 nhịp tiếp theo (mỗi `20 ticks`), mỗi nhịp `2.0 hearts × 2.2 = 4.4 hearts` + làm chậm `Slowness I` + `Burn Tier 5`.
- **Cách Code Hoạt Động**:
  - Khóa tâm tại vị trí người chơi lúc tung chiêu (`startRingZone`), tạo `TickZone` đứng yên tại tọa độ thế giới đó và phát thêm xung `"impact"` mỗi nhịp.
- **Hiệu Ứng VFX 3D (`drawInfernalRing`)**:
  - Ấn đại hỏa luân dưới đất (`TEX_INFERNAL_RING`), vòng Torus 3D dày ở rìa, **6 quả cầu lửa 3D (`draw3DSphere` dùng `TEX_FIRE_PROJECTILE`)** bay tuần tra quanh chu vi kèm 6 cột trụ lửa (`TEX_ENERGY_BEAM`) và sóng xung kích lan tỏa mỗi nhịp.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/infernal_ring.png`
  - VFX: `infernal_ring.png`, `fire_projectile.png`, `energy_beam.png`, `impact_shockwave.png`.

---

### 19. Inferno Mantle — Viêm Giáp (`arcanaworld:inferno_mantle`)
- **Phân loại & Tier**: Tier 5 | `defense` | `behaviorKey = "fire_guard_reflect"`
- **Thông số trên Code**:
  - Mana: `56` | Cooldown: `1800 ticks (1 phút 30 giây)` | Cast Time: `12 ticks (0.6s)`
  - Thời lượng: **`1200 ticks (60 giây)`**.
  - Hiệu ứng phòng thủ cấp cao:
    1. Giảm **`35%` sát thương nhận vào** (`reduction = 0.35f`) và phản sát thương lửa (`1.0 heart × 1.8 = 1.8 hearts`) tối đa **`12 lần`**.
    2. **Thanh tẩy và miễn nhiễm toàn bộ hiệu ứng xấu (`purgeHarmfulEffects`)** ngay khi bật và mỗi `0.5s` trong suốt 60 giây.
    3. Cấp **`Resistance II`**, **`Fire Resistance I`**, **`Absorption II`** (4 tim vàng) và **`Regeneration I`** trong 60 giây.
    4. **Cộng dồn độc lập**: Có thể bật cùng lúc với **Flame Guard** và **Thermal Edge**.
- **Hiệu Ứng VFX 3D (`drawInfernoMantle`)**:
  - Bám theo chuyển động và góc xoay thân (`bodyYaw`) của người chơi:
    - **Góc nhìn thứ ba**: Dựng bộ giáp 3D thực thụ gồm **2 giáp vai Pauldrons nghiêng (`draw3DVoxelBox` dùng `TEX_INFERNO_MANTLE`)**, **giáp ngực Cuirass**, **giáp lưng**, **vương miện lửa 3D (`draw3DTorusRing`)** trên đỉnh đầu, và 2 vòng đai lửa xoay ngược chiều quanh thân.
    - **Góc nhìn thứ nhất (First-Person)**: Vẽ 2 bao tay giáp lửa 3D hai bên rìa màn hình để không che tầm nhìn tâm ngắm.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/inferno_mantle.png`
  - VFX: `inferno_mantle.png`, `impact_shockwave.png`.

---

### 20. Thermal Overload — Bạo Nhiệt (`arcanaworld:thermal_overload`)
- **Phân loại & Tier**: Tier 5 | `heat_burst` | `behaviorKey = "fire_heat_burst"`
- **Thông số trên Code**:
  - Mana: `50` | Cooldown: `460 ticks (23.0s)` | Cast Time: `10 ticks (0.5s)`
  - Tiêu thụ Nhiệt: Tối đa `50 Heat` hiện có (`spent = min(50, lastCastHeat)`).
  - Bán kính nổ (đã nhân `2.25`): `6.75 blocks` (`3.0 × 2.25`), tối đa `10 mục tiêu`.
  - Sát thương: `(4.0 + min(3.0, spent × 0.06)) × 2.3` → lên tới **`16.1 hearts (32.2 HP)`** ở tâm khi đủ 50 Heat + `Burn Tier 5`.
- **Hiệu Ứng VFX 3D (`drawThermalOverload`)**:
  - 2 tầng sóng xung kích Torus 3D (`TEX_IMPACT_SHOCKWAVE`), cầu nổ lõi (`TEX_EXPLOSION_BURST`) bọc trong **cầu biến dạng nhiệt 3D (`TEX_HEAT_DISTORTION`)** xoay ngược chiều và cột trụ nhiệt cao `14.0m` (`TEX_ENERGY_BEAM`).
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/thermal_overload.png`
  - VFX: `impact_shockwave.png`, `explosion_burst.png`, `heat_distortion.png`, `energy_beam.png`.

---

### 21. Solar Core — Thái Dương (`arcanaworld:solar_core`)
- **Phân loại & Tier**: Tier 6 (Ultimate) | `ultimate_area` | `behaviorKey = "fire_delayed_area_tick"`
- **Thông số trên Code**:
  - Mana: `220` | Cooldown: `2000 ticks (100.0s)` | Cast Time: `100 ticks (5.0s)`
  - Tầm đặt: `16.0 blocks` | Bán kính vùng (đã nhân `2.25`): **`11.25 blocks`** (`5.0 × 2.25`), tối đa `20 mục tiêu`.
  - Vòng đời trên Server (`scheduleSolarCore`):
    1. `30 ticks (1.5s)` đầu: Tụ lõi Thái Dương (`DelayedArea`), sau đó kích hoạt chấn động mặt đất (`FireBlockInteractionPolicy`).
    2. `80 ticks (4.0s)` tiếp theo: Duy trì `TickZone` và `ActiveVfx` tại tọa độ đã khóa, phát **4 nhịp bão mặt trời** (mỗi `20 ticks`), mỗi nhịp gây `1.75 hearts × 2.7 = 4.725 hearts (9.45 HP)` + `Burn Tier 6`.
- **Hiệu Ứng VFX 3D Đa Lớp Nâng Cấp (`drawSolarCore`)**:
  - **Giai đoạn Thăng Thiên Tụ Lõi (`prepare` — 30 ticks)**:
    - Ngôi sao 3D **từ từ bay lên cao từ mặt đất (`y + 1.2m` → `y + 5.2m`)** và lớn dần trong khi **6 tia năng lượng (`draw3DTaperedTube` dùng `TEX_ENERGY_BEAM`)** từ rìa vòng cổ ngữ hội tụ thẳng vào tâm mặt trời.
  - **Giai đoạn Thái Dương Tinh Duy Trì (`active` / `area_start`)**:
    - **3 lớp cầu mặt trời 3D lồng nhau** ở độ cao `y + 5.2m`: Nhân quang cầu trắng (`TEX_ENERGY_BEAM`), sắc cầu vàng rực (`TEX_SOLAR_CORE`), và vỏ nhật hoa (`TEX_HEAT_DISTORTION`).
    - **3 vòng Hỗn Thiên Nghi 3D (Gyroscopic Armillary Rings)** dùng `draw3DOrientedTorusRing` nghiêng và xoay độc lập quanh mặt trời trên 3 trục không gian (`TEX_FORMATION_CORE`, `TEX_FORMATION_RUNES`, `TEX_IMPACT_SHOCKWAVE`).
    - **6 vệ tinh mặt trời 3D (`TEX_FIRE_PROJECTILE`)** quay quanh quỹ đạo và phóng 6 dải quang trụ chéo (`TEX_FLAME_RIBBON`) nối xuống 6 cột trụ ánh sáng dưới mặt đất.
  - **Hiệu Ứng Xung Bão Mặt Trời (`impact` mỗi nhịp sát thương)**:
    - Sóng xung kích kép dưới mặt đất + bùng sáng nhật hoa (`TEX_EXPLOSION_BURST` + `TEX_IMPACT_FLASH`) + **8 tia bão mặt trời (`TEX_ENERGY_BEAM`)** phóng từ tâm Thái Dương quét dọc mặt đất.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/solar_core.png`
  - VFX: `solar_core.png`, `magic_formation_core.png`, `magic_formation_runes.png`, `ground_telegraph.png`, `impact_shockwave.png`, `energy_beam.png`, `heat_distortion.png`, `flame_ribbon.png`, `fire_projectile.png`, `explosion_burst.png`, `impact_flash.png`.

---

### 22. Infernal Prison — Hỏa Ngục (`arcanaworld:infernal_prison`)
- **Phân loại & Tier**: Tier 6 (Ultimate) | `ultimate_ring` | `behaviorKey = "fire_ring_tick_boss_scaled"`
- **Thông số trên Code**:
  - Mana: `240` | Cooldown: `2200 ticks (110.0s)` | Cast Time: `100 ticks (5.0s)`
  - Tầm đặt: `12.0 blocks` | Bán kính ngục (đã nhân `2.25`): **`11.25 blocks`** (`5.0 × 2.25`) | Thời lượng: `80 ticks (4.0s)`.
  - Sát thương & Khống chế (`startPrisonRing`): Nhịp mở màn `2.0 hearts × 2.6 = 5.2 hearts` + 4 nhịp tiếp theo (mỗi `20 ticks`), mỗi nhịp `1.5 hearts × 2.6 = 3.9 hearts` + làm chậm nặng **`Slowness II`** (`slowAmount = 0.35f`) + `Burn Tier 6`.
- **Hiệu Ứng VFX 3D Đa Lớp Nâng Cấp (`drawInfernalPrison`)**:
  - **Hiệu Ứng Giáng Ngục & Cổng Thoát Hiểm**:
    - Lồng ngục trượt dựng lên trong `10 ticks` đầu tới độ cao `7.6m`, khóa bằng **3 tầng vòng đại xích 3D (`TEX_INFERNAL_RING`)** ở chân (`0.35m`), lưng chừng (`3.6m`) và đỉnh (`7.0m`).
    - **11 trụ cột ngục tối 3D (`TEX_INFERNAL_PRISON_CAGE`)**: Mỗi trụ gồm bệ đá voxel 3D ở chân, thân trụ đôi (`TEX_INFERNAL_PRISON_CAGE` + lõi sáng `TEX_ENERGY_BEAM`), vòng khóa vuông xoay 3D ở giữa thân (`TEX_FORMATION_CORE`), và mũi giáo nhọn 3D trên đỉnh.
    - **Cổng Thoát Hiểm (Escape Route tại vị trí trụ số 0)**: Đúng theo thiết kế của Infernal Prison, vị trí trụ số 0 không đóng thanh chắn cao mà mở một **cổng ngưỡng lục bảo phát sáng** để tạo lối thoát chiến thuật.
  - **Xích Lửa Đan Chéo & Con Mắt Cai Ngục**:
    - Giữa các trụ cột liền kề căng **các sợi xích lửa 3D đan chéo chữ X (`draw3DTaperedTube` dùng `TEX_FLAME_RIBBON`)**.
    - Trên đỉnh lồng ngục (`y + 8.8m`) lơ lửng **Con Mắt Cai Ngục 3D (`TEX_FORMATION_CORE` + `TEX_INFERNAL_PRISON_CAGE`)** nối với đỉnh các trụ bằng các thanh giằng năng lượng.
  - **Xung Siết Ngục (`impact`)**: Mỗi nhịp sát thương phát ra 2 vòng sóng xung kích **thu hẹp từ rìa vào tâm (`contract`)** thể hiện lực ép của Hỏa Ngục.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/infernal_prison.png`
  - VFX: `infernal_prison_cage.png`, `infernal_ring.png`, `magic_formation_runes.png`, `magic_formation_core.png`, `flame_ribbon.png`, `energy_beam.png`, `impact_shockwave.png`.

---

### 23. Final Ember — Tận Diệm (`arcanaworld:final_ember`)
- **Phân loại & Tier**: Tier 6 (Ultimate) | `ultimate_burst` | `behaviorKey = "fire_delayed_burst_heat_cost"`
- **Thông số trên Code**:
  - Mana: `280` | Cooldown: `2400 ticks (120.0s)` | Cast Time: `100 ticks (5.0s)` + Thời gian co rút điểm kỳ dị: `30 ticks (1.5s)`
  - Yêu cầu Nhiệt tối thiểu để niệm: `50 Heat` | Tiêu thụ khi nổ: `70 Heat`.
  - Tầm đặt: `16.0 blocks` | Bán kính nổ (đã nhân `2.25`): **`9.0 blocks`** (`4.0 × 2.25`), tối đa `12 mục tiêu`.
  - Sát thương hủy diệt: Tâm **`12.0 hearts × 2.8 = 33.6 hearts (67.2 HP)`**, rìa **`6.0 hearts × 2.8 = 16.8 hearts (33.6 HP)`** + `Burn Tier 6`.
- **Hiệu Ứng VFX 3D Đa Lớp Nâng Cấp (`drawFinalEmber`)**:
  - **Giai đoạn Co Rút Điểm Kỳ Dị (`prepare` — 30 ticks)**:
    - Toàn bộ các vòng cổ ngữ và sóng xung kích **co rút mạnh vào tâm theo hàm bậc hai (`implosion` từ `1.0` về `0.18`)**, tốc độ xoay tăng vọt.
    - Ngôi sao hấp hối (`TEX_METEOR_CORE` + `TEX_IMPACT_FLASH`) hạ thấp dần trong khi **8 luồng chân không 3D (`TEX_FLAME_RIBBON`) và 8 mảnh thiên thạch (`TEX_FORMATION_CORE`) bị hút ngược từ ngoài rìa vào lõi ngôi sao**.
  - **Giai đoạn Siêu Tân Tinh Bùng Nổ (`impact`)**:
    1. **3 tầng vòm cầu nổ 3D lồng nhau**: Lõi chớp trắng (`TEX_IMPACT_FLASH`), quả cầu lửa vàng cam (`TEX_EXPLOSION_BURST`), và vỏ khói tàn đỏ sẫm (`TEX_FIRE_DISSIPATION`).
    2. **3 vòng sóng xung kích 3D**: Sóng sát đất, sóng tầng trung và vòng xích đạo nghiêng 3D (`draw3DOrientedTorusRing`).
    3. **Cột thiên hỏa cao `24.0m` (`TEX_ENERGY_BEAM`)** xuyên thẳng lên trời kèm **đám mây nấm 3D (`TEX_SOLAR_CORE` + vòng vương miện `TEX_IMPACT_SHOCKWAVE`)** dâng cao dần từ `7.5m` lên `14.0m`.
    4. **8 gai nham thạch 3D (`TEX_METEOR_CORE`)** đâm chéo từ tâm ra ngoài + **8 tảng đá magma 3D bay văng theo quỹ đạo parabol**.
- **Assets Sử Dụng**:
  - Icon GUI: `textures/gui/skills/fire/final_ember.png`
  - VFX: `meteor_core.png`, `solar_core.png`, `magic_formation_runes.png`, `magic_formation_core.png`, `ground_telegraph.png`, `impact_shockwave.png`, `explosion_burst.png`, `impact_flash.png`, `energy_beam.png`, `flame_ribbon.png`, `fire_dissipation.png`.

---

### 24. Law of Flame — Hỏa Chi Pháp Tắc (`arcanaworld:law_of_flame`)
- **Phân loại & Tier**: Tier 6 (Ultimate) | `ultimate_state` | `behaviorKey = "fire_heat_control_release"`
- **Thông số trên Code**:
  - Mana: `260` | Cooldown: `2800 ticks (140.0s)` | Cast Time: `100 ticks (5.0s)`
  - Yêu cầu Nhiệt: **`100 Heat` (Full Heat)**.
  - Bán kính đại trận (`FireBalance.LAW_OF_FLAME_RADIUS`): **`32.0 blocks` (đường kính `64 blocks` = 4 chunks)**, tối đa **`64 mục tiêu`**.
  - Cơ chế 2 giai đoạn (`startLawOfFlame` & `releaseLawOfFlame`):
    1. **Khi mở đại trận (`100 ticks = 5.0s`)**: Phát sóng xung kích mở màn (`2.0 hearts × 3.0 = 6.0 hearts`), cấp `Strength I`, tăng **`+8%` sát thương** và **`+15%` lượng Nhiệt tích lũy** cho mọi kỹ năng Hỏa khác trong thời gian duy trì.
    2. **Khi kết thúc 5 giây (hoặc nhấn phím kỹ năng lần nữa để kích nổ sớm)**: Giải phóng toàn bộ Nhiệt thành sóng hủy diệt toàn trận (`(2.0 + min(8.0, heat × 0.08)) × 3.0` → lên tới **`30.0 hearts = 60.0 HP`** ở tâm và **`21.0 hearts = 42.0 HP`** ở rìa trên toàn bộ bán kính 32 blocks!).
- **Hiệu Ứng VFX 3D Đa Lớp Nâng Cấp (`drawLawOfFlame`)**:
  - **Giai đoạn Khai Mở Đại Trận (`prepare` — 100 ticks) & Xung Kích Mở Màn (`cast` / `active` 18 ticks đầu)**:
    - Trong 5 giây niệm, 3 tầng đại trận bung mở dần theo hàm bậc hai (`unfold`) ra toàn bộ bán kính `32.0m`, trong khi Quả cầu Thái Dương Pháp Tắc thăng thiên từ `y + 1.1m` lên `y + 3.2m`. Ngay khi hoàn tất niệm, phát nổ **2 vòng sóng xung kích trắng-vàng 3D** quét toàn trận kèm chớp sáng `TEX_IMPACT_FLASH`.
  - **Đại Trận 6 Tầng Duy Trì (`prepare` / `cast` / `active`)**:
    - **Tầng 1, 2, 3**: 3 tầng vòng đại cổ ngữ (`TEX_FORMATION_RUNES`) kèm **vành Torus kép 3D (`TEX_IMPACT_SHOCKWAVE` + `TEX_FORMATION_CORE`)** xếp chồng ở độ cao `0.02m`, `0.35m`, `0.75m` xoay ngược chiều nhau, kết nối bởi **mạng lưới ngôi sao 8 cánh 3D (`draw3DTaperedTube`)** nổi trên mặt đất.
    - **Tầng 4**: Quả cầu Thái Dương Pháp Tắc 3D **5 lớp cầu lồng nhau** (`TEX_IMPACT_FLASH`, `TEX_ENERGY_BEAM`, `TEX_FORMATION_CORE`, `TEX_EXPLOSION_BURST`, `TEX_FIRE_DISSIPATION`) lơ lửng ở `y + 3.2m` trên tâm Mandala kép, bao quanh bởi **3 vòng Hỗn Thiên Nghi nghiêng 3D (`draw3DOrientedTorusRing`) + 1 vành hào quang ngang**, **8 ấn chú Voxel 3D bay quanh quỹ đạo**, và cột trục xuyên tâm cao `9.5m`.
    - **Tầng 5**: **8 cột trụ Pháp Tắc vòng ngoài** cao `15.3m` kèm **8 bia đá cổ ngữ 3D 4 khối (`draw3DVoxelBox`)** bay lên xuống, nối trực tiếp về tâm `y + 3.2m` bằng **8 dây xích ánh sáng 3D** và nối liền nhau thành bát giác trận + **6 cột trụ vòng trong (`TEX_ENERGY_BEAM`)** liên kết mạng lục giác 3D.
    - **Tầng 6**: Sóng xung kích Torus kép 3D quét định kỳ từ tâm ra rìa 32 blocks mỗi `30 ticks` (kèm sóng cộng hưởng lệch pha `15 ticks`).
  - **Kích Nổ Pháp Tắc (`impact`)**: **Vòm cầu siêu tân tinh 5 lớp rộng tới `20.0m`** (`TEX_EXPLOSION_BURST` + `TEX_IMPACT_FLASH`) cắt ngang bởi 2 vòng xích đạo nghiêng 3D, **3 tầng sóng đại hồng thủy lửa Torus 3D**, 12 tia nứt mặt đất và **12 cột thiên trụ cao `22.0m`** (lõi trắng + vỏ cam + cầu nổ đỉnh `21.5m` + 2 tầng mảnh bia đá cổ ngữ 3D bay xoắn ốc) bùng lên dọc theo đại trận.
- **Assets Sử Dụng** (`src/main/resources/assets/arcanaworld/`):
  - Icon GUI: `textures/gui/skills/fire/law_of_flame.png`
  - VFX: `magic_formation_runes.png`, `magic_formation_core.png`, `impact_shockwave.png`, `energy_beam.png`, `explosion_burst.png`, `impact_flash.png`.
