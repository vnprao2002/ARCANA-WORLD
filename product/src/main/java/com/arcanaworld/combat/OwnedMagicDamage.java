package com.arcanaworld.combat;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.entry.RegistryEntry;

/** Retains a server-confirmed player identity for delayed effects after logout. */
public class OwnedMagicDamage extends DamageSource {
    private final UUID playerOwner;
    public OwnedMagicDamage(RegistryEntry<DamageType> type,Entity attacker,UUID playerOwner){super(type,attacker);this.playerOwner=playerOwner;}
    public OwnedMagicDamage(RegistryEntry<DamageType> type,Entity direct,Entity attacker,UUID playerOwner){super(type,direct,attacker);this.playerOwner=playerOwner;}
    public UUID playerOwner(){return playerOwner;}
}
