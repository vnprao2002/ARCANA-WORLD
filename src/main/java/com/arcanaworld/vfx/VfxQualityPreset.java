package com.arcanaworld.vfx;

import java.util.Locale;

/**
 * Client-side cosmetic quality targets. These values never change gameplay caps,
 * hitboxes, timing, or server-owned particle events.
 */
public enum VfxQualityPreset {
    LOW(45, 120, 0.55f, 0.55f, 0.55f, 0.55f),
    MEDIUM(90, 240, 0.75f, 0.75f, 0.75f, 0.75f),
    HIGH(150, 400, 1.0f, 1.0f, 1.0f, 1.0f),
    ULTRA(150, 400, 1.25f, 1.25f, 1.15f, 1.15f);

    private final int normalParticleTarget;
    private final int ultimateParticleTarget;
    private final float geometryScale;
    private final float trailScale;
    private final float decorativeDistanceScale;
    private final float ambientIntensity;

    VfxQualityPreset(int normalParticleTarget, int ultimateParticleTarget,
                     float geometryScale, float trailScale,
                     float decorativeDistanceScale, float ambientIntensity) {
        this.normalParticleTarget = normalParticleTarget;
        this.ultimateParticleTarget = ultimateParticleTarget;
        this.geometryScale = geometryScale;
        this.trailScale = trailScale;
        this.decorativeDistanceScale = decorativeDistanceScale;
        this.ambientIntensity = ambientIntensity;
    }

    public int particleTarget(VfxSkillClass skillClass) {
        return skillClass == VfxSkillClass.ULTIMATE
                ? ultimateParticleTarget : normalParticleTarget;
    }

    public int normalParticleTarget() {
        return normalParticleTarget;
    }

    public int ultimateParticleTarget() {
        return ultimateParticleTarget;
    }

    public float geometryScale() {
        return geometryScale;
    }

    public float trailScale() {
        return trailScale;
    }

    public float decorativeDistanceScale() {
        return decorativeDistanceScale;
    }

    public float ambientIntensity() {
        return ambientIntensity;
    }

    public static VfxQualityPreset parse(String value) {
        if (value == null || value.isBlank()) {
            return HIGH;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return HIGH;
        }
    }
}
