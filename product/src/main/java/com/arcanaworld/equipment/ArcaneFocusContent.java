package com.arcanaworld.equipment;

import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE;

/** Crystalline Spell Focus, Item 202. It never executes or learns a spell by itself. */
public final class ArcaneFocusContent {
    public static final Identifier ID=Identifier.of("arcanaworld","arcane_focus");

    // Player base values are 1 damage, 4 attacks/s and 3 blocks of attack reach.
    public static final Item FOCUS=new FocusItem(new Item.Settings().maxDamage(ArcaneFocusRules.TIER_THREE_DURABILITY).attributeModifiers(
        AttributeModifiersComponent.builder()
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,3.0,ADD_VALUE),
                AttributeModifierSlot.MAINHAND)
            .add(EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID,-2.6,ADD_VALUE),
                AttributeModifierSlot.MAINHAND)
            .add(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
                new EntityAttributeModifier(Identifier.of("arcanaworld","focus_reach"),-.5,ADD_VALUE),
                AttributeModifierSlot.MAINHAND)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(Identifier.of("arcanaworld","focus_melee_penalty"),
                    -ArcaneFocusRules.MELEE_PENALTY,ADD_MULTIPLIED_TOTAL),
                AttributeModifierSlot.MAINHAND)
            .build()));

    private ArcaneFocusContent(){}

    public static void register(){
        Registry.register(Registries.ITEM,ID,FOCUS);
    }

    /** Sample the authoritative held slot, never a client-provided item or modifier. */
    public static ArcaneFocusRules.CastFocus snapshot(PlayerEntity player){
        var stack=player.getMainHandStack();
        return ArcaneFocusRules.snapshot(stack.isOf(FOCUS),stack.getDamage(),stack.getMaxDamage());
    }

    /** Damage-source gate: never scale spell, projectile or unrelated periodic damage. */
    public static float scaleDamagedMelee(DamageSource source,float amount){
        if(source.isOf(DamageTypes.PLAYER_ATTACK)&&source.getAttacker() instanceof ServerPlayerEntity player){
            var stack=player.getMainHandStack();
            if(stack.isOf(FOCUS)&&ArcaneFocusRules.damaged(stack.getDamage(),stack.getMaxDamage()))
                return (float)(amount*ArcaneFocusRules.DAMAGED_MELEE_MULTIPLIER);
        }
        return amount;
    }

    private static final class FocusItem extends Item {
        private static final String KEY="item.arcanaworld.arcane_focus.";

        private FocusItem(Settings settings){super(settings);}

        // PlayerEntity calls postDamageEntity on accepted ordinary melee, never on a spell cast.
        @Override public boolean postHit(ItemStack stack,LivingEntity target,LivingEntity attacker){return true;}

        @Override public void postDamageEntity(ItemStack stack,LivingEntity target,LivingEntity attacker){
            if(!(attacker instanceof ServerPlayerEntity player)||player.isCreative()||player.getMainHandStack()!=stack
                    ||ArcaneFocusRules.damaged(stack.getDamage(),stack.getMaxDamage()))return;
            int wear=EnchantmentHelper.getItemDamage(player.getServerWorld(),stack,1);
            int damage=ArcaneFocusRules.damageAfterOrdinaryHit(stack.getDamage(),stack.getMaxDamage(),wear);
            if(damage!=stack.getDamage())stack.setDamage(damage);
        }

        @Override public void appendTooltip(ItemStack stack,TooltipContext context,List<Text> tooltip,TooltipType type){
            if(ArcaneFocusRules.damaged(stack.getDamage(),stack.getMaxDamage()))
                tooltip.add(Text.translatable(KEY+"damaged"));
            else tooltip.add(Text.translatable(KEY+"main_hand"));
            tooltip.add(Text.translatable(KEY+"melee_tradeoff"));
        }
    }
}
