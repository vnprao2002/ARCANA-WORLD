package com.arcanaworld.remake;

import java.util.Objects;

/** Six independent axes. UNMAPPED is an audit state, never a Generic AoE execution fallback. */
public record SkillContract(Selection selection, Execution execution, Geometry geometry, Timeline timeline,
                            Presentation presentation, Visuals visuals) {
    public enum Selection { UNMAPPED, SELF, ENTITY, GROUND_POINT, DIRECTION }
    public enum Execution { UNMAPPED, MELEE, PROJECTILE, RAY, DASH, SWAP, WALL, ZONE, CHANNEL, SUMMON }
    public enum Geometry { UNMAPPED, NONE, SPHERE, ORIENTED_BOX, LINE, CONE, CYLINDER }
    public record Timeline(int windupTicks,int durationTicks,int pulseIntervalTicks) {
        public Timeline{if(windupTicks<0||durationTicks<0||pulseIntervalTicks<0)throw new IllegalArgumentException("Negative timeline");}
    }
    public record Presentation(String archetype,boolean reviewed){public Presentation{Objects.requireNonNull(archetype);}}
    public record Visuals(String rendererId,String sfxProfile){public Visuals{Objects.requireNonNull(rendererId);Objects.requireNonNull(sfxProfile);}}
    public SkillContract{Objects.requireNonNull(selection);Objects.requireNonNull(execution);Objects.requireNonNull(geometry);Objects.requireNonNull(timeline);Objects.requireNonNull(presentation);Objects.requireNonNull(visuals);}
    public boolean reviewed(){return selection!=Selection.UNMAPPED&&execution!=Execution.UNMAPPED&&geometry!=Geometry.UNMAPPED&&presentation.reviewed();}
    public void requireExecutable(){
        if(!reviewed())throw new IllegalStateException("Skill contract requires per-skill reconciliation");
        if(execution==Execution.CHANNEL&&(timeline.durationTicks()==0||timeline.pulseIntervalTicks()==0))throw new IllegalStateException("Channel timeline missing");
        if(execution==Execution.WALL&&selection!=Selection.GROUND_POINT)throw new IllegalStateException("Wall requires placement target");
        if(execution==Execution.SWAP&&selection!=Selection.ENTITY)throw new IllegalStateException("Swap requires entity target");
    }
    public static SkillContract legacyAudit(String id,String school,int windup){return new SkillContract(Selection.UNMAPPED,Execution.UNMAPPED,Geometry.UNMAPPED,
        new Timeline(windup,0,0),new Presentation("REVIEW_REQUIRED",false),new Visuals(id,school));}
}
