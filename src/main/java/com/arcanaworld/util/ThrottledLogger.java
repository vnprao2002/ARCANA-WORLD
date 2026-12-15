package com.arcanaworld.util;

import com.arcanaworld.config.ArcanaServerConfig;
import org.slf4j.Logger;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Thread-safe logging throttle utility.
 * Suppresses repetitive log messages with static error codes (ARC-ERR-*) within a configurable time window.
 * Eliminates server console flooding during 20 TPS game loops.
 */
public final class ThrottledLogger {
    private static final ConcurrentHashMap<String, Long> LAST_LOGGED_MILLIS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, LongAdder> SUPPRESSED_COUNTS = new ConcurrentHashMap<>();

    private ThrottledLogger() {
    }

    private static long getThrottleWindowMs() {
        int seconds = ArcanaServerConfig.getInstance().getLoggingThrottleSeconds();
        return Math.max(0, seconds) * 1000L;
    }

    /**
     * Emits a WARN log message if the error code has not been logged within the throttle window.
     * Subsequent occurrences within the window are suppressed and aggregated.
     */
    public static void warn(Logger logger, String errorCode, String message, Object... args) {
        logWithThrottle(logger, Level.WARN, errorCode, message, args);
    }

    /**
     * Emits an ERROR log message if the error code has not been logged within the throttle window.
     */
    public static void error(Logger logger, String errorCode, String message, Object... args) {
        logWithThrottle(logger, Level.ERROR, errorCode, message, args);
    }

    private static void logWithThrottle(Logger logger, Level level, String errorCode, String message, Object... args) {
        if (logger == null || errorCode == null) {
            return;
        }

        long windowMs = getThrottleWindowMs();
        long now = System.currentTimeMillis();

        if (windowMs <= 0) {
            // Throttling disabled
            emit(logger, level, "[" + errorCode + "] " + message, args);
            return;
        }

        Long last = LAST_LOGGED_MILLIS.get(errorCode);
        if (last == null || now - last >= windowMs) {
            LAST_LOGGED_MILLIS.put(errorCode, now);
            LongAdder suppressed = SUPPRESSED_COUNTS.remove(errorCode);
            long count = suppressed == null ? 0 : suppressed.sum();

            String fullMessage;
            if (count > 0) {
                fullMessage = "[" + errorCode + "] " + message + " (suppressed " + count + " occurrences in the last " + (windowMs / 1000) + "s)";
            } else {
                fullMessage = "[" + errorCode + "] " + message;
            }
            emit(logger, level, fullMessage, args);
        } else {
            SUPPRESSED_COUNTS.computeIfAbsent(errorCode, k -> new LongAdder()).increment();
        }
    }

    private static void emit(Logger logger, Level level, String message, Object... args) {
        if (level == Level.WARN) {
            logger.warn(message, args);
        } else if (level == Level.ERROR) {
            logger.error(message, args);
        }
    }

    /**
     * Returns total suppressed count for an error code (useful for testing and monitoring).
     */
    public static long getSuppressedCount(String errorCode) {
        if (errorCode == null) return 0;
        LongAdder adder = SUPPRESSED_COUNTS.get(errorCode);
        return adder == null ? 0 : adder.sum();
    }

    /**
     * Clears all throttle history (used for unit tests and configuration resets).
     */
    public static void clear() {
        LAST_LOGGED_MILLIS.clear();
        SUPPRESSED_COUNTS.clear();
    }

    private enum Level {
        WARN, ERROR
    }
}
