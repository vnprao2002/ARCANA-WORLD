package com.arcanaworld.entities;

/** File08 §3.2 shared combat-state vocabulary; boss-only phases are not activated for mutants. */
public enum CombatPhase {
    IDLE, PATROL, ALERT, CHASE, MELEE_OR_RANGED_ATTACK, SPECIAL_ABILITY, STAGGERED, PHASE_TRANSITION, DEATH
}
