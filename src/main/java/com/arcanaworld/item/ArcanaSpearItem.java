package com.arcanaworld.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.List;

/** Official Tier2 spear. Loan restrictions attach to a typed stack, never all instances of this item. */
public final class ArcanaSpearItem extends Item {
    public ArcanaSpearItem(Settings settings){super(settings);}
    @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){
        if(!LoanComponents.borrowed(stack))stack.damage(1,attacker,EquipmentSlot.MAINHAND);
        return true;
    }
    @Override public boolean isEnchantable(ItemStack stack){return !LoanComponents.borrowed(stack)&&super.isEnchantable(stack);}
    @Override public boolean canRepair(ItemStack stack,ItemStack ingredient){
        var id=net.minecraft.registry.Registries.ITEM.getId(ingredient.getItem()).toString();
        return !LoanComponents.borrowed(stack)&&java.util.Set.of("arcanaworld:gale_copper_ingot","arcanaworld:raw_ember","arcanaworld:raw_aquamarine","arcanaworld:raw_terran","arcanaworld:raw_verdant","arcanaworld:raw_gale_quartz").contains(id);
    }
    @Override public void appendTooltip(ItemStack stack,TooltipContext context,List<Text> tooltip,TooltipType type){
        super.appendTooltip(stack,context,tooltip,type);
        if(LoanComponents.borrowed(stack)){
            tooltip.add(Text.translatable("interface.arcanaworld.borrowed_equipment").formatted(Formatting.GOLD));
            tooltip.add(Text.translatable("interface.arcanaworld.borrowed_limits").formatted(Formatting.GRAY));
        }
    }
}
