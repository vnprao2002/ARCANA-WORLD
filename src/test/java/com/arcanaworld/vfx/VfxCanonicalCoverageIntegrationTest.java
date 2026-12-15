package com.arcanaworld.vfx;

import com.arcanaworld.magic.MagicSchoolRegistry;
import com.arcanaworld.skill.SkillDefinition;
import com.arcanaworld.skill.SkillRegistry;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 1B integration bridge. The pure validator is the contract; this test
 * feeds it the repository's canonical JSON, gameplay registry, and the actual
 * cluster registration literals until client-side source sets are testable in
 * the regular unit-test task.
 */
class VfxCanonicalCoverageIntegrationTest {
    private static final Path SKILL_ROOT = Path.of("src/main/resources/data/arcanaworld/skills");
    private static final Pattern CLIENT_REGISTRATION = Pattern.compile("reg\\(\\\"([^\\\"]+)\\\"");

    @Test
    void canonicalJsonGameplayAndClientRegistrationsStayInSync() throws IOException {
        List<VfxCoverageValidator.SkillRecord> canonical = new ArrayList<>();
        try (var paths = Files.walk(SKILL_ROOT)) {
            paths.filter(path -> path.toString().endsWith(".json"))
                    .sorted(Comparator.comparing(Path::toString))
                    .forEach(path -> {
                        try {
                            SkillDefinition definition = SkillDefinition.fromJson(
                                    JsonParser.parseString(Files.readString(path)).getAsJsonObject());
                            canonical.add(new VfxCoverageValidator.SkillRecord(
                                    definition.skillId().toString(),
                                    definition.schoolId().getPath(),
                                    definition.tier() == 4,
                                    definition.presentation().vfxId()));
                        } catch (IOException e) {
                            throw new IllegalStateException("Cannot read skill JSON " + path, e);
                        }
                    });
        }

        Set<String> canonicalIds = canonical.stream()
                .map(VfxCoverageValidator.SkillRecord::id)
                .collect(java.util.stream.Collectors.toSet());
        List<String> gameplayIds = SkillRegistry.all().stream()
                .map(skill -> skill.id().toString())
                .filter(canonicalIds::contains)
                .toList();
        List<String> rendererIds = readActualClusterRegistrations();

        VfxCoverageValidator.CoverageReport report = VfxCoverageValidator.validate(
                canonical, gameplayIds, rendererIds);
        assertTrue(report.passed(), report::failureMessage);
        assertTrue(MagicSchoolRegistry.getAllSchoolIds().size() == report.schoolCount(),
                "Magic school registry and VFX coverage school count differ");
    }

    private static List<String> readActualClusterRegistrations() throws IOException {
        List<String> ids = new ArrayList<>();
        Path clusterRoot = Path.of("src/client/java/com/arcanaworld/client/vfx/schools");
        try (var paths = Files.list(clusterRoot)) {
            for (Path path : paths.filter(file -> file.getFileName().toString().startsWith("Cluster")
                    && file.toString().endsWith(".java")).toList()) {
                Matcher matcher = CLIENT_REGISTRATION.matcher(Files.readString(path));
                while (matcher.find()) {
                    ids.add("arcanaworld:" + matcher.group(1));
                }
            }
        }
        return ids;
    }
}
