# Project audit and development rebalance

Ngày 2026-12-16 (Asia/Bangkok). Source kiểm tra: **5e070b5ca1e77e38b8097eae04f42452ccf43d75**, nhánh `remake/r2-foundation`, cùng các thay đổi docs đã có trước audit. Đây là báo cáo đánh giá và đề xuất, không phải phê duyệt tiếp tục triển khai.

**Kết luận:** giữ nền tảng đã có, chưa có bằng chứng cần remake lần nữa. Điểm yếu hệ thống là khoảng cách giữa contract, implementation và bằng chứng nghiệm thu; quá trình sản xuất ưu tiên asset chạy được trước khi khóa silhouette/motion; tracker sinh tự động chưa theo kịp source. Dự án có một vòng chơi R3 thực sự, chưa có framework đã chứng minh mở rộng cho toàn bộ catalog. Không thể lấy một loop hoặc tổng test PASS để kết luận ngược lại.

**Đã tạm dừng** polish Spark Slash, chỉnh asset riêng lẻ, thêm gameplay và mở R4. Không revert phần hoạt động, không sửa gameplay/asset/protected resource trong audit này. Các sửa kỹ thuật dưới đây là đề xuất cần review kế hoạch trước khi làm.

## 1. Phạm vi và mức độ chắc chắn

- Đã kiểm kê/hash 157 tài liệu Markdown, 907 file source/resource/source-asset trong tập đóng băng, 1.324 file asset/candidate trong các root đã liệt kê. Số này là file, không phải số nội dung hoàn thành.
- Đã đối chiếu trực tiếp composition roots, catalog, cast/resources, passive, mana/state, rescue, journal, onboarding, loan, entity/projectile, network, renderer/GUI và pipeline asset với các clause được dẫn trong register.
- 16 cặp tài liệu canonical/mirror giống từng byte. Điều đó không chứng minh nhất quán giữa các tài liệu khác nhau.
- **Không tuyên bố đã đọc/đối soát ngữ nghĩa từng dòng của toàn bộ157 tài liệu hoặc đã xem/đánh giá mỹ thuật từngfile trong1.324 asset.** Inventory tự động không thay cho semantic/art review. Các nhóm ngoài R3 được audit theo contract/dependency/coverage, chưa được runtime/visual acceptance.
- Chưa chạy lại build/GameTests/crash/Minecraft trong lượt audit này. Đã kiểm tra artifact/log/XML cũ và chạy các static checks ghi ở mục8. Không dùng chúng để cấp chứng nhận mới cho HEAD.
- Sổ vấn đề tập trung: [REMAKE_DOCUMENT_CONFLICT_REGISTER.md](REMAKE_DOCUMENT_CONFLICT_REGISTER.md), phần **Central project problem register**, SYS-01..28. DOC/REC cũ vẫn giữ nguyên; không tạo register cạnh tranh.
- Coverage, hashes, ảnh gốc, diff trước audit: [project audit evidence](reaudit-evidence/project_audit_20261216/inventory-summary.json). Các khoảng trống coverage là gate mở, không được ghi AUDIT_COMPLETE toàn diện.

## 2. Trạng thái R0–R9

| Giai đoạn | Đã có | Chưa có / trạng thái thực tế |
|---|---|---|
| R0 | Baseline, Git checkpoints, inventory, phân loại reuse/archive và protected hashes | Quyền dùng từng candidate chưa chứng nhận release; không có quyền xóa legacy |
| R1 | Owner decisions, authority map, contract, reconciliation | Còn prose lỗi thời và thiết kế scopedTBD; không phải mọi thiết kế đã sạch |
| R2 | Immutable17/68/17 catalog; state/clock; mana reservation; passive A/B/C/D samples; LastStand; Light/Phoenix/Totem; durable Phoenix journal | Conditional foundation ready. FullR2 PENDING: dedicated2clients Owner-deferred, full workload chờ nội dung thật, các extension chưa production validated |
| R3 | Fire/Spark; Spear; Spider+acid;2nguyênliệu; NPC; typedloan; unique rewardreceipt; GUI/HUD; actual1client loop | PARTIAL, FULL_ACCEPTANCE PENDING. Finalrevision reliability/input/protected/static gate cần xử lý; asset/animation/audio/playerexperience chưa accepted |
| R4 | Tên5skill và contract dự kiến; Spark cócore từR3 | NOT_STARTED trong remake. 4handler còn lại và async impact/resource semantics chưa hoàn thiện. Không mở trong audit |
| R5 | Một số sharedGUI/VFX/budget components đã được dùng sớm cóphép | Chưa nghiệm thu presentation5skill, full motion/LOD/multiplayer/frame cost |
| R6 | Catalog và legacy candidates | Chưa full63active còn lại/17passive/reactions/28weapons/equipment/38infusion effects. Không tính renderer legacy là production remake |
| R7 | Một sốmath/state/journal primitives | Chưa full19functionalblocks, modules, crafting/automation, professions/perks/economy. Currentjournal không tự đảm bảo chunk machine transaction |
| R8 | Domaincatalog,12combatentities requirement,9biomes/arena,worldgen candidates | Chưa fullmobs/boss/beasts/world/arena/quest; chưaseedcoverage validated |
| R9 | Quy định release gates | NOT_STARTED; khônglegacydeletion/release acceptance |

Phạm vi cuối giữ nguyên:17schools,68active,17passives,216items gồm28weapons/17tools/các equipment/module/block-item;38infusions;19functionalblocks;7ore families/11orevariants;4professions/36perks;12combatentities và NPC riêng;8Overworldbiomes+1arenabiome. Không cộng các subtype/asset/VFXtechnicalchild vào tổngitem/skill/mob. Các quest/recipe/NPCrole chưa có authoritativeID đầy đủ tiếp tục là `SPEC:` requirements; sốrow không đồng nghĩa denominator catalog đã khóa.

## 3. Đánh giá kiến trúc và tái sử dụng

| Hệ thống | Trạng thái thật | Giữ / cần bổ sung tại đúng giai đoạn |
|---|---|---|
| Registry/catalog | Immutable snapshot; fail-before-publish; exact canonical IDs | Giữ. School constants17 không tự là bad hardcode vì catalog khóa; consumer execution còn cầntypedcontracts |
| Active skill | 1handler thật;67explicitunsupported | Giữ validation/reservation/ownership. Không mở rộng bằng cách copy Spark hoặc genericAoE |
| Cast lifecycle | Windup/cancel/release/resourceexpiry cho phạm vi hiện tại | AsyncIMPACT API, monotonicsequence, channel/payment/interruption và per-child ownership cần R4; SYS-05/06 |
| Passive | 4representativeeffects + Light rescueadapter | Giữ lifecycle/onewriter; strategies per-ID khiR6. Gravity/Ice/Lightning samples không phải full17 |
| Mana/CD | Sharedformula40%cap/150%OOC/600ticksaturation; persistentlogicalclock | Currentconsumer phần lớn bonus=0; capsule math không phải fullitemuse/professionintegration. Mastery/gear modifiers chưa đầy đủ |
| Combat/attribution | Melee/Spark/Burn owner paths; source-type separation | Burn fix tốt nhưng không tự sửa Lightning discharge. Poison/summon chưa production: không tạo trước để test cho đủ |
| Equipment/infusion | OfficialSpear,typedloan,typedLastStand;38metadata | Không nhận metadata là38effects; futurecraft/enchant/infusion phải honor borrowed policy phía server |
| Entity lifecycle | RealSpiderAI/acid/NPC/ownedtraining,40tickdeath | Naturalworld/othermobs/targets/summons/phaseboss còn riêng; mộtSpider không chứng minh generic9state framework |
| NPC/interaction | Registration role thật và distance/servervalidation | Không đồng nghĩa3-tab professions/economy/quests đã hoạt động; reuse dialogtransport với domainauthorization |
| Progression/reward | Fire onboarding; persistent25Poison/Plantreceipt; recordedindependentrolls | FullEXPprogression/mastery/multischool/claim-choice chưa mở. Không auto-creditFire hay auto-awaken |
| Persistence | Exactimages PREPARED→COMMITTED→APPLIED,failclosed,replayidempotent | Giữ protocol. Participants chỉplayerdata+modstate; whole-state clone/synchronousIO/retention cần profiling trước frequenttransactions |
| Network | Boundedintent,session/lease/revision,ownerdeltas,eventwindow | 2048char wire/current eventshape chưa fullfutureeffectcontract; dedicatedprivacy/order chưa kiểm |
| Rendering | Remake entrypoints return trướclegacycallbacks | Không chứng minh tất cảmixins của mọiprofile an toàn chỉ từearlyreturn. Cần packagedprofile smoke; khôngdeletelegacy |
| GUI/HUD | Sharedatlas/widget/localization,read-onlylibrary,ownerHUD | Accessibility/allscreens/transforms/motion còn open;4spell+1weaponpositions không phải5skills implemented |
| Asset pipeline | EditableBBMODEL/PNG/JSON/audio,validators,ownrenderer | Dùng tiếp. Customrotationclip player không mặc định support mọibossrig/Blockbenchformat; xem từngasset trướcchọntool |

**Rủi ro mở rộng chính:** handler và contract chưa gắn với nhau; events hiện thiên về release đồng bộ; globalstore và compositionroot gom nhiều domain; nhiều state/effect sample hardcode theoID; toànstate snapshottransaction làmIO tăng theo save; danh sách receipts tăng theo lifetime. Đây là kế hoạch mở rộng có điều kiện, không phải lời hứa “không bao giờ cần refactor”. Không cần một framework mới chạy song song, database lớn hay rewrite ngay để giải quyết các rủi ro chưa đến consumer.

## 4. Lỗi, nợ kỹ thuật và nguyên nhân hệ thống

28 finding SYS có evidence/confidence/impact/ID/severity/fix/dependency/stage/acceptance/Ownerdecision trong register. Các DOC/REC đã có được giữ, không giả vờ chúng đều là phát hiện mới.

- **P0:** chưa xác nhận incident mất dữ liệu/crash mới trong lượt này. Không gọi respawn-crash chưa kiểm là lỗi mất dữ liệu đã chứng minh. Rủi ro này phải ưu tiên kiểm trước fullR3.
- **P1 trước chốt R3:** sourceencoding làmvalidator dừng; currentmatrix sai trạng thái; coverage finalrevision và8casts/4pulses chưa giải thích. Currentnative loop thành công không xóa các gap này.
- **P1 trước mở rộng:** six-axis dispatch/asyncimpact, damageprovenance xuyênhệthống, synchronousjournal/retention, modifierintegration, dedicatedtransport evidence. Phân biệt defect live và missingextension.
- **P2:** verticalslash, weapon/entity/GUI chưaaccepted, audio/motion thiếuevidence, staleprose, latercontent/design/assetrights.
- **P3:** beautification thêm, glow/detail/resolution/particle count và microoptimization chưaprofile. Không choP3 giành lịch của reliability/content.

Nguyên nhân có bằng chứng:

1. Brief `art_source/concepts/first_playable_design_brief.md:3` thừa nhận asset đầu có trước concept. Nghĩa là yêu cầu mỹ thuật đã tồn tại nhưng thứ tự thực hiện đã sai; có script/JSON không thay được design review.
2. Validators kiểmfile/UV/frame/rig/reference; không kiểm vệtchém horizontal, silhouette, cânđối, chânchạmđất, nhịpâmthanh. Kiểm thử đúng một phần đã được dùng làm trọng tâm, bỏ thiếu tổng thể trải nghiệm.
3. Evidence trước dùng worldrenderpass, sau mới chuyểnHUDtail. Worldpass bỏtay/HUD không đủ nghiệm thu. Ảnhcomposite hiện thật sự cho thấy vệtđứng cheđườngnhìn.
4. Tracker generator mang baseline6edfb34, gán UNMAPPED hàngloạt và chỉ override một vàiR2adapter. Chính công cụ tạo tài liệu đang tái tạo drift nếu không có current per-ID implementation state.
5. Source changes sau crashfreeze không đồng bộ acceptance mapping; câuplanned/uncommitted/noR3 tồn tại cạnhcurrentamendment. Đây là nợquảntrị chứ không phải thiếu thêm báo cáo lịch sử.
6. Chưa có stop-rule được thực thi xuyên đợt: đã có lời “oneboundedpass” nhưng tiếp tục thửcamera/polish. Cần giới hạnwork-in-progress theo workstream và exitcriteria trước khi bắt đầu.

Chưa có đủ bằng chứng để quy mọi chấtlượng sơkhai cho giới hạn công cụ hoặc kết luận AI không thể tạo model tốt. Lỗiorientation là toántransform/code, không cần Owner dựngBlockbench để giải quyết.

## 5. Art audit và production capability

Ảnh gốc hiện kiểm tra: `reaudit-evidence/project_audit_20261216/composite_client/spark_slash_first_middle.png`; concept `art_source/concepts/first_playable_silhouettes.png`. Ảnhgốc khôngcrop/chỉnhsửa. Concept không phải productionrender.

| Nhóm / ID | Nhận định và evidence gap | Trách nhiệm / acceptance |
|---|---|---|
| Arcana Spear | Custommodel/texture/BBsource có; firstperson/frame cho thấy chưa đủ đánhgiá toàn bộmũi/grip/lefthand/ground. Các lỗiUV cũ có sửa nhưng cần finalimage | AI; 6displaytransforms, silhouette/material, noUVstretch; Ownerreview |
| Caustic Spider |8leg/abdomen/fang/sacs vàclips có; Owner trướcreject hìnhrobot. Chưa bộfinalfront/side/back/walk/attack đủ | AI; biologicalread, groundcontact,joints/UV,phasealign; khôngđổi1.4×0.9hitbox |
| Acid projectile | Originalsprite, billboard phùhợp loại bubble cóthể dùng; khác với slash không đượcbillboard. Collision/status riêng cầnactualsequence | AI; readability/travel/impact và status70ticks/range10 canonical; không inventdirectdamage |
| Registration Official | Customcoat/badge/reader/model/source có; finaloutfit/interaction/facecloth chưaaccepted | AI; role/lore/material, multipleviews/interaction, no genericvillager substitute |
| Raw Verdant / extract | Originalpixelart/itemmodels có; staticvalidation không chứngminh chấtliệunhậnra16px | AI; facets vs glass/liquid, light/darkbackground/drop/inventory |
| Skill/passive/infusion icons | Sparkicon vàsharedschoolglyphs không phải full68/17/38 productionicons | AI; per-IDnativepixellegibility; shape+color+labels; giữcatalog |
| VFX/particles | Primaryslash saiorientation; impact và budgetpaths có; heart/greenfeedback không đều thuộcslash | AI; mộtprimarysilhouette, worldtransform, actualfirst+F5motion; nativegreenline làSpidertelegraph, khôngxóađểđẹpảnh |
| Sound/animation | WAV/Ogg/clips/source có; chưa freshaudio audition/allmotionevidence | AI trước; eventalignment, attenuation, mix/weight, cancelcleanup; khôngclaimPASS từfileformat |
| GUI/HUD |66sprites,11capturecases cũ; currentHUDcompact/librarysplit; scales/localization có chứngcứbounded | AI; keyboard/narration/clipping/contrast/combatloadout semantics, Ownerreview; noComponentsproduction |
| Tools/armor/accessories | Catalog/protectedcandidates; không productionremake acceptance | AI perfamily; equipclipping, material/tier/archetype; chưaassignOwner |
| Ore/block/functionalblock/machines/modules | Candidate/data không chứngminh state-dependent appearance/ports/collision/processing | AI modular geometry/materials; allfaces and everyactualstate, performance100machines khi có |
| Boss/beasts/othermobs |6conditionalBBcards, không mandatoryhandoff | AI reuse-rights/rigattempt trước; nếu thấtbại cụthể mới OwnerBB kèm geometry/UV/pivot/bones/animations/source |
| Biome/vegetation/structure/arena | Thiết kếlore/palette/architecture có; chưa per-IDactualworldreview | AI modularbuilding/ecologykit; chunkedges/lighting/distance/repetition/collision/worldgen coverage; không recolor làmđủbiome |

**Danh sách R3 chưa ART_ACCEPTED:** tất cả các ID/surface ở9hàngđầu. Không có asset nào được nângART_ACCEPTED trong audit. `ART_REVIEW_PENDING` không có nghĩa tất cả đều không thể dùng để pháttriển; chỉ là chưa đủrelease/Ownerapproval. Mandatory`OWNER_BLOCKBENCH_REQUIRED`: **0**, các6candidate vềsau vẫnconditional.

Quy trình đề xuất cho hàngtrămasset:

1. Chọn batchID từcatalog; xácnhận lore/function/hitbox/animationevents/rights. Gắn mỗiasset vớiparentcontentID vàphase.
2. Trước codegenerator, làm brief/2–3silhouette nhỏ cho nhóm, chọn materialpalette và texeldensity; không bịa gameplay trongconcept.
3. Sảnxuất sourceeditable, mô-đun táisửdụng cho vậtliệu/rig/widgets. MỗiID giữsilhouette/chức năng riêng, khôngđổimàu làxong.
4. Staticgate: dimensions/alpha/UV/pivots/bones/keys/references/determinism/protectedhash. Artgate độc lập: hìnhdáng/chấtliệu/chuyểnđộng/nhậnbiết.
5. Nativegate: inventory/hand/world/motion/gui scales/sound đúng applicability; phảighi NOT_RUN khi khôngquan sát. Chụp cùngrevision, giữnegativeframes.
6. **Đề xuất** tốiđa2vòngsửa cómục tiêu/asset/batch. Sauđó đánhdấuissue/pending và quyếtđịnhhandoff khi cófailedattempt, khônglặpvôhạn. Giới hạnnày chưa làOwnerdecision mới.
7. Cậpnhậtper-ID4trục Gameplay / ArtAsset / Reliability / PlayerExperience; batch chỉxongkhi cácmandatorycriteria áp dụng đạt.

## 6. Xung đột thiết kế và công việc Owner

Không mở lại cácquyếtđịnh LastStand,38infusion,Lv100,loan,loot/25EXP,Fire-only,HoldG. Cần đồngbộ prose theo authority đãcó. Các thôngsốchưa khóa còn theo DOC-22/23/25: Awakening/Cost/Burden, ManualStancebinding, Chaosarmor+LastStandordering, arena timeout/wipe/insurance, cácrecipe/NPC/quest definitions. Chỉ trình khi feature đếnphase, không bắtOwner chốttoànbộđểsửaR3.

Owner cần review báo cáo và thứtựworkstream; duyệtmỹthuật khi cócandidate/ảnhthật; tựEULA nếu muốn gỡdeferredmultiplayer. Không cần muaPremium, không có mandatoryBlockbenchassignment mới. Không cần quyếtđịnhbalance mới để điềutraencoding/input/recovery/manifest.

## 7. Kế hoạch cân bằng công việc — chưa triển khai

| Đợt / workstream | Nội dung giới hạn | Phụ thuộc / tiêu chí thoát |
|---|---|---|
| A — Documentation & Acceptance | Chốtcurrentstatus; sửaencoding blocker theo semantic-preservingdiff; sửageneratorcurrentstates; đồngbộquyếtđịnhcũ và mirror | Ownerreview kếhoạch; staticchecks chạyhết, đủIDs/khôngfakeacceptance |
| B — Reliability & Testing | Input request/casttrace; finalsourceimpactmap; crasharoundrespawn và post-recoveryarrival; lifecycle loan/reward/receipt | A; exactrevision+hash, noP0/P1live blocker; cácdeferredgate rõ |
| C — Architecture & Framework | Ghi extensioncontracts event/handler/modifiers/transaction trướcconsumer; giữnguyêndesign và mộtwriter | Không xâyframeworktrống; codeR4 chỉsauOwner mởR4; throughput trướcR7 |
| D — Art & Asset Production | Auditcards tấtcảR3; saureview mộtboundedhorizontaltransformpass và bộmulti-view/motion/audio; tốiđa2vòngđềxuất | Btechnicalstable; giữART_PENDING nếu chưađạt, khôngcắtphầnmandatoryđểgọiFullR3 |
| E — Gameplay & Content | KếtthúcR3 normalplayerloop và per-IDacceptance; khiauthorizedR4 làm5mechanics; sauR5gates triểnkhai6–8batchschool vàfullR7/R8catalog | Không tựmởR4. Mỗibatch exactIDs/dependencies/gameplay+assets+tests đồngthời |

A/B ưu tiên hơn D; C chỉthiết kế đủđểconsumerđếnkhôngbịkẹt, khôngmởđợtframework kéo dài. Sauaudit khôngđổiđíchthành Spark Slash đẹpnhấtmod. Mỗi đợt review phải có deliverable hữu hạn; không hứa lịchngày khi chưa đo tốcđộbatch.

## 8. Bằng chứng kiểm thử và giới hạn

| Bằng chứng | Kết quả quan sát | Giới hạn |
|---|---|---|
| Existing unit XML |238tests/49suites,0fail/0error | Đọc lại artifact; chưa freshbuild trongaudit |
| Existing runtime XML |32GameTests ở lượt correction | Embeddedactors; không2clients, khôngfullart |
| Phoenix frozen recovery |23/23 +2faultprobes tại c45ff70, theo evidence trước | Không allfutureparticipants/powerloss |
| Onboarding frozen recovery |19/19 tại550eb04; rawhash/checkpoints giữ | Sau đó đổiJOIN/Burn/death; finalrevision/respawn gaps còn mở |
| Native composite report |8accepted/8release/4pulses,11captures | Mộtdevclient+integratedserver; anomalouscountchưa kếtluận; latestF5chưađủ |
| Authored asset validator chạy trongaudit |PASS,8particleframes | Staticcontracts,khôngart |
| Interface asset validator chạy trongaudit |PASS,66sprites/69localizedkeys,1625protectedunchanged | Không keyboard/motion/performanceacceptance |
| Governance validator chạy trongaudit |ERROR UnicodeDecodeError | Không phảiPASS; outputgovernance cũ không được gọi current |
| Mirrorhash mới |16/16identical | Không chứngminh cross-file semantics |
| Dedicated2clients |NOT_RUN / OWNER_DEFERRED_EULA | KhôngfakePASS |
| Official20players/100machines |DEFERRED_DEPENDENCY | Không benchmarkgiả |

Chưa đốisoát từngformula/từngIDthuộccácnhómfuture theo đủsemantic acceptance. Phầncònthiếu phải hoànthành trướckhiđóngaffecteddesigngate; không chuyển155/157fileindex thànhđãđọchết. Auditreport này đưa ra review hữuích ngay nhưng **full exhaustive audit acceptance vẫn OPEN**.

## 9. Điều kiện đóng R2/R3 và mở R4

**FullR2:** mandatoryfoundation regression ởrevisionđúng; livepersistenceguarantees đúngscope; dedicated2clientprotocol/privacy/lifecycle; performancegate phải đóng hoặc đượcOwner explicitlyreclassify theo actualdependency. Hiện giữPENDING, conditionalreadiness không phảiPASS.

**FullR3:** exactapprovedIDs cólogic/asset/integration; ordinaryinputloop khôngdebug; loan/reward/receipt/death/reconnect/restart/crash đúngrevision; inputcounterambiguity đãgiảithích; static/protectedchecks hoànthành; ownermodel/UV/motion/audio/UI review đúngmandatorycriteria; khôngplaceholder/ART_ACCEPTED tựgán. CácR2deferredgate vẫnhiểnthịrõ.

**R4:** cần Owner duyệtkếhoạchsauaudit và explicitmởphase; cácP0/P1liênquanR3/five-skillfoundation đãđóng; per-IDcontracts cho5mechanics; approvedfixture choUltimategating; carry-forwardart/MP/performance rõràng. NếuOwner cho phépconditionalstart vớiartgatecònmở, phảighi quyếtđịnhđó, khôngđổiFullR3thànhPASS. Audit này không mởR4.

## 10. Checkpoint và rollback

Trướcaudit: localHEAD5e070b5, remotesaufetch170d186, ahead5/behind0. Nămcommitlocal:335b1e5,550eb04,c3aaa28,5d7999c,5e070b5. Auditpreserves originals/docs/evidence bằngcommitcheckpoint, khôngsquash/rewrite/forcepush/mainmerge. Source/asset không sửa; untrackedrootarchive/logs/tooloutputkhôngliênquan khôngstage hàngloạt. Gitstatus/difftrướcaudit nằm trongevidencefolder.

Rollback code phải dùng reviewedrevert hoặc checkout riêng ởcheckpoint; khôngreset--hard workingtree. Với save, dùng matchingbinary+entiretestworldsnapshot: playerdata,modstate,journal,chunks cùngđiểm. Không chạybinarycũ lênsaveonboarding mới chỉvì schema vẫn221; không trộninventorymới/modstatecũ. Auditdocs cóthểrevert riêngcommitdocs, khônggỡcácproductionfix đãchạy. Evidence cũgiữnguyênhash, negativecasekhôngxóa.

## Follow-up correction and authorization - 2026-12-16

OAD-AUDIT-01 authorizes bounded R2/R3 implementation and the two-iteration art limit; the earlier pause/proposal wording is historical. SYS-03 root-cause correction: audit_remake.py already applies ContentStatus overrides, including Spark Slash. The claim above that no Spark override exists is withdrawn. The generated matrix was stale; UTF-8 failure blocked refresh, and the override still referenced the replaced fire_ribbon.png and global test totals. Encoding-only comment repair, per-ID evidence wording and four actual ribbon frame references restore scoped governance validation. This is not full content or art acceptance.

## Original-document reconciliation in progress

Latest Owner directive pauses new gameplay until recursive local reading, remote comparison and selective document synchronization. Local inventory now includes DOCX and ignored files, not only Markdown. Evidence: reaudit-evidence/document-source-review/local-inventory.json and docx-index.json. Extraction/indexing is not semantic reading. The full original GAMEPLAY_LORE_AND_SYSTEMS_REWORK.md.docx was read: it contains historical dual-axis/T1-T6 progression and reroll proposals, and no per-school probability table. These cannot overwrite later approved contracts. File01 section5.3 describes citizen ID/ATM/meridian_opening_pill/Skill1 onboarding, distinct from the approved temporary spear/spider slice. Full local review, remote comparison, synchronization and awakening provenance are still IN_PROGRESS; no claim that the reviewed Markdown search exhausts the design corpus. Do not ask Owner to reconstruct weights until source/history reconciliation is complete.


### Source reconciliation checkpoint - 2026-12-16

Fetched origin/remake/r2-foundation at 6f5889bfc9e939113a93f8c03623d0574047a0b1. Recursive comparison before this checkpoint: all1233 tracked docs paths exist remotely, no remote-only missing local paths;923 byte-identical,291 differing only CRLF/LF,19 substantive working changes.55 local-only files are backup/runtime evidence, not missing original design specifications. Detailed comparison and honest reading coverage remain in document-source-review; full semantic review is IN_PROGRESS.

Read the complete current File02,03,04,Decision Log and archived01-game-design-document.md in consecutive chunks, rereading truncated passages. File05 is being completed. Archive GDD sections13-15 explicitly label60/25/10/4/1 prototype weights for five rarity groups and20 rollable schools plus special schools; the archive excludes chaos from ordinary rolls. This is not a valid automatic mapping to current17schools/fourtiers. Git history of that original begins at baseline b7ccb36; no earlier transition commit exists for that path in the available repository history. This is not proof that no other source contains the missing decision.

File05 section4.2 Phoenix row still included Last Stand and unresolved eligible slots despite OAD-R2-01/02. Corrected both current mirrors using existing Owner decisions: Light -> Phoenix -> Vanilla Totem -> Death; main inventory/main hand/offhand eligible. No new balance decision.

Fourteen historical art-before witness files were accidentally ignored by unanchored run-directory patterns. Their existing provenance hashes match; the JSONs and screenshots were inspected. Restore only these named evidence files, preserving FAIL_COMBAT and visual-review-required statuses. baseline.zip and jfr-events.json remain local backup/profile material. Historical screenshots do not establish current art acceptance.

## Finite design knowledge intake — Owner review, 2026-12-17

OAD-DOC-SCOPE-01 supersedes earlier exhaustive evidence-audit prerequisites. Starting from2c09a3c, the retained ledger covers158 fully read Markdown documents,57 archived DOCX,7 read schemas with7 identical mirrors,981 read content rows and659 read asset rows. This is design-reading coverage, not an implementation or acceptance percentage. Current domain understanding and source lookup are recorded in the Master Index; grouped unresolved decisions are in the existing conflict register. No original design document is recorded unreadable. Generated evidence/logs/screenshots/scripts are explicitly deferred by purpose, not silently treated as read.

Outcome: **design intake UNDERSTOOD_WITH_OPEN_QUESTIONS, ready for Owner review**. There is sufficient design basis for bounded R2/R3 work using task-local documentation review. Do not resume production in this documentation-only batch. The immediate unresolved design input is the school-selection distribution for current17 schools/four tiers; count probabilities and old five-rarity prototypes do not supply it. Other equipment/economy/machine/arena/boss questions remain scoped to their future content batches. All current Full R2/R3 acceptance, multiplayer/EULA, performance and art gates remain independent and PENDING as applicable.

Inventory limitations: the existing981/659 projections omit explicit ranged structure/loot IDs and lore/quest/child references recorded in the ledger/register. Do not call either exhaustive or use missing rows to drop designed content. Source locator corrections, generic child status drift and exact future ID allocation are bounded follow-ups, not a new precondition to finishing intake. No gameplay, asset, registry/save/network ID or protected file was changed by this documentation closure.

Checkpoint base:2c09a3c. Changes for this closure are AGENTS.md, Master Index, this audit, conflict register, Decision Log and its mirror, scoped precedence notes in onboarding/first-playable/GUI documents, and the existing reading ledger. Use the documentation commit's actual hash/file list for rollback. Revert only that commit after checking later documentation dependencies; preserve unrelated dirty source/assets and all previous evidence. No reset/clean, main merge or force push.

Validation scope: governance was run in the existing dirty workspace (including the pre-existing modified validator/data), not a clean checkout of this documentation commit. It reports zero scoped errors,16 matching mirror pairs and1625 unchanged protected files. No build, runtime, multiplayer or art test was run for this documentation-only closure. Unstaged source/assets and generated inventories remain outside this checkpoint.
