package com.arcanaworld.vfx;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VfxCoverageValidatorTest {
    private static VfxCoverageValidator.SkillRecord skill(String id, String school, boolean ultimate) {
        return new VfxCoverageValidator.SkillRecord(id, school, ultimate, id);
    }

    @Test
    void detectsMissingAndOrphanedRegistrations() {
        List<VfxCoverageValidator.SkillRecord> canonical = List.of(
                skill("arcanaworld:a", "a", false),
                skill("arcanaworld:b", "a", false),
                skill("arcanaworld:c", "a", false),
                skill("arcanaworld:d", "a", true)
        );
        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                canonical,
                List.of("arcanaworld:a", "arcanaworld:b", "arcanaworld:orphan"),
                List.of("arcanaworld:a", "arcanaworld:c", "arcanaworld:renderer_orphan")
        );
        assertTrue(report.missingGameplayIds().contains("arcanaworld:c"));
        assertTrue(report.orphanGameplayIds().contains("arcanaworld:orphan"));
        assertTrue(report.missingRendererIds().contains("arcanaworld:b"));
        assertTrue(report.orphanRendererIds().contains("arcanaworld:renderer_orphan"));
        assertFalse(report.passed());
    }

    @Test
    void detectsDuplicateAndInvalidEntries() {
        List<VfxCoverageValidator.SkillRecord> canonical = List.of(
                skill("arcanaworld:a", "a", false),
                skill("arcanaworld:a", "a", false),
                new VfxCoverageValidator.SkillRecord("bad-id", "a", true, "bad-vfx")
        );
        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                canonical,
                List.of("arcanaworld:a", "arcanaworld:a"),
                List.of("arcanaworld:a", "arcanaworld:a")
        );
        assertTrue(report.duplicateCanonicalIds().contains("arcanaworld:a"));
        assertTrue(report.duplicateGameplayIds().contains("arcanaworld:a"));
        assertTrue(report.duplicateRendererIds().contains("arcanaworld:a"));
        assertTrue(report.invalidVfxIds().contains("bad-id"));
        assertTrue(report.invalidVfxIds().contains("bad-vfx"));
    }

    @Test
    void validReferenceSetStillRequiresCanonicalCounts() {
        List<VfxCoverageValidator.SkillRecord> canonical = List.of(
                skill("arcanaworld:a", "a", false),
                skill("arcanaworld:b", "a", false),
                skill("arcanaworld:c", "a", false),
                skill("arcanaworld:d", "a", true)
        );
        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                canonical,
                List.of("arcanaworld:a", "arcanaworld:b", "arcanaworld:c", "arcanaworld:d"),
                List.of("arcanaworld:a", "arcanaworld:b", "arcanaworld:c", "arcanaworld:d")
        );
        assertTrue(report.invalidVfxIds().isEmpty());
        assertFalse(report.passed(), "Small fixtures must not masquerade as the 68-skill contract");
        assertTrue(report.failureMessage().contains("expected 51"));
    }

    @Test
    void detectsPerSchoolNormalUltimateMisclassification() {
        List<VfxCoverageValidator.SkillRecord> canonical = List.of(
                skill("arcanaworld:fire_a", "fire", false),
                skill("arcanaworld:fire_b", "fire", false),
                skill("arcanaworld:fire_c", "fire", true),
                skill("arcanaworld:fire_d", "fire", true),
                skill("arcanaworld:water_a", "water", false),
                skill("arcanaworld:water_b", "water", false),
                skill("arcanaworld:water_c", "water", false),
                skill("arcanaworld:water_d", "water", false)
        );
        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                canonical,
                canonical.stream().map(VfxCoverageValidator.SkillRecord::id).toList(),
                canonical.stream().map(VfxCoverageValidator.SkillRecord::id).toList());

        assertTrue(report.classificationErrors().stream().anyMatch(error -> error.contains("school fire")));
        assertTrue(report.classificationErrors().stream().anyMatch(error -> error.contains("school water")));
        assertFalse(report.passed());
    }

    @Test
    void validatesVfxReferenceAgainstActualRendererIds() {
        VfxCoverageValidator.SkillRecord record = new VfxCoverageValidator.SkillRecord(
                "arcanaworld:skill", "fire", false, "arcanaworld:missing_renderer");
        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                List.of(record),
                List.of("arcanaworld:skill"),
                List.of("arcanaworld:skill"));

        assertTrue(report.missingVfxReferences().contains("arcanaworld:missing_renderer"));
        assertFalse(report.passed());
    }

    @Test
    void rejectsUnknownSchoolAndWrongNamespaceIdentifiers() {
        VfxCoverageValidator.SkillRecord record = new VfxCoverageValidator.SkillRecord(
                "othermod:skill", "unknown", false, "othermod:effect");
        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                List.of(record), List.of("othermod:skill"), List.of("othermod:skill"));

        assertTrue(report.invalidVfxIds().contains("othermod:skill"));
        assertTrue(report.invalidVfxIds().contains("othermod:effect"));
        assertTrue(report.classificationErrors().stream().anyMatch(error -> error.contains("unknown school")));
    }

    @Test
    void rejectsSharedOrSwappedVfxReferencesEvenWhenRendererIdsExist() {
        List<VfxCoverageValidator.SkillRecord> shared = List.of(
                new VfxCoverageValidator.SkillRecord("arcanaworld:a", "fire", false, "arcanaworld:shared"),
                new VfxCoverageValidator.SkillRecord("arcanaworld:b", "fire", false, "arcanaworld:shared"));
        VfxCoverageValidator.CoverageReport sharedReport = VfxCoverageValidator.validate(
                shared,
                List.of("arcanaworld:a", "arcanaworld:b"),
                List.of("arcanaworld:a", "arcanaworld:b", "arcanaworld:shared"));
        assertTrue(sharedReport.duplicateVfxReferences().contains("arcanaworld:shared"));
        assertTrue(sharedReport.mismatchedVfxReferences().contains("arcanaworld:a -> arcanaworld:shared"));

        List<VfxCoverageValidator.SkillRecord> swapped = List.of(
                new VfxCoverageValidator.SkillRecord("arcanaworld:a", "fire", false, "arcanaworld:b"),
                new VfxCoverageValidator.SkillRecord("arcanaworld:b", "fire", false, "arcanaworld:a"));
        VfxCoverageValidator.CoverageReport swappedReport = VfxCoverageValidator.validate(
                swapped,
                List.of("arcanaworld:a", "arcanaworld:b"),
                List.of("arcanaworld:a", "arcanaworld:b"));
        assertEquals(2, swappedReport.mismatchedVfxReferences().size());
        assertFalse(swappedReport.passed());
    }
}
