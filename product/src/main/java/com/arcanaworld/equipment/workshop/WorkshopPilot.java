package com.arcanaworld.equipment.workshop;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Read-only planner for the Village Apprentice pilot. Native inventory and persistence are separate. */
public final class WorkshopPilot {
    public static final int MAIN_SLOTS = 36;
    public static final String CREDIT = "arcanaworld:credit_token_1";
    public static final String EMBER = "arcanaworld:raw_ember";
    public static final String FLAME_INGOT = "arcanaworld:flame_forged_ingot";
    public static final String SPEAR = "arcanaworld:arcana_spear";

    public enum Offer { VILLAGE_SUPPLIES, FORGE_SPEAR }
    public enum Status { READY, ALREADY_CLAIMED, MISSING_INPUTS, NO_SPACE }

    /**
     * Snapshot of a main-inventory slot, not a serialized ItemStack. The future native adapter
     * must set plain=false for any stack not exactly the canonical default item/components.
     * Untouched slots must keep their original native components when applying a plan.
     */
    public record Slot(String id, int count, int limit, boolean plain) {
        public Slot {
            Objects.requireNonNull(id);
            if (limit < 1 || limit > 99 || count < 0 || count > limit || id.isEmpty() != (count == 0))
                throw new IllegalArgumentException("Invalid workshop slot");
        }
        public static Slot empty() { return new Slot("", 0, 64, true); }
        private Slot withCount(int next) {
            return next == 0 ? empty() : new Slot(id, next, limit, plain);
        }
    }

    public record Plan(Status status, List<Slot> slots) {}
    private record Amount(String id, int count, int defaultLimit) {}
    private static final List<Amount> QUEST_COST = List.of(
        stack("minecraft:coal",4), stack("minecraft:iron_ingot",2), stack("minecraft:wheat",8), stack(EMBER,2));
    private static final List<Amount> QUEST_REWARD = List.of(stack(CREDIT,150), stack("minecraft:bread",3));
    private static final List<Amount> FORGE_COST = List.of(
        stack(CREDIT,150), stack(FLAME_INGOT,2), stack("minecraft:stick",2));
    private static final List<Amount> FORGE_REWARD = List.of(new Amount(SPEAR,1,1));

    private WorkshopPilot() {}

    private static Amount stack(String id,int count) { return new Amount(id,count,64); }

    /** Quest-paid status must be read from the player's authoritative native receipt. */
    public static Plan plan(Offer offer,List<Slot> inventory,boolean questPaid) {
        Objects.requireNonNull(offer);
        var before=List.copyOf(inventory);
        if (before.size() != MAIN_SLOTS) throw new IllegalArgumentException("Expected main inventory");
        boolean quest=offer==Offer.VILLAGE_SUPPLIES;
        if (quest && questPaid) return new Plan(Status.ALREADY_CLAIMED,before);
        var draft=new ArrayList<>(before);
        for (var cost:quest?QUEST_COST:FORGE_COST)
            if (!remove(draft,cost)) return new Plan(Status.MISSING_INPUTS,before);
        for (var reward:quest?QUEST_REWARD:FORGE_REWARD)
            if (!insert(draft,reward)) return new Plan(Status.NO_SPACE,before);
        return new Plan(Status.READY,List.copyOf(draft));
    }

    private static boolean matches(Slot slot,Amount item) {
        return slot.plain() && slot.id().equals(item.id()) && slot.limit()==item.defaultLimit();
    }

    private static boolean remove(List<Slot> slots,Amount cost) {
        int left=cost.count();
        for (int i=0;i<slots.size() && left>0;i++) {
            var slot=slots.get(i);
            if (!matches(slot,cost)) continue;
            int n=Math.min(left,slot.count());
            slots.set(i,slot.withCount(slot.count()-n));
            left-=n;
        }
        return left==0;
    }

    private static boolean insert(List<Slot> slots,Amount reward) {
        int left=reward.count();
        for (int i=0;i<slots.size() && left>0;i++) {
            var slot=slots.get(i);
            if (!matches(slot,reward)) continue;
            int n=Math.min(left,slot.limit()-slot.count());
            slots.set(i,slot.withCount(slot.count()+n));
            left-=n;
        }
        for (int i=0;i<slots.size() && left>0;i++) {
            if (slots.get(i).count()!=0) continue;
            int n=Math.min(left,reward.defaultLimit());
            slots.set(i,new Slot(reward.id(),n,reward.defaultLimit(),true));
            left-=n;
        }
        return left==0;
    }
}
