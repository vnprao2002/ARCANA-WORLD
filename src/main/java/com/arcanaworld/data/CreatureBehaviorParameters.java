package com.arcanaworld.data;
import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Explicit data-driven pacing within File08 ranges; no hidden balance defaults. */
public record CreatureBehaviorParameters(int meleeCooldown,int telegraphTicks,int specialCooldown) {
    private static final CreatureBehaviorParameters CURRENT=load();
    public CreatureBehaviorParameters {
        if(meleeCooldown<20||meleeCooldown>30||telegraphTicks<12||telegraphTicks>20||specialCooldown<160||specialCooldown>320)throw new IllegalArgumentException("Creature pacing outside File08 ranges");
    }
    public static CreatureBehaviorParameters current(){return CURRENT;}
    private static CreatureBehaviorParameters load(){
        try(var stream=CreatureBehaviorParameters.class.getResourceAsStream("/creature_behavior.json")){
            if(stream==null)throw new IllegalStateException("Missing creature pacing");
            var root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            ContentCatalog.integer(root,"schema",1,1);var p=root.getAsJsonObject("caustic_spider");
            return new CreatureBehaviorParameters(ContentCatalog.integer(p,"melee_cooldown_ticks",20,30),ContentCatalog.integer(p,"telegraph_ticks",12,20),ContentCatalog.integer(p,"special_cooldown_ticks",160,320));
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
}
