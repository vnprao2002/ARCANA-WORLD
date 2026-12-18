package com.arcanaworld;

import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.progression.AwakeningRules;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AwakeningRulesTest {
    private static LinkedHashMap<MagicSchool,Long> schoolWeights(){
        var weights=new LinkedHashMap<MagicSchool,Long>();
        for(var school:MagicSchool.values())weights.put(school,1L);
        return weights;
    }
    private static final Map<Integer,Long> BANDS=Map.of(1,6L,2,4L,3,3L,4,2L,5,1L);
    private static final class Tickets implements RandomGenerator {
        private final long[] tickets;
        private int index;
        private final List<Long> bounds=new ArrayList<>();
        private Tickets(long... tickets){this.tickets=tickets;}
        @Override public long nextLong(){throw new AssertionError("Expected bounded draw");}
        @Override public long nextLong(long bound){
            bounds.add(bound);
            assertTrue(index<tickets.length,"Unexpected entropy request");
            long ticket=tickets[index++];
            assertTrue(ticket>=0&&ticket<bound,"Test ticket must be legal");
            return ticket;
        }
    }

    @Test void intervalBoundariesAndUniqueSchoolsUseCanonicalOrder(){
        var weights=schoolWeights();
        weights.put(MagicSchool.FIRE,3L);
        var tickets=new Tickets(3,0,0);
        var result=AwakeningRules.draw(weights,3,tickets);
        assertEquals(List.of(MagicSchool.WATER,MagicSchool.FIRE,MagicSchool.EARTH), result);
        assertEquals(List.of(19L,18L,15L),tickets.bounds);
        assertThrows(UnsupportedOperationException.class,()->result.add(MagicSchool.WIND));
    }

    @Test void weightTotalsCanReachLongMaxWithoutOverflowOrModulo(){
        var weights=schoolWeights();
        weights.put(MagicSchool.FIRE,Long.MAX_VALUE-(MagicSchool.values().length-1));
        var tickets=new Tickets(Long.MAX_VALUE-1,0);
        assertEquals(List.of(MagicSchool.CHAOS,MagicSchool.FIRE),AwakeningRules.draw(weights,2,tickets));
        assertEquals(List.of(Long.MAX_VALUE,Long.MAX_VALUE-1),tickets.bounds);
    }

    @Test void approvedCountUsesNumericBandsAndNoDuplicateSchool(){
        var tickets=new Tickets(15,0,0,0,0,0);
        var result=AwakeningRules.draw(schoolWeights(),BANDS,tickets);
        assertEquals(5,result.size());
        assertEquals(5,result.stream().distinct().count());
        assertEquals(List.of(16L,17L,16L,15L,14L,13L),tickets.bounds);
        assertEquals(1,AwakeningRules.draw(schoolWeights(),BANDS,new Tickets(5,1)).size());
        assertEquals(2,AwakeningRules.draw(schoolWeights(),BANDS,new Tickets(6,1,1)).size());
    }

    @Test void malformedConfigurationFailsBeforeEntropy(){
        var rng=new Tickets();
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(null,BANDS,rng));
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(schoolWeights(),null,rng));
        var weights=schoolWeights();
        weights.remove(MagicSchool.FIRE);
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(weights,BANDS,rng));
        weights.put(MagicSchool.FIRE,0L);
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(weights,BANDS,rng));
        weights.put(MagicSchool.FIRE,Long.MAX_VALUE);
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(weights,BANDS,rng));
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(schoolWeights(),Map.of(1,0L,2,1L,3,1L,4,1L,5,1L),rng));
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(schoolWeights(),Map.of(1,Long.MAX_VALUE,2,1L,3,1L,4,1L,5,1L),rng));
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(schoolWeights(),Map.of(0,1L,1,1L,2,1L,3,1L,4,1L),rng));
        assertThrows(IllegalArgumentException.class,()->AwakeningRules.draw(schoolWeights(),6,rng));
        assertTrue(rng.bounds.isEmpty());
    }

    @Test void seedReplaysCanonicalOrderRegardlessOfMapIterationAndConfigIsImmutable(){
        var ascending=schoolWeights();
        var descending=new LinkedHashMap<MagicSchool,Long>();
        for(var key:ascending.sequencedKeySet().reversed())descending.put(key,ascending.get(key));
        var config=new AwakeningRules.Config(ascending,BANDS);
        ascending.put(MagicSchool.FIRE,999L);
        assertEquals(1L,config.schoolWeights().get(MagicSchool.FIRE));
        assertThrows(UnsupportedOperationException.class,()->config.schoolCountWeights().put(1,999L));
        for(var seed:List.of(0L,1L,44L,856173L)){
            assertEquals(AwakeningRules.draw(config,new Random(seed)),AwakeningRules.draw(descending,BANDS,new Random(seed)));
        }
    }
}
