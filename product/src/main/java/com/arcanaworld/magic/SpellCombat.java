package com.arcanaworld.magic;

import com.arcanaworld.combat.*;
import com.arcanaworld.player.ArcanaServer;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.GolemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Common damage application; per-ID executors retain their shapes, schedules and side effects. */
public final class SpellCombat {
    private SpellCombat(){}
    public static boolean valid(SpellCast c,LivingEntity target){
        if(target==c.owner||!target.isAlive()||target.isSpectator()||target.isInvulnerable()||target.isTeammate(c.owner)||!NoncombatServiceNpc.canTarget(target))return false;
        if(target instanceof TameableEntity pet&&c.owner.getUuid().equals(pet.getOwnerUuid()))return false;
        return !(target instanceof ServerPlayerEntity player)||c.owner.shouldDamagePlayer(player);
    }
    public static boolean allied(SpellCast c,LivingEntity target){return target==c.owner||target.isTeammate(c.owner)||(target instanceof TameableEntity pet&&c.owner.getUuid().equals(pet.getOwnerUuid()));}
    public static boolean biological(LivingEntity target){return !(target instanceof GolemEntity)&&target.canHaveStatusEffect(new StatusEffectInstance(StatusEffects.POISON,1));}
    public static boolean hit(SpellCast c,LivingEntity target,double base,int phase,boolean projectile){return !hitMany(c,List.of(target),base,phase,projectile).isEmpty();}
    public static List<LivingEntity> hitMany(SpellCast c,List<LivingEntity> targets,double base,int phase,boolean projectile){
        return hitMany(c,targets,base,phase,projectile,true);
    }
    static void shatter(SpellCast c,List<LivingEntity> targets,double base,int phase){
        hitMany(c,targets,base,phase,false,false);
    }
    private static List<LivingEntity> hitMany(SpellCast c,List<LivingEntity> targets,double base,int phase,boolean projectile,boolean applyHitEffects){
        var applied=new ArrayList<LivingEntity>();var facts=new ArrayList<PassiveRules.Target>();
        boolean direct=phase<100&&!ArcanaServer.isProcessingPeriodicDamage()&&!c.program.shape().equals("TETHER");
        for(var target:targets){
            if(!valid(c,target)||!c.claim(phase,target))continue;
            var ledger=EntityCombatStatuses.ledger(target);long now=c.world.getServer().getOverworld().getTime();
            if(target.isWet()&&!ledger.has(StatusKey.WET,now))EntityCombatStatuses.apply(target,StatusKey.WET,80,0,null,"environment",false);
            boolean wet=ledger.has(StatusKey.WET,now);boolean bio=biological(target);
            double multiplier=target instanceof ServerPlayerEntity?.75:1;
            if(c.program.has("undead_multiplier")&&target.getType().isIn(net.minecraft.registry.tag.EntityTypeTags.UNDEAD))multiplier*=c.program.value("undead_multiplier");
            boolean ownerPresent=c.ownerPresent();
            var state=ownerPresent?ArcanaServer.stateOf(c.owner):null;double pen=c.parameter("armor_pen",0);
            if(state!=null&&direct&&c.spec.school()==MagicSchool.METAL&&c.innateEligible(state))
                pen+=PassiveRules.modifiers(MagicSchool.METAL,state.magic().passive(MagicSchool.METAL)).armorPenetration();
            double damage=base*c.damageScale*multiplier, bonus=0;
            if(state!=null&&direct&&c.spec.school()==MagicSchool.SHADOW&&c.innateEligible(state)
                    &&!c.ambushSpent&&now-state.lastCombatTick()>=160&&SpellProgress.hostile(target)
                    &&target instanceof MobEntity mob&&mob.getTarget()!=c.owner&&c.spec.slot()==1)
                bonus=PassiveRules.ambushBonus(state.magic().passive(MagicSchool.SHADOW),now,true,damage);
            var attacker=ownerPresent?c.owner:null;
            var source=new SpellDamage(c.world,c.id,c.spec.school(),c.owner.getUuid(),attacker,attacker,pen,projectile);
            boolean shieldBefore=target.getAbsorptionAmount()>0||CombatConditions.has(target,CombatConditions.Kind.SHIELD);
            if(c.spec.school()==MagicSchool.SOUND&&shieldBefore&&now>=ledger.snapshot().reactionReadyAt())source.amplifyShield(1.5);
            float before=target.getHealth();
            boolean success=base>0&&target.damage(source,(float)(damage+bonus));
            if(!success)continue;
            boolean hpLost=target.getHealth()<before;
            if(bonus>0&&hpLost){
                c.ambushSpent=true;
                ArcanaServer.update(c.owner,s->s.withMagic(s.magic().with(MagicSchool.SHADOW,PassiveRules.confirmAmbush(s.magic().passive(MagicSchool.SHADOW),now))));
                c.world.spawnParticles(net.minecraft.particle.ParticleTypes.CRIT,target.getX(),target.getBodyY(.55),target.getZ(),4,.17,.21,.17,.02);
            }
            applied.add(target);c.hitVictims.add(target.getUuid());SpellVisuals.impact(c,target);
            boolean elementary=direct&&hpLost&&!c.cultivationSettled&&c.ownerPresent()
                &&com.arcanaworld.progression.CultivationRuntime.isElementTarget(c.owner,target);
            if(elementary)c.cultivationSettled=true;
            SpellProgress.confirm(c.world.getServer(),c.owner.getUuid(),c.id,c.spec.id(),target,false,elementary);
            if(direct&&hpLost){
                confirmChronoCast(c,target);
                facts.add(new PassiveRules.Target(target.getUuid(),true,SpellProgress.hostile(target),false,SpellProgress.dummy(target),target.isInvulnerable(),wet,bio,!bio));
            }
            var reaction=ElementalReactions.onHit(ledger,new ElementalReactions.Incoming(c.spec.school(),base*c.damageScale,
                shieldBefore,c.spec.school()==MagicSchool.FIRE&&SpellFields.inBramble(c,target),
                CombatConditions.has(target,CombatConditions.Kind.MAGNETIC),target instanceof BossControlTarget),now);
            if(reaction.isPresent()){
                var result=reaction.get();
                if(result.kind()==ElementalReactions.Kind.WILDFIRE_BLOOM)EntityCombatStatuses.syncRootDuration(target);
                for(var key:new StatusKey[]{StatusKey.WET,StatusKey.CHILL,StatusKey.FREEZE})if(!ledger.has(key,now))target.removeStatusEffect(ControlEffects.entry(key));
                raw(c,target,result.damageSchool(),result.primaryDamage());
                for(var status:result.statuses())EntityCombatStatuses.applySpell(target,status.key(),status.ticks(),status.potency(),c.owner.getUuid(),c.spec.id(),c.id,!bio);
                if(result.healingReduction()>0)EntityCombatStatuses.healingPenalty(target,result.healingReduction(),result.healingReductionTicks());
                for(var splash:result.secondary())for(var victim:SkillTargets.sphere(c.world,target.getBoundingBox().getCenter(),splash.radius(),splash.maxTargets(),e->valid(c,e)&&(!splash.excludePrimary()||e!=target)))raw(c,victim,splash.school(),splash.damage());
                SpellProgress.confirm(c.world.getServer(),c.owner.getUuid(),c.id,c.spec.id(),target,true);
            }
            if(c.spec.school()==MagicSchool.FIRE&&ledger.has(StatusKey.WET,now)){
                target.removeStatusEffect(ControlEffects.entry(StatusKey.WET));
                ledger.remove(StatusKey.WET);
            }
            if(applyHitEffects)effects(c,target);
        }
        if(!c.passiveProc&&!facts.isEmpty()&&c.ownerPresent()&&c.innateEligible(ArcanaServer.stateOf(c.owner))){
            var state=ArcanaServer.stateOf(c.owner);
            var chosen=facts.stream().filter(PassiveRules.Target::combatEligible)
                .filter(t->c.spec.school()!=MagicSchool.POISON||(t.biological()&&!t.poisonImmune())).findFirst();
            if(chosen.isPresent()){
                c.passiveProc=true;
                long now=c.world.getServer().getOverworld().getTime();
                if(c.spec.school()==MagicSchool.POISON){
                    applied.stream().filter(e->e.getUuid().equals(chosen.get().id())&&e.isAlive()).findFirst()
                        .ifPresent(entity->SpellPassives.poisonHit(c,entity,now));
                }
                var outcome=PassiveRules.onConfirmedHit(c.spec.school(),state.magic().passive(c.spec.school()),c.spec,List.of(chosen.get()),now,c.owner.getHealth(),c.owner.getMaxHealth(),true);
                if(ArcanaServer.update(c.owner,s->s.withMagic(s.magic().with(c.spec.school(),outcome.state()))))
                    applyPassive(c,outcome.effects(),applied);
            }
        }
        return applied;
    }
    static void confirmChronoCast(SpellCast c,LivingEntity target){
        if(c.spec.school()!=MagicSchool.CHRONO||c.chronoSettled||!c.ownerPresent()||target.isInvulnerable()||target.getWorld()!=c.world||!SpellProgress.hostile(target))return;
        long now=c.world.getServer().getOverworld().getTime();
        var state=ArcanaServer.stateOf(c.owner);
        if(!c.innateEligible(state))return;
        var outcome=PassiveRules.chronoCast(state.magic().passive(MagicSchool.CHRONO),c.spec,true,now,c.spec.cooldownTicks());
        var cds=new HashMap<>(state.cooldowns());
        for(var effect:outcome.effects())if(effect instanceof PassiveRules.CooldownRefund refund){
            // Do not shorten a newer cast of the same skill when an older effect lands.
            long readyAt=c.lifecycle.readyAt();
            if(cds.getOrDefault(c.spec.id(),0L)==readyAt)cds.put(c.spec.id(),Math.max(now,readyAt-refund.ticks()));
        }
        c.chronoSettled=ArcanaServer.update(c.owner,s->s.with(s.mana(),cds,s.schools(),now,s.regenBlockedUntil())
            .withMagic(s.magic().with(MagicSchool.CHRONO,outcome.state())));
    }
    static void gravityProjectileBonus(SpellCast c,LivingEntity target,double amount){raw(c,target,MagicSchool.GRAVITY,amount);}
    private static void raw(SpellCast c,LivingEntity target,MagicSchool school,double amount){
        if(amount<=0||!valid(c,target))return;
        var attacker=c.ownerPresent()?c.owner:null;
        target.damage(new SpellDamage(c.world,c.id,school,c.owner.getUuid(),attacker,attacker,0,false),(float)(amount*(target instanceof ServerPlayerEntity?.75:1)));
    }
    public static void effects(SpellCast c,LivingEntity target){
        var p=c.program;boolean bio=biological(target);UUID owner=c.owner.getUuid();
        double disrupt=1;
        if(c.spec.school()==MagicSchool.SOUND&&c.ownerPresent()){
            var state=ArcanaServer.stateOf(c.owner);
            if(state.activeSchool().equals(MagicSchool.SOUND.id()))disrupt=PassiveRules.modifiers(MagicSchool.SOUND,state.magic().passive(MagicSchool.SOUND)).soundControlMultiplier();
        }
        if(p.has("wet_ticks"))EntityCombatStatuses.applySpell(target,StatusKey.WET,p.ticks("wet_ticks"),0,owner,c.spec.id(),c.id,false);
        if(p.has("burn_dps"))burn(c,target,p.value("burn_dps"),p.ticks("burn_ticks"));
        if(p.has("bleed_dps")){
            int applied=EntityCombatStatuses.applySpell(target,StatusKey.BLEEDING,p.ticks("bleed_ticks"),p.value("bleed_dps")*c.damageScale*(target instanceof ServerPlayerEntity?.75:1),owner,c.spec.id(),c.id,!bio);
            if(applied>0&&c.spec.school()==MagicSchool.BLOOD&&c.spec.slot()==1)AdvancedSpellPresentation.status(c,target,StatusKey.BLEEDING,-1);
        }
        if(p.has("slow")&&!Set.of("TIME_FIELD","GRID").contains(p.shape())&&!p.id().equals("arcanaworld:plant_bramble_patch")){
            CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,Math.min(1,p.value("slow")*c.effectScale*disrupt),(int)p.optional("slow_ticks",20));
            if(c.spec.school()==MagicSchool.BLOOD&&c.spec.slot()==3)
                AdvancedSpellPresentation.condition(c,target,CombatConditions.Kind.SLOW,-1);
            if(c.spec.school()==MagicSchool.WIND&&c.spec.slot()==2)
                c.world.spawnParticles(net.minecraft.particle.ParticleTypes.CLOUD,target.getX(),target.getY()+.13,target.getZ(),3,.15,.10,.15,.007);
        }
        if(p.has("armor_reduction")&&bio){
            int applied=EntityCombatStatuses.applySpell(target,StatusKey.ACID_CORROSION,p.ticks("armor_ticks"),Math.min(.15,p.value("armor_reduction")*c.effectScale),owner,c.spec.id(),c.id,false);
            if(applied>0&&c.spec.school()==MagicSchool.SOUND)AdvancedSpellPresentation.status(c,target,StatusKey.ACID_CORROSION,-1);
        }
        if(p.has("root_ticks")){
            int ticks=EntityCombatStatuses.applySpell(target,StatusKey.ROOTED,p.ticks("root_ticks"),0,owner,c.spec.id(),c.id,false);
            if(ticks>0&&c.spec.school()==MagicSchool.PLANT)TerrainSpells.rootBinding(c,target);
            if(ticks>0&&c.spec.school()==MagicSchool.METAL)AdvancedSpellPresentation.status(c,target,StatusKey.ROOTED,0);
            if(ticks>0&&c.spec.school()==MagicSchool.SHADOW){
                AdvancedSpellPresentation.echo(c,target.getPos(),Vec3d.ZERO,new Vec3d(target.getWidth(),-4,0),Math.min(ticks,12));
            }
        }
        if(p.has("freeze_ticks")){
            int ticks=EntityCombatStatuses.applySpell(target,StatusKey.FREEZE,p.ticks("freeze_ticks"),0,owner,c.spec.id(),c.id,false);
            if(ticks>0&&c.spec.school()==MagicSchool.ICE&&EntityCombatStatuses.has(target,StatusKey.FREEZE))
                c.world.spawnParticles(net.minecraft.particle.ParticleTypes.SNOWFLAKE,target.getX(),target.getBodyY(.35),target.getZ(),8,.29,.22,.29,.012);
        }
        if(p.has("stun_ticks"))CombatConditions.apply(target,c.id,CombatConditions.Kind.STUN,0,p.ticks("stun_ticks"));
        if(p.has("stagger_ticks"))CombatConditions.apply(target,c.id,CombatConditions.Kind.STUN,0,(int)Math.ceil(p.ticks("stagger_ticks")*disrupt));
        if(p.has("magnetic_ticks"))CombatConditions.apply(target,c.id,CombatConditions.Kind.MAGNETIC,0,p.ticks("magnetic_ticks"));
        if(p.has("entropy_ticks"))EntityCombatStatuses.applySpell(target,StatusKey.ENTROPY_MARK,p.ticks("entropy_ticks"),.1,owner,c.spec.id(),c.id,false);
        if(p.has("glowing_ticks"))target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING,p.ticks("glowing_ticks"),0,false,false));
        if(p.has("blind_ticks")&&target instanceof MobEntity&&target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,p.ticks("blind_ticks"),0,false,false))
                &&c.spec.school()==MagicSchool.LIGHT)
            AdvancedSpellPresentation.echo(c,target.getBoundingBox().getCenter(),Vec3d.ZERO,new Vec3d(target.getWidth(),-2,0),8);
        if(p.has("accuracy_reduction")&&target instanceof MobEntity)CombatConditions.apply(target,c.id,CombatConditions.Kind.ACCURACY,Math.min(1,p.value("accuracy_reduction")*c.effectScale),p.ticks("accuracy_ticks"));
        if(p.has("vision_reduction")&&!p.shape().equals("ECLIPSE")&&target instanceof MobEntity)CombatConditions.apply(target,c.id,CombatConditions.Kind.VISION,Math.min(1,p.value("vision_reduction")*c.effectScale),(int)p.optional("vision_ticks",20));
        if(p.has("push")){var away=c.spec.school()==MagicSchool.WATER&&p.shape().equals("WAVE")||c.spec.school()==MagicSchool.WIND&&c.spec.slot()==1
            ?c.direction:target.getPos().subtract(c.point);if(away.horizontalLengthSquared()==0)away=c.direction;SpellTasks.force(c,target,new Vec3d(away.x,0,away.z).normalize().multiply(p.value("push")));}
        if(p.has("lift"))SpellTasks.force(c,target,new Vec3d(0,p.value("lift"),0));
        if(p.has("suspend_ticks")&&!p.shape().equals("GRAVITY_FIELD")){
            if(target instanceof BossControlTarget)CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,p.optional("boss_slow",.4),p.ticks("suspend_ticks"));
            else CombatConditions.apply(target,c.id,CombatConditions.Kind.SUSPEND,0,p.ticks("suspend_ticks"));
            if(c.spec.school()==MagicSchool.WATER)SpellShapes.waterPrisonVisual(c,target);
        }
        if(p.has("interrupt")&&SpellRuntime.interrupt(target,CastLifecycle.Cause.SOUND_INTERRUPT)&&c.spec.school()==MagicSchool.SOUND)
            AdvancedSpellPresentation.echo(c,target.getBoundingBox().getCenter(),Vec3d.ZERO,new Vec3d(target.getWidth(),-1,0),8);
        if(p.has("heal_on_hit")&&c.ownerPresent()&&!c.healed&&SpellProgress.hostile(target)&&!SpellProgress.dummy(target)){
            float hp=c.owner.getHealth();c.owner.heal((float)p.value("heal_on_hit"));c.healed=true;
            if(c.spec.school()==MagicSchool.PLANT&&c.owner.getHealth()>hp)
                TerrainSpells.healingLeaf(c,target.getBoundingBox().getCenter(),c.owner.getBoundingBox().getCenter());
            if(c.spec.school()==MagicSchool.BLOOD&&c.spec.slot()==4&&c.owner.getHealth()>hp){
                var from=target.getBoundingBox().getCenter();var delta=c.owner.getBoundingBox().getCenter().subtract(from);
                AdvancedSpellPresentation.echo(c,from,delta.normalize(),new Vec3d(.32,-1,delta.length()),11);
            }
        }
    }
    public static void burn(SpellCast c,LivingEntity target,double dps,int ticks){
        if(!valid(c,target))return;EntityCombatStatuses.applySpell(target,StatusKey.BURN,ticks,dps*c.damageScale*(target instanceof ServerPlayerEntity?.75:1),c.owner.getUuid(),c.spec.id(),c.id,false);
        if(c.ownerPresent()){ArcanaServer.enemyContact(c.owner,target);ArcanaServer.markCombat(c.owner);}
    }
    public static void pull(SpellCast c,LivingEntity target,Vec3d center){
        if(!valid(c,target))return;var delta=center.subtract(target.getPos());double distance=delta.length();if(distance==0)return;
        target.move(MovementType.SELF,delta.multiply(Math.min(distance,MagicBalance.CURRENT.gentlePullBlocksPerTick())/distance));target.velocityModified=true;
    }
    static void extinguishBurn(LivingEntity ally){
        ally.removeStatusEffect(ControlEffects.entry(StatusKey.BURN));
        EntityCombatStatuses.ledger(ally).remove(StatusKey.BURN);
        ally.extinguish();
    }
    static boolean cleanseTidalWave(LivingEntity ally){
        boolean burning=ally.getFireTicks()>0||EntityCombatStatuses.has(ally,StatusKey.BURN);
        boolean corroded=EntityCombatStatuses.has(ally,StatusKey.ACID_CORROSION);
        extinguishBurn(ally);
        ally.removeStatusEffect(ControlEffects.entry(StatusKey.ACID_CORROSION));
        EntityCombatStatuses.ledger(ally).remove(StatusKey.ACID_CORROSION);
        return burning||corroded;
    }
    public static void allies(SpellCast c,Vec3d center,double radius){
        supportAllies(c,SkillTargets.sphere(c.world,center,radius,c.program.targets(),e->allied(c,e)));
    }
    static void supportAllies(SpellCast c,List<LivingEntity> allies){
        for(var ally:allies){
            double heal=c.parameter("ally_heal",0)+c.parameter("ally_heal_fraction",0)*ally.getMaxHealth();
            if(heal>0){
                float hp=ally.getHealth();ally.heal((float)heal);
                if(c.spec.school()==MagicSchool.PLANT&&ally.getHealth()>hp)
                    TerrainSpells.healingLeaf(c,ally.getPos(),ally.getBoundingBox().getCenter().add(0,.8,0));
                if(c.spec.school()==MagicSchool.LIGHT&&ally.getHealth()>hp)
                    AdvancedSpellPresentation.echo(c,ally.getPos(),Vec3d.ZERO,new Vec3d(ally.getWidth(),0,0),10);
            }
            if(c.program.has("cleanse_burn"))cleanseTidalWave(ally);
            if(c.program.has("cleanse_one")){
                var effect=ally.getStatusEffects().stream().filter(s->!s.getEffectType().value().isBeneficial())
                    .sorted(Comparator.comparing(s->s.getEffectType().getIdAsString())).findFirst();
                if(effect.isPresent()){
                    var type=effect.get().getEffectType();
                    if(ally.removeStatusEffect(type)&&c.spec.school()==MagicSchool.LIGHT)
                        AdvancedSpellPresentation.echo(c,ally.getPos(),Vec3d.ZERO,new Vec3d(ally.getWidth(),-1,0),9);
                    for(var key:StatusKey.values())if(ControlEffects.entry(key).equals(type))EntityCombatStatuses.ledger(ally).remove(key);
                }else SpellLinks.cleanseEpidemic(ally);
            }
            if(c.program.has("resistance")){
                CombatConditions.apply(ally,c.id,CombatConditions.Kind.RESISTANCE,c.program.value("resistance"),c.program.ticks("resistance_ticks"));
                if(c.spec.school()==MagicSchool.LIGHT)AdvancedSpellPresentation.echo(c,ally.getPos(),Vec3d.ZERO,new Vec3d(ally.getWidth(),-3,0),11);
            }
        }
    }
    private static void applyPassive(SpellCast c,List<PassiveRules.Effect> effects,List<LivingEntity> victims){
        for(var effect:effects){
            if(effect instanceof PassiveRules.Heal heal){
                float before=c.owner.getHealth();c.owner.heal((float)heal.hp());float after=c.owner.getHealth();
                if(after>before&&c.spec.school()==MagicSchool.BLOOD){
                    long now=c.world.getServer().getOverworld().getTime();
                    ArcanaServer.update(c.owner,s->s.withMagic(s.magic().with(MagicSchool.BLOOD,
                        PassiveRules.confirmBloodHeal(s.magic().passive(MagicSchool.BLOOD),now,before,after))));
                    c.world.spawnParticles(net.minecraft.particle.ParticleTypes.CRIMSON_SPORE,c.owner.getX(),c.owner.getBodyY(.70),c.owner.getZ(),6,.19,.20,.19,.03);
                }
            }else if(effect instanceof PassiveRules.Shield shield)
                CombatConditions.apply(c.owner,SpellPassives.innateKey(c.owner,c.spec.school()),CombatConditions.Kind.SHIELD,shield.hp(),shield.ticks());
            else if(effect instanceof PassiveRules.DamageArc arc){
                var main=victims.stream().filter(v->v.getUuid().equals(arc.primary())).findFirst();
                if(main.isPresent()){
                    var at=main.get().getBoundingBox().getCenter();
                    for(var target:SkillTargets.sphere(c.world,at,arc.radius(),arc.maxTargets(),e->valid(c,e)&&SpellProgress.hostile(e)
                            &&e!=main.get()&&SpellShapes.unobstructed(c,at,e))){
                        raw(c,target,c.spec.school(),arc.damage());
                        if(c.spec.school()==MagicSchool.LIGHTNING)c.world.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                            target.getX(),target.getBodyY(.62),target.getZ(),5,.20,.19,.20,.021);
                    }
                }
            }
            else for(var target:victims){
                if(effect instanceof PassiveRules.Burn burn&&burn.target().equals(target.getUuid()))EntityCombatStatuses.applySpell(target,StatusKey.BURN,burn.ticks(),burn.dps(),c.owner.getUuid(),c.spec.id(),c.id,false);
                if(effect instanceof PassiveRules.Poison poison&&poison.target().equals(target.getUuid()))SpellAilments.poison(c,target,poison.dps(),poison.ticks());
                if(effect instanceof PassiveRules.Slow slow&&slow.target().equals(target.getUuid()))CombatConditions.apply(target,c.id,CombatConditions.Kind.SLOW,slow.fraction(),slow.ticks());
                if(effect instanceof PassiveRules.Push push&&push.target().equals(target.getUuid()))SpellTasks.force(c,target,target.getPos().subtract(c.owner.getPos()).normalize().multiply(push.meters()));
            }
        }
    }
}
