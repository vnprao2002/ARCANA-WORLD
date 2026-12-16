# GUI screen manifest

Every surface below remains ART_REVIEW_PENDING. R3 and Full R2 acceptance remain PENDING; a successful capture is not full gameplay or art acceptance.

| Surface | Current implementation | Evidence and limitations |
|---|---|---|
| Title-screen catalog entry | InterfaceClient, remake profile only | Opens read-only catalog. No unlock or equip mutation. |
| Skill library | SkillLibraryPreviewScreen | Separate school glyphs, tier-ordered cards, scrollable detail panel and five slots. Actual stats require server catalog; disconnected values are `--`. |
| Components | Removed from the player-facing library | QA sprites are retained in the atlas. Further widget demonstrations belong only in the optional validation mod. |
| Mana / cooldown HUD | CombatHud, called by CombatControls | Single owner-state display; five positions, in-slot cooldown mask/count. Vanilla HUD is preserved. Actual integrated gameplay captures exist; art acceptance is open. |
| Registration / onboarding | RegistrationScreen + RegistrationOfficialEntity | Approved custom identity and own model/GUI. Actual registration, loan, combat, loot collection and restart path validated in one development client. Typography/art need review. |
| Inventory / machines / economy | No new production screens in this iteration | Roadmap scope retained. The library does not certify future content. |

## Reproduction and evidence

Run `runInterfaceValidationClient -Parcanaworld_interface_validation=true --offline --no-daemon` with Java 21. The optional validation mod saves actual Minecraft framebuffer images for GUI scales 1/2/3/4/Auto, an 854x480 window at scale 2 and three baked-model inspection screens, then Vietnamese resource reload and a small-window scrolled detail view (eleven cases total). See `run-interface-validation/interface-validation.json` for actual scale and dimensions. The inspection screens do not prove entity AI, world animation or weapon hand transforms.

Run `runPlayableValidationClient -Parcanaworld_interface_validation=true --offline --no-daemon` for a disposable Survival world and actual client/server input paths. Retained evidence: `gui-evidence/playable_normal_entrypoints/`. It validated three accepted Spark Slash releases, first victory, canonical loot, pending25 EXP, loan revocation and integrated-server restart with the same NPC UUID. This is one client plus an integrated server, automated input, not physical keyboard testing, dedicated TCP multiplayer, official account authentication or crash consistency.

Before-art provenance is `gui-evidence/art_before/provenance.json`. Do not confuse nearest-neighbor atlas previews with runtime images or mix screenshots from different attempts. One earlier run failed combat and another timed out at handshake; both remain evidence. The subsequent successful run does not establish that intermittent connection failure is fixed.

## Still required

- Final art/transform review; refined UI/UV and English/Vietnamese reload captures are retained in gui-evidence/interface_refined/.
- English/Vietnamese layouts, narrow detail scrolling, keyboard narration/focus, tooltip boundaries and resource reload.
- First/third-person, ground and item-frame spear transforms; spider movement, attack, acid/leap and death; NPC interaction motion.
- Independent per-ID art review. No placeholder or weak asset can be accepted from tests alone.

Dedicated multiplayer remains Owner-deferred while EULA is false. No EULA acceptance is performed by these tasks.

## Rollback

Revert isolated presentation/resource/source changes together, keeping generated atlas UV coordinates matched to the PNG. Do not remove unrelated persistence work, approved Owner decisions or pre-existing untracked asset/archive/staging directories. No protected assets, registry IDs, persistent keys or protocol IDs are renamed for this UI rework.
