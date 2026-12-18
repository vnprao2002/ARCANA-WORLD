package com.arcanaworld.registry;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/**
 * Canonical Registry for the 11 Arcana World Status Effects (TASK-P3-01, Section 6.2).
 *
 * Effects:
 * 1. burn - Debuff (DoT)
 * 2. wet - Elemental State
 * 3. chill - Debuff (Slow)
 * 4. freeze - Hard CC
 * 5. rooted - Medium CC
 * 6. electrocuted - Micro-CC
 * 7. acid_corrosion - Debuff (Armor Reduction)
 * 8. bleeding - Debuff (DoT)
 * 9. grounded - Medium CC
 * 10. temporal_slow - Debuff (Time Slow)
 * 11. entropy_mark - Anomaly State
 */
public final class ArcanaStatusEffects {

    public static class SimpleArcanaEffect extends StatusEffect {
        public SimpleArcanaEffect(StatusEffectCategory category, int color) {
            super(category, color);
        }
    }

    public static final RegistryEntry<StatusEffect> BURN = register("burn", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0xFF5500));
    public static final RegistryEntry<StatusEffect> WET = register("wet", new SimpleArcanaEffect(StatusEffectCategory.NEUTRAL, 0x3399FF));
    public static final RegistryEntry<StatusEffect> CHILL = register("chill", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0x88CCFF));
    public static final RegistryEntry<StatusEffect> FREEZE = register("freeze", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0xAAEEFF));
    public static final RegistryEntry<StatusEffect> ROOTED = register("rooted", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0x448833));
    public static final RegistryEntry<StatusEffect> ELECTROCUTED = register("electrocuted", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0xFFDD00));
    public static final RegistryEntry<StatusEffect> ACID_CORROSION = register("acid_corrosion", corrosion());
    private static StatusEffect corrosion(){
        var effect=new SimpleArcanaEffect(StatusEffectCategory.HARMFUL,0x66FF33);
        if(com.arcanaworld.runtime.ArcanaRuntime.enabled()){
            effect.addAttributeModifier(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR,Identifier.of("arcanaworld","caustic_armor"),-.15,net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            effect.addAttributeModifier(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED,Identifier.of("arcanaworld","caustic_slow"),-.4,net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
        return effect;
    }
    public static final RegistryEntry<StatusEffect> BLEEDING = register("bleeding", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0xAA0000));
    public static final RegistryEntry<StatusEffect> GROUNDED = register("grounded", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0x664422));
    public static final RegistryEntry<StatusEffect> TEMPORAL_SLOW = register("temporal_slow", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0x7755AA));
    public static final RegistryEntry<StatusEffect> ENTROPY_MARK = register("entropy_mark", new SimpleArcanaEffect(StatusEffectCategory.HARMFUL, 0xCC2288));

    private ArcanaStatusEffects() {
    }

    private static RegistryEntry<StatusEffect> register(String id, StatusEffect effect) {
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(ArcanaWorld.MOD_ID, id), effect);
    }

    public static void initialize() {
        ArcanaWorld.LOGGER.info("Registered 11 canonical Arcana status effects.");
    }
}
