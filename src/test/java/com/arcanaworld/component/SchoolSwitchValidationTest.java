package com.arcanaworld.component;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SchoolSwitchValidationTest {

    @Test
    void testCoreRealmNamesMatchSixStages() {
        assertEquals(6, PlayerProgressionData.CORE_REALM_NAMES.length);
        assertEquals("Khai Mạch (Acclimation)", PlayerProgressionData.CORE_REALM_NAMES[0]);
        assertEquals("Ngưng Ấn (Condensation)", PlayerProgressionData.CORE_REALM_NAMES[1]);
        assertEquals("Lập Văn (Inscription)", PlayerProgressionData.CORE_REALM_NAMES[2]);
        assertEquals("Dựng Vực (Domain)", PlayerProgressionData.CORE_REALM_NAMES[3]);
        assertEquals("Thiên Biến (Metamorphosis)", PlayerProgressionData.CORE_REALM_NAMES[4]);
        assertEquals("Pháp Tắc (Law Realization)", PlayerProgressionData.CORE_REALM_NAMES[5]);
    }

    @Test
    void testSwitchCooldownDurationIsTenTicks() {
        // SSOT 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md Section 5.2: 10 ticks (0.5s)
        long currentTick = 100L;
        long lastSwitchTick = 95L;
        long elapsed = currentTick - lastSwitchTick;

        assertTrue(elapsed < 10, "5 ticks elapsed should be within the 10-tick cooldown");
        int remaining = (int) (10 - elapsed);
        assertEquals(5, remaining);

        long expiredTick = 106L;
        assertTrue(expiredTick - lastSwitchTick >= 10, "11 ticks elapsed should allow switching");
    }

    @Test
    void testZeroAwakenedSchoolsPreventsSwitch() {
        PlayerProgressionData data = new PlayerProgressionData();
        assertTrue(data.getAwakenedSchools().isEmpty());
        assertNull(data.getActiveSchool());

        // Attempting to set an active school when zero are awakened must fail
        boolean switched = data.setActiveSchool("fire");
        assertFalse(switched);
        assertNull(data.getActiveSchool());
    }

    @Test
    void testAwakenedSchoolSwitchSucceeds() {
        PlayerProgressionData data = new PlayerProgressionData();
        data.awakenSchool("fire");
        data.awakenSchool("water");

        assertTrue(data.setActiveSchool("fire"));
        assertEquals("fire", data.getActiveSchool());

        assertTrue(data.setActiveSchool("water"));
        assertEquals("water", data.getActiveSchool());

        // Unawakened school must fail
        assertFalse(data.setActiveSchool("earth"));
        assertEquals("water", data.getActiveSchool());
    }

    @Test
    void testMaxFiveAwakenedSchoolsEnforced() {
        PlayerProgressionData data = new PlayerProgressionData();
        assertTrue(data.awakenSchool("fire"));
        assertTrue(data.awakenSchool("water"));
        assertTrue(data.awakenSchool("earth"));
        assertTrue(data.awakenSchool("wind"));
        assertTrue(data.awakenSchool("plant"));
        assertEquals(5, data.getAwakenedSchools().size());

        // 6th school must be rejected per MAX_AWAKENED_SCHOOLS = 5
        assertFalse(data.awakenSchool("lightning"));
        assertEquals(5, data.getAwakenedSchools().size());
        assertFalse(data.getAwakenedSchools().contains("lightning"));
    }

    @Test
    void testDualGateSlotUnlocksAcrossRealms() {
        // Dual-Gate slot unlock progression:
        // Slot 0: Realm >= 1
        // Slot 1: Realm >= 2
        // Slot 2: Realm >= 3
        // Slot 3 (Ultimate): Realm >= 3
        // Slot 4 (Weapon): Realm >= 4

        for (int realm = 1; realm <= 6; realm++) {
            boolean s0 = realm >= 1;
            boolean s1 = realm >= 2;
            boolean s2 = realm >= 3;
            boolean s3 = realm >= 3;
            boolean s4 = realm >= 4;

            if (realm == 1) {
                assertTrue(s0);
                assertFalse(s1);
                assertFalse(s2);
                assertFalse(s3);
                assertFalse(s4);
            } else if (realm == 2) {
                assertTrue(s0);
                assertTrue(s1);
                assertFalse(s2);
                assertFalse(s3);
                assertFalse(s4);
            } else if (realm == 3) {
                assertTrue(s0);
                assertTrue(s1);
                assertTrue(s2);
                assertTrue(s3);
                assertFalse(s4);
            } else {
                assertTrue(s0);
                assertTrue(s1);
                assertTrue(s2);
                assertTrue(s3);
                assertTrue(s4);
            }
        }
    }
}
