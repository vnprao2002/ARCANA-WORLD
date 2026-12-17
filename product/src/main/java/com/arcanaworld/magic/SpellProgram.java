package com.arcanaworld.magic;

import com.google.gson.JsonObject;
import java.util.*;

/** Numeric per-ID execution data, separate from catalog/progression and mutable cast state. */
public record SpellProgram(String id,String shape,Map<String,Double> values){
    public SpellProgram{values=Map.copyOf(values);if(id==null||shape==null||values.getOrDefault("max_targets",0d)<1||values.get("max_targets")>16)throw new IllegalArgumentException("Invalid spell program");}
    public double value(String key){var value=values.get(key);if(value==null)throw new IllegalArgumentException(id+": missing execution parameter "+key);return value;}
    public double optional(String key,double absent){return values.getOrDefault(key,absent);}
    public int ticks(String key){double value=value(key);if(value!=Math.rint(value))throw new IllegalArgumentException(id+": fractional tick/count "+key);return (int)value;}
    public boolean has(String key){return values.containsKey(key);}
    public int targets(){return ticks("max_targets");}
    public static SpellProgram parse(JsonObject json){
        if(!json.get("parameter_status").getAsString().equals("STARTING_VALUE"))throw new IllegalArgumentException("Program status");
        var values=new TreeMap<String,Double>();
        for(var entry:json.entrySet())if(!Set.of("skill_id","shape","parameter_status").contains(entry.getKey())){
            if(!entry.getValue().isJsonPrimitive()||!entry.getValue().getAsJsonPrimitive().isNumber())throw new IllegalArgumentException("Numeric spell field required: "+entry.getKey());
            double number=entry.getValue().getAsDouble();if(!Double.isFinite(number)||number<0)throw new IllegalArgumentException("Invalid spell field: "+entry.getKey());values.put(entry.getKey(),number);
        }
        var result=new SpellProgram(json.get("skill_id").getAsString(),json.get("shape").getAsString(),values);
        result.value("range");result.value("damage");return result;
    }
}
