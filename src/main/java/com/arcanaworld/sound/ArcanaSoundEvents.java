package com.arcanaworld.sound;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry of all 4-stage school skill SoundEvents (17 schools x 4 stages = 68 events),
 * plus UI feedback and Boss telegraph/impact sound events.
 */
public final class ArcanaSoundEvents {

    public enum SoundStage {
        WINDUP("windup"),
        CAST("cast"),
        TRAVEL("travel"),
        IMPACT("impact");

        private final String key;

        SoundStage(String key) {
            this.key = key;
        }

        public String key() {
            return key;
        }
    }

    public static final List<String> CANONICAL_SCHOOLS = List.of(
            "fire", "water", "earth", "wind", "plant", "lightning", "ice", "metal",
            "poison", "light", "shadow", "sound", "blood", "gravity", "spatial", "chrono", "chaos"
    );

    private static final Map<String, SoundEvent> SKILL_STAGE_EVENTS = new LinkedHashMap<>();
    private static final Map<String, SoundEvent> ALL_EVENTS = new LinkedHashMap<>();

    public static final SoundEvent UI_MANA_DEPLETED = create("ui.mana_depleted");
    public static final SoundEvent UI_WHEEL_SELECT = create("ui.wheel_select");
    public static final SoundEvent UI_CAST_INTERRUPT = create("ui.cast_interrupt");
    public static final SoundEvent BOSS_TELEGRAPH_WARN = create("boss.telegraph_warn");
    public static final SoundEvent BOSS_HEAVY_IMPACT = create("boss.heavy_impact");

    private static boolean registered = false;

    static {
        for (String school : CANONICAL_SCHOOLS) {
            for (SoundStage stage : SoundStage.values()) {
                String path = "skill." + school + "." + stage.key();
                SKILL_STAGE_EVENTS.put(path, create(path));
            }
        }
    }

    private ArcanaSoundEvents() {}

    private static SoundEvent create(String path) {
        Identifier id = Identifier.of(ArcanaWorld.MOD_ID, path);
        SoundEvent event = SoundEvent.of(id);
        ALL_EVENTS.put(path, event);
        return event;
    }

    /** Registers all SoundEvents with Minecraft's registry during mod initialization. */
    public static void registerAll() {
        if (registered) {
            return;
        }
        registered = true;
        for (SoundEvent event : ALL_EVENTS.values()) {
            Registry.register(Registries.SOUND_EVENT, event.getId(), event);
        }
    }

    public static SoundEvent forSkillStage(String school, SoundStage stage) {
        if (school == null || stage == null) {
            return null;
        }
        return SKILL_STAGE_EVENTS.get("skill." + school + "." + stage.key());
    }

    public static Map<String, SoundEvent> allSkillStageEvents() {
        return Collections.unmodifiableMap(SKILL_STAGE_EVENTS);
    }
}
