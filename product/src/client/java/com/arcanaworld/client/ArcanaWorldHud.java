package com.arcanaworld.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** Exploration HUD has no replacements for vanilla hearts, armor, food, XP, hotbar or effect rows. */
final class ArcanaWorldHud {
    private static final String[] DIRECTIONS={"N","NE","E","SE","S","SW","W","NW"};
    private ArcanaWorldHud(){}
    static void render(DrawContext d,MinecraftClient c,NbtCompound state){
        if(!ArcanaPresentation.hudVisible(c))return;
        int w=c.getWindow().getScaledWidth(),h=c.getWindow().getScaledHeight();
        if(w<116||h<106)return;
        if(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.JOURNAL)){
            String stage=state.getString("training_state");
            if(stage.equals("active")||stage.equals("preparing")){
                var layout=com.arcanaworld.presentation.HudLayout.fit(w,h,
                    c.player.getMainArm()==net.minecraft.util.Arm.RIGHT&&!c.player.getOffHandStack().isEmpty());
                boolean tiny=layout.y()<25;
                int budget=Math.min(125,Math.max(38,w/2-22));
                Text title=ArcanaFrame.ui("journal.training");
                Text objective=ArcanaFrame.ui(stage.equals("active")?"journal.objective":"training.preparing");
                if(tiny){
                    int x=8+layout.width()+6;
                    int available=Math.min(budget,Math.max(0,w-x-8));
                    if(available>=28)d.drawTextWithShadow(c.textRenderer,c.textRenderer.trimToWidth(objective.getString(),available),x,17,ArcanaTheme.LIGHT);
                }else{
                    d.drawTextWithShadow(c.textRenderer,c.textRenderer.trimToWidth(title.getString(),budget),8,5,ArcanaTheme.GOLD);
                    d.drawTextWithShadow(c.textRenderer,c.textRenderer.trimToWidth(objective.getString(),budget),8,15,ArcanaTheme.LIGHT);
                }
            }
        }
        if(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.COMPASS)
                &&((com.arcanaworld.client.mixin.BossBarHudAccess)c.inGameHud.getBossBarHud()).arcanaBossBars().isEmpty()){
            float yaw=c.player.getYaw();
            int heading=Math.floorMod((int)Math.floor((MathHelper.wrapDegrees(yaw)+180+22.5)/45),8);
            int cx=w/2;
            for(int i=-1;i<=1;i++){
                String letter=DIRECTIONS[Math.floorMod(heading+i,8)].toLowerCase(java.util.Locale.ROOT);
                d.drawCenteredTextWithShadow(c.textRenderer,ArcanaFrame.ui("compass."+letter),
                    cx+i*23,7,i==0?ArcanaTheme.GOLD:ArcanaTheme.MUTED);
            }
        }
        if(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.MINIMAP)&&!sidebarVisible(c)){
            int scale=w>=320&&h>=205?2:1;
            int top=!c.player.getStatusEffects().isEmpty()?59:13;
            int left=w-ArcanaMap.SIZE*scale-10;
            if(top+ArcanaMap.SIZE*scale+4<h-46)ArcanaPresentation.MAP.render(d,c,left,top,scale);
        }
    }
    private static boolean sidebarVisible(MinecraftClient c){
        var board=c.world.getScoreboard();
        if(board.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR)!=null)return true;
        var team=c.player.getScoreboardTeam();
        if(team==null)return false;
        var slot=ScoreboardDisplaySlot.fromFormatting(team.getColor());
        return slot!=null&&board.getObjectiveForSlot(slot)!=null;
    }
}
