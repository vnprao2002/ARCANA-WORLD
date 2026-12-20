package com.arcanaworld.training;

import com.arcanaworld.entities.ArcanaNpcEntity;
import com.arcanaworld.player.ArcanaServer;
import java.util.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import static net.minecraft.server.command.CommandManager.literal;
import static net.minecraft.server.command.CommandManager.argument;
import static com.mojang.brigadier.arguments.StringArgumentType.word;
import static com.mojang.brigadier.arguments.StringArgumentType.getString;

/** Server validates the same official, proximity and live interaction for every submitted action. */
public final class OfficialInteraction {
    private record Dialog(UUID official,net.minecraft.registry.RegistryKey<net.minecraft.world.World> world){}
    private static final Map<UUID,Dialog> DIALOGS=new HashMap<>();
    private OfficialInteraction(){}
    public static boolean enabled(){return Boolean.getBoolean("arcanaworld.developmentTraining");}
    public static void register(){
        ServerLifecycleEvents.SERVER_STOPPED.register(server->DIALOGS.clear());
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->DIALOGS.remove(handler.player.getUuid()));
        CommandRegistrationCallback.EVENT.register((dispatcher,access,environment)->dispatcher.register(literal("arcana_training")
            .then(literal("start").executes(context->act(context.getSource().getPlayerOrThrow(),false)))
            .then(literal("cancel").executes(context->act(context.getSource().getPlayerOrThrow(),true)))
            .then(literal("nature").then(argument("receipt",word()).then(argument("school",word()).executes(context->{
                var player=context.getSource().getPlayerOrThrow();if(!valid(player))return 0;
                try{boolean ok=TrainingCoordinator.claimNature(player,UUID.fromString(getString(context,"receipt")),"arcanaworld:"+getString(context,"school"));
                    if(ok)ArcanaServer.syncProgression(player);
                    player.sendMessage(Text.translatable(ok?"progression.arcanaworld.nature.claimed":"progression.arcanaworld.nature.unavailable"),false);return ok?1:0;
                }catch(IllegalArgumentException error){return 0;}
            }))))));
    }
    private static boolean valid(ServerPlayerEntity player){
        var dialog=DIALOGS.get(player.getUuid());if(dialog==null||!player.isAlive()||player.isSpectator()||!dialog.world().equals(player.getWorld().getRegistryKey()))return false;
        var entity=player.getServerWorld().getEntity(dialog.official());if(!(entity instanceof ArcanaNpcEntity official)||!official.isAlive()||!player.canSee(official))return false;
        double range=player.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
        return entity.getBoundingBox().squaredMagnitude(player.getEyePos())<=range*range;
    }
    private static int act(ServerPlayerEntity player,boolean cancel){
        if(!enabled()||!valid(player))return 0;
        boolean ok=cancel?TrainingCoordinator.fail(player,true):TrainingCoordinator.start(player);
        player.sendMessage(Text.translatable(ok?(cancel?"training.arcanaworld.cancelled":"training.arcanaworld.started"):"training.arcanaworld.unavailable"),false);
        return ok?1:0;
    }
    public static void open(ServerPlayerEntity player,ArcanaNpcEntity official){
        if(!player.isAlive()||player.isSpectator())return;
        com.arcanaworld.progression.CultivationRuntime.officialOpened(player,official);
        if(com.arcanaworld.progression.CultivationRuntime.ready(player.getServer()))
            ArcanaServer.syncProgression(player);
        boolean training=enabled();
        DIALOGS.put(player.getUuid(),new Dialog(official.getUuid(),official.getWorld().getRegistryKey()));
        var payload=new com.arcanaworld.network.OpenOfficialPayload(official.getId());
        boolean screen=net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player,payload.getId());
        if(screen)net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,payload);
        var state=ArcanaServer.stateOf(player);
        if(!training){
            if(!screen){
                player.sendMessage(Text.translatable("ui.arcanaworld.npc.training_off"),false);
                if(com.arcanaworld.progression.CultivationRuntime.ready(player.getServer()))
                    player.sendMessage(button("ui.arcanaworld.npc.awakening_action","/arcana_progress awaken"),false);
            }
        }else if(!screen){
            player.sendMessage(Text.translatable("npc.arcanaworld.registration_official"),false);
            player.sendMessage(Text.translatable("training.arcanaworld.status",state.training().state().name()),false);
            switch(state.training().state()){
                case NOT_STARTED,CANCELLED -> player.sendMessage(button("training.arcanaworld.start","/arcana_training start"),false);
                case FAILED -> {player.sendMessage(button("training.arcanaworld.start","/arcana_training start"),false);player.sendMessage(button("training.arcanaworld.cancel","/arcana_training cancel"),false);}
                case PREPARING,ACTIVE -> player.sendMessage(button("training.arcanaworld.cancel","/arcana_training cancel"),false);
                case COMPLETED -> player.sendMessage(Text.translatable("training.arcanaworld.completed"),false);
            }
        }
        // Nature loot is a registrar service, not a training encounter.
        var choices=List.of("poison","plant").stream()
            .filter(school->state.schools().containsKey("arcanaworld:"+school)).toList();
        if(choices.isEmpty())return;
        state.natureReceipts().entrySet().stream().filter(e->e.getValue().isEmpty())
            .min(Map.Entry.comparingByKey()).ifPresent(receipt->{
                player.sendMessage(Text.translatable("progression.arcanaworld.nature.pending"),false);
                for(String school:choices)
                    player.sendMessage(button("progression.arcanaworld.nature.claim_"+school,
                        "/arcana_training nature "+receipt.getKey()+" "+school),false);
            });
    }
    private static Text button(String label,String command){return Text.translatable(label).formatted(Formatting.AQUA)
        .styled(style->style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,command)));}
}
