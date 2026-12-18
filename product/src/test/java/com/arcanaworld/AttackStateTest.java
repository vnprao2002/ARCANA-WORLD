package com.arcanaworld;

import com.arcanaworld.combat.AttackIntent;
import com.arcanaworld.combat.AttackState;
import com.arcanaworld.equipment.SpearDamage;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AttackStateTest {
    @Test void bothAttackKindsRequireAnActiveWindowAimedAtTheWielder() {
        UUID wielder = UUID.randomUUID();
        for (var kind : AttackIntent.Kind.values()) {
            var state = new AttackState();
            UUID token = state.begin(wielder, kind, 10, 14);
            assertEquals(1, SpearDamage.multiplier(3, wielder, state.active(9), 9));
            assertEquals(1.25, SpearDamage.multiplier(3, wielder, state.active(10), 10));
            assertEquals(1, SpearDamage.multiplier(3, UUID.randomUUID(), state.active(11), 11));
            assertNotNull(state.active(13));
            state.end(token);
            assertNull(state.active(13));
            state.begin(wielder, kind, 14, 18);
            assertNull(state.active(18));
        }
    }

    @Test void oldGoalCleanupCannotCancelANewAttack() {
        var state = new AttackState();
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        UUID old = state.begin(first, AttackIntent.Kind.CHARGE, 10, 20);
        UUID current = state.begin(second, AttackIntent.Kind.POUNCE, 11, 21);
        state.end(old);
        assertTrue(state.active(12).threatens(second, 12));
        assertFalse(state.active(12).threatens(first, 12));
        state.end(current);
        assertNull(state.active(12));
    }

    @Test void ordinaryMovementDoesNotCreateAnAttackAndInvalidWindowsFail() {
        var state = new AttackState();
        assertNull(state.active(100));
        assertThrows(IllegalArgumentException.class,
                () -> state.begin(UUID.randomUUID(), AttackIntent.Kind.CHARGE, 20, 20));
        assertNull(state.active(20));
    }
}
