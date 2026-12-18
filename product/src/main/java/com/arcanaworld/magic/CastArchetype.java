package com.arcanaworld.magic;

/** Full File03 numbering; presentation archetype never substitutes for the skill executor. */
public enum CastArchetype {
    INSTANT, ENVIRONMENTAL, SEQUENTIAL, SUMMONING, SKYFALL, GROUND_ERUPTION, ORGANIC,
    CHAIN, MULTI_POINT, EMERGENCE, TRANSFORMATION, SUSPENSION, INVISIBLE, CONSTELLATION, RECURSIVE;
    public static CastArchetype numbered(int code){
        if(code<1||code>15)throw new IllegalArgumentException("Unknown cast archetype: "+code);
        return values()[code-1];
    }
}
