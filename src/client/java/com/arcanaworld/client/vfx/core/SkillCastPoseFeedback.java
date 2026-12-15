package com.arcanaworld.client.vfx.core;

import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.sound.ArcanaSoundEvents;
import net.minecraft.client.MinecraftClient;

/**
 * OPT-P3 Client Cast Pose & Weapon Swap Interrupt Tracker.
 * Tracks 3-phase cast pose (WINDUP -> RELEASE -> RECOVERY) and immediately cancels
 * active cast bar / pose state if the player swaps hotbar slots mid-swing.
 */
public final class SkillCastPoseFeedback {

    public enum PosePhase {
        IDLE,
        WINDUP,
        RELEASE,
        RECOVERY
    }

    private static PosePhase currentPhase = PosePhase.IDLE;
    private static int phaseTicksRemaining = 0;
    private static int lastSelectedSlot = -1;

    private SkillCastPoseFeedback() {}

    public static void beginCast(ArcanaSkill skill) {
        if (skill == null) {
            return;
        }
        if (skill.castTimeTicks() > 0) {
            currentPhase = PosePhase.WINDUP;
            phaseTicksRemaining = skill.castTimeTicks();
        } else {
            currentPhase = PosePhase.RELEASE;
            phaseTicksRemaining = 5;
        }
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null) {
            reset();
            return;
        }
        int selected = client.player.getInventory().selectedSlot;
        if (lastSelectedSlot != -1 && selected != lastSelectedSlot) {
            // Weapon Swap Interrupt: cleanly abort active cast/pose feedback
            if (currentPhase != PosePhase.IDLE || ArcanaClientState.get().isCasting()) {
                ArcanaClientState.get().cancelCastBar();
                client.player.playSound(ArcanaSoundEvents.UI_CAST_INTERRUPT, 0.55f, 1.25f);
            }
            reset();
        }
        lastSelectedSlot = selected;

        if (phaseTicksRemaining > 0) {
            phaseTicksRemaining--;
            if (phaseTicksRemaining == 0) {
                if (currentPhase == PosePhase.WINDUP) {
                    currentPhase = PosePhase.RELEASE;
                    phaseTicksRemaining = 4;
                } else if (currentPhase == PosePhase.RELEASE) {
                    currentPhase = PosePhase.RECOVERY;
                    phaseTicksRemaining = 5;
                } else {
                    currentPhase = PosePhase.IDLE;
                }
            }
        }
    }

    public static void reset() {
        currentPhase = PosePhase.IDLE;
        phaseTicksRemaining = 0;
    }

    public static PosePhase currentPhase() {
        return currentPhase;
    }

    public static int phaseTicksRemaining() {
        return phaseTicksRemaining;
    }

    /** Test helper simulating a hotbar slot swap without needing full MinecraftClient. */
    public static boolean checkSwapInterrupt(int previousSlot, int newSlot) {
        return previousSlot != -1 && previousSlot != newSlot;
    }
}
