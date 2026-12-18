package com.arcanaworld.presentation;

import java.util.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class AdvancedSpellSounds {
    private static final Map<String,SoundEvent> EVENTS=new HashMap<>();
    static final List<String> IDS=List.of(
        "metal_shrapnel_needle", "metal_magnetic_grasp", "metal_sword_storm", "metal_colossus_aegis",
        "poison_acid_spit", "poison_miasma_veil", "poison_epidemic_burst", "poison_plague_deluge",
        "light_beam_lance", "light_purifying_bloom", "light_solar_flare", "light_divine_retribution",
        "shadow_dagger_strike", "shadow_grave_grasp", "shadow_mirage_slash", "shadow_eclipse_annihilation",
        "sound_ripple_dart", "sound_barrier_wall", "sound_resonance_shatter", "sound_cacophony_ruin",
        "blood_spike_lance", "blood_tether_curse", "blood_boiling_surge", "blood_crimson_dragon",
        "gravity_pulse_blast", "gravity_zero_field", "gravity_singularity_pull", "gravity_event_horizon",
        "spatial_rift_blade", "spatial_swap_matrix", "spatial_gate_barrage", "spatial_reality_severance",
        "chrono_velocity_arrow", "chrono_deceleration_zone", "chrono_paradox_reversal", "chrono_absolute_stasis",
        "chaos_entropy_bolt", "chaos_rift_trap", "chaos_entropy_nova", "chaos_genesis_collapse"
    );
    private AdvancedSpellSounds(){}
    public static void register(){
        for(String path:IDS){
            var id=Identifier.of("arcanaworld","skill.authored."+path);
            EVENTS.put(path,Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id)));
        }
    }
    public static boolean contains(String id){return IDS.contains(id);}
    public static SoundEvent get(String id){return EVENTS.get(id);}
    public static Set<String> ids(){return Set.copyOf(IDS);}
}
