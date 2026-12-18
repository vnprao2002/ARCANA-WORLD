package com.arcanaworld.magic;

import java.util.List;

/** Exact catalog values and surviving per-ID behavior text; no implicit Spark geometry/damage. */
public record SpellSpec(String id,MagicSchool school,int slot,int castTicks,int manaCost,int cooldownTicks,
        List<CastArchetype> archetypes,String nameVi,String roleSpec,String geometrySpec,String damageSpec,String behaviorSpec){
    public SpellSpec{
        archetypes=List.copyOf(archetypes);
        if(id==null||school==null||!id.matches("arcanaworld:[a-z_]+")||!id.startsWith(school.id()+"_")||slot<1||slot>4||castTicks<0||manaCost<0||cooldownTicks<1
                ||archetypes.isEmpty()||nameVi==null||roleSpec==null||geometrySpec==null||damageSpec==null||behaviorSpec==null)
            throw new IllegalArgumentException("Invalid spell spec: "+id);
    }
    public boolean ultimate(){return slot==4;}
    public boolean available(int coreRealm,int elementalRealm){
        if(coreRealm<1||coreRealm>6||elementalRealm<1||elementalRealm>4)return false;
        return coreRealm>=Math.min(slot,3)&&elementalRealm>=slot;
    }
}
