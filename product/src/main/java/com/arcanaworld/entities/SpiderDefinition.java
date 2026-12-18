package com.arcanaworld.entities;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Canonical File08 stats plus bounded §3.2 AI tuning; no unsupported damage or spawn weights. */
public record SpiderDefinition(String entity_id,double max_hp,double armor,double attack_damage,double move_speed,
        double follow_range,double knockback_resistance,double target_scan_range,int melee_interval_ticks,
        int telegraph_ticks,double pounce_range,int pounce_cooldown_ticks,double acid_range,int acid_cooldown_ticks,
        double acid_armor_reduction,double acid_slow,int acid_duration_ticks,double fire_multiplier,double poison_multiplier,
        String parameter_status) {
    public static final SpiderDefinition CURRENT=load();
    public SpiderDefinition {
        if(!"arcanaworld:caustic_spider".equals(entity_id) || max_hp<=0 || armor<0 || attack_damage<0 || move_speed<=0
                || melee_interval_ticks<20 || melee_interval_ticks>30 || telegraph_ticks<12 || telegraph_ticks>20
                || pounce_cooldown_ticks<160 || pounce_cooldown_ticks>320 || acid_cooldown_ticks<160 || acid_cooldown_ticks>320
                || pounce_range!=6 || acid_range!=10 || acid_duration_ticks!=70 || acid_armor_reduction!=.15 || acid_slow!=.40)
            throw new IllegalArgumentException("Invalid Caustic Spider definition");
    }
    private static SpiderDefinition load() {
        try(var stream=SpiderDefinition.class.getResourceAsStream("/data/arcanaworld/entities/caustic_spider.json")) {
            if(stream==null)throw new IllegalStateException("Missing spider definition");
            return new Gson().fromJson(new InputStreamReader(stream,StandardCharsets.UTF_8),SpiderDefinition.class);
        } catch(java.io.IOException error){throw new IllegalStateException(error);}
    }
}
