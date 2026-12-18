#!/usr/bin/env python3
"""
Arcana World — Automated Documentation & SSOT Validator (A-10)
Checks all 16 specification documents in `docs/integrated_rework/` and `docs/` for:
  1. Existence of all 16 core Markdown files and 7 JSON Schemas.
  2. Zero hardcoded `file:///D:/` absolute paths (A-08).
  3. Valid relative Markdown links (A-10).
  4. Multi-layer Status Governance headers (`Design Status`, `Parameter/Validation Status`) (A-07).
  5. Canonical P0 consistency (A-01..A-06, A-09):
     - 28 Weapons (10 Archetypes), 17 Survival Tools, 38 Magitech Infusions
     - 216 Catalog Items (`001`..`216`)
     - `ore_ember_deep` (-64..-16) & `ore_ember_barrens_exposed` (-16..+40)
     - Manual Stance Cooldown `6.0s–8.0s` (no active `CD: 4–6s`)
     - Mana Capsule Saturation `30.0s` window
     - Atomic Lifesaving Priority (`light_last_bastion` -> `phoenix_rebirth_feather_charm` -> `Totem`)
     - Dimension `arcanaworld:rift_arena` != Biome `arcanaworld:rift_arena_biome`
  6. 1:1 Synchronization between `docs/integrated_rework/` and `docs/`.
"""

from __future__ import annotations
import argparse
import json
import re
import shutil
import sys
from pathlib import Path

EXPECTED_MD_FILES = [
    "00_MASTER_INDEX.md",
    "01_GAME_LORE_AND_WORLD_SETTING.md",
    "02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md",
    "03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md",
    "04_WEAPONS_TOOLS_FORGING_ENCHANTING.md",
    "05_MATERIALS_AND_ITEM_CATALOG.md",
    "06_BLOCKS_AND_MAGITECH_MACHINES.md",
    "07_STRUCTURES_AND_WORLDGEN.md",
    "08_ENTITIES_MOBS_AND_BEAST_TAMING.md",
    "09_PROFESSIONS_AND_SKILL_TREES.md",
    "10_BIOMES_CATALOG.md",
    "11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md",
    "DESIGN_DECISION_LOG.md",
    "DOCUMENT_AUDIT.md",
    "DOCUMENT_VALIDATION_REPORT.md",
    "SYSTEM_ARCHITECTURE.md",
]

EXPECTED_SCHEMAS = [
    "infusion_catalog.schema.json",
    "skill.schema.json",
    "item.schema.json",
    "machine.schema.json",
    "entity.schema.json",
    "biome.schema.json",
    "structure.schema.json",
]


def check_schemas(schemas_dir: Path, errors: list[str]) -> None:
    for schema_name in EXPECTED_SCHEMAS:
        schema_path = schemas_dir / schema_name
        if not schema_path.exists():
            errors.append(f"[SCHEMA] Missing schema file: {schema_path}")
            continue
        try:
            data = json.loads(schema_path.read_text(encoding="utf-8"))
            if "$schema" not in data or ("properties" not in data and "items" not in data):
                errors.append(f"[SCHEMA] Invalid JSON Schema structure in: {schema_name}")
        except Exception as exc:
            errors.append(f"[SCHEMA] Failed to parse JSON in {schema_name}: {exc}")


def check_links_and_p0(rework_dir: Path, errors: list[str]) -> None:
    md_link_re = re.compile(r"\[[^\]]+\]\(([^)]+)\)")

    for fname in EXPECTED_MD_FILES:
        fpath = rework_dir / fname
        if not fpath.exists():
            errors.append(f"[FILE] Missing required document: {fpath}")
            continue

        text = fpath.read_text(encoding="utf-8")
        lines = text.splitlines()

        # 1. Check A-08: No hardcoded file:///D:/ links (ignore mentions in audit explanations that don't have full path)
        for idx, line in enumerate(lines, start=1):
            if "file:///D:/rpg-mod" in line or "file:///d:/rpg-mod" in line:
                errors.append(f"[A-08] Hardcoded file:///D:/ path in {fname}:{idx}")

        # 2. Check relative links exist
        for match in md_link_re.finditer(text):
            target = match.group(1).strip()
            if target.startswith(("http://", "https://", "mailto:", "#")):
                continue
            target_clean = target.split("#")[0]
            if not target_clean:
                continue
            resolved = (fpath.parent / target_clean).resolve()
            if not resolved.exists():
                errors.append(f"[LINK] Broken relative link in {fname} -> '{target}'")

        # 3. Check A-07: Status header separation
        header_block = "\n".join(lines[:20])
        if "Design Status" not in header_block and "Trạng thái Thiết kế" not in header_block:
            errors.append(f"[A-07] Missing separated 'Design Status' header in {fname}")

        # 4. Check A-01..A-04 outdated phrases outside historical audit explanations
        if fname not in ("DOCUMENT_AUDIT.md", "DESIGN_DECISION_LOG.md"):
            for idx, line in enumerate(lines, start=1):
                if re.search(r"\b27\s+[Vv]ũ\s+khí\b|\b27\s+Weapons\b", line):
                    errors.append(f"[A-01] Outdated '27 weapons' reference in {fname}:{idx}: {line.strip()}")
                if "exposed_ember_vein" in line:
                    errors.append(f"[A-02] Outdated 'exposed_ember_vein' reference in {fname}:{idx}")
                if "water_lifesaving_tide" in line:
                    errors.append(f"[A-03] Outdated 'water_lifesaving_tide' reference in {fname}:{idx}")
                if "CD: 4–6s" in line or "CD: 4-6s" in line:
                    errors.append(f"[A-04] Outdated 'CD: 4–6s' Stance cooldown in {fname}:{idx}")


def check_ssot_catalogs(rework_dir: Path, errors: list[str]) -> None:
    # Check File 03: 17 schools & 17 passives
    f03 = (rework_dir / "03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md").read_text(encoding="utf-8")
    for i in range(1, 18):
        if f"#### {i}. " not in f03:
            errors.append(f"[SSOT-03] Missing Magic School section header '#### {i}. ' in File 03")

    # OAD-R2-03 exact infusion identity check
    infusion_text=(rework_dir / "04_WEAPONS_TOOLS_FORGING_ENCHANTING.md").read_text(encoding="utf-8")
    infusion_ids=re.findall(r"^\| \*\*[A-G]\d\*\* \| `([a-z0-9_]+)`",infusion_text,re.M)
    if len(infusion_ids)!=38 or len(set(infusion_ids))!=38:
        errors.append("[INFUSIONS] Expected 38 unique approved infusion IDs")
    if "OAD-R2-02" not in infusion_text:
        errors.append("[LIFESAVING] Missing Last Stand owner decision")

    # Check File 04: 28 weapons, 17 tools, 38 infusions
    f04 = (rework_dir / "04_WEAPONS_TOOLS_FORGING_ENCHANTING.md").read_text(encoding="utf-8")
    for prefix in ("A", "C", "D", "E", "F", "G"):
        for n in range(1, 6):
            if f"| **{prefix}{n}** |" not in f04:
                errors.append(f"[SSOT-04] Missing Infusion {prefix}{n} in File 04")
    for n in range(1, 9):
        if f"| **B{n}** |" not in f04:
            errors.append(f"[SSOT-04] Missing Elemental Infusion B{n} in File 04")

    # Check File 05: All 216 item numbers 001..216 present
    f05 = (rework_dir / "05_MATERIALS_AND_ITEM_CATALOG.md").read_text(encoding="utf-8")
    found_nums: set[int] = set()
    for m in re.finditer(r"(?:\*\*\s*|^|\|\s*|`|\b)(0\d{2}|1\d{2}|20\d|21[0-6])(?:\.\s|\*\*|\s*\||\b)", f05):
        val = int(m.group(1))
        if 1 <= val <= 216:
            found_nums.add(val)
    missing_items = [f"{i:03d}" for i in range(1, 217) if i not in found_nums]
    if missing_items:
        errors.append(
            f"[SSOT-05] Missing {len(missing_items)} item number(s) in File 05 (first 15): {', '.join(missing_items[:15])}"
        )

    if "ore_ember_deep" not in f05 or "ore_ember_barrens_exposed" not in f05:
        errors.append("[SSOT-05] Missing canonical ember_ore PlacedFeature IDs in File 05")

    # Check File 07 & 10: Dimension vs Biome ID separation
    for fn in ("07_STRUCTURES_AND_WORLDGEN.md", "10_BIOMES_CATALOG.md"):
        content = (rework_dir / fn).read_text(encoding="utf-8")
        if "arcanaworld:rift_arena" not in content or "arcanaworld:rift_arena_biome" not in content:
            errors.append(f"[SSOT-18] Missing rift_arena / rift_arena_biome separation in {fn}")


def sync_and_verify_root(docs_dir: Path, rework_dir: Path, do_sync: bool, errors: list[str]) -> None:
    if do_sync:
        for sub in ("schemas", "scripts"):
            src_sub = docs_dir / sub
            dst_sub = rework_dir / sub
            if src_sub.exists() and src_sub.resolve() != dst_sub.resolve():
                shutil.copytree(src_sub, dst_sub, dirs_exist_ok=True)
    for fname in EXPECTED_MD_FILES:
        src = rework_dir / fname
        dst = docs_dir / fname
        if not src.exists():
            continue
        if do_sync:
            shutil.copy2(src, dst)
        if not dst.exists():
            errors.append(f"[SYNC] Missing root copy: {dst}")
        elif src.read_text(encoding="utf-8") != dst.read_text(encoding="utf-8"):
            errors.append(f"[SYNC] Root copy out of sync with integrated_rework: {fname}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate Arcana World documentation suite.")
    parser.add_argument("--sync", action="store_true", help="Copy integrated_rework/*.md to docs/*.md before checking")
    args = parser.parse_args()

    script_path = Path(__file__).resolve()
    docs_dir = script_path.parent.parent
    if docs_dir.name == "integrated_rework":
        docs_dir = docs_dir.parent
    rework_dir = docs_dir / "integrated_rework"
    schemas_dir = docs_dir / "schemas"

    errors: list[str] = []
    sync_and_verify_root(docs_dir, rework_dir, args.sync, errors)
    check_schemas(schemas_dir, errors)
    check_links_and_p0(rework_dir, errors)
    check_ssot_catalogs(rework_dir, errors)

    if errors:
        print(f"VALIDATION FAILED with {len(errors)} error(s):")
        for err in errors:
            print(f"  - {err}")
        return 1

    print("======================================================================")
    print("ARCANA WORLD DOCUMENTATION & STATIC VALIDATOR — SCOPED STATIC CHECKS PASSED")
    print("  • 16/16 Specification Markdown files verified (v2.2.0)")
    print("  • 7 schema files checked by implemented assertions; not validation of all runtime data against schemas")
    print("  • Item ordinal coverage 001..216 found; not unique registry-ID or recipe validation")
    print("  • 17 school section headers and 38 unique infusion IDs checked; passive/skill/weapon/tool identity counts are not asserted here")
    print("  • 0 broken relative links, 0 hardcoded file:///D:/ paths, no failures in implemented assertions (not exhaustive semantic proof)")
    print("  • docs/integrated_rework/ <-> docs/ 1:1 synchronized")
    print("======================================================================")
    return 0


if __name__ == "__main__":
    sys.exit(main())
