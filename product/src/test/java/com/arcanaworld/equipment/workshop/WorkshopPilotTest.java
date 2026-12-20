package com.arcanaworld.equipment.workshop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import static com.arcanaworld.equipment.workshop.WorkshopPilot.*;
import static org.junit.jupiter.api.Assertions.*;

class WorkshopPilotTest {
    private static ArrayList<Slot> inventory() {
        return new ArrayList<>(Collections.nCopies(MAIN_SLOTS,Slot.empty()));
    }
    private static Slot stack(String id,int n) { return new Slot(id,n,64,true); }
    private static int sum(List<Slot> slots,String id) {
        return slots.stream().filter(s->s.id().equals(id)).mapToInt(Slot::count).sum();
    }
    private static ArrayList<Slot> questInputs() {
        var in=inventory();
        in.set(0,stack("minecraft:coal",4));in.set(1,stack("minecraft:iron_ingot",2));
        in.set(2,stack("minecraft:wheat",8));in.set(3,stack(EMBER,2));return in;
    }

    @Test void questPays150CopperCreditsAndBreadInOnePlan() {
        var in=questInputs();
        var before=List.copyOf(in);
        var payout=plan(Offer.VILLAGE_SUPPLIES,in,false);
        assertEquals(Status.READY,payout.status());
        assertEquals(List.of(64,64,22),payout.slots().stream().filter(s->s.id().equals(CREDIT)).map(Slot::count).toList());
        assertEquals(3,sum(payout.slots(),"minecraft:bread"));
        assertEquals(0,sum(payout.slots(),EMBER));
        assertEquals(0,sum(payout.slots(),"minecraft:coal"));
        assertEquals(0,sum(payout.slots(),"minecraft:iron_ingot"));
        assertEquals(0,sum(payout.slots(),"minecraft:wheat"));
        assertEquals(before,in);
    }

    @Test void replayMarkerRejectsEvenWhenIngredientsHaveBeenReplaced() {
        var in=questInputs();
        assertEquals(new Plan(Status.ALREADY_CLAIMED,List.copyOf(in)),plan(Offer.VILLAGE_SUPPLIES,in,true));
    }

    @Test void noSpaceForLastOutputLeavesAllInputsAndCreditsUnchanged() {
        var in=questInputs();
        in.set(0,stack("minecraft:coal",5));in.set(1,stack("minecraft:iron_ingot",3));
        in.set(2,stack("minecraft:wheat",9));
        for(int i=4;i<MAIN_SLOTS-2;i++)in.set(i,stack("minecraft:dirt",64));
        var before=List.copyOf(in);
        assertEquals(new Plan(Status.NO_SPACE,before),plan(Offer.VILLAGE_SUPPLIES,in,false));
        assertEquals(before,in);
    }

    @Test void fullQuestInventoryWorksWhenExactDebitsFreeEnoughSlots() {
        var in=questInputs();
        for(int i=4;i<MAIN_SLOTS;i++)in.set(i,stack("minecraft:dirt",64));
        var payout=plan(Offer.VILLAGE_SUPPLIES,in,false);
        assertEquals(Status.READY,payout.status());
        assertEquals(150,sum(payout.slots(),CREDIT));
        assertEquals(3,sum(payout.slots(),"minecraft:bread"));
    }

    @Test void forgingSpendsExactFeeAndKeepsExistingCustomizedSpear() {
        var in=new ArrayList<>(plan(Offer.VILLAGE_SUPPLIES,questInputs(),false).slots());
        var borrowed=new Slot(SPEAR,1,1,false);
        in.set(6,borrowed);
        in.set(7,stack(FLAME_INGOT,3));in.set(8,stack("minecraft:stick",5));
        var forge=plan(Offer.FORGE_SPEAR,in,true);
        assertEquals(Status.READY,forge.status());
        assertEquals(0,sum(forge.slots(),CREDIT));
        assertEquals(1,sum(forge.slots(),FLAME_INGOT));assertEquals(3,sum(forge.slots(),"minecraft:stick"));
        assertEquals(borrowed,forge.slots().get(6));
        assertTrue(forge.slots().contains(new Slot(SPEAR,1,1,true)));
        assertEquals(2,sum(forge.slots(),SPEAR));
    }

    @Test void rejectsShortFeeOrCustomizedIngredientWithoutDebitingOtherInputs() {
        var in=inventory();
        in.set(0,stack(CREDIT,64));in.set(1,stack(CREDIT,64));in.set(2,stack(CREDIT,21));
        in.set(3,stack("minecraft:stick",2));in.set(4,stack(FLAME_INGOT,2));
        assertEquals(new Plan(Status.MISSING_INPUTS,List.copyOf(in)),plan(Offer.FORGE_SPEAR,in,false));
        in.set(2,stack(CREDIT,22));in.set(4,new Slot(FLAME_INGOT,2,64,false));
        assertEquals(new Plan(Status.MISSING_INPUTS,List.copyOf(in)),plan(Offer.FORGE_SPEAR,in,false));
    }
}
