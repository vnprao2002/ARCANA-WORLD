# ARCANA WORLD — QUẢN TRỊ RỦI RO KỸ THUẬT & TRẠNG THÁI QUYẾT ĐỊNH CỦA CHỦ DỰ ÁN (`08_RISKS_AND_OWNER_DECISIONS`)
**Phiên bản tài liệu:** `2.2.0-ADJUSTED` — Pre-Implementation Decision & Risk Governance  
**Trạng thái phê duyệt:** Đã tiếp nhận chỉ thị điều chỉnh từ Chủ dự án (Owner Directives)  
**Nguyên tắc bắt buộc (PART 1.2 & 1.3):** Tuyệt đối không tự suy diễn, không tự bịa thêm thiết kế ngoài tài liệu, không tự áp dụng các giá trị gameplay cho các mục `TBD` khi chưa có phê duyệt rõ ràng. Bảo vệ 100% nguyên trạng mã nguồn, tài sản số (asset gốc) và tài liệu trong giai đoạn lập kế hoạch.

---

## 1. BẢNG TRẠNG THÁI VÀ CHỈ THỊ CHÍNH THỨC CỦA CHỦ DỰ ÁN CHO CÁC QUYẾT ĐỊNH (`OWN-DEC-01` .. `OWN-DEC-09`)

### 1.1. Nhóm A — 4 Cổng Quyết Định `TBD` Trong Đặc Tả Gameplay (`OWN-DEC-01` .. `OWN-DEC-04`)
> [!IMPORTANT]
> **CHỈ THỊ CỦA CHỦ DỰ ÁN (DIRECTIVE #1):** Giữ nguyên `OWN-DEC-01` đến `OWN-DEC-04` ở trạng thái **`UNRESOLVED TBD`**. Tuyệt đối **KHÔNG** áp dụng các thông số gameplay đề xuất vào mã nguồn cho đến khi Chủ dự án phê duyệt rõ ràng từng mục.

| Mã Quyết Định | Nội Dung Quyết Định | Trạng Thái Phê Duyệt | Chỉ Thị Thực Thi Kỹ Thuật |
| :--- | :--- | :---: | :--- |
| **`OWN-DEC-01`**<br>*(`TBD-02-01`)* | **Tỷ lệ thức tỉnh bẩm sinh đạt đủ 5 hệ ma pháp** ngay khi tạo nhân vật (`02_CORE_SYSTEMS` Mục 5.1). | **`UNRESOLVED TBD — PENDING OWNER DECISION`** | **KHÔNG** hardcode giá trị `0.1%` hay bất kỳ giá trị nào vào mã nguồn. Khai báo tham số trong `ArcanaServerConfig` dưới dạng cờ chờ cấu hình `innate_five_school_chance_tbd`, giữ nguyên cờ `TBD` trong tài liệu thiết kế. |
| **`OWN-DEC-02`**<br>*(`TBD-02-02`)* | **Biểu phí `Arcana Credit (₳)` và vật liệu cộng hưởng** cho lần thức tỉnh hệ thứ 2, 3, 4, 5 tại `resonance_chamber` (`02_CORE_SYSTEMS` Mục 5.1). | **`UNRESOLVED TBD — PENDING OWNER DECISION`** | **KHÔNG** áp dụng biểu phí lũy tiến `1.000 ₳` .. `25.000 ₳`. Định nghĩa cấu trúc JSON schema nạp dữ liệu từ Datapack nhưng để dữ liệu giá trị cụ thể ở trạng thái `TBD` chờ duyệt. |
| **`OWN-DEC-03`**<br>*(`TBD-02-03`)* | **Hệ số nhân EXP tu luyện (`Multi-School Burden`)** khi sở hữu 3, 4 và 5 hệ (mốc 2 hệ $= 1.5\times$ đã khóa). | **`UNRESOLVED TBD — PENDING OWNER DECISION`** | **KHÔNG** áp dụng công thức tuyến tính `+0.5x` (`2.0x / 2.5x / 3.0x`). Thiết kế interface `CultivationBurdenCalculator` cho phép nhận tham số từ config khi có quyết định chính thức. |
| **`OWN-DEC-04`**<br>*(`TBD-02-04`)* | **Phím mặc định (`Default Keybindings`)** cho 4 ô kỹ năng, Ô kỹ năng vũ khí, Vòng Chọn Hệ (`Radial Wheel`) và Đổi thế nội tại (`Manual Stance Toggle`). | **`UNRESOLVED TBD — PENDING OWNER DECISION`** | Đăng ký toàn bộ phím qua `KeyBindingHelper` của Fabric nhưng giữ trạng thái gán phím mặc định là cấu hình đề xuất; không tự ý thay đổi ánh xạ phím hiện có cho đến khi được duyệt. |

---

### 1.2. Nhóm B — Các Quyết Định Về Mô Hình 3D, Asset Cũ & Bản Quyền Tài Nguyên (`OWN-DEC-05` .. `OWN-DEC-08`)

| Mã Quyết Định | Nội Dung Kiểm Toán Asset | Trạng Thái Phê Duyệt | Chỉ Thị Thực Thi Kỹ Thuật (Chủ Dự Án Directives #2 & #3) |
| :--- | :--- | :---: | :--- |
| **`OWN-DEC-05`** | **4 Model 3D Thực Thể trong `assets/texture/3d/`** (`black-hound`, `ice-hound`, `stone-golem`, `black-bone-warrior`). | **`PENDING INDIVIDUAL TECHNICAL VALIDATION`** | **BẢO TỒN NGUYÊN VẸN FILE GỐC.** Tuyệt đối không xóa, không ghi đè và không đổi tên file trong `assets/texture/3d/`. Chuẩn bị các bản sao độc lập (separate review copies) được chuyển đổi/gán ID để trình Chủ dự án đánh giá kỹ thuật từng model. |
| **`OWN-DEC-06`** | **Hai model 3D cho `ember_pickaxe`** (`fire-pickaxe` 154 cubes vs. `Ember_Auto_Smelt_Pickaxe` 88 cubes). | **`PENDING INDIVIDUAL TECHNICAL VALIDATION`** | **BẢO TỒN CẢ 2 BẢN GỐC.** Tạo bản copy thử nghiệm điều chỉnh tâm `[8,8,8]` của `Ember_Auto_Smelt_Pickaxe` trong thư mục staging riêng để Chủ dự án kiểm tra trực quan so với bản cũ. |
| **`OWN-DEC-07`** | **Bảng màu xanh băng của `flamebound_sword.json`** (`fantasy-sword`). | **`PENDING INDIVIDUAL TECHNICAL VALIDATION`** | **KHÔNG ĐỔI MÀU / GHI ĐÈ FILE GỐC.** Giữ nguyên file texture xanh băng gốc. Chuẩn bị một file texture copy riêng (`flamebound_sword_red_preview.png`) để Chủ dự án so sánh và duyệt trước khi áp dụng. |
| **`OWN-DEC-08`** | **Xử lý 15 thư mục model 3D chưa gán ID trong `assets/texture/3d/`.** | **`APPROVED IN PRINCIPLE`** | **LƯU TRỮ AN TOÀN, TUYỆT ĐỐI KHÔNG XÓA.** Di chuyển toàn bộ các model 3D unmapped sang thư mục lưu trữ an toàn `assets_archive/legacy_assets/unmapped_3d/` để phục vụ mở rộng trong tương lai. |

---

### 1.3. Nhóm C — Quyết Định Về Dọn Dẹp Tài Liệu Cũ (`OWN-DEC-09`)
> [!WARNING]
> **CHỈ THỊ CỦA CHỦ DỰ ÁN (DIRECTIVE #4):** `OWN-DEC-09` **CHƯA ĐƯỢC DUYỆT (`NOT APPROVED YET`)**. Tuyệt đối **KHÔNG XÓA** bất kỳ tài liệu nào. Phải kiểm tra bảo toàn 100% thông tin kỹ thuật độc nhất và cung cấp danh sách xóa chính xác để Chủ dự án phê duyệt từng dòng.

| Mã Quyết Định | Nội Dung Dọn Dẹp | Trạng Thái Phê Duyệt | Chỉ Thị Thực Thi Kỹ Thuật |
| :--- | :--- | :---: | :--- |
| **`OWN-DEC-09`** | **Dọn dẹp 113 tài liệu cũ/file rác ngoài `docs/integrated_rework/`.** | **`NOT APPROVED YET — PENDING VERIFICATION & APPROVAL`** | Giữ nguyên toàn bộ file trên đĩa. Trình danh sách chi tiết (Mục 4 dưới đây) kèm bằng chứng xác minh không làm mất thông tin hữu ích để chờ Chủ dự án duyệt chính thức. |

---

## 2. TRẠNG THÁI CÁC Ý TƯỞNG CẢI TIẾN TÙY CHỌN (`OPT-IDEA-01` & `OPT-IDEA-02`)
> [!NOTE]
> **CHỈ THỊ CỦA CHỦ DỰ ÁN (DIRECTIVE #5):** Tạm thời đưa `OPT-IDEA-01` và `OPT-IDEA-02` **ra ngoài phạm vi triển khai (`EXCLUDED FROM SCOPE`)**. Tập trung 100% nguồn lực vào các yêu cầu cốt lõi của tài liệu thiết kế chính thức.

1. **`[OPT-IDEA-01]` (Nút chỉnh chất lượng VFX trên GUI):** `EXCLUDED FROM SCOPE (DEFERRED)`. Không thêm nút bấm vào GUI khi chưa có yêu cầu mới.
2. **`[OPT-IDEA-02]` (Hiệu ứng nhấp nháy HUD khi ngắt Tu luyện):** `EXCLUDED FROM SCOPE (DEFERRED)`. Giữ nguyên cơ chế thông báo mặc định của tài liệu thiết kế File `02`.

---

## 3. RÀ SOÁT ĐỀ XUẤT KIẾN TRÚC VFX KỸ NĂNG (DIRECTIVE #6)
> [!IMPORTANT]
> **LÀM RÕ ĐỊNH DANH KỸ THUẬT THEO CHỈ THỊ CHỦ DỰ ÁN:**
> Các yêu cầu như **Không cấp phát rác GC (Zero GC Allocation)**, **Tự động giảm hạt khi FPS < 45**, và **Khoảng cách culling cố định (64m / 96m)** phải được định danh là **CÁC ĐỀ XUẤT KỸ THUẬT / MỤC TIÊU PROFILING (`TECHNICAL PROPOSALS / PROFILING TARGETS`)**, KHÔNG PHẢI là quy tắc thiết kế bắt buộc cứng nhắc, trừ khi kết quả profiling thực tế chứng minh là cần thiết.
> 
> **Yêu cầu bất biến bắt buộc phải bảo toàn:** Toàn bộ hệ thống VFX kỹ năng phải đạt độ **sâu sắc, đa tầng (layered) và mang tính nhận diện hình ảnh độc đáo (visually distinctive)** theo đúng ngôn ngữ nghệ thuật của từng hệ ma pháp trong File `03`.

---

## 4. BÁO CÁO KIỂM TRA BẢO TOÀN THÔNG TIN TÀI LIỆU CŨ & DANH SÁCH ĐỀ XUẤT XÓA CHỜ DUYỆT (PHỤC VỤ `OWN-DEC-09`)

### 4.1. Bằng Chứng Bảo Toàn Thông Tin Độc Nhất Sang `v2.2.0`
Trước khi đưa bất kỳ file nào vào danh sách đề xuất xóa, chúng tôi đã đối chiếu từng phần nội dung:
1. **Toán học Hitbox & Hình học Chiêu thức (`SkillGeometry.java`):** Toàn bộ công thức kiểm tra va chạm hình cầu, hình nón, đường quét dash và snap sàn đã được bảo tồn nguyên vẹn trong class [`SkillGeometry.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/skill/SkillGeometry.java) và được phản ánh trong kiến trúc File `SYSTEM_ARCHITECTURE.md`.
2. **Toán học Dựng Hình 3D Procedural (`FireClientVfxRenderer.java`):** 7 hàm dựng hình 3D (Cầu, Hộp, Ống vuốt, Vòng xuyến ngang/nghiêng, Trụ đứng, Decal mặt đất) được bảo toàn 100% trong kế hoạch trích xuất sang `ProceduralVfxPrimitives.java`.
3. **Cấu trúc Xương & Animation 4 Entity 3D (`Arcana_World_Entity_Overview.md`):** Đã được kiểm kê đầy đủ thông số pivot, số lượng cube và animation tracks tại File `02_ASSET_INVENTORY_AND_MIGRATION.md` (Mục 2.2).
4. **Quy chuẩn Pixel Art 2D (`arcana_world_2d_png_asset_guidelines.md`):** Toàn bộ quy tắc viền tương phản cao, góc sáng $45^\circ$ và bảng màu 6 bậc đã được tích hợp đầy đủ vào File `06_ASSET_CREATION_PLAN.md`.
5. **Quy chuẩn Cân Bằng Gameplay & Lore:** Toàn bộ 17 hệ, 68 kỹ năng, 216 vật phẩm, 19 máy móc, 14 công trình và 8 biome đã được chuẩn hóa đồng bộ trong 16 file tại `docs/integrated_rework/` (đạt **100% STATIC_PASS**).

### 4.2. Danh Sách Đề Xuất Xóa Chờ Chủ Dự Án Phê Duyệt Từng Mục (`Exact Deletion Candidate List`)
*(Chỉ mang tính chất đệ trình, ZERO FILE bị xóa trong giai đoạn này)*

1. **20 File bản sao trùng lặp SHA-256 1:1 ở thư mục `d:\rpg-mod\docs/`:**
   - `docs/00_MASTER_INDEX.md` .. `docs/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (12 files)
   - `docs/DESIGN_DECISION_LOG.md`, `docs/DOCUMENT_AUDIT.md`, `docs/DOCUMENT_VALIDATION_REPORT.md`, `docs/SYSTEM_ARCHITECTURE.md` (4 files)
   - `docs/schemas/item_definition.schema.json`, `docs/schemas/machine_definition.schema.json`, `docs/schemas/skill_definition.schema.json` (3 files)
   - `docs/scripts/validate_docs.py` (1 file)
   *(Lý do: Trùng 100% từng byte với thư mục chính thức `docs/integrated_rework/`, đề xuất xóa để tránh tình trạng phân mảnh sửa nhầm file).*
2. **1 File báo cáo review đã tích hợp:** `docs/ARCANA_WORLD_FULL_DOCUMENT_REVIEW_AND_RECOMMENDATIONS.md`.
3. **9 File văn bản cắt dán / script tạm ở thư mục gốc:**
   - `cultivation_spec_snippet.txt`, `fire_headers.txt`, `matches.txt`, `missing_items_list.txt`, `realms_table.txt`, `sample_skill_01.txt`, `schools_list.txt` (7 files `.txt`)
   - `check_needs.py`, thư mục cache `__pycache__/` (2 items)
4. **9 File backup cũ trong `src/`:**
   - 5 file `.java.bak` (`FireClientVfxRenderer.java.bak`, `FireClientVfxRenderer.java.v1.bak`, `WaterClientVfxRenderer.java.bak`, `SkillGeometry.java.bak`, `SkillRegistry.java.bak`)
   - 4 file `.png.bak` trong `src/main/resources/.../vfx/fire/`
5. **74 File tài liệu v1.0 cũ / Word binary trùng lặp trong `docs/archive_old_docs/`:**
   - 6 file spec v1.0 cũ (`00-architecture-and-index.md` .. `04-mana-and-cultivation-spec.md`, `IMPLEMENTATION_CHANGELOG.md`)
   - 12 file bản sao lưu trước IMP-11 trong `docs/archive_old_docs/pre_imp11_backup/`
   - 2 file bản thảo Word rework cũ trong `docs/archive_old_docs/rework/`
   - 36 file `.docx` kỹ năng 28 hệ cũ và file tải trùng `(1)..(7)` trong `docs/archive_old_docs/skills/`
   - 12 file Word `.md.docx` trong `docs/archive_old_docs/skills/schools/`
   - 6 file tài liệu audit cũ đã được thay thế bởi `00_PROJECT_AUDIT_SUMMARY.md`.

---

## 5. KẾT QUẢ GHI NHẬN BUILD BASELINE CỦA DỰ ÁN TRƯỚC GIAI ĐOẠN 0 (DIRECTIVE #7)

Thực hiện chỉ thị kiểm tra và ghi nhận trạng thái build hiện tại làm mốc tham chiếu kỹ thuật (Baseline):
- **Lệnh thực thi:** `./gradlew build --info`
- **Môi trường:** JDK `21.0.12` (Eclipse Adoptium) · Gradle `8.10.2` · Fabric Loom `1.7.4` · Minecraft `1.21.1`
- **Kết quả Baseline:** **`BUILD SUCCESSFUL in 58s`**
- **Trạng thái task:** `10 actionable tasks: 10 up-to-date`
- **Đánh giá Baseline:**
  - Mã nguồn 38 file `.java` hiện tại biên dịch không có lỗi cú pháp Java 21.
  - Các bài kiểm thử đơn vị hiện có (`test`) vượt qua ở trạng thái nguyên thủy.
  - **Lưu ý kỹ thuật:** Mặc dù build thành công, code hiện tại phản ánh kiến trúc cũ (28 hệ, `ArcanaServerState` đơn khối, item rỗng, datagen chưa cấu hình, đường dẫn datapack 1.20). Mốc build này được lưu trữ làm baseline đối chiếu cho toàn bộ quá trình refactor sau này.

---

## 6. XÁC MINH CƠ SỞ THAM CHIẾU MÃ NGUỒN CHO MA TRẬN PHÂN LOẠI (DIRECTIVE #8)

Toàn bộ phân loại trong [`01_CODE_REUSE_AND_REPLACEMENT_MATRIX.md`](file:///d:/rpg-mod/docs/implementation_plan/01_CODE_REUSE_AND_REPLACEMENT_MATRIX.md) đều dựa trên việc đọc trực tiếp 100% dòng code thực tế:
- **`KEEP` (5 files):** [`FlameSerpentBbModel.java`](file:///d:/rpg-mod/src/client/java/com/arcanaworld/client/vfx/FlameSerpentBbModel.java) (731 dòng, phân tích keyframe animation độc lập không lỗi thời), [`SkillGeometry.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/skill/SkillGeometry.java) (toán học hitbox thuần túy không chứa logic hệ cũ), các Screen base và Mixin input.
- **`REFACTOR` (12 files):** [`FireClientVfxRenderer.java`](file:///d:/rpg-mod/src/client/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java) (chứa 7 primitive 3D xuất sắc nhưng đang private static trong file 4.117 dòng cần tách), [`ArcanaHubScreen.java`](file:///d:/rpg-mod/src/client/java/com/arcanaworld/client/gui/ArcanaHubScreen.java) (cần gắn tab 3 trục mới), các Registry.
- **`REPLACE` (5 files):** [`ArcanaServerState.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/state/ArcanaServerState.java) (1.849 dòng ôm đồm đa trách nhiệm), [`FireBalance.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/magic/FireBalance.java) (nhân Tier vi phạm `IMP-006`), [`SkillRegistry.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/registry/SkillRegistry.java) (hardcode 49 skill cũ), [`UpdateLoadoutPayload.java`](file:///d:/rpg-mod/src/main/java/com/arcanaworld/network/UpdateLoadoutPayload.java) (cho phép trộn skill vi phạm Dual-Gate).
- **`REMOVE` (1 file Java + 5 file .bak):** Loại bỏ `FireBalance` sau khi thay thế và dọn dẹp các bản backup rác.

---

## 7. CHECKLIST THỰC THI PHASE 0 ĐÃ ĐIỀU CHỈNH (CHỜ PHÊ DUYỆT ĐỂ BẮT ĐẦU)

Dưới đây là danh mục công việc của **Phase 0** đã được cập nhật chính xác theo toàn bộ 8 chỉ thị của Chủ dự án:

```markdown
### Phase 0 Execution Checklist (Gated — Awaiting Explicit Owner Authorization)
[ ] Giai đoạn 0.1: Lưu trữ an toàn 15 model 3D unmapped sang `assets_archive/legacy_assets/unmapped_3d/` (Theo OWN-DEC-08 đã duyệt).
[ ] Giai đoạn 0.2: Chuẩn bị các bản copy thử nghiệm riêng cho 4 Entity 3D, 2 Pickaxe, và Kiếm Lửa đỏ (Theo OWN-DEC-05..07; TUYỆT ĐỐI KHÔNG SỬA FILE GỐC).
[ ] Giai đoạn 0.3: Trình duyệt danh sách xóa tài liệu chi tiết (OWN-DEC-09; TUYỆT ĐỐI CHƯA XÓA TÀI LIỆU KHI CHƯA CÓ LỆNH).
[ ] Giai đoạn 0.4: Sửa lỗi chính tả đường dẫn Datapack 1.21.1 (`loot_table` số ít, `tags/block` số ít) và chuẩn hóa ảnh icon `raw_*` sang RGBA trong suốt.
[ ] Giai đoạn 0.5: Cấu hình khối Data Generation trong `build.gradle` (`fabricApi { configureDataGeneration() }`) và cập nhật `mod_version=2.2.0`.
[ ] Giai đoạn 0.6: Chạy `./gradlew build` nghiệm thu hoàn thành Phase 0 so với mốc Baseline.
```

> **CAM KẾT TUYỆT ĐỐI:** Không có bất kỳ hành động code, xóa file hay chỉnh sửa asset nào được thực hiện cho đến khi Chủ dự án phát lệnh bắt đầu Phase 0!
