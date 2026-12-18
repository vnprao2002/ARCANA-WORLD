package com.arcanaworld.player;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
class CausticSpiderRewardsTest {
    @Test void rollsAreIndependentAndBoundariesAreExact(){
        var index=new AtomicInteger();double[] values={.49,.35};var receipt=CausticSpiderRewards.roll(()->values[index.getAndIncrement()]);
        assertEquals(2,index.get());assertTrue(receipt.verdant());assertFalse(receipt.extract());assertEquals(25,receipt.pendingNatureExperience());
        index.set(0);double[] other={.5,.349};var second=CausticSpiderRewards.roll(()->other[index.getAndIncrement()]);
        assertFalse(second.verdant());assertTrue(second.extract());assertNotEquals(receipt.id(),second.id());
    }
    @Test void deliveryDoesNotClaimExperienceAndCannotRepeat(){
        var receipt=CausticSpiderRewards.roll(()->.99);var delivered=receipt.delivered();
        assertEquals(receipt.id(),delivered.id());assertEquals(25,delivered.pendingNatureExperience());
        assertThrows(IllegalStateException.class,delivered::delivered);
    }
}
