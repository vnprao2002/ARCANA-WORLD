package com.arcanaworld.combat;

/** A service actor that never occupies a spell target slot. Independent of physical collision. */
public interface NoncombatServiceNpc {
    static boolean canTarget(Object entity){
        return !(entity instanceof NoncombatServiceNpc);
    }
}
