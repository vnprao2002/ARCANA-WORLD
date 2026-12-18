package com.arcanaworld.client.gui;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.gui.theme.InterfaceTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import java.util.Locale;

/** One owner-state HUD; leaves Vanilla health, armor, air, food, XP and hotbar intact. */
public final class CombatHud {
    public static void render(DrawContext c,KeyBinding primary){
        var client=MinecraftClient.getInstance();var state=RuntimeProtocolClient.ownerState();
        if(!state.has("mana")||!state.has("maxMana"))return;
        double mana=state.get("mana").getAsDouble(),max=state.get("maxMana").getAsDouble();
        if(!Double.isFinite(mana)||!Double.isFinite(max)||max<=0)return;
        int x=c.getScaledWindowWidth()/2-62,y=c.getScaledWindowHeight()-110;
        if(y<20||c.getScaledWindowWidth()<140)return;
        InterfaceTheme.sprite(c,"mana_glyph",x,y-16,12,12);
        InterfaceTheme.progress(c,"mana",x+16,y-16,108,12,mana/max);
        String amount=(int)Math.floor(mana)+" / "+(int)Math.floor(max);
        c.drawCenteredTextWithShadow(client.textRenderer,amount,x+70,y-14,InterfaceTheme.TEXT);
        for(int i=0;i<5;i++){
            int sx=x+i*25;
            String skill=state.has("loadout")&&i<state.getAsJsonArray("loadout").size()?state.getAsJsonArray("loadout").get(i).getAsString():"";
            InterfaceTheme.sprite(c,"slot",sx,y,24,24);
            if(skill.isEmpty()){InterfaceTheme.sprite(c,"slot_locked",sx,y,24,24);continue;}
            if(skill.equals("arcanaworld:fire_spark_slash"))c.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/fire_spark_slash.png"),sx+4,y+4,0,0,16,16,16,16);
            if(i==0)InterfaceTheme.sprite(c,"slot_selected",sx,y,24,24);
            long remaining=state.has("cooldownDeadlines")&&state.getAsJsonObject("cooldownDeadlines").has(skill)?Math.max(0,state.getAsJsonObject("cooldownDeadlines").get(skill).getAsLong()-RuntimeProtocolClient.serverTick()):0;
            if(remaining>0){
                var definition=RuntimeProtocolClient.skill(skill);
                long total=definition.has("cooldownTicks")?definition.get("cooldownTicks").getAsLong():remaining;
                int overlay=(int)Math.ceil(20*Math.min(1,remaining/(double)Math.max(1,total)));
                c.enableScissor(sx+2,y+22-overlay,sx+22,y+22);InterfaceTheme.sprite(c,"cooldown_overlay",sx+2,y+2,20,20);c.disableScissor();
                c.drawCenteredTextWithShadow(client.textRenderer,String.format(Locale.ROOT,"%.1f",remaining/20.0),sx+12,y+8,InterfaceTheme.TEXT);
            }else if(i==0)c.drawCenteredTextWithShadow(client.textRenderer,primary.getBoundKeyLocalizedText(),sx+12,y+26,InterfaceTheme.TEXT);
        }
    }
    private CombatHud(){}
}
