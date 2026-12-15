# Arcana World — Tổng quan kiến trúc và mục lục

**Trạng thái:** Bản nền thiết kế, chưa phải đặc tả đã triển khai  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1, Fabric, Java 21  
**Namespace đề xuất:** `arcanaworld`  
**Ngôn ngữ tài liệu:** Tiếng Việt; ID và tên API dùng tiếng Anh  

## Mục lục

1. [Executive Summary](#1-executive-summary)
2. [Game Design Document](01-game-design-document.md)
3. [Lore and World Bible](#3-lore-and-world-bible)
   - [Modern Magic Lore và Art Direction](03-modern-magic-lore-and-art-direction.md)
4. [Magic System Bible](#4-magic-system-bible)
5. [Skill Catalog](#5-skill-catalog)
   - [Skill Loadout và Vật phẩm Ma pháp](02-skill-loadout-and-magic-items.md)
6. [Character Progression Document](#6-character-progression-document)
7. [Item Catalog](#7-item-catalog)
8. [Equipment Catalog](#8-equipment-catalog)
9. [Crafting and Loot Document](#9-crafting-and-loot-document)
10. [Creature and Boss Catalog](#10-creature-and-boss-catalog)
11. [Contract Creature Document](#11-contract-creature-document)
12. [2D Asset Bible](#12-2d-asset-bible)
13. [3D Asset Bible](#13-3d-asset-bible)
14. [Animation Bible](#14-animation-bible)
15. [VFX Bible](#15-vfx-bible)
16. [UI/UX Specification](#16-uiux-specification)
17. [Audio Asset Bible](#17-audio-asset-bible)
18. [Technical Architecture](#18-technical-architecture)
19. [Data Schema](#19-data-schema)
20. [Asset Manifest](#20-asset-manifest)
21. [Test Plan](#21-test-plan)
22. [Development Roadmap](#22-development-roadmap)
23. [Risk Register](#23-risk-register)

## 1. Executive Summary

Arcana World là mod Minecraft Modern Supernatural RPG về thức tỉnh phép thuật, khám phá thành phố và các khu vực dị thường, săn sinh vật, chế tạo trang bị và lập khế ước với linh thú. Ma pháp tồn tại công khai, được nghiên cứu và ứng dụng cùng công nghệ hiện đại; hành động pha kinh dị đến từ sự cố, nghiên cứu nguy hiểm, tổ chức và hiện tượng vượt dự đoán. Vẫn giữ nhân vật người chơi dạng Minecraft mặc định và silhouette dễ đọc.

Thiết kế nhắm đến chơi đơn và multiplayer. Máy chủ là nguồn dữ liệu chuẩn cho sát thương, mana, cooldown, trạng thái, loot và tiến trình. Máy khách gửi ý định sử dụng kỹ năng, hiển thị UI và dựng hiệu ứng dựa trên kết quả hợp lệ từ server. Nội dung được phát triển theo lát cắt có thể chơi được: nền tảng kỹ thuật, tiến trình người chơi, một hệ phép thuật hoàn chỉnh, rồi mở rộng sang các hệ, sinh vật và thế giới.

### Mục tiêu thiết kế

- Tạo lựa chọn chiến thuật thực sự giữa 20 hệ có thể roll, cùng các hệ đặc biệt mở khóa bằng nội dung.
- Mỗi kỹ năng có vai trò, chi phí, giới hạn và cách thể hiện riêng; không chỉ khác màu hoặc sát thương.
- Cho phép bổ sung nội dung qua ID ổn định và dữ liệu tách khỏi thuật toán.
- Giữ tải server, mạng và hiệu ứng hình ảnh trong ngân sách có thể cấu hình.
- Phân biệt rõ đề xuất thiết kế, thông số cần playtest và tính năng đã triển khai.

### Phạm vi bản nền

Tài liệu này chốt cách tổ chức hồ sơ và các quy tắc chung. Nó chưa chốt toàn bộ kỹ năng, công thức, loot table, API cụ thể hoặc asset. Các con số gameplay tương lai là **giá trị khởi đầu đề xuất** cho đến khi có kết quả playtest.

## 2. Game Design Document

GDD sẽ định nghĩa vai trò người chơi, nguồn ma thuật, awakening, core loop, meta progression, combat, exploration, crafting, săn quái và khế ước. Mọi vòng lặp phải nêu đầu vào, hành động, đầu ra và phần thưởng. Mục tiêu ngắn, trung và dài hạn sẽ gắn với tiến trình khu vực và tầng phép thuật.

## 3. Lore and World Bible

World Bible sẽ chứa lịch sử xã hội ma pháp công khai, giả thuyết về nguồn năng lượng, công nghệ kết hợp ma pháp, tổ chức, thành phố trung tâm, khu công nghiệp, cơ sở nghiên cứu và các khu vực dị thường. [Modern Magic Lore và Art Direction](03-modern-magic-lore-and-art-direction.md) là nền tảng hiện tại cho bối cảnh và hình ảnh. Mỗi khu vực có palette, địa hình/kiến trúc, cấu trúc, nguyên liệu, sinh vật, boss, điều kiện mở và danh sách asset. Thành phần vanilla, block mới, entity và renderer riêng sẽ được phân biệt. Nguồn gốc cuối cùng của ma pháp và nội dung NPC/quái/nhiệm vụ cụ thể được giữ mở cho giai đoạn sau.

## 4. Magic System Bible

Magic Bible sẽ mô tả 20 hệ có thể roll theo bậc hiếm (phổ thông, không phổ thông, hiếm, cực hiếm, siêu hiếm) và các hệ đặc biệt mở khóa bằng nội dung. Các nhóm chủ đề ban đầu vẫn dùng để tổ chức nội dung, nhưng không được hiểu là hệ hiếm mặc định mạnh hơn. Mỗi hồ sơ dùng cùng một mẫu 32 trường từ chủ đề, vai trò, ưu nhược, tương tác và mở khóa tới thông số, asset, âm thanh và rủi ro kỹ thuật. Sáu tầng tiến triển cùng các kết hợp hệ được đặc tả ở đây hoặc liên kết tới tài liệu progression.

## 5. Skill Catalog

Skill Catalog mục tiêu có tối thiểu 8 kỹ năng cho mỗi hệ (160 tổng cộng), với hồ sơ gameplay, tiến triển, asset, mạng và kiểm thử. Tài liệu sẽ chia thành các phần đánh số; không rút gọn những kỹ năng chưa viết thành danh sách tên. Mẫu hỏa thuật sẽ được hoàn thiện trước để thử cấu trúc. Catalog Hỏa hiện có [ArcanaWorld Fire Skills v1.1](ArcanaWorld_Fire_Skills_v2_Animation_VFX.md); phần core đã chốt điều kiện mở khóa, server validation, target cap, Nhiệt/Bỏng và asset VFX, còn animation nhân vật được tạm hoãn.

## 6. Character Progression Document

Định nghĩa thuộc tính, mana, tài nguyên, sáu tầng Khai Mạch → Pháp Tắc, điều kiện thăng tầng, loadout, hồi sinh, đổi dimension và bảo toàn dữ liệu. Bao gồm quy tắc chênh lệch cấp trong multiplayer. Chi tiết Mana, khoảng `maxMana` theo cảnh giới và giới hạn tăng trưởng nằm trong [Đặc tả Mana và Tu luyện](04-mana-and-cultivation-spec.md).

## 7. Item Catalog

Danh mục vật phẩm tiêu hao, nguyên liệu, cổ vật, vật phẩm học thuật và công cụ. Mỗi item có ID, công dụng gameplay, nguồn nhận, cách dùng, stack, tooltip, asset và liên kết recipe/loot.

## 8. Equipment Catalog

Danh mục vũ khí, giáp, phụ kiện và đồ chuyên hệ. Mỗi món nêu slot, thuộc tính, điều kiện, độ bền hoặc quy tắc thay thế, nguồn chế tạo và đóng góp vào build. Không thêm vật phẩm chỉ để lấp danh sách.

## 9. Crafting and Loot Document

Chuỗi progression, trạm chế tạo, recipe, loot thường/hiếm/đặc biệt, tỉ lệ khởi đầu, giới hạn và chia loot multiplayer. Kinh tế sẽ tránh yêu cầu farm lặp lại quá mức và có nhiều nguồn thu thập hợp lý.

## 10. Creature and Boss Catalog

Định nghĩa sáu bậc sinh vật, hành vi khác nhau theo bậc, loot và cách khắc chế. Ít nhất sáu boss có telegraph, phase, điều kiện kích hoạt, loot, yêu cầu multiplayer và ngân sách hiệu năng.

## 11. Contract Creature Document

Đặc tả gặp, ký khế ước, giới hạn sở hữu, triệu hồi/thu hồi, lệnh, AI, chỉ số, kỹ năng, tiến hóa, hồi phục và đồng bộ server. Mặc định linh thú chỉ chủ động tấn công khi được lệnh hoặc theo quy tắc bảo vệ đã định nghĩa.

## 12. 2D Asset Bible

Icon kỹ năng/vật phẩm, texture, biểu tượng nhóm phép, UI, atlas, kích thước, bảng màu, độ tương phản, cách đặt tên và tiêu chí xuất file.

## 13. 3D Asset Bible

Quy tắc silhouette, tỉ lệ voxel, polygon/texture budget, UV, rig, vật liệu và nguồn/xuất cho vũ khí, giáp, block, projectile và sinh vật. Không tạo model người chơi riêng.

## 14. Animation Bible

Ngôn ngữ chuyển động theo hệ, danh mục animation, sự kiện đồng bộ, thời gian, blend, cancel window và quy tắc fallback khi asset chưa có.

## 15. VFX Bible

Nguyên tắc đọc mục tiêu, màu và hình dạng theo hệ, timeline cho kỹ năng quan trọng, thông số particle và ngưỡng giảm hiệu ứng. Server chỉ phát sự kiện cần thiết; client dựng chi tiết hình ảnh.

## 16. UI/UX Specification

HUD và màn hình theo phong cách Minecraft RPG: mana, tiến trình, loadout kỹ năng, codex, hợp đồng và lệnh linh thú. Định nghĩa trạng thái, điều khiển, khả năng đọc, hỗ trợ màn hình và hành vi khi mạng trễ; tránh mô hình dashboard/web.

## 17. Audio Asset Bible

Quy tắc âm sắc, lớp âm thanh thi triển/bay/trúng/kết thúc, cue cảnh báo boss, không gian âm thanh, ưu tiên trộn và giới hạn lặp đồng thời.

## 18. Technical Architecture

### Nguyên tắc runtime

1. Server xác thực yêu cầu kỹ năng, cooldown, tài nguyên, tầm, mục tiêu và trạng thái.
2. Server áp dụng sát thương, hiệu ứng, loot, tiến triển và lưu dữ liệu.
3. Client chịu trách nhiệm input, HUD, animation và dựng VFX/SFX từ sự kiện được xác nhận.
4. Dữ liệu lưu theo UUID người chơi, có mặc định an toàn, migration/versioning và quy tắc khi chết/thoát/đổi dimension.
5. Mạng truyền ý định và sự kiện compact; không truyền trạng thái đầy đủ mỗi tick nếu không cần.
6. Mọi projectile, summon, particle và AI có giới hạn, timeout và xử lý chunk unload.

### Ranh giới module đề xuất

```text
arcanaworld/
  ArcanaWorldMod                 # common entrypoint, khởi tạo module
  registry/                      # đăng ký item, block, effect, entity, recipe
  content/                       # định nghĩa nội dung tĩnh
  magic/                         # school, skill definition, cast validation
  combat/                        # damage, targeting, status, combat events
  progression/                   # awakening, tiers, attributes, unlocks
  playerdata/                    # persistent state, serialization, migration
  item/ equipment/ crafting/     # luật và hành vi nhóm nội dung
  creature/ contract/            # AI, boss, companion, commands
  world/                         # structures, world hooks, encounter rules
  network/                       # payload type, codec, server handlers
  config/                        # server/client config và giới hạn
  client/
    ArcanaWorldClient            # client initializer
    input/ hud/ screen/           # input và UI
    render/ animation/            # renderer/model/animation
    fx/ audio/                    # client-side effect dispatch
  data/                           # codecs, schema, validation
```

Đây là ranh giới logic, không phải cam kết rằng mỗi thư mục phải có package ngay trong M0. Client-only class không được bị load từ common/server entrypoint. Công thức sát thương không thuộc UI hoặc renderer.

### Luồng cast điển hình

`Input client → cast request (skill ID + aim/target hint + nonce) → server validation → server gameplay effect → compact result/event → client feedback/VFX`.

Client aim/target là gợi ý không đáng tin; server kiểm tra lại raycast, khoảng cách, dimension, line of sight theo thiết kế skill, cooldown, mana và giới hạn tần suất. Quy tắc chính xác của payload sẽ được xác minh trên API 1.21.1 khi đến giai đoạn implementation.

## 19. Data Schema

### Quy ước ID

- Mod namespace: `arcanaworld`.
- Dạng chuẩn: `namespace:path`, chữ thường ASCII, từ cách nhau bằng `_`.
- Ví dụ: `arcanaworld:fire_bolt`, `arcanaworld:fire`, `arcanaworld:ash_wyrm`.
- ID định danh là bất biến sau khi phát hành; tên hiển thị bản địa hóa độc lập.
- Client không được gửi số damage hoặc kết quả loot trong payload.
- Dữ liệu save có schema version để migration.

### Các schema logic tối thiểu

| Schema | Trường cốt lõi | Trách nhiệm |
|---|---|---|
| SkillDefinition | id, school, category, tier, costs, cooldown, targeting, behavior key, assets | Tham số nội dung và khóa tới handler gameplay |
| SchoolDefinition | id, group, palette, unlock rule, progression links, combat tags | Nhận dạng nhánh phép và dữ liệu tiến trình |
| CreatureDefinition | id, rank, attributes, behavior, spawn rules, drops, assets | Khởi tạo encounter và loot |
| ContractDefinition | id, creature id, capacity cost, commands, growth, persistence policy | Quy tắc sở hữu và điều khiển linh thú |
| PlayerArcanaData | schema version, awakening, tier, mana state (`currentMana`, `maxMana`, thiên phú, bộ tích lũy hồi thụ động), unlocks, loadout, cooldowns | Dữ liệu cá nhân có thể serialize/migrate; trạng thái hồi dùng thời gian server và phải migrate an toàn |
| AssetManifestEntry | asset id, source/export, dimensions, format, state, priority, dependencies | Theo dõi sản xuất và tích hợp asset |

Các schema này là mô hình khái niệm, chưa chọn lớp Codec/JSON hoặc điểm tích hợp cụ thể. Lựa chọn đó cần kiểm tra cách đăng ký tài nguyên và API chính xác của 1.21.1.

## 20. Asset Manifest

Manifest chuẩn sẽ là `development_assets/manifest.csv` hoặc định dạng có kiểm tra schema. Trường bắt buộc: Asset ID, tên, loại, hệ, nội dung liên quan, file nguồn/xuất, kích thước, định dạng, animation, texture, trạng thái thiết kế/model/texture/tích hợp/kiểm thử, ưu tiên, phụ thuộc và ghi chú. Mỗi Asset ID duy nhất; trạng thái ban đầu là `planned`.

## 21. Test Plan

Test Plan sẽ bao gồm progression, cast, mana/cooldown, damage/status, trang bị, crafting/loot, save/load, death/respawn, dimension, companion, boss, multiplayer, mismatch phiên bản, chunk unload, packet abuse và VFX đông người. Mỗi case có ID, mục tiêu, điều kiện, bước, kết quả mong đợi/thực tế và pass/fail. Đây là đặc tả test tương lai; chưa chạy kiểm thử vì chưa có code.

## 22. Development Roadmap

| Mốc | Phạm vi | Cổng hoàn thành |
|---|---|---|
| M0 | Project Fabric, item thử, client/server, build | Môi trường 1.21.1 chạy được và build lặp lại |
| M1 | Lưu dữ liệu, mana, awakening, HUD, một hệ, 4 skill | Tiến trình server-authoritative được lưu/load |
| M2 | Projectile, damage, cooldown, status, weapon | Combat có kiểm chứng và giới hạn |
| M3 | Item, armor, resource, station, recipe | Chuỗi crafting nhỏ hoạt động |
| M4 | Creature, AI, loot, mini-boss | Encounter đọc được và có phần thưởng |
| M5 | Contract creature, commands, persistence | Companion theo lệnh qua reconnect |
| M6 | Mở rộng school, skill tree, reactions | Nội dung thêm không sửa nền kiến trúc |
| M7 | Khu vực, dungeon, boss, relic, quest | Một vòng khám phá hoàn chỉnh |
| M8 | Tối ưu, multiplayer QA, release | Đạt DoD, gói và tài liệu cài đặt |

Các cổng chi tiết, rủi ro và asset phụ thuộc sẽ nằm trong roadmap riêng. Không bắt đầu bằng việc triển khai đồng loạt 20 hệ.

## 23. Risk Register

| Rủi ro | Tác động | Hướng giảm thiểu | Trạng thái |
|---|---|---|---|
| API 1.21.1 khác ví dụ phiên bản mới | Build/API lỗi, làm lại tích hợp | Chốt dependency và kiểm tra Javadocs/source cho đúng phiên bản trước code | Mở |
| Scope 160+ skill/asset quá lớn | Nội dung không đồng nhất, không hoàn thành | Vertical slice Hỏa trước; dữ liệu/handler/asset theo template | Mở |
| Client gửi dữ liệu không tin cậy | Cheat hoặc sai trạng thái multiplayer | Server validate mọi cast; payload chỉ mang ý định | Kiểm soát thiết kế |
| Entity/particle/summon quá tải | TPS/FPS giảm | Ngân sách, cap, timeout, distance culling, client-side FX | Mở |
| Save thay đổi qua các bản | Mất tiến trình | Schema version, defaults, migration và backup test | Mở |
| Nhiều trường hợp damage và kháng hệ | Cân bằng khó, feedback không rõ | Damage tags rõ ràng, công thức công khai, playtest từng lát cắt | Mở |
| Worldgen và boss khó kiểm thử multiplayer | Blocked progression hoặc exploit | Encounter có thể tái tạo, quyền loot rõ, test dedicated server | Mở |

## Quyết định nền đã chốt

- Namespace đề xuất là `arcanaworld`; mọi nội dung định danh bằng ID ổn định `namespace:path`.
- Server là nguồn chuẩn cho gameplay và persistence; client chỉ gửi yêu cầu và trình bày phản hồi.
- Tách common/client theo ranh giới load an toàn; nội dung và thuật toán không nằm trong UI.
- Phát triển theo vertical slice; làm bộ mẫu Hỏa trước khi mở rộng danh mục.
- Số liệu chưa playtest phải được đánh dấu là giá trị khởi đầu.

## Giả định

- Mod không yêu cầu mod gameplay phụ thuộc; Fabric API được phép theo yêu cầu dự án.
- Một số tiện ích thư viện có thể được xem xét sau khi xác định nhu cầu cụ thể.
- Tài liệu được viết bằng tiếng Việt, còn ID, code và schema key dùng tiếng Anh.
- Chưa có code, build, asset hoặc tính năng nào được xem là đã tồn tại trong repo.

## Vấn đề chưa quyết định

- Tên phát hành, logo, palette cuối và quyền sở hữu lore.
- Kiểu dữ liệu runtime cuối cùng cho skill/creature: JSON, codec hay code registration kết hợp.
- Tên Fabric Loader/API/Loom/mappings và phiên bản Gradle chính xác cho lần build đầu.
- Công thức damage/attribute cuối cùng, luật PvP và chính sách loot co-op.
- Dimension riêng hay dùng cấu trúc/biome trong thế giới hiện có.

## Kiểm tra tương thích kỹ thuật

Fabric ghi Java 21 trở lên cho Minecraft từ 1.20.5; vì vậy Java 21 phù hợp với mục tiêu 1.21.1. Fabric cũng hướng dẫn lấy phiên bản Minecraft, mappings, Loader và Loom theo target thay vì sao chép cấu hình bất kỳ. Tại bước M0 phải khóa chính xác dependency tương thích 1.21.1, compile, chạy client và dedicated server, rồi kiểm tra networking/render/item model theo đúng phiên bản. Chưa đưa ra kết luận API cụ thể nào từ phiên bản khác.

Nguồn chính thức đã tham khảo:

- [Fabric Wiki — Setting up a development environment](https://wiki.fabricmc.net/tutorial%3Asetup)
- [Fabric Docs — Loom](https://docs.fabricmc.net/develop/loom/)

## Phần tiếp theo

1. [GDD](01-game-design-document.md) đã được tạo: core loop, combat loop, vai trò người chơi và progression.
2. Lore/World Bible: lịch sử, tổ chức và sáu khu vực.
3. Magic System Bible: quy tắc chung, 20 hồ sơ hệ có thể roll, hồ sơ hệ đặc biệt và sáu tầng.
4. Sau khi thống nhất schema và quy tắc chung, bắt đầu skill catalog bằng bộ Hỏa mẫu.
