package com.arcanaworld.combat;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.util.Identifier;

/** Shared incoming multiplier contract for mobs/bosses/beasts, with no implicit Tier multiplier. */
public interface ElementalResistance {
    double incomingMultiplier(String school);
    static float scale(LivingEntity target,DamageSource source,float damage) {
        if(!(target instanceof ElementalResistance resistance))return damage;
        if(source.isIn(DamageTypeTags.IS_FIRE))return (float)(damage*resistance.incomingMultiplier("fire"));
        var key=source.getTypeRegistryEntry().getKey();
        if(key.isPresent()){
            var id=key.get().getValue();String path=id.getPath();
            if(id.getNamespace().equals("arcanaworld")&&path.endsWith("_magic")){
                String school=path.substring(0,path.length()-6);
                return (float)(damage*resistance.incomingMultiplier(school));
            }
        }
        return damage;
    }
}
