package com.arcanaworld;

import com.arcanaworld.component.DualGateValidator;
import com.arcanaworld.server.WeaponSpecialEngine;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class OptP3AndP4Test {

    @Test
    void testAll68SkillIconsAre32x32TransparentSilhouettes() throws IOException {
        Path skillsDataRoot = Paths.get("src/main/resources/data/arcanaworld/skills");
        Path iconsRoot = Paths.get("src/main/resources/assets/arcanaworld/textures/gui/skills");
        assertTrue(Files.isDirectory(skillsDataRoot), "Canonical skills data directory must exist");
        assertTrue(Files.isDirectory(iconsRoot), "Skill icons directory must exist");

        List<Path> canonicalJsons;
        try (Stream<Path> walk = Files.walk(skillsDataRoot)) {
            canonicalJsons = walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")).toList();
        }
        assertEquals(68, canonicalJsons.size(), "Must have 68 canonical skill JSONs");

        for (Path jsonPath : canonicalJsons) {
            Path rel = skillsDataRoot.relativize(jsonPath);
            String pngRel = rel.toString().replace(".json", ".png");
            Path png = iconsRoot.resolve(pngRel);
            assertTrue(Files.exists(png), "Canonical skill icon PNG must exist: " + png);

            BufferedImage img = ImageIO.read(png.toFile());
            assertNotNull(img, "Could not read PNG: " + png);
            assertEquals(32, img.getWidth(), "Icon width must be 32: " + png);
            assertEquals(32, img.getHeight(), "Icon height must be 32: " + png);

            // Verify transparent silhouette background (corners alpha == 0)
            int[][] corners = {{0, 0}, {31, 0}, {0, 31}, {31, 31}};
            for (int[] c : corners) {
                int alpha = (img.getRGB(c[0], c[1]) >>> 24) & 0xFF;
                assertEquals(0, alpha, "Corner (" + c[0] + "," + c[1] + ") must be transparent in " + png);
            }
        }
    }

    @Test
    void testWeaponSpecialResolvesAll10ArchetypesAndEnforcesCoreRealm4() {
        Set<WeaponSpecialEngine.WeaponArchetype> seen = EnumSet.noneOf(WeaponSpecialEngine.WeaponArchetype.class);
        seen.add(WeaponSpecialEngine.resolveArchetype("ember_twin_daggers"));
        seen.add(WeaponSpecialEngine.resolveArchetype("titan_greatsword"));
        seen.add(WeaponSpecialEngine.resolveArchetype("gale_spear"));
        seen.add(WeaponSpecialEngine.resolveArchetype("arcane_sniper_rifle"));
        seen.add(WeaponSpecialEngine.resolveArchetype("magitech_scatter_shotgun"));
        seen.add(WeaponSpecialEngine.resolveArchetype("aegis_counter_shield"));
        seen.add(WeaponSpecialEngine.resolveArchetype("phantom_chakram"));
        seen.add(WeaponSpecialEngine.resolveArchetype("graviton_flail"));
        seen.add(WeaponSpecialEngine.resolveArchetype("beast_capture_net"));
        seen.add(WeaponSpecialEngine.resolveArchetype("sound_resonance_tuning_blade"));

        assertEquals(10, seen.size(), "All 10 Weapon Archetypes must be resolvable");
        assertFalse(DualGateValidator.isSlotUnlockedByCoreRealm(DualGateValidator.WEAPON_SKILL_SLOT, 3));
        assertTrue(DualGateValidator.isSlotUnlockedByCoreRealm(DualGateValidator.WEAPON_SKILL_SLOT, 4));
    }
}
