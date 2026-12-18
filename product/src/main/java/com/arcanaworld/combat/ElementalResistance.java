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
        var resistance=target instanceof ElementalResistance adapter?adapter:null;
        var key=source.getTypeRegistryEntry().getKey();
        if(key.isPresent()){
            var id=key.get().getValue();String path=id.getPath();
            if(id.getNamespace().equals("arcanaworld")&&path.endsWith("_magic")){
                String school=path.substring(0,path.length()-6);
                double factor=resistance==null?1:resistance.incomingMultiplier(school);
                if(!target.getWorld().isClient&&EntityCombatStatuses.has(target,StatusKey.ENTROPY_MARK))factor+=.10;
                return (float)(damage*factor);
            }
        }
        return resistance!=null&&source.isIn(DamageTypeTags.IS_FIRE)?(float)(damage*resistance.incomingMultiplier("fire")):damage;
    }
}
