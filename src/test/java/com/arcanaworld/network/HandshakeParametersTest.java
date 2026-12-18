package com.arcanaworld.network;

import com.arcanaworld.config.HandshakeParameters;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HandshakeParametersTest {
    @Test void initialWorldLoadHasBoundedSeparateDeadline(){
        var policy=HandshakeParameters.current();
        assertTrue(policy.initialJoinTimeoutTicks()>policy.revalidationTimeoutTicks());
        assertTrue(policy.initialJoinTimeoutTicks()<=1200);
        var lease=new HandshakeLease();lease.begin(1,"minecraft:overworld");
        assertFalse(lease.ready(),"A longer waiting deadline must never grant readiness");
    }
    @Test void cannotConfigureUnboundedOrShorterInitialWait(){
        assertThrows(IllegalArgumentException.class,()->new HandshakeParameters(1201,200));
        assertThrows(IllegalArgumentException.class,()->new HandshakeParameters(100,200));
        assertThrows(IllegalArgumentException.class,()->new HandshakeParameters(200,0));
    }
}
