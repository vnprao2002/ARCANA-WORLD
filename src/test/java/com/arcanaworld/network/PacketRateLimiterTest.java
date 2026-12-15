package com.arcanaworld.network;

import com.arcanaworld.config.ArcanaServerConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PacketRateLimiterTest {

    private ArcanaServerConfig originalConfig;

    @BeforeEach
    void setUp() {
        PacketRateLimiter.reset();
        originalConfig = ArcanaServerConfig.getInstance();
    }

    @AfterEach
    void tearDown() {
        PacketRateLimiter.reset();
        ArcanaServerConfig.setInstance(originalConfig);
    }

    @Test
    void testDefaultInactiveInProduction() {
        ArcanaServerConfig config = new ArcanaServerConfig();
        config.setPacketRateLimiterEnabled(false); // Default inactive
        ArcanaServerConfig.setInstance(config);

        UUID player = UUID.randomUUID();
        // Even with 50 rapid packets, all must be allowed because limiter is inactive in live gameplay
        for (int i = 0; i < 50; i++) {
            assertTrue(PacketRateLimiter.checkPacketAllowed(player, "CastSkillPayload"));
        }
    }

    @Test
    void testBurstAllowanceAndRejectionInIsolatedMode() {
        UUID player = UUID.randomUUID();
        int burstCapacity = 5;
        double refillRate = 1.0; // 1 token per second

        // First 5 packets within burst capacity must succeed
        for (int i = 0; i < burstCapacity; i++) {
            assertTrue(PacketRateLimiter.checkPacketAllowedIsolated(player, "CastSkillPayload", burstCapacity, refillRate),
                    "Packet " + i + " should be allowed within burst capacity");
        }

        // 6th packet exceeding burst capacity without time to refill must be rejected
        assertFalse(PacketRateLimiter.checkPacketAllowedIsolated(player, "CastSkillPayload", burstCapacity, refillRate),
                "Packet exceeding burst capacity should be rejected");
    }

    @Test
    void testPerPlayerIsolation() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();
        int capacity = 3;
        double refillRate = 0.5;

        // Exhaust Player A's bucket
        for (int i = 0; i < capacity; i++) {
            assertTrue(PacketRateLimiter.checkPacketAllowedIsolated(playerA, "CastSkillPayload", capacity, refillRate));
        }
        assertFalse(PacketRateLimiter.checkPacketAllowedIsolated(playerA, "CastSkillPayload", capacity, refillRate));

        // Player B must remain unaffected and have their full burst allowance
        for (int i = 0; i < capacity; i++) {
            assertTrue(PacketRateLimiter.checkPacketAllowedIsolated(playerB, "CastSkillPayload", capacity, refillRate),
                    "Player B's packets should be allowed independently of Player A");
        }
    }

    @Test
    void testDisconnectCleanup() {
        UUID player = UUID.randomUUID();
        PacketRateLimiter.checkPacketAllowedIsolated(player, "UpdateLoadoutPayload", 10, 20.0);
        assertEquals(1, PacketRateLimiter.getActivePlayerCount());

        PacketRateLimiter.onPlayerDisconnect(player);
        assertEquals(0, PacketRateLimiter.getActivePlayerCount(),
                "Player state must be removed from memory upon disconnect");
    }

    @Test
    void testTokenRefillOverTime() throws InterruptedException {
        UUID player = UUID.randomUUID();
        int capacity = 2;
        double refillRate = 20.0; // 20 tokens/sec -> 1 token per 50ms

        // Consume all tokens
        assertTrue(PacketRateLimiter.checkPacketAllowedIsolated(player, "TestPacket", capacity, refillRate));
        assertTrue(PacketRateLimiter.checkPacketAllowedIsolated(player, "TestPacket", capacity, refillRate));
        assertFalse(PacketRateLimiter.checkPacketAllowedIsolated(player, "TestPacket", capacity, refillRate));

        // Sleep 120ms to allow at least 2 tokens to refill
        Thread.sleep(120);

        // Should be allowed again
        assertTrue(PacketRateLimiter.checkPacketAllowedIsolated(player, "TestPacket", capacity, refillRate),
                "Packet should be allowed after token refill period");
    }
}
