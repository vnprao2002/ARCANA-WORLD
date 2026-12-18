package com.arcanaworld.validation;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.vfx.SpellVisualClient;
import com.google.gson.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.*;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;

/** Focused real-client F5 probe. Reopens a legitimately completed disposable tutorial world. */
public final class SpellMotionClientValidation {
    private enum Stage { OPEN, JOIN, WALK, SETTLE, CAST, CAPTURE, AFTER, DONE }
    private Stage stage=Stage.OPEN;
    private final String world=System.getProperty("arcanaworld.validation.world","");
    private final String perspective=System.getProperty("arcanaworld.validation.perspective","rear");
    private final String runId=java.util.UUID.randomUUID().toString().substring(0,8);
    private int ticks,entered,attempt=1,captures,saved,f5Pulses,releaseTick=-1;
    private Vec3d destination;
    private long observedFrames,selectedInstance=-1;
    private final boolean[] frames=new boolean[3];
    private final JsonArray evidence=new JsonArray();
    private String outcome="RUNNING";
    private boolean cameraChanged;
    private String expectedView(){return perspective.equals("front")?"THIRD_PERSON_FRONT":perspective.equals("rear")?"THIRD_PERSON_BACK":"FIRST_PERSON";}
    public void initialize(){
        if(!world.matches("playable_validation_[0-9a-f]{8}"))throw new IllegalArgumentException("Only a named disposable validation world is allowed");
        RuntimeProtocolClient.diagnostics(message->{if(stage==Stage.CAPTURE&&message.has("phase")&&message.get("phase").getAsString().equals("RELEASE")){releaseTick=ticks;record("release","Actual server release received");}});
        WorldRenderEvents.END.register(context->{
            var client=MinecraftClient.getInstance();
            String actual="FIRST_PERSON";
            if(context.camera().isThirdPerson())actual=context.camera().getPos().subtract(client.player.getEyePos()).dotProduct(client.player.getRotationVec(1))>=0?"THIRD_PERSON_FRONT":"THIRD_PERSON_BACK";
            if((stage==Stage.CAPTURE||stage==Stage.AFTER)&&!actual.equals(expectedView())){cameraChanged=true;return;}
            if(stage==Stage.AFTER){capture(client,"after");finish("FRAME_SEQUENCE_CAPTURED");return;}
            if(stage!=Stage.CAPTURE)return;
            long count=SpellVisualClient.presentationCounters()[2];if(count<=observedFrames)return;observedFrames=count;
            long instance=SpellVisualClient.lastPresentedInstance();if(selectedInstance<0)selectedInstance=instance;if(instance!=selectedInstance)return;
            float age=SpellVisualClient.lastPresentedAge();int index=age<1.5?0:age<3?1:2;
            if(!frames[index]){frames[index]=true;capture(client,new String[]{"early","middle","late"}[index]);record("frame","instance="+instance+", age="+age+", camera="+client.options.getPerspective());}
        });
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            ticks++;
            try{
                if(stage==Stage.DONE){if(saved>=captures){write();client.scheduleStop();}return;}
                if(ticks>2400){finish("FAIL_TIMEOUT");return;}
                tick(client);
            }catch(Throwable failure){record("error",failure.toString());finish("FAIL");}
        });
    }
    private void next(Stage value){stage=value;entered=ticks;record("stage",value.name());}
    private void tick(MinecraftClient c){
        switch(stage){
            case OPEN->{if(c.getOverlay()!=null||!(c.currentScreen instanceof TitleScreen))return;c.options.pauseOnLostFocus=false;c.options.getViewDistance().setValue(6);next(Stage.JOIN);c.createIntegratedServerLoader().start(world,()->finish("FAIL_WORLD_LOAD"));}
            case JOIN->{
                var state=RuntimeProtocolClient.ownerState();if(c.player==null||!state.has("onboardingStage"))return;
                if(!state.get("onboardingStage").getAsString().equals("COMPLETED"))throw new IllegalStateException("Probe requires already completed tutorial, never grants progression");
                destination=findClearPosition(c);if(destination==null)throw new IllegalStateException("No clear walking destination");next(Stage.WALK);
            }
            case WALK->{
                look(c,destination.add(0,1.62,0));boolean arrived=c.player.getPos().squaredDistanceTo(destination)<.7*.7;
                c.options.forwardKey.setPressed(!arrived);if(arrived){chooseClearDirection(c);press(c,GLFW.GLFW_KEY_9);next(Stage.SETTLE);}
            }
            case SETTLE->{
                if(!c.options.getPerspective().name().equals(expectedView())){if((ticks-entered)%10==0){press(c,GLFW.GLFW_KEY_F5);f5Pulses++;}if(f5Pulses>12)throw new IllegalStateException("Native F5 did not reach requested view");return;}
                if(ticks-entered>=40){if(!c.player.getMainHandStack().isEmpty())throw new IllegalStateException("Native hotbar selection did not produce an empty hand");next(Stage.CAST);}
            }
            case CAST->{
                if(!c.options.getPerspective().name().equals(expectedView())){next(Stage.SETTLE);return;}
                var state=RuntimeProtocolClient.ownerState();var skill=RuntimeProtocolClient.skill("arcanaworld:fire_spark_slash");if(!skill.has("mana"))return;
                if(state.get("mana").getAsDouble()<skill.get("mana").getAsDouble())return;
                if(state.getAsJsonObject("cooldownDeadlines").has("arcanaworld:fire_spark_slash")&&state.getAsJsonObject("cooldownDeadlines").get("arcanaworld:fire_spark_slash").getAsLong()>RuntimeProtocolClient.serverTick())return;
                observedFrames=SpellVisualClient.presentationCounters()[2];selectedInstance=-1;releaseTick=-1;cameraChanged=false;java.util.Arrays.fill(frames,false);
                next(Stage.CAPTURE);press(c,GLFW.GLFW_KEY_Q);
            }
            case CAPTURE->{
                if(cameraChanged){record("invalid_attempt","Actual camera changed during capture");if(attempt++<3)next(Stage.SETTLE);else finish("INVALID_PERSPECTIVE_CAPTURE");return;}
                if(releaseTick<0&&ticks-entered>100)throw new IllegalStateException("No accepted release");
                if(releaseTick>=0&&ticks-releaseTick>=20){
                    record("attempt",attempt+":"+java.util.Arrays.toString(frames));
                    if(frames[0]&&frames[1]&&frames[2])next(Stage.AFTER);
                    else if(attempt++<3)next(Stage.CAST);else finish("PARTIAL_VISUAL_CAPTURE");
                }
            }
            default->{}
        }
    }
    private Vec3d findClearPosition(MinecraftClient c){
        var center=c.player.getPos();
        for(int radius:new int[]{10,16,22})for(int i=0;i<16;i++){
            double angle=i*Math.PI/8;var candidate=center.add(Math.sin(angle)*radius,0,Math.cos(angle)*radius);boolean clear=true;
            var floor=BlockPos.ofFloored(candidate).down();if(!c.world.getBlockState(floor).isSolidBlock(c.world,floor))continue;
            for(Entity entity:c.world.getEntities())if(entity!=c.player&&entity.squaredDistanceTo(candidate)<8*8){clear=false;break;}
            if(clear)return candidate;
        }return null;
    }
    private void chooseClearDirection(MinecraftClient c){
        for(int i=0;i<16;i++){
            double angle=i*Math.PI/8;var direction=new Vec3d(Math.sin(angle),0,Math.cos(angle));var camera=c.player.getEyePos().add(direction.multiply(perspective.equals("rear")?-4:4));boolean clear=true;
            for(Entity entity:c.world.getEntities())if(entity!=c.player){var delta=entity.getPos().subtract(c.player.getPos());double forward=delta.dotProduct(direction),lateral=delta.horizontalLengthSquared()-forward*forward;
                if(entity.getBoundingBox().expand(1).contains(camera)||(forward>0&&forward<6&&lateral<4)){clear=false;break;}}
            if(clear){look(c,c.player.getEyePos().add(direction.multiply(10)));return;}
        }throw new IllegalStateException("No unobstructed camera/cast sector");
    }
    private void look(MinecraftClient c,Vec3d point){var d=point.subtract(c.player.getEyePos());c.player.setYaw((float)Math.toDegrees(Math.atan2(-d.x,d.z)));c.player.setPitch((float)-Math.toDegrees(Math.atan2(d.y,Math.sqrt(d.x*d.x+d.z*d.z))));}
    private void press(MinecraftClient c,int key){c.keyboard.onKey(c.getWindow().getHandle(),key,0,GLFW.GLFW_PRESS,0);c.keyboard.onKey(c.getWindow().getHandle(),key,0,GLFW.GLFW_RELEASE,0);}
    private void capture(MinecraftClient c,String phase){String file=world+"_"+perspective+"_"+runId+"_attempt_"+attempt+"_"+phase+".png";captures++;ScreenshotRecorder.saveScreenshot(c.runDirectory,file,c.getFramebuffer(),message->c.execute(()->{saved++;record("screenshot",file);}));}
    private void record(String kind,String value){var row=new JsonObject();row.addProperty("tick",ticks);row.addProperty("kind",kind);row.addProperty("value",value);evidence.add(row);com.arcanaworld.ArcanaWorld.LOGGER.info("[SPELL-MOTION] {}",row);}
    private void finish(String value){MinecraftClient.getInstance().options.forwardKey.setPressed(false);outcome=value;stage=Stage.DONE;}
    private void write(){var report=new JsonObject();report.addProperty("status",outcome);report.addProperty("world",world);report.addProperty("perspective",perspective);report.addProperty("f5NativeKeyPulses",f5Pulses);report.addProperty("sameCastInstance",selectedInstance);report.add("frames",new Gson().toJsonTree(frames));report.add("evidence",evidence);report.addProperty("scope","REAL_INTEGRATED_CLIENT; EXISTING_COMPLETED_DISPOSABLE_WORLD; NORMAL_MOVEMENT/F5/Q; UNARMED_CLEAR_VIEW; NO_GAMEPLAY_GRANTS_OR_MULTIPLAYER_ACCEPTANCE");try{Files.writeString(Path.of("spell-motion-"+perspective+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}}
}
