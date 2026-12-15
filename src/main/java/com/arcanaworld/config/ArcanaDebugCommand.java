package com.arcanaworld.config;

import com.arcanaworld.component.PlayerProgressionData;
import com.arcanaworld.entity.ArcanaEntityRegistry;
import com.arcanaworld.entity.ArcanaNpcEntity;
import com.arcanaworld.item.ArcanaIdCardItem;
import com.arcanaworld.magic.AwakeningNarrativeRegistry;
import com.arcanaworld.profession.PlayerProfessionData;
import com.arcanaworld.server.ArcanaPersistentData;
import com.arcanaworld.server.ArcanaServerState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.Box;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Administrative Debug, Profiling, and Development Toolkit (/arcanadebug).
 * Requires OP permission level 2.
 */
public final class ArcanaDebugCommand {

    private ArcanaDebugCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register(ArcanaDebugCommand::registerCommands);
    }

    public static void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher,
                                         CommandRegistryAccess registryAccess,
                                         CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("arcanadebug")
                .requires(source -> source.hasPermissionLevel(2))

                // Observational & config
                .then(CommandManager.literal("profile").executes(ArcanaDebugCommand::executeProfile))
                .then(CommandManager.literal("resetmetrics").executes(ArcanaDebugCommand::executeResetMetrics))
                .then(CommandManager.literal("reloadconfig").executes(ArcanaDebugCommand::executeReloadConfig))

                // Legacy quick shortcuts
                .then(CommandManager.literal("awaken")
                        .then(CommandManager.argument("school", StringArgumentType.string())
                                .executes(ctx -> executeAwaken(ctx, ctx.getSource().getPlayerOrThrow()))))
                .then(CommandManager.literal("setrealm")
                        .then(CommandManager.argument("realm", IntegerArgumentType.integer(1, 6))
                                .executes(ctx -> executeSetRealm(ctx, ctx.getSource().getPlayerOrThrow()))))

                // 1. Awakening Group
                .then(CommandManager.literal("awakening")
                        .then(CommandManager.literal("reset")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeAwakeningReset(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("roll")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeAwakeningRoll(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("add")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("school", StringArgumentType.string())
                                                .executes(ctx -> executeAwakeningAdd(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("remove")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("school", StringArgumentType.string())
                                                .executes(ctx -> executeAwakeningRemove(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("inspect")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeAwakeningInspect(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("diagnosis")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeAwakeningDiagnosis(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                )

                // 2. Organization Group
                .then(CommandManager.literal("organization")
                        .then(CommandManager.literal("register")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("org", StringArgumentType.string())
                                                .executes(ctx -> executeOrgRegister(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("unregister")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeOrgUnregister(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("inspect")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeOrgInspect(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                )

                // 3. ID Card Group
                .then(CommandManager.literal("id")
                        .then(CommandManager.literal("issue")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeIdIssue(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("revoke")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeIdRevoke(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("inspect")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeIdInspect(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                )

                // 4. NPC Group
                .then(CommandManager.literal("npc")
                        .then(CommandManager.literal("summon")
                                .then(CommandManager.argument("type", StringArgumentType.string())
                                        .executes(ctx -> executeNpcSummon(ctx, StringArgumentType.getString(ctx, "type"), 1))
                                        .then(CommandManager.argument("tier", IntegerArgumentType.integer(1, 3))
                                                .executes(ctx -> executeNpcSummon(ctx, StringArgumentType.getString(ctx, "type"), IntegerArgumentType.getInteger(ctx, "tier"))))))
                        .then(CommandManager.literal("inspect")
                                .executes(ArcanaDebugCommand::executeNpcInspect))
                        .then(CommandManager.literal("setstation")
                                .executes(ArcanaDebugCommand::executeNpcSetStation))
                        .then(CommandManager.literal("setroam")
                                .then(CommandManager.argument("radius", DoubleArgumentType.doubleArg(1.0, 64.0))
                                        .executes(ArcanaDebugCommand::executeNpcSetRoam)))
                        .then(CommandManager.literal("despawn")
                                .executes(ArcanaDebugCommand::executeNpcDespawn))
                )

                // 5. Profession Group
                .then(CommandManager.literal("profession")
                        .then(CommandManager.literal("list")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeProfessionList(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("add")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("profession", StringArgumentType.string())
                                                .then(CommandManager.argument("exp", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> executeProfessionAddExp(ctx, EntityArgumentType.getPlayer(ctx, "player")))))))
                        .then(CommandManager.literal("remove")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("profession", StringArgumentType.string())
                                                .executes(ctx -> executeProfessionRemove(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("settier")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("profession", StringArgumentType.string())
                                                .then(CommandManager.argument("tier", IntegerArgumentType.integer(1, 3))
                                                        .executes(ctx -> executeProfessionSetTier(ctx, EntityArgumentType.getPlayer(ctx, "player")))))))
                        .then(CommandManager.literal("setexp")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("profession", StringArgumentType.string())
                                                .then(CommandManager.argument("exp", IntegerArgumentType.integer(0))
                                                        .executes(ctx -> executeProfessionSetExp(ctx, EntityArgumentType.getPlayer(ctx, "player")))))))
                        .then(CommandManager.literal("inspect")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeProfessionInspect(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                )

                // 6. Progression Group
                .then(CommandManager.literal("progression")
                        .then(CommandManager.literal("setrealm")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("realm", IntegerArgumentType.integer(1, 6))
                                                .executes(ctx -> executeSetRealm(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("setmastery")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.argument("school", StringArgumentType.string())
                                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(0, 1000))
                                                        .executes(ctx -> executeSetMastery(ctx, EntityArgumentType.getPlayer(ctx, "player")))))))
                        .then(CommandManager.literal("resetcooldown")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeResetCooldown(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                        .then(CommandManager.literal("sync")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> executeProgressionSync(ctx, EntityArgumentType.getPlayer(ctx, "player")))))
                )

                // 7. Reset Presets Group (requires confirm argument)
                .then(CommandManager.literal("reset")
                        .then(CommandManager.literal("awakening")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.literal("confirm")
                                                .executes(ctx -> executeAwakeningReset(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("registration")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.literal("confirm")
                                                .executes(ctx -> executeOrgUnregister(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("profession")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.literal("confirm")
                                                .executes(ctx -> executeResetAllProfessions(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                        .then(CommandManager.literal("progression")
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .then(CommandManager.literal("confirm")
                                                .executes(ctx -> executeResetAllProgression(ctx, EntityArgumentType.getPlayer(ctx, "player"))))))
                )
        );
    }

    private static int executeProfile(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        double totalAvg = DebugAndProfilingConfig.getTotalAverageTimeMs();
        double budget = ArcanaServerConfig.getInstance().getTickBudgetMs();

        source.sendFeedback(() -> Text.literal("§6=== Arcana World Profiler Report ==="), false);
        for (DebugAndProfilingConfig.Subsystem sub : DebugAndProfilingConfig.Subsystem.values()) {
            double avg = DebugAndProfilingConfig.getAverageTimeMs(sub);
            double max = DebugAndProfilingConfig.getMaxTimeMs(sub);
            source.sendFeedback(() -> Text.literal(String.format("§e- %s: §favg %.3f ms (max %.3f ms)",
                    sub.getDisplayName(), avg, max)), false);
        }

        String statusColor = totalAvg <= budget ? "§a" : "§c";
        source.sendFeedback(() -> Text.literal(String.format("§6Total Tick Average: %s%.3f ms §7/ Target Benchmark: §b%.2f ms",
                statusColor, totalAvg, budget)), false);
        return 1;
    }

    private static int executeResetMetrics(CommandContext<ServerCommandSource> context) {
        DebugAndProfilingConfig.reset();
        context.getSource().sendFeedback(() -> Text.literal("§aArcana World profiler metrics have been reset."), false);
        return 1;
    }

    private static int executeReloadConfig(CommandContext<ServerCommandSource> context) {
        Path configPath = Paths.get("config", "arcanaworld", "server.json");
        ArcanaServerConfig.load(configPath);
        context.getSource().sendFeedback(() -> Text.literal("§aArcana World server configuration reloaded successfully."), false);
        return 1;
    }

    private static int executeAwaken(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ServerCommandSource source = context.getSource();
        String school = StringArgumentType.getString(context, "school").toLowerCase(Locale.ROOT);
        if (!PlayerProgressionData.CANONICAL_SCHOOLS.contains(school)) {
            source.sendFeedback(() -> Text.literal("§cInvalid school '" + school + "'. Must be one of 17 canonical schools."), false);
            return 0;
        }
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.awakeningRolled = true;
        if (!record.awakenedSchools.contains(school)) {
            record.awakenedSchools.add(school);
        }
        record.activeSchool = school;
        record.diagnosed = true;
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Debug: Awakened & activated school " + school.toUpperCase(Locale.ROOT), 0);
        source.sendFeedback(() -> Text.literal("§aAwakened and set active school for §e" + player.getName().getString() + "§a to: §e" + school), false);
        return 1;
    }

    private static int executeSetRealm(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ServerCommandSource source = context.getSource();
        int realm = IntegerArgumentType.getInteger(context, "realm");
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.realmIndex = switch (realm) {
            case 1 -> 0;
            case 2 -> 3;
            default -> 7;
        };
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Debug: Set Core Realm to " + realm, 0);
        source.sendFeedback(() -> Text.literal("§aSet Core Realm for §e" + player.getName().getString() + "§a to: §e" + realm), false);
        return 1;
    }

    // --- Awakening Group Handlers ---

    private static int executeAwakeningReset(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.awakeningRolled = false;
        record.awakenedSchools.clear();
        record.activeSchool = "";
        record.diagnosed = false;
        record.narrativeHint = "";
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Awakening reset", 0);
        context.getSource().sendFeedback(() -> Text.literal("§aReset awakening state for §e" + player.getName().getString()), false);
        return 1;
    }

    private static int executeAwakeningRoll(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        List<String> rolled = AwakeningNarrativeRegistry.rollAwakenedSchools();
        record.awakenedSchools = new ArrayList<>(rolled);
        record.narrativeHint = AwakeningNarrativeRegistry.generateNarrativeHint(rolled);
        record.awakeningRolled = true;
        record.diagnosed = false; // Remains mysterious until diagnosed
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Awakening rolled", 0);

        player.sendMessage(Text.literal("§8------------------------------------------------"), false);
        player.sendMessage(Text.literal("§6§oA mysterious awakening stirs within your spiritual core..."), false);
        player.sendMessage(Text.literal("§7" + record.narrativeHint), false);
        player.sendMessage(Text.literal("§8------------------------------------------------"), false);

        context.getSource().sendFeedback(() -> Text.literal(String.format("§aRolled %d schools for §e%s§a (masked until diagnosis): §e%s",
                rolled.size(), player.getName().getString(), String.join(", ", rolled))), false);
        return 1;
    }

    private static int executeAwakeningAdd(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String school = StringArgumentType.getString(context, "school").toLowerCase(Locale.ROOT);
        if (!PlayerProgressionData.CANONICAL_SCHOOLS.contains(school)) {
            context.getSource().sendFeedback(() -> Text.literal("§cInvalid school '" + school + "'."), false);
            return 0;
        }
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        if (!record.awakenedSchools.contains(school)) {
            if (record.awakenedSchools.size() >= PlayerProgressionData.MAX_AWAKENED_SCHOOLS) {
                context.getSource().sendFeedback(() -> Text.literal("§cCannot exceed max 5 awakened schools."), false);
                return 0;
            }
            record.awakenedSchools.add(school);
            data.putRecord(player.getUuid(), record);
            ArcanaServerState.sendProgressionSync(player, true, "Added school " + school, 0);
            context.getSource().sendFeedback(() -> Text.literal("§aAdded school §e" + school + "§a to §e" + player.getName().getString()), false);
        } else {
            context.getSource().sendFeedback(() -> Text.literal("§ePlayer already has awakened school " + school), false);
        }
        return 1;
    }

    private static int executeAwakeningRemove(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String school = StringArgumentType.getString(context, "school").toLowerCase(Locale.ROOT);
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        if (record.awakenedSchools.remove(school)) {
            if (school.equalsIgnoreCase(record.activeSchool)) {
                record.activeSchool = record.awakenedSchools.isEmpty() ? "" : record.awakenedSchools.get(0);
            }
            data.putRecord(player.getUuid(), record);
            ArcanaServerState.sendProgressionSync(player, true, "Removed school " + school, 0);
            context.getSource().sendFeedback(() -> Text.literal("§aRemoved school §e" + school + "§a from §e" + player.getName().getString()), false);
        } else {
            context.getSource().sendFeedback(() -> Text.literal("§eSchool " + school + " not found on player."), false);
        }
        return 1;
    }

    private static int executeAwakeningInspect(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        ServerCommandSource source = context.getSource();
        source.sendFeedback(() -> Text.literal("§6=== Awakening Inspection: " + player.getName().getString() + " ==="), false);
        source.sendFeedback(() -> Text.literal("§7Rolled: §f" + record.awakeningRolled), false);
        source.sendFeedback(() -> Text.literal("§7Diagnosed: §f" + record.diagnosed), false);
        source.sendFeedback(() -> Text.literal("§7Active School: §b" + (record.activeSchool.isEmpty() ? "None" : record.activeSchool)), false);
        source.sendFeedback(() -> Text.literal("§7Awakened Schools (" + record.awakenedSchools.size() + "): §e" + String.join(", ", record.awakenedSchools)), false);
        source.sendFeedback(() -> Text.literal("§7Narrative Hint: §o\"" + record.narrativeHint + "\""), false);
        return 1;
    }

    private static int executeAwakeningDiagnosis(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.diagnosed = true;
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Admin diagnosed", 0);
        context.getSource().sendFeedback(() -> Text.literal("§aSet diagnosed = true for §e" + player.getName().getString() + "§a (affinities unmasked)"), false);
        return 1;
    }

    // --- Organization Group Handlers ---

    private static int executeOrgRegister(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String org = StringArgumentType.getString(context, "org");
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.registeredOrganization = org;
        record.registrationDate = LocalDate.now().toString();
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Registered to " + org, 0);
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aRegistered §e%s§a to organization: §b%s", player.getName().getString(), org)), false);
        return 1;
    }

    private static int executeOrgUnregister(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.registeredOrganization = "";
        record.registrationDate = "";
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Unregistered", 0);
        context.getSource().sendFeedback(() -> Text.literal("§aUnregistered §e" + player.getName().getString() + "§a from organization."), false);
        return 1;
    }

    private static int executeOrgInspect(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        ServerCommandSource source = context.getSource();
        source.sendFeedback(() -> Text.literal("§6=== Organization Inspection: " + player.getName().getString() + " ==="), false);
        source.sendFeedback(() -> Text.literal("§7Organization: §b" + (record.registeredOrganization.isEmpty() ? "UNREGISTERED" : record.registeredOrganization)), false);
        source.sendFeedback(() -> Text.literal("§7Registration Date: §f" + (record.registrationDate.isEmpty() ? "None" : record.registrationDate)), false);
        source.sendFeedback(() -> Text.literal("§7ID Card Issued: §f" + record.idCardIssued), false);
        source.sendFeedback(() -> Text.literal("§7ID Serial: §e" + (record.idCardSerial.isEmpty() ? "None" : record.idCardSerial)), false);
        return 1;
    }

    // --- ID Card Group Handlers ---

    private static int executeIdIssue(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.idCardIssued = true;
        if (record.idCardSerial == null || record.idCardSerial.isEmpty()) {
            String pName = player.getName().getString();
            String prefix = pName.length() >= 3 ? pName.substring(0, 3).toUpperCase(Locale.ROOT) : "ARC";
            record.idCardSerial = "AW-" + (1000 + new Random().nextInt(9000)) + "-" + prefix;
        }
        if (record.registrationDate == null || record.registrationDate.isEmpty()) {
            record.registrationDate = LocalDate.now().toString();
        }
        data.putRecord(player.getUuid(), record);

        ItemStack card = ArcanaIdCardItem.createCard(player.getName().getString(),
                record.registeredOrganization.isEmpty() ? "Hunter Association" : record.registeredOrganization,
                record.idCardSerial, record.registrationDate, "Rank F Initiate");
        if (!player.getInventory().insertStack(card)) {
            player.dropItem(card, false);
        }
        context.getSource().sendFeedback(() -> Text.literal("§aIssued Soulbound ID Card (" + record.idCardSerial + ") to §e" + player.getName().getString()), false);
        return 1;
    }

    private static int executeIdRevoke(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.idCardIssued = false;
        record.idCardSerial = "";
        data.putRecord(player.getUuid(), record);

        // Remove from inventory
        int removed = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (!s.isEmpty() && s.getItem() instanceof ArcanaIdCardItem) {
                player.getInventory().setStack(i, ItemStack.EMPTY);
                removed++;
            }
        }
        int finalRemoved = removed;
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aRevoked ID Card for §e%s§a (cleared %d items from inventory)", player.getName().getString(), finalRemoved)), false);
        return 1;
    }

    private static int executeIdInspect(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        return executeOrgInspect(context, player);
    }

    // --- NPC Group Handlers ---

    private static int executeNpcSummon(CommandContext<ServerCommandSource> context, String type, int tier) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaNpcEntity npc = new ArcanaNpcEntity(ArcanaEntityRegistry.ARCANA_NPC, player.getServerWorld());
        npc.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), player.getYaw(), 0.0f);
        npc.setNpcType(type);
        npc.setTier(tier);
        npc.setStation(player.getBlockPos());
        player.getServerWorld().spawnEntity(npc);
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aSummoned %s (Tier %d) at your location.", npc.getNpcDisplayName(), tier)), false);
        return 1;
    }

    private static ArcanaNpcEntity findNearbyNpc(ServerPlayerEntity player) {
        Box box = new Box(player.getBlockPos()).expand(10.0);
        List<ArcanaNpcEntity> npcs = player.getServerWorld().getEntitiesByType(TypeFilter.instanceOf(ArcanaNpcEntity.class), box, e -> true);
        return npcs.isEmpty() ? null : npcs.get(0);
    }

    private static int executeNpcInspect(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaNpcEntity npc = findNearbyNpc(player);
        if (npc == null) {
            context.getSource().sendFeedback(() -> Text.literal("§cNo Arcana NPC found within 10 blocks."), false);
            return 0;
        }
        context.getSource().sendFeedback(() -> Text.literal("§6=== Nearby NPC Inspection ==="), false);
        context.getSource().sendFeedback(() -> Text.literal("§7Type: §e" + npc.getNpcType() + " (" + npc.getNpcDisplayName() + ")"), false);
        context.getSource().sendFeedback(() -> Text.literal("§7Tier: §a" + npc.getTier()), false);
        context.getSource().sendFeedback(() -> Text.literal("§7Stationary: §f" + npc.isStationary()), false);
        context.getSource().sendFeedback(() -> Text.literal("§7Roam Radius: §f" + npc.getRoamRadius()), false);
        context.getSource().sendFeedback(() -> Text.literal("§7Station Pos: §f" + (npc.getStationPos() != null ? npc.getStationPos().toShortString() : "None")), false);
        return 1;
    }

    private static int executeNpcSetStation(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaNpcEntity npc = findNearbyNpc(player);
        if (npc == null) {
            context.getSource().sendFeedback(() -> Text.literal("§cNo Arcana NPC found within 10 blocks."), false);
            return 0;
        }
        npc.setStation(player.getBlockPos());
        context.getSource().sendFeedback(() -> Text.literal("§aStation anchor set to: " + player.getBlockPos().toShortString()), false);
        return 1;
    }

    private static int executeNpcSetRoam(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaNpcEntity npc = findNearbyNpc(player);
        if (npc == null) {
            context.getSource().sendFeedback(() -> Text.literal("§cNo Arcana NPC found within 10 blocks."), false);
            return 0;
        }
        double radius = DoubleArgumentType.getDouble(context, "radius");
        npc.setRoamRadius(radius);
        npc.setStationary(false);
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aSet NPC roam radius to: %.1f", radius)), false);
        return 1;
    }

    private static int executeNpcDespawn(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaNpcEntity npc = findNearbyNpc(player);
        if (npc == null) {
            context.getSource().sendFeedback(() -> Text.literal("§cNo Arcana NPC found within 10 blocks."), false);
            return 0;
        }
        npc.discard();
        context.getSource().sendFeedback(() -> Text.literal("§aDespawned nearby Arcana NPC."), false);
        return 1;
    }

    // --- Profession Group Handlers ---

    private static int executeProfessionList(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        PlayerProfessionData profData = new PlayerProfessionData();
        profData.load(record.professionLevels, record.professionExp);

        ServerCommandSource source = context.getSource();
        source.sendFeedback(() -> Text.literal("§6=== Profession Stats: " + player.getName().getString() + " ==="), false);
        for (String prof : PlayerProfessionData.CANONICAL_PROFESSIONS) {
            int lvl = profData.getLevel(prof);
            long curExp = profData.getExp(prof);
            long reqExp = PlayerProfessionData.getRequiredExpForNextLevel(lvl);
            int tier = profData.getTier(prof);
            String tierName = PlayerProfessionData.getTierDisplayName(tier);
            source.sendFeedback(() -> Text.literal(String.format("§e- %s: §fLv %d §7(%s) §b[%d / %d EXP]",
                    prof, lvl, tierName, curExp, reqExp)), false);
        }
        return 1;
    }

    private static int executeProfessionAddExp(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String profession = StringArgumentType.getString(context, "profession").toLowerCase(Locale.ROOT);
        int expAmount = IntegerArgumentType.getInteger(context, "exp");
        if (!PlayerProfessionData.CANONICAL_PROFESSIONS.contains(profession)) {
            context.getSource().sendFeedback(() -> Text.literal("§cInvalid profession '" + profession + "'."), false);
            return 0;
        }
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        PlayerProfessionData profData = new PlayerProfessionData();
        profData.load(record.professionLevels, record.professionExp);
        profData.addExp(profession, expAmount);
        record.professionLevels.putAll(profData.getAllLevels());
        record.professionExp.putAll(profData.getAllExp());
        data.putRecord(player.getUuid(), record);

        context.getSource().sendFeedback(() -> Text.literal(String.format("§aAdded %d EXP to %s for §e%s§a (Now Lv %d)",
                expAmount, profession, player.getName().getString(), profData.getLevel(profession))), false);
        return 1;
    }

    private static int executeProfessionRemove(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String profession = StringArgumentType.getString(context, "profession").toLowerCase(Locale.ROOT);
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.professionLevels.put(profession, 1);
        record.professionExp.put(profession, 0L);
        data.putRecord(player.getUuid(), record);
        context.getSource().sendFeedback(() -> Text.literal("§aReset " + profession + " to Lv 1 (0 EXP) for §e" + player.getName().getString()), false);
        return 1;
    }

    private static int executeProfessionSetTier(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String profession = StringArgumentType.getString(context, "profession").toLowerCase(Locale.ROOT);
        int tier = IntegerArgumentType.getInteger(context, "tier");
        if (!PlayerProfessionData.CANONICAL_PROFESSIONS.contains(profession)) {
            context.getSource().sendFeedback(() -> Text.literal("§cInvalid profession '" + profession + "'."), false);
            return 0;
        }
        int targetLvl = switch (tier) {
            case 1 -> 1;
            case 2 -> 31;
            default -> 71;
        };
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.professionLevels.put(profession, targetLvl);
        record.professionExp.put(profession, 0L);
        data.putRecord(player.getUuid(), record);
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aSet %s for §e%s§a to Tier %d (Lv %d)",
                profession, player.getName().getString(), tier, targetLvl)), false);
        return 1;
    }

    private static int executeProfessionSetExp(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String profession = StringArgumentType.getString(context, "profession").toLowerCase(Locale.ROOT);
        int exp = IntegerArgumentType.getInteger(context, "exp");
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.professionExp.put(profession, (long) exp);
        data.putRecord(player.getUuid(), record);
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aSet %s EXP for §e%s§a to: %d",
                profession, player.getName().getString(), exp)), false);
        return 1;
    }

    private static int executeProfessionInspect(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        return executeProfessionList(context, player);
    }

    // --- Progression Group Handlers ---

    private static int executeSetMastery(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        String school = StringArgumentType.getString(context, "school").toLowerCase(Locale.ROOT);
        int amount = IntegerArgumentType.getInteger(context, "amount");
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        data.putRecord(player.getUuid(), record);
        ArcanaServerState.sendProgressionSync(player, true, "Mastery set to " + amount, 0);
        context.getSource().sendFeedback(() -> Text.literal(String.format("§aSet mastery of %s to %d for §e%s",
                school, amount, player.getName().getString())), false);
        return 1;
    }

    private static int executeResetCooldown(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaServerState.sendProgressionSync(player, true, "Cooldown reset", 0);
        context.getSource().sendFeedback(() -> Text.literal("§aProgression switch cooldown reset for §e" + player.getName().getString()), false);
        return 1;
    }

    private static int executeProgressionSync(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaServerState.sendProgressionSync(player, true, "Manual sync", 0);
        context.getSource().sendFeedback(() -> Text.literal("§aForced progression synchronization to §e" + player.getName().getString()), false);
        return 1;
    }

    // --- Reset Presets Handlers ---

    private static int executeResetAllProfessions(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        ArcanaPersistentData data = ArcanaPersistentData.get(player.getServer());
        ArcanaPersistentData.SavedPlayerRecord record = data.getOrCreateRecord(player.getUuid());
        record.professionLevels.clear();
        record.professionExp.clear();
        data.putRecord(player.getUuid(), record);
        context.getSource().sendFeedback(() -> Text.literal("§a[CONFIRMED] All 4 professions reset to Lv 1 (0 EXP) for §e" + player.getName().getString()), false);
        return 1;
    }

    private static int executeResetAllProgression(CommandContext<ServerCommandSource> context, ServerPlayerEntity player) {
        executeAwakeningReset(context, player);
        executeOrgUnregister(context, player);
        executeIdRevoke(context, player);
        executeResetAllProfessions(context, player);
        context.getSource().sendFeedback(() -> Text.literal("§a[CONFIRMED] Full player progression reset completed for §e" + player.getName().getString()), false);
        return 1;
    }
}
