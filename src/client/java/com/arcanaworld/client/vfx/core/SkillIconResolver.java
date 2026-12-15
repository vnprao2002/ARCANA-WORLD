package com.arcanaworld.client.vfx.core;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.skill.ArcanaSkill;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Canonical Skill Icon Resolver (Phase 1 — Asset & Icon Standards).
 *
 * Resolves `textures/gui/skills/<school>/<skill_id>.png` with cached resource existence
 * checks and graceful fallback to `textures/gui/progression/schools/<school>.png` so
 * missing icons never cause purple/black missing-texture squares.
 */
public final class SkillIconResolver {

    private static final Map<Identifier, Identifier> RESOLVED_CACHE = new ConcurrentHashMap<>();

    private SkillIconResolver() {}

    public static Identifier resolve(ArcanaSkill skill) {
        if (skill == null) {
            return Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/schools/fire.png");
        }
        return RESOLVED_CACHE.computeIfAbsent(skill.id(), id -> {
            String school = skill.schoolId().getPath().toLowerCase(Locale.ROOT);
            String path = id.getPath().toLowerCase(Locale.ROOT);
            Identifier canonicalIcon = Identifier.of(ArcanaWorld.MOD_ID,
                    "textures/gui/skills/" + school + "/" + path + ".png");

            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null && client.getResourceManager().getResource(canonicalIcon).isPresent()) {
                return canonicalIcon;
            }
            return Identifier.of(ArcanaWorld.MOD_ID,
                    "textures/gui/progression/schools/" + school + ".png");
        });
    }

    public static void clearCache() {
        RESOLVED_CACHE.clear();
    }
}
