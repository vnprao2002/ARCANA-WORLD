package com.arcanaworld.skill;

/** Shared gameplay/VFX/UI tuning for a skill. Distances are Minecraft blocks. */
public record SkillTuning(
        float castRange,
        float projectileSpeed,
        float projectileRange,
        float radius,
        float width,
        float height,
        int durationTicks,
        float damageHearts,
        String vfxProfile,
        int manaCost,
        int cooldownTicks,
        int castTimeTicks
) {
    public static SkillTuning none(String profile) {
        return new SkillTuning(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0, 0.0f, profile, 0, 0, 0);
    }

    public boolean hasRange() {
        return castRange > 0.0f || projectileRange > 0.0f;
    }

    public boolean hasArea() {
        return radius > 0.0f || width > 0.0f || height > 0.0f;
    }
}
