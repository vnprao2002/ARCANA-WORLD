package tools;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Generates all 29 Fire VFX textures in a strict, handcrafted Minecraft-compatible
 * pixel-art style:
 * - Discrete stepped color palettes (no smooth airbrushed gradients).
 * - Integer texel grid with 2x2/4x4 pixel clusters and Bayer/checker dithering.
 * - Crisp 1-texel dark ember outlines and readable pixel silhouettes.
 * - Clean transparent backgrounds (alpha = 0 outside pixel clusters).
 */
public class GenerateVfxTextures {
    private static final File OUTPUT_DIR = new File("src/main/resources/assets/arcanaworld/textures/vfx/fire");

    // Stepped Minecraft Fire Palette (ARGB)
    private static final int TRANSPARENT = 0x00000000;
    private static final int ASH_OUTLINE = 0xD82E0606; // #2E0606
    private static final int CRIMSON     = 0xEE8A0E0E; // #8A0E0E
    private static final int RED_ORANGE  = 0xF8E8410C; // #E8410C
    private static final int BLAZE_GOLD  = 0xFFFF9B1A; // #FF9B1A
    private static final int SUN_YELLOW  = 0xFFFFF37A; // #FFF37A
    private static final int WHITE_HOT   = 0xFFFFFFFF; // #FFFFFF

    // Rock/Basalt accents for Meteor & Molten Core
    private static final int BASALT_DARK = 0xF4221212;
    private static final int BASALT_MID  = 0xF83D201C;

    // 16 distinct 5x7 pixel-art elemental fire runes (bitmasks, 5 cols x 7 rows)
    private static final int[][] PIXEL_RUNES = {
        {0b00100, 0b01110, 0b10101, 0b00100, 0b01110, 0b10101, 0b00100},
        {0b11111, 0b00100, 0b01110, 0b00100, 0b01010, 0b10001, 0b11111},
        {0b00100, 0b01010, 0b10101, 0b11111, 0b10101, 0b01010, 0b00100},
        {0b10001, 0b11011, 0b01110, 0b00100, 0b01110, 0b10101, 0b00100},
        {0b01110, 0b10001, 0b00100, 0b01110, 0b00100, 0b10001, 0b01110},
        {0b00100, 0b00100, 0b11111, 0b01110, 0b00100, 0b01110, 0b10001},
        {0b10101, 0b01110, 0b00100, 0b11111, 0b00100, 0b01110, 0b10101},
        {0b11110, 0b10001, 0b11110, 0b00100, 0b01110, 0b10100, 0b11111},
        {0b00100, 0b01110, 0b11011, 0b00100, 0b00100, 0b01110, 0b00100},
        {0b10001, 0b01010, 0b00100, 0b01110, 0b10101, 0b00100, 0b01110},
        {0b01110, 0b00100, 0b11111, 0b10101, 0b01110, 0b00100, 0b01110},
        {0b11111, 0b10101, 0b01110, 0b00100, 0b01110, 0b00100, 0b00100},
        {0b00100, 0b01010, 0b10001, 0b01110, 0b00100, 0b01110, 0b11111},
        {0b10101, 0b10101, 0b01110, 0b00100, 0b01110, 0b10001, 0b01110},
        {0b01110, 0b10101, 0b11111, 0b00100, 0b01110, 0b00100, 0b10101},
        {0b00100, 0b11111, 0b01010, 0b01110, 0b10101, 0b01110, 0b00100}
    };

    public static void main(String[] args) throws IOException {
        if (!OUTPUT_DIR.exists()) {
            OUTPUT_DIR.mkdirs();
        }

        saveImage(generateMagicFormationRunes(), "magic_formation_runes.png");
        saveImage(generateMagicFormationCore(), "magic_formation_core.png");
        saveImage(generateFlameSerpentHead(), "flame_serpent_head.png");
        saveImage(generateFlameSerpentBody(), "flame_serpent_body.png");
        saveImage(generateInfernoMantle(), "inferno_mantle.png");
        saveImage(generateFlameGuard(), "flame_guard.png");
        saveImage(generateFireProjectile(), "fire_projectile.png");
        saveImage(generateEmberNeedle(), "ember_needle.png");
        saveImage(generateFlameBreath(), "flame_breath.png");
        saveImage(generateFirewall(), "firewall.png");
        saveImage(generateEmberSnare(), "ember_snare.png");
        saveImage(generateSolarCore(), "solar_core.png");
        saveImage(generateFlameSlash(), "flame_slash.png");
        saveImage(generateImpactShockwave(), "impact_shockwave.png");
        saveImage(generateFireTrail(), "fire_trail.png");
        saveImage(generateFireSpark(), "fire_spark.png");
        saveImage(generateHeatDistortion(), "heat_distortion.png");
        saveImage(generateImpactFlash(), "impact_flash.png");
        saveImage(generateGroundTelegraph(), "ground_telegraph.png");
        saveImage(generateRuneAtlas(), "rune_atlas.png");
        saveImage(generateBurnStatus(), "burn_status.png");
        saveImage(generateFlameRibbon(), "flame_ribbon.png");
        saveImage(generateAfterimageSilhouette(), "afterimage_silhouette.png");
        saveImage(generateMeteorCore(), "meteor_core.png");
        saveImage(generateExplosionBurst(), "explosion_burst.png");
        saveImage(generateEnergyBeam(), "energy_beam.png");
        saveImage(generateFireDissipation(), "fire_dissipation.png");
        saveImage(generateInfernalRing(), "infernal_ring.png");
        saveImage(generateInfernalPrisonCage(), "infernal_prison_cage.png");

        System.out.println("Generated all 29 pixel-art Fire VFX textures in " + OUTPUT_DIR.getAbsolutePath());
    }

    private static void saveImage(BufferedImage img, String filename) throws IOException {
        File file = new File(OUTPUT_DIR, filename);
        ImageIO.write(img, "PNG", file);
    }

    /** Upscales a low-res pixel-art canvas by an integer factor with strict nearest-neighbor blocks. */
    private static BufferedImage upscaleNearest(BufferedImage src, int factor) {
        if (factor <= 1) {
            return src;
        }
        int w = src.getWidth() * factor;
        int h = src.getHeight() * factor;
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            int sy = y / factor;
            for (int x = 0; x < w; x++) {
                dst.setRGB(x, y, src.getRGB(x / factor, sy));
            }
        }
        return dst;
    }

    private static void setPx(BufferedImage img, int x, int y, int argb) {
        if (x >= 0 && x < img.getWidth() && y >= 0 && y < img.getHeight()) {
            img.setRGB(x, y, argb);
        }
    }

    private static int fireRamp(double t, int x, int y) {
        // Checkerboard dither at band edges for authentic pixel-art transitions
        double dither = (((x + y) & 1) == 0) ? 0.035 : -0.035;
        double v = t + dither;
        if (v >= 0.85) return WHITE_HOT;
        if (v >= 0.68) return SUN_YELLOW;
        if (v >= 0.48) return BLAZE_GOLD;
        if (v >= 0.28) return RED_ORANGE;
        if (v >= 0.14) return CRIMSON;
        if (v >= 0.05) return ASH_OUTLINE;
        return TRANSPARENT;
    }

    private static void stampRune(BufferedImage img, int cx, int cy, int runeIdx, int color, int shadowColor) {
        int[] rows = PIXEL_RUNES[Math.floorMod(runeIdx, PIXEL_RUNES.length)];
        for (int r = 0; r < 7; r++) {
            int mask = rows[r];
            for (int c = 0; c < 5; c++) {
                if (((mask >> (4 - c)) & 1) != 0) {
                    int px = cx - 2 + c;
                    int py = cy - 3 + r;
                    setPx(img, px + 1, py + 1, shadowColor);
                    setPx(img, px, py, color);
                }
            }
        }
    }

    private static void drawPixelLine(BufferedImage img, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            setPx(img, x0, y0, color);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    // 1. magic_formation_runes.png (128x128 pixel grid upscaled 2x -> 256x256)
    private static BufferedImage generateMagicFormationRunes() {
        int n = 128;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - cx, y - cy);
                // Outer stepped ring (56..62), middle rune track border (43..45), inner ring (32..34)
                if (d >= 59.5 && d <= 61.5) setPx(p, x, y, ASH_OUTLINE);
                else if (d >= 57.0 && d < 59.5) setPx(p, x, y, RED_ORANGE);
                else if (d >= 55.0 && d < 57.0) setPx(p, x, y, SUN_YELLOW);
                else if (d >= 44.0 && d <= 46.0) setPx(p, x, y, BLAZE_GOLD);
                else if (d >= 42.5 && d < 44.0) setPx(p, x, y, CRIMSON);
                else if (d >= 31.0 && d <= 33.0) setPx(p, x, y, SUN_YELLOW);
                else if (d >= 29.5 && d < 31.0) setPx(p, x, y, RED_ORANGE);
            }
        }
        // 8 octagram spokes between inner and middle ring
        for (int i = 0; i < 8; i++) {
            double a0 = i * Math.PI / 4.0;
            double a1 = ((i + 3) % 8) * Math.PI / 4.0;
            int x0 = cx + (int) Math.round(Math.cos(a0) * 43);
            int y0 = cy + (int) Math.round(Math.sin(a0) * 43);
            int x1 = cx + (int) Math.round(Math.cos(a1) * 43);
            int y1 = cy + (int) Math.round(Math.sin(a1) * 43);
            drawPixelLine(p, x0, y0, x1, y1, RED_ORANGE);
        }
        // Stamp 16 pixel-art runes along the rune track (radius 50)
        for (int i = 0; i < 16; i++) {
            double a = i * (Math.PI * 2.0 / 16.0);
            int rx = cx + (int) Math.round(Math.cos(a) * 50.5);
            int ry = cy + (int) Math.round(Math.sin(a) * 50.5);
            stampRune(p, rx, ry, i, (i % 2 == 0) ? WHITE_HOT : SUN_YELLOW, CRIMSON);
        }
        return upscaleNearest(p, 2);
    }

    // 2. magic_formation_core.png (96x96 pixel grid upscaled 2x -> 192x192)
    private static BufferedImage generateMagicFormationCore() {
        int n = 96;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double dx = x - cx, dy = y - cy;
                double d = Math.hypot(dx, dy);
                double angle = Math.atan2(dy, dx);
                double star = 22.0 + 12.0 * Math.cos(angle * 8.0);
                if (d <= 12.0) {
                    setPx(p, x, y, fireRamp(1.0 - d / 14.0, x, y));
                } else if (Math.abs(d - star) <= 2.2) {
                    setPx(p, x, y, Math.abs(d - star) < 1.0 ? WHITE_HOT : BLAZE_GOLD);
                } else if (d >= 40.0 && d <= 43.0) {
                    setPx(p, x, y, d < 41.5 ? SUN_YELLOW : RED_ORANGE);
                }
            }
        }
        // Two overlapping pixel squares (8-point sacred geometry)
        for (int i = 0; i < 8; i++) {
            double a0 = i * Math.PI / 4.0;
            double a1 = ((i + 2) % 8) * Math.PI / 4.0;
            drawPixelLine(p,
                    cx + (int) Math.round(Math.cos(a0) * 41), cy + (int) Math.round(Math.sin(a0) * 41),
                    cx + (int) Math.round(Math.cos(a1) * 41), cy + (int) Math.round(Math.sin(a1) * 41),
                    SUN_YELLOW);
        }
        return upscaleNearest(p, 2);
    }

    // 3. flame_serpent_head.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateFlameSerpentHead() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2;
        for (int y = 4; y < n - 4; y++) {
            // Swept-back horns at top (y = 4..18), wider cheekbones (y = 18..30), tapered snout (y = 30..43)
            int halfW;
            if (y < 14) halfW = 18 - (14 - y);
            else if (y < 28) halfW = 16 - (y - 14) / 3;
            else halfW = Math.max(3, 12 - (y - 28) / 2);

            for (int dx = -halfW; dx <= halfW; dx++) {
                // Horn cutout in top middle
                if (y < 14 && Math.abs(dx) < (14 - y) * 0.7) continue;
                double edge = 1.0 - (Math.abs(dx) / (double) Math.max(1, halfW));
                int col = fireRamp(edge * 0.85, cx + dx, y);
                setPx(p, cx + dx, y, col);
            }
        }
        // Slitted white-hot draconic eyes
        for (int dx = 4; dx <= 9; dx++) {
            setPx(p, cx - dx, 22, WHITE_HOT);
            setPx(p, cx + dx, 22, WHITE_HOT);
            setPx(p, cx - dx, 23, SUN_YELLOW);
            setPx(p, cx + dx, 23, SUN_YELLOW);
            setPx(p, cx - dx, 21, CRIMSON);
            setPx(p, cx + dx, 21, CRIMSON);
        }
        // Nasal ridge highlights
        for (int y = 16; y <= 38; y += 3) {
            setPx(p, cx, y, WHITE_HOT);
            setPx(p, cx - 1, y, SUN_YELLOW);
            setPx(p, cx + 1, y, SUN_YELLOW);
        }
        return upscaleNearest(p, 2);
    }

    // 4. flame_serpent_body.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateFlameSerpentBody() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2;
        for (int y = 0; y < n; y++) {
            int fin = ((y % 12) < 5) ? 4 : 0;
            int halfW = 14 + fin;
            for (int dx = -halfW; dx <= halfW; dx++) {
                double edge = 1.0 - Math.abs(dx) / (double) halfW;
                // Overlapping chevron scale pattern every 8 rows
                boolean scaleRim = ((y + Math.abs(dx) / 2) % 8) == 0;
                int col = scaleRim ? CRIMSON : fireRamp(edge * 0.9, cx + dx, y);
                if (Math.abs(dx) <= 2) col = WHITE_HOT; // Dorsal spine ridge
                setPx(p, cx + dx, y, col);
            }
        }
        return upscaleNearest(p, 2);
    }

    // 5. inferno_mantle.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateInfernoMantle() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2;
        // Layered voxel armor plate / pauldron with upward flame tips
        for (int y = 8; y < 40; y++) {
            int halfW = 18 - Math.abs(y - 22) / 2;
            for (int dx = -halfW; dx <= halfW; dx++) {
                boolean border = Math.abs(dx) >= halfW - 2 || y <= 10 || y >= 38;
                boolean trim = Math.abs(dx) == halfW - 3 || y == 11 || y == 24;
                int col;
                if (border) col = ASH_OUTLINE;
                else if (trim) col = SUN_YELLOW;
                else col = fireRamp(1.0 - Math.hypot(dx, y - 22) / 22.0, cx + dx, y);
                setPx(p, cx + dx, y, col);
            }
        }
        stampRune(p, cx, 23, 0, WHITE_HOT, CRIMSON);
        return upscaleNearest(p, 2);
    }

    // 6. flame_guard.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateFlameGuard() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 4; y < n - 4; y++) {
            for (int x = 6; x < n - 6; x++) {
                int dx = Math.abs(x - cx);
                int dy = y - cy;
                // Heater-shield silhouette: flat top, tapered bottom
                int maxW = dy < 0 ? 17 : Math.max(2, 17 - dy * 15 / 20);
                if (Math.abs(dy) <= 19 && dx <= maxW) {
                    int edgeDist = Math.min(maxW - dx, 19 - Math.abs(dy));
                    int col;
                    if (edgeDist == 0) col = ASH_OUTLINE;
                    else if (edgeDist <= 2) col = SUN_YELLOW;
                    else if (edgeDist == 3) col = RED_ORANGE;
                    else col = ((x + y) % 2 == 0) ? BLAZE_GOLD : RED_ORANGE;
                    setPx(p, x, y, col);
                }
            }
        }
        stampRune(p, cx, cy, 2, WHITE_HOT, CRIMSON);
        return upscaleNearest(p, 2);
    }

    // 7. fire_projectile.png (32x32 pixel grid upscaled 2x -> 64x64)
    private static BufferedImage generateFireProjectile() {
        int n = 32;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - cx, y - cy);
                // Pixelated jagged flame notches around rim
                int notch = ((x * 3 + y * 5) & 3) - 1;
                double t = 1.0 - (d + notch * 0.6) / 13.5;
                setPx(p, x, y, fireRamp(t, x, y));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 8. ember_needle.png (32x32 pixel grid upscaled 2x -> 64x64)
    private static BufferedImage generateEmberNeedle() {
        int n = 32;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cy = n / 2;
        for (int x = 2; x < n - 2; x++) {
            int halfH = Math.max(1, 4 - Math.abs(x - 20) / 4);
            for (int dy = -halfH; dy <= halfH; dy++) {
                int col = (dy == 0) ? WHITE_HOT : (Math.abs(dy) == 1 ? SUN_YELLOW : RED_ORANGE);
                if (Math.abs(dy) == halfH && halfH > 1) col = CRIMSON;
                setPx(p, x, cy + dy, col);
            }
        }
        return upscaleNearest(p, 2);
    }

    // 9. flame_breath.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateFlameBreath() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        // 5 overlapping pixel flame billows
        int[][] centers = {{cx, cy, 14}, {cx - 8, cy - 5, 10}, {cx + 8, cy - 4, 10}, {cx - 5, cy + 7, 11}, {cx + 6, cy + 6, 11}};
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double best = 0;
                for (int[] c : centers) {
                    double d = Math.hypot(x - c[0], y - c[1]);
                    best = Math.max(best, 1.0 - d / c[2]);
                }
                if (best > 0) {
                    setPx(p, x, y, fireRamp(best, x, y));
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 10. firewall.png (64x64 pixel grid upscaled 2x -> 128x128)
    private static BufferedImage generateFirewall() {
        int n = 64;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < n; x++) {
            // 8 distinct pixel flame columns of varying heights
            int colIdx = x / 8;
            int localX = (x % 8) - 4;
            int tipY = 6 + ((colIdx * 7) % 14) + Math.abs(localX) * 2;
            for (int y = tipY; y < n; y++) {
                double hFrac = (double) (y - tipY) / (n - tipY);
                setPx(p, x, y, fireRamp(hFrac * 0.95 + 0.08, x, y));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 11. ember_snare.png (64x64 pixel grid upscaled 2x -> 128x128)
    private static BufferedImage generateEmberSnare() {
        int n = 64;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - cx, y - cy);
                if (d >= 26 && d <= 29) setPx(p, x, y, d < 27.5 ? SUN_YELLOW : RED_ORANGE);
                else if (d >= 15 && d <= 17) setPx(p, x, y, BLAZE_GOLD);
            }
        }
        // Binding chain spokes + inward claws
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            drawPixelLine(p,
                    cx + (int) Math.round(Math.cos(a) * 10), cy + (int) Math.round(Math.sin(a) * 10),
                    cx + (int) Math.round(Math.cos(a) * 28), cy + (int) Math.round(Math.sin(a) * 28),
                    SUN_YELLOW);
        }
        stampRune(p, cx, cy, 4, WHITE_HOT, CRIMSON);
        return upscaleNearest(p, 2);
    }

    // 12. solar_core.png (64x64 pixel grid upscaled 2x -> 128x128)
    private static BufferedImage generateSolarCore() {
        int n = 64;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double dx = x - cx, dy = y - cy;
                double d = Math.hypot(dx, dy);
                double a = Math.atan2(dy, dx);
                // 8 stepped solar corona flares
                double flare = 22.0 + 7.0 * Math.max(0, Math.cos(a * 8.0));
                double t = 1.0 - d / flare;
                if (t > 0) {
                    setPx(p, x, y, fireRamp(t, x, y));
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 13. flame_slash.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateFlameSlash() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = 18, cy = 24;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double dx = x - cx, dy = y - cy;
                double d = Math.hypot(dx, dy);
                double a = Math.atan2(dy, dx);
                if (Math.abs(a) < 1.35 && d >= 12 && d <= 22) {
                    double arcT = 1.0 - Math.abs(a) / 1.35;
                    double radT = 1.0 - Math.abs(d - 17.5) / 5.5;
                    setPx(p, x, y, fireRamp(arcT * radT, x, y));
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 14. impact_shockwave.png (64x64 pixel grid upscaled 2x -> 128x128)
    private static BufferedImage generateImpactShockwave() {
        int n = 64;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - cx, y - cy);
                double ring1 = 1.0 - Math.abs(d - 26.0) / 4.5;
                double ring2 = (1.0 - Math.abs(d - 16.0) / 2.5) * 0.75;
                double t = Math.max(ring1, ring2);
                if (t > 0) setPx(p, x, y, fireRamp(t, x, y));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 15. fire_trail.png (64x16 pixel grid upscaled 2x -> 128x32)
    private static BufferedImage generateFireTrail() {
        int w = 64, h = 16;
        BufferedImage p = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int cy = h / 2;
        for (int x = 0; x < w; x++) {
            double lenT = (double) x / w;
            int maxH = Math.max(1, (int) Math.round(lenT * 7));
            for (int dy = -maxH; dy <= maxH; dy++) {
                double edgeT = (1.0 - Math.abs(dy) / (double) (maxH + 1)) * lenT;
                setPx(p, x, cy + dy, fireRamp(edgeT, x, cy + dy));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 16. fire_spark.png (16x16 pixel grid upscaled 2x -> 32x32)
    private static BufferedImage generateFireSpark() {
        int n = 16;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int c = n / 2;
        // Crisp pixel-art diamond spark
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int manhattan = Math.abs(x - c) + Math.abs(y - c);
                if (manhattan == 0) setPx(p, x, y, WHITE_HOT);
                else if (manhattan <= 2) setPx(p, x, y, SUN_YELLOW);
                else if (manhattan <= 4 && (x == c || y == c)) setPx(p, x, y, BLAZE_GOLD);
                else if (manhattan == 5 && (x == c || y == c)) setPx(p, x, y, RED_ORANGE);
            }
        }
        return upscaleNearest(p, 2);
    }

    // 17. heat_distortion.png (32x32 pixel grid upscaled 2x -> 64x64)
    private static BufferedImage generateHeatDistortion() {
        int n = 32;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int c = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - c, y - c);
                if (((x + y) & 1) == 0 && (Math.abs(d - 12) < 1.8 || Math.abs(d - 7) < 1.5)) {
                    setPx(p, x, y, 0x99FFF37A);
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 18. impact_flash.png (32x32 pixel grid upscaled 2x -> 64x64)
    private static BufferedImage generateImpactFlash() {
        int n = 32;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int c = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int dx = Math.abs(x - c), dy = Math.abs(y - c);
                double d = Math.hypot(dx, dy);
                boolean ray = (dx <= 1 && dy <= 14) || (dy <= 1 && dx <= 14) || (Math.abs(dx - dy) <= 1 && d <= 10);
                if (d <= 4) setPx(p, x, y, WHITE_HOT);
                else if (d <= 6) setPx(p, x, y, SUN_YELLOW);
                else if (ray) setPx(p, x, y, d < 10 ? WHITE_HOT : BLAZE_GOLD);
            }
        }
        return upscaleNearest(p, 2);
    }

    // 19. ground_telegraph.png (64x64 pixel grid upscaled 2x -> 128x128)
    private static BufferedImage generateGroundTelegraph() {
        int n = 64;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - cx, y - cy);
                double a = Math.atan2(y - cy, x - cx);
                boolean dash = ((int) Math.floor((a + Math.PI) * 8 / Math.PI) & 1) == 0;
                if (d >= 27 && d <= 29 && dash) setPx(p, x, y, RED_ORANGE);
                else if (d >= 24 && d <= 25.5) setPx(p, x, y, SUN_YELLOW);
                else if (d >= 11 && d <= 12.5) setPx(p, x, y, BLAZE_GOLD);
            }
        }
        // Target crosshair ticks
        drawPixelLine(p, cx - 8, cy, cx + 8, cy, SUN_YELLOW);
        drawPixelLine(p, cx, cy - 8, cx, cy + 8, SUN_YELLOW);
        return upscaleNearest(p, 2);
    }

    // 20. rune_atlas.png (64x64 pixel grid upscaled 2x -> 128x128)
    private static BufferedImage generateRuneAtlas() {
        int n = 64;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                int cx = col * 16 + 8;
                int cy = row * 16 + 8;
                stampRune(p, cx, cy, row * 4 + col, SUN_YELLOW, CRIMSON);
            }
        }
        return upscaleNearest(p, 2);
    }

    // 21. burn_status.png (32x32 pixel grid upscaled 2x -> 64x64)
    private static BufferedImage generateBurnStatus() {
        int n = 32;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int[][] tongues = {{8, 26, 12}, {16, 28, 18}, {24, 26, 13}};
        for (int[] t : tongues) {
            int tx = t[0], by = t[1], h = t[2];
            for (int y = by - h; y <= by; y++) {
                int w = Math.max(1, (by - y) / 4 + 1);
                double frac = (double) (y - (by - h)) / h;
                for (int dx = -w; dx <= w; dx++) {
                    setPx(p, tx + dx, y, fireRamp(frac * 0.9, tx + dx, y));
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 22. flame_ribbon.png (64x16 pixel grid upscaled 2x -> 128x32)
    private static BufferedImage generateFlameRibbon() {
        int w = 64, h = 16;
        BufferedImage p = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < w; x++) {
            int waveY = 8 + (int) Math.round(Math.sin(x * 0.25) * 2.0);
            for (int dy = -4; dy <= 4; dy++) {
                double t = 1.0 - Math.abs(dy) / 5.0;
                setPx(p, x, waveY + dy, fireRamp(t, x, waveY + dy));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 23. afterimage_silhouette.png (32x64 pixel grid upscaled 2x -> 64x128)
    private static BufferedImage generateAfterimageSilhouette() {
        int w = 32, h = 64;
        BufferedImage p = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        // Minecraft player silhouette proportions: Head (8x8), Torso (8x12), Arms (4x12), Legs (8x12)
        fillVoxelRect(p, 12, 8, 8, 8);   // Head
        fillVoxelRect(p, 12, 16, 8, 16); // Body
        fillVoxelRect(p, 8, 16, 4, 14);  // Left Arm
        fillVoxelRect(p, 20, 16, 4, 14); // Right Arm
        fillVoxelRect(p, 12, 32, 4, 16); // Left Leg
        fillVoxelRect(p, 16, 32, 4, 16); // Right Leg
        return upscaleNearest(p, 2);
    }

    private static void fillVoxelRect(BufferedImage p, int rx, int ry, int rw, int rh) {
        for (int y = ry; y < ry + rh; y++) {
            for (int x = rx; x < rx + rw; x++) {
                boolean border = (x == rx || x == rx + rw - 1 || y == ry || y == ry + rh - 1);
                setPx(p, x, y, border ? BLAZE_GOLD : (((x + y) & 1) == 0 ? SUN_YELLOW : RED_ORANGE));
            }
        }
    }

    // 24. meteor_core.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateMeteorCore() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                int dx = x - cx, dy = y - cy;
                // Octagonal blocky boulder silhouette
                int octDist = Math.max(Math.abs(dx), Math.abs(dy)) + (Math.abs(dx) + Math.abs(dy)) / 3;
                if (octDist <= 22) {
                    // Glowing magma cracks across the dark basalt rock
                    boolean fissure = Math.abs(dx + dy / 2) <= 2 || Math.abs(dy - dx / 2) <= 2 || octDist <= 7;
                    if (fissure) {
                        setPx(p, x, y, octDist <= 5 ? WHITE_HOT : (octDist <= 12 ? SUN_YELLOW : BLAZE_GOLD));
                    } else if (octDist >= 20) {
                        setPx(p, x, y, RED_ORANGE); // Atmospheric entry rim glow
                    } else {
                        setPx(p, x, y, ((x / 2 + y / 2) & 1) == 0 ? BASALT_DARK : BASALT_MID);
                    }
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 25. explosion_burst.png (48x48 pixel grid upscaled 2x -> 96x96)
    private static BufferedImage generateExplosionBurst() {
        int n = 48;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        int[][] puffs = {
            {cx, cy, 15}, {cx - 9, cy - 6, 11}, {cx + 9, cy - 6, 11},
            {cx - 8, cy + 8, 11}, {cx + 8, cy + 8, 11}, {cx, cy - 11, 10}, {cx, cy + 11, 10}
        };
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double best = 0;
                for (int[] pf : puffs) {
                    double d = Math.hypot(x - pf[0], y - pf[1]);
                    best = Math.max(best, 1.0 - d / pf[2]);
                }
                if (best > 0) setPx(p, x, y, fireRamp(best, x, y));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 26. energy_beam.png (32x64 pixel grid upscaled 2x -> 64x128)
    private static BufferedImage generateEnergyBeam() {
        int w = 32, h = 64;
        BufferedImage p = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int cx = w / 2;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double t = 1.0 - Math.abs(x - cx) / 13.0;
                if (t > 0) setPx(p, x, y, fireRamp(t, x, y));
            }
        }
        return upscaleNearest(p, 2);
    }

    // 27. fire_dissipation.png (32x32 pixel grid upscaled 2x -> 64x64)
    private static BufferedImage generateFireDissipation() {
        int n = 32;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int[][] cinders = {{8, 10, 4}, {22, 8, 5}, {14, 18, 6}, {24, 22, 4}, {9, 24, 5}};
        for (int[] c : cinders) {
            for (int y = c[1] - c[2]; y <= c[1] + c[2]; y++) {
                for (int x = c[0] - c[2]; x <= c[0] + c[2]; x++) {
                    double d = Math.hypot(x - c[0], y - c[1]);
                    if (d <= c[2]) setPx(p, x, y, fireRamp((1.0 - d / c[2]) * 0.7, x, y));
                }
            }
        }
        return upscaleNearest(p, 2);
    }

    // 28. infernal_ring.png (128x128 pixel grid upscaled 2x -> 256x256)
    private static BufferedImage generateInfernalRing() {
        int n = 128;
        BufferedImage p = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB);
        int cx = n / 2, cy = n / 2;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                double d = Math.hypot(x - cx, y - cy);
                if (d >= 52 && d <= 60) {
                    double t = 1.0 - Math.abs(d - 56.0) / 4.5;
                    setPx(p, x, y, fireRamp(t, x, y));
                } else if (d >= 42 && d <= 44) {
                    setPx(p, x, y, BLAZE_GOLD);
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            double a = i * (Math.PI * 2.0 / 12.0);
            int rx = cx + (int) Math.round(Math.cos(a) * 48);
            int ry = cy + (int) Math.round(Math.sin(a) * 48);
            stampRune(p, rx, ry, i, WHITE_HOT, CRIMSON);
        }
        return upscaleNearest(p, 2);
    }

    // 29. infernal_prison_cage.png (32x64 pixel grid upscaled 2x -> 64x128)
    private static BufferedImage generateInfernalPrisonCage() {
        int w = 32, h = 64;
        BufferedImage p = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean verticalBar = (x >= 4 && x <= 8) || (x >= 14 && x <= 18) || (x >= 24 && x <= 28);
                boolean crossChain = (y % 16 >= 6 && y % 16 <= 9);
                if (verticalBar || crossChain) {
                    boolean core = (x == 6 || x == 16 || x == 26 || y % 16 == 7);
                    setPx(p, x, y, core ? SUN_YELLOW : (((x + y) & 1) == 0 ? BLAZE_GOLD : RED_ORANGE));
                }
            }
        }
        return upscaleNearest(p, 2);
    }
}
