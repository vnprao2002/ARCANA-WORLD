# ARCANA WORLD — KẾ HOẠCH REMAKE R0–R9 (BẢN ĐIỀU CHỈNH SAU KHI ĐỌC SPEC + VFX)

Trạng thái: DỰ THẢO ĐỂ DUYỆT. Dựa trên đọc tài liệu, chưa kiểm tra mã nguồn thực tế.

## 0. Quyết định đã nhận (mặc định theo khuyến nghị)

| # | Quyết định | Giá trị | Ghi chú |
|---|---|---|---|
| D1 | Thêm `castId` vào packet VFX/cast | CÓ | World mới nên không cần tương thích packet cũ |
| D2 | Mở rộng `target_type` | CÓ: PROJECTILE, RAY, DASH, SWAP, WALL, CONE, ZONE, SELF_BUFF | Đồng bộ lại File 03 và 68 JSON |
| D3 | 17 Ultimate | Theo spec File 03 (cast archetype khác nhau) | CẦN XÁC NHẬN: nếu muốn giữ SKYFALL thống nhất thì đây là thay đổi thiết kế, phải ghi vào Decision Log |
| D4 | Save cũ | Không hỗ trợ; world mới, giữ dữ liệu cũ làm fixture | |
| D5 | Bản chơi thử đầu | Vòng survival + combat hoàn chỉnh với 1 hệ, 1 vũ khí, 1 loại địch | |
| D6 | Thang bằng chứng | Một thang duy nhất (mục 2) | Thay cho 3 bộ từ vựng đang song song |

## 1. Nguyên tắc

1. Một entrypoint cho mỗi hành vi, một writer cho mỗi state, một definition cho mỗi ID.
2. Không fallback âm thầm sang engine cũ.
3. Bằng chứng áp dụng cho cả tài liệu, không chỉ code.
4. Gameplay trước, VFX bám sự kiện thật sau.
5. Không xóa theo tên thư mục; mỗi đợt xóa có manifest.

## 2. Thang bằng chứng thống nhất

`DEFINED` → `REGISTERED` → `IMPLEMENTED` → `UNIT_TESTED` (= STATIC/BUILD của spec) → `RUNTIME_TESTED` → `MULTIPLAYER_TESTED` → `PERF_TESTED` → `ACCEPTED`.

Ánh xạ: DOC_VALIDATED = DEFINED; STATIC/BUILD_VALIDATED = UNIT_TESTED; RUNTIME_PARTIAL của VFX = chưa đạt RUNTIME_TESTED. Không ghi PASS nếu chưa có bằng chứng ở đúng tầng.

## 3. Ánh xạ R0–R9 với 8 Phase của spec

| Giai đoạn | Phase spec | Nội dung chính |
|---|---|---|
| R0 | 1 | Baseline, manifest, version control |
| R1 | 1 | Hợp đồng + đối soát mâu thuẫn |
| R2 | 2 | Runtime sạch, persistence, Passive Framework (khung), ngân sách tick |
| R3 | 2–3 | Vòng chơi đầu: Mana, cooldown, unlock, 1 hệ |
| R4 | 3 | 5 kỹ năng đại diện: gameplay + event stream cùng lúc |
| R5 | — | Presentation + đo hiệu năng |
| R6 | 3–5 | Mở rộng magic + equipment theo đợt 2–3 hệ (khoảng 6–8 đợt) |
| R7 | 4–6 | Survival, crafting, Magitech, nghề |
| R8 | 6–7 | World, boss, arena, Linh Thú |
| R9 | 8 | Gỡ legacy, nghiệm thu, release gate |

## 4. Các giai đoạn

### R0 — Đóng băng baseline
- Khởi tạo git (hiện không có `.git`), tag baseline, snapshot source/assets/spec/evidence.
- Phân loại mọi subsystem theo Giữ / Trích xuất / Viết lại / Migration-only / Lưu trữ / Loại bỏ.
- Lập đồ thị entrypoint → service → state → persistence → event; quét tham chiếu động (JSON, mixin, reflection).
- Kiểm kê asset kèm nguồn gốc và giấy phép.
- Triage 3 cảnh báo runtime: thiếu data-fixer entity, thiếu texture model máy, shader `Sampler2`.
- Rollback: tag baseline, nhánh `remake/*` riêng.
- Qua: không còn mục "giữ vì chưa biết dùng ở đâu".

### R1 — Hợp đồng + đối soát
- Chạy danh sách đối soát ở mục 6, chốt giá trị đúng cho từng mục, sửa SSOT trước.
- Hợp đồng cast: `castId` (server sinh), `seq`, pha `START / RELEASE / IMPACT / CANCEL`, `skillId`, `worldSessionId`; schema hình dạng theo từng `target_type` (đường lướt, kích thước tường, danh sách tia…).
- Một registry hệ, taxonomy passive đúng (Water/Ice = Type C), cấu trúc `target_type` mới.
- Chốt chính sách thời gian, đơn vị sát thương, cooldown, ngắt chiêu.
- Danh sách nội dung bắt buộc cho bản chơi thử đầu.
- Cập nhật `SYSTEM_ARCHITECTURE` cùng lúc để plan và spec không tách rời.
- Qua: mỗi dữ liệu quan trọng có một nguồn; mỗi module có một owner; danh sách đối soát = 0 mục mở.

### R2 — Nền runtime sạch
- Bootstrap, đăng ký, nạp và validate definition (reload lỗi thì giữ snapshot cũ).
- Player state và persistence, lifecycle join/disconnect/death/dimension/stop.
- Cast service phát sự kiện đúng hợp đồng R1 ngay từ đầu.
- Passive Framework (khung vòng đời 5 bước, event-driven) với 1 passive mẫu mỗi loại.
- Ngân sách `≤ 3.50 ms/tick` được đo từ đây, không chờ R5.
- Dedicated-server smoke test; hai client kết nối.
- Qua: save/reload đúng, không khởi tạo engine legacy.

### R3 — Vòng chơi đầu
- Onboarding/NPC, mana, cooldown, unlock, 1 hệ đủ chơi, 1 vũ khí, 1 loại địch, 1 phần thưởng, HUD tối thiểu.
- Chơi được bằng luồng bình thường, không cần debug command.
- Qua: vòng vào thế giới → chiến đấu → thưởng → lưu → chơi tiếp.

### R4 — Năm kỹ năng đại diện (gameplay + event stream)
Giữ năm kỹ năng đang dùng: Fire Spark Slash, Water Jet Needle, Earth Bulwark Wall, Wind Slipstream Dash, Fire Meteor Cataclysm.
- Mỗi kỹ năng có: hợp đồng targeting + đơn vị sát thương, timeline cast/cancel, quy tắc va chạm, giao dịch mana/cooldown, event stream đầy đủ, test hành vi.
- **Harness cast xác thực**: dựng trạng thái người chơi qua GameTest/fixture rồi gọi qua cast service thật. Khác payload giả của VisualQA và khác lệnh debug bỏ qua cơ chế; giải bài toán Ultimate cần Core Realm 3 và Elemental bậc 4.
- Hệ quả cần có: cast bị hủy không gây damage; hai cast liên tiếp không bị gộp (nhờ `castId`).
- Qua: năm cơ chế khác nhau chạy đúng, quan sát được từ client thứ hai.

### R5 — Presentation + đo hiệu năng
- Nối 5 renderer đã tinh chỉnh vào event stream thật; payload mang hình dạng thật.
- Xóa heuristic chống trùng theo skill/phase/vị trí khi đã có `castId`.
- Đo bằng chuỗi khung hình, hai client, ở cấu hình không bị throttle sẵn (FPS ghi nhận hiện mâu thuẫn: 36/49/49/49/48 so với 19/4/4/4/13).
- Đo riêng ba kênh: hạt client, hạt server, mesh/draw call. Ngân sách đổi thành ngân sách chi phí đa kênh.
- Giữ cap khóa 150/400 và quy tắc một lần giảm 50%; không thêm tính năng cho reservation trước khi có số đo.
- Qua: hình ảnh đọc được trong combat; đạt gate motion, alignment, lifecycle, performance.

### R6 — Mở rộng magic + equipment (đợt 2–3 hệ)
- Mỗi đợt: kỹ năng + nội tại đúng loại + tương tác nguyên tố + vũ khí liên quan + **VFX passive và VFX vũ khí từ đầu** + regression multiplayer.
- Không đánh dấu hoàn thành nếu thiếu sự kiện hay phải mượn fallback chung.

### R7 — Survival, crafting, Magitech, nghề
Thứ tự: nguồn quặng → recipe/tiến trình → 1 máy sản xuất hoạt động đầy đủ → save/unload/reload chống nhân đôi → mạng energy/pylon → mô-đun → rèn/phụ gia → nghề và kinh tế.

### R8 — World, boss, arena, Linh Thú
Worldgen có seed test, boss có state machine và telegraph đồng bộ, arena có session ledger + recovery, Linh Thú có owner và vòng đời summon/store/death/dimension. Sau đó mới mở rộng đủ nội dung.

### R9 — Gỡ legacy + nghiệm thu
- Gỡ mọi đường thực thi cũ đã hết consumer.
- Kiểm tra gói phát hành không chứa: VisualQA, payload giả, artifact debug, archive/staging.
- Release gate theo spec (10 điều kiện), chạy dedicated multiplayer + soak + performance.
- Đồng bộ tài liệu với trạng thái thực tế.

## 5. Ma trận giữ/bỏ — thay đổi từ việc đọc VFX

| Thành phần | Quyết định |
|---|---|
| `VfxLifecycleManager` | GIỮ làm chủ vòng đời duy nhất; đổi đầu vào thành event có `castId/seq/phase`, thêm CANCEL |
| `VfxParticleBudget` / policy | TRÍCH XUẤT, tạm đóng băng; nâng thành ngân sách đa kênh sau khi đo |
| 5 renderer đã tinh chỉnh | GIỮ, nối lại sau R4 |
| 63 renderer còn lại | Kho ứng viên, đánh giá riêng từng cái khi tới đợt R6 |
| `FireClientVfxRenderer` (4.146 dòng), Water, Universal | GIỮ nguyên, lưu trữ khi hết consumer (R9) |
| `VisualQaRunner` | GIỮ ở dev source set, tách khỏi release, không dùng làm bằng chứng gameplay |
| JSON 68 kỹ năng | VIẾT LẠI taxonomy `target_type`/cast archetype, rồi mới kiểm định |
| `VfxCanonicalCoverageIntegrationTest` | GIỮ nhưng bổ sung kiểm tra hành vi, không chỉ khớp ID |

## 6. Danh sách đối soát R1

### 6.1 Mâu thuẫn giữa tài liệu
| # | Mục | Giá trị đang lệch |
|---|---|---|
| 1 | Số thứ tự vũ khí/công cụ | File 00/11: vũ khí 109–127, công cụ 128–136; File 05: 109 là công cụ, vũ khí rải ở 090, 093, 102, 123–138 |
| 2 | `phoenix_rebirth_feather_charm` | 141 (File 02), 093 (Architecture), 175 (File 05); 141 trong File 05 là `chaos_helmet` |
| 3 | `astral_taming_tether` | 073 (File 08) vs 078 (File 05) |
| 4 | `beast_whistle_caller` | 075 (File 08) vs 086 (File 05) |
| 5 | Tiến hóa Linh Thú | File 05 Item 077: +50% HP/+35% Dmg; File 08/11: +20%/+15% |
| 6 | Bùa Phượng Hoàng | hồi 25% HP (Architecture) vs 30% (File 05) |
| 7 | Bán kính `healing_totem_collar` | 5 m (File 08) vs 6 m (File 05) |
| 8 | Bảo hiểm sinh mệnh | 200 ₳ (File 02) vs 500 ₳ (File 05, 06) |
| 9 | Mở khóa Song Thú | Lv 71+ (File 00, 08) vs Lv 100 (File 09) |
| 10 | Phím Radial Wheel | File 02: R/Alt; Decision Log: Hold G |
| 11 | Chết trong Arena co-op | File 02: không quay lại; File 07: hồi sinh 1 lần bởi đồng đội |
| 12 | Bảng seed sweep File 10 | Ghi "PASS" nhưng không có bằng chứng đã chạy; cần đo thực |

### 6.2 Lệch giữa spec, dữ liệu và code
| # | Mục | Ghi chú |
|---|---|---|
| 13 | Hai registry hệ ma pháp | `skill/MagicSchoolRegistry` vs `magic/MagicSchoolRegistry`; Water/Ice bị gán Type D, spec: Type C |
| 14 | `target_type` của 68 JSON | 36 SPHERE_AOE, 21 GROUND_TARGET, 4 LINE_BOX, 3 CYLINDER, 3 SELF, 1 CONE; thiếu loại projectile/ray/dash/swap |
| 15 | 17 Ultimate | Cả 17 là SKYFALL + GROUND_TARGET; File 03 chỉ cho 5 cái là Skyfall |
| 16 | `fire_spark_slash` | JSON: SELF; spec: ORIENTED_BOX |
| 17 | Payload VFX | Spec ghi 5 trường; thực tế có thêm phase/entity/instance |
| 18 | `instanceId` | UUID projectile / UUID người chơi / 0; không phải cast ID |
| 19 | FPS ghi nhận | 36/49/49/49/48 vs 19/4/4/4/13 trong các file khác nhau |
| 20 | Engine thực thi | Dash teleport (comment nói gây damage trên đường); `earth_bulwark_wall` và `water_jet_needle` không có nhánh riêng |

## 7. Rủi ro và rollback

| Rủi ro | Giảm thiểu |
|---|---|
| Đổi `target_type` kéo theo sửa hàng loạt 68 JSON | Làm trong R1, có validator trước khi đụng code |
| Gộp R4+R5 làm dài giai đoạn | Chia thành 5 phiên, mỗi kỹ năng một phiên, mỗi phiên có gate riêng |
| Harness cast xác thực tốn công | Làm tối thiểu ở R2/R3, mở rộng theo từng kỹ năng |
| Spec còn mâu thuẫn trong lúc code | Dừng và báo, không tự chọn (đúng quy tắc spec) |
| Mất bằng chứng/asset khi dọn | Manifest trước khi xóa, tag git, không xóa asset nguồn duy nhất |

## 8. Việc cần bạn xác nhận
1. D3: 17 Ultimate theo spec hay giữ SKYFALL thống nhất.
2. Phím Manual Stance (TBD-02-04): `V` hay `X`.
3. Các giá trị đúng cho 12 mục ở 6.1 (tôi có thể đề xuất giá trị cho từng mục, ưu tiên File 08/11 và Decision Log).
