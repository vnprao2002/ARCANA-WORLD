package com.arcanaworld.validation;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.gui.RegistrationScreen;
import com.arcanaworld.client.gui.theme.InterfaceLayout;
import com.arcanaworld.entity.*;
import com.arcanaworld.item.LoanComponents;
import com.arcanaworld.registry.CombatContentRegistry;
import com.google.gson.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.*;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.*;
import net.minecraft.world.gen.*;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;
import java.util.UUID;

/** Real Fabric client + integrated server, ordinary registration/input/RPC paths; no direct state grants. */
public final class FirstPlayableClientValidation {
    private enum Step { CREATE, JOIN, OFFICIAL, NEW_DIALOG, REGISTERED, READY_DIALOG, LIBRARY, START_CONFIRM, STARTED, FIGHT, RETURN, LOOT_DIALOG, COLLECTED, LEAVE, REJOIN, CHECK, DONE }
    private Step step=Step.CREATE;
    private int ticks,entered,casts,releases,primaryPulses,captures,saved,drain,firstRelease=-1;private boolean slashCaptured;
    private String finalStatus;
    private boolean stopScheduled;private long hudGeometryFrames;
    private String world="playable_validation_"+UUID.randomUUID().toString().substring(0,8);
    private UUID officialIdentity;
    private int rawBeforeReload,extractBeforeReload;
    private boolean pendingExperienceSeen;
    private int perspectivePulses;private long selectedVisualInstance=-1;private boolean perspectiveChecked;
    private final String requestedPerspective=System.getProperty("arcanaworld.validation.perspective","first");
    private final boolean[] motionFrames=new boolean[3];
    private final JsonArray evidence=new JsonArray();
    public void initialize(){
        finalStatus="RUNNING";writeReport();
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((drawContext,tickCounter)->{
            long geometryFrames=com.arcanaworld.client.vfx.SpellVisualClient.presentationCounters()[2];
            if(geometryFrames==hudGeometryFrames)return;hudGeometryFrames=geometryFrames;
            if(step==Step.FIGHT&&!slashCaptured&&com.arcanaworld.client.vfx.SpellVisualClient.presentationCounters()[2]>0){
                slashCaptured=true;record("visualScope","Capture at HUD tail after fresh actual world geometry, including hands and HUD; no extra duplicate release screenshot");
            }
            if(step==Step.FIGHT&&com.arcanaworld.client.vfx.SpellVisualClient.presentationCounters()[2]>0){
                long instance=com.arcanaworld.client.vfx.SpellVisualClient.lastPresentedInstance();
                if(selectedVisualInstance<0)selectedVisualInstance=instance;
                if(instance!=selectedVisualInstance)return;
                float age=com.arcanaworld.client.vfx.SpellVisualClient.lastPresentedAge();
                int index=age<1.5?0:age<3?1:2;
                if(!motionFrames[index]){motionFrames[index]=true;capture(MinecraftClient.getInstance(),"spark_slash_"+requestedPerspective+"_"+new String[]{"early","middle","late"}[index]+".png");record("motionFrame","instance="+instance+", camera="+MinecraftClient.getInstance().options.getPerspective()+", age="+age);}
            }
        });
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{
            if(step!=Step.LEAVE&&step!=Step.REJOIN&&step!=Step.CHECK&&step!=Step.DONE){record("disconnect",step.name());finish(client,"FAIL_UNEXPECTED_DISCONNECT");}
        });
        RuntimeProtocolClient.diagnostics(message->{
            String kind=message.get("kind").getAsString();
            if(kind.equals("hello")||kind.equals("state")&&stage().isEmpty())record("protocol",kind);
            if(kind.equals("event")&&message.get("skill").getAsString().equals("arcanaworld:fire_spark_slash")&&message.get("phase").getAsString().equals("RELEASE")){releases++;if(firstRelease<0)firstRelease=ticks;if(message.has("hits"))record("confirmedVisualHits",message.get("hits").toString());}
            if(kind.equals("cast_result")&&message.get("accepted").getAsBoolean())casts++;
            if(kind.equals("onboarding")&&message.get("stage").getAsString().equals("COMPLETED")&&message.get("pendingNatureExperience").getAsInt()==25)pendingExperienceSeen=true;
        });
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(step==Step.DONE){if(!stopScheduled&&(saved>=captures||drain++>=100)){stopScheduled=true;writeReport();client.scheduleStop();}return;}ticks++;
            try{tick(client);}catch(Throwable failure){record("error",failure.toString());finish(client,"FAIL");}
        });
    }
    private void next(Step value){step=value;entered=ticks;record("stage",value.name());}
    private String stage(){var state=RuntimeProtocolClient.ownerState();return state.has("onboardingStage")?state.get("onboardingStage").getAsString():"";}
    private void tick(MinecraftClient client){
        if(ticks>12000){record("timeout",step.name());finish(client,"BLOCKED_TIMEOUT");return;}
        switch(step){
            case CREATE->{
                if(client.getOverlay()!=null||!(client.currentScreen instanceof TitleScreen))return;
                client.options.getGuiScale().setValue(2);client.options.getViewDistance().setValue(6);client.onResolutionChanged();
                client.options.pauseOnLostFocus=false;
                next(Step.JOIN);
                client.createIntegratedServerLoader().createAndStart(world,new LevelInfo("ARCANA disposable playtest",GameMode.SURVIVAL,false,Difficulty.NORMAL,false,new GameRules(),DataConfiguration.SAFE_MODE),new GeneratorOptions(420017L,true,false),
                        registries->registries.get(RegistryKeys.WORLD_PRESET).get(WorldPresets.FLAT).createDimensionsRegistryHolder(),new TitleScreen());
            }
            case JOIN->{if(ticks-entered>600){record("joinTimeout","Owner snapshot not received");finish(client,"FAIL_JOIN_TIMEOUT");return;}if(client.player!=null&&stage().equals("NEW")){record("actualPlayer",client.player.getClass().getName());next(Step.OFFICIAL);}}
            case OFFICIAL->{var official=official(client);if(official==null)return;officialIdentity=official.getUuid();if(walk(client,official.getPos(),2.3)){
                face(client,official.getBoundingBox().getCenter());client.interactionManager.interactEntity(client.player,official,Hand.MAIN_HAND);next(Step.NEW_DIALOG);
            }}
            case NEW_DIALOG->{if(!(client.currentScreen instanceof RegistrationScreen)||ticks-entered<20)return;capture(client,"registration_new.png");pressPrimary(client);next(Step.REGISTERED);}
            case REGISTERED->{if(stage().equals("READY")&&client.currentScreen instanceof RegistrationScreen){
                require(loanCount(client)==1,"Expected one typed borrowed spear");capture(client,"registration_ready.png");next(Step.READY_DIALOG);
            }}
            case READY_DIALOG->{if(ticks-entered<20)return;client.setScreen(new com.arcanaworld.client.gui.SkillLibraryPreviewScreen(client.currentScreen));next(Step.LIBRARY);}
            case LIBRARY->{if(ticks-entered<20)return;capture(client,"skill_library_connected.png");client.currentScreen.close();next(Step.START_CONFIRM);}
            case START_CONFIRM->{if(ticks-entered<20)return;pressPrimary(client);next(Step.STARTED);}
            case STARTED->{if(stage().equals("ACTIVE")&&client.currentScreen==null){
                perspectivePulses=requestedPerspective.equals("rear")?1:requestedPerspective.equals("front")?2:0;
                for(int i=0;i<perspectivePulses;i++){client.keyboard.onKey(client.getWindow().getHandle(),GLFW.GLFW_KEY_F5,0,GLFW.GLFW_PRESS,0);client.keyboard.onKey(client.getWindow().getHandle(),GLFW.GLFW_KEY_F5,0,GLFW.GLFW_RELEASE,0);}
                capture(client,"training_started.png");next(Step.FIGHT);
            }}
            case FIGHT->{
                if(ticks-entered<3)return;
                if(!perspectiveChecked){String actual=client.options.getPerspective().name(),expected=requestedPerspective.equals("rear")?"THIRD_PERSON_BACK":requestedPerspective.equals("front")?"THIRD_PERSON_FRONT":"FIRST_PERSON";require(actual.equals(expected),"F5 perspective mismatch: "+actual);record("perspective",actual);perspectiveChecked=true;}
                if(!client.player.isAlive()){record("combatFailure","Player died under actual canonical combat");finish(client,"FAIL_COMBAT");return;}
                if(stage().equals("COMPLETED")){stopWalking(client);capture(client,"training_completed.png");require(releases>0,"No real Spark Slash release observed");next(Step.RETURN);return;}
                CausticSpiderEntity spider=null;for(Entity e:client.world.getEntities())if(e instanceof CausticSpiderEntity candidate&&candidate.isAlive()){spider=candidate;break;}
                if(spider==null)return;face(client,spider.getBoundingBox().getCenter());double distance=client.player.distanceTo(spider);
                client.options.forwardKey.setPressed(distance>4.0);client.options.backKey.setPressed(distance<3.1);client.options.rightKey.setPressed(distance<3.7);
                if(distance<=4.5&&ticks%2==0&&client.player.getAttackCooldownProgress(0)>=.95f)KeyBinding.onKeyPressed(InputUtil.Type.MOUSE.createFromCode(GLFW.GLFW_MOUSE_BUTTON_LEFT));
                if(distance<=4&&ticks%25==0){client.keyboard.onKey(client.getWindow().getHandle(),GLFW.GLFW_KEY_Q,0,GLFW.GLFW_PRESS,0);client.keyboard.onKey(client.getWindow().getHandle(),GLFW.GLFW_KEY_Q,0,GLFW.GLFW_RELEASE,0);primaryPulses++;}
                if(ticks-entered>600){record("combatTimeout","No fake damage/healing applied");finish(client,"FAIL_COMBAT_TIMEOUT");}
            }
            case RETURN->{var official=official(client);if(official==null)return;if(walk(client,official.getPos(),2.3)){face(client,official.getBoundingBox().getCenter());client.interactionManager.interactEntity(client.player,official,Hand.MAIN_HAND);next(Step.LOOT_DIALOG);}}
            case LOOT_DIALOG->{if(!(client.currentScreen instanceof RegistrationScreen)||ticks-entered<20)return;capture(client,"completed_receipt.png");pressPrimary(client);next(Step.COLLECTED);}
            case COLLECTED->{
                if(ticks-entered<40)return;require(loanCount(client)==0,"Loan survived completion");require(client.player.getInventory().count(Items.STRING)==1,"String reward missing or duplicated");require(pendingExperienceSeen,"Nature EXP receipt not observed");
                rawBeforeReload=client.player.getInventory().count(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","raw_verdant")));
                extractBeforeReload=client.player.getInventory().count(CombatContentRegistry.CAUSTIC_MUSHROOM_EXTRACT);
                record("canonicalLoot","raw="+rawBeforeReload+", extract="+extractBeforeReload+", string=1; pendingNatureEXP=25");capture(client,"loot_delivered.png");
                next(Step.LEAVE);client.world.disconnect();
                client.disconnect(new net.minecraft.client.gui.screen.MessageScreen(net.minecraft.text.Text.translatable("menu.savingLevel")));
                client.setScreen(new TitleScreen());
            }
            case LEAVE->{if(client.player==null&&client.getServer()==null&&client.currentScreen instanceof TitleScreen){next(Step.REJOIN);client.createIntegratedServerLoader().start(world,()->{record("reloadCancelled","World reload cancelled");finish(client,"FAIL_RELOAD");});}}
            case REJOIN->{if(client.player!=null&&stage().equals("COMPLETED"))next(Step.CHECK);}
            case CHECK->{
                if(ticks-entered<140)return;require(loanCount(client)==0,"Restart recreated the loan");require(client.player.getInventory().count(Items.STRING)==1,"Restart duplicated/lost String");
                require(client.player.getInventory().count(net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.of("arcanaworld","raw_verdant")))==rawBeforeReload,"Restart changed raw reward");
                require(client.player.getInventory().count(CombatContentRegistry.CAUSTIC_MUSHROOM_EXTRACT)==extractBeforeReload,"Restart changed extract reward");
                int count=0;for(Entity e:client.world.getEntities())if(e instanceof RegistrationOfficialEntity){count++;require(e.getUuid().equals(officialIdentity),"NPC identity changed");}
                require(count==1,"NPC count after restart: "+count);capture(client,"resumed_world.png");record("persistence","Completed stage, same loot, no loan, one same-UUID NPC after integrated-server restart");
                finish(client,"INTEGRATED_CLIENT_NORMAL_ENTRYPOINTS_VALIDATED");
            }
            default->{}
        }
    }
    private RegistrationOfficialEntity official(MinecraftClient client){if(client.world==null)return null;for(Entity e:client.world.getEntities())if(e instanceof RegistrationOfficialEntity official)return official;return null;}
    private boolean walk(MinecraftClient client,Vec3d point,double stop){face(client,point.add(0,1.2,0));boolean reached=client.player.getPos().squaredDistanceTo(point)<=stop*stop;client.options.forwardKey.setPressed(!reached);client.options.backKey.setPressed(false);return reached;}
    private void face(MinecraftClient client,Vec3d point){var delta=point.subtract(client.player.getEyePos());client.player.setYaw((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));client.player.setPitch((float)-Math.toDegrees(Math.atan2(delta.y,Math.sqrt(delta.x*delta.x+delta.z*delta.z))));}
    private void stopWalking(MinecraftClient client){client.options.forwardKey.setPressed(false);client.options.backKey.setPressed(false);client.options.rightKey.setPressed(false);}
    private void pressPrimary(MinecraftClient client){var layout=InterfaceLayout.fit(client.getWindow().getScaledWidth(),client.getWindow().getScaledHeight());require(client.currentScreen.mouseClicked(layout.x()+layout.width()/2.0,layout.y()+layout.height()-46,0),"Registrar button rejected click");}
    private int loanCount(MinecraftClient client){int count=0;for(int i=0;i<client.player.getInventory().size();i++)if(LoanComponents.borrowed(client.player.getInventory().getStack(i)))count+=client.player.getInventory().getStack(i).getCount();return count;}
    private void capture(MinecraftClient client,String name){captures++;ScreenshotRecorder.saveScreenshot(client.runDirectory,name,client.getFramebuffer(),message->client.execute(()->{saved++;record("screenshot",name);}));}
    private static void require(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    private void record(String kind,String value){var row=new JsonObject();row.addProperty("tick",ticks);row.addProperty("kind",kind);row.addProperty("value",value);evidence.add(row);com.arcanaworld.ArcanaWorld.LOGGER.info("[PLAYABLE-VALIDATION] {}",row);}
    private void finish(MinecraftClient client,String status){
        if(step==Step.DONE)return;stopWalking(client);step=Step.DONE;finalStatus=status;
    }
    private void writeReport(){
        var report=new JsonObject();report.addProperty("status",saved<captures?"FAIL_SCREENSHOT_COMPLETION":finalStatus);report.addProperty("world",world);report.addProperty("acceptedCasts",casts);report.addProperty("confirmedReleases",releases);report.addProperty("normalKeybindingPulses",primaryPulses);report.addProperty("screenshotsRequested",captures);report.addProperty("screenshotsSavedAtReport",saved);report.add("evidence",evidence);
        report.add("visualPresentationCounters",new Gson().toJsonTree(com.arcanaworld.client.vfx.SpellVisualClient.presentationCounters()));report.addProperty("slashFrameCaptured",slashCaptured);
        report.addProperty("requestedPerspective",requestedPerspective);report.addProperty("f5NativeKeyPulses",perspectivePulses);report.add("motionFramesCaptured",new Gson().toJsonTree(motionFrames));
        report.addProperty("scope","ONE_REAL_DEVELOPMENT_CLIENT_AND_INTEGRATED_SERVER; AUTOMATED_NATIVE_UI/INPUT_ENTRYPOINTS; NO_PHYSICAL_KEYBOARD, DEDICATED_TCP, TWO_CLIENT, OFFICIAL_AUTH_OR_CRASH_ACCEPTANCE");
        try{Files.writeString(Path.of("playable-validation.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
    }
}
