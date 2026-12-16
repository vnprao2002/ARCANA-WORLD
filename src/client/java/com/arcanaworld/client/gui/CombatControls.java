package com.arcanaworld.client.gui;
import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.gui.theme.InterfaceTheme;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** Ordinary input path and owner-state HUD. No progression commands, local damage or invented cooldowns. */
public final class CombatControls {
    private static KeyBinding primary;
    /** Resolve the configured skill key before Vanilla's single-key map can route Q to Drop. */
    public static boolean handleKey(int key,int scancode,int action,int modifiers){
        var client=MinecraftClient.getInstance();
        if(primary==null||client.player==null||client.currentScreen!=null||!primary.matchesKey(key,scancode)
                ||(modifiers&(GLFW.GLFW_MOD_CONTROL|GLFW.GLFW_MOD_ALT|GLFW.GLFW_MOD_SUPER))!=0)return false;
        var state=RuntimeProtocolClient.ownerState();
        if(!state.has("loadout")||state.getAsJsonArray("loadout").isEmpty()||state.getAsJsonArray("loadout").get(0).getAsString().isEmpty())return false;
        if(action==GLFW.GLFW_PRESS){RuntimeProtocolClient.cast(0,client.player.getRotationVec(1));return true;}
        return action==GLFW.GLFW_REPEAT;
    }
    public static void initialize(){
        primary=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.slot_1",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_Q,"category.arcanaworld"));
        var radial=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.arcanaworld.radial_school_wheel",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_G,"category.arcanaworld"));
        RuntimeProtocolClient.registrationView(view->{
            var client=MinecraftClient.getInstance();
            if(view.get("open").getAsBoolean())client.setScreen(new RegistrationScreen(view));
            else if(client.currentScreen instanceof RegistrationScreen)client.setScreen(null);
            String notice=view.get("notice").getAsString();if(!notice.isEmpty()&&client.player!=null)client.player.sendMessage(Text.translatable("interface.arcanaworld.training_notice."+notice),true);
        });
        HudRenderCallback.EVENT.register((context,tick)->{
            var client=MinecraftClient.getInstance();if(client.player==null||client.options.hudHidden||client.getDebugHud().shouldShowDebugHud())return;
            CombatHud.render(context,primary);
            var state=RuntimeProtocolClient.ownerState();
            if(radial.isPressed()&&client.currentScreen==null&&state.has("school")){
                String school=state.get("school").getAsString();if(!school.isEmpty()){
                    int x=context.getScaledWindowWidth()/2-72,y=context.getScaledWindowHeight()/2+32;
                    InterfaceTheme.frame(context,"panel",x,y,144,28);context.drawCenteredTextWithShadow(client.textRenderer,Text.translatable("arcanaworld.school."+school.split(":")[1]),x+72,y+10,InterfaceTheme.SELECTED);
                }
            }
        });
    }
    private CombatControls(){}
}
