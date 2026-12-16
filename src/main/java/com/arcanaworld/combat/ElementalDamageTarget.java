package com.arcanaworld.combat;
/** Explicit school identity avoids damage-type or display-name guesses. */
public interface ElementalDamageTarget { float elementalDamage(String school,float amount); }
