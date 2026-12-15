package tools;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pure Java pixel-art generator for:
 * 1. All 68 canonical skill icons (32x32 RGBA) at textures/gui/skills/<school>/<skill_id>.png
 * 2. Compact per-school VFX ring & ribbon textures + replacement for oversized water textures.
 */
public class GenerateCanonicalAssets {

    private static final String SKILLS_ROOT = "src/main/resources/assets/arcanaworld/textures/gui/skills";
    private static final String VFX_ROOT = "src/main/resources/assets/arcanaworld/textures/vfx";

    private record Palette(int dark, int mid, int bright, int accent) {}

    private static final Map<String, Palette> PALETTES = new LinkedHashMap<>();
    static {
        PALETTES.put("fire",      new Palette(0xFF4A0A04, 0xFFE8410C, 0xFFFFB830, 0xFFFFFFFF));
        PALETTES.put("water",     new Palette(0xFF0A244D, 0xFF1E78D6, 0xFF5CE1FF, 0xFFE6FCFF));
        PALETTES.put("earth",     new Palette(0xFF2B1D12, 0xFF7D5836, 0xFFD4A754, 0xFFFFE082));
        PALETTES.put("wind",      new Palette(0xFF10382C, 0xFF39B88D, 0xFF9DFCE0, 0xFFFFFFFF));
        PALETTES.put("plant",     new Palette(0xFF123015, 0xFF359E3F, 0xFF91F26B, 0xFFE9FFB8));
        PALETTES.put("lightning", new Palette(0xFF11234A, 0xFF2694FF, 0xFF8CEBFF, 0xFFFFF799));
        PALETTES.put("ice",       new Palette(0xFF153459, 0xFF54B6F2, 0xFFB8EEFF, 0xFFFFFFFF));
        PALETTES.put("metal",     new Palette(0xFF2B313B, 0xFF7E8B9E, 0xFFD5E0F0, 0xFFFFD36A));
        PALETTES.put("poison",    new Palette(0xFF1E2E0D, 0xFF5EC425, 0xFFAEFF4A, 0xFFD06BFF));
        PALETTES.put("light",     new Palette(0xFF5C420A, 0xFFE5B32E, 0xFFFFEB85, 0xFFFFFFFF));
        PALETTES.put("shadow",    new Palette(0xFF12081F, 0xFF522085, 0xFFB36BFF, 0xFFEAD4FF));
        PALETTES.put("sound",     new Palette(0xFF15294A, 0xFF479EFF, 0xFFADDBFF, 0xFFE49EFF));
        PALETTES.put("blood",     new Palette(0xFF38040B, 0xFFB81427, 0xFFFF4D5E, 0xFFFFC2C7));
        PALETTES.put("gravity",   new Palette(0xFF16082E, 0xFF6624B8, 0xFFC76BFF, 0xFFF2D4FF));
        PALETTES.put("spatial",   new Palette(0xFF0B1C42, 0xFF2F72E8, 0xFF82C4FF, 0xFFD59EFF));
        PALETTES.put("chrono",    new Palette(0xFF42310E, 0xFFD4A338, 0xFF66F2E0, 0xFFFFFFFF));
        PALETTES.put("chaos",     new Palette(0xFF2A072E, 0xFFD1288E, 0xFF9C5CFF, 0xFFFFB8EC));
    }

    private static final Map<String, String[]> CANONICAL_SKILLS = new LinkedHashMap<>();
    static {
        CANONICAL_SKILLS.put("fire",      new String[]{"fire_spark_slash", "fire_thermal_vortex", "fire_serpent_surge", "fire_meteor_cataclysm"});
        CANONICAL_SKILLS.put("water",     new String[]{"water_jet_needle", "water_bubble_prison", "water_tidal_wave", "water_leviathan_maelstrom"});
        CANONICAL_SKILLS.put("earth",     new String[]{"earth_pebble_burst", "earth_bulwark_wall", "earth_spike_line", "earth_continental_fracture"});
        CANONICAL_SKILLS.put("wind",      new String[]{"wind_razor_blade", "wind_slipstream_dash", "wind_typhoon_vortex", "wind_vacuum_tempest"});
        CANONICAL_SKILLS.put("plant",     new String[]{"plant_thorn_dart", "plant_grasping_roots", "plant_bramble_patch", "plant_primeval_grove"});
        CANONICAL_SKILLS.put("lightning", new String[]{"lightning_jolt", "lightning_flash_step", "lightning_pylon_array", "lightning_thunder_lance"});
        CANONICAL_SKILLS.put("ice",       new String[]{"ice_shard_flurry", "ice_glacial_wall", "ice_blizzard_nova", "ice_absolute_zero"});
        CANONICAL_SKILLS.put("metal",     new String[]{"metal_shrapnel_needle", "metal_magnetic_grasp", "metal_sword_storm", "metal_colossus_aegis"});
        CANONICAL_SKILLS.put("poison",    new String[]{"poison_acid_spit", "poison_miasma_veil", "poison_epidemic_burst", "poison_plague_deluge"});
        CANONICAL_SKILLS.put("light",     new String[]{"light_beam_lance", "light_purifying_bloom", "light_solar_flare", "light_divine_retribution"});
        CANONICAL_SKILLS.put("shadow",    new String[]{"shadow_dagger_strike", "shadow_grave_grasp", "shadow_mirage_slash", "shadow_eclipse_annihilation"});
        CANONICAL_SKILLS.put("sound",     new String[]{"sound_ripple_dart", "sound_barrier_wall", "sound_resonance_shatter", "sound_cacophony_ruin"});
        CANONICAL_SKILLS.put("blood",     new String[]{"blood_spike_lance", "blood_tether_curse", "blood_boiling_surge", "blood_crimson_dragon"});
        CANONICAL_SKILLS.put("gravity",   new String[]{"gravity_pulse_blast", "gravity_zero_field", "gravity_singularity_pull", "gravity_event_horizon"});
        CANONICAL_SKILLS.put("spatial",   new String[]{"spatial_rift_blade", "spatial_swap_matrix", "spatial_gate_barrage", "spatial_reality_severance"});
        CANONICAL_SKILLS.put("chrono",    new String[]{"chrono_velocity_arrow", "chrono_deceleration_zone", "chrono_paradox_reversal", "chrono_absolute_stasis"});
        CANONICAL_SKILLS.put("chaos",     new String[]{"chaos_entropy_bolt", "chaos_rift_trap", "chaos_entropy_nova", "chaos_genesis_collapse"});
    }

    public static void main(String[] args) throws IOException {
        // 1. Replace oversized water VFX textures (2.2MB / 1.0MB -> < 5KB crisp pixel-art)
        save(generateVfxRing(128, PALETTES.get("water")), new File(VFX_ROOT, "water/water_formation_runes.png"));
        save(generateVfxRibbon(64, PALETTES.get("water")), new File(VFX_ROOT, "water/water_ribbon.png"));

        // 2. Generate compact per-school VFX ring & ribbon textures + all 68 skill icons
        for (var entry : CANONICAL_SKILLS.entrySet()) {
            String school = entry.getKey();
            Palette pal = PALETTES.get(school);
            String[] skills = entry.getValue();

            if (!"fire".equals(school) && !"water".equals(school)) {
                save(generateVfxRing(64, pal), new File(VFX_ROOT + "/" + school, "ring.png"));
                save(generateVfxRibbon(64, pal), new File(VFX_ROOT + "/" + school, "ribbon.png"));
            }

            for (int slot = 0; slot < skills.length; slot++) {
                BufferedImage icon = generateSkillIcon(school, skills[slot], slot, pal);
                save(icon, new File(SKILLS_ROOT + "/" + school, skills[slot] + ".png"));
            }
        }
        System.out.println("Generated 68 canonical skill icons and compact VFX textures successfully.");
    }

    private static BufferedImage generateSkillIcon(String school, String skillId, int slot, Palette pal) {
        BufferedImage silhouette = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);

        // Draw unique iconic silhouette on pure transparent background (alpha = 0)
        switch (skillId) {
            // --- FIRE ---
            case "fire_spark_slash" -> drawCrescentArc(silhouette, 16, 16, 10, -0.8, 1.4, pal);
            case "fire_thermal_vortex" -> drawSpiralVortex(silhouette, 16, 16, 11, pal);
            case "fire_serpent_surge" -> drawSerpentCoil(silhouette, pal);
            case "fire_meteor_cataclysm" -> drawMeteorImpact(silhouette, pal);
            // --- WATER ---
            case "water_jet_needle" -> drawTripleSpears(silhouette, pal);
            case "water_bubble_prison" -> drawOrbCage(silhouette, pal);
            case "water_tidal_wave" -> drawCrestingWave(silhouette, pal);
            case "water_leviathan_maelstrom" -> drawSpiralVortex(silhouette, 16, 16, 12, pal);
            // --- EARTH ---
            case "earth_pebble_burst" -> drawScatteredShards(silhouette, pal);
            case "earth_bulwark_wall" -> drawStoneWall(silhouette, pal);
            case "earth_spike_line" -> drawSpikeRow(silhouette, pal);
            case "earth_continental_fracture" -> drawFissureCracks(silhouette, pal);
            // --- WIND ---
            case "wind_razor_blade" -> drawTwinCrescents(silhouette, pal);
            case "wind_slipstream_dash" -> drawChevrons(silhouette, pal);
            case "wind_typhoon_vortex" -> drawMultiVortex(silhouette, pal);
            case "wind_vacuum_tempest" -> drawHexCage(silhouette, pal);
            // --- PLANT ---
            case "plant_thorn_dart" -> drawSingleSpear(silhouette, pal);
            case "plant_grasping_roots" -> drawCoilingVines(silhouette, pal);
            case "plant_bramble_patch" -> drawThornWeb(silhouette, pal);
            case "plant_primeval_grove" -> drawWorldTree(silhouette, pal);
            // --- LIGHTNING ---
            case "lightning_jolt" -> drawLightningBolt(silhouette, pal);
            case "lightning_flash_step" -> drawChevrons(silhouette, pal);
            case "lightning_pylon_array" -> drawFourPylons(silhouette, pal);
            case "lightning_thunder_lance" -> drawSkySpear(silhouette, pal);
            // --- ICE ---
            case "ice_shard_flurry" -> drawTripleSpears(silhouette, pal);
            case "ice_glacial_wall" -> drawStoneWall(silhouette, pal);
            case "ice_blizzard_nova" -> drawSnowflakeRing(silhouette, pal);
            case "ice_absolute_zero" -> drawSixPointCrystal(silhouette, pal);
            // --- METAL ---
            case "metal_shrapnel_needle" -> drawSingleSpear(silhouette, pal);
            case "metal_magnetic_grasp" -> drawMagnetArcs(silhouette, pal);
            case "metal_sword_storm" -> drawSwordRing(silhouette, pal);
            case "metal_colossus_aegis" -> drawGreatswordShield(silhouette, pal);
            // --- POISON ---
            case "poison_acid_spit" -> drawDropletBurst(silhouette, pal);
            case "poison_miasma_veil" -> drawCloudBillow(silhouette, pal);
            case "poison_epidemic_burst" -> drawBurstCore(silhouette, pal);
            case "poison_plague_deluge" -> drawRainCanopy(silhouette, pal);
            // --- LIGHT ---
            case "light_beam_lance" -> drawLaserBeam(silhouette, pal);
            case "light_purifying_bloom" -> drawLotusBloom(silhouette, pal);
            case "light_solar_flare" -> drawSunCorona(silhouette, pal);
            case "light_divine_retribution" -> drawSkyPillar(silhouette, pal);
            // --- SHADOW ---
            case "shadow_dagger_strike" -> drawCrescentArc(silhouette, 16, 16, 9, 0.2, 2.5, pal);
            case "shadow_grave_grasp" -> drawCoilingVines(silhouette, pal);
            case "shadow_mirage_slash" -> drawTripleSlash(silhouette, pal);
            case "shadow_eclipse_annihilation" -> drawEclipseSlashes(silhouette, pal);
            // --- SOUND ---
            case "sound_ripple_dart" -> drawConeRipples(silhouette, pal);
            case "sound_barrier_wall" -> drawHexCage(silhouette, pal);
            case "sound_resonance_shatter" -> drawConcentricRings(silhouette, pal);
            case "sound_cacophony_ruin" -> drawBurstCore(silhouette, pal);
            // --- BLOOD ---
            case "blood_spike_lance" -> drawSingleSpear(silhouette, pal);
            case "blood_tether_curse" -> drawTetherLink(silhouette, pal);
            case "blood_boiling_surge" -> drawGeyser(silhouette, pal);
            case "blood_crimson_dragon" -> drawSerpentCoil(silhouette, pal);
            // --- GRAVITY ---
            case "gravity_pulse_blast" -> drawConeRipples(silhouette, pal);
            case "gravity_zero_field" -> drawOrbCage(silhouette, pal);
            case "gravity_singularity_pull" -> drawSpiralVortex(silhouette, 16, 16, 10, pal);
            case "gravity_event_horizon" -> drawBlackHoleDisc(silhouette, pal);
            // --- SPATIAL ---
            case "spatial_rift_blade" -> drawDiagonalTear(silhouette, pal);
            case "spatial_swap_matrix" -> drawTwinCubes(silhouette, pal);
            case "spatial_gate_barrage" -> drawGateArc(silhouette, pal);
            case "spatial_reality_severance" -> drawWorldSever(silhouette, pal);
            // --- CHRONO ---
            case "chrono_velocity_arrow" -> drawSingleSpear(silhouette, pal);
            case "chrono_deceleration_zone" -> drawClockGear(silhouette, pal);
            case "chrono_paradox_reversal" -> drawHourglass(silhouette, pal);
            case "chrono_absolute_stasis" -> drawAstrolabe(silhouette, pal);
            // --- CHAOS ---
            case "chaos_entropy_bolt" -> drawLightningBolt(silhouette, pal);
            case "chaos_rift_trap" -> drawFissureCracks(silhouette, pal);
            case "chaos_entropy_nova" -> drawBurstCore(silhouette, pal);
            case "chaos_genesis_collapse" -> drawChaosPrism(silhouette, pal);
            default -> drawBurstCore(silhouette, pal);
        }

        // Compose final 32x32 Transparent Silhouette (alpha = 0 background, 1px dark outline, Ultimate radial halo)
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        if (slot == 3) {
            int haloBase = (pal.accent & 0x00FFFFFF);
            for (int y = 2; y < 30; y++) {
                for (int x = 2; x < 30; x++) {
                    double d = Math.hypot(x - 15.5, y - 15.5);
                    if (d >= 10.5 && d <= 13.8) {
                        int a = (int) Math.round(78.0 * (1.0 - Math.abs(d - 12.1) / 1.8));
                        if (a > 8) {
                            img.setRGB(x, y, (a << 24) | haloBase);
                        }
                    }
                }
            }
        }

        int outlineColor = (pal.dark & 0x00FFFFFF) | 0xFF000000;
        for (int y = 1; y < 31; y++) {
            for (int x = 1; x < 31; x++) {
                int argb = silhouette.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 0) {
                    img.setRGB(x, y, argb);
                } else if (hasOpaqueNeighbor(silhouette, x, y)) {
                    img.setRGB(x, y, outlineColor);
                }
            }
        }
        return img;
    }

    private static boolean hasOpaqueNeighbor(BufferedImage src, int x, int y) {
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : dirs) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (nx >= 0 && nx < 32 && ny >= 0 && ny < 32) {
                if (((src.getRGB(nx, ny) >>> 24) & 0xFF) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    // --- Pixel-Art Icon Shape Primitives ---
    private static void plot(BufferedImage img, int x, int y, int argb) {
        if (x >= 3 && x <= 28 && y >= 3 && y <= 28) {
            img.setRGB(x, y, argb);
        }
    }

    private static void drawLine(BufferedImage img, int x0, int y0, int x1, int y1, int col) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        if (steps == 0) { plot(img, x0, y0, col); return; }
        for (int i = 0; i <= steps; i++) {
            int x = x0 + Math.round((x1 - x0) * (float) i / steps);
            int y = y0 + Math.round((y1 - y0) * (float) i / steps);
            plot(img, x, y, col);
        }
    }

    private static void drawCircle(BufferedImage img, int cx, int cy, int r, int col, boolean fill) {
        for (int y = -r; y <= r; y++) {
            for (int x = -r; x <= r; x++) {
                int d2 = x * x + y * y;
                if (fill ? d2 <= r * r : (d2 <= r * r && d2 >= (r - 1) * (r - 1))) {
                    plot(img, cx + x, cy + y, col);
                }
            }
        }
    }

    private static void drawCrescentArc(BufferedImage img, int cx, int cy, int r, double a0, double a1, Palette p) {
        for (int i = 0; i <= 40; i++) {
            double a = a0 + (a1 - a0) * i / 40.0;
            int ox = (int) Math.round(cx + Math.cos(a) * r);
            int oy = (int) Math.round(cy + Math.sin(a) * r);
            int ix = (int) Math.round(cx + Math.cos(a) * (r - 3));
            int iy = (int) Math.round(cy + Math.sin(a) * (r - 3));
            drawLine(img, ix, iy, ox, oy, p.mid);
            plot(img, ox, oy, p.accent);
        }
    }

    private static void drawTwinCrescents(BufferedImage img, Palette p) {
        drawCrescentArc(img, 14, 15, 9, -2.2, 0.4, p);
        drawCrescentArc(img, 18, 17, 9, 0.9, 3.5, p);
    }

    private static void drawSpiralVortex(BufferedImage img, int cx, int cy, int maxR, Palette p) {
        for (int i = 0; i < 65; i++) {
            double t = i / 65.0;
            double ang = t * Math.PI * 4.2;
            double r = maxR * (1.0 - t * 0.85);
            int x = (int) Math.round(cx + Math.cos(ang) * r);
            int y = (int) Math.round(cy + Math.sin(ang) * r);
            plot(img, x, y, t > 0.65 ? p.accent : (t > 0.3 ? p.bright : p.mid));
        }
        drawCircle(img, cx, cy, 2, p.accent, true);
    }

    private static void drawMultiVortex(BufferedImage img, Palette p) {
        drawSpiralVortex(img, 16, 16, 7, p);
        for (int[] c : new int[][]{{7,7},{24,7},{7,24},{24,24}}) {
            drawCircle(img, c[0], c[1], 2, p.bright, false);
        }
    }

    private static void drawSerpentCoil(BufferedImage img, Palette p) {
        for (int x = 5; x <= 26; x++) {
            int y = 16 + (int) Math.round(Math.sin(x * 0.45) * 6);
            plot(img, x, y - 1, p.mid);
            plot(img, x, y, p.bright);
            plot(img, x, y + 1, p.mid);
        }
        drawCircle(img, 24, 14, 3, p.accent, true);
    }

    private static void drawMeteorImpact(BufferedImage img, Palette p) {
        drawLine(img, 6, 6, 19, 19, p.bright);
        drawLine(img, 9, 5, 21, 17, p.mid);
        drawCircle(img, 19, 19, 5, p.mid, true);
        drawCircle(img, 19, 19, 3, p.accent, true);
        drawLine(img, 8, 26, 26, 26, p.bright);
    }

    private static void drawTripleSpears(BufferedImage img, Palette p) {
        for (int off : new int[]{-5, 0, 5}) {
            drawLine(img, 6, 26 + off/2, 24 - off/2, 8 + off/2, p.mid);
            plot(img, 24 - off/2, 8 + off/2, p.accent);
        }
    }

    private static void drawSingleSpear(BufferedImage img, Palette p) {
        drawLine(img, 6, 26, 25, 7, p.mid);
        drawLine(img, 7, 26, 25, 8, p.bright);
        drawCircle(img, 24, 8, 2, p.accent, true);
    }

    private static void drawOrbCage(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 9, p.bright, false);
        drawCircle(img, 16, 16, 4, p.mid, true);
        plot(img, 13, 12, p.accent);
    }

    private static void drawCrestingWave(BufferedImage img, Palette p) {
        for (int x = 5; x <= 26; x++) {
            int top = 10 + (int)(Math.pow((x - 18) / 9.0, 2) * 10);
            drawLine(img, x, Math.min(25, top), x, 26, p.mid);
            plot(img, x, Math.min(25, top), p.accent);
        }
    }

    private static void drawScatteredShards(BufferedImage img, Palette p) {
        for (int[] c : new int[][]{{10,12},{18,9},{15,18},{22,20},{9,22}}) {
            drawCircle(img, c[0], c[1], 2, p.bright, true);
            plot(img, c[0], c[1], p.accent);
        }
    }

    private static void drawStoneWall(BufferedImage img, Palette p) {
        for (int y = 10; y <= 25; y++) {
            for (int x = 7; x <= 24; x++) {
                plot(img, x, y, (x + y) % 5 == 0 ? p.dark : (y < 13 ? p.accent : p.mid));
            }
        }
    }

    private static void drawSpikeRow(BufferedImage img, Palette p) {
        for (int i = 0; i < 4; i++) {
            int bx = 7 + i * 5;
            int h = 10 + i * 2;
            drawLine(img, bx, 26, bx + 2, 26 - h, p.bright);
            drawLine(img, bx + 3, 26, bx + 2, 26 - h, p.mid);
            plot(img, bx + 2, 26 - h, p.accent);
        }
    }

    private static void drawFissureCracks(BufferedImage img, Palette p) {
        drawLine(img, 16, 16, 6, 7, p.bright);
        drawLine(img, 16, 16, 26, 9, p.bright);
        drawLine(img, 16, 16, 7, 25, p.mid);
        drawLine(img, 16, 16, 25, 25, p.mid);
        drawCircle(img, 16, 16, 3, p.accent, true);
    }

    private static void drawChevrons(BufferedImage img, Palette p) {
        for (int off : new int[]{0, 6}) {
            drawLine(img, 7 + off, 9, 15 + off, 16, p.bright);
            drawLine(img, 7 + off, 23, 15 + off, 16, p.bright);
            plot(img, 15 + off, 16, p.accent);
        }
    }

    private static void drawHexCage(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 10, p.mid, false);
        drawLine(img, 16, 6, 16, 26, p.bright);
        drawLine(img, 6, 16, 26, 16, p.bright);
        drawCircle(img, 16, 16, 3, p.accent, true);
    }

    private static void drawCoilingVines(BufferedImage img, Palette p) {
        for (int y = 6; y <= 26; y++) {
            int x1 = 16 + (int) Math.round(Math.sin(y * 0.4) * 5);
            int x2 = 16 - (int) Math.round(Math.sin(y * 0.4) * 5);
            plot(img, x1, y, p.bright);
            plot(img, x2, y, p.mid);
        }
    }

    private static void drawThornWeb(BufferedImage img, Palette p) {
        drawLine(img, 5, 22, 26, 12, p.mid);
        drawLine(img, 6, 12, 25, 22, p.bright);
        drawLine(img, 16, 6, 16, 26, p.mid);
        drawCircle(img, 16, 16, 2, p.accent, true);
    }

    private static void drawWorldTree(BufferedImage img, Palette p) {
        drawLine(img, 16, 14, 16, 26, p.dark);
        drawLine(img, 15, 14, 15, 26, p.mid);
        drawCircle(img, 16, 11, 7, p.bright, true);
        drawCircle(img, 16, 10, 4, p.accent, true);
    }

    private static void drawLightningBolt(BufferedImage img, Palette p) {
        drawLine(img, 19, 5, 11, 16, p.bright);
        drawLine(img, 11, 16, 20, 16, p.accent);
        drawLine(img, 20, 16, 12, 27, p.bright);
    }

    private static void drawFourPylons(BufferedImage img, Palette p) {
        for (int[] c : new int[][]{{8,8},{23,8},{8,23},{23,23}}) {
            drawCircle(img, c[0], c[1], 2, p.accent, true);
        }
        drawLine(img, 8, 8, 23, 8, p.bright);
        drawLine(img, 23, 8, 23, 23, p.bright);
        drawLine(img, 23, 23, 8, 23, p.bright);
        drawLine(img, 8, 23, 8, 8, p.bright);
    }

    private static void drawSkySpear(BufferedImage img, Palette p) {
        drawLine(img, 16, 4, 16, 24, p.accent);
        drawLine(img, 15, 5, 15, 22, p.bright);
        drawLine(img, 17, 5, 17, 22, p.bright);
        drawCircle(img, 16, 25, 5, p.mid, false);
    }

    private static void drawSnowflakeRing(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 9, p.mid, false);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0;
            plot(img, (int)Math.round(16 + Math.cos(a) * 9), (int)Math.round(16 + Math.sin(a) * 9), p.accent);
        }
    }

    private static void drawSixPointCrystal(BufferedImage img, Palette p) {
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI / 3.0;
            int dx = (int) Math.round(Math.cos(a) * 10);
            int dy = (int) Math.round(Math.sin(a) * 10);
            drawLine(img, 16 - dx, 16 - dy, 16 + dx, 16 + dy, p.bright);
        }
        drawCircle(img, 16, 16, 3, p.accent, true);
    }

    private static void drawMagnetArcs(BufferedImage img, Palette p) {
        drawCrescentArc(img, 16, 16, 9, -2.5, -0.6, p);
        drawCrescentArc(img, 16, 16, 9, 0.6, 2.5, p);
        drawCircle(img, 16, 16, 2, p.accent, true);
    }

    private static void drawSwordRing(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 8, p.mid, false);
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2.0 + 0.4;
            int x1 = (int) Math.round(16 + Math.cos(a) * 5);
            int y1 = (int) Math.round(16 + Math.sin(a) * 5);
            int x2 = (int) Math.round(16 + Math.cos(a) * 11);
            int y2 = (int) Math.round(16 + Math.sin(a) * 11);
            drawLine(img, x1, y1, x2, y2, p.accent);
        }
    }

    private static void drawGreatswordShield(BufferedImage img, Palette p) {
        drawCircle(img, 16, 18, 7, p.mid, true);
        drawLine(img, 16, 4, 16, 26, p.accent);
        drawLine(img, 12, 10, 20, 10, p.bright);
    }

    private static void drawDropletBurst(BufferedImage img, Palette p) {
        drawCircle(img, 16, 18, 5, p.mid, true);
        drawLine(img, 16, 7, 13, 15, p.bright);
        drawLine(img, 16, 7, 19, 15, p.bright);
        plot(img, 15, 16, p.accent);
    }

    private static void drawCloudBillow(BufferedImage img, Palette p) {
        drawCircle(img, 12, 16, 5, p.mid, true);
        drawCircle(img, 20, 16, 5, p.mid, true);
        drawCircle(img, 16, 13, 5, p.bright, true);
    }

    private static void drawBurstCore(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 4, p.accent, true);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            drawLine(img, 16, 16, (int)(16 + Math.cos(a)*10), (int)(16 + Math.sin(a)*10), p.bright);
        }
    }

    private static void drawRainCanopy(BufferedImage img, Palette p) {
        drawCloudBillow(img, p);
        for (int x : new int[]{9, 14, 19, 23}) {
            drawLine(img, x, 19, x - 2, 26, p.accent);
        }
    }

    private static void drawLaserBeam(BufferedImage img, Palette p) {
        drawLine(img, 5, 26, 26, 5, p.mid);
        drawLine(img, 6, 26, 26, 6, p.accent);
    }

    private static void drawLotusBloom(BufferedImage img, Palette p) {
        for (int i = -2; i <= 2; i++) {
            drawLine(img, 16, 23, 16 + i * 4, 10 + Math.abs(i) * 2, p.bright);
        }
        drawCircle(img, 16, 18, 3, p.accent, true);
    }

    private static void drawSunCorona(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 6, p.bright, true);
        drawCircle(img, 16, 16, 3, p.accent, true);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            plot(img, (int)(16 + Math.cos(a)*9), (int)(16 + Math.sin(a)*9), p.accent);
        }
    }

    private static void drawSkyPillar(BufferedImage img, Palette p) {
        for (int x = 13; x <= 19; x++) {
            drawLine(img, x, 4, x, 25, x == 16 ? p.accent : p.bright);
        }
        drawCircle(img, 16, 24, 7, p.mid, false);
    }

    private static void drawTripleSlash(BufferedImage img, Palette p) {
        drawLine(img, 7, 10, 24, 24, p.bright);
        drawLine(img, 24, 10, 7, 24, p.bright);
        drawLine(img, 16, 6, 16, 26, p.accent);
    }

    private static void drawEclipseSlashes(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 8, p.dark, true);
        drawCircle(img, 16, 16, 8, p.bright, false);
        drawLine(img, 6, 24, 25, 7, p.accent);
        drawLine(img, 8, 7, 24, 24, p.mid);
    }

    private static void drawConeRipples(BufferedImage img, Palette p) {
        drawCrescentArc(img, 8, 16, 6, -0.7, 0.7, p);
        drawCrescentArc(img, 8, 16, 11, -0.7, 0.7, p);
        drawCrescentArc(img, 8, 16, 16, -0.6, 0.6, p);
    }

    private static void drawConcentricRings(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 4, p.accent, false);
        drawCircle(img, 16, 16, 8, p.bright, false);
        drawCircle(img, 16, 16, 11, p.mid, false);
    }

    private static void drawTetherLink(BufferedImage img, Palette p) {
        drawCircle(img, 9, 22, 3, p.bright, true);
        drawCircle(img, 23, 10, 3, p.bright, true);
        drawLine(img, 9, 22, 23, 10, p.accent);
    }

    private static void drawGeyser(BufferedImage img, Palette p) {
        drawLine(img, 16, 26, 16, 7, p.accent);
        drawLine(img, 14, 26, 11, 10, p.bright);
        drawLine(img, 18, 26, 21, 10, p.bright);
    }

    private static void drawBlackHoleDisc(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 5, p.dark, true);
        drawCircle(img, 16, 16, 5, p.accent, false);
        drawLine(img, 5, 21, 27, 11, p.bright);
        drawLine(img, 6, 22, 26, 12, p.mid);
    }

    private static void drawDiagonalTear(BufferedImage img, Palette p) {
        drawLine(img, 6, 25, 25, 6, p.accent);
        drawLine(img, 8, 25, 25, 8, p.bright);
    }

    private static void drawTwinCubes(BufferedImage img, Palette p) {
        for (int[] o : new int[][]{{7,14},{17,7}}) {
            for (int i = 0; i <= 7; i++) {
                plot(img, o[0]+i, o[1], p.bright);
                plot(img, o[0]+i, o[1]+7, p.bright);
                plot(img, o[0], o[1]+i, p.bright);
                plot(img, o[0]+7, o[1]+i, p.bright);
            }
        }
        drawLine(img, 14, 14, 18, 13, p.accent);
    }

    private static void drawGateArc(BufferedImage img, Palette p) {
        for (int[] c : new int[][]{{8,12},{16,7},{24,12}}) {
            drawCircle(img, c[0], c[1], 2, p.bright, false);
            drawLine(img, c[0], c[1], 16, 25, p.accent);
        }
    }

    private static void drawWorldSever(BufferedImage img, Palette p) {
        drawLine(img, 4, 24, 27, 7, p.accent);
        drawLine(img, 4, 25, 27, 8, p.bright);
        drawLine(img, 4, 26, 27, 9, p.mid);
    }

    private static void drawClockGear(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 9, p.mid, false);
        drawLine(img, 16, 16, 16, 9, p.accent);
        drawLine(img, 16, 16, 22, 16, p.bright);
    }

    private static void drawHourglass(BufferedImage img, Palette p) {
        drawLine(img, 9, 6, 23, 6, p.mid);
        drawLine(img, 9, 26, 23, 26, p.mid);
        drawLine(img, 10, 7, 22, 25, p.bright);
        drawLine(img, 22, 7, 10, 25, p.bright);
        plot(img, 16, 16, p.accent);
    }

    private static void drawAstrolabe(BufferedImage img, Palette p) {
        drawCircle(img, 16, 16, 10, p.mid, false);
        drawCircle(img, 16, 16, 6, p.bright, false);
        drawLine(img, 16, 6, 16, 26, p.accent);
        drawLine(img, 6, 16, 26, 16, p.accent);
    }

    private static void drawChaosPrism(BufferedImage img, Palette p) {
        drawLine(img, 16, 5, 25, 16, p.bright);
        drawLine(img, 25, 16, 16, 27, p.mid);
        drawLine(img, 16, 27, 7, 16, p.mid);
        drawLine(img, 7, 16, 16, 5, p.bright);
        drawCircle(img, 16, 16, 3, p.accent, true);
    }

    // --- Compact VFX Textures (<< 35 KB each) ---
    private static BufferedImage generateVfxRing(int size, Palette pal) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double c = size / 2.0;
        double outer = size * 0.46;
        double inner = size * 0.34;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double dx = x - c, dy = y - c;
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d >= inner && d <= outer) {
                    double ang = Math.atan2(dy, dx);
                    boolean notch = ((int) Math.floor((ang + Math.PI) * 8.0 / Math.PI)) % 2 == 0;
                    img.setRGB(x, y, d > outer - 2 || d < inner + 2 ? pal.dark : (notch ? pal.bright : pal.mid));
                }
            }
        }
        return img;
    }

    private static BufferedImage generateVfxRibbon(int size, Palette pal) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) {
            int band = Math.abs(y - size / 2);
            int col = band < size / 8 ? pal.accent : (band < size / 4 ? pal.bright : (band < size / 3 ? pal.mid : 0));
            if (col != 0) {
                for (int x = 0; x < size; x++) {
                    if ((x + y) % 3 != 0 || band < size / 5) {
                        img.setRGB(x, y, col);
                    }
                }
            }
        }
        return img;
    }

    private static void save(BufferedImage img, File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        ImageIO.write(img, "PNG", file);
    }
}
