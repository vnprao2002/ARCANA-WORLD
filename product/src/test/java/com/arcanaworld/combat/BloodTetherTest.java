package com.arcanaworld.combat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BloodTetherTest {
    @Test
    void configuredFractionAndRangeSurviveTransferAndSharedBudget(){
        var tether=new BloodTether(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),"overworld",70,12,.30,9);
        assertTrue(tether.valid(69,"overworld",81,true,true));
        assertFalse(tether.valid(69,"overworld",81.01,true,true));
        assertFalse(tether.valid(70,"overworld",80,true,true));
        assertFalse(tether.valid(60,"other",80,true,true));
        var first=tether.transfer(20,false);
        assertEquals(6,first.toTarget(),1e-9);
        assertEquals(14,first.toCaster(),1e-9);
        assertEquals(.30,first.tether().transferFraction(),1e-9);
        assertEquals(9,first.tether().breakRange(),1e-9);
        var second=first.tether().transfer(40,false);
        assertEquals(6,second.toTarget(),1e-9);
        assertEquals(0,second.tether().transfer(40,false).toTarget(),1e-9);
    }
    @Test
    void compatibleConstructorDefaultsAndRedirectProtection(){
        var tether=new BloodTether(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),"overworld",70,12);
        assertEquals(2,tether.transfer(10,false).toTarget(),1e-9);
        assertEquals(0,tether.transfer(10,true).toTarget(),1e-9);
        assertTrue(tether.valid(1,"overworld",256,true,true));
        assertFalse(tether.valid(1,"overworld",256.01,true,true));
    }
}
