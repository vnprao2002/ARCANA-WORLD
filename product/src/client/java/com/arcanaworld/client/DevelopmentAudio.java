package com.arcanaworld.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.sound.SoundCategory;

/** Owner requires silent development runs. Only Minecraft volume is changed, never OS audio. */
final class DevelopmentAudio {
    private DevelopmentAudio(){}
    static void register(){
        ClientTickEvents.START_CLIENT_TICK.register(client->{
            if(client.options!=null&&client.options.getSoundVolume(SoundCategory.MASTER)!=0)
                client.options.getSoundVolumeOption(SoundCategory.MASTER).setValue(0d);
        });
    }
}
