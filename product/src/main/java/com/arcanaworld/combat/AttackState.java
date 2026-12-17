package com.arcanaworld.combat;

import java.util.UUID;

/** One AI-controlled attack window. Windup and locomotion do not open this window. */
public final class AttackState {
    private AttackIntent intent;
    private UUID generation;

    public UUID begin(UUID target, AttackIntent.Kind kind, long now, long expiresAt) {
        AttackIntent next = new AttackIntent(target, kind, now, expiresAt);
        generation = UUID.randomUUID();
        intent = next;
        return generation;
    }

    /** A late stop callback from an older goal cannot cancel its replacement. */
    public void end(UUID token) {
        if (generation != null && generation.equals(token)) intent = null;
    }

    public AttackIntent active(long now) {
        if (intent != null && now >= intent.expiresAt()) intent = null;
        return intent != null && now >= intent.startsAt() ? intent : null;
    }
}
