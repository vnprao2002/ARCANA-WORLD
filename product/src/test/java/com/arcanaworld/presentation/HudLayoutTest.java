package com.arcanaworld.presentation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudLayoutTest {
    @Test void fitsBesideHotbarWithoutTouchingLeftOffHand() {
        var hud=HudLayout.fit(640,360,true);
        assertEquals(21,hud.slot());
        assertTrue(hud.x()+hud.width()<320-HudLayout.HOTBAR_HALF-HudLayout.OFF_HAND_SPACE);
        assertEquals(hud.y()+hud.slot()+2,hud.manaY());
        assertTrue(hud.manaY()+4<360-2);
    }
    @Test void normalWindowUsesLeftSideWithoutCoveringHotbar() {
        var hud=HudLayout.fit(427,240,false);
        assertTrue(hud.x()+hud.width()<427/2-HudLayout.HOTBAR_HALF);
        assertEquals(21,hud.slot());
        assertTrue(hud.castY()>120);
    }
    @Test void highGuiScaleReservesTallVanillaHudFootprint() {
        for(boolean offHand:new boolean[]{false,true}){
            var hud=HudLayout.fit(214,120,offHand);
            assertEquals(8,hud.x());
            assertTrue(hud.manaY()+4<120-64);
            assertTrue(hud.x()+hud.width()<214);
            assertTrue(hud.castY()+4<120-60);
        }
    }
    @Test void sweepOfSupportedScaledSizesKeepsHudOnscreen() {
        for(int w=116;w<=960;w+=7)for(int h=102;h<=540;h+=9)for(boolean offHand:new boolean[]{true,false}){
            var hud=HudLayout.fit(w,h,offHand);
            assertTrue(hud.x()>=0&&hud.x()+hud.width()<=w);
            assertTrue(hud.y()>=0&&hud.manaY()+4<h);
            boolean aboveVanilla=hud.manaY()+4<=h-68;
            boolean besideVanilla=hud.x()+hud.width()<w/2-HudLayout.HOTBAR_HALF-(offHand?HudLayout.OFF_HAND_SPACE:0);
            assertTrue(aboveVanilla||besideVanilla);
        }
    }
}
