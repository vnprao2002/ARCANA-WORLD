package com.arcanaworld.entity;

import com.arcanaworld.registry.ArcanaStatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Canonical Mini-Boss & 3-Phase World Bosses per 08_ENTITIES_MOBS_AND_BEAST_TAMING.md (Section 4).
 *
 * Implements:
 * - arcanaworld:void_stalker (Mini-Boss T3: 440 HP, 12 Armor, 14 Dmg, Void Blink & Micro-Singularity)
 * - arcanaworld:flame_serpent_sovereign (World Boss T4: 1100 HP, 15 Armor, 24 Dmg, 3 Phases at 70%/30%)
 * - arcanaworld:entropy_sovereign (World Boss T5: 1600 HP, 18 Armor, 26 Dmg, 3 Phases at 65%/30%)
 */
public class ArcanaBossEntity extends HostileEntity {

    public enum BossType {
        VOID_STALKER("entity.arcanaworld.void_stalker", BossBar.Color.PURPLE, 0.0f, 0.0f),
        FLAME_SERPENT_SOVEREIGN("entity.arcanaworld.flame_serpent_sovereign", BossBar.Color.RED, 0.70f, 0.30f),
        ENTROPY_SOVEREIGN("entity.arcanaworld.entropy_sovereign", BossBar.Color.PINK, 0.65f, 0.30f);

        public final String translationKey;
        public final BossBar.Color barColor;
        public final float phase2Threshold;
        public final float phase3Threshold;

        BossType(String translationKey, BossBar.Color barColor, float phase2Threshold, float phase3Threshold) {
            this.translationKey = translationKey;
            this.barColor = barColor;
            this.phase2Threshold = phase2Threshold;
            this.phase3Threshold = phase3Threshold;
        }
    }

    private final BossType bossType;
    private final ServerBossBar bossBar;
    private int currentPhase = 1;
    private int phaseTransitionInvulnTicks = 0;
    private int specialCooldownTicks = 60;
    private int telegraphTicks = 0;
    private int pendingAbilityId = 0;
    private Vec3d telegraphTargetPos = Vec3d.ZERO;

    public ArcanaBossEntity(EntityType<? extends HostileEntity> entityType, World world, BossType bossType) {
        super(entityType, world);
        this.bossType = bossType;
        this.bossBar = new ServerBossBar(Text.translatable(bossType.translationKey), bossType.barColor, BossBar.Style.NOTCHED_10);
        this.experiencePoints = bossType == BossType.VOID_STALKER ? 120 : 400;
        this.setPersistent();
    }

    public BossType getBossType() {
        return bossType;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.7));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 32.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public static DefaultAttributeContainer.Builder createVoidStalkerAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 440.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
                .add(EntityAttributes.GENERIC_ARMOR, 12.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.33)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.75);
    }

    public static DefaultAttributeContainer.Builder createFlameSerpentAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1100.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 24.0)
                .add(EntityAttributes.GENERIC_ARMOR, 15.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    public static DefaultAttributeContainer.Builder createEntropySovereignAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 1600.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 26.0)
                .add(EntityAttributes.GENERIC_ARMOR, 18.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public boolean isFireImmune() {
        return bossType == BossType.FLAME_SERPENT_SOVEREIGN || super.isFireImmune();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (phaseTransitionInvulnTicks > 0 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false; // 1.5s phase transition shield per Section 3.2
        }
        if (bossType == BossType.VOID_STALKER && source.isIn(DamageTypeTags.IS_PROJECTILE)) {
            amount *= 0.50f; // 50% projectile resistance
        }
        return super.damage(source, amount);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living) {
            if (bossType == BossType.FLAME_SERPENT_SOVEREIGN) {
                living.setOnFireFor(4);
                living.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BURN, 80, 1));
            } else if (bossType == BossType.ENTROPY_SOVEREIGN) {
                living.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ENTROPY_MARK, 60, 0));
            }
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient || !this.isAlive()) {
            return;
        }
        ServerWorld world = (ServerWorld) this.getWorld();
        float hpRatio = this.getHealth() / this.getMaxHealth();
        this.bossBar.setPercent(Math.max(0.0f, Math.min(1.0f, hpRatio)));

        // Phase transitions (World Bosses only)
        if (bossType.phase2Threshold > 0 && currentPhase == 1 && hpRatio <= bossType.phase2Threshold) {
            triggerPhaseTransition(world, 2);
        } else if (bossType.phase3Threshold > 0 && currentPhase == 2 && hpRatio <= bossType.phase3Threshold) {
            triggerPhaseTransition(world, 3);
        }

        if (phaseTransitionInvulnTicks > 0) {
            phaseTransitionInvulnTicks--;
            world.spawnParticles(
                    currentPhase == 3 && bossType == BossType.FLAME_SERPENT_SOVEREIGN ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.PORTAL,
                    getX(), getY() + 1.5, getZ(), 12, 1.0, 1.0, 1.0, 0.1
            );
            return;
        }

        // Ambient boss aura
        if (this.age % 6 == 0) {
            var aura = switch (bossType) {
                case VOID_STALKER -> ParticleTypes.PORTAL;
                case FLAME_SERPENT_SOVEREIGN -> currentPhase == 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
                case ENTROPY_SOVEREIGN -> ParticleTypes.DRAGON_BREATH;
            };
            world.spawnParticles(aura, getX(), getY() + 1.3, getZ(), 4, 0.6, 0.7, 0.6, 0.03);
        }

        // Active telegraph execution
        if (telegraphTicks > 0) {
            tickTelegraph(world);
            return;
        }

        if (specialCooldownTicks > 0) {
            specialCooldownTicks--;
        }

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && specialCooldownTicks <= 0) {
            beginTelegraphedAbility(world, target);
        }
    }

    private void triggerPhaseTransition(ServerWorld world, int nextPhase) {
        this.currentPhase = nextPhase;
        this.phaseTransitionInvulnTicks = 30; // 1.5s invulnerability
        this.clearStatusEffects();
        this.telegraphTicks = 0;

        if (bossType == BossType.FLAME_SERPENT_SOVEREIGN && nextPhase == 3) {
            this.bossBar.setColor(BossBar.Color.BLUE); // Lam Hỏa Thiên Tai (#00D2FF)
        }
        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, getSoundCategory(), 1.8f, nextPhase == 3 ? 0.7f : 0.9f);
        for (ServerPlayerEntity p : this.bossBar.getPlayers()) {
            p.sendMessage(Text.literal("§c§l[BOSS] " + this.getName().getString() + " bước vào Giai Đoạn " + nextPhase + "!"), true);
        }
    }

    private void beginTelegraphedAbility(ServerWorld world, LivingEntity target) {
        this.telegraphTargetPos = target.getPos();
        switch (bossType) {
            case VOID_STALKER -> {
                this.pendingAbilityId = this.random.nextBoolean() ? 1 : 2;
                this.telegraphTicks = pendingAbilityId == 1 ? 12 : 20; // 0.6s Blink / 1.0s Singularity
                this.specialCooldownTicks = 160; // 8s CD
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDERMAN_STARE, getSoundCategory(), 1.2f, 0.8f);
            }
            case FLAME_SERPENT_SOVEREIGN -> {
                this.pendingAbilityId = currentPhase; // 1: Flame Wave, 2: Ground Eruption, 3: Blue Skyfall
                this.telegraphTicks = 20; // 1.0s telegraph
                this.specialCooldownTicks = currentPhase == 3 ? 120 : 160;
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, getSoundCategory(), 1.5f, 0.7f);
            }
            case ENTROPY_SOVEREIGN -> {
                this.pendingAbilityId = currentPhase; // 1: Entropy Pulse, 2: Singularity Pull, 3: Chaos Nova
                this.telegraphTicks = 20;
                this.specialCooldownTicks = currentPhase == 3 ? 130 : 170;
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, getSoundCategory(), 1.0f, 1.2f);
            }
        }
    }

    private void tickTelegraph(ServerWorld world) {
        telegraphTicks--;
        // Draw telegraph ring on ground around telegraphTargetPos
        var warnParticle = (bossType == BossType.FLAME_SERPENT_SOVEREIGN && currentPhase == 3)
                ? ParticleTypes.SOUL_FIRE_FLAME
                : (bossType == BossType.FLAME_SERPENT_SOVEREIGN ? ParticleTypes.FLAME : ParticleTypes.WITCH);

        double radius = bossType == BossType.VOID_STALKER && pendingAbilityId == 2 ? 6.0 : 4.5;
        for (int i = 0; i < 16; i++) {
            double angle = (Math.PI * 2.0 * i) / 16.0;
            double px = telegraphTargetPos.x + Math.cos(angle) * radius;
            double pz = telegraphTargetPos.z + Math.sin(angle) * radius;
            world.spawnParticles(warnParticle, px, telegraphTargetPos.y + 0.15, pz, 1, 0, 0.05, 0, 0.01);
        }

        if (telegraphTicks == 0) {
            executePendingAbility(world);
        }
    }

    private void executePendingAbility(ServerWorld world) {
        switch (bossType) {
            case VOID_STALKER -> {
                if (pendingAbilityId == 1) {
                    // Void Blink Strike behind target
                    LivingEntity target = this.getTarget();
                    if (target != null && target.isAlive()) {
                        Vec3d behind = target.getPos().subtract(target.getRotationVec(1.0f).normalize().multiply(1.8));
                        this.requestTeleport(behind.x, target.getY(), behind.z);
                        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, getSoundCategory(), 1.2f, 0.9f);
                        world.spawnParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 4, 0.5, 0.4, 0.5, 0.0);
                        target.damage(this.getDamageSources().mobAttack(this), 14.0f);
                    }
                } else {
                    // Micro-Singularity pull + burst (6.0m)
                    world.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), getSoundCategory(), 1.3f, 0.6f);
                    world.spawnParticles(ParticleTypes.DRAGON_BREATH, telegraphTargetPos.x, telegraphTargetPos.y + 1.0, telegraphTargetPos.z, 40, 2.0, 1.0, 2.0, 0.15);
                    Box box = new Box(telegraphTargetPos.add(-6, -2, -6), telegraphTargetPos.add(6, 4, 6));
                    for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                        Vec3d pull = telegraphTargetPos.subtract(e.getPos()).normalize().multiply(0.8);
                        e.addVelocity(pull.x, 0.2, pull.z);
                        e.velocityModified = true;
                        e.damage(this.getDamageSources().mobAttack(this), 20.0f);
                    }
                }
            }
            case FLAME_SERPENT_SOVEREIGN -> {
                var flame = currentPhase == 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), getSoundCategory(), 1.5f, 0.8f);
                world.spawnParticles(flame, telegraphTargetPos.x, telegraphTargetPos.y + 0.5, telegraphTargetPos.z, 60, 2.5, 2.0, 2.5, 0.15);
                Box box = new Box(telegraphTargetPos.add(-4.5, -2, -4.5), telegraphTargetPos.add(4.5, 5, 4.5));
                float dmg = currentPhase == 3 ? 26.0f : (currentPhase == 2 ? 22.0f : 18.0f);
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                    e.damage(this.getDamageSources().mobAttack(this), dmg);
                    e.setOnFireFor(5);
                    e.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.BURN, 80, 1));
                }
            }
            case ENTROPY_SOVEREIGN -> {
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, getSoundCategory(), 1.4f, 0.7f);
                world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, telegraphTargetPos.x, telegraphTargetPos.y + 1.0, telegraphTargetPos.z, 2, 1.5, 1.0, 1.5, 0.0);
                Box box = new Box(telegraphTargetPos.add(-5.5, -2, -5.5), telegraphTargetPos.add(5.5, 5, 5.5));
                float dmg = currentPhase == 3 ? 28.0f : 22.0f;
                for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, box, e -> e != this && e.isAlive())) {
                    e.damage(this.getDamageSources().mobAttack(this), dmg);
                    e.addStatusEffect(new StatusEffectInstance(ArcanaStatusEffects.ENTROPY_MARK, 80, 0));
                }
            }
        }
    }
}
