package com.arcanaworld.combat;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;

/** Shared by any mob/boss/beast AI; never populated from velocity or client packets. */
public final class ServerAttackIntents {
    private record Entry(ServerWorld world, AttackState state) {}
    private static final Map<LivingEntity, Entry> ATTACKS = new WeakHashMap<>();
    private ServerAttackIntents() {}

    private static ServerWorld serverWorld(LivingEntity entity) {
        if (!(entity.getWorld() instanceof ServerWorld world) || !world.getServer().isOnThread())
            throw new IllegalStateException("Attack intents require the server thread");
        return world;
    }

    /** Call when the actual attack starts, not during pursuit/telegraph. */
    public static UUID begin(LivingEntity attacker, LivingEntity target, AttackIntent.Kind kind, long expiresAt) {
        ServerWorld world = serverWorld(attacker);
        if (!attacker.isAlive() || attacker.isRemoved() || !target.isAlive() || target.isRemoved()
                || target.getWorld() != world) throw new IllegalArgumentException("Invalid attack participants");
        Entry entry = ATTACKS.get(attacker);
        if (entry == null || entry.world != world) entry = new Entry(world, new AttackState());
        UUID token = entry.state.begin(target.getUuid(), kind, world.getTime(), expiresAt);
        ATTACKS.put(attacker, entry);
        return token;
    }

    /** AI stop/interrupt/retarget must close its window. Does not alter the attack itself. */
    public static void end(LivingEntity attacker, UUID token) {
        serverWorld(attacker);
        Entry entry = ATTACKS.get(attacker);
        if (entry != null) entry.state.end(token);
    }

    public static AttackIntent active(LivingEntity attacker) {
        ServerWorld world = serverWorld(attacker);
        Entry entry = ATTACKS.get(attacker);
        if (entry == null) return null;
        if (!attacker.isAlive() || attacker.isRemoved() || entry.world != world) {
            ATTACKS.remove(attacker);
            return null;
        }
        return entry.state.active(world.getTime());
    }

    public static void clear() { ATTACKS.clear(); }
}
