package com.arcanaworld.combat;

import java.util.Locale;

/** Canonical File03 §6.2 identities, not arbitrary replacement potion IDs. */
public enum StatusKey {
    BURN,WET,CHILL,FREEZE,ROOTED,ELECTROCUTED,ACID_CORROSION,BLEEDING,GROUNDED,TEMPORAL_SLOW,ENTROPY_MARK;
    public String id(){return "arcanaworld:"+name().toLowerCase(Locale.ROOT);}
    public boolean periodic(){return this==BURN||this==BLEEDING;}
    public boolean interrupts(){return this==FREEZE||this==ELECTROCUTED;}
    public boolean restrictsGroundMovement(){return this==FREEZE||this==ROOTED||this==ELECTROCUTED;}
    public boolean diminishing(){return switch(this){case FREEZE,ROOTED,ELECTROCUTED,GROUNDED,TEMPORAL_SLOW->true;default->false;};}
}
