package com.arcanaworld.entity;

import com.arcanaworld.registry.ArcanaStatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Canonical Elite Mutant & Structure Mobs per 08_ENTITIES_MOBS_AND_BEAST_TAMING.md (Section 3).
 *
 * Variants:
 * - EMBER_ZOMBIE: 70 HP, 7 Dmg, 6 Armor, 0.26 Speed, Burn 3s, Overheat <25% HP (+40% speed + 3m thermal burst)
 * - STORM_SKELETON: 60 HP, 8 Dmg, 4 Armor, 0.28 Speed, Electrocuted hit + EMP knockback pulse (<2.5m, 8s CD)
 * - CAUSTIC_SPIDER: 56 HP, 6.5 Dmg, 2 Armor, 0.34 Speed, Acid Corrosion + Slowness on hit
 * - TERRAN_HUSK: 90 HP, 9 Dmg, 12 Armor, 0.22 Speed, 0.65 KB Resist, 15% melee thorns + ground slam slow
 */
public class ArcanaEliteMobEntity extends HostileEntity {

    public enum Variant {
        EMBER_ZOMBIE,
        STORM_SKELETON,
        CAUSTIC_SPIDER,
        TERRAN_HUSK
    }

    private final Variant variant;
    private int specialCooldownTicks = 0;
    private boolean overheatTriggered = false;
    private int overheatFuseTicks = 0;

    public ArcanaEliteMobEntity(EntityType<? extends HostileEntity> entityType, World world, Variant variant) {
        super(entityType, world);
        this.variant = variant;
        this.experiencePoints = 15;
    }

    public Variant getVariant() {
        return variant;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public static DefaultAttributeContainer.Builder createEmberZombieAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 70.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.26)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.25);
    }

    public static DefaultAttributeContainer.Builder createStormSkeletonAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 60.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.GENERIC_ARMOR, 4.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.15);
    }

    public static DefaultAttributeContainer.Builder createCausticSpiderAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 56.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.5)
                .add(EntityAttributes.GENERIC_ARMOR, 2.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.0);
    }

    public static DefaultAttributeContainer.Builder createTerranHuskAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 90.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
                .add(EntityAttributes.GENERIC_ARMOR, 12.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living) {
            switch (variant) {
                case EMBER_ZOMBIE -> {
                    living.setOnFireFor(3);
                    living.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BURN, 60, 0));
                }
                case STORM_SKELETON -> {
                    living.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ELECTROCUTED, 16, 0));
                }
                case CAUSTIC_SPIDER -> {
                    living.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ACID_CORROSION, 70, 0));
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 1));
                }
                case TERRAN_HUSK -> {
                    living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 1));
                }
            }
        }
        return hit;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        // Elemental resistance per Section 2.2
        if (variant == Variant.EMBER_ZOMBIE && source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_FIRE)) {
            amount *= 0.20f; // 80% Fire Resistance
        }
        // Terran Husk 15% melee thorns reflection
        if (variant == Variant.TERRAN_HUSK && amount > 0 && source.getAttacker() instanceof LivingEntity attacker && attacker != this) {
            if (!source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_PROJECTILE)) {
                attacker.damage(this.getDamageSources().thorns(this), amount * 0.15f);
            } else {
                amount *= 0.50f; // 50% Projectile Resistance
            }
        }
        return super.damage(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient || !this.isAlive()) {
            return;
        }
        ServerWorld world = (ServerWorld) this.getWorld();
        if (specialCooldownTicks > 0) {
            specialCooldownTicks--;
        }

        // Variant-specific tactical abilities
        switch (variant) {
            case EMBER_ZOMBIE -> tickEmberOverheat(world);
            case STORM_SKELETON -> tickStormEmp(world);
            case CAUSTIC_SPIDER -> {
                if (this.age % 12 == 0) {
                    world.spawnParticles(ParticleTypes.ITEM_SLIME, getX(), getY() + 0.6, getZ(), 2, 0.25, 0.2, 0.25, 0.01);
                }
            }
            case TERRAN_HUSK -> tickTerranSlam(world);
        }
    }

    private void tickEmberOverheat(ServerWorld world) {
        if (!overheatTriggered && this.getHealth() < this.getMaxHealth() * 0.25f) {
            overheatTriggered = true;
            overheatFuseTicks = 60; // 3.0s fuse with visual telegraph
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 1)); // +40% speed
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_AMBIENT, getSoundCategory(), 1.2f, 1.4f);
        }
        if (overheatFuseTicks > 0) {
            overheatFuseTicks--;
            world.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 1.0, getZ(), 5, 0.4, 0.5, 0.4, 0.04);
            if (overheatFuseTicks == 0) {
                // Thermal burst 3.0m radius
                world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 0.8, getZ(), 1, 0, 0, 0, 0);
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), getSoundCategory(), 1.0f, 1.1f);
                Box box = this.getBoundingBox().expand(3.0);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                    e.damage(this.getDamageSources().mobAttack(this), 10.0f);
                    e.setOnFireFor(4);
                }
                this.discard();
            }
        }
    }

    private void tickStormEmp(ServerWorld world) {
        if (this.age % 10 == 0) {
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2, getZ(), 3, 0.3, 0.4, 0.3, 0.02);
        }
        LivingEntity target = this.getTarget();
        if (target != null && specialCooldownTicks <= 0 && this.squaredDistanceTo(target) < 6.25) { // < 2.5m
            specialCooldownTicks = 160; // 8.0s CD
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, getSoundCategory(), 0.7f, 1.6f);
            world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.0, getZ(), 24, 1.2, 0.5, 1.2, 0.12);
            List<LivingEntity> nearby = world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(3.5), e -> e != this && e.isAlive());
            for (LivingEntity e : nearby) {
                Vec3d push = e.getPos().subtract(this.getPos()).normalize().multiply(1.1);
                e.addVelocity(push.x, 0.35, push.z);
                e.velocityModified = true;
                e.damage(this.getDamageSources().mobAttack(this), 6.0f);
                e.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ELECTROCUTED, 20, 0));
            }
        }
    }

    private void tickTerranSlam(ServerWorld world) {
        LivingEntity target = this.getTarget();
        if (target != null && specialCooldownTicks <= 0 && this.squaredDistanceTo(target) < 16.0) { // < 4.0m
            specialCooldownTicks = 140; // 7.0s CD
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, getSoundCategory(), 0.8f, 0.7f);
            world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 0.1, getZ(), 18, 2.0, 0.1, 2.0, 0.05);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(4.0), e -> e != this && e.isAlive())) {
                e.damage(this.getDamageSources().mobAttack(this), 7.5f);
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2));
            }
        }
    }
}
