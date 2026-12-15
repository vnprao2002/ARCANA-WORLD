package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.FireBalance;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

/**
 * Server-side, per-skill terrain policy for Fire skills.
 *
 * <p>Default for every skill is {@link Policy#SCORCH_DECAL}: purely visual, client-rendered
 * scorch marks and no block changes. Only skills explicitly listed below may do more.</p>
 *
 * <ul>
 *   <li>{@code canScorch} – client draws a temporary scorch decal (visual only).</li>
 *   <li>{@code magicGroundFire} – client draws temporary magical flames over the area for the
 *       lifetime of the skill's <i>existing</i> damaging zone (no extra damage source).</li>
 *   <li>{@code placeFireBlocks} – may place a handful of real vanilla fire blocks, only on
 *       non-flammable floors, only where the caster may modify the world.</li>
 *   <li>{@code destroyBlocks} – controlled crater (Falling Ember only, config switch).</li>
 * </ul>
 */
public final class FireBlockInteractionPolicy {

    public record Policy(boolean canScorch, boolean magicGroundFire, boolean placeFireBlocks,
                         boolean destroyBlocks, float maxHardness, int maxBlocks) {
        public static final Policy SCORCH_DECAL = new Policy(true, false, false, false, 0f, 0);
        public static final Policy MAGIC_FIRE = new Policy(true, true, false, false, 0f, 0);
        public static final Policy NONE = new Policy(false, false, false, false, 0f, 0);
    }

    private static final Map<String, Policy> POLICIES = new HashMap<>();

    static {
        // Self buffs / shields: no terrain interaction at all.
        POLICIES.put("flame_guard", Policy.NONE);
        POLICIES.put("thermal_edge", Policy.NONE);
        POLICIES.put("inferno_mantle", Policy.NONE);
        POLICIES.put("cinder_reversal", Policy.SCORCH_DECAL);
        // Persistent damaging zones & major AoE impacts: visual magical ground fire + bounded temporary fire blocks.
        POLICIES.put("blazing_burst", new Policy(true, true, true, false, 0f, 3));
        POLICIES.put("inferno_impact", new Policy(true, true, true, false, 0f, 4));
        POLICIES.put("ember_snare", new Policy(true, true, false, false, 0f, 0));
        POLICIES.put("flame_domain", new Policy(true, true, true, false, 0f, 5));
        POLICIES.put("infernal_ring", new Policy(true, true, true, false, 0f, 6));
        POLICIES.put("infernal_prison", new Policy(true, true, true, false, 0f, 6));
        POLICIES.put("solar_core", new Policy(true, true, true, false, 0f, 8));
        POLICIES.put("firewall", new Policy(true, true, true, false, 0f, 5));
        POLICIES.put("thermal_overload", new Policy(true, true, true, false, 0f, 5));
        POLICIES.put("law_of_flame", new Policy(true, true, true, false, 0f, 10));
        POLICIES.put("final_ember", new Policy(true, true, true, false, 0f, 8));
        // Falling Ember: the only skill allowed to destroy terrain (crater + fire blocks).
        POLICIES.put("falling_ember", new Policy(true, true, true, true, 2.0f,
                FireBalance.FALLING_EMBER_MAX_BLOCKS));
    }

    private FireBlockInteractionPolicy() {
    }

    public static Policy policy(ArcanaSkill skill) {
        if (skill == null) {
            return Policy.NONE;
        }
        return POLICIES.getOrDefault(skill.id().getPath(), Policy.SCORCH_DECAL);
    }

    /**
     * Applies terrain effects for a confirmed impact. Returns the number of blocks changed.
     * Only acts when the policy explicitly allows it; everything else is visual-only.
     */
    public static int applyImpact(ServerPlayerEntity caster, ArcanaSkill skill, Vec3d center) {
        Policy policy = policy(skill);
        if (caster == null || (!policy.destroyBlocks() && !policy.placeFireBlocks())) {
            return 0;
        }
        ServerWorld world = caster.getServerWorld();
        if (!caster.canModifyBlocks()) {
            return 0; // adventure / spectator rules
        }
        int changed = 0;
        BlockPos origin = BlockPos.ofFloored(center);
        if (policy.destroyBlocks() && FireBalance.fallingEmberDestroysTerrain) {
            changed += carveCrater(world, caster, origin, FireBalance.FALLING_EMBER_CRATER_RADIUS,
                    policy.maxHardness(), policy.maxBlocks());
        }
        if (policy.placeFireBlocks()) {
            int maxFire = policy.destroyBlocks() ? 4 : Math.max(2, policy.maxBlocks());
            changed += placeCraterFire(world, caster, origin, maxFire);
        }
        return changed;
    }

    /** Bowl-shaped crater: only soft, non-block-entity, modifiable blocks; hard cap on count. */
    private static int carveCrater(ServerWorld world, ServerPlayerEntity caster, BlockPos origin,
                                   float radius, float maxHardness, int maxBlocks) {
        int r = (int) Math.ceil(radius);
        int broken = 0;
        // Iterate from the centre outwards so the cap removes the outer rim first.
        for (int shell = 0; shell <= r && broken < maxBlocks; shell++) {
            for (int dx = -shell; dx <= shell && broken < maxBlocks; dx++) {
                for (int dz = -shell; dz <= shell && broken < maxBlocks; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != shell) {
                        continue;
                    }
                    for (int dy = 1; dy >= -2 && broken < maxBlocks; dy--) {
                        // Bowl: shallower towards the rim.
                        double depth = radius * radius - (dx * dx + dz * dz);
                        if (depth < 0 || dy < -Math.sqrt(depth) * 0.8) {
                            continue;
                        }
                        BlockPos pos = origin.add(dx, dy - 1, dz);
                        if (canBreak(world, caster, pos, maxHardness)) {
                            world.breakBlock(pos, false, caster);
                            broken++;
                        }
                    }
                }
            }
        }
        return broken;
    }

    private static boolean canBreak(ServerWorld world, ServerPlayerEntity caster, BlockPos pos, float maxHardness) {
        if (!world.isChunkLoaded(pos) || !world.canPlayerModifyAt(caster, pos) || world.isOutOfHeightLimit(pos)) {
            return false;
        }
        BlockState state = world.getBlockState(pos);
        if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) {
            return false;
        }
        float hardness = state.getHardness(world, pos);
        return hardness >= 0.0f && hardness <= maxHardness
                && !state.isOf(Blocks.BEDROCK) && !state.isOf(Blocks.BARRIER);
    }

    /** A few short-lived vanilla fire blocks on non-flammable crater floor only (no spread fuel). */
    private static int placeCraterFire(ServerWorld world, ServerPlayerEntity caster, BlockPos origin, int max) {
        int placed = 0;
        int[][] offsets = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
        for (int[] o : offsets) {
            if (placed >= max) {
                break;
            }
            for (int dy = 1; dy >= -3; dy--) {
                BlockPos firePos = origin.add(o[0], dy, o[1]);
                BlockPos floor = firePos.down();
                BlockState floorState = world.getBlockState(floor);
                if (world.getBlockState(firePos).isAir() && floorState.isSideSolidFullSquare(world, floor, net.minecraft.util.math.Direction.UP)) {
                    if (!floorState.isBurnable() && world.canPlayerModifyAt(caster, firePos)
                            && Blocks.FIRE.getDefaultState().canPlaceAt(world, firePos)) {
                        world.setBlockState(firePos, Blocks.FIRE.getDefaultState());
                        placed++;
                    }
                    break;
                }
            }
        }
        return placed;
    }
}
