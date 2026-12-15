package com.arcanaworld.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HandshakeLeaseTest {
    @Test void revisionDimensionAndGenerationMustMatchBeforeReady(){
        var lease=new HandshakeLease();var first=lease.begin(1,"minecraft:overworld");
        assertFalse(lease.accepts(first,1,"minecraft:overworld"));
        assertFalse(lease.acknowledge(first,2,"minecraft:overworld"));assertFalse(lease.acknowledge(first,1,"minecraft:the_nether"));
        assertTrue(lease.acknowledge(first,1,"minecraft:overworld"));assertTrue(lease.accepts(first,1,"minecraft:overworld"));
        var next=lease.begin(2,"minecraft:the_nether");assertFalse(lease.ready());assertFalse(lease.acknowledge(first,1,"minecraft:overworld"));
        assertTrue(lease.acknowledge(next,2,"minecraft:the_nether"));assertFalse(lease.accepts(first,2,"minecraft:the_nether"));
    }
}
