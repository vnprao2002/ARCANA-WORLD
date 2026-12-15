# R2 — Open integration gates

Các quyết định cha OAD-R1A01..08 và OAD-R2-01 không bị mở lại. Bảng này chỉ ghi những phần chưa đủ điều kiện nghiệm thu.

| Gate | Evidence / nguồn | Chặn | Bước tiếp theo |
|---|---|---|---|
| REC-31 LAST-STAND-TRIGGER | File04 infusionC5: dưới20%HP→shield15%MaxHP/4s/ICD180s; rescuechain đặt source2 tại fatal boundary | LastStandliveintegration R2C | Owner chốt shieldthreshold và fatal-survival relationship; typedinfusioncomponent trước cấp effect |
| MP-R2 | GameTestembeddedplayers khác2clients thật | FullR2acceptance | Dedicatedserver+2clients handshake/reload/reconnect/dimension |
| NET-R2 | Hello/boundedintent/publiccatalog/stateDelta/eventmetadata đã có wire; chưa2clientvalidation,renderergeometry chưamap | FullR2Dacceptance | Exercise realclients/reload/reconnect và shape/eventhandlerR4 |
| SAVE-R2 | Logicaltick JSON/NBTroundtrip và TestServer loadsave; chưa systematiccrash/corruptionrecovery | FullR2Bacceptance | Processrestarttest+củngcốquarantine/savefailurefixture |
| SKILL-MAP | Raw68JSON giữnguyên,UNMAPPEDexecution | R4/R6skillacceptance | Review5mechanisms rồi63; rejectmissinghandler |
| CONFIG-R2 | Awakening/burden chưa onboardingreader; configlegacy có tênTBDkhôngđúngbaseline | R3 | Dùngconfig/JSONđúngDecisionLog,khôngcopylegacydefaults |
| PERF-R2 | Foundationtickcounters cómẫu,max cóthể>3.50ms; tải20/100chưa có | Performanceacceptance | Đo workloadđúng vàframe metrics; khônginfer từmean/harness |
| PHX-SLOT | Owner duyệt inventory/hands OAD-R2-01 | Đãđóngthiếtkế | Runtime6tests xácnhận cụthể,khôngscanarmor/accessory |
| ARENA/BEAST | R1Btimeout/wipe/insurance/reward/recall | R8 | Quyếtđịnh theo contract trước code |

LastStand không được suy ra thành giữ1HP chỉ vì legacyresolver làm vậy. Khi chưa chốt, remake không cấp LastStand qua displayname và không claim đủ4nguồn live. Phoenix hiện hợp lệ maininventory/offhand,consume1successful only; giữ cooldownriêng900s/grace200ticks.
