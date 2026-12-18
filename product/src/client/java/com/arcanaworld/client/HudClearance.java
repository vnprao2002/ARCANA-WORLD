package com.arcanaworld.client;

import com.arcanaworld.client.mixin.BossBarHudAccess;
import com.arcanaworld.client.mixin.ChatHudAccess;
import com.arcanaworld.presentation.HudLayout;
import com.arcanaworld.presentation.HudLayout.Box;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.message.ChatVisibility;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.util.Arm;

record HudClearance(int width,int height,boolean leftOff,boolean rightOff,int vanillaDepth,Box chat,Box sidebar,Box boss,Box effects,Box compass){
    static HudClearance sample(MinecraftClient c){
        int w=c.getWindow().getScaledWidth(),h=c.getWindow().getScaledHeight();
        var p=c.player;
        boolean off=!p.getOffHandStack().isEmpty();
        int heartRows=(int)Math.ceil((Math.max(p.getHealth(),p.getMaxHealth())+p.getAbsorptionAmount())/20.0);
        int mount=p.getVehicle() instanceof LivingEntity riding?Math.min(2,(int)Math.ceil(riding.getMaxHealth()/20.0)-1):0;
        int depth=68+10*Math.max(Math.max(0,heartRows-1),mount);
        var b=boss(c,w,h);
        int count=p.getStatusEffects().size(),breadth=Math.min(w,25*count+5);
        var e=count==0?Box.NONE:new Box(w-breadth,0,breadth,57);
        var cmp=!b.present()&&ArcanaUiSettings.enabled(ArcanaUiSettings.Option.COMPASS)
            ?new Box(w/2-39,4,78,15):Box.NONE;
        var side=sidebar(c,w,h);
        if(cmp.overlaps(e)||cmp.overlaps(side))cmp=Box.NONE;
        return new HudClearance(w,h,off&&p.getMainArm()==Arm.RIGHT,off&&p.getMainArm()==Arm.LEFT,depth,chat(c,w,h),side,b,e,cmp);
    }
    HudLayout fit(){return HudLayout.fit(width,height,leftOff,rightOff,vanillaDepth,List.of(chat,sidebar,boss,effects,compass));}
    List<Box> blocked(HudLayout layout){
        var list=new ArrayList<>(List.of(chat,sidebar,boss,effects,compass,
            new Box(width/2-91-(leftOff?30:0),height-vanillaDepth,182+(leftOff?30:0)+(rightOff?30:0),vanillaDepth),
            new Box(width/2-12,height/2-12,24,24)));
        if(layout!=null)list.addAll(List.of(layout.strip(),layout.cast(),layout.feedback()));
        return list;
    }
    private static Box chat(MinecraftClient c,int w,int h){
        if(c.options.getChatVisibility().getValue()==ChatVisibility.HIDDEN)return Box.NONE;
        var chat=c.inGameHud.getChatHud();var access=(ChatHudAccess)chat;
        var lines=access.arcanaVisibleMessages();
        int start=Math.max(0,access.arcanaScrolledLines()),count=0,age=c.inGameHud.getTicks();
        for(int i=0;i<chat.getVisibleLineCount()&&i+start<lines.size();i++)
            if(age-lines.get(i+start).addedTime()<200)count=i+1;
        int queued=c.getMessageHandler().getUnprocessedMessageCount()>0?11:0;
        if(count==0&&queued==0)return Box.NONE;
        int top=Math.max(0,h-42-(int)Math.ceil(count*access.arcanaLineHeight()*chat.getChatScale()));
        return new Box(0,top,Math.min(w,chat.getWidth()+14),Math.max(0,h-36+queued-top));
    }
    private static Box sidebar(MinecraftClient c,int w,int h){
        var board=c.world.getScoreboard();var team=c.player.getScoreboardTeam();
        var slot=team==null?null:ScoreboardDisplaySlot.fromFormatting(team.getColor());
        var obj=slot==null?null:board.getObjectiveForSlot(slot);
        if(obj==null)obj=board.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if(obj==null)return Box.NONE;
        var lines=board.getScoreboardEntries(obj);
        var font=c.textRenderer;int width=font.getWidth(obj.getDisplayName()),count=0;
        var format=obj.getNumberFormatOr(StyledNumberFormat.RED);
        for(var line:lines){
            if(line.hidden())continue;
            count++;
            int size=font.getWidth(Team.decorateName(board.getScoreHolderTeam(line.owner()),line.name()));
            width=Math.max(width,size+font.getWidth(line.formatted(format))+8);
        }
        int rows=Math.min(15,count)*9,bottom=h/2+rows/3+4,top=Math.max(0,bottom-rows-16);
        width=Math.min(w,width+10);
        return new Box(w-width,top,width,bottom-top);
    }
    private static Box boss(MinecraftClient c,int w,int h){
        var bars=((BossBarHudAccess)c.inGameHud.getBossBarHud()).arcanaBossBars();
        if(bars.isEmpty())return Box.NONE;
        int y=12,width=188;
        for(var bar:bars.values()){
            width=Math.max(width,c.textRenderer.getWidth(bar.getName())+6);
            y+=19;if(y>=h/3)break;
        }
        return new Box(Math.max(0,(w-width)/2),0,Math.min(w,width),y-4);
    }
}
