package com.arcanaworld.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DebugAndProfilingTest {

    @BeforeEach
    void setUp() {
        DebugAndProfilingConfig.reset();
        DebugAndProfilingConfig.setProfilingEnabled(true);
    }

    @Test
    void testRecordMetricsAndAverages() {
        DebugAndProfilingConfig.Subsystem sub = DebugAndProfilingConfig.Subsystem.MANA_CULTIVATION;

        // Record 1ms (1,000,000 ns) and 3ms (3,000,000 ns)
        DebugAndProfilingConfig.recordExecutionTime(sub, 1_000_000L);
        DebugAndProfilingConfig.recordExecutionTime(sub, 3_000_000L);

        assertEquals(2.0, DebugAndProfilingConfig.getAverageTimeMs(sub), 0.001);
        assertEquals(3.0, DebugAndProfilingConfig.getMaxTimeMs(sub), 0.001);
        assertEquals(2.0, DebugAndProfilingConfig.getTotalAverageTimeMs(), 0.001);
    }

    @Test
    void testProfilingDisabledIgnoresRecord() {
        DebugAndProfilingConfig.setProfilingEnabled(false);
        DebugAndProfilingConfig.Subsystem sub = DebugAndProfilingConfig.Subsystem.MAGIC_SKILLS;

        DebugAndProfilingConfig.recordExecutionTime(sub, 5_000_000L);
        assertEquals(0.0, DebugAndProfilingConfig.getAverageTimeMs(sub), 0.001);
        assertEquals(0.0, DebugAndProfilingConfig.getMaxTimeMs(sub), 0.001);
    }

    @Test
    void testTickBudgetCheckDoesNotThrow() {
        // Record times well above proposed 3.50 ms budget
        DebugAndProfilingConfig.Subsystem sub = DebugAndProfilingConfig.Subsystem.COMBAT_PIPELINE;
        DebugAndProfilingConfig.recordExecutionTime(sub, 10_000_000L); // 10 ms

        // Must run cleanly without throwing exceptions or stopping execution
        assertDoesNotThrow(() -> DebugAndProfilingConfig.checkTickBudget());
    }

    @Test
    void testResetMetrics() {
        DebugAndProfilingConfig.Subsystem sub = DebugAndProfilingConfig.Subsystem.NETWORK_INGESTION;
        DebugAndProfilingConfig.recordExecutionTime(sub, 2_000_000L);
        assertTrue(DebugAndProfilingConfig.getAverageTimeMs(sub) > 0);

        DebugAndProfilingConfig.reset();
        assertEquals(0.0, DebugAndProfilingConfig.getAverageTimeMs(sub), 0.001);
        assertEquals(0.0, DebugAndProfilingConfig.getMaxTimeMs(sub), 0.001);
    }
}
