package com.arcanaworld.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Official Soulbound Organization Identification Card (SSOT Phase 2).
 *
 * Characteristics:
 * - Soulbound: bound to the owner, retained upon death without dropping or duplicating.
 * - Displays cardholder name, organization, serial number, registration date, and clearance rank.
 * - Stack size: 1.
 */
public class ArcanaIdCardItem extends Item {

    public static final String NBT_HOLDER = "Cardholder";
    public static final String NBT_ORG = "Organization";
    public static final String NBT_SERIAL = "Serial";
    public static final String NBT_DATE = "IssueDate";
    public static final String NBT_RANK = "Rank";

    public static java.util.function.Consumer<ItemStack> CLIENT_OPENER = null;

    public ArcanaIdCardItem(Settings settings) {
        super(settings.maxCount(1));
    }

    public static NbtCompound buildCardNbt(String holder, String org, String serial, String date, String rank) {
        NbtCompound tag = new NbtCompound();
        tag.putString(NBT_HOLDER, holder != null ? holder : "Unknown Initiate");
        tag.putString(NBT_ORG, org != null ? org : "Hunter Association");
        tag.putString(NBT_SERIAL, serial != null ? serial : "AW-0000-NONE");
        tag.putString(NBT_DATE, date != null ? date : "Standard Era");
        tag.putString(NBT_RANK, rank != null ? rank : "F-Rank Initiate");
        return tag;
    }

    public static ItemStack createCard(String holder, String org, String serial, String date, String rank) {
        Item item = com.arcanaworld.content.ArcanaItemRegistry.get("arcana_id_card");
        ItemStack stack = new ItemStack(item != null ? item : net.minecraft.item.Items.PAPER);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(buildCardNbt(holder, org, serial, date, rank)));
        return stack;
    }

    public static void buildTooltipLines(NbtCompound tag, List<Text> tooltip) {
        String holder = tag.contains(NBT_HOLDER, NbtElement.STRING_TYPE) ? tag.getString(NBT_HOLDER) : "Unassigned";
        String org = tag.contains(NBT_ORG, NbtElement.STRING_TYPE) ? tag.getString(NBT_ORG) : "Hunter Association";
        String serial = tag.contains(NBT_SERIAL, NbtElement.STRING_TYPE) ? tag.getString(NBT_SERIAL) : "AW-PENDING";
        String date = tag.contains(NBT_DATE, NbtElement.STRING_TYPE) ? tag.getString(NBT_DATE) : "Unknown";
        String rank = tag.contains(NBT_RANK, NbtElement.STRING_TYPE) ? tag.getString(NBT_RANK) : "Initiate";

        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_title", "§6§lArcana Identification Card"));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_holder", "§7Cardholder: §f%s", holder));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_org", "§7Organization: §b%s", org));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_rank", "§7Clearance: §a%s", rank));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_serial", "§7Serial No: §e%s", serial));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_date", "§7Issue Date: §8%s", date));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_soulbound", "§d§o[Soulbound - Bound to Owner]"));
        tooltip.add(Text.translatableWithFallback("item.arcanaworld.arcana_id_card.tooltip_soulbound_desc", "§8Retained upon death. Cannot be traded or lost."));
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        NbtComponent customData = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        buildTooltipLines(customData.copyNbt(), tooltip);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient && CLIENT_OPENER != null) {
            CLIENT_OPENER.accept(stack);
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
