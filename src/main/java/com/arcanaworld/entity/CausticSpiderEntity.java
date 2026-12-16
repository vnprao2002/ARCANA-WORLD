package com.arcanaworld.entity;

import com.arcanaworld.combat.ChargeState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.pathing.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.*;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import java.util.*;

/** Official mutant: own brain/charge state; no legacy variant engine or Vanilla spider model. */
public final class CausticSpiderEntity extends HostileEntity implements ChargeState,com.arcanaworld.combat.ElementalDamageTarget {
    public enum Phase { IDLE, PATROL, ALERT, CHASE, MELEE, ACID_WINDUP, LEAP_WINDUP, LEAP }
    private static final TrackedData<Integer> PHASE=DataTracker.registerData(CausticSpiderEntity.class,TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Long> PHASE_START=DataTracker.registerData(CausticSpiderEntity.class,TrackedDataHandlerRegistry.LONG);
    private static final TrackedData<Boolean> CLIMBING=DataTracker.registerData(CausticSpiderEntity.class,TrackedDataHandlerRegistry.BOOLEAN);
    private UUID trainingOwner,encounter;
    private int meleePresentationStarted=-1000;
    private BlockPos anchor;
    private int phaseTicks,attackCooldown,specialCooldown,lostTicks,alertCooldown,stuckTicks;
    private double lastDistance=Double.MAX_VALUE;
    // File08ยง3.2 starting-value ranges: melee20..30, telegraph12..20, special160..320.
    // Concrete pacing is configuration data, not a new locked balance decision.
    private static final com.arcanaworld.data.CreatureBehaviorParameters PACING=com.arcanaworld.data.CreatureBehaviorParameters.current();
    public CausticSpiderEntity(EntityType<? extends HostileEntity> type,World world){super(type,world);experiencePoints=0;}
    public static DefaultAttributeContainer.Builder attributes(){return createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH,56).add(EntityAttributes.GENERIC_ARMOR,2)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,6.5).add(EntityAttributes.GENERIC_MOVEMENT_SPEED,.34)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE,24).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,0);}
    @Override protected void initDataTracker(DataTracker.Builder builder){super.initDataTracker(builder);builder.add(PHASE,0);builder.add(PHASE_START,0L);builder.add(CLIMBING,false);}
    @Override protected void initGoals(){goalSelector.add(0,new SwimGoal(this));}
    @Override protected EntityNavigation createNavigation(World world){return new SpiderNavigation(this,world);}
    @Override public boolean isClimbing(){return dataTracker.get(CLIMBING)||super.isClimbing();}
    public Phase phase(){return Phase.values()[dataTracker.get(PHASE)];}
    public float animationSeconds(){return Math.max(0,(getWorld().getTime()-dataTracker.get(PHASE_START))/20f);}
    public float meleeAnimationSeconds(){return Math.max(0,(age-meleePresentationStarted)/20f);}
    @Override public boolean tryAttack(Entity target){
        boolean hit=super.tryAttack(target);
        if(hit&&!getWorld().isClient)getWorld().sendEntityStatus(this,(byte)4);
        return hit;
    }
    @Override public void handleStatus(byte status){if(status==4){meleePresentationStarted=age;return;}super.handleStatus(status);}
    private void phase(Phase value){if(phase()!=value){dataTracker.set(PHASE,value.ordinal());dataTracker.set(PHASE_START,getWorld().getTime());phaseTicks=0;}}
    public UUID trainingOwner(){return trainingOwner;}
    public UUID encounter(){return encounter;}
    public boolean training(){return trainingOwner!=null;}
    public void training(UUID owner,UUID encounter){
        if(owner==null||encounter==null||training())throw new IllegalStateException("Encounter identity already assigned");
        trainingOwner=owner;this.encounter=encounter;setPersistent();anchor=getBlockPos();
    }
    @Override public boolean chargingOrLeaping(){return phase()==Phase.LEAP;}
    @Override public void tick(){super.tick();if(!getWorld().isClient)dataTracker.set(CLIMBING,horizontalCollision);}
    /** File08 ง3.2: keep the death presentation for40ticks; Vanilla's default is20. */
    @Override protected void updatePostDeath(){
        deathTime++;
        if(deathTime>=40&&!getWorld().isClient()&&!isRemoved()){
            getWorld().sendEntityStatus(this,net.minecraft.entity.EntityStatuses.ADD_DEATH_PARTICLES);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override protected void mobTick(){
        super.mobTick();if(!(getWorld() instanceof ServerWorld world)||!isAlive())return;
        if(anchor==null)anchor=getBlockPos();phaseTicks++;attackCooldown=Math.max(0,attackCooldown-1);specialCooldown=Math.max(0,specialCooldown-1);alertCooldown=Math.max(0,alertCooldown-1);
        if(hasStatusEffect(com.arcanaworld.registry.ArcanaStatusEffects.FREEZE)){getNavigation().stop();return;}
        var target=getTarget();
        if(age%10==0&&(target==null||!valid(target))){
            var found=world.getPlayers(p->valid(p)&&squaredDistanceTo(p)<=16*16&&canSee(p)).stream()
                    .min(Comparator.comparingDouble((ServerPlayerEntity p)->p.getHealth()/p.getMaxHealth()).thenComparingDouble(this::squaredDistanceTo)).orElse(null);
            setTarget(found);target=found;lastDistance=Double.MAX_VALUE;stuckTicks=0;
            if(found!=null){phase(Phase.ALERT);if(alertCooldown==0){
                world.getEntitiesByClass(CausticSpiderEntity.class,getBoundingBox().expand(12),ally->ally!=this&&!ally.training()&&!training()).forEach(ally->{if(ally.getTarget()==null){ally.setTarget(found);ally.phase(Phase.ALERT);}});alertCooldown=300;}}
        }
        if(target==null||!valid(target)){
            setTarget(null);
            if(phase()!=Phase.PATROL&&phase()!=Phase.IDLE){phase(Phase.IDLE);getNavigation().stop();}
            if(phase()==Phase.IDLE&&phaseTicks>=120)phase(Phase.PATROL);
            if(phase()==Phase.PATROL){
                if(squaredDistanceTo(Vec3d.ofCenter(anchor))>16*16){getNavigation().startMovingTo(anchor.getX()+.5,anchor.getY(),anchor.getZ()+.5,1);}
                else if(getNavigation().isIdle()&&phaseTicks%60==0){double angle=random.nextDouble()*Math.PI*2;double distance=random.nextDouble()*12;getNavigation().startMovingTo(anchor.getX()+Math.cos(angle)*distance,anchor.getY(),anchor.getZ()+Math.sin(angle)*distance,.6);}
                if(phaseTicks>=120){getNavigation().stop();phase(Phase.IDLE);}
            }return;
        }
        if(canSee(target))lostTicks=0;else if(++lostTicks>200){setTarget(null);phase(Phase.PATROL);return;}
        getLookControl().lookAt(target,30,30);
        if(phase()==Phase.ALERT){getNavigation().stop();if(phaseTicks>=8)phase(Phase.CHASE);return;}
        if(phase()==Phase.ACID_WINDUP||phase()==Phase.LEAP_WINDUP){
            getNavigation().stop();if(phaseTicks<PACING.telegraphTicks())return;
            boolean leap=phase()==Phase.LEAP_WINDUP;specialCooldown=PACING.specialCooldown();
            if(leap){var delta=target.getPos().subtract(getPos()).multiply(1,0,1).normalize();setVelocity(delta.x*.6,.42,delta.z*.6);phase(Phase.LEAP);}
            else {var bubble=new CausticAcidProjectile(com.arcanaworld.registry.CreatureContentRegistry.ACID_BUBBLE,world);bubble.setOwner(this);bubble.setPosition(getX(),getBodyY(.6),getZ());
                var direction=target.getEyePos().subtract(bubble.getPos()).normalize();bubble.setVelocity(direction.multiply(.5));world.spawnEntity(bubble);phase(Phase.CHASE);}
            return;
        }
        if(phase()==Phase.LEAP){if(phaseTicks>1&&(isOnGround()||horizontalCollision))phase(Phase.CHASE);else return;}
        double distance=squaredDistanceTo(target);
        if(distance<lastDistance-.02){stuckTicks=0;lastDistance=distance;}else stuckTicks++;
        if(specialCooldown==0&&canSee(target)&&distance<=100){phase(distance>4&&distance<=36&&isOnGround()?Phase.LEAP_WINDUP:Phase.ACID_WINDUP);getNavigation().stop();return;}
        if(isInAttackRange(target)&&canSee(target)){
            phase(Phase.MELEE);getNavigation().stop();if(attackCooldown==0){tryAttack(target);attackCooldown=PACING.meleeCooldown();}
        }else{phase(Phase.CHASE);getNavigation().startMovingTo(target,1);if(stuckTicks>=80){specialCooldown=0;stuckTicks=0;}}
    }
    private boolean valid(LivingEntity entity){return entity instanceof ServerPlayerEntity p&&p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&(!training()||p.getUuid().equals(trainingOwner));}
    @Override public boolean damage(DamageSource source,float amount){
        if(training()&&source.getAttacker() instanceof net.minecraft.entity.player.PlayerEntity player&&!player.getUuid().equals(trainingOwner))return false;
        if(source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE))amount*=1.4f;
        return super.damage(source,amount);
    }
    public float elementalDamage(String school,float amount){return amount*(school.equals("arcanaworld:fire")?1.4f:school.equals("arcanaworld:poison")?.2f:1);}
    @Override protected void dropLoot(DamageSource source,boolean causedByPlayer){if(!training())super.dropLoot(source,causedByPlayer);}
    @Override public void writeCustomDataToNbt(NbtCompound tag){
        super.writeCustomDataToNbt(tag);if(anchor!=null)tag.putLong("HomeAnchorPos",anchor.asLong());
        tag.putInt("BrainPhase",phase().ordinal());tag.putInt("BrainPhaseTicks",phaseTicks);tag.putInt("AttackCooldown",attackCooldown);tag.putInt("SpecialCooldown",specialCooldown);
        if(training()){tag.putUuid("TrainingOwner",trainingOwner);tag.putUuid("TrainingEncounter",encounter);}
    }
    @Override public void readCustomDataFromNbt(NbtCompound tag){
        super.readCustomDataFromNbt(tag);if(tag.contains("HomeAnchorPos"))anchor=BlockPos.fromLong(tag.getLong("HomeAnchorPos"));
        int value=tag.getInt("BrainPhase");if(value<0||value>=Phase.values().length)throw new IllegalArgumentException("Invalid spider brain phase");
        dataTracker.set(PHASE,value);phaseTicks=Math.max(0,tag.getInt("BrainPhaseTicks"));dataTracker.set(PHASE_START,getWorld().getTime()-phaseTicks);
        attackCooldown=Math.max(0,tag.getInt("AttackCooldown"));specialCooldown=Math.max(0,tag.getInt("SpecialCooldown"));
        if(tag.containsUuid("TrainingOwner")!=tag.containsUuid("TrainingEncounter"))throw new IllegalArgumentException("Incomplete training ownership");
        if(tag.containsUuid("TrainingOwner")){trainingOwner=tag.getUuid("TrainingOwner");encounter=tag.getUuid("TrainingEncounter");}
    }
}
