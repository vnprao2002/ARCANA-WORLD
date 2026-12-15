package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.FireBalance;
import com.arcanaworld.skill.SkillLoadout;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import com.arcanaworld.network.ArcanaStatePayload;
import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.network.SyncProgressionS2CPayload;
import com.arcanaworld.component.PlayerProgressionData;
import com.arcanaworld.component.PlayerProgressionRepository;
import com.arcanaworld.component.DualGateValidator;
import java.util.Locale;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Server-side state for Mana, Heat, cooldowns, persistent Loadouts, Cultivation,
 * Burn, and multi-slot active Fire skill buffs/shields/effects.
 */
public final class ArcanaServerState {
    private static final Map<UUID, PlayerState> PLAYERS = new HashMap<>();
    private static final Map<UUID, BurnState> BURNS = new HashMap<>();
    private static final Map<UUID, PendingCast> PENDING_CASTS = new HashMap<>();
    private static final Map<UUID, ActiveVfx> ACTIVE_VFX = new HashMap<>();
    private static final Map<UUID, ProjectileState> PROJECTILES = new HashMap<>();
    private static final Map<UUID, SerpentState> SERPENTS = new HashMap<>();
    private static final Map<UUID, DelayedArea> DELAYED_AREAS = new HashMap<>();
    private static final Map<UUID, BreathChannel> BREATH_CHANNELS = new HashMap<>();
    private static final Map<UUID, TickZone> TICK_ZONES = new HashMap<>();
    private static final Map<UUID, SnareTrap> SNARES = new HashMap<>();
    private static final Map<UUID, CounterWindow> COUNTERS = new HashMap<>();
    /** Keyed by Player UUID -> (Skill Identifier -> GuardState) so Flame Guard and Inferno Mantle can coexist. */
    private static final Map<UUID, Map<Identifier, GuardState>> GUARDS = new HashMap<>();
    private static final Map<UUID, FirewallState> FIREWALLS = new HashMap<>();
    private static final Map<UUID, AfterimageBurst> AFTERIMAGES = new HashMap<>();
    private static final Map<UUID, MoltenMark> MARKS = new HashMap<>();
    private static final Map<UUID, VolleyShot> VOLLEYS = new HashMap<>();
    private static final Map<UUID, LawOfFlameState> LAW_STATES = new HashMap<>();
    private static final Map<UUID, DashTrailState> DASH_TRAILS = new HashMap<>();
    private static final Map<UUID, MeteorState> METEORS = new HashMap<>();
    private static final Map<UUID, Integer> WEAPON_BUFFS = new HashMap<>();

    private ArcanaServerState() {
    }

    public static void tick(MinecraftServer server) {
        int serverTick = server.getTicks();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            PlayerState state = playerState(player);
            int flowBefore = state.waterFlow;
            state.tickCooldowns();
            if (state.waterFlow != flowBefore) {
                sendState(player, false);
            }
            if (serverTick % 20 == 0) {
                // Section 4 Mana Economy: Per-second authoritative server mana regeneration (IMP-013, IMP-014)
                int coreRealm = 1;
                if (player.getServer() != null) {
                    ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
                    ArcanaPersistentData.SavedPlayerRecord rec = data.getOrCreateRecord(player.getUuid());
                    coreRealm = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), rec).getCoreRealm();
                }
                int expectedMaxMana = com.arcanaworld.mana.ManaEconomyManager.calculateTotalMaxMana(coreRealm, 0, 0.0);
                if (state.maxMana != expectedMaxMana) {
                    state.maxMana = expectedMaxMana;
                }
                if (state.mana < state.maxMana) {
                    boolean inCombat = com.arcanaworld.mana.CombatStateTracker.isInCombat(player);
                    double regenPerSec = com.arcanaworld.mana.ManaEconomyManager.calculateManaRegenPerSecond(coreRealm, inCombat, 0.0);
                    int regenAmount = (int) Math.max(1, Math.round(regenPerSec));
                    int manaBefore = state.mana;
                    state.mana = Math.min(state.maxMana, state.mana + regenAmount);
                    if (state.mana != manaBefore) {
                        sendState(player, false);
                    }
                }
            }
        }
        tickPendingCasts(server);
        tickBreathChannels(server);
        tickDelayedAreas(server);
        tickMeteors(server);
        tickProjectiles(server);
        tickSerpents(server);
        tickTickZones(server);
        tickSnares(server);
        tickCounters(server);
        tickGuards(server);
        tickWeaponBuffs(server);
        tickFirewalls(server);
        tickAfterimages(server);
        tickDashTrails(server);
        tickMarks(server);
        tickVolleys(server);
        tickLawStates(server);
        tickActiveVfx(server);
        if (serverTick % 20 == 0) {
            tickBurns(server);
        }
    }

    public static boolean tryCast(ServerPlayerEntity player, ArcanaSkill skill) {
        return tryCast(player, skill, player.getRotationVec(1.0f).normalize(), FireSkillSupport.horizontalFacing(player), false, Vec3d.ZERO);
    }

    public static boolean tryCast(ServerPlayerEntity player, ArcanaSkill skill, Vec3d lookVec, Vec3d moveVec) {
        return tryCast(player, skill, lookVec, moveVec, false, Vec3d.ZERO);
    }

    public static boolean tryCast(ServerPlayerEntity player, ArcanaSkill skill, Vec3d lookVec, Vec3d moveVec,
                                  boolean hasClientTarget, Vec3d clientTarget) {
        if (skill == null || !player.isAlive() || player.isSpectator()) {
            player.sendMessage(Text.translatable("message.arcanaworld.skill_server_unavailable"), true);
            return false;
        }

        // Server-Authoritative Pipeline Validation:
        if (player.getServer() != null && !player.isCreative()) {
            ArcanaPersistentData pData = ArcanaPersistentData.get(player.getServer());
            ArcanaPersistentData.SavedPlayerRecord record = pData.getOrCreateRecord(player.getUuid());

            // 1. Organization Registration Lock: Unregistered players cannot cast magical skills
            if (record.registeredOrganization == null || record.registeredOrganization.isEmpty()) {
                player.sendMessage(Text.literal("§c[Arcana] Channeling failed: You must formally register with an organization before casting magic."), true);
                return false;
            }

            // 2. Awakened School Check: Player must own the skill's school
            String skillSchool = skill.schoolId().getPath();
            if (record.awakenedSchools == null || !record.awakenedSchools.contains(skillSchool)) {
                player.sendMessage(Text.literal("§c[Arcana] Channeling failed: You have not awakened the " + skillSchool.toUpperCase(Locale.ROOT) + " school."), true);
                return false;
            }

            // 3. Active School Check: Skill must belong to the active school
            if (record.activeSchool == null || !record.activeSchool.equalsIgnoreCase(skillSchool)) {
                player.sendMessage(Text.literal("§c[Arcana] Channeling failed: " + skillSchool.toUpperCase(Locale.ROOT) + " is not your active school."), true);
                return false;
            }

            // 4. Dual-Gate Slot Check: Skill must be equipped in an eligible slot
            PlayerState ps = playerState(player);
            int equippedSlot = -1;
            for (int s = 0; s < SkillLoadout.SLOT_COUNT; s++) {
                if (skill.equals(ps.loadout.get(s))) {
                    equippedSlot = s;
                    break;
                }
            }
            if (equippedSlot == -1) {
                player.sendMessage(Text.literal("§c[Arcana] Channeling failed: Skill is not equipped in your Dual-Gate loadout."), true);
                return false;
            }

            var snapshot = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), record);
            int coreRealm = snapshot.getCoreRealm();
            int elemTier = snapshot.progression() != null ? snapshot.progression().getElementalRealms().getOrDefault(skillSchool, 1) : 1;
            boolean isWeapon = (equippedSlot == DualGateValidator.WEAPON_SKILL_SLOT);

            if (!DualGateValidator.canAssignSkill(equippedSlot, coreRealm, record.activeSchool, skillSchool, skill.tier(), isWeapon, elemTier, false)) {
                player.sendMessage(Text.literal("§c[Arcana] Channeling failed: Dual-Gate requirement not met for this slot."), true);
                return false;
            }
        }

        // Law of Flame early release: if the player is already in the Law of Flame control window,
        // pressing the skill again immediately releases the wave and begins cooldown.
        if ("fire_heat_control_release".equals(skill.behaviorKey()) && LAW_STATES.containsKey(player.getUuid())) {
            LawOfFlameState activeLaw = LAW_STATES.remove(player.getUuid());
            releaseLawOfFlame(player, activeLaw);
            playerState(player).startCooldown(skill);
            return true;
        }

        PlayerState state = playerState(player);
        if (PENDING_CASTS.containsKey(player.getUuid())) {
            return false;
        }
        int requiredHeat = heatRequiredToStart(skill);
        if (state.cooldownRemaining(skill.id()) > 0) {
            player.sendMessage(Text.translatable(
                    "message.arcanaworld.skill_cooldown",
                    (state.cooldownRemaining(skill.id()) + 19) / 20
            ), true);
            return false;
        }
        int effectiveCost = com.arcanaworld.mana.ManaEconomyManager.calculateEffectiveManaCost(skill.manaCost(), 0.0);
        if (!player.isCreative() && state.mana < effectiveCost) {
            player.sendMessage(Text.translatable(
                    "message.arcanaworld.mana_insufficient", effectiveCost
            ), true);
            return false;
        }
        if (!player.isCreative() && state.heat < requiredHeat) {
            player.sendMessage(Text.translatable(
                    "message.arcanaworld.heat_insufficient", requiredHeat
            ), true);
            return false;
        }

        CastTargetContext targetCtx = FireSkillSupport.captureTargetContext(
                player, skill, lookVec, moveVec, hasClientTarget, clientTarget);
        if (targetCtx.confirmedTarget() == null) {
            player.sendMessage(Text.literal("No solid ground at the aimed location."), true);
            sendState(player, false);
            return false;
        }
        if (!player.isCreative()) {
            state.mana -= effectiveCost;
            state.lastCastHeat = state.heat;
            if (skill.heatCost() > 0 && !"fire_delayed_burst_heat_cost".equals(skill.behaviorKey())
                    && !"fire_heat_control_release".equals(skill.behaviorKey())
                    && !"fire_heat_burst".equals(skill.behaviorKey())) {
                state.heat = Math.max(0, state.heat - skill.heatCost());
            }
            state.heatIdleTicks = 0;
            com.arcanaworld.mana.CombatStateTracker.tagCombat(player);
        }

        if (skill.castTimeTicks() > 0) {
            PENDING_CASTS.put(player.getUuid(), new PendingCast(skill, skill.castTimeTicks(), targetCtx));
            player.sendMessage(Text.translatable("message.arcanaworld.skill_casting", skill.name()), true);
            SkillTuning prepTuning = SkillRegistry.tuning(skill);
            Vec3d prepPos = CastTargetContext.isGroundTargetedSkill(skill) ? targetCtx.confirmedTarget()
                    : CastTargetContext.isPlayerFollowingSkill(skill) ? targetCtx.castOrigin()
                    : com.arcanaworld.skill.SkillGeometry.handOrigin(player);
            int attachedEntityId = CastTargetContext.isPlayerFollowingSkill(skill) ? player.getId() : -1;
            sendVfx(player, skill, "prepare", prepPos, targetCtx.lookDirection(),
                    Math.max(1.8f, prepTuning.radius()), skill.castTimeTicks(), attachedEntityId);
            com.arcanaworld.sound.ArcanaSoundManager.playStage(
                    player.getServerWorld(), prepPos, skill.schoolId().getPath(),
                    com.arcanaworld.sound.ArcanaSoundEvents.SoundStage.WINDUP, 0.85f);
        } else {
            releaseCast(player, skill, state, targetCtx);
        }
        sendState(player, false);
        return true;
    }

    private static int heatRequiredToStart(ArcanaSkill skill) {
        if ("fire_delayed_burst_heat_cost".equals(skill.behaviorKey())) {
            return Math.max(skill.minimumHeat(), 50);
        }
        if ("fire_heat_control_release".equals(skill.behaviorKey())) {
            return 100;
        }
        return Math.max(skill.minimumHeat(), skill.heatCost());
    }

    private static void tickPendingCasts(MinecraftServer server) {
        Iterator<Map.Entry<UUID, PendingCast>> iterator = PENDING_CASTS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingCast> entry = iterator.next();
            PendingCast pending = entry.getValue();
            pending.remainingTicks--;
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null || !player.isAlive()
                    || !player.getServerWorld().getRegistryKey().equals(pending.targetCtx.worldKey())) {
                iterator.remove();
                continue;
            }
            if (pending.remainingTicks <= 0) {
                releaseCast(player, pending.skill, playerState(player), pending.targetCtx);
                iterator.remove();
            }
        }
    }

    private static void releaseCast(ServerPlayerEntity player, ArcanaSkill skill, PlayerState state, CastTargetContext ctx) {
        String behavior = skill.behaviorKey();
        if (behavior != null && behavior.startsWith("universal_")) {
            // Canonical 68-skill engine (Fire and Water canonical IDs included).
            ArcanaUniversalSkillEngine.execute(player, skill, ctx);
        } else if (skill.isFire() || skill.isWater() || "stone_spike".equals(skill.id().getPath())) {
            FireSkillEngine.execute(player, skill, ctx);
        } else {
            ArcanaUniversalSkillEngine.execute(player, skill, ctx);
        }
        if (!"fire_heat_control_release".equals(skill.behaviorKey())) {
            state.startCooldown(skill);
        }
        player.sendMessage(Text.translatable("message.arcanaworld.skill_used", skill.name()), true);
    }

    public static void startBreathChannel(ServerPlayerEntity player, ArcanaSkill skill) {
        BREATH_CHANNELS.put(player.getUuid(), new BreathChannel(skill, 18, 6, 0));
        FireVfx.cast(player.getServerWorld(), skill, com.arcanaworld.skill.SkillGeometry.handOrigin(player), player.getRotationVec(1.0f));
        sendVfx(player, skill, "cast", com.arcanaworld.skill.SkillGeometry.handOrigin(player), player.getRotationVec(1.0f),
                SkillRegistry.tuning(skill).width(), 18);
    }

    private static void tickBreathChannels(MinecraftServer server) {
        Iterator<Map.Entry<UUID, BreathChannel>> iterator = BREATH_CHANNELS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, BreathChannel> entry = iterator.next();
            BreathChannel channel = entry.getValue();
            channel.remainingTicks--;
            channel.nextPulse--;
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null || !player.isAlive()) {
                iterator.remove();
                continue;
            }
            if (channel.nextPulse <= 0 && channel.pulses < 3) {
                FireSkillEngine.breathPulse(player, channel.skill);
                channel.pulses++;
                channel.nextPulse = 6;
                if (channel.pulses >= 2) {
                    PlayerState ps = playerState(player);
                    ps.heat = Math.min(100, ps.heat + 4);
                }
            }
            if (channel.remainingTicks <= 0 || channel.pulses >= 3) {
                iterator.remove();
            }
        }
    }

    public static void scheduleDelayedArea(ServerPlayerEntity player, ArcanaSkill skill,
                                           Vec3d center, Vec3d direction, int delayTicks, float centerDmg, float edgeDmg) {
        Vec3d lockedCenter = new Vec3d(center.x, center.y, center.z);
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        DELAYED_AREAS.put(UUID.randomUUID(), new DelayedArea(player.getUuid(),
                player.getServerWorld().getRegistryKey(), skill, lockedCenter, lockedDir, Math.max(1, delayTicks),
                centerDmg, edgeDmg));
        FireVfx.cast(player.getServerWorld(), skill, lockedCenter, lockedDir);
        sendVfx(player, skill, "prepare", lockedCenter, lockedDir,
                SkillRegistry.tuning(skill).radius(), delayTicks, -1);
    }

    public static void scheduleDelayedArea(ServerPlayerEntity player, ArcanaSkill skill,
                                           Vec3d center, int delayTicks, float centerDmg, float edgeDmg) {
        scheduleDelayedArea(player, skill, center, player.getRotationVec(1.0f), delayTicks, centerDmg, edgeDmg);
    }

    public static void scheduleDelayedArea(ServerPlayerEntity player, ArcanaSkill skill,
                                           Vec3d center, int delayTicks) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        scheduleDelayedArea(player, skill, center, player.getRotationVec(1.0f), delayTicks, tuning.damageHearts(), tuning.damageHearts() * 0.65f);
    }

    public static void startTickZone(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction,
                                     SkillTuning tuning, int maxPulses, int interval, float slowAmount) {
        Vec3d center = new Vec3d(confirmedCenter.x, confirmedCenter.y, confirmedCenter.z);
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        TICK_ZONES.put(UUID.randomUUID(), new TickZone(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, center, lockedDir, tuning.durationTicks(), interval, maxPulses, tuning.damageHearts(), slowAmount));
        FireVfx.cast(player.getServerWorld(), skill, center, lockedDir);
        FireBlockInteractionPolicy.applyImpact(player, skill, center);
        sendVfx(player, skill, "area_start", center, lockedDir, tuning.radius(), tuning.durationTicks(), -1);
        scheduleVfx(player, skill, center, lockedDir, false);
    }

    public static void startRingZone(ServerPlayerEntity player, ArcanaSkill skill, SkillTuning tuning,
                                     Vec3d center, float initialDamage, int maxPulses, int interval) {
        Vec3d lockedDir = player.getRotationVec(1.0f).normalize();
        TICK_ZONES.put(UUID.randomUUID(), new TickZone(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, center, lockedDir, tuning.durationTicks(), interval, maxPulses, tuning.damageHearts(), 0.2f));
        FireSkillEngine.tickZonePulse(player, skill, center, initialDamage);
        FireBlockInteractionPolicy.applyImpact(player, skill, center);
        sendVfx(player, skill, "area_start", center, lockedDir, tuning.radius(), tuning.durationTicks(), -1);
        scheduleVfx(player, skill, center, lockedDir, false);
    }

    public static void startPrisonRing(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction, SkillTuning tuning) {
        Vec3d center = new Vec3d(confirmedCenter.x, confirmedCenter.y, confirmedCenter.z);
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        TICK_ZONES.put(UUID.randomUUID(), new TickZone(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, center, lockedDir, 80, 20, 4, 1.5f, 0.35f));
        FireSkillEngine.tickZonePulse(player, skill, center, 2.0f);
        FireBlockInteractionPolicy.applyImpact(player, skill, center);
        sendVfx(player, skill, "area_start", center, lockedDir, tuning.radius(), 80, -1);
        scheduleVfx(player, skill, center, lockedDir, false);
    }

    public static void scheduleSolarCore(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction, SkillTuning tuning) {
        Vec3d center = new Vec3d(confirmedCenter.x, confirmedCenter.y, confirmedCenter.z);
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        DELAYED_AREAS.put(UUID.randomUUID(), new DelayedArea(player.getUuid(),
                player.getServerWorld().getRegistryKey(), skill, center, lockedDir, 30, -1, -1));
        FireVfx.telegraph(player.getServerWorld(), center, tuning.radius());
        sendVfx(player, skill, "prepare", center, lockedDir, tuning.radius(), 30, -1);
    }

    public static void scheduleFinalEmber(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction, SkillTuning tuning) {
        Vec3d center = new Vec3d(confirmedCenter.x, confirmedCenter.y, confirmedCenter.z);
        scheduleDelayedArea(player, skill, center, direction, 30, 12.0f, 6.0f);
    }

    public static void scheduleMeteor(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedGroundCenter, Vec3d direction, SkillTuning tuning) {
        Vec3d groundCenter = new Vec3d(confirmedGroundCenter.x, confirmedGroundCenter.y, confirmedGroundCenter.z);
        Vec3d flatDir = new Vec3d(direction.x, 0, direction.z);
        if (flatDir.lengthSquared() < 1.0E-4) {
            flatDir = FireSkillSupport.horizontalFacing(player);
        } else {
            flatDir = flatDir.normalize();
        }
        int fallTicks = 20;
        Vec3d skyStart = groundCenter.add(-flatDir.x * 6.5, 32.0, -flatDir.z * 6.5);
        Vec3d velocity = groundCenter.subtract(skyStart).multiply(1.0 / fallTicks);
        METEORS.put(UUID.randomUUID(), new MeteorState(player.getUuid(),
                player.getServerWorld().getRegistryKey(), skill, skyStart, groundCenter, velocity, fallTicks));
        FireVfx.telegraph(player.getServerWorld(), groundCenter, tuning.radius());
        sendVfx(player, skill, "prepare", groundCenter, direction, tuning.radius(), fallTicks, -1);
        sendVfx(player, skill, "projectile_spawn", skyStart, velocity.normalize(), tuning.radius(), 4, -1);
    }

    public static void spawnDashTrail(ServerPlayerEntity player, ArcanaSkill skill,
                                      FireSkillSupport.DashResult dash, float damageHearts,
                                      double contactRadius, int durationTicks, Set<UUID> initialHits) {
        if (dash.traveled() < 0.1 || damageHearts <= 0) {
            return;
        }
        DASH_TRAILS.put(UUID.randomUUID(), new DashTrailState(player.getUuid(),
                player.getServerWorld().getRegistryKey(), skill, dash.start(), dash.end(),
                damageHearts, contactRadius, durationTicks, initialHits));
    }

    public static void activateWeaponBuff(ServerPlayerEntity player, int durationTicks) {
        WEAPON_BUFFS.put(player.getUuid(), Math.max(1, durationTicks));
        sendState(player, false);
    }

    public static boolean hasWeaponBuff(ServerPlayerEntity player) {
        return player != null && WEAPON_BUFFS.getOrDefault(player.getUuid(), 0) > 0;
    }

    public static boolean hasLawState(ServerPlayerEntity player) {
        return player != null && LAW_STATES.containsKey(player.getUuid());
    }

    public static void startLawOfFlame(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center, Vec3d direction, SkillTuning tuning) {
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        // Initial activation wave: 2 hearts baseline (scaled by FireBalance in applyHit)
        FireSkillSupport.aoeFalloff(player, skill, center, tuning.radius(), 2.0f, 1.4f, FireBalance.LAW_OF_FLAME_MAX_TARGETS);
        LAW_STATES.put(player.getUuid(), new LawOfFlameState(player.getUuid(), player.getServerWorld().getRegistryKey(), skill, center, 100, tuning));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 100, 0, false, false, true));
        FireVfx.matrix(player.getServerWorld(), center, tuning.radius());
        sendVfx(player, skill, "cast", center, lockedDir, tuning.radius(), 100, -1);
        scheduleVfx(player, skill, center, lockedDir, false);
        sendState(player, false);
    }

    public static void placeSnare(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction, SkillTuning tuning) {
        SNARES.entrySet().removeIf(e -> e.getValue().owner.equals(player.getUuid()));
        Vec3d center = new Vec3d(confirmedCenter.x, confirmedCenter.y, confirmedCenter.z);
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        float r = Math.max(1.5f, tuning.radius());
        SNARES.put(UUID.randomUUID(), new SnareTrap(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, center, r, 160));
        FireVfx.cast(player.getServerWorld(), skill, center, lockedDir);
        sendVfx(player, skill, "area_start", center, lockedDir, r, 160, -1);
    }

    public static void startCounter(ServerPlayerEntity player, ArcanaSkill skill, SkillTuning tuning) {
        COUNTERS.put(player.getUuid(), new CounterWindow(skill, 25));
        FireVfx.cast(player.getServerWorld(), skill, player.getPos(), player.getRotationVec(1.0f));
        sendVfx(player, skill, "cast", player.getPos(), player.getRotationVec(1.0f),
                Math.max(2.0f, tuning.radius()), 25, player.getId());
        sendState(player, false);
    }

    public static CounterWindow counterWindow(ServerPlayerEntity player) {
        return COUNTERS.get(player.getUuid());
    }

    public static void clearCounter(ServerPlayerEntity player) {
        COUNTERS.remove(player.getUuid());
        sendState(player, false);
    }

    public static void activateGuard(ServerPlayerEntity player, ArcanaSkill skill, int duration,
                                     float reduction, float reflectDamage, int reflects) {
        Map<Identifier, GuardState> map = GUARDS.computeIfAbsent(player.getUuid(), ignored -> new LinkedHashMap<>());
        map.put(skill.id(), new GuardState(skill, duration, reduction, reflectDamage, reflects));
        sendState(player, false);
    }

    /** Returns all active defensive GuardStates on the player (e.g., Flame Guard + Inferno Mantle). */
    public static Collection<GuardState> activeGuards(ServerPlayerEntity player) {
        if (player == null) {
            return List.of();
        }
        Map<Identifier, GuardState> map = GUARDS.get(player.getUuid());
        return map == null ? List.of() : Collections.unmodifiableCollection(map.values());
    }

    public static GuardState guardState(ServerPlayerEntity player) {
        Collection<GuardState> all = activeGuards(player);
        return all.isEmpty() ? null : all.iterator().next();
    }

    public static void placeFirewall(ServerPlayerEntity player, ArcanaSkill skill, Vec3d confirmedCenter, Vec3d direction, SkillTuning tuning) {
        Vec3d center = new Vec3d(confirmedCenter.x, confirmedCenter.y, confirmedCenter.z);
        Vec3d lockedDir = (direction == null || direction.lengthSquared() < 0.01) ? new Vec3d(0, 0, 1) : direction.normalize();
        FIREWALLS.put(UUID.randomUUID(), new FirewallState(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, center, lockedDir, tuning.width(), tuning.height(), 100));
        FireVfx.cast(player.getServerWorld(), skill, center, lockedDir);
        FireBlockInteractionPolicy.applyImpact(player, skill, center);
        sendVfx(player, skill, "area_start", center, lockedDir, tuning.width(), 100, -1);
        scheduleVfx(player, skill, center, lockedDir, false);
    }

    public static void scheduleAfterimageBurst(ServerPlayerEntity player, ArcanaSkill skill, Vec3d origin, SkillTuning tuning) {
        Vec3d lockedOrigin = new Vec3d(origin.x, origin.y, origin.z);
        Vec3d lockedDir = player.getRotationVec(1.0f).normalize();
        AFTERIMAGES.put(UUID.randomUUID(), new AfterimageBurst(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, lockedOrigin, lockedDir, 14, tuning.radius(), 2.0f));
        sendVfx(player, skill, "prepare", lockedOrigin, lockedDir, tuning.radius(), 14, -1);
    }

    public static void startVolley(ServerPlayerEntity player, ArcanaSkill skill, Vec3d origin, Vec3d direction) {
        for (int i = 0; i < 3; i++) {
            VOLLEYS.put(UUID.randomUUID(), new VolleyShot(player.getUuid(), player.getServerWorld().getRegistryKey(),
                    skill, new Vec3d(origin.x, origin.y, origin.z), direction.normalize(), i * 4, i));
        }
    }

    public static void armMoltenMark(ServerPlayerEntity player, ArcanaSkill skill, LivingEntity target) {
        MARKS.entrySet().removeIf(e -> e.getValue().owner.equals(player.getUuid()));
        MARKS.put(target.getUuid(), new MoltenMark(player.getUuid(), player.getServerWorld().getRegistryKey(),
                skill, target.getUuid(), 100, 2.5f));
        FireVfx.mark(player.getServerWorld(), target.getPos(), net.minecraft.particle.ParticleTypes.LAVA);
        sendVfx(player, skill, "cast", target.getPos(), player.getRotationVec(1.0f), 0.45f, 100, target.getId());
    }

    public static void applyBurn(ServerPlayerEntity source, LivingEntity target, int tier) {
        int durationTicks = switch (tier) {
            case 1, 2 -> 40;
            case 3, 4, 5 -> 60;
            default -> 80;
        };
        float damageHeartsPerTick = switch (tier) {
            case 1 -> 0.25f;
            case 2 -> 0.35f;
            case 3 -> 0.40f;
            case 4 -> 0.50f;
            case 5 -> 0.60f;
            default -> 0.75f;
        };
        UUID key = burnKey(source.getUuid(), target.getUuid());
        BurnState previous = BURNS.get(key);
        if (previous == null || tier >= previous.tier) {
            BURNS.put(key, new BurnState(source.getUuid(), target.getUuid(), source.getServerWorld().getRegistryKey(),
                    durationTicks, damageHeartsPerTick, tier));
            sendVfx(source, SkillRegistry.FIRE_BOLT, "burn", target.getPos(),
                    new Vec3d(0, 1, 0), target.getWidth(), durationTicks, target.getId());
        } else {
            previous.remainingTicks = Math.max(previous.remainingTicks, durationTicks);
        }
    }

    public static PlayerState playerState(ServerPlayerEntity player) {
        return PLAYERS.computeIfAbsent(player.getUuid(), uuid -> {
            PlayerState ps = new PlayerState();
            if (player.getServer() != null) {
                ArcanaPersistentData.SavedPlayerRecord rec = ArcanaPersistentData.get(player.getServer()).getOrCreateRecord(uuid);
                ps.maxMana = Math.max(1, rec.maxMana);
                ps.mana = Math.max(0, Math.min(ps.maxMana, rec.mana));
                ps.heat = Math.max(0, Math.min(100, rec.heat));
                ps.waterFlow = Math.max(0, Math.min(100, rec.waterFlow));
                ps.realmIndex = Math.max(0, Math.min(7, rec.realmIndex));
                ps.cultivationProgress = Math.max(0.0f, Math.min(1.0f, rec.cultivationProgress));
                ps.loadout.loadFromIdList(rec.loadoutIds);

                // If loadout is empty but an active school is selected, populate Dual-Gate slots
                if (ps.loadout.toIdList().stream().allMatch(String::isEmpty) && rec.activeSchool != null && !rec.activeSchool.isEmpty()) {
                    var snapshot = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), rec);
                    int coreRealm = snapshot.getCoreRealm();
                    int elemTier = snapshot.progression() != null ? snapshot.progression().getElementalRealms().getOrDefault(rec.activeSchool, 1) : 1;
                    ps.loadout.populateForActiveSchool(rec.activeSchool, coreRealm, elemTier);
                    rec.loadoutIds = ps.loadout.toIdList();
                    ArcanaPersistentData.get(player.getServer()).putRecord(player.getUuid(), rec);
                }
            }
            return ps;
        });
    }

    public static void savePlayerState(ServerPlayerEntity player) {
        if (player == null || player.getServer() == null) {
            return;
        }
        PlayerState ps = playerState(player);
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord rec = data.getOrCreateRecord(player.getUuid());
        rec.mana = ps.mana;
        rec.maxMana = ps.maxMana;
        rec.heat = ps.heat;
        rec.waterFlow = ps.waterFlow;
        rec.realmIndex = ps.realmIndex;
        rec.cultivationProgress = ps.cultivationProgress;
        rec.loadoutIds = ps.loadout.toIdList();
        data.putRecord(player.getUuid(), rec);
    }

    public static void onPlayerDisconnect(UUID playerUuid) {
        if (playerUuid != null) {
            PLAYERS.remove(playerUuid);
            COUNTERS.remove(playerUuid);
            PENDING_CASTS.remove(playerUuid);
            ACTIVE_VFX.remove(playerUuid);
            BREATH_CHANNELS.remove(playerUuid);
            LAST_SCHOOL_SWITCH_TICKS.remove(playerUuid);
        }
    }

    public static void onPlayerJoin(ServerPlayerEntity player) {
        // Ensure loaded from persistent world data and synchronized immediately
        playerState(player);
        if (player.getServer() != null) {
            ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
            ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());

            // Natural Mysterious Awakening (Triggered once upon character creation/first join)
            if (!record.awakeningRolled) {
                List<String> rolled = com.arcanaworld.magic.AwakeningNarrativeRegistry.rollAwakenedSchools();
                record.awakenedSchools = new ArrayList<>(rolled);
                record.narrativeHint = com.arcanaworld.magic.AwakeningNarrativeRegistry.generateNarrativeHint(rolled);
                record.awakeningRolled = true;
                data.putRecord(player.getUuid(), record);

                // Narrative Chat output: ambiguous sensations without revealing names, IDs or counts
                player.sendMessage(Text.literal("§8------------------------------------------------"), false);
                player.sendMessage(Text.literal("§6§oA mysterious awakening stirs within your spiritual core..."), false);
                player.sendMessage(Text.literal("§7" + record.narrativeHint), false);
                player.sendMessage(Text.literal("§8------------------------------------------------"), false);
            }
        }
        sendState(player, false);
        sendProgressionSync(player, true, "Loaded progression", 0);
    }

    public static void onPlayerRespawn(ServerPlayerEntity oldPlayer, ServerPlayerEntity newPlayer, boolean alive) {
        PlayerState ps = playerState(newPlayer);
        if (!alive) {
            // Section 6.3: Spawns with 50% TotalMaxMana on death
            ps.mana = Math.max(1, ps.maxMana / 2);
            ps.heat = 0;
            ps.waterFlow = 0;
            // Clear regular skill cooldowns (slots 0-2), preserve ultimate / weapon cooldowns
            // Clear combat tag & reset Type B/D temporary passive runtime state (Section 6.3)
            com.arcanaworld.mana.CombatStateTracker.clear(newPlayer.getUuid());
            com.arcanaworld.magic.ArcanaPassiveHandler.resetOnDeath(newPlayer.getUuid());
        }
        savePlayerState(newPlayer);

        // Soulbound ID card retention check
        if (newPlayer.getServer() != null) {
            ArcanaPersistentData data = ArcanaPersistentData.get(newPlayer.getServer());
            ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(newPlayer.getUuid());
            if (record.idCardIssued) {
                boolean hasCard = false;
                for (int i = 0; i < newPlayer.getInventory().size(); i++) {
                    if (newPlayer.getInventory().getStack(i).getItem() instanceof com.arcanaworld.item.ArcanaIdCardItem) {
                        hasCard = true;
                        break;
                    }
                }
                if (!hasCard) {
                    net.minecraft.item.ItemStack card = com.arcanaworld.item.ArcanaIdCardItem.createCard(
                            newPlayer.getName().getString(),
                            record.registeredOrganization,
                            record.idCardSerial,
                            record.registrationDate,
                            "Rank F Hunter"
                    );
                    if (!newPlayer.getInventory().insertStack(card)) {
                        newPlayer.dropItem(card, false);
                    }
                }
            }
        }

        sendState(newPlayer, false);
        sendProgressionSync(newPlayer, true, "Respawn synced", 0);
    }

    public static void updatePlayerLoadout(ServerPlayerEntity player, List<String> slotSkillIds) {
        if (player == null) {
            return;
        }
        PlayerState state = playerState(player);
        state.loadout.loadFromIdList(slotSkillIds);
        savePlayerState(player);
        sendState(player, false);
    }

    private static final Map<UUID, Long> LAST_SCHOOL_SWITCH_TICKS = new java.util.concurrent.ConcurrentHashMap<>();

    public static void handleSelectActiveSchool(ServerPlayerEntity player, Identifier schoolId) {
        if (player == null || !player.isAlive()) {
            return;
        }
        long currentTick = player.getServerWorld().getTime();
        long lastSwitch = LAST_SCHOOL_SWITCH_TICKS.getOrDefault(player.getUuid(), -100L);
        long elapsed = currentTick - lastSwitch;
        if (elapsed < 10) {
            int remaining = (int) (10 - elapsed);
            sendProgressionSync(player, false, "Switch cooldown active (" + remaining + " ticks remaining)", remaining);
            return;
        }

        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        var snapshot = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), record);
        var progression = snapshot.progression();

        String cleanSchool = (schoolId != null) ? schoolId.getPath() : "";
        if (progression.getAwakenedSchools().isEmpty()) {
            sendProgressionSync(player, false, "No Arcana Schools Awakened.", 0);
            return;
        }
        if (!progression.getAwakenedSchools().contains(cleanSchool)) {
            sendProgressionSync(player, false, "School '" + cleanSchool + "' is not awakened.", 0);
            return;
        }

        record.activeSchool = cleanSchool;
        int coreRealm = progression.getCoreRealm();
        int elemTier = progression.getElementalRealms().getOrDefault(cleanSchool, 1);

        PlayerState ps = playerState(player);
        ps.loadout.populateForActiveSchool(cleanSchool, coreRealm, elemTier);
        record.loadoutIds = ps.loadout.toIdList();

        data.putRecord(player.getUuid(), record);
        com.arcanaworld.magic.ArcanaPassiveHandler.activate(player.getUuid(), cleanSchool);
        LAST_SCHOOL_SWITCH_TICKS.put(player.getUuid(), currentTick);
        sendState(player, false);
        sendProgressionSync(player, true, "Active school switched to " + cleanSchool.toUpperCase(java.util.Locale.ROOT), 0);
    }

    public static String getActiveSchool(ServerPlayerEntity player) {
        if (player == null || player.getServer() == null) {
            return "";
        }
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        return record.activeSchool != null ? record.activeSchool : "";
    }

    /** Resolves an equipped Dual-Gate skill by slot index using server-authoritative state. */
    public static ArcanaSkill skillInSlot(ServerPlayerEntity player, int slot) {
        if (player == null || slot < 0 || slot >= SkillLoadout.SLOT_COUNT) {
            return null;
        }
        return playerState(player).loadout().get(slot);
    }

    /**
     * Handles {@code c2s_toggle_passive_stance}: only Type B schools may toggle,
     * cooldowns are authoritative, and Utility Lv 750 reduces the stance CD by 1.0s.
     */
    public static void handleTogglePassiveStance(ServerPlayerEntity player, byte requestFlag) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (!com.arcanaworld.network.PacketRateLimiter.checkPacketAllowed(
                player.getUuid(), "c2s_toggle_passive_stance")) {
            return;
        }
        String school = getActiveSchool(player);
        boolean hasUtility750 = false;
        if (player.getServer() != null) {
            ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
            ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
            var snapshot = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), record);
            var progression = snapshot.progression();
            hasUtility750 = progression != null
                    && progression.getSpecialization(school,
                            com.arcanaworld.component.PlayerProgressionData.MILESTONE_750)
                    == com.arcanaworld.component.PlayerProgressionData.MasterySpecialization.UTILITY;
        }
        long tick = player.getServerWorld().getTime();
        boolean toggled = com.arcanaworld.magic.ArcanaPassiveHandler.tryToggleStance(
                player.getUuid(), school, tick, hasUtility750);
        if (toggled) {
            player.sendMessage(net.minecraft.text.Text.literal("§b[Arcana] Stance: §f"
                    + com.arcanaworld.magic.ArcanaPassiveHandler.getCurrentStanceName(player.getUuid(), school)), true);
        } else {
            player.sendMessage(net.minecraft.text.Text.literal(
                    "§c[Arcana] Stance change unavailable (wrong school or cooldown)."), true);
        }
    }

    public static void sendProgressionSync(ServerPlayerEntity player, boolean success, String message, int cooldownRemaining) {
        if (player == null || player.getServer() == null) {
            return;
        }
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        var snapshot = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), record);
        var progression = snapshot.progression();

        boolean isDiagnosed = record.diagnosed;
        boolean isRegistered = record.registeredOrganization != null && !record.registeredOrganization.isEmpty();

        // Privacy Masking: If undiagnosed, mask awakened schools and active school to prevent network snooping
        List<String> awakened = isDiagnosed ? new ArrayList<>(progression.getAwakenedSchools()) : Collections.emptyList();
        String activeSchool = isDiagnosed ? record.activeSchool : "";
        Map<String, Integer> mastery = isDiagnosed ? new HashMap<>(progression.getSchoolMastery()) : Collections.emptyMap();
        Map<String, Integer> elem = isDiagnosed ? new HashMap<>(progression.getElementalRealms()) : Collections.emptyMap();

        ServerPlayNetworking.send(player, new SyncProgressionS2CPayload(
                progression.getCoreRealm(),
                progression.getCoreRealmProgress(),
                activeSchool,
                awakened,
                mastery,
                elem,
                cooldownRemaining,
                success,
                message,
                isRegistered,
                isDiagnosed,
                record.registeredOrganization != null ? record.registeredOrganization : ""
        ));
    }

    public static void handleNpcDiagnosis(ServerPlayerEntity player, int entityId) {
        if (player == null || !player.isAlive()) {
            return;
        }
        net.minecraft.entity.Entity entity = player.getServerWorld().getEntityById(entityId);
        if (entity == null || player.squaredDistanceTo(entity) > 64.0) {
            return;
        }

        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());

        if (!record.diagnosed) {
            if (!record.awakeningRolled || record.awakenedSchools == null || record.awakenedSchools.isEmpty()) {
                record.awakenedSchools = new ArrayList<>(com.arcanaworld.magic.AwakeningNarrativeRegistry.rollAwakenedSchools());
                record.awakeningRolled = true;
            }
            record.diagnosed = true;
            if (record.activeSchool == null || record.activeSchool.isEmpty()) {
                record.activeSchool = record.awakenedSchools.isEmpty() ? "" : record.awakenedSchools.get(0);
            }
            data.putRecord(player.getUuid(), record);
            sendProgressionSync(player, true, "Spiritual Core diagnosis complete.", 0);
            player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sound.SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE,
                    net.minecraft.sound.SoundCategory.PLAYERS, 1.0f, 1.2f);
        }

        if (entity instanceof com.arcanaworld.entity.ArcanaNpcEntity npc) {
            npc.openNpcGui(player);
        }
    }

    public static void handleNpcRegister(ServerPlayerEntity player, int entityId) {
        if (player == null || !player.isAlive()) {
            return;
        }
        net.minecraft.entity.Entity entity = player.getServerWorld().getEntityById(entityId);
        if (entity == null || player.squaredDistanceTo(entity) > 64.0) {
            return;
        }

        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());

        if (!record.diagnosed) {
            sendProgressionSync(player, false, "Must complete spiritual core diagnosis first.", 0);
            return;
        }

        boolean alreadyRegistered = record.registeredOrganization != null && !record.registeredOrganization.isEmpty();
        if (!alreadyRegistered) {
            record.registeredOrganization = "hunter_association";
            String playerName = player.getName().getString();
            String namePart = playerName.length() <= 3 ? playerName.toUpperCase(java.util.Locale.ROOT) : playerName.substring(0, 3).toUpperCase(java.util.Locale.ROOT);
            int serialNum = 1000 + (Math.abs(player.getUuid().hashCode()) % 9000);
            record.idCardSerial = "AW-" + serialNum + "-" + namePart;
            record.registrationDate = java.time.LocalDate.now().toString();
            record.idCardIssued = true;

            net.minecraft.item.ItemStack cardStack = com.arcanaworld.item.ArcanaIdCardItem.createCard(
                    playerName,
                    "Hunter Association",
                    record.idCardSerial,
                    record.registrationDate,
                    "F-Rank Initiate"
            );
            if (!player.getInventory().insertStack(cardStack)) {
                player.dropItem(cardStack, false);
            }

            if (record.activeSchool != null && !record.activeSchool.isEmpty()) {
                var regSnapshot = PlayerProgressionRepository.createSnapshotFromRecord(player.getUuid(), record);
                int coreRealm = regSnapshot.getCoreRealm();
                int elemTier = regSnapshot.progression() != null ? regSnapshot.progression().getElementalRealms().getOrDefault(record.activeSchool, 1) : 1;
                PlayerState ps = playerState(player);
                ps.loadout.populateForActiveSchool(record.activeSchool, coreRealm, elemTier);
                record.loadoutIds = ps.loadout.toIdList();
            }

            data.putRecord(player.getUuid(), record);
            sendState(player, false);
            sendProgressionSync(player, true, "Registration successful. Soulbound Arcana ID Card issued.", 0);
            player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sound.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    net.minecraft.sound.SoundCategory.PLAYERS, 1.0f, 1.0f);
        }

        if (entity instanceof com.arcanaworld.entity.ArcanaNpcEntity npc) {
            npc.openNpcGui(player);
        }
    }

    public static List<String> activeBuffIds(ServerPlayerEntity player) {
        if (player == null) {
            return List.of();
        }
        List<String> buffs = new ArrayList<>();
        Map<Identifier, GuardState> guardMap = GUARDS.get(player.getUuid());
        if (guardMap != null) {
            for (GuardState g : guardMap.values()) {
                if (g.remainingTicks > 0) {
                    buffs.add(g.skill().id().getPath());
                }
            }
        }
        if (hasWeaponBuff(player)) {
            buffs.add("thermal_edge");
        }
        if (COUNTERS.containsKey(player.getUuid())) {
            buffs.add("cinder_reversal");
        }
        if (hasLawState(player)) {
            buffs.add("law_of_flame");
        }
        return buffs;
    }

    public static void addCultivationProgress(ServerPlayerEntity player, float delta) {
        if (player == null || delta <= 0.0f) {
            return;
        }
        PlayerState state = playerState(player);
        float before = state.cultivationProgress;
        state.cultivationProgress = Math.max(0.0f, Math.min(1.0f, state.cultivationProgress + delta));
        if (Math.abs(state.cultivationProgress - before) >= 0.005f) {
            savePlayerState(player);
            sendState(player, false);
        }
    }

    public static void handleCultivationAction(ServerPlayerEntity player, String action) {
        if (player == null || action == null) {
            return;
        }
        PlayerState state = playerState(player);
        if ("meditate".equals(action)) {
            if (state.cultivationProgress >= 1.0f) {
                player.sendMessage(Text.translatable("message.arcanaworld.cultivation_ready"), true);
                return;
            }
            if (!player.isCreative() && state.mana < 20) {
                player.sendMessage(Text.translatable("message.arcanaworld.mana_insufficient", 20), true);
                return;
            }
            if (!player.isCreative()) {
                state.mana -= 20;
            }
            state.cultivationProgress = Math.min(1.0f, state.cultivationProgress + 0.15f);
            savePlayerState(player);
            sendState(player, false);
            player.sendMessage(Text.translatable("message.arcanaworld.meditate_success",
                    Math.round(state.cultivationProgress * 100)), true);
        } else if ("breakthrough".equals(action)) {
            if (state.realmIndex >= 7) {
                player.sendMessage(Text.translatable("message.arcanaworld.realm_max"), true);
                return;
            }
            if (state.cultivationProgress < 1.0f) {
                player.sendMessage(Text.translatable("message.arcanaworld.breakthrough_not_ready"), true);
                return;
            }
            state.realmIndex = Math.min(7, state.realmIndex + 1);
            state.cultivationProgress = 0.0f;
            state.maxMana += 50;
            state.mana = state.maxMana;
            savePlayerState(player);
            sendState(player, false);
            FireVfx.matrix(player.getServerWorld(), player.getPos(), 4.5);
            player.sendMessage(Text.translatable("message.arcanaworld.breakthrough_success", state.realmIndex + 1), true);
        }
    }

    public static void setRealm(ServerPlayerEntity player, int realmIndex, float progress) {
        if (player == null) {
            return;
        }
        PlayerState state = playerState(player);
        state.realmIndex = Math.max(0, Math.min(7, realmIndex));
        state.cultivationProgress = Math.max(0.0f, Math.min(1.0f, progress));
        state.maxMana = Math.max(state.maxMana, 100 + state.realmIndex * 50);
        state.mana = state.maxMana;
        savePlayerState(player);
        sendState(player, false);
    }

    public static void restoreMana(ServerPlayerEntity player) {
        PlayerState state = playerState(player);
        state.mana = state.maxMana;
        savePlayerState(player);
        sendState(player, false);
    }

    public static void setMaxMana(ServerPlayerEntity player, int maxMana) {
        PlayerState state = playerState(player);
        state.maxMana = Math.max(1, maxMana);
        state.mana = state.maxMana;
        savePlayerState(player);
        sendState(player, false);
    }

    public static void setHeat(ServerPlayerEntity player, int heat) {
        playerState(player).heat = Math.max(0, Math.min(100, heat));
        savePlayerState(player);
        sendState(player, false);
    }

    public static void addHeat(ServerPlayerEntity player, int amount) {
        PlayerState state = playerState(player);
        state.heat = Math.max(0, Math.min(100, state.heat + amount));
        savePlayerState(player);
        sendState(player, false);
    }

    public static void resetCooldowns(ServerPlayerEntity player) {
        playerState(player).cooldowns.clear();
        sendState(player, true);
    }

    public static void syncState(ServerPlayerEntity player) {
        sendState(player, false);
    }

    private static void sendState(ServerPlayerEntity player, boolean resetCooldowns) {
        if (player == null) {
            return;
        }
        PlayerState state = playerState(player);
        ServerPlayNetworking.send(player, new ArcanaStatePayload(
                state.mana,
                state.maxMana,
                state.heat,
                state.waterFlow,
                resetCooldowns,
                state.realmIndex,
                state.cultivationProgress,
                state.loadout.toIdList(),
                activeBuffIds(player)
        ));
    }

    public static int lastCastHeat(ServerPlayerEntity player) {
        return playerState(player).lastCastHeat;
    }

    public static int waterFlow(ServerPlayerEntity player) {
        return player == null ? 0 : playerState(player).waterFlow;
    }

    public static void addWaterFlow(ServerPlayerEntity player, int amount) {
        if (player == null || player.isCreative() || amount == 0) {
            return;
        }
        PlayerState state = playerState(player);
        state.waterFlow = Math.max(0, Math.min(100, state.waterFlow + amount));
        state.waterFlowIdleTicks = 0;
        sendState(player, false);
    }

    public static int consumeWaterFlow(ServerPlayerEntity player, int amount) {
        if (player == null || player.isCreative() || amount <= 0) {
            return 0;
        }
        PlayerState state = playerState(player);
        int spent = Math.min(amount, state.waterFlow);
        state.waterFlow -= spent;
        state.waterFlowIdleTicks = 0;
        sendState(player, false);
        return spent;
    }

    public static void scheduleVfx(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center) {
        scheduleVfx(player, skill, center, player.getRotationVec(1.0f), CastTargetContext.isPlayerFollowingSkill(skill));
    }

    public static void scheduleVfx(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center, boolean followCaster) {
        scheduleVfx(player, skill, center, player.getRotationVec(1.0f), followCaster);
    }

    public static void scheduleVfx(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center,
                                   Vec3d lockedDirection, boolean followCaster) {
        int duration = SkillRegistry.tuning(skill).durationTicks();
        if (duration > 4) {
            Vec3d lockedCenter = new Vec3d(center.x, center.y, center.z);
            Vec3d lockedDir = (lockedDirection == null || lockedDirection.lengthSquared() < 0.01)
                    ? new Vec3d(0, 0, 1) : lockedDirection.normalize();
            // Refresh-duration policy for player-following buffs; stationary world zones each keep their own entry
            if (followCaster) {
                ACTIVE_VFX.entrySet().removeIf(e ->
                        e.getValue().source.equals(player.getUuid()) && e.getValue().skill.id().equals(skill.id()));
            }
            ACTIVE_VFX.put(UUID.randomUUID(), new ActiveVfx(
                    player.getUuid(), player.getServerWorld().getRegistryKey(),
                    lockedCenter, lockedDir, skill, duration, followCaster));
        }
    }

    public static void scheduleProjectile(ServerPlayerEntity player, ArcanaSkill skill,
                                           Vec3d origin, Vec3d direction, int delayTicks) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        if (tuning.projectileRange() <= 0.0f) {
            return;
        }
        Vec3d lockedOrigin = new Vec3d(origin.x, origin.y, origin.z);
        Vec3d lockedDir = direction.normalize();
        UUID projectileId = UUID.randomUUID();
        PROJECTILES.put(projectileId, new ProjectileState(player.getUuid(),
                player.getServerWorld().getRegistryKey(), skill, lockedOrigin, lockedDir,
                tuning.projectileRange(), Math.max(0.15f, tuning.projectileSpeed()), delayTicks));
        if (delayTicks <= 0) {
            sendVfx(player, skill, "projectile_spawn", lockedOrigin, lockedDir, 0.15f, 4, -1, projectileId.getLeastSignificantBits());
        }
    }

    public static void startSerpent(ServerPlayerEntity player, ArcanaSkill skill,
                                    Vec3d origin, Vec3d direction) {
        SkillTuning tuning = SkillRegistry.tuning(skill);
        Vec3d lockedOrigin = new Vec3d(origin.x, origin.y, origin.z);
        Vec3d lockedDir = direction.normalize();
        SERPENTS.put(UUID.randomUUID(), new SerpentState(player.getUuid(),
                player.getServerWorld().getRegistryKey(), skill,
                lockedOrigin, lockedDir,
                tuning.projectileRange(), Math.max(0.2f, tuning.projectileSpeed())));
        sendVfx(player, skill, "projectile_spawn", lockedOrigin, lockedDir,
                Math.max(0.5f, tuning.width()), 4, -1);
    }

    public static void sendVfx(ServerPlayerEntity source, ArcanaSkill skill, String phase,
                               Vec3d position, Vec3d direction, float radius, int durationTicks) {
        int defaultEntityId = CastTargetContext.isPlayerFollowingSkill(skill) && source != null ? source.getId() : -1;
        sendVfx(source, skill, phase, position, direction, radius, durationTicks, defaultEntityId);
    }

    public static void sendVfx(ServerPlayerEntity source, ArcanaSkill skill, String phase,
                               Vec3d position, Vec3d direction, float radius, int durationTicks, int entityId) {
        sendVfx(source, skill, phase, position, direction, radius, durationTicks, entityId,
                source == null ? 0 : source.getUuid().getLeastSignificantBits());
    }

    public static void sendVfx(ServerPlayerEntity source, ArcanaSkill skill, String phase,
                               Vec3d position, Vec3d direction, float radius, int durationTicks, int entityId, long instanceId) {
        if (source == null || source.getServer() == null) {
            return;
        }
        FireVfxPayload payload = new FireVfxPayload(skill.id(), phase, position, direction, radius, durationTicks, entityId, instanceId);
        double maxDist = Math.max(64.0, radius + 48.0);
        double maxDistSq = maxDist * maxDist;
        for (ServerPlayerEntity viewer : source.getServer().getPlayerManager().getPlayerList()) {
            if (viewer.getServerWorld() == source.getServerWorld()
                    && viewer.squaredDistanceTo(position) <= maxDistSq) {
                ServerPlayNetworking.send(viewer, payload);
            }
        }
    }

    private static void tickDelayedAreas(MinecraftServer server) {
        Iterator<Map.Entry<UUID, DelayedArea>> iterator = DELAYED_AREAS.entrySet().iterator();
        while (iterator.hasNext()) {
            DelayedArea delayed = iterator.next().getValue();
            delayed.remainingTicks--;
            ServerPlayerEntity source = server.getPlayerManager().getPlayer(delayed.source);
            ServerWorld world = server.getWorld(delayed.worldKey);
            if (source == null || !source.isAlive() || world == null || source.getServerWorld() != world) {
                iterator.remove();
                continue;
            }
            if (delayed.remainingTicks <= 0) {
                if (delayed.centerDamage == -1 && delayed.edgeDamage == -1) {
                    TICK_ZONES.put(UUID.randomUUID(), new TickZone(source.getUuid(), delayed.worldKey,
                            delayed.skill, delayed.center, delayed.direction, 81, 20, 4, 1.75f, 0));
                    sendVfx(source, delayed.skill, "area_start", delayed.center, delayed.direction,
                            SkillRegistry.tuning(delayed.skill).radius(), 80, -1);
                    FireBlockInteractionPolicy.applyImpact(source, delayed.skill, delayed.center);
                    FireVfx.impact(world, delayed.skill, delayed.center);
                    sendVfx(source, delayed.skill, "impact", delayed.center, delayed.direction,
                            SkillRegistry.tuning(delayed.skill).radius(), 24, -1);
                } else if (delayed.centerDamage > 0 || delayed.edgeDamage > 0) {
                    if ("final_ember".equals(delayed.skill.id().getPath()) && !source.isCreative()) {
                        playerState(source).heat = Math.max(0, playerState(source).heat - delayed.skill.heatCost());
                        sendState(source, false);
                    }
                    FireSkillSupport.aoeFalloff(source, delayed.skill, delayed.center,
                            SkillRegistry.tuning(delayed.skill).radius(),
                            delayed.centerDamage, delayed.edgeDamage, delayed.skill.maxTargets());
                    FireBlockInteractionPolicy.applyImpact(source, delayed.skill, delayed.center);
                    FireVfx.impact(world, delayed.skill, delayed.center);
                    sendVfx(source, delayed.skill, "impact", delayed.center, delayed.direction,
                            SkillRegistry.tuning(delayed.skill).radius(), 26, -1);
                } else {
                    FireSkillEngine.delayedAreaImpact(source, delayed.skill, delayed.center);
                }
                iterator.remove();
            }
        }
    }

    private static void tickTickZones(MinecraftServer server) {
        Iterator<Map.Entry<UUID, TickZone>> iterator = TICK_ZONES.entrySet().iterator();
        while (iterator.hasNext()) {
            TickZone zone = iterator.next().getValue();
            zone.remainingTicks--;
            zone.nextPulse--;
            ServerPlayerEntity source = server.getPlayerManager().getPlayer(zone.source);
            ServerWorld world = server.getWorld(zone.worldKey);
            if (source == null || !source.isAlive() || world == null || source.getServerWorld() != world || zone.remainingTicks < 0) {
                if (source != null && source.getServerWorld() == world) {
                    sendVfx(source, zone.skill, "area_end", zone.center, zone.direction,
                            SkillRegistry.tuning(zone.skill).radius(), 4, -1);
                }
                iterator.remove();
                continue;
            }
            if (zone.nextPulse <= 0 && zone.pulses < zone.maxPulses) {
                FireSkillEngine.tickZonePulse(source, zone.skill, zone.center, zone.damageHearts);
                zone.pulses++;
                zone.nextPulse = zone.interval;
                if (zone.slowAmount > 0) {
                    for (LivingEntity target : FireSkillSupport.inRadius(source, zone.center,
                            SkillRegistry.tuning(zone.skill).radius(), zone.skill.maxTargets())) {
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 15,
                                zone.slowAmount >= 0.3f ? 1 : 0, false, false, true));
                    }
                }
            }
        }
    }

    private static void tickSnares(MinecraftServer server) {
        Iterator<Map.Entry<UUID, SnareTrap>> iterator = SNARES.entrySet().iterator();
        while (iterator.hasNext()) {
            SnareTrap trap = iterator.next().getValue();
            trap.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(trap.owner);
            ServerWorld world = server.getWorld(trap.worldKey);
            if (owner == null || world == null || !owner.isAlive() || owner.getServerWorld() != world || trap.remainingTicks <= 0) {
                iterator.remove();
                continue;
            }
            Box box = new Box(trap.center.x - trap.halfSize, trap.center.y - 0.2, trap.center.z - trap.halfSize,
                    trap.center.x + trap.halfSize, trap.center.y + 2, trap.center.z + trap.halfSize);
            for (net.minecraft.entity.Entity entity : world.getOtherEntities(owner, box,
                    e -> e instanceof LivingEntity living && living.isAlive())) {
                if (entity instanceof LivingEntity living) {
                    if (!com.arcanaworld.skill.SkillGeometry.inSphere(living.getPos().subtract(trap.center), trap.halfSize)) continue;
                    for (LivingEntity caught : FireSkillSupport.inRadius(owner, trap.center, trap.halfSize, trap.skill.maxTargets())) {
                        FireSkillEngine.applyHit(owner, trap.skill, caught, 1.0f, false);
                        caught.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 0, false, false, true));
                    }
                    FireVfx.impact(world, trap.skill, trap.center);
                    sendVfx(owner, trap.skill, "area_end", trap.center, owner.getRotationVec(1.0f), (float) trap.halfSize, 4);
                    sendVfx(owner, trap.skill, "impact", trap.center, owner.getRotationVec(1.0f), (float) trap.halfSize, 22);
                    iterator.remove();
                    break;
                }
            }
        }
    }

    private static void tickCounters(MinecraftServer server) {
        Iterator<Map.Entry<UUID, CounterWindow>> iterator = COUNTERS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, CounterWindow> entry = iterator.next();
            CounterWindow counter = entry.getValue();
            counter.remainingTicks--;
            if (counter.remainingTicks <= 0) {
                UUID playerId = entry.getKey();
                iterator.remove();
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
                if (player != null) {
                    sendState(player, false);
                }
            }
        }
    }

    private static void tickGuards(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Map<Identifier, GuardState>>> outer = GUARDS.entrySet().iterator();
        while (outer.hasNext()) {
            Map.Entry<UUID, Map<Identifier, GuardState>> playerEntry = outer.next();
            UUID playerId = playerEntry.getKey();
            Map<Identifier, GuardState> guardMap = playerEntry.getValue();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
            boolean expiredAny = false;
            boolean shouldPurge = false;

            Iterator<Map.Entry<Identifier, GuardState>> inner = guardMap.entrySet().iterator();
            while (inner.hasNext()) {
                GuardState guard = inner.next().getValue();
                guard.remainingTicks--;
                if (guard.remainingTicks <= 0) {
                    inner.remove();
                    expiredAny = true;
                } else if (guard.remainingTicks % 10 == 0) {
                    shouldPurge = true;
                }
            }
            if (shouldPurge && player != null && player.isAlive()) {
                purgeHarmfulEffects(player);
            }
            if (guardMap.isEmpty()) {
                outer.remove();
            }
            if (expiredAny && player != null) {
                sendState(player, false);
            }
        }
    }

    public static void purgeHarmfulEffects(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        player.extinguish();
        player.setFrozenTicks(0);
        List<net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect>> toRemove = new java.util.ArrayList<>();
        for (StatusEffectInstance inst : player.getStatusEffects()) {
            if (!inst.getEffectType().value().isBeneficial()) {
                toRemove.add(inst.getEffectType());
            }
        }
        for (var effect : toRemove) {
            player.removeStatusEffect(effect);
        }
    }

    private static void tickWeaponBuffs(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Integer>> iterator = WEAPON_BUFFS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            int rem = entry.getValue() - 1;
            if (rem <= 0) {
                UUID playerId = entry.getKey();
                iterator.remove();
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
                if (player != null) {
                    sendState(player, false);
                }
            } else {
                entry.setValue(rem);
            }
        }
    }

    private static void tickMeteors(MinecraftServer server) {
        Iterator<Map.Entry<UUID, MeteorState>> iterator = METEORS.entrySet().iterator();
        while (iterator.hasNext()) {
            MeteorState meteor = iterator.next().getValue();
            meteor.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(meteor.owner);
            ServerWorld world = server.getWorld(meteor.worldKey);
            if (owner == null || world == null || !owner.isAlive() || owner.getServerWorld() != world) {
                iterator.remove();
                continue;
            }
            meteor.currentPos = meteor.currentPos.add(meteor.velocity);
            sendVfx(owner, meteor.skill, "projectile_update", meteor.currentPos,
                    meteor.velocity.normalize(), SkillRegistry.tuning(meteor.skill).radius(), 2);

            if (meteor.remainingTicks <= 0 || meteor.currentPos.y <= meteor.targetGround.y + 0.2) {
                SkillTuning tuning = SkillRegistry.tuning(meteor.skill);
                FireSkillSupport.aoeFalloff(owner, meteor.skill, meteor.targetGround,
                        tuning.radius(), 5.5f, 2.5f, meteor.skill.maxTargets());
                FireBlockInteractionPolicy.applyImpact(owner, meteor.skill, meteor.targetGround);
                FireVfx.impact(world, meteor.skill, meteor.targetGround, meteor.velocity.normalize());
                sendVfx(owner, meteor.skill, "impact", meteor.targetGround,
                        meteor.velocity.normalize(), tuning.radius(), 26);
                iterator.remove();
            }
        }
    }

    private static void tickDashTrails(MinecraftServer server) {
        Iterator<Map.Entry<UUID, DashTrailState>> iterator = DASH_TRAILS.entrySet().iterator();
        while (iterator.hasNext()) {
            DashTrailState trail = iterator.next().getValue();
            trail.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(trail.owner);
            ServerWorld world = server.getWorld(trail.worldKey);
            if (owner == null || world == null || !owner.isAlive() || owner.getServerWorld() != world || trail.remainingTicks <= 0) {
                iterator.remove();
                continue;
            }
            if (trail.remainingTicks % 4 != 0) {
                continue;
            }
            double dist = trail.start.distanceTo(trail.end);
            int samples = Math.max(2, (int) Math.ceil(dist / 0.6));
            for (int i = 0; i <= samples; i++) {
                Vec3d sample = trail.start.lerp(trail.end, i / (double) samples);
                Box box = new Box(sample.x - trail.contactRadius, sample.y - 0.2, sample.z - trail.contactRadius,
                        sample.x + trail.contactRadius, sample.y + 1.8, sample.z + trail.contactRadius);
                for (net.minecraft.entity.Entity entity : world.getOtherEntities(owner, box,
                        e -> e instanceof LivingEntity living && living.isAlive())) {
                    if (!(entity instanceof LivingEntity living) || trail.hitTargets.contains(living.getUuid())) {
                        continue;
                    }
                    trail.hitTargets.add(living.getUuid());
                    FireSkillEngine.applyHit(owner, trail.skill, living, trail.damageHearts, false);
                    sendVfx(owner, trail.skill, "impact", living.getPos().add(0, living.getHeight() * 0.5, 0),
                            trail.end.subtract(trail.start).normalize(), 1.5f, 14, -1);
                }
            }
        }
    }

    private static void tickFirewalls(MinecraftServer server) {
        Iterator<Map.Entry<UUID, FirewallState>> iterator = FIREWALLS.entrySet().iterator();
        while (iterator.hasNext()) {
            FirewallState wall = iterator.next().getValue();
            wall.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(wall.owner);
            ServerWorld world = server.getWorld(wall.worldKey);
            if (owner == null || world == null || !owner.isAlive() || owner.getServerWorld() != world || wall.remainingTicks <= 0) {
                if (owner != null) {
                    sendVfx(owner, wall.skill, "area_end", wall.center, wall.direction, wall.width, 4);
                }
                iterator.remove();
                continue;
            }
            if (wall.remainingTicks % 8 == 0) {
                FireVfx.active(world, wall.skill, wall.center, wall.direction);
                sendVfx(owner, wall.skill, "active", wall.center, wall.direction, wall.width, 6);
            }
            Vec3d forward = new Vec3d(wall.direction.x, 0, wall.direction.z).normalize();
            if (forward.lengthSquared() < 1.0E-4) {
                forward = new Vec3d(0, 0, 1);
            }
            Vec3d side = new Vec3d(-forward.z, 0, forward.x);
            Set<UUID> touching = new HashSet<>();
            Box box = new Box(wall.center.x - wall.width, wall.center.y, wall.center.z - wall.width,
                    wall.center.x + wall.width, wall.center.y + wall.height, wall.center.z + wall.width);
            for (net.minecraft.entity.Entity entity : world.getOtherEntities(owner, box,
                    e -> e instanceof LivingEntity living && living.isAlive())) {
                if (!(entity instanceof LivingEntity living) || living.getUuid().equals(owner.getUuid())) {
                    continue;
                }
                int hits = wall.hitCounts.getOrDefault(living.getUuid(), 0);
                if (hits >= 2) {
                    continue;
                }
                Vec3d offset = living.getPos().subtract(wall.center);
                if (Math.abs(offset.y) > wall.height + living.getHeight()
                        || Math.abs(offset.dotProduct(side)) > wall.width * 0.5 + living.getWidth() * 0.5
                        || Math.abs(offset.dotProduct(forward)) > FireBalance.firewallHalfThickness()) {
                    continue;
                }
                touching.add(living.getUuid());
                if (wall.touching.contains(living.getUuid())) continue;
                wall.hitCounts.put(living.getUuid(), hits + 1);
                FireSkillEngine.applyHit(owner, wall.skill, living, 1.0f, false);
                sendVfx(owner, wall.skill, "impact", living.getPos().add(0, living.getHeight() * 0.5, 0),
                        wall.direction, 1.6f, 12, -1);
            }
            wall.touching.clear();
            wall.touching.addAll(touching);
        }
    }

    private static void tickAfterimages(MinecraftServer server) {
        Iterator<Map.Entry<UUID, AfterimageBurst>> iterator = AFTERIMAGES.entrySet().iterator();
        while (iterator.hasNext()) {
            AfterimageBurst burst = iterator.next().getValue();
            burst.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(burst.owner);
            ServerWorld world = server.getWorld(burst.worldKey);
            if (owner == null || world == null || owner.getServerWorld() != world) {
                iterator.remove();
                continue;
            }
            if (burst.remainingTicks <= 0) {
                FireSkillSupport.aoeFalloff(owner, burst.skill, burst.center, burst.radius,
                        burst.damage, burst.damage * 0.75f, burst.skill.maxTargets());
                FireVfx.impact(world, burst.skill, burst.center);
                sendVfx(owner, burst.skill, "impact", burst.center, burst.direction, burst.radius, 22, -1);
                iterator.remove();
            }
        }
    }

    private static void tickMarks(MinecraftServer server) {
        Iterator<Map.Entry<UUID, MoltenMark>> iterator = MARKS.entrySet().iterator();
        while (iterator.hasNext()) {
            MoltenMark mark = iterator.next().getValue();
            mark.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(mark.owner);
            ServerWorld world = server.getWorld(mark.worldKey);
            LivingEntity target = world == null ? null : findLivingEntity(world, mark.target);
            if (owner == null || target == null || !target.isAlive() || mark.remainingTicks <= 0) {
                if (owner != null && target != null && target.isAlive() && mark.remainingTicks <= 0) {
                    detonateMark(owner, mark, target);
                }
                iterator.remove();
                continue;
            }
            if (mark.remainingTicks % 20 == 0) {
                FireVfx.mark(world, target.getPos(), net.minecraft.particle.ParticleTypes.FLAME);
            }
        }
    }

    private static void detonateMark(ServerPlayerEntity owner, MoltenMark mark, LivingEntity target) {
        FireSkillEngine.applyHit(owner, mark.skill, target, mark.explosionDamage, false);
        grantMarkHeat(owner, mark.skill);
        FireVfx.impact(owner.getServerWorld(), mark.skill, target.getPos());
        sendVfx(owner, mark.skill, "area_end", target.getPos(), owner.getRotationVec(1.0f), 1.2f, 4, target.getId());
        sendVfx(owner, mark.skill, "impact", target.getPos(), owner.getRotationVec(1.0f), 2.8f, 22);
    }

    private static void grantMarkHeat(ServerPlayerEntity player, ArcanaSkill skill) {
        if (!player.isCreative() && skill.heatGain() > 0) {
            playerState(player).heat = Math.min(100, playerState(player).heat + skill.heatGain());
        }
    }

    private static void tickVolleys(MinecraftServer server) {
        Iterator<Map.Entry<UUID, VolleyShot>> iterator = VOLLEYS.entrySet().iterator();
        while (iterator.hasNext()) {
            VolleyShot shot = iterator.next().getValue();
            if (shot.delayTicks > 0) {
                shot.delayTicks--;
                continue;
            }
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(shot.owner);
            if (owner == null || !owner.isAlive() || !owner.getServerWorld().getRegistryKey().equals(shot.worldKey)) {
                iterator.remove();
                continue;
            }
            Vec3d spread = shot.direction.add((shot.spreadIndex - 1) * 0.08, 0, -(shot.spreadIndex - 1) * 0.08).normalize();
            scheduleProjectile(owner, shot.skill, shot.origin, spread, 0);
            iterator.remove();
        }
    }

    private static void tickLawStates(MinecraftServer server) {
        Iterator<Map.Entry<UUID, LawOfFlameState>> iterator = LAW_STATES.entrySet().iterator();
        while (iterator.hasNext()) {
            LawOfFlameState law = iterator.next().getValue();
            law.remainingTicks--;
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(law.owner);
            if (owner == null || !owner.isAlive() || !owner.getServerWorld().getRegistryKey().equals(law.worldKey)) {
                iterator.remove();
                continue;
            }
            if (owner == null || law.remainingTicks <= 0) {
                if (owner != null) {
                    releaseLawOfFlame(owner, law);
                }
                iterator.remove();
            }
        }
    }

    private static void releaseLawOfFlame(ServerPlayerEntity owner, LawOfFlameState law) {
        int heat = playerState(owner).heat;
        float bonus = Math.min(8.0f, heat * 0.08f);
        float total = 2.0f + bonus;
        FireSkillSupport.aoeFalloff(owner, law.skill, law.center, law.tuning.radius(), total, total * 0.7f,
                FireBalance.LAW_OF_FLAME_MAX_TARGETS);
        if (!owner.isCreative()) {
            playerState(owner).heat = 0;
        }
        playerState(owner).startCooldown(law.skill);
        ACTIVE_VFX.entrySet().removeIf(e ->
                e.getValue().source.equals(owner.getUuid()) && e.getValue().skill.id().equals(law.skill.id()));
        sendState(owner, false);
        FireVfx.impact(owner.getServerWorld(), law.skill, law.center);
        FireBlockInteractionPolicy.applyImpact(owner, law.skill, law.center);
        sendVfx(owner, law.skill, "area_end", law.center, owner.getRotationVec(1.0f), law.tuning.radius(), 4, -1);
        sendVfx(owner, law.skill, "impact", law.center, owner.getRotationVec(1.0f), law.tuning.radius(), 28, -1);
    }

    private static void tickProjectiles(MinecraftServer server) {
        Iterator<Map.Entry<UUID, ProjectileState>> iterator = PROJECTILES.entrySet().iterator();
        while (iterator.hasNext()) {
            var projectileEntry = iterator.next();
            ProjectileState projectile = projectileEntry.getValue();
            long projectileId = projectileEntry.getKey().getLeastSignificantBits();
            if (projectile.delayTicks > 0) {
                projectile.delayTicks--;
                continue;
            }
            ServerPlayerEntity source = server.getPlayerManager().getPlayer(projectile.source);
            ServerWorld world = server.getWorld(projectile.worldKey);
            if (source == null || world == null || !source.isAlive() || source.getServerWorld() != world) {
                iterator.remove();
                continue;
            }
            double distance = Math.min(projectile.speed, projectile.remainingRange);
            int steps = Math.max(1, (int) Math.ceil(distance / 0.5));
            boolean hit = false;
            for (int step = 0; step < steps && !hit; step++) {
                Vec3d previous = projectile.position;
                projectile.position = projectile.position.add(projectile.direction.multiply(distance / steps));
                var blockHit = world.raycast(new net.minecraft.world.RaycastContext(previous, projectile.position,
                        net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                        net.minecraft.world.RaycastContext.FluidHandling.NONE, source));
                if (blockHit.getType() != net.minecraft.util.hit.HitResult.Type.MISS) {
                    projectile.position = blockHit.getPos();
                    hit = true;
                    FireVfx.impact(world, projectile.skill, projectile.position);
                    sendVfx(source, projectile.skill, "impact", projectile.position, projectile.direction, 1.3f, 16, -1, projectileId);
                    break;
                }
                Box hitBox = new Box(projectile.position, projectile.position).expand(projectile.precision ? 0.2 : 0.35);
                LivingEntity target = world.getOtherEntities(source, hitBox,
                                entity -> entity instanceof LivingEntity living && living.isAlive())
                        .stream().filter(entity -> entity instanceof LivingEntity)
                        .map(entity -> (LivingEntity) entity).findFirst().orElse(null);
                if (target != null) {
                    FireSkillEngine.projectileHit(source, projectile.skill, target);
                    FireVfx.impact(world, projectile.skill,
                            target.getPos().add(0, target.getHeight() * 0.5, 0));
                    float hitRadius = Math.max(1.5f, SkillRegistry.tuning(projectile.skill).radius());
                    sendVfx(source, projectile.skill, "impact",
                            target.getPos().add(0, target.getHeight() * 0.5, 0), projectile.direction,
                            hitRadius, 16, -1, projectileId);
                    hit = true;
                }
            }
            if (hit) {
                iterator.remove();
                continue;
            }
            projectile.remainingRange -= distance;
            FireVfx.travel(world, projectile.skill, projectile.position, projectile.direction);
            sendVfx(source, projectile.skill, "projectile_update", projectile.position, projectile.direction, 0.12f, 2, -1, projectileId);
            if (projectile.remainingRange <= 0.0f) {
                FireVfx.impact(world, projectile.skill, projectile.position);
                sendVfx(source, projectile.skill, "impact", projectile.position, projectile.direction, 1.1f, 14, -1, projectileId);
                iterator.remove();
            }
        }
    }

    private static void tickSerpents(MinecraftServer server) {
        Iterator<Map.Entry<UUID, SerpentState>> iterator = SERPENTS.entrySet().iterator();
        while (iterator.hasNext()) {
            SerpentState serpent = iterator.next().getValue();
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(serpent.owner);
            ServerWorld world = server.getWorld(serpent.worldKey);
            if (owner == null || world == null || !owner.isAlive() || owner.getServerWorld() != world) {
                iterator.remove();
                continue;
            }
            double distance = Math.min(serpent.speed, serpent.remainingRange);
            int steps = Math.max(1, (int) Math.ceil(distance / 0.4));
            boolean blocked = false;
            for (int step = 0; step < steps && !blocked; step++) {
                Vec3d previous = serpent.position;
                serpent.position = serpent.position.add(serpent.direction.multiply(distance / steps));
                var blockHit = world.raycast(new net.minecraft.world.RaycastContext(previous, serpent.position,
                        net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                        net.minecraft.world.RaycastContext.FluidHandling.NONE, owner));
                if (blockHit.getType() != net.minecraft.util.hit.HitResult.Type.MISS) {
                    serpent.position = blockHit.getPos();
                    blocked = true;
                    break;
                }
                Box hitBox = new Box(serpent.position, serpent.position).expand(serpent.width * 0.5);
                for (net.minecraft.entity.Entity entity : world.getOtherEntities(owner, hitBox,
                        e -> e instanceof LivingEntity living && living.isAlive())) {
                    if (!(entity instanceof LivingEntity target) || serpent.hitTargets.contains(target.getUuid())
                            || serpent.hitTargets.size() >= serpent.maxTargets) {
                        continue;
                    }
                    boolean first = serpent.hitTargets.isEmpty();
                    serpent.hitTargets.add(target.getUuid());
                    FireSkillEngine.serpentHit(owner, serpent.skill, target, first, serpent.direction);
                }
            }
            serpent.remainingRange -= distance;
            sendVfx(owner, serpent.skill, "projectile_update", serpent.position,
                    serpent.direction, serpent.width, 2);
            if (blocked || serpent.remainingRange <= 0 || serpent.hitTargets.size() >= serpent.maxTargets) {
                sendVfx(owner, serpent.skill, "impact", serpent.position,
                        serpent.direction, serpent.width, 28);
                iterator.remove();
            }
        }
    }

    private static void tickActiveVfx(MinecraftServer server) {
        Iterator<Map.Entry<UUID, ActiveVfx>> iterator = ACTIVE_VFX.entrySet().iterator();
        while (iterator.hasNext()) {
            ActiveVfx active = iterator.next().getValue();
            active.remainingTicks--;
            active.pulseTicks--;
            ServerWorld world = server.getWorld(active.worldKey);
            ServerPlayerEntity source = server.getPlayerManager().getPlayer(active.source);
            if (world == null || source == null || source.getServerWorld() != world || active.remainingTicks <= 0) {
                iterator.remove();
                continue;
            }
            if (active.pulseTicks <= 0) {
                if (active.followCaster) {
                    active.center = source.getPos();
                    active.direction = source.getRotationVec(1.0f);
                }
                FireVfx.active(world, active.skill, active.center, active.direction);
                float widthOrRadius = "firewall".equals(active.skill.id().getPath())
                        ? SkillRegistry.tuning(active.skill).width()
                        : SkillRegistry.tuning(active.skill).radius();
                int entityId = active.followCaster ? source.getId() : -1;
                sendVfx(source, active.skill, "active", active.center, active.direction,
                        widthOrRadius, 5, entityId);
                active.pulseTicks = 4;
            }
        }
    }

    private static void tickBurns(MinecraftServer server) {
        Iterator<Map.Entry<UUID, BurnState>> iterator = BURNS.entrySet().iterator();
        while (iterator.hasNext()) {
            BurnState burn = iterator.next().getValue();
            ServerWorld world = server.getWorld(burn.worldKey);
            LivingEntity target = world == null ? null : findLivingEntity(world, burn.target);
            if (target == null || !target.isAlive() || burn.remainingTicks <= 0) {
                iterator.remove();
                continue;
            }
            target.damage(world.getDamageSources().magic(), burn.damageHeartsPerTick * 2.0f);
            world.spawnParticles(net.minecraft.particle.ParticleTypes.FLAME,
                    target.getX(), target.getBodyY(0.5), target.getZ(), 4, 0.25, 0.25, 0.25, 0.01);
            burn.remainingTicks -= 20;
        }
    }

    private static LivingEntity findLivingEntity(ServerWorld world, UUID id) {
        net.minecraft.entity.Entity entity = world.getEntity(id);
        return entity instanceof LivingEntity living ? living : null;
    }

    private static UUID burnKey(UUID source, UUID target) {
        return UUID.nameUUIDFromBytes((source.toString() + ":" + target).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    public static final class PlayerState {
        private int mana = 100;
        private int maxMana = 100;
        int heat;
        private int heatIdleTicks;
        private int waterFlow;
        private int waterFlowIdleTicks;
        private int lastCastHeat;
        private int realmIndex = 0;
        private float cultivationProgress = 0.0f;
        private final SkillLoadout loadout = new SkillLoadout();
        private final Map<Identifier, Integer> cooldowns = new HashMap<>();

        public SkillLoadout loadout() {
            return loadout;
        }

        public int realmIndex() {
            return realmIndex;
        }

        public float cultivationProgress() {
            return cultivationProgress;
        }

        private void tickCooldowns() {
            cooldowns.entrySet().removeIf(entry -> entry.getValue() <= 1);
            cooldowns.replaceAll((ignored, remaining) -> Math.max(0, remaining - 1));
            if (heat > 0) {
                heatIdleTicks++;
                if (heatIdleTicks >= 100 && heatIdleTicks % 20 == 0) {
                    heat = Math.max(0, heat - 5);
                }
            }
            if (waterFlow > 0) {
                waterFlowIdleTicks++;
                if (waterFlowIdleTicks >= 100 && waterFlowIdleTicks % 40 == 0) {
                    waterFlow = Math.max(0, waterFlow - 1);
                }
            }
        }

        private void passiveRegen() {
            if (mana < maxMana) {
                mana = Math.min(maxMana, mana + Math.max(1, Math.round(maxMana * 0.01f)));
            }
        }

        private int cooldownRemaining(Identifier skillId) {
            return cooldowns.getOrDefault(skillId, 0);
        }

        private void startCooldown(ArcanaSkill skill) {
            cooldowns.put(skill.id(), skill.cooldownTicks());
        }
    }

    public static final class GuardState {
        private final ArcanaSkill skill;
        private int remainingTicks;
        private final float damageReduction;
        private final float reflectDamage;
        private int reflectsRemaining;

        private GuardState(ArcanaSkill skill, int remainingTicks, float damageReduction,
                           float reflectDamage, int reflectsRemaining) {
            this.skill = skill;
            this.remainingTicks = remainingTicks;
            this.damageReduction = damageReduction;
            this.reflectDamage = reflectDamage;
            this.reflectsRemaining = reflectsRemaining;
        }

        public ArcanaSkill skill() {
            return skill;
        }

        public float damageReduction() {
            return damageReduction;
        }

        public int reflectsRemaining() {
            return reflectsRemaining;
        }

        public void consumeReflect() {
            reflectsRemaining--;
        }
    }

    public static final class CounterWindow {
        private final ArcanaSkill skill;
        private int remainingTicks;

        private CounterWindow(ArcanaSkill skill, int remainingTicks) {
            this.skill = skill;
            this.remainingTicks = remainingTicks;
        }

        public ArcanaSkill skill() {
            return skill;
        }
    }

    private static final class BurnState {
        private final UUID source;
        private final UUID target;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private int remainingTicks;
        private final float damageHeartsPerTick;
        private final int tier;

        private BurnState(UUID source, UUID target,
                          net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                          int remainingTicks, float damageHeartsPerTick, int tier) {
            this.source = source;
            this.target = target;
            this.worldKey = worldKey;
            this.remainingTicks = remainingTicks;
            this.damageHeartsPerTick = damageHeartsPerTick;
            this.tier = tier;
        }
    }

    private static final class PendingCast {
        private final ArcanaSkill skill;
        private int remainingTicks;
        private final CastTargetContext targetCtx;

        private PendingCast(ArcanaSkill skill, int remainingTicks, CastTargetContext targetCtx) {
            this.skill = skill;
            this.remainingTicks = remainingTicks;
            this.targetCtx = targetCtx;
        }
    }

    private static final class ActiveVfx {
        private final UUID source;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private Vec3d center;
        private Vec3d direction;
        private final ArcanaSkill skill;
        private int remainingTicks;
        private int pulseTicks = 1;
        private final boolean followCaster;

        private ActiveVfx(UUID source, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                          Vec3d center, Vec3d direction, ArcanaSkill skill, int remainingTicks, boolean followCaster) {
            this.source = source;
            this.worldKey = worldKey;
            this.center = center;
            this.direction = direction;
            this.skill = skill;
            this.remainingTicks = remainingTicks;
            this.followCaster = followCaster;
        }
    }

    private static final class ProjectileState {
        private final UUID source;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private Vec3d position;
        private final Vec3d direction;
        private float remainingRange;
        private final float speed;
        private int delayTicks;
        private final boolean precision;

        private ProjectileState(UUID source,
                                net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                                ArcanaSkill skill, Vec3d position, Vec3d direction,
                                float remainingRange, float speed, int delayTicks) {
            this.source = source;
            this.worldKey = worldKey;
            this.skill = skill;
            this.position = position;
            this.direction = direction;
            this.remainingRange = remainingRange;
            this.speed = speed;
            this.delayTicks = delayTicks;
            this.precision = "fire_projectile_precision".equals(skill.behaviorKey());
        }
    }

    private static final class SerpentState {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private Vec3d position;
        private final Vec3d direction;
        private float remainingRange;
        private final float speed;
        private final float width;
        private final int maxTargets;
        private final Set<UUID> hitTargets = new HashSet<>();

        private SerpentState(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                             ArcanaSkill skill, Vec3d position, Vec3d direction,
                             float remainingRange, float speed) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.position = position;
            this.direction = direction;
            this.remainingRange = remainingRange;
            this.speed = speed;
            SkillTuning tuning = SkillRegistry.tuning(skill);
            this.width = Math.max(0.5f, tuning.width());
            this.maxTargets = Math.max(1, skill.maxTargets());
        }
    }

    private static final class DelayedArea {
        private final UUID source;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d center;
        private final Vec3d direction;
        private int remainingTicks;
        private final float centerDamage;
        private final float edgeDamage;

        private DelayedArea(UUID source, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                            ArcanaSkill skill, Vec3d center, Vec3d direction, int remainingTicks,
                            float centerDamage, float edgeDamage) {
            this.source = source;
            this.worldKey = worldKey;
            this.skill = skill;
            this.center = center;
            this.direction = direction;
            this.remainingTicks = remainingTicks;
            this.centerDamage = centerDamage;
            this.edgeDamage = edgeDamage;
        }
    }

    private static final class BreathChannel {
        private final ArcanaSkill skill;
        private int remainingTicks;
        private int nextPulse;
        private int pulses;

        private BreathChannel(ArcanaSkill skill, int remainingTicks, int nextPulse, int pulses) {
            this.skill = skill;
            this.remainingTicks = remainingTicks;
            this.nextPulse = nextPulse;
            this.pulses = pulses;
        }
    }

    private static final class TickZone {
        private final UUID source;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d center;
        private final Vec3d direction;
        private int remainingTicks;
        private int interval;
        private int maxPulses;
        private int pulses;
        private int nextPulse;
        private final float damageHearts;
        private final float slowAmount;

        private TickZone(UUID source, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                         ArcanaSkill skill, Vec3d center, Vec3d direction, int remainingTicks, int interval, int maxPulses,
                         float damageHearts, float slowAmount) {
            this.source = source;
            this.worldKey = worldKey;
            this.skill = skill;
            this.center = center;
            this.direction = direction;
            this.remainingTicks = remainingTicks;
            this.interval = interval;
            this.maxPulses = maxPulses;
            this.nextPulse = interval;
            this.damageHearts = damageHearts;
            this.slowAmount = slowAmount;
        }
    }

    private static final class SnareTrap {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d center;
        private final double halfSize;
        private int remainingTicks;

        private SnareTrap(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                          ArcanaSkill skill, Vec3d center, double halfSize, int remainingTicks) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.center = center;
            this.halfSize = halfSize;
            this.remainingTicks = remainingTicks;
        }
    }

    private static final class FirewallState {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d center;
        private final Vec3d direction;
        private final float width;
        private final float height;
        private int remainingTicks;
        private final Map<UUID, Integer> hitCounts = new HashMap<>();
        private final Set<UUID> touching = new HashSet<>();

        private FirewallState(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                              ArcanaSkill skill, Vec3d center, Vec3d direction, float width, float height,
                              int remainingTicks) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.center = center;
            this.direction = direction;
            this.width = width;
            this.height = height;
            this.remainingTicks = remainingTicks;
        }
    }

    private static final class AfterimageBurst {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d center;
        private final Vec3d direction;
        private int remainingTicks;
        private final float radius;
        private final float damage;

        private AfterimageBurst(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                                ArcanaSkill skill, Vec3d center, Vec3d direction, int remainingTicks, float radius, float damage) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.center = center;
            this.direction = direction;
            this.remainingTicks = remainingTicks;
            this.radius = radius;
            this.damage = damage;
        }
    }

    private static final class MoltenMark {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final UUID target;
        private int remainingTicks;
        private final float explosionDamage;

        private MoltenMark(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                           ArcanaSkill skill, UUID target, int remainingTicks, float explosionDamage) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.target = target;
            this.remainingTicks = remainingTicks;
            this.explosionDamage = explosionDamage;
        }
    }

    private static final class VolleyShot {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d origin;
        private final Vec3d direction;
        private int delayTicks;
        private final int spreadIndex;

        private VolleyShot(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                           ArcanaSkill skill, Vec3d origin, Vec3d direction, int delayTicks, int spreadIndex) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.origin = origin;
            this.direction = direction;
            this.delayTicks = delayTicks;
            this.spreadIndex = spreadIndex;
        }
    }

    private static final class LawOfFlameState {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d center;
        private int remainingTicks;
        private final SkillTuning tuning;

        private LawOfFlameState(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                               ArcanaSkill skill, Vec3d center, int remainingTicks, SkillTuning tuning) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.center = center;
            this.remainingTicks = remainingTicks;
            this.tuning = tuning;
        }
    }

    private static final class DashTrailState {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private final Vec3d start;
        private final Vec3d end;
        private final float damageHearts;
        private final double contactRadius;
        private int remainingTicks;
        private final Set<UUID> hitTargets;

        private DashTrailState(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                               ArcanaSkill skill, Vec3d start, Vec3d end, float damageHearts,
                               double contactRadius, int remainingTicks, Set<UUID> initialHits) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.start = start;
            this.end = end;
            this.damageHearts = damageHearts;
            this.contactRadius = contactRadius;
            this.remainingTicks = remainingTicks;
            this.hitTargets = new HashSet<>(initialHits);
        }
    }

    private static final class MeteorState {
        private final UUID owner;
        private final net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey;
        private final ArcanaSkill skill;
        private Vec3d currentPos;
        private final Vec3d targetGround;
        private final Vec3d velocity;
        private int remainingTicks;

        private MeteorState(UUID owner, net.minecraft.registry.RegistryKey<net.minecraft.world.World> worldKey,
                            ArcanaSkill skill, Vec3d currentPos, Vec3d targetGround,
                            Vec3d velocity, int remainingTicks) {
            this.owner = owner;
            this.worldKey = worldKey;
            this.skill = skill;
            this.currentPos = currentPos;
            this.targetGround = targetGround;
            this.velocity = velocity;
            this.remainingTicks = remainingTicks;
        }
    }
}
