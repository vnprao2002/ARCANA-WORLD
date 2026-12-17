package com.arcanaworld;

import com.arcanaworld.persistence.MasteryStore;
import com.arcanaworld.progression.MasteryAwards;
import com.arcanaworld.progression.PersistentMastery;
import com.arcanaworld.progression.SchoolMastery;
import java.nio.file.*;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class MasteryPersistenceTest {
    @TempDir Path directory;
    private final SchoolMastery initial = new SchoolMastery("arcanaworld:fire", 1, 0, Map.of());
    @Test void reopeningRetainsExperienceReceiptsAndDailyBudget() throws Exception {
        Path file = directory.resolve("fire.json");
        var service = new PersistentMastery(new MasteryStore(file), initial);
        UUID cast = UUID.randomUUID();
        assertEquals(6250, service.confirm(cast, initial.school(), MasteryAwards.Source.HOSTILE_HIT, true, 0, true));
        service.confirm(UUID.randomUUID(), initial.school(), MasteryAwards.Source.DUMMY, true, 1, true);
        var reopened = new PersistentMastery(new MasteryStore(file), initial);
        assertEquals(service.snapshot(), reopened.snapshot());
        assertEquals(0, reopened.confirm(cast, initial.school(), MasteryAwards.Source.HOSTILE_HIT, true, 2, false));
        assertEquals(0, reopened.confirm(UUID.randomUUID(), initial.school(), MasteryAwards.Source.DUMMY, true, 2, false));
        assertEquals(7250, reopened.snapshot().mastery().experienceMilli());
    }
    @Test void failedWriteDoesNotPublishAwardOrLoseTheOriginal() throws Exception {
        Path parent = directory.resolve("blocked"); Files.writeString(parent, "unchanged");
        var service = new PersistentMastery(new MasteryStore(parent.resolve("fire.json")), initial);
        assertThrows(IOException.class, () -> service.confirm(UUID.randomUUID(), initial.school(),
                MasteryAwards.Source.HOSTILE_HIT, true, 0, false));
        assertEquals(0, service.snapshot().mastery().experienceMilli());
        assertEquals("unchanged", Files.readString(parent));
    }
    @Test void damagedSnapshotDoesNotResetOrOverwriteProgress() throws Exception {
        Path file = directory.resolve("bad.json"); Files.writeString(file, "torn");
        assertThrows(IOException.class, () -> new PersistentMastery(new MasteryStore(file), initial));
        assertEquals("torn", Files.readString(file));
    }
}
