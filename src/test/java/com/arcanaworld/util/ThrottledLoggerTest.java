package com.arcanaworld.util;

import com.arcanaworld.config.ArcanaServerConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

class ThrottledLoggerTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(ThrottledLoggerTest.class);

    private ArcanaServerConfig originalConfig;

    @BeforeEach
    void setUp() {
        ThrottledLogger.clear();
        originalConfig = ArcanaServerConfig.getInstance();
    }

    @AfterEach
    void tearDown() {
        ThrottledLogger.clear();
        ArcanaServerConfig.setInstance(originalConfig);
    }

    @Test
    void testThrottleSuppression() {
        ArcanaServerConfig config = new ArcanaServerConfig();
        config.setLoggingThrottleSeconds(60);
        ArcanaServerConfig.setInstance(config);

        String errorCode = "ARC-ERR-TEST-001";

        // First call: logged directly
        ThrottledLogger.warn(LOGGER, errorCode, "First warning message");
        assertEquals(0, ThrottledLogger.getSuppressedCount(errorCode));

        // Rapid subsequent calls: must be suppressed
        for (int i = 0; i < 99; i++) {
            ThrottledLogger.warn(LOGGER, errorCode, "Repeated warning message " + i);
        }
        assertEquals(99, ThrottledLogger.getSuppressedCount(errorCode));
    }

    @Test
    void testDifferentErrorCodesTrackSeparately() {
        ArcanaServerConfig config = new ArcanaServerConfig();
        config.setLoggingThrottleSeconds(60);
        ArcanaServerConfig.setInstance(config);

        String codeA = "ARC-ERR-CODE-A";
        String codeB = "ARC-ERR-CODE-B";

        ThrottledLogger.warn(LOGGER, codeA, "Message A");
        ThrottledLogger.warn(LOGGER, codeB, "Message B");

        ThrottledLogger.warn(LOGGER, codeA, "Repeated Message A 1");
        ThrottledLogger.warn(LOGGER, codeA, "Repeated Message A 2");

        ThrottledLogger.warn(LOGGER, codeB, "Repeated Message B 1");

        assertEquals(2, ThrottledLogger.getSuppressedCount(codeA));
        assertEquals(1, ThrottledLogger.getSuppressedCount(codeB));
    }

    @Test
    void testThrottleDisabledWhenZeroSeconds() {
        ArcanaServerConfig config = new ArcanaServerConfig();
        config.setLoggingThrottleSeconds(0); // Disabled
        ArcanaServerConfig.setInstance(config);

        String errorCode = "ARC-ERR-UNTHROTTLED";
        for (int i = 0; i < 10; i++) {
            ThrottledLogger.warn(LOGGER, errorCode, "Unthrottled message " + i);
        }

        // When throttle window is 0, nothing should be tracked in suppressed count
        assertEquals(0, ThrottledLogger.getSuppressedCount(errorCode));
    }
}
