package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import java.util.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

/** Attached single-target mechanics: no six overlapping copies of one capped explosion. */
public final class SpellLinks {
    private record Echo(SpellCast cast,LivingEntity target,DamageEcho damage){}
    private record Epidemic(SpellCast cast,LivingEntity target,EpidemicMark mark){}
    private static final class Tether{final SpellCast cast;final LivingEntity target;BloodTether data;Tether(SpellCast c,LivingEntity t){cast=c;target=t;data=new BloodTether(c.id,c.owner.getUuid(),t.getUuid(),c.world.getRegistryKey().getValue().toString(),now(c)+c.program.ticks("duration"),c.program.value("transfer_cap"));}}
    private static final List<Echo> ECHO=new ArrayList<>();private static final List<Epidemic> EPIDEMIC=new ArrayList<>();private static final List<Tether> TETHERS=new ArrayList<>();
    private SpellLinks(){}
    private static long now(SpellCast c){return c.world.getServer().getOverworld().getTime();}
    public static void register(){ServerLivingEntityEvents.AFTER_DAMAGE.register((entity,source,base,taken,blocked)->{
        if(taken<=0)return;for(var echo:new ArrayList<>(ECHO))if(echo.target==entity)echo.damage.damageReceived(taken,source instanceof SpellDamage damage&&damage.cast().equals(echo.cast.id));
    });}
    public static void paradox(SpellCast c,LivingEntity target){
        SpellCombat.confirmChronoCast(c,target);
        ECHO.add(new Echo(c,target,new DamageEcho(new DamageEcho.Snapshot(c.id,target.getUuid(),now(c)+c.program.ticks("duration"),c.program.value("damage"),c.program.value("stored_fraction"),c.program.value("total_cap"),DamageEcho.Ceiling.TOTAL,0,false))));
    }
    public static void epidemic(SpellCast c,LivingEntity target){
        if(!target.isAlive()||!SpellCombat.biological(target))return;
        var mark=new EpidemicMark(target.getHealth(),target.getMaxHealth()*c.program.value("health_loss_fraction"),
            now(c)+c.program.ticks("duration"));
        EPIDEMIC.add(new Epidemic(c,target,mark));
    }
    static boolean cleanseEpidemic(LivingEntity target){
        return EPIDEMIC.removeIf(mark->mark.target==target);
    }
    public static void tether(SpellCast c,LivingEntity target){
        TETHERS.removeIf(t->t.cast.owner.getUuid().equals(c.owner.getUuid()));
        var tether=new Tether(c,target);TETHERS.add(tether);
        SpellTasks.add(c,SpellTasks.Kind.MARK,age->{
            if(!TETHERS.contains(tether)||!c.ownerPresent()||!target.isAlive()||target.getWorld()!=c.world||target.squaredDistanceTo(c.owner)>Math.pow(c.program.value("break_range"),2))return false;
            int duration=c.program.ticks("duration"), pulse=TimedDamage.pulseTicks(age,duration);
            if(pulse>0)SpellCombat.hit(c,target,c.program.value("dps")*pulse/20,age,false);
            return age<duration;
        },natural->TETHERS.remove(tether));
    }
    public static float redirect(LivingEntity actor,DamageSource source,float amount){
        if(source instanceof SpellDamage spell&&spell.redirected())return amount;
        for(var tether:new ArrayList<>(TETHERS))if(tether.cast.owner==actor){
            var c=tether.cast;
            if(!c.ownerPresent()||tether.target.getWorld()!=c.world||!tether.data.valid(now(c),actor.getWorld().getRegistryKey().getValue().toString(),actor.squaredDistanceTo(tether.target),actor.isAlive(),tether.target.isAlive()))continue;
            var transfer=tether.data.transfer(amount,false);if(transfer.toTarget()<=0)return amount;
            if(tether.target.damage(SpellDamage.redirected(c.world,c.id,c.owner.getUuid(),actor),(float)transfer.toTarget())){tether.data=transfer.tether();return (float)transfer.toCaster();}
        }return amount;
    }
    public static void tick(){
        for(var echo:new ArrayList<>(ECHO)){
            if(echo.target.isRemoved()&&echo.target.isAlive()){ECHO.remove(echo);continue;}
            var result=echo.damage.detonate(now(echo.cast),!echo.target.isAlive());if(result.isPresent()){
                var c=echo.cast;c.point=echo.target.getBoundingBox().getCenter();
                SpellCombat.hitMany(c,SkillTargets.sphere(c.world,c.point,c.program.value("radius"),c.program.targets(),e->SpellCombat.valid(c,e)),result.getAsDouble(),1,false);ECHO.remove(echo);
            }
        }
        for(var mark:new ArrayList<>(EPIDEMIC)){
            var c=mark.cast;var target=mark.target;
            boolean present=target.getWorld()==c.world&&(!target.isRemoved()||!target.isAlive())
                &&c.world.isChunkLoaded(target.getBlockPos());
            var result=mark.mark.evaluate(now(c),target.getHealth(),present,target.isAlive());
            if(result==EpidemicMark.State.ACTIVE)continue;
            EPIDEMIC.remove(mark);
            if(result==EpidemicMark.State.DETONATE){
                c.point=target.getBoundingBox().getCenter();
                SpellCombat.hitMany(c,SkillTargets.sphere(c.world,c.point,c.program.value("radius"),c.program.targets(),e->SpellCombat.valid(c,e)),
                    c.program.value("secondary"),1,false);
            }
        }
    }
    public static void clear(){ECHO.clear();EPIDEMIC.clear();TETHERS.clear();}
}
