package com.arcanaworld.client;
import net.fabricmc.api.ClientModInitializer;
public final class ArcanaClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        if(net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment())DevelopmentAudio.register();
        ArcanaActorRenderers.register();
        ArcanaPresentation.register();
        if(net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment()
                && Boolean.getBoolean("arcanaworld.presentationCapture"))PresentationCapture.register();
        if(net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment()
                && Boolean.getBoolean("arcanaworld.integrationProbe")) com.arcanaworld.verification.ClientIntegrationProbe.register();
    }
}
