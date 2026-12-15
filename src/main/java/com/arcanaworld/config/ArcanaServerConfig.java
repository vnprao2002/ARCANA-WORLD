package com.arcanaworld.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Server-side configuration management for Arcana World.
 * Provides thread-safe access to server benchmarks, security policies, and tuning parameters.
 * Supports non-destructive fallback if configuration file is missing or invalid.
 */
public final class ArcanaServerConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("arcanaworld-config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile ArcanaServerConfig INSTANCE = new ArcanaServerConfig();

    // --- Performance & Logging Benchmark Settings (Proposals) ---
    private int loggingThrottleSeconds = 60;
    private double tickBudgetMs = 3.50;

    // --- Network Protection Proposals (Inactive in live gameplay by default) ---
    private boolean packetRateLimiterEnabled = false;
    private int packetBurstCapacity = 10;
    private double packetRefillRate = 20.0;

    // --- Unresolved TBD Decisions (Kept as configurable placeholders, not hardcoded gameplay) ---
    private double tbd0201BreakthroughFailPenalty = 0.0;
    private double tbd0202TribulationDamageBase = 0.0;
    private double tbd0203SpiritRootConcentrationRatio = 1.0;
    private double tbd0204ElementalOverloadDecayRate = 1.0;

    public ArcanaServerConfig() {
    }

    public static ArcanaServerConfig getInstance() {
        return INSTANCE;
    }

    public static void setInstance(ArcanaServerConfig instance) {
        if (instance != null) {
            INSTANCE = instance;
        }
    }

    public int getLoggingThrottleSeconds() {
        return loggingThrottleSeconds;
    }

    public void setLoggingThrottleSeconds(int loggingThrottleSeconds) {
        this.loggingThrottleSeconds = Math.max(0, loggingThrottleSeconds);
    }

    public double getTickBudgetMs() {
        return tickBudgetMs;
    }

    public void setTickBudgetMs(double tickBudgetMs) {
        this.tickBudgetMs = Math.max(0.1, tickBudgetMs);
    }

    public boolean isPacketRateLimiterEnabled() {
        return packetRateLimiterEnabled;
    }

    public void setPacketRateLimiterEnabled(boolean packetRateLimiterEnabled) {
        this.packetRateLimiterEnabled = packetRateLimiterEnabled;
    }

    public int getPacketBurstCapacity() {
        return packetBurstCapacity;
    }

    public void setPacketBurstCapacity(int packetBurstCapacity) {
        this.packetBurstCapacity = Math.max(1, packetBurstCapacity);
    }

    public double getPacketRefillRate() {
        return packetRefillRate;
    }

    public void setPacketRefillRate(double packetRefillRate) {
        this.packetRefillRate = Math.max(0.1, packetRefillRate);
    }

    public double getTbd0201BreakthroughFailPenalty() {
        return tbd0201BreakthroughFailPenalty;
    }

    public double getTbd0202TribulationDamageBase() {
        return tbd0202TribulationDamageBase;
    }

    public double getTbd0203SpiritRootConcentrationRatio() {
        return tbd0203SpiritRootConcentrationRatio;
    }

    public double getTbd0204ElementalOverloadDecayRate() {
        return tbd0204ElementalOverloadDecayRate;
    }

    /**
     * Loads configuration from a given file path.
     * If file does not exist, writes default configuration.
     * If file is corrupted, logs warning with ARC-ERR-CFG-001 and keeps safe defaults.
     */
    public static ArcanaServerConfig load(Path configPath) {
        if (configPath == null) {
            LOGGER.warn("[ARC-ERR-CFG-001] Config path is null, using defaults");
            return new ArcanaServerConfig();
        }

        if (!Files.exists(configPath)) {
            ArcanaServerConfig defaultConfig = new ArcanaServerConfig();
            defaultConfig.save(configPath);
            INSTANCE = defaultConfig;
            return defaultConfig;
        }

        try (BufferedReader reader = Files.newBufferedReader(configPath)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            ArcanaServerConfig config = GSON.fromJson(json, ArcanaServerConfig.class);
            if (config != null) {
                INSTANCE = config;
                return config;
            }
        } catch (Exception e) {
            LOGGER.warn("[ARC-ERR-CFG-001] Failed to parse config file: {}, falling back to defaults", configPath, e);
        }

        return INSTANCE;
    }

    /**
     * Saves current configuration to the given path.
     */
    public boolean save(Path configPath) {
        if (configPath == null) {
            return false;
        }

        try {
            Path parent = configPath.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(this, writer);
            }
            return true;
        } catch (IOException e) {
            LOGGER.error("[ARC-ERR-CFG-002] Failed to save config to: {}", configPath, e);
            return false;
        }
    }
}
