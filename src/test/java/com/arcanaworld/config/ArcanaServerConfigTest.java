package com.arcanaworld.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaServerConfigTest {

    @TempDir
    Path tempDir;

    private ArcanaServerConfig originalConfig;

    @BeforeEach
    void setUp() {
        originalConfig = ArcanaServerConfig.getInstance();
    }

    @AfterEach
    void tearDown() {
        ArcanaServerConfig.setInstance(originalConfig);
    }

    @Test
    void testDefaultValues() {
        ArcanaServerConfig config = new ArcanaServerConfig();
        assertEquals(60, config.getLoggingThrottleSeconds());
        assertEquals(3.50, config.getTickBudgetMs(), 0.001);
        assertFalse(config.isPacketRateLimiterEnabled());
        assertEquals(10, config.getPacketBurstCapacity());
        assertEquals(20.0, config.getPacketRefillRate(), 0.001);
    }

    @Test
    void testSaveAndLoadValidJson() {
        Path configFile = tempDir.resolve("server.json");
        ArcanaServerConfig config = new ArcanaServerConfig();
        config.setLoggingThrottleSeconds(30);
        config.setTickBudgetMs(4.0);
        config.setPacketRateLimiterEnabled(true);
        config.setPacketBurstCapacity(15);
        config.setPacketRefillRate(25.5);

        assertTrue(config.save(configFile));
        assertTrue(Files.exists(configFile));

        ArcanaServerConfig loaded = ArcanaServerConfig.load(configFile);
        assertNotNull(loaded);
        assertEquals(30, loaded.getLoggingThrottleSeconds());
        assertEquals(4.0, loaded.getTickBudgetMs(), 0.001);
        assertTrue(loaded.isPacketRateLimiterEnabled());
        assertEquals(15, loaded.getPacketBurstCapacity());
        assertEquals(25.5, loaded.getPacketRefillRate(), 0.001);
    }

    @Test
    void testFallbackOnCorruptedJson() throws IOException {
        Path configFile = tempDir.resolve("corrupted.json");
        Files.writeString(configFile, "{ invalid json content: true,,, ");

        ArcanaServerConfig fallback = ArcanaServerConfig.load(configFile);
        assertNotNull(fallback);
        // Should keep safe defaults and not throw an uncaught exception
        assertEquals(60, fallback.getLoggingThrottleSeconds());
        assertFalse(fallback.isPacketRateLimiterEnabled());
    }

    @Test
    void testFallbackOnMissingFile() {
        Path missingFile = tempDir.resolve("missing_server.json");
        assertFalse(Files.exists(missingFile));

        ArcanaServerConfig created = ArcanaServerConfig.load(missingFile);
        assertNotNull(created);
        // Should have created default file automatically
        assertTrue(Files.exists(missingFile));
        assertEquals(60, created.getLoggingThrottleSeconds());
    }
}
