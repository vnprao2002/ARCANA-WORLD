package com.arcanaworld.combat;

import com.arcanaworld.server.ArcanaServerState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 4-Step Atomic Lifesaving Priority Resolver per Section 6.2 & IMP-015.
 *
 * Priority Chain (Single tick, atomic, exactly ONE trigger):
 * 1. light_last_bastion (Active school == light, 900s ICD) -> Retains player at 10% Max HP.
 * 2. last_stand (Armor infusion, 180s ICD) -> Retains player at 1.0 HP with Resistance.
 * 3. phoenix_rebirth_feather_charm (Item in inventory, 900s ICD) -> Rebirth at 20% HP.
 * 4. Vanilla Totem of Undying.
 *
 * Rules:
 * - 200 ticks (10.0s) immunity lockout between activations prevents secondary procs.
 * - Void damage and /kill bypass lifesaving completely.
 * - Cooldowns and ICDs are tracked based on world.getTime().
 */
public final class LifesavingPriorityResolver {

    public static final int LOCKOUT_TICKS = 200; // 10.0s lockout
    public static final long LIGHT_BASTION_ICD_TICKS = 18_000L; // 900.0s (15 mins)
    public static final long LAST_STAND_ICD_TICKS = 3_600L; // 180.0s (3 mins)
    public static final long PHOENIX_CHARM_ICD_TICKS = 18_000L; // 900.0s (15 mins)

    public enum LifesavingOutcome {
        NONE,
        LIGHT_LAST_BASTION,
        LAST_STAND,
        PHOENIX_CHARM,
        VANILLA_TOTEM
    }

    private static final Map<UUID, Long> LAST_LOCKOUT_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_LIGHT_BASTION_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_LAST_STAND_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_PHOENIX_CHARM_TICK = new ConcurrentHashMap<>();

    private LifesavingPriorityResolver() {
    }

    public static LifesavingOutcome tryResolveFatalDamage(ServerPlayerEntity player, DamageSource source, float damageAmount) {
        if (player == null || player.getServerWorld() == null) {
            return LifesavingOutcome.NONE;
        }

        // 1. Bypass check: Void damage and /kill ignore all lifesaving
        if (isVoidOrKill(source)) {
            return LifesavingOutcome.NONE;
        }

        long currentTick = player.getServerWorld().getTime();
        UUID uuid = player.getUuid();

        // 2. Lockout check: 10.0s lockout prevents multi-proc chaining
        long lastLockout = LAST_LOCKOUT_TICK.getOrDefault(uuid, -1L);
        if (lastLockout >= 0 && (currentTick - lastLockout) < LOCKOUT_TICKS) {
            return LifesavingOutcome.NONE;
        }

        // Step 1: Light School Passive: light_last_bastion (Active school == light, 900s ICD)
        String activeSchool = ArcanaServerState.getActiveSchool(player);
        if ("light".equalsIgnoreCase(activeSchool)) {
            long lastBastion = LAST_LIGHT_BASTION_TICK.getOrDefault(uuid, -LIGHT_BASTION_ICD_TICKS);
            if ((currentTick - lastBastion) >= LIGHT_BASTION_ICD_TICKS) {
                LAST_LIGHT_BASTION_TICK.put(uuid, currentTick);
                LAST_LOCKOUT_TICK.put(uuid, currentTick);

                float survivorHp = Math.max(2.0f, player.getMaxHealth() * 0.10f);
                player.setHealth(survivorHp);
                player.clearStatusEffects();
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 100, 2));

                player.sendMessage(Text.literal("§e✦ [Quang Năng - Pháo Đài Cuối Cùng] đã kích hoạt! Cứu mạng thành công."), false);
                return LifesavingOutcome.LIGHT_LAST_BASTION;
            }
        }

        // Step 2: Armor Infusion: last_stand (180s ICD)
        if (hasLastStandArmor(player)) {
            long lastStand = LAST_LAST_STAND_TICK.getOrDefault(uuid, -LAST_STAND_ICD_TICKS);
            if ((currentTick - lastStand) >= LAST_STAND_ICD_TICKS) {
                LAST_LAST_STAND_TICK.put(uuid, currentTick);
                LAST_LOCKOUT_TICK.put(uuid, currentTick);

                player.setHealth(1.0f);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 100, 3));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 160, 1));

                player.sendMessage(Text.literal("§6✦ [Phụ Gia Giáp - Last Stand] đã kích hoạt! Giữ lại 1 Sinh Lực."), false);
                return LifesavingOutcome.LAST_STAND;
            }
        }

        // Step 3: Phoenix Rebirth Charm: phoenix_rebirth_feather_charm (Inventory item, 900s ICD)
        ItemStack charmStack = findPhoenixCharm(player);
        if (!charmStack.isEmpty()) {
            long lastCharm = LAST_PHOENIX_CHARM_TICK.getOrDefault(uuid, -PHOENIX_CHARM_ICD_TICKS);
            if ((currentTick - lastCharm) >= PHOENIX_CHARM_ICD_TICKS) {
                LAST_PHOENIX_CHARM_TICK.put(uuid, currentTick);
                LAST_LOCKOUT_TICK.put(uuid, currentTick);

                charmStack.decrement(1); // Consume charm
                float survivorHp = Math.max(4.0f, player.getMaxHealth() * 0.20f);
                player.setHealth(survivorHp);
                player.clearStatusEffects();
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 600, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));

                player.sendMessage(Text.literal("§c✦ [Bùa Phượng Hoàng - Tái Sinh] đã kích hoạt! Tro tàn hồi sinh."), false);
                return LifesavingOutcome.PHOENIX_CHARM;
            }
        }

        // Step 4: Vanilla Totem of Undying handled by vanilla code
        return LifesavingOutcome.NONE;
    }

    public static boolean isVoidOrKill(DamageSource source) {
        if (source == null) {
            return false;
        }
        return source.isOf(DamageTypes.OUT_OF_WORLD)
                || source.isOf(DamageTypes.GENERIC_KILL);
    }

    public static long getLightBastionCooldownRemaining(UUID uuid, long currentTick) {
        long last = LAST_LIGHT_BASTION_TICK.getOrDefault(uuid, -LIGHT_BASTION_ICD_TICKS);
        return Math.max(0, LIGHT_BASTION_ICD_TICKS - (currentTick - last));
    }

    public static long getLastStandCooldownRemaining(UUID uuid, long currentTick) {
        long last = LAST_LAST_STAND_TICK.getOrDefault(uuid, -LAST_STAND_ICD_TICKS);
        return Math.max(0, LAST_STAND_ICD_TICKS - (currentTick - last));
    }

    public static long getPhoenixCharmCooldownRemaining(UUID uuid, long currentTick) {
        long last = LAST_PHOENIX_CHARM_TICK.getOrDefault(uuid, -PHOENIX_CHARM_ICD_TICKS);
        return Math.max(0, PHOENIX_CHARM_ICD_TICKS - (currentTick - last));
    }

    public static void clear(UUID uuid) {
        if (uuid != null) {
            LAST_LOCKOUT_TICK.remove(uuid);
            LAST_LIGHT_BASTION_TICK.remove(uuid);
            LAST_LAST_STAND_TICK.remove(uuid);
            LAST_PHOENIX_CHARM_TICK.remove(uuid);
        }
    }

    private static boolean hasLastStandArmor(ServerPlayerEntity player) {
        for (ItemStack armor : player.getArmorItems()) {
            if (armor != null && !armor.isEmpty()) {
                String customName = armor.getName().getString();
                if (customName.contains("Last Stand") || armor.getOrDefault(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.empty()).getString().contains("Last Stand")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static ItemStack findPhoenixCharm(ServerPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack != null && !stack.isEmpty()) {
                String id = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).getPath();
                if (id.contains("phoenix_rebirth_feather_charm") || stack.getName().getString().contains("Phoenix Rebirth")) {
                    return stack;
                }
            }
        }
        return ItemStack.EMPTY;
    }
}
