package com.arcanaworld.client;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Compact product HUD: only server-synchronized slots, gating and feedback. */
final class SpellHud {
    private static final Identifier FRAME=Identifier.of("arcanaworld","textures/gui/magitech/skill_frame.png");
    private static final int MANA=0xff58c8cc, GOLD=0xffeec587, TEXT=0xfff0e7d5, DIM=0xff9daab9, BAD=0xffff9d86;
    private long sequence=Long.MIN_VALUE, resultUntil, hitUntil;
    private int lastSlot=1;
    void clear(){sequence=Long.MIN_VALUE;resultUntil=0;hitUntil=0;lastSlot=1;}
    void hit(long now){hitUntil=now+8;}
    void update(NbtCompound state,long now){
        if(!state.contains("cast_feedback_seq"))return;
        long next=state.getLong("cast_feedback_seq");
        if(sequence==next)return;
        sequence=next;
        if(next==0)return;
        int slot=state.getInt("cast_feedback_slot");
        if(slot>=1&&slot<=4)lastSlot=slot;
        resultUntil=now+32;
    }
    void render(DrawContext draw,MinecraftClient client,NbtCompound state,long now,KeyBinding[] bindings){
        if(client.player==null||client.currentScreen!=null||client.options.hudHidden||client.getDebugHud().shouldShowDebugHud())return;
        String active=state.getString("active_school");if(active.isEmpty())return;
        var rows=state.getList("schools",NbtElement.COMPOUND_TYPE);
        NbtCompound school=null;
        for(int i=0;i<rows.size();i++)if(active.equals(rows.getCompound(i).getString("id"))){school=rows.getCompound(i);break;}
        if(school==null)return;
        var font=client.textRenderer;var skills=school.getList("skills",NbtElement.COMPOUND_TYPE);
        int sw=client.getWindow().getScaledWidth(),sh=client.getWindow().getScaledHeight();
        int gap=3,card=Math.clamp((sw-20-gap*3)/4,25,64),span=4*card+3*gap;
        int x=(sw-span)/2,y=Math.max(20,sh-111),h=30;
        int casting=state.getInt("casting_slot"),selected=casting>0?casting:lastSlot;
        String schoolName=Text.translatable("school."+active.replace(':','.')).getString();
        String selectedName="";
        for(int i=0;i<skills.size();i++){
            var row=skills.getCompound(i);int slot=row.getInt("slot");if(slot<1||slot>4)continue;
            int a=x+(slot-1)*(card+gap);String id=row.getString("id");
            if(id.isEmpty())continue;
            String name=Text.translatable("skill."+id.replace(':','.')).getString();
            if(slot==selected)selectedName=name;
            draw.drawTexture(FRAME,a,y,card,h,0,0,32,32,32,32);
            long cooldown=row.getLong("cooldown");boolean unlocked=row.getBoolean("unlocked");
            boolean dry=state.getDouble("mana")<row.getInt("mana_cost");
            int border=slot==casting?MANA:slot==selected?GOLD:0xff607480;
            draw.drawBorder(a,y,card,h,border);
            draw.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+Identifier.of(id).getPath()+".png"),
                a+4,y+5,16,16,0,0,32,32,32,32);
            if(!unlocked||cooldown>0||dry)draw.fill(a+3,y+4,a+21,y+22,0x990a131e);
            String key=bindings[slot-1].isUnbound()?"–":bindings[slot-1].getBoundKeyLocalizedText().getString();
            draw.drawText(font,font.trimToWidth(key,card-8),a+4,y+20,slot==selected?GOLD:DIM,true);
            if(card>=46){
                String status=unlocked?(cooldown>0?seconds(cooldown):Integer.toString(row.getInt("mana_cost"))):"×";
                draw.drawText(font,font.trimToWidth(status,card-26),a+23,y+7,!unlocked?DIM:cooldown>0?GOLD:dry?BAD:MANA,true);
            }else if(cooldown>0){
                draw.drawCenteredTextWithShadow(font,seconds(cooldown),a+card/2,y+8,GOLD);
            }
        }
        String header=schoolName+(state.getBoolean("fixture")?" [TEST]":"")+(selectedName.isEmpty()?"":"  /  "+selectedName);
        draw.drawCenteredTextWithShadow(font,font.trimToWidth(header,span-4),sw/2,y-12,TEXT);
        double mana=Math.clamp(state.getDouble("mana")/Math.max(1,state.getInt("max_mana")),0,1);
        draw.fill(x,y+h+3,x+span,y+h+8,0xe6172431);
        draw.fill(x+1,y+h+4,x+1+(int)((span-2)*mana),y+h+7,MANA);
        if(casting>0){
            long remaining=state.getLong("startup");
            String status=remaining>0?Text.translatable("hud.arcanaworld.casting",seconds(remaining)).getString()
                :Text.translatable("hud.arcanaworld.channeling").getString();
            centered(draw,client,status,sw/2,y+h+11,span,MANA);
        }else if(now<resultUntil){
            String result=state.getString("cast_feedback");
            if(!result.isEmpty()){
                boolean positive=result.equals("CAST_RELEASED")||result.equals("CAST_STARTED");
                centered(draw,client,Text.translatable("hud.arcanaworld.feedback."+result.toLowerCase(Locale.ROOT)).getString(),
                    sw/2,y+h+11,span,positive?MANA:BAD);
            }
        }else{
            String totals=Text.translatable("hud.arcanaworld.mana",Math.round(state.getDouble("mana")),state.getInt("max_mana")).getString();
            centered(draw,client,totals,sw/2,y+h+11,span,DIM);
        }
        if(now<hitUntil){
            int cx=sw/2,cy=sh/2;
            draw.fill(cx-8,cy-8,cx-5,cy-7,GOLD);draw.fill(cx+6,cy-8,cx+9,cy-7,GOLD);
            draw.fill(cx-8,cy+7,cx-5,cy+8,GOLD);draw.fill(cx+6,cy+7,cx+9,cy+8,GOLD);
        }
    }
    private static String seconds(long ticks){return String.format(Locale.ROOT,"%.1fs",Math.ceil(ticks/2.0)/10.0);}
    private static void centered(DrawContext draw,MinecraftClient client,String value,int x,int y,int span,int color){
        draw.drawCenteredTextWithShadow(client.textRenderer,client.textRenderer.trimToWidth(value,span),x,y,color);
    }
}
