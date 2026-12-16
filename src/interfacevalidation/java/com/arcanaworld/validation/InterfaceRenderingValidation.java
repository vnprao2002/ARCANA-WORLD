package com.arcanaworld.validation;

import com.arcanaworld.client.gui.SkillLibraryPreviewScreen;
import com.google.gson.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import java.nio.file.*;

/** Captures the real client framebuffer. No world/player/network is fabricated. Not in release jar. */
public final class InterfaceRenderingValidation implements ClientModInitializer {
    private int ticks,stage=-1,settle,drain;
    private final JsonArray cases=new JsonArray();
    private final int[] scales={1,2,3,4,0,2,2,2,2,2,2};
    private int previousScale;
    private String previousLanguage;
    @Override public void onInitializeClient(){
        if(Boolean.getBoolean("arcanaworld.validation.motion")){new SpellMotionClientValidation().initialize();return;}
        if(Boolean.getBoolean("arcanaworld.validation.gameplay")){new FirstPlayableClientValidation().initialize();return;}
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            ticks++;
            if(stage==-1){
                if(client.getOverlay()!=null||!(client.currentScreen instanceof TitleScreen)){
                    if(ticks==1200){write("BLOCKED_INITIAL_SCREEN");client.scheduleStop();}return;
                }
                if(ticks<100)return;
                previousScale=client.options.getGuiScale().getValue();previousLanguage=client.options.language;stage=0;settle=0;
            }
            if(stage>=scales.length){
                if(!cases.get(cases.size()-1).getAsJsonObject().has("captureMessage")&&drain++<100)return;
                client.options.getGuiScale().setValue(previousScale);client.onResolutionChanged();
                client.options.language=previousLanguage;client.getLanguageManager().setLanguage(previousLanguage);
                write("FRAMEBUFFER_CAPTURED_VISUAL_REVIEW_REQUIRED");client.scheduleStop();return;
            }
            if(settle==0){
                if(stage==5)client.getWindow().setWindowedSize(854,480);
                if(stage==6)client.getWindow().setWindowedSize(1920,1080);
                if(stage==9){client.options.language="vi_vn";client.getLanguageManager().setLanguage("vi_vn");client.reloadResources();}
                if(stage==10)client.getWindow().setWindowedSize(854,480);
                client.options.getGuiScale().setValue(scales[stage]);client.onResolutionChanged();
                client.setScreen(stage<6||stage>=9?new SkillLibraryPreviewScreen(new TitleScreen()):new AuthoredAssetPreviewScreen(new String[]{"caustic_spider","registration_official","items"}[stage-6]));settle++;return;
            }
            if(client.getOverlay()!=null)return;
            if(stage==10&&settle==15)for(int i=0;i<8;i++)client.currentScreen.mouseScrolled(client.getWindow().getScaledWidth()*.75,client.getWindow().getScaledHeight()*.5,0,-6);
            if(++settle<60)return;
            int index=stage;var window=client.getWindow();var row=new JsonObject();
            row.addProperty("requestedScale",scales[index]);row.addProperty("actualScale",window.getScaleFactor());
            row.addProperty("framebufferWidth",window.getFramebufferWidth());row.addProperty("framebufferHeight",window.getFramebufferHeight());
            row.addProperty("scaledWidth",window.getScaledWidth());row.addProperty("scaledHeight",window.getScaledHeight());
            row.addProperty("screen",client.currentScreen.getClass().getSimpleName());row.addProperty("gameplayVerified",false);
            row.addProperty("language",client.options.language);row.addProperty("resourceReloadCompleted",index>=9);
            if(index>=6&&index<9)row.addProperty("asset",new String[]{"caustic_spider","registration_official","items"}[index-6]);
            cases.add(row);ScreenshotRecorder.saveScreenshot(client.runDirectory,"interface_case_"+index+".png",client.getFramebuffer(),message->client.execute(()->{
                row.addProperty("captureMessage",message.getString());
                com.arcanaworld.ArcanaWorld.LOGGER.info("[INTERFACE-CAPTURE] {}",row);
            }));
            stage++;settle=0;
        });
    }
    private void write(String status){
        var report=new JsonObject();report.addProperty("status",status);report.add("cases",cases);
        report.addProperty("scope","REAL_CLIENT_FRAMEBUFFER_ONLY; NO_GAMEPLAY_OR_MULTIPLAYER_ACCEPTANCE");
        try{Files.writeString(Path.of("interface-validation.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}
        catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
    }
}
