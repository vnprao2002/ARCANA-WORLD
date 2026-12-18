package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.network.SpellVisualPayload;
import java.util.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.math.Vec3d;

/** Single-target marks and live links. A visual exists only after the server attaches its effect. */
public final class SpellLinks {
    private static final class Visual {
        final SpellCast cast;
        final UUID instance=UUID.randomUUID();
        private Vec3d last;
        private boolean ended;
        Visual(SpellCast cast){this.cast=cast;}
        void display(byte phase,Vec3d origin,Vec3d vector,Vec3d dimensions,int duration){
            if(ended)return;
            last=origin;
            SpellVisuals.send(cast,instance,phase,origin,vector,dimensions,duration);
        }
        void end(){
            if(ended)return;
            ended=true;
            if(last!=null)SpellVisuals.send(cast,instance,SpellVisualPayload.END,last,Vec3d.ZERO,Vec3d.ZERO,0);
        }
    }
    private record Echo(SpellCast cast,LivingEntity target,DamageEcho damage,Visual visual){}
    private record Epidemic(SpellCast cast,LivingEntity target,EpidemicMark mark,Visual visual){}
    private static final class Tether {
        final SpellCast cast;
        final LivingEntity target;
        final Visual visual;
        BloodTether data;
        Tether(SpellCast c,LivingEntity t){
            cast=c;target=t;visual=new Visual(c);
            data=new BloodTether(c.id,c.owner.getUuid(),t.getUuid(),c.world.getRegistryKey().getValue().toString(),
                now(c)+c.program.ticks("duration"),c.program.value("transfer_cap"),
                c.program.value("transfer_fraction"),c.program.value("break_range"));
        }
        boolean valid(){
            var actor=cast.owner;
            return cast.ownerPresent()&&target.getWorld()==cast.world&&cast.world.isChunkLoaded(target.getBlockPos())
                &&SpellCombat.valid(cast,target)&&data.valid(now(cast),actor.getWorld().getRegistryKey().getValue().toString(),
                    actor.squaredDistanceTo(target),actor.isAlive(),target.isAlive());
        }
        void display(byte phase,int remaining){
            var from=cast.owner.getBoundingBox().getCenter();
            var delta=target.getBoundingBox().getCenter().subtract(from);
            visual.display(phase,from,delta.normalize(),new Vec3d(.14,0,delta.length()),remaining);
        }
        void transferPulse(Vec3d to){
            var from=cast.owner.getBoundingBox().getCenter();
            var delta=to.subtract(from);
            AdvancedSpellPresentation.echo(cast,from,delta.normalize(),new Vec3d(.14,1,delta.length()),7);
        }
    }
    private static final List<Echo> ECHO=new ArrayList<>();
    private static final List<Epidemic> EPIDEMIC=new ArrayList<>();
    private static final List<Tether> TETHERS=new ArrayList<>();
    private SpellLinks(){}
    private static long now(SpellCast c){return c.world.getServer().getOverworld().getTime();}
    private static Vec3d center(LivingEntity target){return target.getBoundingBox().getCenter();}
    private static boolean present(SpellCast c,LivingEntity target){
        // A death may settle the mark early; unloading or leaving the dimension must not.
        return c.ownerPresent()&&target.getWorld()==c.world&&(!target.isRemoved()||!target.isAlive())
            &&c.world.isChunkLoaded(target.getBlockPos());
    }
    private static void targetMark(Visual visual,LivingEntity target,byte phase,int remaining){
        visual.display(phase,center(target),Vec3d.ZERO,new Vec3d(target.getWidth(),target.getHeight(),0),remaining);
    }
    public static void register(){
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{
            if(taken<=0)return;
            for(var echo:new ArrayList<>(ECHO))
                if(echo.target==entity)echo.damage.damageReceived(taken,source instanceof SpellDamage damage&&damage.cast().equals(echo.cast.id));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->removeLinkedTo(handler.player));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player,origin,destination)->removeLinkedTo(player));
    }
    private static void removeLinkedTo(LivingEntity entity){
        ECHO.removeIf(e->{
            if(e.cast.owner!=entity&&e.target!=entity)return false;
            e.visual.end();return true;
        });
        EPIDEMIC.removeIf(e->{
            if(e.cast.owner!=entity&&e.target!=entity)return false;
            e.visual.end();return true;
        });
        TETHERS.removeIf(t->{
            if(t.cast.owner!=entity&&t.target!=entity)return false;
            t.visual.end();return true;
        });
    }
    public static void paradox(SpellCast c,LivingEntity target){
        if(!SpellCombat.valid(c,target)||!present(c,target))return;
        SpellCombat.confirmChronoCast(c,target);
        int duration=c.program.ticks("duration");
        var visual=new Visual(c);
        ECHO.add(new Echo(c,target,new DamageEcho(new DamageEcho.Snapshot(c.id,target.getUuid(),now(c)+duration,c.program.value("damage"),
            c.program.value("stored_fraction"),c.program.value("total_cap"),DamageEcho.Ceiling.TOTAL,0,false)),visual));
        targetMark(visual,target,SpellVisualPayload.RELEASE,duration);
    }
    public static void epidemic(SpellCast c,LivingEntity target){
        if(!target.isAlive()||!present(c,target)||!SpellCombat.biological(target))return;
        int duration=c.program.ticks("duration");
        var mark=new EpidemicMark(target.getHealth(),target.getMaxHealth()*c.program.value("health_loss_fraction"),now(c)+duration);
        var visual=new Visual(c);
        EPIDEMIC.add(new Epidemic(c,target,mark,visual));
        targetMark(visual,target,SpellVisualPayload.RELEASE,duration);
    }
    static boolean cleanseEpidemic(LivingEntity target){
        return EPIDEMIC.removeIf(mark->{
            if(mark.target!=target)return false;
            mark.visual.end();return true;
        });
    }
    public static void tether(SpellCast c,LivingEntity target){
        var tether=new Tether(c,target);
        if(!tether.valid())return;
        TETHERS.removeIf(t->{
            if(!t.cast.owner.getUuid().equals(c.owner.getUuid()))return false;
            t.visual.end();return true;
        });
        TETHERS.add(tether);
        tether.display(SpellVisualPayload.RELEASE,c.program.ticks("duration"));
        SpellTasks.add(c,SpellTasks.Kind.MARK,age->{
            if(!TETHERS.contains(tether)||!c.ownerPresent()||target.getWorld()!=c.world||!c.world.isChunkLoaded(target.getBlockPos())
                    ||!SpellCombat.valid(c,target)||target.squaredDistanceTo(c.owner)>tether.data.breakRange()*tether.data.breakRange())return false;
            int duration=c.program.ticks("duration"),pulse=TimedDamage.pulseTicks(age,duration);
            if(pulse>0)SpellCombat.hit(c,target,c.program.value("dps")*pulse/20,age,false);
            if(!target.isAlive()||age>=duration)return false;
            if(age%2==0)tether.display(SpellVisualPayload.UPDATE,duration-age);
            return true;
        },natural->{TETHERS.remove(tether);tether.visual.end();});
    }
    public static float redirect(LivingEntity actor,DamageSource source,float amount){
        if(source instanceof SpellDamage spell&&spell.redirected())return amount;
        for(var tether:new ArrayList<>(TETHERS))if(tether.cast.owner==actor){
            var c=tether.cast;
            if(!tether.valid())continue;
            var transfer=tether.data.transfer(amount,false);
            if(transfer.toTarget()<=0)return amount;
            var impact=center(tether.target);
            if(tether.target.damage(SpellDamage.redirected(c.world,c.id,c.owner.getUuid(),actor),(float)transfer.toTarget())){
                tether.data=transfer.tether();tether.transferPulse(impact);return (float)transfer.toCaster();
            }
        }
        return amount;
    }
    public static void tick(){
        for(var echo:new ArrayList<>(ECHO)){
            var c=echo.cast;var target=echo.target;
            if(!present(c,target)){ECHO.remove(echo);echo.visual.end();continue;}
            var tick=now(c);
            var result=echo.damage.detonate(tick,!target.isAlive());
            if(result.isEmpty()){
                if(tick%3==0)targetMark(echo.visual,target,SpellVisualPayload.UPDATE,(int)(echo.damage.snapshot().expiresAt()-tick));
                continue;
            }
            ECHO.remove(echo);echo.visual.end();
            c.point=center(target);
            AdvancedSpellPresentation.burst(c,c.point,c.program.value("radius"),13);
            SpellCombat.hitMany(c,SkillTargets.sphere(c.world,c.point,c.program.value("radius"),c.program.targets(),
                e->SpellCombat.valid(c,e)),result.getAsDouble(),1,false);
        }
        for(var mark:new ArrayList<>(EPIDEMIC)){
            var c=mark.cast;var target=mark.target;long tick=now(c);
            var result=mark.mark.evaluate(tick,target.getHealth(),present(c,target),target.isAlive());
            if(result==EpidemicMark.State.ACTIVE){
                if(tick%3==0)targetMark(mark.visual,target,SpellVisualPayload.UPDATE,(int)(mark.mark.expiresAt()-tick));
                continue;
            }
            EPIDEMIC.remove(mark);mark.visual.end();
            if(result==EpidemicMark.State.DETONATE){
                c.point=center(target);
                AdvancedSpellPresentation.frame(c,SpellVisualPayload.IMPACT,c.point,13);
                SpellCombat.hitMany(c,SkillTargets.sphere(c.world,c.point,c.program.value("radius"),c.program.targets(),
                    e->SpellCombat.valid(c,e)),c.program.value("secondary"),1,false);
            }
        }
    }
    public static void clear(){ECHO.clear();EPIDEMIC.clear();TETHERS.clear();}
}
