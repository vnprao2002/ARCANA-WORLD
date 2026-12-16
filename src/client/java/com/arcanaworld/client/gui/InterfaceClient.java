package com.arcanaworld.client.gui;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.gui.theme.InterfaceTheme;
import com.arcanaworld.client.gui.widget.InterfaceButton;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.fabricmc.fabric.api.resource.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class InterfaceClient {
    public static void initialize(){
        ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("arcanaworld","interface_theme"),FabricLoader.getInstance().getModContainer("arcanaworld").orElseThrow(),ResourcePackActivationType.ALWAYS_ENABLED);
        var open=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.interface_library",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"category.arcanaworld.interface"));
        ScreenEvents.AFTER_INIT.register((client,screen,width,height)->{if(screen instanceof TitleScreen)Screens.getButtons(screen).add(new InterfaceButton(Math.max(4,width-132),8,124,20,Text.translatable("interface.arcanaworld.menu_entry"),()->client.setScreen(new SkillLibraryPreviewScreen(screen))));});
        ClientTickEvents.END_CLIENT_TICK.register(client->{while(open.wasPressed())if(client.player!=null)client.setScreen(new SkillLibraryPreviewScreen(client.currentScreen));});

    }
    private InterfaceClient(){}
}
