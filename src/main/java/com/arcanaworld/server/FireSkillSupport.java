package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/** Shared targeting, dash and AoE helpers for Fire skills. */
public final class FireSkillSupport {
    private FireSkillSupport() {
    }

    public static Vec3d horizontalFacing(ServerPlayerEntity player) {
        Vec3d look = player.getRotationVec(1.0f);
        Vec3d flat = new Vec3d(look.x, 0, look.z);
        if (flat.lengthSquared() < 1.0E-4) {
            return new Vec3d(0, 0, 1);
        }
        return flat.normalize();
    }

    /** Movement input on XZ, else camera facing on XZ. */
    public static Vec3d dashDirection(ServerPlayerEntity player) {
        return horizontalFacing(player);
    }

    public record DashResult(Vec3d start, Vec3d end, Vec3d direction, double traveled) {
    }

    public static DashResult dash(ServerPlayerEntity player, double distance, Vec3d direction) {
        ServerWorld world = player.getServerWorld();
        Vec3d start = player.getPos();
        Vec3d dir = new Vec3d(direction.x, 0, direction.z);
        if (dir.lengthSquared() < 1.0E-4) {
            dir = horizontalFacing(player);
        } else {
            dir = dir.normalize();
        }
        Vec3d reached = start;
        int steps = Math.max(1, (int) Math.ceil(distance / 0.2));
        for (int step = 1; step <= steps; step++) {
            double t = distance * step / (double) steps;
            Vec3d candidate = start.add(dir.multiply(t));
            Box box = player.getDimensions(player.getPose()).getBoxAt(candidate.x, candidate.y, candidate.z);
            if (!world.isSpaceEmpty(player, box)) {
                // Try stepping up 0.6m for stairs/slabs/gentle elevation changes
                Box stepBox = player.getDimensions(player.getPose()).getBoxAt(candidate.x, candidate.y + 0.6, candidate.z);
                if (world.isSpaceEmpty(player, stepBox)) {
                    candidate = candidate.add(0, 0.6, 0);
                } else {
                    // Impassable obstacle/wall
                    break;
                }
            }
            reached = candidate;
        }
        return new DashResult(start, reached, dir, start.distanceTo(reached));
    }

    public static void applyDash(ServerPlayerEntity player, DashResult dash) {
        if (dash.traveled() < 0.05) {
            return;
        }
        player.teleport(player.getServerWorld(), dash.end().x, dash.end().y, dash.end().z,
                player.getYaw(), player.getPitch());
        player.setVelocity(dash.direction().multiply(0.35));
        player.velocityModified = true;
    }

    public static Set<UUID> contactAlongDash(ServerPlayerEntity player, ArcanaSkill skill, DashResult dash,
                                             float damageHearts, double contactRadius) {
        Set<UUID> hit = new HashSet<>();
        if (damageHearts <= 0) {
            return hit;
        }
        ServerWorld world = player.getServerWorld();
        int samples = Math.max(2, (int) Math.ceil(dash.traveled() / 0.5));
        for (int i = 0; i <= samples; i++) {
            double t = i / (double) samples;
            Vec3d sample = dash.start().lerp(dash.end(), t);
            Box box = new Box(sample.x - contactRadius, sample.y, sample.z - contactRadius,
                    sample.x + contactRadius, sample.y + player.getHeight(), sample.z + contactRadius);
            for (net.minecraft.entity.Entity entity : world.getOtherEntities(player, box,
                    e -> e instanceof LivingEntity living && living.isAlive())) {
                if (!(entity instanceof LivingEntity living) || hit.contains(living.getUuid())) {
                    continue;
                }
                hit.add(living.getUuid());
                FireSkillEngine.applyHit(player, skill, living, damageHearts, false);
                ArcanaServerState.sendVfx(player, skill, "impact",
                        living.getPos().add(0, living.getHeight() * 0.5, 0),
                        dash.direction(), 1.5f, 14, -1);
            }
        }
        return hit;
    }

    public static Vec3d pointInFront(ServerPlayerEntity player, Vec3d direction, double distance) {
        Vec3d eye = player.getEyePos();
        Vec3d flat = new Vec3d(direction.x, 0, direction.z);
        if (flat.lengthSquared() < 1.0E-4) {
            flat = horizontalFacing(player);
        } else {
            flat = flat.normalize();
        }
        return new Vec3d(eye.x + flat.x * distance, player.getY(), eye.z + flat.z * distance);
    }

    public static Vec3d groundPoint(ServerPlayerEntity player, Vec3d direction, double distance) {
        Vec3d point = pointInFront(player, direction, distance);
        return snapToFloor(player.getServerWorld(), point);
    }

    public static Vec3d snapToFloor(ServerWorld world, Vec3d point) {
        if (world == null) {
            return point;
        }
        BlockPos base = BlockPos.ofFloored(point);
        for (int offset = -2; base.getY() - offset >= world.getBottomY(); offset++) {
            BlockPos floor = base.down(offset);
            if (!world.getBlockState(floor).isAir()
                    && world.getBlockState(floor.up()).isAir()) {
                return new Vec3d(point.x, floor.getY() + 1.0, point.z);
            }
        }
        return point;
    }

    /**
     * Computes the authoritative world-space target position for a skill at the moment of cast confirmation.
     * If a client-previewed target position is provided and lies within valid cast range, it is validated
     * and snapped to the floor; otherwise the server calculates it from the caster's origin and look vector.
     */
    public static CastTargetContext captureTargetContext(ServerPlayerEntity player, ArcanaSkill skill,
                                                         Vec3d lookVec, Vec3d moveVec,
                                                         boolean hasClientTarget, Vec3d clientTarget) {
        Vec3d castOrigin = new Vec3d(player.getX(), player.getY(), player.getZ());
        Vec3d castEyeOrigin = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
        Vec3d effectiveLook = (!com.arcanaworld.skill.SkillGeometry.finite(lookVec) || lookVec.lengthSquared() < 0.01)
                ? player.getRotationVec(1.0f).normalize()
                : lookVec.normalize();
        Vec3d effectiveMove = (!com.arcanaworld.skill.SkillGeometry.finite(moveVec) || moveVec.lengthSquared() < 0.01)
                ? horizontalFacing(player)
                : moveVec.normalize();

        SkillTuning tuning = SkillRegistry.tuning(skill);
        // Client coordinates are previews only. Re-resolve aim and ground on the server.
        Vec3d confirmedTarget = CastTargetContext.isGroundTargetedSkill(skill)
                ? com.arcanaworld.skill.SkillGeometry.groundTarget(player, skill, effectiveLook).orElse(null)
                : com.arcanaworld.skill.SkillGeometry.projectileTarget(player, effectiveLook,
                        Math.max(tuning.castRange(), tuning.projectileRange()));
        return new CastTargetContext(
                player.getServerWorld().getRegistryKey(),
                castOrigin,
                castEyeOrigin,
                confirmedTarget,
                effectiveLook,
                effectiveMove
        );
    }

    public static List<LivingEntity> inRadius(ServerPlayerEntity player, Vec3d center, double radius,
                                            int maxTargets) {
        ServerWorld world = player.getServerWorld();
        Box box = new Box(center.x - radius, center.y - radius, center.z - radius,
                center.x + radius, center.y + radius, center.z + radius);
        return world.getOtherEntities(player, box, e -> e instanceof LivingEntity living && living.isAlive())
                .stream()
                .map(e -> (LivingEntity) e)
                .sorted(Comparator.comparingDouble(e -> e.squaredDistanceTo(center)))
                .limit(Math.max(1, maxTargets))
                .toList();
    }

    public static void aoeFalloff(ServerPlayerEntity player, ArcanaSkill skill, Vec3d center,
                                  double radius, float centerHearts, float edgeHearts, int maxTargets) {
        for (LivingEntity target : inRadius(player, center, radius, maxTargets)) {
            double dist = target.getPos().distanceTo(center);
            float t = radius <= 0 ? 0 : (float) Math.min(1.0, dist / radius);
            float damage = centerHearts + (edgeHearts - centerHearts) * t;
            FireSkillEngine.applyHit(player, skill, target, damage, false);
        }
    }

    public static List<LivingEntity> inCone(ServerPlayerEntity player, Vec3d origin, Vec3d direction,
                                            double length, double maxWidth, int maxTargets) {
        Vec3d dir = direction.normalize();
        Vec3d side = new Vec3d(-dir.z, 0, dir.x).normalize();
        Predicate<LivingEntity> predicate = entity -> {
            Vec3d offset = entity.getEyePos().subtract(origin);
            double along = offset.dotProduct(dir);
            if (along < 0 || along > length) {
                return false;
            }
            return com.arcanaworld.skill.SkillGeometry.inCone(offset, dir, length, maxWidth, entity.getWidth() * 0.5)
                    && player.getServerWorld().raycast(new net.minecraft.world.RaycastContext(origin, entity.getEyePos(),
                    net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                    net.minecraft.world.RaycastContext.FluidHandling.NONE, player)).getType()
                    == net.minecraft.util.hit.HitResult.Type.MISS;        };
        return findTargets(player, origin, length + 1, predicate, maxTargets);
    }

    public static List<LivingEntity> alongLine(ServerPlayerEntity player, Vec3d origin, Vec3d direction,
                                               double length, double width, int maxTargets) {
        Vec3d dir = direction.normalize();
        List<LivingEntity> found = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        int steps = Math.max(1, (int) Math.ceil(length / 0.75));
        for (int i = 0; i <= steps; i++) {
            Vec3d sample = origin.add(dir.multiply(length * i / (double) steps));
            Box box = new Box(sample.x - width * 0.5, sample.y - 1, sample.z - width * 0.5,
                    sample.x + width * 0.5, sample.y + 2, sample.z + width * 0.5);
            for (net.minecraft.entity.Entity entity : player.getServerWorld().getOtherEntities(player, box,
                    e -> e instanceof LivingEntity living && living.isAlive())) {
                if (entity instanceof LivingEntity living && seen.add(living.getUuid())) {
                    found.add(living);
                }
            }
        }
        return found.stream().limit(maxTargets).toList();
    }

    private static List<LivingEntity> findTargets(ServerPlayerEntity player, Vec3d origin, double range,
                                                  Predicate<LivingEntity> predicate, int maxTargets) {
        Box box = player.getBoundingBox().expand(range);
        return player.getServerWorld().getOtherEntities(player, box,
                        e -> e instanceof LivingEntity living && living.isAlive())
                .stream()
                .map(e -> (LivingEntity) e)
                .filter(predicate)
                .sorted(Comparator.comparingDouble(e -> e.squaredDistanceTo(origin)))
                .limit(Math.max(1, maxTargets))
                .toList();
    }
}
