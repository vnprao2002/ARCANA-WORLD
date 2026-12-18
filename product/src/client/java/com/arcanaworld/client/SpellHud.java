package com.arcanaworld.client;

import com.arcanaworld.presentation.HudLayout;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

/** Adds only contextual mod elements. Minecraft continues rendering its own HUD. */
final class SpellHud {
    private static final int MANA=0xff69c9e8,GOLD=0xffffd198,BAD=0xffffa098;
    private long sequence=Long.MIN_VALUE, resultUntil,hitUntil;
    void clear(){sequence=Long.MIN_VALUE;resultUntil=0;hitUntil=0;}
    void hit(long now){hitUntil=now+8;}
    void update(NbtCompound state,long now){
        if(!state.contains("cast_feedback_seq"))return;
        long next=state.getLong("cast_feedback_seq");
        if(sequence==next)return;
        sequence=next;
        if(next==0)return;
        resultUntil=now+36;
    }
    void render(DrawContext d,MinecraftClient client,NbtCompound state,long now){
        if(!ArcanaPresentation.hudVisible(client))return;
        var school=ArcanaPresentation.activeRow(state);
        if(school==null)return;
        var font=client.textRenderer;
        var skills=school.getList("skills",NbtElement.COMPOUND_TYPE);
        int sw=client.getWindow().getScaledWidth(),sh=client.getWindow().getScaledHeight();
        if(sw<116||sh<102)return;
        int casting=state.getInt("casting_slot"),maxMana=state.getInt("max_mana");
        double mana=state.getDouble("mana");
        long remaining=state.getLong("startup");
        String result=state.getString("cast_feedback");
        boolean denied=!result.isEmpty()&&!result.equals("CAST_RELEASED")&&!result.equals("CAST_STARTED")&&now<resultUntil;
        boolean active=state.getBoolean("in_combat")||casting>0||now<resultUntil||mana<maxMana-.001;
        if(!active&&!ArcanaUiSettings.enabled(ArcanaUiSettings.Option.SPELLS_ALWAYS))return;
        var layout=HudLayout.fit(sw,sh,client.player.getMainArm()==Arm.RIGHT&&!client.player.getOffHandStack().isEmpty());
        String castingName="";
        int castTicks=0;
        for(int i=0;i<skills.size();i++){
            var skill=skills.getCompound(i);int slot=skill.getInt("slot");if(slot<1||slot>4)continue;
            String id=skill.getString("id");
            var skillId=Identifier.tryParse(id);if(skillId==null||id.isBlank())continue;
            int x=layout.x()+(slot-1)*(layout.slot()+HudLayout.GAP),y=layout.y();
            int side=layout.slot(),art=Math.min(16,side-4),icon=(side-art)/2;
            long cd=Math.max(0,skill.getLong("cooldown"));
            boolean unlocked=skill.getBoolean("unlocked"),dry=mana<skill.getInt("mana_cost");
            if(slot==casting){castingName=Text.translatable("skill."+id.replace(':','.')).getString();castTicks=skill.getInt("windup");}
            ArcanaTheme.sprite(d,!unlocked?"slot_locked":slot==casting?"slot_selected":"slot_idle",x,y,side,side);
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+skillId.getPath()+".png"),
                x+icon,y+icon,art,art,0,0,32,32,32,32);
            if(!unlocked||dry||cd>0)d.fill(x+2,y+2,x+side-2,y+side-2,0xaa14101d);
            String status=!unlocked?"×":cd>0?seconds(cd):ArcanaPresentation.boundKey(slot);
            tiny(d,client,status,x+side/2,y+side-8,side-2,!unlocked?ArcanaTheme.MUTED:cd>0?GOLD:dry?BAD:ArcanaTheme.LIGHT);
        }
        boolean low=denied&&result.equals("CAST_FAILED_INSUFFICIENT_MANA");
        ArcanaTheme.meter(d,layout.x(),layout.manaY(),layout.width(),4,maxMana>0?mana/maxMana:0,low?BAD:MANA);
        if(denied){
            String labelKey="hud.arcanaworld.feedback."+result.toLowerCase(Locale.ROOT);
            Text label=Text.translatable(labelKey);
            if(net.minecraft.client.resource.language.I18n.hasTranslation(labelKey))
                d.drawText(font,font.trimToWidth(label.getString(),Math.max(layout.width(),Math.min(sw/2-12,146))),
                    layout.x(),layout.y()-10,BAD,true);
        }
        if(casting>0&&remaining>0&&castTicks>0&&!castingName.isEmpty()){
            int x=sw/2-36,y=layout.castY();
            d.drawCenteredTextWithShadow(font,font.trimToWidth(castingName,Math.min(150,sw-18)),sw/2,y-10,ArcanaTheme.LIGHT);
            ArcanaTheme.meter(d,x,y,72,3,1-remaining/(double)castTicks,GOLD);
        }
        if(now<hitUntil){
            int cx=sw/2,cy=sh/2;
            d.fill(cx-8,cy-8,cx-5,cy-7,GOLD);d.fill(cx+6,cy-8,cx+9,cy-7,GOLD);
            d.fill(cx-8,cy+7,cx-5,cy+8,GOLD);d.fill(cx+6,cy+7,cx+9,cy+8,GOLD);
        }
    }
    private static String seconds(long ticks){
        return ticks>=200?Long.toString((ticks+19)/20):String.format(Locale.ROOT,"%.1f",Math.ceil(ticks/2.0)/10.0);
    }
    private static void tiny(DrawContext d,MinecraftClient client,String s,int cx,int y,int w,int color){
        var matrices=d.getMatrices();matrices.push();
        try{
            matrices.translate(cx,y,0);matrices.scale(.76f,.76f,1);
            var font=client.textRenderer;
            d.drawCenteredTextWithShadow(font,font.trimToWidth(s,(int)(w/.76f)),0,0,color);
        }finally{matrices.pop();}
    }
}
