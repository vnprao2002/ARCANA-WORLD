# Implementation Changelog

## 2026-10-30 — Water and catalog pass

- Added the full 24-entry Water skill catalog and Water-specific behavior dispatch.
- Added persistent/synchronized Flow (0–100), slow idle decay, Soaked debuff package, and Flow-consuming Torrential Overload.
- Added Water server accents and client-side translucent water sequence rendering for cast, travel, active-zone and impact phases.
- Added 98 catalog-backed 2D items with real PNG assets and item model JSON files; unmatched/JPEG-only entries remain audit-only.
- Added asset manifest, master catalog audit, summon-model exclusions, and Water implementation documentation.
- Preserved Fire behavior and existing loadout/cooldown/mana systems; the legacy `water_bolt` ID resolves to `water_jet` for compatibility.

## Verification

- `gradlew.bat build` — **SUCCESS**.
- In-game VFX quality, item-model appearance, and multiplayer behavior still require runtime verification.
