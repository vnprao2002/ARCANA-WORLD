package com.arcanaworld.vfx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VfxBudgetPolicyTest {
    @Test
    void normalAndUltimateHardCapsAreLocked() {
        assertEquals(150, VfxBudgetPolicy.effectiveBudget(
                VfxSkillClass.NORMAL, VfxQualityPreset.ULTRA, 60, 0));
        assertEquals(400, VfxBudgetPolicy.effectiveBudget(
                VfxSkillClass.ULTIMATE, VfxQualityPreset.ULTRA, 60, 0));
    }

    @Test
    void qualityTargetsAreCosmeticStartingValues() {
        assertEquals(45, VfxQualityPreset.LOW.normalParticleTarget());
        assertEquals(120, VfxQualityPreset.LOW.ultimateParticleTarget());
        assertEquals(90, VfxQualityPreset.MEDIUM.normalParticleTarget());
        assertEquals(240, VfxQualityPreset.MEDIUM.ultimateParticleTarget());
        assertEquals(150, VfxQualityPreset.HIGH.normalParticleTarget());
        assertEquals(400, VfxQualityPreset.HIGH.ultimateParticleTarget());
        assertEquals(150, VfxQualityPreset.ULTRA.normalParticleTarget());
        assertEquals(400, VfxQualityPreset.ULTRA.ultimateParticleTarget());
    }

    @Test
    void throttleUsesOneCombinedOrCondition() {
        assertFalse(VfxBudgetPolicy.isThrottled(45, 4));
        assertTrue(VfxBudgetPolicy.isThrottled(44, 4));
        assertTrue(VfxBudgetPolicy.isThrottled(60, 5));
        assertTrue(VfxBudgetPolicy.isThrottled(44, 5));
        assertEquals(200, VfxBudgetPolicy.effectiveBudget(
                VfxSkillClass.ULTIMATE, VfxQualityPreset.ULTRA, 40, 6));
    }

    @Test
    void invalidPresetFallsBackToHigh() {
        assertEquals(VfxQualityPreset.HIGH, VfxQualityPreset.parse(null));
        assertEquals(VfxQualityPreset.HIGH, VfxQualityPreset.parse("not-a-preset"));
        assertEquals(VfxQualityPreset.LOW, VfxQualityPreset.parse(" low "));
    }

    @Test
    void multipleEmittersShareOneNormalBudget() {
        VfxParticleBudget budget = new VfxParticleBudget(7L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);

        assertEquals(100, budget.tryEmit(100));
        assertEquals(50, budget.tryEmit(100));
        assertEquals(0, budget.tryEmit(1));
        assertEquals(150, budget.diagnostics().emittedParticles());
        assertEquals(51, budget.diagnostics().rejectedParticles());
        assertEquals(0, budget.diagnostics().remainingBudget());
    }

    @Test
    void repeatedPhaseRequestsShareUltimateBudget() {
        VfxParticleBudget budget = new VfxParticleBudget(9L, VfxSkillClass.ULTIMATE,
                VfxQualityPreset.HIGH, 60, 0);

        assertEquals(150, budget.tryEmit(150));
        assertEquals(150, budget.tryEmit(150));
        assertEquals(100, budget.tryEmit(200));
        assertEquals(0, budget.tryEmit(1));
        assertEquals(400, budget.diagnostics().emittedParticles());
        assertEquals(0, budget.diagnostics().remainingAllocation());
    }

    @Test
    void negativeRequestsAreRejectedAndDoNotIncreaseAllowance() {
        VfxParticleBudget budget = new VfxParticleBudget(1L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);
        assertEquals(0, budget.request(-10));
        assertEquals(10, budget.diagnostics().rejectedParticles());
        assertEquals(0, budget.diagnostics().grantedParticles());
    }

    @Test
    void qualityAndFpsChangesAreAppliedAtInstanceCreationWithoutDoubleThrottle() {
        VfxParticleBudget low = new VfxParticleBudget(2L, VfxSkillClass.NORMAL,
                VfxQualityPreset.LOW, 44, 5);
        assertEquals(23, low.effectiveBudget());
        assertEquals(23, low.tryEmit(150));
        assertTrue(low.diagnostics().throttled());
    }

    @Test
    void activeBudgetShrinksAndRecoversWithoutResettingEmittedHistory() {
        VfxParticleBudget budget = new VfxParticleBudget(10L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);

        assertEquals(100, budget.tryEmit(100));
        budget.updatePolicy(VfxQualityPreset.HIGH, 30, 0);
        assertEquals(75, budget.effectiveBudget());
        assertEquals(100, budget.emittedParticles());
        assertEquals(0, budget.tryEmit(1));
        assertTrue(budget.diagnostics().throttled());

        budget.updatePolicy(VfxQualityPreset.HIGH, 60, 0);
        assertEquals(150, budget.effectiveBudget());
        assertEquals(50, budget.tryEmit(100));
        assertEquals(150, budget.emittedParticles());
    }

    @Test
    void concurrentUltimateThrottleCanMoveDownAndBackUp() {
        VfxParticleBudget budget = new VfxParticleBudget(11L, VfxSkillClass.ULTIMATE,
                VfxQualityPreset.HIGH, 60, 4);
        assertEquals(400, budget.effectiveBudget());

        budget.updatePolicy(VfxQualityPreset.HIGH, 60, 5);
        assertEquals(200, budget.effectiveBudget());
        assertTrue(budget.diagnostics().throttled());
        assertEquals(200, budget.tryEmit(400));

        budget.updatePolicy(VfxQualityPreset.HIGH, 60, 4);
        assertEquals(400, budget.effectiveBudget());
        assertEquals(200, budget.tryEmit(400));
        assertEquals(400, budget.emittedParticles());
    }

    @Test
    void qualityChangesShareOneContext() {
        VfxParticleBudget budget = new VfxParticleBudget(12L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);
        assertEquals(100, budget.tryEmit(100));
        budget.updatePolicy(VfxQualityPreset.LOW, 60, 0);
        assertEquals(45, budget.effectiveBudget());
        assertEquals(0, budget.tryEmit(1));
        budget.updatePolicy(VfxQualityPreset.HIGH, 60, 0);
        assertEquals(50, budget.tryEmit(100));
    }

    @Test
    void ownedReservationsCanPartiallyEmitAndReleaseSafely() {
        VfxParticleBudget budget = new VfxParticleBudget(13L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);
        VfxParticleBudget.Reservation reservation = budget.reserve(100);
        assertEquals(100, reservation.remaining());
        assertEquals(40, budget.emit(reservation, 40));
        assertEquals(60, budget.release(reservation));
        assertEquals(60, budget.diagnostics().releasedParticles());
        assertEquals(0, budget.diagnostics().outstandingReservations());
        assertEquals(100, budget.tryEmit(100));
    }

    @Test
    void policyReductionReclaimsOutstandingReservations() {
        VfxParticleBudget budget = new VfxParticleBudget(14L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);
        VfxParticleBudget.Reservation reservation = budget.reserve(100);
        budget.updatePolicy(VfxQualityPreset.LOW, 60, 0);
        assertEquals(45, reservation.remaining());
        assertEquals(55, budget.diagnostics().releasedParticles());
        assertEquals(45, budget.emit(reservation, 100));
        assertEquals(0, budget.tryEmit(1));
    }

    @Test
    void legacyReservationCanBeFullyEmitted() {
        VfxParticleBudget budget = new VfxParticleBudget(15L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);

        assertEquals(10, budget.request(10));
        assertEquals(10, budget.emit(10));
        assertEquals(10, budget.emittedParticles());
        assertEquals(0, budget.diagnostics().outstandingReservations());
    }

    @Test
    void multipleLegacyReservationsRemainOrderedWhenFullyEmitted() {
        VfxParticleBudget budget = new VfxParticleBudget(16L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);

        assertEquals(10, budget.request(10));
        assertEquals(12, budget.request(12));
        assertEquals(22, budget.emit(22));
        assertEquals(0, budget.diagnostics().outstandingReservations());
    }

    @Test
    void legacyPartialEmissionCanSpanReservationsWithoutLeaking() {
        VfxParticleBudget budget = new VfxParticleBudget(17L, VfxSkillClass.NORMAL,
                VfxQualityPreset.HIGH, 60, 0);

        budget.request(10);
        budget.request(12);
        assertEquals(15, budget.emit(15));
        assertEquals(7, budget.diagnostics().outstandingReservations());
        assertEquals(7, budget.emit(7));
        assertEquals(0, budget.diagnostics().outstandingReservations());
    }
}
