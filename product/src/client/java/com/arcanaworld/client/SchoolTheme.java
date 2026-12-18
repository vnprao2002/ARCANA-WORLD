package com.arcanaworld.client;

import java.util.Map;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;

/** Per-school visual palettes, native Minecraft particle pairing, emblems, and stance labels. */
public final class SchoolTheme {
    public record Theme(
        String id,
        int primaryRgb,
        int secondaryRgb,
        int highlightRgb,
        ParticleEffect primaryParticle,
        ParticleEffect secondaryParticle,
        String stanceDefaultKey,
        String stanceAlternateKey
    ) {
        public int argb(int alpha) { return (alpha << 24) | (primaryRgb & 0xffffff); }
        public int secondaryArgb(int alpha) { return (alpha << 24) | (secondaryRgb & 0xffffff); }
        public int highlightArgb(int alpha) { return (alpha << 24) | (highlightRgb & 0xffffff); }
        public float r() { return ((primaryRgb >> 16) & 0xff) / 255f; }
        public float g() { return ((primaryRgb >> 8) & 0xff) / 255f; }
        public float b() { return (primaryRgb & 0xff) / 255f; }
        public float hr() { return ((highlightRgb >> 16) & 0xff) / 255f; }
        public float hg() { return ((highlightRgb >> 8) & 0xff) / 255f; }
        public float hb() { return (highlightRgb & 0xff) / 255f; }
        public Identifier emblemTexture() {
            String name = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
            return Identifier.of("arcanaworld", "textures/gui/schools/" + name + ".png");
        }
    }

    private static final Theme FALLBACK = new Theme(
        "arcanaworld:fire", 0xf07c33, 0x8c2414, 0xffd278,
        ParticleTypes.FLAME, ParticleTypes.SMOKE, "", ""
    );

    private static final Map<String, Theme> THEMES = Map.ofEntries(
        Map.entry("arcanaworld:fire", new Theme("arcanaworld:fire", 0xf07c33, 0x8c2414, 0xffd278, ParticleTypes.FLAME, ParticleTypes.LAVA, "", "")),
        Map.entry("arcanaworld:water", new Theme("arcanaworld:water", 0x3ab6d8, 0x124869, 0x9eefff, ParticleTypes.SPLASH, ParticleTypes.BUBBLE_POP, "", "")),
        Map.entry("arcanaworld:earth", new Theme("arcanaworld:earth", 0xc4955e, 0x593b21, 0xf2d6a7, ParticleTypes.CRIT, ParticleTypes.CAMPFIRE_COSY_SMOKE, "", "")),
        Map.entry("arcanaworld:wind", new Theme("arcanaworld:wind", 0x7be0c4, 0x22695b, 0xc9ffef, ParticleTypes.CLOUD, ParticleTypes.SWEEP_ATTACK, "", "")),
        Map.entry("arcanaworld:plant", new Theme("arcanaworld:plant", 0x6cc45a, 0x245922, 0xbcf58e, ParticleTypes.HAPPY_VILLAGER, ParticleTypes.SPORE_BLOSSOM_AIR, "", "")),
        Map.entry("arcanaworld:lightning", new Theme("arcanaworld:lightning", 0xf2dc5c, 0x6e5a14, 0xfff8a8, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.END_ROD, "", "")),
        Map.entry("arcanaworld:ice", new Theme("arcanaworld:ice", 0x8ad8f0, 0x285d7a, 0xd9f9ff, ParticleTypes.SNOWFLAKE, ParticleTypes.ITEM_SNOWBALL, "", "")),
        Map.entry("arcanaworld:metal", new Theme("arcanaworld:metal", 0xb7cbd4, 0x465661, 0xebf5fa, ParticleTypes.CRIT, ParticleTypes.WAX_ON, "Guard", "Piercing")),
        Map.entry("arcanaworld:poison", new Theme("arcanaworld:poison", 0x9ac443, 0x3b5414, 0xdaff85, ParticleTypes.ITEM_SLIME, ParticleTypes.WITCH, "", "")),
        Map.entry("arcanaworld:light", new Theme("arcanaworld:light", 0xffe38c, 0x8f671e, 0xfff9d6, ParticleTypes.END_ROD, ParticleTypes.GLOW, "", "")),
        Map.entry("arcanaworld:shadow", new Theme("arcanaworld:shadow", 0x9d7fd4, 0x2f1f4f, 0xd6c2ff, ParticleTypes.SCULK_SOUL, ParticleTypes.PORTAL, "Veil", "Ambush")),
        Map.entry("arcanaworld:sound", new Theme("arcanaworld:sound", 0xb59be8, 0x44326e, 0xe8dcff, ParticleTypes.NOTE, ParticleTypes.POOF, "Echo", "Disrupt")),
        Map.entry("arcanaworld:blood", new Theme("arcanaworld:blood", 0xd94c62, 0x611323, 0xffa8b6, ParticleTypes.CRIMSON_SPORE, ParticleTypes.DAMAGE_INDICATOR, "", "")),
        Map.entry("arcanaworld:gravity", new Theme("arcanaworld:gravity", 0xa67de0, 0x381f61, 0xdfc4ff, ParticleTypes.REVERSE_PORTAL, ParticleTypes.DRAGON_BREATH, "Anchor", "Orbit")),
        Map.entry("arcanaworld:spatial", new Theme("arcanaworld:spatial", 0x5ad9cf, 0x165959, 0xbdfcf7, ParticleTypes.PORTAL, ParticleTypes.END_ROD, "", "")),
        Map.entry("arcanaworld:chrono", new Theme("arcanaworld:chrono", 0xe6c27a, 0x664c1f, 0xffedb8, ParticleTypes.ENCHANT, ParticleTypes.WAX_ON, "", "")),
        Map.entry("arcanaworld:chaos", new Theme("arcanaworld:chaos", 0xcc6ec2, 0x591a54, 0xffbdf7, ParticleTypes.DRAGON_BREATH, ParticleTypes.REVERSE_PORTAL, "", ""))
    );

    private SchoolTheme() {}

    public static Theme of(String schoolId) {
        if (schoolId == null || schoolId.isEmpty()) return FALLBACK;
        return THEMES.getOrDefault(schoolId, FALLBACK);
    }

    public static Theme fromSkill(String skillId) {
        if (skillId == null || !skillId.contains(":")) return FALLBACK;
        String path = skillId.substring(skillId.indexOf(':') + 1);
        int idx = path.indexOf('_');
        if (idx <= 0) return FALLBACK;
        return of("arcanaworld:" + path.substring(0, idx));
    }

    public static String entropyLabel(int cycle) {
        return switch (Math.floorMod(cycle, 3)) {
            case 0 -> "BOOM";
            case 1 -> "PUSH";
            default -> "SHIELD";
        };
    }
}
