# R1B — Báo cáo nghiệm thu thiết kế hợp đồng

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Ngày2026-12-15. R1A checkpoint: `c743cca`. R1B status **CONTRACT_REVIEW_READY_WITH_GATES**; chưa triển khai R2. Không có build/runtime/multiplayer/performance mới; không nhận100% feature completion.

Validation cuối: R1A23/23,OwnerDecisions16/16,existingdocsvalidator exit0,`git diff --check` exit0. Hash các file code/resource/assets/tools/build được so với R0 và không đổi. Các kiểm tra này kiểm chứng documentation assertions và bảo toàn file, không phải nghiệm thu gameplay. 16mirrorpairs đồng bộ text; phần kỹ thuật được review theo10yêu cầu owner, còn gate như bên dưới.

## Tài liệu và changed-files manifest

R1A:16canonical docs và16mirror docs đồng bộ OwnerApproved notices; sửa active clauses trong02/05/07/08/Architecture và unlock references; Decision Log thêmOAD01..08. `R1A_RECONCILIATION.md`, `R1A_OWNER_COMPLETION.md`, validation script và r1a-evidence cập nhật trạng thái/evidence.

R1B: `R1B_TECHNICAL_CONTRACT.md` vớiTC01..10; Architecture/Decision Log thêm đường dẫn và precedence contract. Báo cáo này ghi acceptance/gates. Manifest đường dẫn chính xác có thể truy từ `git show --name-status c743cca` và checkpointR1B; các roots assets/run/code không bị stage lại.

## Yêu cầu đã có contract

| Yêu cầu owner | Contract | Kết quả review |
|---|---|---|
| Registry17/68/17,consumer | TC01 | Một snapshot,một ID,một authority; dual registry cần chuyểnR2 |
| Schema tách6khía cạnh | TC02 | Discriminator/invariants/units; chưa migrateJSON |
| Cast server authority | TC03 | Validation,reservation,release,cancel,resource owner |
| Network identity | TC04 | Request/cast/event/projectile/zone/session/revision/version,late/duplicate ordering |
| Persistence | TC05 | Writer table,schema221,logical clock,lifecycle/restart |
| Combat/lifesaving | TC06 | Final-damage boundary,source ICD,Totem,transaction,explicit policy gates |
| VFX | TC07 | One render owner,server geometry,particle vs geometry budgets,cleanup |
| Reload | TC08 | Whole-snapshot validate,fail-atomic,pin active revisions |
| Evidence | TC09 | 8verification kinds với run/revision/hash; historical không current |
| Dependencies/rollback | TC10 | R2A–D trước vertical slice; per-module legacy removal gate |

## Acceptance tests phải triển khai sau, chưa chạy

| Test ID | Expected assertion | Gate |
|---|---|---|
| REG-01 | Exact17schools/68skills/17passives,A4B4C6D3,no duplicate IDs | R2A |
| DATA-01 | Một JSON lỗi/duplicate/missingref thì last-valid snapshot giữ nguyên | R2A |
| DATA-02 | Active cast giữ pinnedrevision qua reload | R2D |
| SAVE-01 | Save/load/restart giữ cooldown ticks,không reset bởi /time set | R2B |
| MANA-01 | Parallel reservations không overspend; cancel-before-release trả đúng | R2C/D |
| MANA-02 | Costcap40%,OOC+150%,saturation30s và death/relog rules | R2C |
| PAS-01 | ActiveSchool duy nhất,stance reset/charge/ICD đúng lifecycle | R2C |
| CMB-01 | Armor/absorption/shield làm nonlethal thì không rescue | R2C |
| LIFE-01 | Chỉ nguồn ưu tiên đầu được consume,grace200ticks không bất tử | R2C |
| LIFE-02 | Phoenix30%consume1/ICD900,no-consume downstream; Totem lock đúng | R2C,slot gated |
| NET-01 | Duplicate event idempotent; stale session reject; late impact không mất vì transformseq | R2D |
| CAST-01 | Rejected/cancel không impact; released child tuân interrupt contract | R4 |
| ARENA-01 | DOWNED không debitinsurance; actual deathreceipt replay không debit2lần | R8,policy gated |
| BEAST-01 | Summon/recall/scale không tạo HP; command vs recall khác nhau | R8 |
| VFX-01 | Normal150/Ult400 chia emitter; throttleOR50%once; essentialtelegraph giữ | R5 |
| PERF-01 | Workload20players100machines <=3.50ms/tick; frame metrics riêng | R9 với instrumentationR2 |

## Gate còn mở và phạm vi chặn

- **TBD-PHX-SLOT:** đã đóng ngày2026-12-15 bởi OAD-R2-01: main inventory/hai tay, không cần accessory. Báo cáo R2 ghi runtime evidence cho integration này.
- **TBD-INS-ARENA:** insurance có áp actual arena death EXP loss hay chỉ ordinary death; chặn arena transaction policy.
- **TBD-ARENA-TIMEOUT/WIPE:** bleedout timeout và định nghĩa wipe khi còn DOWNED; chặn encounter implementation.
- **TBD-ARENA-REWARD:** quyền thưởng khi hết reconnect window/AFK; giữ existing observer rewards khi team thắng, không tự sửa.
- **TBD-BEAST-RECALL:** teleport safety/loaded-chunk và recall behavior; chặn beast feature.
- Detailed68field mapping/17Ultimate mapping và exactYarn1.21.1 damage injection phải được chứng minh tại definition audit/R2 integration. Contract không giả mạo mapping source hay game runtime trace.
- REC11/30 seed evidence và REC24 per-asset license còn mở trước worldgen/release.

Những gate này không mở lại tám quyết định owner đã duyệt. R1B đã đưa chúng vào đúng dependency scope; chưa xác nhận mọi gameplay edge case được chốt.

## Đề xuất R2

Bắt đầu R2A: typed immutable definitions+validator+registryconsumer inventory, trên branch module riêng; không enable gameplay fallback. TiếpR2B persistentstate/writer/clock. Sau đóR2C policy/passive/mana/rescue, giữ Phoenix integration sau slotdecision. CuốiR2D cast/network/harness với dedicated-server smoke và2client khi có build chạy được.

R2 phải có pre-implementation manifest exact classes/IDs/schema/tests trước sửa source. Tag/commitcheckpoint và worldfixture snapshot riêng mỗi đợt. Không xóa legacy khi chưa quét imports,callbacks,mixins,resourceID,commands và generator consumers. Không pushGitHub trong lượt R1A/R1B.
