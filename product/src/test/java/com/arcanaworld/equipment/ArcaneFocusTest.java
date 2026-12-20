package com.arcanaworld.equipment;

import com.arcanaworld.magic.ProjectileFlight;
import java.io.InputStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ArcaneFocusTest {
    @Test void oneMainHandSnapshotDiscountsAndAcceleratesButNoEligibleHandLeavesBaseline(){
        var inactive=ArcaneFocusRules.snapshot(false,0,1200);
        assertSame(ArcaneFocusRules.CastFocus.NONE,inactive);
        assertEquals(100,inactive.manaCost(100,0));
        assertEquals(1.0,inactive.projectileSpeed(1.0),1e-9);

        var active=ArcaneFocusRules.snapshot(true,0,1200);
        assertSame(ArcaneFocusRules.CastFocus.MAIN_HAND,active);
        assertEquals(92,active.manaCost(100,0));
        assertEquals(1.10,active.projectileSpeed(1.0),1e-9);
        // Swapping away changes the next cast, not the earlier stored one.
        assertEquals(100,ArcaneFocusRules.snapshot(false,0,1200).manaCost(100,0));
        assertEquals(92,active.manaCost(100,0));
    }

    @Test void manaDiscountUsesTheSharedHardCapAndTheFiveManaMinimum(){
        var active=ArcaneFocusRules.snapshot(true,0,1200);
        assertEquals(77,active.manaCost(100,.15));
        assertEquals(60,active.manaCost(100,.39));
        assertEquals(60,active.manaCost(100,.40));
        assertEquals(5,active.manaCost(5,.40));
        assertThrows(IllegalArgumentException.class,()->active.manaCost(100,Double.NaN));
    }

    @Test void focusCarriesItsSpeedThroughTheRealProjectileIntegratorWithoutExtendingRange(){
        var off=ArcaneFocusRules.snapshot(false,0,1200);
        var on=ArcaneFocusRules.snapshot(true,0,1200);
        var origin=ProjectileFlight.Vector.ZERO;
        var heading=new ProjectileFlight.Vector(1,0,0);
        var normal=ProjectileFlight.straight(origin,heading,12,off.projectileSpeed(1.24));
        var boosted=ProjectileFlight.straight(origin,heading,12,on.projectileSpeed(1.24));
        var first=normal.advance((x,z)->true,false).orElseThrow();
        var fast=boosted.advance((x,z)->true,false).orElseThrow();
        assertEquals(first.end().x()*1.10,fast.end().x(),1e-9);
        while(!normal.snapshot().ended()) normal.advance((x,z)->true,false).orElseThrow();
        while(!boosted.snapshot().ended()) boosted.advance((x,z)->true,false).orElseThrow();
        assertEquals(12,normal.snapshot().position().x(),1e-9);
        assertEquals(12,boosted.snapshot().position().x(),1e-9);
    }

    @Test void tierThreeFocusWearsOnlyOnePointAndKeepsOneDurabilityForever(){
        int max=ArcaneFocusRules.TIER_THREE_DURABILITY;
        assertEquals(1200,max);
        assertEquals(1,ArcaneFocusRules.damageAfterOrdinaryHit(0,max,1));
        assertEquals(1198,ArcaneFocusRules.damageAfterOrdinaryHit(1198,max,0)); // Vanilla preserved the hit.
        assertEquals(1199,ArcaneFocusRules.damageAfterOrdinaryHit(1198,max,4)); // Never more than 1.
        assertEquals(1199,ArcaneFocusRules.damageAfterOrdinaryHit(1199,max,1));
        assertFalse(ArcaneFocusRules.damaged(1198,max));
        assertTrue(ArcaneFocusRules.damaged(1199,max));
        assertSame(ArcaneFocusRules.CastFocus.NONE,ArcaneFocusRules.snapshot(true,1199,max));
        assertSame(ArcaneFocusRules.CastFocus.MAIN_HAND,ArcaneFocusRules.snapshot(true,1198,max));
        assertEquals(.25,ArcaneFocusRules.DAMAGED_MELEE_MULTIPLIER,1e-9);
    }

    @Test void originalFocusTextureIsPackagedWithTheHandheldModel() throws Exception{
        try(InputStream image=getClass().getResourceAsStream("/assets/arcanaworld/textures/item/arcane_focus.png");
            InputStream model=getClass().getResourceAsStream("/assets/arcanaworld/models/item/arcane_focus.json")){
            assertNotNull(image);assertNotNull(model);
            assertArrayEquals(new byte[]{(byte)137,80,78,71,13,10,26,10},image.readNBytes(8));
            assertTrue(new String(model.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)
                .contains("arcanaworld:item/arcane_focus"));
        }
    }
}
