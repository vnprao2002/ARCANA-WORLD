package com.arcanaworld.equipment;
import com.arcanaworld.combat.AttackIntent;
import java.util.UUID;
/** File04 section3.3 and Owner-approved Anti-Charge contract. */
public final class SpearDamage {
    private SpearDamage() {}
    public static double multiplier(double distance, UUID wielder, AttackIntent intent, long tick) {
        if (!Double.isFinite(distance) || distance < 0 || wielder == null || tick < 0)
            throw new IllegalArgumentException("Invalid authoritative hit");
        if (distance > 4.5) return 0;
        return (distance < 1.8 ? .80 : 1) * (intent != null && intent.threatens(wielder, tick) ? 1.25 : 1);
    }
}
