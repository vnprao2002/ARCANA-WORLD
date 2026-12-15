package com.arcanaworld.network;

import com.arcanaworld.config.ArcanaServerConfig;
import com.arcanaworld.util.ThrottledLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Isolated Token-Bucket network packet rate limiter.
 * Operates at Per-Player scope (isolated TokenBucket per player UUID).
 * Accommodates natural network bursts and Wi-Fi latency coalescing without dropping legitimate actions.
 * Cleans up player state upon disconnect to prevent memory leaks.
 *
 * NOTE: INACTIVE in production gameplay by default in Phase 1 per project owner authorization.
 * Only activated in isolated unit tests or when explicitly enabled in ArcanaServerConfig.
 */
public final class PacketRateLimiter {
    private static final Logger LOGGER = LoggerFactory.getLogger("arcanaworld-ratelimiter");

    /** Keyed by {@code "<uuid>|<packetType>"} so each documented packet has its own window. */
    private static final ConcurrentHashMap<String, TokenBucket> PLAYER_BUCKETS = new ConcurrentHashMap<>();

    private PacketRateLimiter() {
    }

    /**
     * Checks if a packet from the given player is allowed under the rate-limiting policy.
     * Inactive by default in production gameplay unless packetRateLimiterEnabled is true.
     */
    public static boolean checkPacketAllowed(UUID playerUuid, String packetType) {
        if (playerUuid == null) {
            return false;
        }

        ArcanaServerConfig config = ArcanaServerConfig.getInstance();
        if (!config.isPacketRateLimiterEnabled()) {
            // Rate limiting is inactive in live gameplay per owner instructions
            return true;
        }

        double[] documented = documentedLimit(packetType);
        int capacity = documented != null ? (int) documented[0] : config.getPacketBurstCapacity();
        double refill = documented != null ? documented[1] : config.getPacketRefillRate();
        return checkPacketAllowedInternal(playerUuid, packetType, capacity, refill);
    }

    /**
     * Documented per-packet limits from SYSTEM_ARCHITECTURE.md §5.2 and
     * 05_FULL_IMPLEMENTATION_ROADMAP.md (cast ≤ 10/s, stance ≤ 2/s).
     */
    private static double[] documentedLimit(String packetType) {
        if (packetType == null) {
            return null;
        }
        return switch (packetType) {
            case "c2s_cast_active_skill" -> new double[]{10, 10};
            case "c2s_toggle_passive_stance" -> new double[]{2, 2};
            default -> null;
        };
    }

    /**
     * Isolated testing check with explicit parameters.
     */
    public static boolean checkPacketAllowedIsolated(UUID playerUuid, String packetType, int capacity, double refillRate) {
        if (playerUuid == null) {
            return false;
        }
        return checkPacketAllowedInternal(playerUuid, packetType, capacity, refillRate);
    }

    private static boolean checkPacketAllowedInternal(UUID playerUuid, String packetType, int capacity, double refillRate) {
        String key = bucketKey(playerUuid, packetType);
        TokenBucket bucket = PLAYER_BUCKETS.computeIfAbsent(key,
                ignored -> new TokenBucket(capacity, refillRate));

        boolean allowed = bucket.tryConsume(1.0);
        if (!allowed) {
            ThrottledLogger.warn(LOGGER, "ARC-ERR-NET-002",
                    "Player {} exceeded packet rate limit for packet type '{}'", playerUuid, packetType);
        }
        return allowed;
    }

    /**
     * Removes player token bucket from memory upon disconnect.
     * Guarantees zero memory leaks.
     */
    public static void onPlayerDisconnect(UUID playerUuid) {
        if (playerUuid != null) {
            String prefix = playerUuid + "|";
            PLAYER_BUCKETS.keySet().removeIf(key -> key.startsWith(prefix));
        }
    }

    private static String bucketKey(UUID playerUuid, String packetType) {
        return playerUuid + "|" + (packetType == null ? "unknown" : packetType);
    }

    public static int getActivePlayerCount() {
        return PLAYER_BUCKETS.size();
    }

    public static void reset() {
        PLAYER_BUCKETS.clear();
    }

    /**
     * Thread-safe Token Bucket implementation with burst allowance and monotonic nanoTime refilling.
     */
    public static class TokenBucket {
        private final double capacity;
        private final double refillTokensPerNano;
        private double tokens;
        private long lastRefillNanos;

        public TokenBucket(double capacity, double refillRatePerSecond) {
            this.capacity = Math.max(1.0, capacity);
            this.refillTokensPerNano = Math.max(0.001, refillRatePerSecond) / 1_000_000_000.0;
            this.tokens = this.capacity; // Starts full to accommodate initial legitimate burst
            this.lastRefillNanos = System.nanoTime();
        }

        public synchronized boolean tryConsume(double tokensToConsume) {
            refill();
            if (tokens >= tokensToConsume) {
                tokens -= tokensToConsume;
                return true;
            }
            return false;
        }

        public synchronized double getAvailableTokens() {
            refill();
            return tokens;
        }

        private void refill() {
            long now = System.nanoTime();
            long elapsed = now - lastRefillNanos;
            if (elapsed > 0) {
                double tokensToAdd = elapsed * refillTokensPerNano;
                tokens = Math.min(capacity, tokens + tokensToAdd);
                lastRefillNanos = now;
            }
        }
    }
}
