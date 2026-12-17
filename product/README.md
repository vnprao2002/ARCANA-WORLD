# ARCANA WORLD product

**Paused checkpoint — 2026-12-18.** Owner requested a GitHub checkpoint. Latest full-catalog
execution work is uncompiled and not runtime-verified. Resume only after Owner instructs it.
See the paused checkpoint in docs/DEVELOPMENT_ROADMAP.md for exact integration gaps.

New Java21 / Minecraft1.21.1 Fabric project. Source and assets here are newly authored;
the former root project is not part of this build. Use this directory or explicit `-p`.

```powershell
$env:GRADLE_USER_HOME='D:\rpg-mod\product\.gradle-user'
.\gradlew.bat test build
.\tools\run_client.ps1
.\gradlew.bat runServer
```

Current scope is the full product, with the complete magic/combat group in progress.
Numeric programs exist for68 skills and a new runtime dispatches their distinct mechanics;
this is unfinished implementation, not proof of68 working skills. The new visual snapshot
packet still needs its client renderer. UI icons are not world VFX. Do not run a per-skill
acceptance loop; complete the group before the full validation campaign. Development runs
must mute Minecraft without changing system audio; the launcher defaults to the null backend.
Fire is explicit fixture data; no automatic school grant exists.

See [approved roadmap](../docs/DEVELOPMENT_ROADMAP.md) for scope and independent acceptance.
Build/unit success is separate from in-world combat, multiplayer, art and performance.
Dedicated server stops at the current EULA gate; no acceptance has been performed on the Owner's behalf.
