package com.arcanaworld.vfx;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** Pure validator used by tests and tooling to compare canonical and VFX registries. */
public final class VfxCoverageValidator {
    private static final Pattern IDENTIFIER = Pattern.compile("^[a-z0-9_.-]+:[a-z0-9/._-]+$");
    private static final String NAMESPACE = "arcanaworld";

    /** The 17 school IDs are a small SSOT contract, not a second list of skill IDs. */
    public static final Set<String> CANONICAL_SCHOOLS = Set.of(
            "fire", "water", "earth", "wind", "plant", "lightning", "ice", "metal",
            "poison", "light", "shadow", "sound", "blood", "gravity", "spatial", "chrono", "chaos");

    public record SkillRecord(String id, String school, boolean ultimate, String vfxId) {
    }

    public record CoverageReport(
            int canonicalCount,
            int normalCount,
            int ultimateCount,
            int schoolCount,
            Map<String, Integer> skillsPerSchool,
            Set<String> duplicateCanonicalIds,
            Set<String> duplicateGameplayIds,
            Set<String> duplicateRendererIds,
            Set<String> missingGameplayIds,
            Set<String> orphanGameplayIds,
            Set<String> missingRendererIds,
            Set<String> orphanRendererIds,
            Set<String> invalidVfxIds,
            Set<String> missingVfxReferences,
            Set<String> duplicateVfxReferences,
            Set<String> mismatchedVfxReferences,
            List<String> classificationErrors
    ) {
        public boolean passed() {
            return duplicateCanonicalIds.isEmpty()
                    && duplicateGameplayIds.isEmpty()
                    && duplicateRendererIds.isEmpty()
                    && missingGameplayIds.isEmpty()
                    && orphanGameplayIds.isEmpty()
                    && missingRendererIds.isEmpty()
                    && orphanRendererIds.isEmpty()
                    && invalidVfxIds.isEmpty()
                    && missingVfxReferences.isEmpty()
                    && duplicateVfxReferences.isEmpty()
                    && mismatchedVfxReferences.isEmpty()
                    && classificationErrors.isEmpty()
                    && canonicalCount == 68
                    && normalCount == 51
                    && ultimateCount == 17
                    && schoolCount == CANONICAL_SCHOOLS.size()
                    && skillsPerSchool.keySet().equals(CANONICAL_SCHOOLS)
                    && skillsPerSchool.values().stream().allMatch(count -> count == 4);
        }

        public String failureMessage() {
            if (passed()) {
                return "VFX coverage passed: 68 canonical skills, 51 normal, 17 Ultimate, 3 normal + 1 Ultimate per school.";
            }
            return "VFX coverage failed: "
                    + "duplicates(canonical=" + duplicateCanonicalIds
                    + ", gameplay=" + duplicateGameplayIds
                    + ", renderer=" + duplicateRendererIds + ") "
                    + "missingGameplay=" + missingGameplayIds
                    + " orphanGameplay=" + orphanGameplayIds
                    + " missingRenderer=" + missingRendererIds
                    + " orphanRenderer=" + orphanRendererIds
                    + " invalidVfx=" + invalidVfxIds
                    + " missingVfxReferences=" + missingVfxReferences
                    + " duplicateVfxReferences=" + duplicateVfxReferences
                    + " mismatchedVfxReferences=" + mismatchedVfxReferences
                    + " classification=" + classificationErrors;
        }
    }

    private VfxCoverageValidator() {
    }

    public static CoverageReport validate(Collection<SkillRecord> canonicalSkills,
                                          Collection<String> gameplayIds,
                                          Collection<String> rendererIds) {
        List<SkillRecord> skills = canonicalSkills == null ? List.of() : new ArrayList<>(canonicalSkills);
        List<String> gameplay = gameplayIds == null ? List.of() : new ArrayList<>(gameplayIds);
        List<String> renderers = rendererIds == null ? List.of() : new ArrayList<>(rendererIds);

        List<String> canonicalIds = skills.stream().map(SkillRecord::id).toList();
        Set<String> canonicalSet = uniqueIds(canonicalIds);
        Set<String> gameplaySet = uniqueIds(gameplay);
        Set<String> rendererSet = uniqueIds(renderers);

        Set<String> duplicateCanonical = duplicates(canonicalIds);
        Set<String> duplicateGameplay = duplicates(gameplay);
        Set<String> duplicateRenderer = duplicates(renderers);
        Set<String> missingGameplay = difference(canonicalSet, gameplaySet);
        Set<String> orphanGameplay = difference(gameplaySet, canonicalSet);
        Set<String> missingRenderer = difference(canonicalSet, rendererSet);
        Set<String> orphanRenderer = difference(rendererSet, canonicalSet);
        Set<String> invalidVfx = new LinkedHashSet<>();
        Set<String> vfxReferences = new LinkedHashSet<>();
        Set<String> missingVfxReferences = new LinkedHashSet<>();
        List<String> vfxReferenceList = new ArrayList<>();
        Set<String> mismatchedVfxReferences = new LinkedHashSet<>();
        Map<String, Integer> perSchool = new TreeMap<>();
        Map<String, Integer> normalPerSchool = new TreeMap<>();
        Map<String, Integer> ultimatePerSchool = new TreeMap<>();
        List<String> classificationErrors = new ArrayList<>();
        int normal = 0;
        int ultimate = 0;

        for (SkillRecord skill : skills) {
            if (!isValidIdentifier(skill.id())) invalidVfx.add(String.valueOf(skill.id()));
            if (!isValidIdentifier(skill.vfxId())) invalidVfx.add(String.valueOf(skill.vfxId()));
            if (skill.vfxId() != null) {
                vfxReferences.add(skill.vfxId());
                vfxReferenceList.add(skill.vfxId());
            }
            if (skill.id() == null ? skill.vfxId() != null : !skill.id().equals(skill.vfxId())) {
                mismatchedVfxReferences.add(String.valueOf(skill.id()) + " -> " + String.valueOf(skill.vfxId()));
            }

            String school = skill.school() == null ? "<null>" : skill.school();
            perSchool.merge(school, 1, Integer::sum);
            if (skill.ultimate()) {
                ultimate++;
                ultimatePerSchool.merge(school, 1, Integer::sum);
            } else {
                normal++;
                normalPerSchool.merge(school, 1, Integer::sum);
            }
        }

        for (String school : CANONICAL_SCHOOLS) {
            int total = perSchool.getOrDefault(school, 0);
            int normals = normalPerSchool.getOrDefault(school, 0);
            int ultimates = ultimatePerSchool.getOrDefault(school, 0);
            if (total != 4 || normals != 3 || ultimates != 1) {
                classificationErrors.add("school " + school + " has total=" + total
                        + ", normal=" + normals + ", ultimate=" + ultimates
                        + "; expected 4/3/1");
            }
        }
        Set<String> unknownSchools = new LinkedHashSet<>(perSchool.keySet());
        unknownSchools.removeAll(CANONICAL_SCHOOLS);
        for (String school : unknownSchools) {
            classificationErrors.add("unknown school " + school);
        }
        if (normal != 51) classificationErrors.add("normal count=" + normal + "; expected 51");
        if (ultimate != 17) classificationErrors.add("ultimate count=" + ultimate + "; expected 17");

        missingVfxReferences.addAll(difference(vfxReferences, rendererSet));
        Set<String> duplicateVfxReferences = duplicates(vfxReferenceList);
        return new CoverageReport(skills.size(), normal, ultimate, perSchool.size(),
                Collections.unmodifiableMap(perSchool),
                duplicateCanonical, duplicateGameplay, duplicateRenderer,
                missingGameplay, orphanGameplay, missingRenderer, orphanRenderer,
                invalidVfx, missingVfxReferences, duplicateVfxReferences,
                mismatchedVfxReferences, List.copyOf(classificationErrors));
    }

    private static boolean isValidIdentifier(String id) {
        return id != null && IDENTIFIER.matcher(id).matches()
                && id.substring(0, id.indexOf(':')).equals(NAMESPACE);
    }

    private static Set<String> uniqueIds(Collection<String> ids) {
        return new LinkedHashSet<>(ids == null ? List.of() : ids);
    }

    private static Set<String> duplicates(Collection<String> ids) {
        Set<String> seen = new HashSet<>();
        Set<String> duplicates = new LinkedHashSet<>();
        for (String id : ids) {
            if (!seen.add(id)) duplicates.add(id);
        }
        return duplicates;
    }

    private static Set<String> difference(Set<String> left, Set<String> right) {
        Set<String> difference = new LinkedHashSet<>(left);
        difference.removeAll(right);
        return difference;
    }
}
