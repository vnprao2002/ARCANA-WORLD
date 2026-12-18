package com.arcanaworld.entities;

import com.arcanaworld.combat.AttackIntent;
import com.arcanaworld.combat.ControlEffects;
import com.arcanaworld.combat.ServerAttackIntents;
import com.arcanaworld.combat.OwnedMagicDamage;
import com.arcanaworld.combat.ElementalResistance;
import com.arcanaworld.presentation.ArcanaSounds;
import java.util.Comparator;
import java.util.UUID;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.SpiderNavigation;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.world.World;

/** New domain AI with canonical stats. Natural and owned training creatures keep separate policies. */
public final class CausticSpiderEntity extends HostileEntity implements ElementalResistance {
    private static final TrackedData<Integer> PHASE=DataTracker.registerData(CausticSpiderEntity.class,TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> CLIMBING=DataTracker.registerData(CausticSpiderEntity.class,TrackedDataHandlerRegistry.BOOLEAN);
    private final SpiderDefinition definition=SpiderDefinition.CURRENT;
    private BlockPos home;
    private long phaseAt,nextMelee,nextPounce,nextAcid,lastSeen,lastProgress,lastAlarm;
    private double previousDistance=Double.POSITIVE_INFINITY;
    private boolean acidWindup,pouncing,pounceHit;
    private Vec3d landing;
    private long landAt;
    private UUID attackToken,trainingOwner,encounter;
    private boolean deathSettled;
    public CausticSpiderEntity(EntityType<? extends CausticSpiderEntity> type,World world){super(type,world);experiencePoints=0;lastAlarm=world.getTime()-300;}
    public static DefaultAttributeContainer.Builder attributes() {
        var d=SpiderDefinition.CURRENT;
        return createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH,d.max_hp())
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,d.attack_damage()).add(EntityAttributes.GENERIC_ARMOR,d.armor())
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED,d.move_speed()).add(EntityAttributes.GENERIC_FOLLOW_RANGE,d.follow_range())
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE,d.knockback_resistance());
    }
    @Override protected void initGoals(){}
    @Override protected EntityNavigation createNavigation(World world){return new SpiderNavigation(this,world);}
    @Override protected void initDataTracker(DataTracker.Builder builder){super.initDataTracker(builder);builder.add(PHASE,CombatPhase.IDLE.ordinal());builder.add(CLIMBING,false);}
    @Override public boolean isClimbing(){return dataTracker.get(CLIMBING);}
    public CombatPhase phase(){return CombatPhase.values()[dataTracker.get(PHASE)];}
    private void phase(CombatPhase phase,long now){dataTracker.set(PHASE,phase.ordinal());phaseAt=now;}
    public UUID trainingOwner(){return trainingOwner;}
    public UUID encounterId(){return encounter;}
    public void bindTraining(UUID owner,UUID id){trainingOwner=owner;encounter=id;setPersistent();}
    public boolean mayAttack(LivingEntity entity) {
        if(!entity.isAlive() || entity.isRemoved() || entity.isSpectator() || entity.isInvulnerable())return false;
        if(trainingOwner!=null)return trainingOwner.equals(entity.getUuid());
        return (entity instanceof PlayerEntity player && !player.isCreative()) || (entity instanceof TameableEntity pet && pet.isTamed());
    }
    private void sense(ServerWorld world,long now,boolean nearest) {
        if(pouncing || phase()==CombatPhase.SPECIAL_ABILITY)return;
        var targets=world.getEntitiesByClass(LivingEntity.class,getBoundingBox().expand(definition.target_scan_range()),entity->mayAttack(entity)&&canSee(entity));
        var priority=nearest?Comparator.comparingDouble((LivingEntity entity)->squaredDistanceTo(entity)):
            Comparator.comparingDouble((LivingEntity entity)->entity.getHealth()/entity.getMaxHealth()).thenComparingDouble(this::squaredDistanceTo);
        var selected=targets.stream().min(priority).orElse(null);
        if(selected!=null) {
            boolean acquired=getTarget()==null;setTarget(selected);lastSeen=now;
            if(acquired){phase(CombatPhase.ALERT,now);if(now-lastAlarm>=300){lastAlarm=now;getWorld().playSound(null,getX(),getY(),getZ(),ArcanaSounds.SPIDER_ATTACK,SoundCategory.HOSTILE,.7f,1);}}
            if(acquired&&trainingOwner==null)for(var ally:world.getEntitiesByClass(CausticSpiderEntity.class,getBoundingBox().expand(12),
                    other->other!=this&&other.trainingOwner==null&&other.isAlive()&&other.getTarget()==null)){
                if(ally.mayAttack(selected)){ally.setTarget(selected);ally.lastSeen=now;ally.phase(CombatPhase.ALERT,now);}
            }
        }
    }
    @Override protected void mobTick() {
        super.mobTick();if(!(getWorld() instanceof ServerWorld world) || !isAlive())return;
        long now=world.getTime();if(home==null){home=getBlockPos().toImmutable();phaseAt=now;lastProgress=now;}
        if(trainingOwner!=null&&!com.arcanaworld.training.TrainingCoordinator.currentAttempt(this)){cancelAbility(now);discard();return;}
        dataTracker.set(CLIMBING,horizontalCollision);
        if(hasStatusEffect(ControlEffects.FREEZE)){cancelAbility(now);getNavigation().stop();setVelocity(0,getVelocity().y,0);return;}
        if(now%10==0)sense(world,now,false);
        var target=getTarget();
        if(target!=null && (!mayAttack(target) || target.getWorld()!=world)){cancelAbility(now);setTarget(null);target=null;}
        if(target==null) {
            cancelAbility(now);
            if(phase()==CombatPhase.IDLE && now-phaseAt>=120)phase(CombatPhase.PATROL,now);
            if(phase()!=CombatPhase.IDLE && phase()!=CombatPhase.PATROL)phase(CombatPhase.IDLE,now);
            if(phase()==CombatPhase.PATROL) {
                if(squaredDistanceTo(Vec3d.ofCenter(home))>16*16){getNavigation().startMovingTo(home.getX(),home.getY(),home.getZ(),1);phase(CombatPhase.IDLE,now);}
                else if(getNavigation().isIdle() && now%60==0) {
                    double angle=random.nextDouble()*Math.PI*2,radius=random.nextDouble()*12;
                    getNavigation().startMovingTo(home.getX()+Math.cos(angle)*radius,home.getY(),home.getZ()+Math.sin(angle)*radius,1);
                }
                if(now-phaseAt>60 && horizontalCollision)getNavigation().stop();
            }
            return;
        }
        getLookControl().lookAt(target,30,30);
        if(canSee(target)&&squaredDistanceTo(target)<=definition.follow_range()*definition.follow_range())lastSeen=now;
        if(now-lastSeen>=200) {cancelAbility(now);setTarget(null);phase(CombatPhase.PATROL,now);return;}
        if(phase()==CombatPhase.ALERT){getNavigation().stop();if(now-phaseAt>=8)phase(CombatPhase.CHASE,now);return;}
        if(pouncing) {
            if(now>=landAt || (isOnGround() && now>phaseAt+1)) {cancelAbility(now);return;}
            long remaining=Math.max(1,landAt-now);
            var delta=landing.subtract(getPos());setVelocity(delta.x/remaining,getVelocity().y,delta.z/remaining);
            if(!pounceHit && isInAttackRange(target)){pounceHit=tryAttack(target);if(pounceHit)cancelAbility(now);}
            return;
        }
        if(phase()==CombatPhase.SPECIAL_ABILITY) {
            getNavigation().stop();
            if(now-phaseAt>=definition.telegraph_ticks()) {
                if(!canSee(target)){phase(CombatPhase.CHASE,now);return;}
                if(acidWindup) {
                    if(squaredDistanceTo(target)<=definition.acid_range()*definition.acid_range())world.spawnEntity(new CausticAcidProjectile(this,target.getBoundingBox().getCenter()));
                    nextAcid=now+definition.acid_cooldown_ticks();phase(CombatPhase.CHASE,now);
                } else beginPounce(target,now);
            }
            return;
        }
        double distance=squaredDistanceTo(target);
        if(distance<previousDistance-.01){previousDistance=distance;lastProgress=now;}
        if(now-lastProgress>=80){sense(world,now,true);lastProgress=now;nextAcid=Math.min(nextAcid,now);}
        if(canSee(target) && !isInAttackRange(target)) {
            if(now>=nextPounce && distance<=definition.pounce_range()*definition.pounce_range() && isOnGround()){windup(false,now);return;}
            if(now>=nextAcid && distance<=definition.acid_range()*definition.acid_range()){windup(true,now);return;}
        }
        if(canSee(target) && isInAttackRange(target)) {
            phase(CombatPhase.MELEE_OR_RANGED_ATTACK,now);getNavigation().stop();
            if(now>=nextMelee){tryAttack(target);nextMelee=now+definition.melee_interval_ticks();}
        } else {if(phase()!=CombatPhase.CHASE)phase(CombatPhase.CHASE,now);getNavigation().startMovingTo(target,1);}
    }
    private void windup(boolean acid,long now) {
        acidWindup=acid;phase(CombatPhase.SPECIAL_ABILITY,now);getNavigation().stop();
        getWorld().playSound(null,getX(),getY(),getZ(),ArcanaSounds.SPIDER_ATTACK,SoundCategory.HOSTILE,.8f,acid?1.2f:.8f);
    }
    private void beginPounce(LivingEntity target,long now) {
        nextPounce=now+definition.pounce_cooldown_ticks();
        if(squaredDistanceTo(target)>definition.pounce_range()*definition.pounce_range()){phase(CombatPhase.CHASE,now);return;}
        double vertical=getJumpVelocity(),gravity=Math.max(.001,getGravity());
        double height=target.getY()-getY(),discriminant=vertical*vertical-2*gravity*height;
        if(discriminant<0){phase(CombatPhase.CHASE,now);return;}
        long flight=Math.max(1,(long)Math.ceil((vertical+Math.sqrt(discriminant))/gravity));
        landing=target.getPos();landAt=now+flight;pouncing=true;pounceHit=false;phaseAt=now;
        var delta=landing.subtract(getPos());setVelocity(delta.x/flight,vertical,delta.z/flight);velocityModified=true;
        attackToken=ServerAttackIntents.begin(this,target,AttackIntent.Kind.POUNCE,landAt);
    }
    private void cancelAbility(long now) {
        if(attackToken!=null && getWorld() instanceof ServerWorld){ServerAttackIntents.end(this,attackToken);attackToken=null;}
        if(pouncing || phase()==CombatPhase.SPECIAL_ABILITY){pouncing=false;phase(CombatPhase.CHASE,now);}
    }
    @Override public void takeKnockback(double strength,double x,double z){if(!getWorld().isClient)cancelAbility(getWorld().getTime());super.takeKnockback(strength,x,z);}
    @Override public boolean damage(DamageSource source,float amount) {
        if(trainingOwner!=null) {
            var attacker=source.getAttacker();UUID owner=source instanceof OwnedMagicDamage magic?magic.playerOwner():attacker==null?null:attacker.getUuid();
            if(!trainingOwner.equals(owner))return false;
        }
        return super.damage(source,amount);
    }
    @Override public double incomingMultiplier(String school){return school.equals("fire")?definition.fire_multiplier():school.equals("poison")?definition.poison_multiplier():1;}
    @Override public void onDeath(DamageSource source){if(!getWorld().isClient){cancelAbility(getWorld().getTime());phase(CombatPhase.DEATH,getWorld().getTime());com.arcanaworld.training.TrainingCoordinator.victory(this);}super.onDeath(source);}
    @Override protected void updatePostDeath(){
        deathTime++;
        if(deathTime>=40 && !getWorld().isClient && !isRemoved()){
            if(!com.arcanaworld.training.TrainingCoordinator.victory(this))return;
            getWorld().sendEntityStatus(this,(byte)60);remove(RemovalReason.KILLED);
        }
    }
    @Override protected void dropLoot(DamageSource source,boolean causedByPlayer){
        if(deathSettled)return;deathSettled=true;
        if(trainingOwner==null){
            super.dropLoot(source,causedByPlayer);
            UUID owner=source instanceof OwnedMagicDamage magic?magic.playerOwner():source.getAttacker() instanceof net.minecraft.server.network.ServerPlayerEntity player?player.getUuid():
                source.getAttacker() instanceof TameableEntity pet?pet.getOwnerUuid():null;
            if(owner!=null && getWorld() instanceof ServerWorld world)com.arcanaworld.player.ArcanaServer.awardNature(world.getServer(),owner,getUuid());
        }
    }
    @Override public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);if(home!=null)nbt.putLong("home",home.asLong());nbt.putLong("next_pounce",nextPounce);nbt.putLong("next_acid",nextAcid);nbt.putBoolean("death_settled",deathSettled);
        if(trainingOwner!=null){nbt.putUuid("training_owner",trainingOwner);nbt.putUuid("encounter",encounter);}
    }
    @Override public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);if(nbt.contains("home"))home=BlockPos.fromLong(nbt.getLong("home"));nextPounce=nbt.getLong("next_pounce");nextAcid=nbt.getLong("next_acid");deathSettled=nbt.getBoolean("death_settled");
        if(nbt.containsUuid("training_owner")){trainingOwner=nbt.getUuid("training_owner");encounter=nbt.getUuid("encounter");}
    }
}
