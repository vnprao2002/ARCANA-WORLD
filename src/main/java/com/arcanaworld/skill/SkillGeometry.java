package com.arcanaworld.skill;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Spatial conventions shared by server execution and client previews. */
public final class SkillGeometry {
    private SkillGeometry() {}

    public static Vec3d handOrigin(LivingEntity caster) {
        double yaw = Math.toRadians(caster.getYaw());
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d right = new Vec3d(-forward.z, 0, forward.x);
        double side = caster.getMainArm() == Arm.RIGHT ? 1 : -1;
        return caster.getEyePos().add(0, -Math.min(0.4, caster.getHeight() * 0.25), 0)
                .add(right.multiply(side * 0.32)).add(forward.multiply(0.4));
    }

    public static boolean finite(Vec3d v) {
        return v != null && Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
    }

    public static Vec3d aimPoint(LivingEntity caster, Vec3d look, double range) {
        Vec3d end = caster.getEyePos().add(look.normalize().multiply(range));
        var hit = caster.getWorld().raycast(new RaycastContext(caster.getEyePos(), end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, caster));
        return hit.getType() == HitResult.Type.MISS ? end : hit.getPos();
    }

    public static Vec3d projectileTarget(LivingEntity caster, Vec3d look, double range) {
        Vec3d eye = caster.getEyePos(), end = aimPoint(caster, look, range);
        Vec3d nearest = end;
        double best = eye.squaredDistanceTo(end);
        var bounds = new net.minecraft.util.math.Box(eye, end).expand(1);
        for (var entity : caster.getWorld().getOtherEntities(caster, bounds,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator())) {
            var hit = entity.getBoundingBox().expand(0.1).raycast(eye, end);
            if (hit.isPresent() && eye.squaredDistanceTo(hit.get()) < best) {
                nearest = hit.get();
                best = eye.squaredDistanceTo(nearest);
            }
        }
        return nearest;
    }

    /** Empty means no loaded, collidable ground: never fabricate a platform in midair. */
    public static java.util.Optional<Vec3d> groundTarget(LivingEntity caster, ArcanaSkill skill, Vec3d look) {
        double range = Math.max(1.5, SkillRegistry.tuning(skill).castRange());
        Vec3d aim = aimPoint(caster, look, range);
        var world = caster.getWorld();
        if (!world.isChunkLoaded(net.minecraft.util.math.BlockPos.ofFloored(aim))) return java.util.Optional.empty();
        Vec3d from = aim.add(0, 0.1, 0);
        var hit = world.raycast(new RaycastContext(from, new Vec3d(from.x, world.getBottomY(), from.z),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, caster));
        return hit.getType() == HitResult.Type.MISS ? java.util.Optional.empty()
                : java.util.Optional.of(hit.getPos());
    }

    public static boolean inSphere(Vec3d offset, double radius) {
        return radius > 0 && offset.lengthSquared() <= radius * radius;
    }

    public static boolean inCone(Vec3d offset, Vec3d direction, double length, double width, double allowance) {
        double along = offset.dotProduct(direction);
        if (along < 0 || along > length) return false;
        double perpendicularSquared = Math.max(0, offset.lengthSquared() - along * along);
        double radius = width * 0.5 * along / Math.max(0.1, length) + allowance;
        return perpendicularSquared <= radius * radius;
    }
}
