package com.arcanaworld.vfx;

/**
 * Per-instance accounting context shared by all emitters and phases that use the
 * same lifecycle instance. It is deliberately independent of Minecraft classes so
 * policy and accounting can be tested without launching a client.
 */
public final class VfxParticleBudget {
    /** Owned reservation for deferred emitters. Immediate paths should use {@link #tryEmit(int)}. */
    public static final class Reservation {
        private final VfxParticleBudget owner;
        private int remaining;
        private boolean active = true;

        private Reservation(VfxParticleBudget owner, int remaining) {
            this.owner = owner;
            this.remaining = remaining;
        }

        public int remaining() {
            return remaining;
        }
    }

    private final long instanceId;
    private final VfxSkillClass skillClass;
    private final int hardCap;
    private int effectiveBudget;
    private boolean throttled;
    private float cosmeticScale = 1.0f;
    private int requestedParticles;
    private int grantedParticles;
    private int emittedParticles;
    private int rejectedParticles;
    private int outstandingReservations;
    private int releasedParticles;
    private final java.util.List<Reservation> reservations = new java.util.ArrayList<>();
    private final java.util.List<Reservation> legacyReservations = new java.util.ArrayList<>();

    public VfxParticleBudget(long instanceId, VfxSkillClass skillClass,
                             VfxQualityPreset preset, int clientFps,
                             int simultaneousExplodingUltimates) {
        this.instanceId = instanceId;
        this.skillClass = skillClass == null ? VfxSkillClass.NORMAL : skillClass;
        this.hardCap = this.skillClass == VfxSkillClass.ULTIMATE
                ? VfxBudgetPolicy.ULTIMATE_HARD_CAP : VfxBudgetPolicy.NORMAL_HARD_CAP;
        updatePolicy(preset, clientFps, simultaneousExplodingUltimates, 1.0f);
    }

    /**
     * Updates the allowance without resetting historical accounting. A distance scale below
     * one is a cosmetic reduction; it can never raise the configured hard cap.
     */
    public synchronized void updatePolicy(VfxQualityPreset preset, int clientFps,
                                          int simultaneousExplodingUltimates,
                                          float distanceScale) {
        float safeScale = Math.max(0.0f, Math.min(1.0f, distanceScale));
        int policyBudget = VfxBudgetPolicy.effectiveBudget(
                skillClass, preset, clientFps, simultaneousExplodingUltimates);
        effectiveBudget = Math.max(0, Math.min(hardCap, Math.round(policyBudget * safeScale)));
        cosmeticScale = safeScale;
        throttled = VfxBudgetPolicy.isThrottled(clientFps, simultaneousExplodingUltimates);
        reclaimExcessReservations();
    }

    public synchronized void updatePolicy(VfxQualityPreset preset, int clientFps,
                                          int simultaneousExplodingUltimates) {
        updatePolicy(preset, clientFps, simultaneousExplodingUltimates, 1.0f);
    }

    /** Reserves part of the shared allowance for a legacy synchronous emitter. */
    public synchronized int request(int amount) {
        Reservation reservation = reserveInternal(amount);
        if (reservation.remaining > 0) {
            reservations.add(reservation);
            legacyReservations.add(reservation);
        }
        return reservation.remaining;
    }

    /** Creates an owned reservation for deferred emission and cancellation. */
    public synchronized Reservation reserve(int amount) {
        Reservation reservation = reserveInternal(amount);
        if (reservation.remaining > 0) reservations.add(reservation);
        return reservation;
    }

    private Reservation reserveInternal(int amount) {
        if (amount <= 0) {
            if (amount < 0) {
                rejectedParticles += Math.abs(amount);
            }
            return new Reservation(this, 0);
        }
        requestedParticles += amount;
        int grant = Math.min(amount, Math.max(0, effectiveBudget - emittedParticles - outstandingReservations));
        grantedParticles += grant;
        outstandingReservations += grant;
        rejectedParticles += amount - grant;
        return new Reservation(this, grant);
    }

    /** Marks already-granted legacy particles as actually emitted. */
    public synchronized int emit(int amount) {
        if (amount <= 0) {
            if (amount < 0) {
                rejectedParticles += Math.abs(amount);
            }
            return 0;
        }
        int remaining = amount;
        int accepted = 0;
        for (int i = 0; i < legacyReservations.size() && remaining > 0;) {
            Reservation reservation = legacyReservations.get(i);
            int emitted = emitInternal(reservation, remaining);
            accepted += emitted;
            remaining -= emitted;
            // emitInternal() owns reservation removal. Keep the same index when it
            // removes the current item; advance only when it remains outstanding.
            if (reservation.active && reservation.remaining > 0) i++;
        }
        if (remaining > 0) rejectedParticles += remaining;
        return accepted;
    }

    /** Emits from an owned reservation without allowing policy changes to bypass the budget. */
    public synchronized int emit(Reservation reservation, int amount) {
        if (reservation == null || reservation.owner != this || !reservation.active) {
            if (amount > 0) rejectedParticles += amount;
            return 0;
        }
        int accepted = emitInternal(reservation, amount);
        if (amount > accepted) rejectedParticles += amount - accepted;
        return accepted;
    }

    private int emitInternal(Reservation reservation, int amount) {
        if (amount <= 0) {
            if (amount < 0) rejectedParticles += Math.abs(amount);
            return 0;
        }
        int allowance = Math.max(0, effectiveBudget - emittedParticles);
        int accepted = Math.min(amount, Math.min(reservation.remaining, allowance));
        reservation.remaining -= accepted;
        emittedParticles += accepted;
        outstandingReservations -= accepted;
        if (reservation.remaining == 0) {
            reservation.active = false;
            reservations.remove(reservation);
            legacyReservations.remove(reservation);
        }
        return accepted;
    }

    /** Releases unused owned reservation capacity; already emitted particles are never released. */
    public synchronized int release(Reservation reservation) {
        if (reservation == null || reservation.owner != this || !reservation.active) return 0;
        int released = reservation.remaining;
        reservation.remaining = 0;
        reservation.active = false;
        outstandingReservations -= released;
        releasedParticles += released;
        reservations.remove(reservation);
        legacyReservations.remove(reservation);
        return released;
    }

    public synchronized int cancel(Reservation reservation) {
        return release(reservation);
    }

    /** Convenience operation for direct particle APIs that emit immediately. */
    public synchronized int tryEmit(int amount) {
        Reservation reservation = reserveInternal(amount);
        return emitInternal(reservation, reservation.remaining);
    }

    private void reclaimExcessReservations() {
        int excess = Math.max(0, outstandingReservations - Math.max(0, effectiveBudget - emittedParticles));
        for (int i = reservations.size() - 1; i >= 0 && excess > 0; i--) {
            Reservation reservation = reservations.get(i);
            int reclaimed = Math.min(excess, reservation.remaining);
            reservation.remaining -= reclaimed;
            excess -= reclaimed;
            outstandingReservations -= reclaimed;
            releasedParticles += reclaimed;
            if (reservation.remaining == 0) {
                reservation.active = false;
                reservations.remove(i);
                legacyReservations.remove(reservation);
            }
        }
    }

    public synchronized VfxBudgetDiagnostics diagnostics() {
        return new VfxBudgetDiagnostics(instanceId, skillClass, hardCap, effectiveBudget,
                requestedParticles, grantedParticles, emittedParticles, rejectedParticles,
                outstandingReservations, releasedParticles, cosmeticScale, throttled);
    }

    public synchronized int effectiveBudget() {
        return effectiveBudget;
    }

    public synchronized int emittedParticles() {
        return emittedParticles;
    }
}
