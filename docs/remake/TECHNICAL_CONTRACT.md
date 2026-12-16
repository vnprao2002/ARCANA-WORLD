# Technical contract — Arcana World remake

Ngày 2026-12-15. Status: **CURRENT_CONTRACT_WITH_EXPLICIT_GATES**. Đây là hợp đồng kỹ thuật; trạng thái implementation và evidence hiện hành ở Completion Audit, không suy full acceptance từ hợp đồng. Owner authority: OAD-R1A-01..08 trong Decision Log. R1A checkpoint được ghi trong báo cáo nghiệm thu riêng.

## TC-01 — Registry và content identity

Một immutable `ContentSnapshot` sở hữu 17 SchoolDefinition,68 SkillDefinition,17 PassiveDefinition. Registry ID đầy đủ `arcanaworld:path` là identity; số catalog không làm khóa và display name không dùng routing. School IDs: fire,water,earth,wind,plant,lightning,ice,metal,poison,light,shadow,sound,blood,gravity,spatial,chrono,chaos.

Passive A4:fire/wind/poison/spatial; B4:metal/shadow/sound/gravity; C6:water/earth/plant/ice/light/blood; D3:lightning/chrono/chaos. Mỗi school đúng3Normal+1Ultimate và1Passive. Consumer gồm unlock/mastery/loadout,UI/icons,handlers,passive,reaction,audio/VFX,serialization,debug/QA. Tất cả lấy cùng revision snapshot; client chỉ nhận public snapshot, server giữ authority.

Mỗi ID đúng1definition; duplicate khác namespace/path hoặc shared behavior không được che collision. Runtime handler registry riêng khỏi content definitions: cùng primitive có thể phục vụ nhiều skill nhưng phải có skill-specific contract. Missing handler bị từ chối explicit, không dispatch sang engine cũ. Compatibility aliases giữ nguyên file cũ nhưng không nhập thành skill playable mới.

## TC-02 — Skill definition và chuyển đổi

Schema đề xuất `definition_schema_version=1`, không sửa68 JSON hiện có ở R1B. Các trường: id,school,kind(NORMAL/ULTIMATE),unlock,roles,mana,cooldown,parameterStatus; các khối sau tách độc lập:

| Khối | Quy tắc |
|---|---|
| targetSelection | SELF/ENTITY/GROUND_POINT/DIRECTION; range,line-of-sight,team filter |
| execution | MELEE/PROJECTILE/RAY/DASH/SWAP/WALL/ZONE/CHANNEL/SUMMON; handler ID và params theo discriminator |
| hitGeometry | NONE/SPHERE/ORIENTED_BOX/LINE/CONE/CYLINDER; dimensions,origin,orientation và units |
| gameplayTimeline | windupTicks,release,travel/channel intervals,duration,interrupt rules; không lấy từ animation |
| castPresentation | archetype theo từng skill File03; không đồng nhất17Ultimate thànhSKYFALL |
| visuals | renderer/audio IDs,essential telegraph,attachment; không chứa phép tính damage |

Ticks integer20TPS danh nghĩa, distance blocks, damage HP. Conversion từ legacy hearts phải explicit một lần, không đoán từ tên field. CastTicks4 không được validation như gameplay INSTANT0ticks. Schema dùng conditional constraints cho từng execution; không yêu cầu mọi skill phải có AoE radius. R1B không tự chỉnh damage,balance hay target rules chưa rõ; R4 lập approval/test theo từng skill.

Năm mẫu bắt buộc: SparkSlash directional melee volume; JetNeedle projectile/collision/sequential ownership; BulwarkWall placement/footprint/temp-block restoration; SlipstreamDash movement/collision/path; Meteor windup/telegraph/delayed impact. Không mở63skill còn lại trước gate này. R1B giao mapping chi tiết17Ultimate và toàn bộ legacy field conversions như đầu việc R2 definition audit, không tuyên bố đã migrate.

## TC-03 — Cast lifecycle và resource ownership

`REQUESTED → VALIDATED → RESERVED → WINDUP → RELEASED → ACTIVE → COMPLETED`. Rejection kết thúc trước reservation. WINDUP có thể CANCELLED; ACTIVE có thể INTERRUPTED theo per-skill rule. Cancel sau release không mặc định xóa projectile đã được phóng hợp lệ.

Validation trên server thread: protocol/session,request bounds/rate,alive/world,active school,unlock/loadout,CC,state,cooldown,mana,target range/LOS/collision theo skill. Client targetPos/aim chỉ là ý định, server xác định kết quả. Request invalid không tiêu mana/cooldown và không phát successful impact.

Mana reservation là earmark để cast đồng thời không chi cùng balance, chưa trừ vĩnh viễn. Tại release, revalidate điều kiện động và commit mana/cooldown/owned resources trong một transaction trên server thread. Cancel trước release trả reservation; không tạo cooldown mới nếu không có skill rule khác đã duyệt. Với channel, schema phải khai báo upfront/per-pulse cost và interrupt refund; chưa có rule không được tự chọn.

CastRecord giữ caster,skill,contentRevision,world,castId,startTick,state,reservation,owned projectile/zone/task/tempBlocks. Mỗi resource đúng1owner,cleanup idempotent; cap12projectiles,2zones,24tempBlocks/player; AoE16targets/scan; projectileTTL100ticks theo spec. Target selection/collision test phải bảo đảm cap trước khi áp effect. Một ray/zone không được cấp cap mới chỉ vì chia emitter.

Definition snapshot được pin tại validation đến khi cast và resources kết thúc. Reload chỉ ảnh hưởng cast mới. Disconnect/death/dimension/server stop luôn giải phóng reservation; owned effects xử lý theo explicit lifecycle policy, không giữ static maps từ session trước.

## TC-04 — Network identity và ordering

Protocol major1 cho remake, handshake kiểm tra client/server contract và snapshot revision; unsupported version bị từ chối rõ. World mới không thay thế handshake. Không tái dùng payload legacy với codec thay đổi âm thầm.

Client gửi `CastRequest(requestId,slot,aim,targetHint,knownRevision)`; server sinh `castId=(serverSessionId,counter)` sau validation. `serverSessionId` đổi mỗi process boot. Dimension key đi riêng; `arenaSessionId` chỉ định encounter, không thay worldSession/serverSession. Event gồm castId,eventId,sequence,serverTick,dimension,skillId,phase,shape,attachment và content revision. projectileId/zoneId là child identities có owner castId; không dùng UUIDplayer làm cast identity.

Cast phases: START/RELEASE/IMPACT/CANCEL/END; có thể nhiều IMPACT với eventId khác. Sequence tăng trong một cast. Exact duplicate(eventId) bỏ qua. Event không phù hợp session/dimension bỏ trước allocation. Với one-shot IMPACT, không chỉ bỏ vì sequence thấp hơn transform update: dedup theo eventId và stale-by-type policy. Terminal state có tombstone; late START không làm sống lại cast đã END/CANCEL. Bounded cache theo TTL và maximum entries cấu hình dev; không lưu vô hạn.

Transport đặt giới hạn rõ trong codec trước allocation. Bản thiết kế chọn max64points/event và8KiB/event cho cosmetic shape; server resample/split bounded children, không truncate essential hit geometry âm thầm. Giá trị này là technical guardrail cần profilingR5. Packet gameplay không gửi danh sách entity mục tiêu tùy ý từ client. Join giữa effect: server gửi snapshot các persistent effects còn hiệu lực, không replay damage/one-shot explosions. Client reconnect xóa presentation cũ trước snapshot mới.

## TC-05 — Persistence và field ownership

Remake save schema221, độc lập protocol1 và definitionSchema1. Store mới chỉ dùng world test mới; chưa triển khai old-save migration. World cũ không được ghi schema221 như thể đã migrate. Existing saves/alias/baseline giữ nguyên.

| Field group | Authoritative writer | Persistent | Client exposure |
|---|---|---|---|
| realm/mastery/awakened/activeSchool | ProgressionService | Có | Owner snapshot |
| mana/current/capsule window | ManaService | Có theo death rules | HUD delta |
| skill/passive ICD,stance CD,grace | CooldownService | Có | Owner/public effects có chọn lọc |
| stance/charge | PassiveService | Có theo lifecycle reset | Owner + visible state |
| inventory/credits/insurance/deathReceipt | TransactionService cùng storage boundary | Có | Owner only |
| casts/reservations/projectiles | CastRuntime | Không restore active cast sau restart | Public effect events |
| beastRoster/summon health state | BeastService | Có | Owner + entity public |
| arena ledger/returnAnchor/reviveUsed | ArenaService | Có | Party-safe snapshot |
| UI/VFX buffers | Client presentation | Không | Local only |

Player state runtime một writer; serializers không tự mutate khi đọc snapshot. Store load validate bounds/unknown IDs explicit, không ghi đè lỗi corrupt save bằng defaults im lặng. Initial invalid store vào quarantine/error với backup; không đồng nghĩa mất dữ liệu cũ được chấp thuận.

Cooldown clock: persisted mod logical tick counter tăng ở server ticks, không dùng dimension time hay thời gian có thể đổi bởi `/time set`. Persist counter và deadlines cùng snapshot. Offline server không làm tick cooldown; đây giữ tick semantics của baseline, không thêm wall-clock regen. Restart giữ remaining ticks; respawn/dimension/reconnect không reset ICD. Ordinary normal-skill death reset theo File02 chỉ áp các field đã quy định; rescue ICD/Ultimate/grace vẫn giữ. Crash atomicity yêu cầu cùng durable transaction record; cross-world/inventory crash consistency phải được integration-test, không cam kết exactly-once chỉ từ HashMap.

## TC-06 — Combat, rescue và arena/insurance

Damage pipeline giữ Vanilla authoritative mitigation: validate source/PvP/claim → attack eligibility/shield → các defense/armor/enchantment/resistance/absorption theo Vanilla → xác định final health damage → fatal decision → rescue hoặc actual death. Custom modifiers phải gắn đúng stage và không chạy hai lần. R2 phải trace mapped1.21.1 damage/totem call sites để chọn injection; chưa khóa tên method/injection tại HEAD bằng suy đoán.

Nếu final damage không lethal thì không reserve/consume rescue. Shield chặn hoặc absorption hấp thụ đủ không kích hoạt Phoenix. Custom resource shield và Vanilla shield phải được định nghĩa riêng nếu bổ sung; Last Stand shield được bổ sung theo OAD-R2-02, không thay Vanilla absorption. **OAD-R2-02 supersedes prior priority:** Light900s → Phoenix900s → TotemVanilla → Death. Last Stand không phải nguồn cứu mạng: sau damage nonfatal, HP crossing >=20% xuống <20%MaxHP mới cấp shield15%MaxHP/80ticks/ICD3600ticks qua typed component trên giáp; không stack/refresh/resetICD bởi unequip/dimension/reconnect/restart. Shield riêng hấp thụ sau armor/effects và trước Vanilla absorption/health, không ghi đè potion absorption. Không trigger từ HP sau rescue. Chọn nguồn sẵn sàng đầu tiên, commit duy nhất nguồn đó,grace200ticks; bỏ qua downstream consumption. Grace chặn cứu tiếp chứ không block damage. Totem giữ eligible hand/bypass/effects/consumption Vanilla, không đưa vào inventory scan tùy ý hay gắn ICD900s. Khi grace đang chạy phải bảo đảm fallback Vanilla không cứu lần hai trái lock; cần regression với Vanilla totem hook ở R2, không thay totem behavior ngoài owner-approved lock.

Phoenix30%HP,consume1successful only; **OAD-R2-01 Owner Approved 2026-12-15:** eligible main inventory hoặc hai tay, không cần slot phụ kiện. Không scan armor/accessory hoặc displayname. Không trừ item ở validate hoặc khi Light đã cứu. TBD-PHX-SLOT đã được đóng bằng quyết định này.

Insurance transaction nhận unique `deathEventId`; stored receipt gồm cost,balances,penalty result. DOWNED không tạo death receipt. Ordinary death enabled+credits>=500 → debit once và insured EXP loss0; không đủ tiền → ordinary penalty. Giá500 STARTING_VALUE. Actual DEAD trong arena có thể gọi cùng death transaction theo policy nhưng phạm vi bảo hiểm arena còn **TBD-INS-ARENA**: đề xuất bảo hiểm chỉ EXP-loss, không revive/re-entry/refund/reward; cần owner duyệt trước arena implementation. Không tự coi death penalty đúng vì transaction debit đạt.

Arena co-op: sau mọi rescue eligibility, ALIVE lethal→DOWNED nếu còn quyền revive. Revive transaction kiểm tra rescuer alive/same party/session/range theo arena contract, target still DOWNED, revivesUsed<1; reserve35%MaxMana,70ticks channel,commit đúng1lần,target40%HP,revivesUsed=1. Khi không còn quyền revive, lethal→DEAD→OBSERVER; DEAD cấm re-entry session. Solo giữ existing fail/returnAnchor contract.

**TBD-ARENA-TIMEOUT**: số ticks bleedout chưa duyệt. **TBD-ARENA-WIPE**: đề xuất không có ALIVE thì không ai channel được; giữ existing FAILED_WIPE và returnAnchor sau30s, nhưng cách kết thúc DOWNED còn lại cần owner. Disconnect giữ existing reconnect window120s/2400ticks và entry protection2s; reviveUsed/state lưu ledger, DEAD chỉ rejoin observer. Solo disconnect giữ pauseBoss120s theo File07. **TBD-ARENA-REWARD**: giữ quyền thưởng observer sau team win của File07; xử lý hết reconnect window/AFK chưa được đặc tả thì không tự tước hoặc cấp thêm reward. Gate phụ này chặn R8, không chặn registry/mana foundation. Channel interrupt-by-damage trong07 hiện nói không ngắt; giữ rule đó, các interrupt khác phải liệt kê trước implementation.

Dual-beast health normalize bằng tỷ lệ HP hiện tại khi scale MaxHP, không heal do summon/store switch; preserve actual wounds/cooldown ở roster. Không reset charge/HP để đổi pet farm hồi máu. Taming HP condition giữ theo beastSSOT; File05 và08 có thể cần đối chiếu ngưỡng cụ thể, không tự dùng một threshold khác. command24/36,recall128 không đồng nhất. Teleport safety/chunk loading/recall restrictions **TBD-BEAST-RECALL**, chặn R8.

## TC-07 — VFX và render ownership

Một dispatcher/một lifecycle owner. VFX instances khóa `(session,castId,eventId)`; skillId chỉ chọn renderer. Server-confirmed phase và geometry quyết định telegraph/impact. Cosmetic anticipation được phép trong cast window; không thay server cast delay hoặc hitbox. CANCEL tắt đúng resources theo phase; child projectile đã released dùng riêng END/IMPACT, không tự hủy theo caster animation.

Particle budget per cast instance chia giữa emitters:150Normal/400Ultimate; FPS<45 OR explodingUltimate>4 giảm50% một lần; distance/quality phải không nhân throttle lặp. Bốn presets không thay essential telegraph footprint/timing. Server particle counts,client particles,geometry vertices/trails/submissions,CPU/GPU frame time là channels riêng; không quy đổi tùy ý sang particle units. R5 cần counters thật và frame sequences. Resource reload/disconnect/world switch xóa buffers/tombstones của session tương ứng,release handles trên render thread; asset reload không phát damage/event mới.

Legacy renderer chỉ được gọi khi explicit consumer còn thuộc legacy sandbox; không làm fallback cho thiếu remake handler. Quét dynamic resource IDs,imports,mixins,packet/render callbacks trước loại bỏ. Geometry utility giữ được nếu không kéo lifecycle global cũ theo.

## TC-08 — Reload transaction

Prepare tất cả definitions vào candidate snapshot ngoài authoritative mutation; validate schema/types/units/duplicates/namespace/references/counts/handler availability và dependency cycles phù hợp domain. Có một lỗi thì reject toàn candidate,report file/field/error; giữ last valid snapshot. Startup không có valid snapshot phải fail rõ, không bật partial catalog. Publish immutable snapshot atomic trên server thread với revision; client nhận revision/public catalog nhất quán. Active cast pin old revision đến terminal cleanup; không mutate resource physics giữa cast. Giới hạn snapshot retained theo active refs; khi hết refs giải phóng.

## TC-09 — Test và evidence

Các loại độc lập: Document,Static,Build,Unit,Integration,RuntimeGameTest,Multiplayer,Performance. Mỗi kết quả có requirementID,revision,runID,command/scene,environment,expected/actual,artifact+hash và PASS/FAIL/BLOCKED/NOT_RUN. Cosmetic preview chỉ là preview evidence. Historical177tests không phải current build/runtime certificate.

R2 minimum: negative registry/reload tests; persistence roundtrip/restart clock; parallel resource reservations; duplicate cast; armor/absorption/shield nonfatal; mỗi rescue source và downstream-no-consume; grace lethal vẫn damage; totem integration; deathReceipt replay; disconnect/dimension cleanup. Multiplayer cần dedicated+2clients. Performance bắt đầu instrumentationR2; workload spec20players/100machines tổng<=3.50ms/tick. R2 chỉ đo phần có thực thi, không coi empty-server đạt target cuối.

## TC-10 — Dependency, acceptance và rollback

| Đợt | Dependencies | Acceptance | Rollback / legacy gate |
|---|---|---|---|
| R2A registry/data | TC01/02/08 | One snapshot,strict validation,no partial publish | New module wiring checkpoint; old runtime chưa xóa |
| R2B state/persistence | R2A,TC05 | One writer,roundtrip,restart clock | Schema221 test-world snapshot; giữ old saves |
| R2C passive/mana/rescue core | R2B,TC03/06 | A/B/C/D fixtures,caps,saturation,priority,grace | Phoenix slot closed OAD-R2-01; source adapters require current runtime evidence |
| R2D cast/network/harness | R2A–C,TC04/09 | Rejection/cancel/reservation/order tests; dedicated smoke | Protocol mismatch fail; no legacy fallback |
| R3 loop | R2 gates | Normal controls,onboarding→fight→reward→save | Module checkpoint và world fixture riêng |
| R4/R5 five skills | R2/R3,TC07 | Behavior+events+motion+multiplayer+metrics per skill | Gỡ consumer/callback cũ cùng migration; archive sau reference audit |
| R6 expansion | Five-skill gate | Passive/reaction/weaponVFX mỗi batch | 2–3school/batch,review asset rights |
| R7 production | State+transactions | No duplication/unload/restart | Inventory snapshot trước recipe/schema change |
| R8 arena/beast/world | TBD gates resolved | Wipe/rejoin/death/reward/recall/seed tests | Session ledger recovery,ReturnAnchor backup |
| R9 release | All product gates | Packaged artifact+soak+MP+performance | Không xóa baseline/source assets; compatibility declared |


## TC-11 — OAD-R2-02 và completion audit

### OAD-R2-02 — Last Stand là shield phòng thủ, không phải cứu mạng (Owner Approved, 2026-12-15)

Nguồn: quyết định trực tiếp của Owner trong chat R2 Completion Audit, ngày 2026-12-15.
Supersedes phần Last Stand của OAD-R1A-06, File 02 §6.2, File 03 §2.1,
File 04 §5.3 C5, Architecture §4.2, Technical Contract TC-06 và các mô tả trái tương ứng.

- Chỉ kích hoạt sau sát thương khi HP đi từ **>=20% xuống <20% Max HP** và người chơi vẫn sống.
- Shield = **15% Max HP**, tồn tại **80 ticks / 4 giây**, ICD riêng **3600 ticks / 180 giây**.
- Không hồi sinh, giữ 1 HP, hủy sát thương chí tử, cộng dồn hoặc làm mới trong ICD.
- Tháo giáp, đổi dimension, reconnect và restart không reset ICD. Dùng persisted logical ticks.
- Chỉ nhận typed infusion component trên giáp đang mặc, không display name.
- Shield đã có hấp thụ sát thương sau armor/effects, trước Vanilla absorption và HP;
  lượng shield riêng không ghi đè absorption của potion/Totem. Đây là thứ tự kỹ thuật hiện thực hóa absorption, không thêm nguồn cứu mạng.
- Fatal chain chính thức: **Light Passive → Phoenix → Vanilla Totem → Death**.
  Light/Phoenix giữ ICD riêng900s; Totem theo Vanilla; rescue grace200ticks giữ nguyên và không phải bất tử.
  Shield không tạo hoặc tiêu rescue grace, không phát sinh từ HP sau hồi sinh.

Quyết định đóng REC-31 về thiết kế; không tự đóng runtime, multiplayer, persistence/crash hay performance gates.

Handshake revalidation dùng server-issued connection lease gắn session/revision/dimension; mỗi reload/dimension/reconnect phải ACK mới, stale intent bị reject. Store221 optional Last Stand fields default0 khi thiếu ở save R2 trước quyết định; values có mặt phải validate. Ghi NBT qua temp+force+atomic replace, backup previous; corrupt load quarantine-copy và fail closed, không auto-restore hoặc default. Đây là atomicity một file, không cam kết atomic transaction cùng Vanilla inventory.

### Current acceptance evidence boundaries

Four passive samples now use `PassiveService` and startup-validated `passive_effects.json`; lifecycle and exact sample scope are specified in PLAYER_STATE_SPEC. Test-only execution handlers and embedded-actor ACKs are excluded from the release mod. No production skill handler or all-passive/content acceptance follows from these fixtures.

Abrupt Minecraft JVM termination has exposed both inventory-first and mod-first cross-file inconsistencies (PERSISTENCE_AND_RECOVERY_SPEC). This is an observed failure of the required foundation consistency gate, not an unmeasured performance dependency. SAVE-XFILE must remain open until a durable coordination/recovery protocol is implemented and the crash matrix passes. Full R2 Acceptance remains PENDING; R3 remains closed. Owner-approved gameplay values and the fatal chain are unchanged.

Current implementation evidence supersedes that historical failure status: frozen runtime `c45ff70` passes23/23 coordinated-journal scenarios plus actual ambiguous-inventory and readonly-filesystem failure probes. Phoenix SAVE-XFILE is runtime validated for the explicit two-file/JVM-termination scope in PERSISTENCE_AND_RECOVERY_SPEC. The original negative artifacts remain preserved. No hardware power-loss, distributed/chunk transaction or full future-content acceptance follows. Current Owner steering permits a conditional R3 readiness assessment while preserving environmental/dependency gates; it does not authorize automatic R3 implementation. Full R2 remains PENDING because actual two-development-client validation is Owner-deferred and official full-workload performance is not accepted.

## Infusion identity and naming governance

OAD-R2-03 retains all38IDs (A5+B8+C5+D5+E5+F5+G5); metadata is in `infusion_catalog.json`, validated independently from effect implementation. Only Last Stand has the new live effect adapter. OAD-R2-04 requires domain packages and functional resource/spec names. Compatibility identities (save/network/reload/testmod/command IDs) remain unchanged; see Naming and Project Structure Standard. Runtime status is not inferred from historical reports.

## First-playable implementation amendment

OAD-UI-01 and OAD-ONBOARDING-01 authorize conditional R3, one official Spark Slash handler and the custom-content manifest; earlier no-R3/zero-handler statements describe historical foundation scope. Spark Slash preserves normalized accepted aim through windup, uses an oriented1.5x1.5x4 prism,8Fire damage,max3,14mana/4ticks/24tick cooldown and the owned passive damage path. Current build/unit evidence is not runtime hitbox acceptance. All other production skill handlers remain unmapped. Typed loan/reward identity and durable inventory+ledger settlement are required before tutorial grant/reward activation. Current Full R2 and first-playable acceptance remain PENDING.
