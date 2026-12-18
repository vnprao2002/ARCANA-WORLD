package com.arcanaworld.progression;

import com.arcanaworld.magic.MagicSchool;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.random.RandomGenerator;

/** Pure weighted draw for one server-authoritative awakening. No default weights and no reroll policy. */
public final class AwakeningRules {
    public static final int MIN_SCHOOLS=1,MAX_SCHOOLS=5;
    private static final MagicSchool[] CANONICAL=MagicSchool.values();
    private AwakeningRules(){}

    /**
     * A complete, immutable configuration in integer weight units. Configuration approval and
     * parsing belong to the caller. In particular, constructing this type does not approve a table.
     */
    public record Config(Map<MagicSchool,Long> schoolWeights,Map<Integer,Long> schoolCountWeights){
        public Config{
            schoolWeights=validatedSchools(schoolWeights);
            schoolCountWeights=validatedCounts(schoolCountWeights);
        }
    }

    public static List<MagicSchool> draw(Map<MagicSchool,Long> schoolWeights,Map<Integer,Long> schoolCountWeights,RandomGenerator rng){
        return draw(new Config(schoolWeights,schoolCountWeights),rng);
    }

    /** Draws the approved number band first, then the unique schools without replacement. */
    public static List<MagicSchool> draw(Config config,RandomGenerator rng){
        Objects.requireNonNull(config,"Awakening configuration required");
        Objects.requireNonNull(rng,"Server RNG required");
        long ticket=ticket(rng,total(config.schoolCountWeights()));
        for(int count=MIN_SCHOOLS;count<=MAX_SCHOOLS;count++){
            long weight=config.schoolCountWeights().get(count);
            if(ticket<weight)return drawSchools(config.schoolWeights(),count,rng);
            ticket-=weight;
        }
        throw new IllegalStateException("Count draw outside its approved range");
    }

    /** For an explicitly approved fixed count. A caller cannot pass a count outside 1..5. */
    public static List<MagicSchool> draw(Map<MagicSchool,Long> schoolWeights,int count,RandomGenerator rng){
        if(count<MIN_SCHOOLS||count>MAX_SCHOOLS)throw new IllegalArgumentException("Awakening count must be 1..5");
        Objects.requireNonNull(rng,"Server RNG required");
        return drawSchools(validatedSchools(schoolWeights),count,rng);
    }

    private static List<MagicSchool> drawSchools(Map<MagicSchool,Long> weights,int count,RandomGenerator rng){
        long remaining=total(weights);
        var available=new EnumMap<MagicSchool,Long>(MagicSchool.class);
        available.putAll(weights);
        var result=new ArrayList<MagicSchool>(count);
        for(int i=0;i<count;i++){
            long ticket=ticket(rng,remaining);
            for(var school:CANONICAL){
                Long weight=available.get(school);
                if(weight==null)continue;
                if(ticket<weight){
                    result.add(school);
                    available.remove(school);
                    remaining-=weight;
                    break;
                }
                ticket-=weight;
            }
            if(result.size()!=i+1)throw new IllegalStateException("School draw outside its approved range");
        }
        return List.copyOf(result);
    }

    private static Map<MagicSchool,Long> validatedSchools(Map<MagicSchool,Long> supplied){
        if(supplied==null||supplied.size()!=CANONICAL.length)throw new IllegalArgumentException("Expected weights for all canonical schools");
        var copy=new EnumMap<MagicSchool,Long>(MagicSchool.class);
        for(var school:CANONICAL)copy.put(school,positive(supplied.get(school),"school "+school.id()));
        total(copy); // Check overflow before requesting any entropy.
        return Map.copyOf(copy);
    }

    private static Map<Integer,Long> validatedCounts(Map<Integer,Long> supplied){
        if(supplied==null||supplied.size()!=MAX_SCHOOLS-MIN_SCHOOLS+1)
            throw new IllegalArgumentException("Expected one weight for each count 1..5");
        var copy=new LinkedHashMap<Integer,Long>();
        for(int count=MIN_SCHOOLS;count<=MAX_SCHOOLS;count++)copy.put(count,positive(supplied.get(count),"count "+count));
        total(copy);
        return Map.copyOf(copy);
    }

    private static long positive(Long weight,String label){
        if(weight==null||weight<=0)throw new IllegalArgumentException("Expected positive weight for "+label);
        return weight;
    }

    private static long total(Map<?,Long> weights){
        long total=0;
        for(long weight:weights.values()){
            if(weight>Long.MAX_VALUE-total)throw new IllegalArgumentException("Total awakening weight exceeds signed 64-bit range");
            total+=weight;
        }
        return total;
    }

    private static long ticket(RandomGenerator rng,long bound){
        // RandomGenerator.nextLong(bound) uses a bounded draw rather than a biased modulo.
        long value=rng.nextLong(bound);
        if(value<0||value>=bound)throw new IllegalStateException("RNG violated its bounded-long contract");
        return value;
    }
}
