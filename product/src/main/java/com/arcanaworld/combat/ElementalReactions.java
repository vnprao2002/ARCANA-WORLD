package com.arcanaworld.combat;

import com.arcanaworld.magic.MagicSchool;
import java.util.*;

/** File03 §6.1: explicit reaction recipes, sharing ONE per-target60-tick lock. */
public final class ElementalReactions {
    public enum Kind { CONDUCTIVE_ARC,PERMAFROST_SNAP,WILDFIRE_BLOOM,SEPTIC_HEMORRHAGE,GRAVITATIONAL_SLINGSHOT,HARMONIC_SHATTER }
    public record Incoming(MagicSchool school,double damage,boolean shielded,boolean inPlantZone,boolean magneticGrasp,boolean boss){
        public Incoming{if(school==null||!Double.isFinite(damage)||damage<0)throw new IllegalArgumentException("Invalid reaction hit");}
    }
    public record Secondary(MagicSchool school,double damage,double radius,int maxTargets,boolean excludePrimary){}
    public record AppliedStatus(StatusKey key,int ticks,double potency){}
    public record Result(Kind kind,MagicSchool damageSchool,double primaryDamage,double shieldDamageMultiplier,
            List<Secondary> secondary,List<AppliedStatus> statuses,double healingReduction,int healingReductionTicks){
        public Result{secondary=List.copyOf(secondary);statuses=List.copyOf(statuses);}
    }
    private ElementalReactions(){}
    public static Optional<Result> onHit(StatusLedger target,Incoming hit,long now){
        var school=hit.school;Kind kind=null;
        if(school==MagicSchool.LIGHTNING&&target.has(StatusKey.WET,now))kind=Kind.CONDUCTIVE_ARC;
        else if(school==MagicSchool.ICE&&target.has(StatusKey.WET,now))kind=Kind.PERMAFROST_SNAP;
        else if((school==MagicSchool.FIRE&&(target.has(StatusKey.ROOTED,now)||hit.inPlantZone))
                ||(school==MagicSchool.PLANT&&target.has(StatusKey.BURN,now)))kind=Kind.WILDFIRE_BLOOM;
        else if((school==MagicSchool.POISON&&target.has(StatusKey.BLEEDING,now))
                ||(school==MagicSchool.BLOOD&&target.has(StatusKey.ACID_CORROSION,now)))kind=Kind.SEPTIC_HEMORRHAGE;
        else if(school==MagicSchool.SOUND&&(hit.shielded||target.has(StatusKey.FREEZE,now)||hit.magneticGrasp))kind=Kind.HARMONIC_SHATTER;
        if(kind==null||!target.claimReaction(now))return Optional.empty();
        return Optional.of(switch(kind){
            case CONDUCTIVE_ARC->{target.remove(StatusKey.WET);yield new Result(kind,MagicSchool.LIGHTNING,4,1,
                List.of(new Secondary(MagicSchool.LIGHTNING,3,3.5,2,true)),List.of(new AppliedStatus(StatusKey.ELECTROCUTED,8,0)),0,0);}
            case PERMAFROST_SNAP->{target.remove(StatusKey.WET);target.remove(StatusKey.CHILL);yield new Result(kind,MagicSchool.ICE,3,1,List.of(),
                List.of(hit.boss?new AppliedStatus(StatusKey.CHILL,30,.35):new AppliedStatus(StatusKey.FREEZE,24,0)),0,0);}
            case WILDFIRE_BLOOM->{target.shorten(StatusKey.ROOTED,10,now);yield new Result(kind,MagicSchool.FIRE,0,1,
                List.of(new Secondary(MagicSchool.FIRE,5,3,5,false)),List.of(new AppliedStatus(StatusKey.BURN,60,2)),0,0);}
            case SEPTIC_HEMORRHAGE->new Result(kind,school,4.5,1,List.of(),List.of(),.25,80);
            case HARMONIC_SHATTER->{
                // A present shield takes this branch; multiplying shield damage must never multiply health damage.
                if(hit.shielded)yield new Result(kind,MagicSchool.SOUND,0,1.5,List.of(),List.of(),0,0);
                if(target.has(StatusKey.FREEZE,now)){
                    target.remove(StatusKey.FREEZE);yield new Result(kind,MagicSchool.SOUND,0,1,
                        List.of(new Secondary(MagicSchool.SOUND,5.5,2.5,16,false)),List.of(new AppliedStatus(StatusKey.ACID_CORROSION,60,.12)),0,0);
                }
                // Magnetic grasp is a qualifying state, but no extra unshielded/unfrozen damage is specified.
                yield new Result(kind,MagicSchool.SOUND,0,1,List.of(),List.of(),0,0);
            }
            case GRAVITATIONAL_SLINGSHOT->throw new IllegalStateException("Resolved on projectile crossing, not on a spell hit");
        });
    }
    public record ProjectileGravity(boolean accelerated,UUID zone){
        public static ProjectileGravity fresh(){return new ProjectileGravity(false,null);}
        public ProjectileGravity cross(UUID friendlyZone){return accelerated?this:new ProjectileGravity(true,Objects.requireNonNull(friendlyZone));}
        public double speedMultiplier(){return accelerated?1.25:1;}
        public double impactBonus(UUID containingZone){return accelerated&&Objects.equals(zone,containingZone)?2.5:0;}
    }
}
