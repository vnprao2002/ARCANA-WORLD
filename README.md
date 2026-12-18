# Arcana World

## Remake R2 foundation

R0/R1 đã có baseline và hợp đồng; nhánh `remake/r2-foundation` bổ sung runtime foundation tách biệt. Xem [báo cáo R2](docs/remake/R2_IMPLEMENTATION_REPORT.md) và [hợp đồng R1B](docs/remake/TECHNICAL_CONTRACT.md).

```text
gradlew.bat build
gradlew.bat runClient -Parcanaworld_runtime=remake
gradlew.bat runServer -Parcanaworld_runtime=remake
gradlew.bat runRuntimeGameTest -Parcanaworld_gametest=true --no-daemon
```

Profile mặc định `legacy` giữ runtime cũ. Profile `remake` dùng thư mục run mới, schema221, protocol1 và không khởi tạo legacy gameplay/render callbacks. Skill identity đã validate17/68/17 nhưng execution chưa được migrate; cast chưa có handler bị từ chối, không fallback GenericAoE. Onboarding/UI/gameplay loop thuộcR3 và năm handler thuộcR4.

Test mod nằm trong source set `gametest`, chỉ lên development classpath khi bật property; không vào JAR phát hành. GameTest dùng embedded test players, không thay cho kiểm thử hai client thật.

Tài liệu thiết kế và triển khai cho mod RPG phép thuật Minecraft Java Edition 1.21.1, Fabric và Java 21.

## Tài liệu

- [00 — Tổng quan kiến trúc và mục lục](docs/00-architecture-and-index.md)
- [01 — Game Design Document](docs/01-game-design-document.md)
- [02 — Skill Loadout và Vật phẩm Ma pháp](docs/02-skill-loadout-and-magic-items.md)
- [03 — Modern Magic Lore và Art Direction](docs/03-modern-magic-lore-and-art-direction.md)

Các tài liệu sẽ được bổ sung theo thứ tự trong mục lục. Phần mô tả thiết kế là định hướng; phần foundation bên dưới là mã đã triển khai trong project.

## Foundation implementation

Project Fabric 1.21.1 hiện có foundation gồm mana HUD, thanh 5 slot kỹ năng, keybind Q/R/F, màn hình gán skill bằng K, mana cost, hồi mana, cooldown và catalog 24 kỹ năng Hỏa với payload cast lên server, handler projectile/AoE/dash/defense/Heat/Burn. Animation nhân vật vẫn để sau. Xem source trong `src/` và chạy `gradlew.bat build` với Java 21.

Current governance and independent acceptance gates: [Remake master index](docs/remake/REMAKE_MASTER_INDEX.md).
