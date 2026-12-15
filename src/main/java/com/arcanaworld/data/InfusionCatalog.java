package com.arcanaworld.data;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** All owner-approved infusion identities and source metadata; execution is a separate acceptance gate. */
public final class InfusionCatalog {
    public record Definition(String id,String group,int slotCost,String catalyst,String effect,String limits,String testRequirement) {}
    private static final Map<String,Definition> DEFINITIONS=load();
    private static Map<String,Definition> load(){
        try(var in=InfusionCatalog.class.getResourceAsStream("/infusion_catalog.json")){
            if(in==null)throw new IllegalStateException("Missing infusion catalog");
            var array=JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonArray();
            Map<String,Definition> result=new LinkedHashMap<>();
            for(var element:array){var j=element.getAsJsonObject();String id=ContentCatalog.string(j,"id");
                var entry=new Definition(id,ContentCatalog.string(j,"group"),ContentCatalog.integer(j,"slot_cost",1,2),ContentCatalog.string(j,"catalyst"),ContentCatalog.string(j,"effect"),ContentCatalog.string(j,"limits"),ContentCatalog.string(j,"test_requirement"));
                if(!id.matches("arcanaworld:[a-z0-9_]+")||result.putIfAbsent(id,entry)!=null)throw new IllegalArgumentException("Invalid/duplicate infusion identity");}
            if(result.size()!=38)throw new IllegalArgumentException("Expected all 38 owner-approved infusion IDs");
            for(var group:Map.of("A",5L,"B",8L,"C",5L,"D",5L,"E",5L,"F",5L,"G",5L).entrySet())
                if(result.values().stream().filter(d->d.group().equals(group.getKey())).count()!=group.getValue())throw new IllegalArgumentException("Infusion group mismatch");
            return Map.copyOf(result);
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    public static Map<String,Definition> definitions(){return DEFINITIONS;}
    private InfusionCatalog(){}
}
