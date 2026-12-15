package com.arcanaworld.client.vfx.schools;

/**
 * Registers all 68 Canonical Skill VFX Renderers into VfxLifecycleManager (S4).
 */
public final class CanonicalSkillVfxRegistry {

    private CanonicalSkillVfxRegistry() {}

    public static void registerAll() {
        Cluster1FundamentalVfx.register();
        Cluster2IntermediateVfx.register();
        Cluster3MutatedVfx.register();
        Cluster4ApexVfx.register();
    }
}
