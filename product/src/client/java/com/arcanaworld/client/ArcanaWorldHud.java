package com.arcanaworld.client;

import com.arcanaworld.presentation.HudLayout;
import com.arcanaworld.presentation.HudLayout.Box;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;

/** Optional aids yield to vanilla, aim and cast feedback. */
final class ArcanaWorldHud {
    private static final String[] DIRECTIONS={"n","ne","e","se","s","sw","w","nw"};
    private ArcanaWorldHud(){}
    static void render(DrawContext d,MinecraftClient c,NbtCompound state,HudClearance clearance,HudLayout occupied){
        int w=clearance.width(),h=clearance.height();
        if(w<116||h<106)return;
        var blocked=new java.util.ArrayList<>(clearance.blocked(occupied));
        boolean aiming=SpellTargetingPreview.targeting();
        if(aiming)blocked.add(clearance.fit().cast());
        if(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.JOURNAL)&&state.getInt("casting_slot")==0&&!aiming){
            String stage=state.getString("training_state");
            if(stage.equals("active")||stage.equals("preparing")){
                var objective=ArcanaFrame.ui(stage.equals("active")?"journal.objective":"training.preparing");
                String label=c.textRenderer.trimToWidth(objective.getString(),Math.min(124,Math.max(48,w/2-20)));
                for(int y:new int[]{6,18,30,42}){
                    var box=new Box(8,y,c.textRenderer.getWidth(label)+1,11);
                    if(!HudLayout.clear(box,w,h,blocked))continue;
                    d.drawTextWithShadow(c.textRenderer,label,box.x(),box.y(),ArcanaTheme.LIGHT);
                    blocked.add(box);break;
                }
            }
        }
        if(clearance.compass().present()){
            int heading=Math.floorMod((int)Math.floor((MathHelper.wrapDegrees(c.player.getYaw())+202.5)/45),8);
            for(int i=-1;i<=1;i++)d.drawCenteredTextWithShadow(c.textRenderer,
                ArcanaFrame.ui("compass."+DIRECTIONS[Math.floorMod(heading+i,8)]),
                w/2+i*23,7,i==0?ArcanaTheme.GOLD:ArcanaTheme.MUTED);
        }
        if(ArcanaUiSettings.enabled(ArcanaUiSettings.Option.MINIMAP)&&!clearance.sidebar().present()){
            int scale=w>=320&&h>=205?2:1,size=ArcanaMap.SIZE*scale;
            int top=Math.max(13,clearance.effects().bottom()+2),left=w-size-10;
            if(HudLayout.clear(new Box(left-2,top-2,size+4,size+4),w,h,blocked))ArcanaPresentation.MAP.render(d,c,left,top,scale);
        }
    }
}
