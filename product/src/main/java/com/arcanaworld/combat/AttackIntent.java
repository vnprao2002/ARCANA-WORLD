package com.arcanaworld.combat;
import java.util.UUID;
/** Server-created capability shared by mobs, bosses and Spirit Beasts. */
public record AttackIntent(UUID target, Kind kind, long startsAt, long expiresAt) {
    public enum Kind { CHARGE, POUNCE }
    public AttackIntent {
        if (target == null || kind == null || startsAt < 0 || expiresAt <= startsAt)
            throw new IllegalArgumentException("Invalid attack intent");
    }
    public boolean threatens(UUID wielder, long tick) {
        return tick >= startsAt && tick < expiresAt && target.equals(wielder);
    }
}
