package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.network.SpellVisualPayload;
import java.util.UUID;
import java.util.function.IntSupplier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Network snapshots for authored world shapes, not a second combat executor. */
final class AdvancedSpellPresentation {
    private static final java.util.Map<LivingEntity,SpellCast> DOMES=new java.util.WeakHashMap<>();
    private static final java.util.Map<SpellCast,Long> DOME_CUES=new java.util.WeakHashMap<>();
    private AdvancedSpellPresentation(){}
    static void bindDome(SpellCast cast){DOMES.put(cast.owner,cast);}
    static void unbindDome(SpellCast cast){DOMES.remove(cast.owner,cast);DOME_CUES.remove(cast);}
    static void domeMitigated(LivingEntity bearer,net.minecraft.entity.damage.DamageSource source){
        var cast=DOMES.get(bearer);
        if(cast==null||!cast.ownerPresent()
                ||CombatConditions.remainingFromCast(bearer,cast.id,CombatConditions.Kind.PROJECTILE_RESISTANCE)<=0)return;
        long now=cast.world.getServer().getOverworld().getTime();
        if(now<DOME_CUES.getOrDefault(cast,Long.MIN_VALUE))return;
        DOME_CUES.put(cast,now+5);
        var pos=source.getSource()==null?bearer.getBoundingBox().getCenter():source.getSource().getPos();
        echo(cast,pos,Vec3d.ZERO,new Vec3d(.75,.4,0),8);
    }
    static void clear(){DOMES.clear();DOME_CUES.clear();}
    static boolean owns(SpellCast c){return switch(c.spec.school()){
        case METAL,POISON,LIGHT,SHADOW,SOUND,BLOOD,GRAVITY,SPATIAL,CHRONO,CHAOS->true;
        default->false;
    };}
    static boolean requiresExplicitRelease(SpellCast c){
        return owns(c)&&switch(c.program.shape()){
            case "RAY","DELAYED_RAY","EMERGENCE","PILLAR","TETHER","PARADOX","EPIDEMIC","SWAP","PORTAL_BARRAGE","CLONE_SEQUENCE"->true;
            default->false;
        };
    }
    static Vec3d origin(SpellCast c,boolean aiming){
        return switch(c.program.shape()){
            case "RIFT_LINE","REALITY_CLEAVE","DRAGON_RUSH","RAY","DELAYED_RAY","EMERGENCE"->aiming?c.owner.getEyePos():c.origin;
            case "DOME","CONE","SELF_CONE","SELF_HEAL","SELF_SPHERE","BOX"->c.owner.getBoundingBox().getCenter();
            case "PROJECTILE","MORPHING_PROJECTILE","EXPLODING_PROJECTILE"->c.owner.getEyePos().add(c.direction.multiply(.54)).add(0,-.15,0);
            case "PILLAR","ROOT_PATCH","ERUPTION_SPHERE"->SpellShapes.ground(c,c.point);
            default->c.point;
        };
    }
    static Vec3d dimensions(SpellCast c){
        var p=c.program;
        return switch(p.shape()){
            case "CONE","SELF_CONE"->new Vec3d(p.value("angle"),p.value("height"),p.value("range"));
            case "RAY","DELAYED_RAY","EMERGENCE"->new Vec3d(p.optional("width",.5),p.optional("height",.35),p.value("range"));
            default->{
                double r=p.optional("radius",0)*2;
                yield new Vec3d(p.optional("width",r),p.optional("height",r),p.optional("length",r));
            }
        };
    }
    static void frame(SpellCast c,byte stage,Vec3d origin,int duration){
        SpellVisuals.send(c,c.id,stage,origin,c.direction,dimensions(c),duration);
    }
    static UUID echo(SpellCast c,Vec3d origin,Vec3d vector,Vec3d dim,int duration){
        var id=UUID.randomUUID();SpellVisuals.send(c,id,SpellVisualPayload.RELEASE,origin,vector,dim,duration);return id;
    }
    static void burst(SpellCast c,Vec3d center,double radius,int duration){
        echo(c,center,c.direction,new Vec3d(2*radius,.35,2*radius),duration);
    }
    static void status(SpellCast c,LivingEntity target,StatusKey status,double hint){
        track(c,target,hint,()->{
            long now=c.world.getServer().getOverworld().getTime();
            var effect=EntityCombatStatuses.ledger(target).get(status,now);
            return effect==null||!c.id.equals(effect.cast())||!EntityCombatStatuses.has(target,status)
                ?0:(int)Math.min(effect.expiresAt()-now,200);
        });
    }
    static void condition(SpellCast c,LivingEntity target,CombatConditions.Kind condition,double hint){
        track(c,target,hint,()->CombatConditions.remainingFromCast(target,c.id,condition));
    }
    private static void track(SpellCast c,LivingEntity target,double hint,IntSupplier remaining){
        int duration=remaining.getAsInt();
        if(duration<=0)return;
        var dim=new Vec3d(target.getWidth(),target.getHeight(),hint);var at=new Vec3d[]{target.getBoundingBox().getCenter()};
        var id=echo(c,at[0],Vec3d.ZERO,dim,duration);
        SpellTasks.add(c,SpellTasks.Kind.GENERAL,age->{
            if(!target.isAlive()||target.getWorld()!=c.world)return false;
            int left=remaining.getAsInt();if(left<=0)return false;
            at[0]=target.getBoundingBox().getCenter();
            if(age%3==0)SpellVisuals.send(c,id,SpellVisualPayload.UPDATE,at[0],Vec3d.ZERO,dim,left);
            return true;
        },natural->SpellVisuals.send(c,id,SpellVisualPayload.END,at[0],Vec3d.ZERO,Vec3d.ZERO,0));
    }
}
