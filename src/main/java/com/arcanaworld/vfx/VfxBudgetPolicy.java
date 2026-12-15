package com.arcanaworld.vfx;

/** Pure policy for the locked client particle limits and adaptive throttle. */
public final class VfxBudgetPolicy {
    public static final int NORMAL_HARD_CAP = 150;
    public static final int ULTIMATE_HARD_CAP = 400;
    public static final int LOW_FPS_THRESHOLD = 45;
    public static final int SIMULTANEOUS_ULTIMATE_THRESHOLD = 4;
    public static final float THROTTLE_SCALE = 0.5f;

    private VfxBudgetPolicy() {
    }

    public static boolean isThrottled(int clientFps, int simultaneousExplodingUltimates) {
        boolean lowFps = clientFps > 0 && clientFps < LOW_FPS_THRESHOLD;
        return lowFps || simultaneousExplodingUltimates > SIMULTANEOUS_ULTIMATE_THRESHOLD;
    }

    /**
     * Calculates one effective allowance. The two throttle conditions are a single
     * OR policy, so a frame cannot reduce the same allowance twice.
     */
    public static int effectiveBudget(VfxSkillClass skillClass, VfxQualityPreset preset,
                                      int clientFps, int simultaneousExplodingUltimates) {
        VfxSkillClass safeClass = skillClass == null ? VfxSkillClass.NORMAL : skillClass;
        VfxQualityPreset safePreset = preset == null ? VfxQualityPreset.HIGH : preset;
        int hardCap = safeClass == VfxSkillClass.ULTIMATE ? ULTIMATE_HARD_CAP : NORMAL_HARD_CAP;
        int target = Math.min(hardCap, safePreset.particleTarget(safeClass));
        return isThrottled(clientFps, simultaneousExplodingUltimates)
                ? Math.max(0, Math.round(target * THROTTLE_SCALE)) : target;
    }
}
