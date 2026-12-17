package com.arcanaworld.mixin;

import com.arcanaworld.combat.AcidEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class StatusPersistenceMixin {
    @Inject(method="writeCustomDataToNbt",at=@At("TAIL"))
    private void arcanaworld$writeAcid(NbtCompound nbt,CallbackInfo callback){AcidEffects.write((LivingEntity)(Object)this,nbt);com.arcanaworld.combat.EntityCombatStatuses.write((LivingEntity)(Object)this,nbt);com.arcanaworld.combat.CombatConditions.write((LivingEntity)(Object)this,nbt);com.arcanaworld.magic.SpellAilments.write((LivingEntity)(Object)this,nbt);}
    @Inject(method="readCustomDataFromNbt",at=@At("TAIL"))
    private void arcanaworld$readAcid(NbtCompound nbt,CallbackInfo callback){AcidEffects.read((LivingEntity)(Object)this,nbt);com.arcanaworld.combat.EntityCombatStatuses.read((LivingEntity)(Object)this,nbt);com.arcanaworld.combat.CombatConditions.read((LivingEntity)(Object)this,nbt);com.arcanaworld.magic.SpellAilments.read((LivingEntity)(Object)this,nbt);}
}
