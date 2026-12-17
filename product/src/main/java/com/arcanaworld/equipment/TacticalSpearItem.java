package com.arcanaworld.equipment;

import java.util.List;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;

/** File04 §3.5: tier2 base durability 650; one wear per successful ordinary hit. */
public final class TacticalSpearItem extends Item {
    public TacticalSpearItem(Settings settings) { super(settings); }
    @Override public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) { return true; }
    @Override public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if(stack.contains(ProductComponents.TRAINING_LOAN))return;
        stack.damage(1, attacker, EquipmentSlot.MAINHAND);
    }
    @Override public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        if(stack.contains(ProductComponents.TRAINING_LOAN))tooltip.add(Text.translatable("item.arcanaworld.borrowed_equipment"));
        tooltip.add(Text.translatable("item.arcanaworld.arcana_spear.anti_charge"));
        tooltip.add(Text.translatable("item.arcanaworld.arcana_spear.close_range"));
    }
}
