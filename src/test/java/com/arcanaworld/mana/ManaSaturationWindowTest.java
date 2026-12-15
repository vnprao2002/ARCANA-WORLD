package com.arcanaworld.mana;

import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ManaSaturationWindowTest {

    @Test
    @DisplayName("Capsule follows 6.0s group cooldown and 30.0s stepped saturation decay")
    void testSteppedSaturationDecay() {
        ManaSaturationWindow window = new ManaSaturationWindow();
        long t = 1000L;

        // Use 1 (t = 0.0s): 100% -> +60.0 mana
        assertTrue(window.canUse(t));
        float mana1 = window.useCapsule(t, false);
        assertEquals(60.0f, mana1, 0.001f);
        assertEquals(1, window.getUseCountInWindow());

        // Cooldown check: cannot use at t + 60 ticks (3.0s)
        assertFalse(window.canUse(t + 60));
        assertEquals(60, window.getCooldownRemainingTicks(t + 60));

        // Use 2 (t = 6.0s / 120 ticks): 100% -> +60.0 mana
        t += 120;
        assertTrue(window.canUse(t));
        float mana2 = window.useCapsule(t, false);
        assertEquals(60.0f, mana2, 0.001f);
        assertEquals(2, window.getUseCountInWindow());

        // Use 3 (t = 12.0s / 240 ticks): 50% -> +30.0 mana
        t += 120;
        assertTrue(window.canUse(t));
        float mana3 = window.useCapsule(t, false);
        assertEquals(30.0f, mana3, 0.001f);
        assertEquals(3, window.getUseCountInWindow());

        // Use 4 (t = 18.0s / 360 ticks): 50% -> +30.0 mana
        t += 120;
        assertTrue(window.canUse(t));
        float mana4 = window.useCapsule(t, false);
        assertEquals(30.0f, mana4, 0.001f);
        assertEquals(4, window.getUseCountInWindow());

        // Use 5 (t = 24.0s / 480 ticks): 25% floor -> +15.0 mana
        t += 120;
        assertTrue(window.canUse(t));
        float mana5 = window.useCapsule(t, false);
        assertEquals(15.0f, mana5, 0.001f);
        assertEquals(5, window.getUseCountInWindow());

        // Total accumulated = 60 + 60 + 30 + 30 + 15 = 195.0
        assertEquals(195.0f, mana1 + mana2 + mana3 + mana4 + mana5, 0.001f);
    }

    @Test
    @DisplayName("Master Apothecary flag increases capsule yield by +15%")
    void testMasterApothecaryYield() {
        ManaSaturationWindow window = new ManaSaturationWindow();
        long t = 2000L;

        // Use 1: +69.0 mana (60.0 * 1.15)
        float mana1 = window.useCapsule(t, true);
        assertEquals(69.0f, mana1, 0.001f);

        // Use 2: +69.0 mana
        t += 120;
        float mana2 = window.useCapsule(t, true);
        assertEquals(69.0f, mana2, 0.001f);

        // Use 3: +34.5 mana
        t += 120;
        float mana3 = window.useCapsule(t, true);
        assertEquals(34.5f, mana3, 0.001f);
    }

    @Test
    @DisplayName("Window automatically resets after 30.0s (600 ticks) from first use")
    void testWindowAutoReset() {
        ManaSaturationWindow window = new ManaSaturationWindow();
        long startTick = 5000L;

        // Use 1
        window.useCapsule(startTick, false);
        assertEquals(1, window.getUseCountInWindow());

        // Advance 600 ticks (30.0s)
        long newWindowTick = startTick + 600;
        assertTrue(window.canUse(newWindowTick));

        // Use 1 of new window: should receive 100% (+60.0)
        float resetMana = window.useCapsule(newWindowTick, false);
        assertEquals(60.0f, resetMana, 0.001f);
        assertEquals(1, window.getUseCountInWindow());
    }

    @Test
    @DisplayName("Death resets window use count to 0")
    void testResetOnDeath() {
        ManaSaturationWindow window = new ManaSaturationWindow();
        window.useCapsule(1000L, false);
        window.useCapsule(1120L, false);
        assertEquals(2, window.getUseCountInWindow());

        window.resetOnDeath();
        assertEquals(0, window.getUseCountInWindow());
    }

    @Test
    @DisplayName("NBT serialization and deserialization preserves state")
    void testNbtPersistence() {
        ManaSaturationWindow window = new ManaSaturationWindow();
        window.useCapsule(1000L, false);
        window.useCapsule(1120L, false);

        NbtCompound nbt = new NbtCompound();
        window.writeNbt(nbt);

        ManaSaturationWindow restored = new ManaSaturationWindow();
        restored.readNbt(nbt);

        assertEquals(2, restored.getUseCountInWindow());
        assertEquals(1000L, restored.getWindowStartTick());
        assertEquals(1120L, restored.getLastUseTick());
    }
}
