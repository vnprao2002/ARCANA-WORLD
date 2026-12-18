package com.arcanaworld;
import com.arcanaworld.mana.ManaCost;
import com.arcanaworld.combat.AttackIntent;
import com.arcanaworld.equipment.SpearDamage;
import com.arcanaworld.persistence.DurableLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.io.IOException;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class ProductContractsTest {
    @TempDir Path temp;
    @Test void manaUsesCeilingAndGlobalCap() {
        assertEquals(9, ManaCost.effective(14, .40));
        assertEquals(9, ManaCost.effective(14, 7));
        assertEquals(14, ManaCost.effective(14, -1));
        assertThrows(IllegalArgumentException.class, () -> ManaCost.effective(14, Double.NaN));
    }
    @Test void antiChargeRequiresLiveTargetedServerIntent() {
        UUID wielder = UUID.randomUUID();
        AttackIntent pounce = new AttackIntent(wielder, AttackIntent.Kind.POUNCE, 20, 50);
        assertEquals(1.25, SpearDamage.multiplier(3, wielder, pounce, 49));
        assertEquals(1, SpearDamage.multiplier(3, wielder, pounce, 50));
        assertEquals(1, SpearDamage.multiplier(3, UUID.randomUUID(), pounce, 49));
        assertEquals(1, SpearDamage.multiplier(3, wielder, null, 49));
        assertEquals(0, SpearDamage.multiplier(4.51, wielder, pounce, 49));
        assertEquals(1, SpearDamage.multiplier(1, wielder, pounce, 49), 1e-9);
    }
    @Test void preparedOperationSurvivesReopenAndCommitIsIdempotent() throws Exception {
        Path path = temp.resolve("operations.log"); UUID id = UUID.randomUUID();
        assertTrue(new DurableLedger(path).prepare(id));
        var recovered = new DurableLedger(path);
        assertEquals(java.util.Set.of(id), recovered.pending());
        assertFalse(recovered.prepare(id));
        recovered.markApplied(id); recovered.markApplied(id);
        assertTrue(new DurableLedger(path).pending().isEmpty());
    }
    @Test void truncatedJournalFailsClosedWithoutOverwriting() throws Exception {
        Path path = temp.resolve("operations.log"); Files.writeString(path, "torn");
        assertThrows(IOException.class, () -> new DurableLedger(path));
        assertEquals("torn", Files.readString(path));
    }
}
