package com.arcanaworld.combat;

/** Shared Boss/mini-boss adapter; no entity-ID-specific CC classifier. */
public interface BossControlTarget {
    BossControl.Rank controlRank();
    boolean controlPhaseTransition();
}
