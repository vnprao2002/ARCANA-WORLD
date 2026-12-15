package com.arcanaworld.entity;

import com.arcanaworld.item.ArcanaIdCardItem;
import com.arcanaworld.magic.AwakeningNarrativeRegistry;
import com.arcanaworld.server.ArcanaPersistentData;
import com.arcanaworld.server.ArcanaServerState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Official Hunter Association Service NPC (Phase 2 Vertical Slice).
 *
 * Responsibilities:
 * - Spiritual Core Diagnosis (Event B): Conducts crystal attunement to reveal awakened schools.
 * - Formal Guild Registration (Event C): Registers membership, issues Soulbound ID Card, unlocks [H] screen.
 * - Post-Registration 3-Tab Service greeting (Service, Quotas, Vault).
 * - Administrative configuration: type, tier, stationary anchor, roam radius.
 */
public class ArcanaNpcEntity extends PathAwareEntity {

    private String npcType = "registration_official";
    private int tier = 1; // 1: Village, 2: City, 3: Grandmaster
    private boolean stationary = true;
    private double roamRadius = 6.0;
    private BlockPos stationPos = null;

    public ArcanaNpcEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("Association Official"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(2, new LookAroundGoal(this));
        if (!stationary) {
            this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.5));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (stationary && stationPos != null && !getWorld().isClient) {
            // Keep anchored to assigned station
            if (this.squaredDistanceTo(stationPos.getX() + 0.5, stationPos.getY(), stationPos.getZ() + 0.5) > (roamRadius * roamRadius)) {
                this.getNavigation().startMovingTo(stationPos.getX() + 0.5, stationPos.getY(), stationPos.getZ() + 0.5, 0.6);
            }
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }

        if (getWorld().isClient) {
            return ActionResult.SUCCESS;
        }

        if (player instanceof ServerPlayerEntity sPlayer) {
            openNpcGui(sPlayer);
        }

        return ActionResult.SUCCESS;
    }

    public void openNpcGui(ServerPlayerEntity sPlayer) {
        ArcanaPersistentData data = ArcanaPersistentData.get(sPlayer.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(sPlayer.getUuid());

        boolean isDiagnosed = record.diagnosed;
        boolean isRegistered = record.registeredOrganization != null && !record.registeredOrganization.isEmpty();
        List<String> schools = isDiagnosed && record.awakenedSchools != null ? new ArrayList<>(record.awakenedSchools) : java.util.Collections.emptyList();

        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(sPlayer, new com.arcanaworld.network.OpenOrganizationNpcS2CPayload(
                this.getId(),
                this.getNpcType(),
                this.getTier(),
                isDiagnosed,
                isRegistered,
                record.registeredOrganization != null ? record.registeredOrganization : "",
                schools,
                record.idCardSerial != null ? record.idCardSerial : "",
                record.registrationDate != null ? record.registrationDate : ""
        ));
    }

    public String getNpcDisplayName() {
        return switch (npcType) {
            case "diagnosis_master" -> "Diagnosis Master";
            case "guild_greeter" -> "Guild Greeter";
            default -> "Association Official";
        };
    }

    public String getNpcType() {
        return npcType;
    }

    public void setNpcType(String type) {
        this.npcType = (type != null && !type.isBlank()) ? type : "registration_official";
        this.setCustomName(Text.literal(getNpcDisplayName() + " (Tier " + tier + ")"));
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = Math.max(1, Math.min(3, tier));
        this.setCustomName(Text.literal(getNpcDisplayName() + " (Tier " + this.tier + ")"));
    }

    public boolean isStationary() {
        return stationary;
    }

    public void setStationary(boolean stationary) {
        this.stationary = stationary;
        if (stationary && stationPos == null) {
            this.stationPos = this.getBlockPos();
        }
    }

    public double getRoamRadius() {
        return roamRadius;
    }

    public void setRoamRadius(double roamRadius) {
        this.roamRadius = Math.max(1.0, Math.min(64.0, roamRadius));
    }

    public void setStation(BlockPos pos) {
        this.stationPos = pos;
        this.stationary = true;
    }

    public BlockPos getStationPos() {
        return stationPos;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("NpcType", npcType);
        nbt.putInt("NpcTier", tier);
        nbt.putBoolean("Stationary", stationary);
        nbt.putDouble("RoamRadius", roamRadius);
        if (stationPos != null) {
            nbt.putInt("StationX", stationPos.getX());
            nbt.putInt("StationY", stationPos.getY());
            nbt.putInt("StationZ", stationPos.getZ());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("NpcType")) {
            setNpcType(nbt.getString("NpcType"));
        }
        if (nbt.contains("NpcTier")) {
            setTier(nbt.getInt("NpcTier"));
        }
        if (nbt.contains("Stationary")) {
            setStationary(nbt.getBoolean("Stationary"));
        }
        if (nbt.contains("RoamRadius")) {
            setRoamRadius(nbt.getDouble("RoamRadius"));
        }
        if (nbt.contains("StationX") && nbt.contains("StationY") && nbt.contains("StationZ")) {
            this.stationPos = new BlockPos(nbt.getInt("StationX"), nbt.getInt("StationY"), nbt.getInt("StationZ"));
        }
    }
}
