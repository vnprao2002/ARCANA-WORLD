package com.arcanaworld.infusion;
import com.arcanaworld.player.PlayerStateStore;

import java.util.UUID;

/** OAD-R2-02: nonfatal threshold shield, never a lifesaving source. */
public final class LastStand {
    public static final String ICD = "infusion:last_stand";
    public static boolean crossed(double before, double after, double maxHealth) {
        return Double.isFinite(before) && Double.isFinite(after) && Double.isFinite(maxHealth)
                && maxHealth > 0 && before >= maxHealth * .20 && after > 0 && after < maxHealth * .20 && after < before;
    }
    public static boolean trigger(PlayerStateStore store, UUID id, double before, double after, double maxHealth, boolean equipped) {
        if (!equipped || !crossed(before, after, maxHealth) || !store.ready(id, ICD)) return false;
        store.lastStandShield(id, maxHealth * .15, 80);
        store.cooldown(id, ICD, 3600);
        return true;
    }
    private LastStand() {}
}
