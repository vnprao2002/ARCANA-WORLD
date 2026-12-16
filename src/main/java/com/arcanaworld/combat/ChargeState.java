package com.arcanaworld.combat;

/** Server-authored charge/leap state; ordinary movement is never guessed to be a charge. */
public interface ChargeState { boolean chargingOrLeaping(); }
