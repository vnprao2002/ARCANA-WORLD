# ARCANA WORLD — BẢNG ĐẶC TẢ GÓI VÀ LỚP GIAI ĐOẠN 1 (`03_PHASE_1_CLASS_AND_PACKAGE_PLAN`)

**Phiên bản tài liệu:** `2.2.0-VALIDATED`  
**Giai đoạn:** Phase 1 — Class Specifications & Package Boundaries  
**Tài liệu tham chiếu SSOT:** `SYSTEM_ARCHITECTURE.md` (Mục 3.1 & 3.2), `01_CODE_REUSE_AND_REPLACEMENT_MATRIX.md`

---

## 1. KHUNG 14 PACKAGE CHUẨN MỰC & QUY TẮC CÁCH LY PHÂN VÙNG

Mọi class trong Phase 1 phải tuân thủ nghiêm ngặt quy tắc ranh giới phân vùng:
- **Nguyên tắc Server/Client tuyệt đối:** Các class nằm trong `com.arcanaworld.*` thuộc sourceSet `main` **TUYỆT ĐỐI KHÔNG ĐƯỢC IMPORT** bất kỳ class nào thuộc `net.minecraft.client.*` hay `com.arcanaworld.client.*`.
- **Nguyên tắc phân định Giai đoạn Thực thi:** Chỉ có các class thuộc nhóm Hạ tầng Nền tảng (Foundation) mới được kích hoạt logic trong Phase 1; các package thuộc gameplay (magic, combat, enchant, entity, spiritbeast, machine, profession, worldgen) chỉ chứa các Interface ranh giới (Boundary Contracts) thuần túy.

```
com.arcanaworld/
├── config/              # [PHASE 1 THỰC THI] Cấu hình máy chủ, profiling, ngưỡng an toàn
├── util/                # [PHASE 1 THỰC THI] Tiện ích hạ tầng: ThrottledLogger
├── component/           # [PHASE 1 THỰC THI] DataComponentType<T> trên ItemStack chuẩn 1.21.1
├── data/                # [PHASE 1 THỰC THI] Nạp JSON, schema validation, data migration
├── network/             # [PHASE 1 THỰC THI] Fabric Networking v1, PacketRateLimiter
├── command/             # [PHASE 1 THỰC THI] Lệnh quản trị: /arcanadebug
├── registry/            # [GỐC - BẢO TỒN] Đăng ký Block, Item, BlockEntity, ScreenHandler
├── mana/                # [PHASE 2 CHUẨN BỊ] Interface kinh tế Mana (IManaReceiver)
├── magic/               # [PHASE 3 CHUẨN BỊ] Interface trường phái ma pháp (ISkillExecutor)
├── combat/              # [PHASE 5 CHUẨN BỊ] Interface pipeline sát thương (IDamagePipelineStep)
├── enchant/             # [PHASE 5 CHUẨN BỊ] Interface phụ gia Magitech
├── entity/              # [PHASE 8 CHUẨN BỊ] Interface thực thể & Boss
├── spiritbeast/         # [PHASE 8 CHUẨN BỊ] Interface khế ước Linh Thú (ISpiritBeast)
├── machine/             # [PHASE 7 CHUẨN BỊ] Interface FSM máy móc (IMagitechNode)
├── profession/          # [PHASE 9 CHUẨN BỊ] Interface 4 nghề đô thị
└── worldgen/            # [PHASE 10 CHUẨN BỊ] Interface sinh quặng và biome
```

---

## 2. PHÂN TÍCH YÊU CẦU CỦA 6 DATA COMPONENT TYPE TRÊN ITEMSTACK

Minecraft 1.21.1 đã loại bỏ NBT tùy biến thô trên `ItemStack` và thay bằng `DataComponentType<T>`. Phân loại mức độ cấp thiết trong Phase 1:

| Tên Data Component | Kiểu Dữ Liệu | Mức Độ Cần Thiết Trong Phase 1 | Căn Cứ Tài Liệu SSOT & Lý Do Kỹ Thuật |
| :--- | :---: | :---: | :--- |
| **`arcana_infusions`** | `List<String>` | **BẮT BUỘC TRONG PHASE 1** | Lưu danh sách ID phụ gia Magitech trên trang bị. Cần thiết ngay trong Phase 1 để `ArcanaDataMigration` kiểm tra và nâng cấp NBT trang bị từ bản lưu cũ sang chuẩn Component 1.21.1. |
| **`forging_heat`** | `Double` | **TÙY CHỌN / CÓ THỂ HOÃN SANG PHASE 5** | Lưu nhiệt độ rèn (0.0..1000.0) của phôi thép. Thuộc gameplay của Hệ thống Rèn Đe Magitech (`File 04`). Nếu chưa có code rèn, component này chỉ ở dạng khai báo chờ. |
| **`weapon_combo_state`** | `Record` | **TÙY CHỌN / CÓ THỂ HOÃN SANG PHASE 5** | Lưu bước combo đòn đánh vũ khí. Chỉ được gọi khi triển khai 28 vũ khí ở Phase 5. |
| **`machine_modules`** | `List<String>` | **TÙY CHỌN / CÓ THỂ HOÃN SANG PHASE 7** | Lưu danh sách mô-đun nâng cấp trong máy móc. Chỉ cần thiết khi triển khai 19 máy móc ở Phase 7. |
| **`spirit_beast_record`** | `Record` | **TÙY CHỌN / CÓ THỂ HOÃN SANG PHASE 8** | Lưu dữ liệu Linh Thú trong Ngọc Khế Ước. Chỉ cần thiết khi triển khai hệ thống Linh Thú ở Phase 8. |
| **`crafted_by_master_apothecary`** | `String` | **TÙY CHỌN / CÓ THỂ HOÃN SANG PHASE 9** | Dấu ấn chế tác đan dược phẩm cấp cao. Chỉ cần thiết khi triển khai nghề Dược Sư ở Phase 9. |

> **Khuyến nghị kiến trúc:**  
> Trong Phase 1, chỉ kích hoạt đăng ký đầy đủ cho **`arcana_infusions`** (để phục vụ kiểm thử Migration NBT). Năm Component còn lại sẽ được định nghĩa cấu trúc `Record` và `Codec` sẵn sàng nhưng việc đăng ký vào game có thể thực hiện theo đúng Phase sở hữu để tránh đăng ký dư thừa tài nguyên khi chưa có gameplay tương ứng.

---

## 3. DANH MỤC CHI TIẾT CÁC CLASS ĐƯỢC TRIỂN KHAI TRONG PHASE 1

### 3.1. Nhóm Cấu Hình & Giám Sát (`com.arcanaworld.config` & `command`)
- **`ArcanaServerConfig.java`**: Đọc/ghi JSON từ `config/arcanaworld/server.json`. Lưu trữ các cờ chờ duyệt (`TBD-02-01`..`04`) dưới dạng tham số cấu hình, tuyệt đối không hardcode gameplay values.
- **`DebugAndProfilingConfig.java`**: Đo đạc nanoTime của 6 hệ thống con với **ngưỡng tham chiếu profiling đề xuất `3.50 ms/tick`** (không phải ràng buộc gameplay cứng nhắc).
- **`ArcanaDebugCommand.java`**: Đăng ký lệnh `/arcanadebug profile` (chỉ cấp quyền cho OP level 2).

### 3.2. Nhóm Tiện Ích Ghi Log Kiểm Soát Tần Suất (`com.arcanaworld.util`)
- **`ThrottledLogger.java`**: Giới hạn tần suất 1 log / 60s cho mỗi mã lỗi định danh tĩnh `ARC-ERR-*` (Ví dụ: `ARC-ERR-DATA-001`, `ARC-ERR-NET-002`), triệt tiêu nguy cơ spam console làm nghẽn máy chủ.

### 3.3. Nhóm Nạp Dữ Liệu & Di Chuyển Bản Lưu (`com.arcanaworld.data`)
- **`ArcanaDataLoaders.java`**: Triển khai `IdentifiableResourceReloadListener` nạp các tệp JSON từ `data/arcanaworld/` khi server khởi động hoặc `/reload`.
- **`ArcanaDataMigration.java`**: Nhận diện bản lưu NBT thiếu `schema_version` (hoặc `< 220`) và nâng cấp an toàn lên `SCHEMA_VERSION = 2` dựa trên bảng ánh xạ `LEGACY_ID_ALIASES`.

### 3.4. Nhóm Bảo Vệ Kênh Mạng (`com.arcanaworld.network`)
- **`PacketRateLimiter.java`**: Kiểm soát tần suất nhận gói tin C2S (tối đa 20 gói/giây cho `CastSkillPayload`, 5 gói/giây cho `CultivationActionPayload`). Không làm thay đổi bất kỳ độ trễ hay hành vi nào của người chơi bình thường.
