package com.arcanaworld.config;

import com.arcanaworld.util.ThrottledLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Performance profiling and tick budget monitor for Arcana World subsystems.
 * Monitors execution time against the proposed 3.50 ms/tick benchmark.
 * Purely observational: strictly records statistics and NEVER interrupts or alters gameplay.
 */
public final class DebugAndProfilingConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("arcanaworld-profiler");

    public enum Subsystem {
        MANA_CULTIVATION("Mana & Cultivation"),
        MAGIC_SKILLS("Magic & Skills"),
        COMBAT_PIPELINE("Combat Pipeline"),
        MAGITECH_MACHINES("Magitech Machines"),
        ENTITY_SPIRIT_BEAST("Entity & Spirit Beast"),
        NETWORK_INGESTION("Network Ingestion");

        private final String displayName;

        Subsystem(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private static final ConcurrentHashMap<Subsystem, SubsystemMetric> METRICS = new ConcurrentHashMap<>();
    private static volatile boolean PROFILING_ENABLED = true;

    static {
        for (Subsystem s : Subsystem.values()) {
            METRICS.put(s, new SubsystemMetric());
        }
    }

    private DebugAndProfilingConfig() {
    }

    public static boolean isProfilingEnabled() {
        return PROFILING_ENABLED;
    }

    public static void setProfilingEnabled(boolean enabled) {
        PROFILING_ENABLED = enabled;
    }

    /**
     * Records execution time for a subsystem in nanoseconds.
     * Non-blocking and thread-safe.
     */
    public static void recordExecutionTime(Subsystem subsystem, long durationNanos) {
        if (!PROFILING_ENABLED || subsystem == null || durationNanos < 0) {
            return;
        }

        SubsystemMetric metric = METRICS.get(subsystem);
        if (metric != null) {
            metric.record(durationNanos);
        }
    }

    /**
     * Checks total tick duration against the benchmark proposal (default 3.50 ms).
     * If exceeded, logs a throttled warning for administrative diagnosis.
     * Does NOT cancel or interrupt gameplay.
     */
    public static void checkTickBudget() {
        if (!PROFILING_ENABLED) {
            return;
        }

        double totalMs = getTotalAverageTimeMs();
        double budgetMs = ArcanaServerConfig.getInstance().getTickBudgetMs();

        if (totalMs > budgetMs) {
            ThrottledLogger.warn(LOGGER, "ARC-ERR-PERF-001",
                    "Subsystem tick average ({} ms) exceeded target benchmark ({} ms)",
                    String.format("%.2f", totalMs), String.format("%.2f", budgetMs));
        }
    }

    public static double getAverageTimeMs(Subsystem subsystem) {
        SubsystemMetric metric = METRICS.get(subsystem);
        return metric != null ? metric.getAverageMs() : 0.0;
    }

    public static double getMaxTimeMs(Subsystem subsystem) {
        SubsystemMetric metric = METRICS.get(subsystem);
        return metric != null ? metric.getMaxMs() : 0.0;
    }

    public static double getTotalAverageTimeMs() {
        double total = 0.0;
        for (Subsystem s : Subsystem.values()) {
            total += getAverageTimeMs(s);
        }
        return total;
    }

    public static void reset() {
        for (SubsystemMetric metric : METRICS.values()) {
            metric.reset();
        }
    }

    public static class SubsystemMetric {
        private final AtomicLong sampleCount = new AtomicLong(0);
        private final AtomicLong totalNanos = new AtomicLong(0);
        private final AtomicLong maxNanos = new AtomicLong(0);

        public void record(long nanos) {
            sampleCount.incrementAndGet();
            totalNanos.addAndGet(nanos);
            maxNanos.accumulateAndGet(nanos, Math::max);
        }

        public double getAverageMs() {
            long count = sampleCount.get();
            if (count == 0) return 0.0;
            return (totalNanos.get() / (double) count) / 1_000_000.0;
        }

        public double getMaxMs() {
            return maxNanos.get() / 1_000_000.0;
        }

        public void reset() {
            sampleCount.set(0);
            totalNanos.set(0);
            maxNanos.set(0);
        }
    }
}
