package com.arcanaworld.combat;

import com.arcanaworld.magic.MagicSchool;
import java.util.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

/** A confirmed logical spell hit, with explicit school, source entity and shared armor budget. */
public final class SpellDamage extends OwnedMagicDamage {
    private final UUID cast;
    private final MagicSchool school;
    private final double armorPenetration;
    private final boolean projectile;
    private boolean redirected;
    private double absorptionMultiplier=1;
    public double absorptionMultiplier(){return absorptionMultiplier;}
    public SpellDamage amplifyShield(double multiplier){if(multiplier<1||multiplier>1.5)throw new IllegalArgumentException("Shield multiplier");absorptionMultiplier=multiplier;return this;}
    public boolean redirected(){return redirected;}
    public static SpellDamage redirected(ServerWorld world,UUID cast,UUID owner,Entity actor){var result=new SpellDamage(world,cast,MagicSchool.BLOOD,owner,actor,actor,0,false);result.redirected=true;return result;}
    public SpellDamage(ServerWorld world,UUID cast,MagicSchool school,UUID owner,Entity direct,Entity attacker,double armorPenetration,boolean projectile){
        super(world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).entryOf(RegistryKey.of(RegistryKeys.DAMAGE_TYPE,
            Identifier.of("arcanaworld",school.name().toLowerCase(Locale.ROOT)+"_magic"))),direct,attacker,Objects.requireNonNull(owner));
        this.cast=Objects.requireNonNull(cast);this.school=Objects.requireNonNull(school);this.armorPenetration=CombatCaps.armorPenetration(armorPenetration);this.projectile=projectile;
    }
    public UUID cast(){return cast;}
    public MagicSchool school(){return school;}
    public double armorPenetration(){return armorPenetration;}
    @Override public boolean isIn(TagKey<DamageType> tag){
        // Server-authored pulse receipts enforce the skill's schedule. Vanilla hurt frames must
        // not discard the second/third2-tick shard or silently turn a20-cut ultimate into one hit.
        if(tag.equals(DamageTypeTags.BYPASSES_COOLDOWN))return true;
        if(projectile&&tag.equals(DamageTypeTags.IS_PROJECTILE))return true;
        if(school==MagicSchool.FIRE&&tag.equals(DamageTypeTags.IS_FIRE))return true;
        return super.isIn(tag);
    }
}
