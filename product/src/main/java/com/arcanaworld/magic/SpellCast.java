package com.arcanaworld.magic;

import com.arcanaworld.combat.CastHitLedger;
import com.arcanaworld.equipment.ArcaneFocusRules;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/** One authoritative cast snapshot, shared by distinct executors and presentation. */
public final class SpellCast {
    public final UUID id=UUID.randomUUID();
    public final ServerPlayerEntity owner;
    public final ServerWorld world;
    public final SpellSpec spec;
    public final SpellProgram program;
    public final double damageScale,projectileSpeed,effectScale,utilityScale;
    public final int paidMana;
    public final long start,schoolEpoch;
    public final CastLifecycle lifecycle;
    public Vec3d origin,direction,point;
    public final Set<UUID> impactVisuals=new HashSet<>();
    final Set<UUID> telegraphViewers=new HashSet<>();
    public final Set<UUID> hitVictims=new HashSet<>();
    private final Map<Integer,CastHitLedger> pulses=new HashMap<>();
    public boolean masteryHit,cultivationSettled,passiveProc,chronoSettled,ambushSpent,healed,ended;
    public SpellCast(ServerPlayerEntity owner,SpellSpec spec,SpellProgram program,Vec3d aim,Vec3d target,int paid,int cooldown,long now,
                     ArcaneFocusRules.CastFocus focus){
        this.owner=owner;world=owner.getServerWorld();this.spec=spec;this.program=program;paidMana=paid;start=now;
        var state=com.arcanaworld.player.ArcanaServer.stateOf(owner);
        schoolEpoch=state.magic().schoolSwitchReadyAt();
        var mastery=state.schools().get(spec.school().id()).mastery().mastery();
        damageScale=1+mastery.damageBonus();
        projectileSpeed=focus.projectileSpeed(1+.12*mastery.choices().values().stream()
            .filter(b->b==com.arcanaworld.progression.SchoolMastery.Branch.CONTROL).count());
        effectScale=1+.08*mastery.choices().values().stream().filter(b->b==com.arcanaworld.progression.SchoolMastery.Branch.OFFENSIVE).count();
        utilityScale=1+.08*mastery.choices().values().stream().filter(b->b==com.arcanaworld.progression.SchoolMastery.Branch.UTILITY).count();
        origin=owner.getBoundingBox().getCenter();direction=aim.normalize();point=target;
        CastLifecycle.Mode mode=switch(program.shape()){
            case "SKYFALL","RAIN","CONSTELLATION_BURST","GENESIS","HORIZON","PILLAR"->CastLifecycle.Mode.SKYFALL;
            case "RAY_SEQUENCE","PROJECTILE_SEQUENCE","CLONE_SEQUENCE","PORTAL_BARRAGE"->CastLifecycle.Mode.SEQUENTIAL;
            case "WALL","ROOT_PATCH","ERUPTION_PROJECTILE","ERUPTION_LINE","ERUPTION_SPHERE","EMERGENCE"->CastLifecycle.Mode.GROUND;
            case "SERPENT","RECURSIVE_VORTEX","EPIDEMIC","PARADOX","CHAIN","CLUSTER_NOVA","MORPHING_PROJECTILE"->CastLifecycle.Mode.TRANSFORMING;
            case "CYLINDER","RECTANGLE_ZONE","GRID","CLOUD","GRAVITY_FIELD","SINGULARITY","STASIS","TRAP","DOME","HEXAGON","ECLIPSE","SELF_GROVE","BLADE_STORM"->CastLifecycle.Mode.ZONE;
            default->CastLifecycle.Mode.INSTANT;
        };
        lifecycle=new CastLifecycle(id,spec,mode,paid,now,cooldown);
    }
    public boolean claim(int phase,LivingEntity target){return pulses.computeIfAbsent(phase,k->new CastHitLedger(id,program.targets())).claim(0,target.getUuid());}
    public boolean ownerPresent(){return owner.isAlive()&&!owner.isRemoved()&&owner.getWorld()==world&&world.getServer().getPlayerManager().getPlayer(owner.getUuid())==owner;}
    public boolean innateEligible(com.arcanaworld.player.PlayerArcana state){
        return state.activeSchool().equals(spec.school().id())&&state.magic().schoolSwitchReadyAt()==schoolEpoch;
    }
    public double parameter(String key,double absent){return program.optional(key,absent);}
}
