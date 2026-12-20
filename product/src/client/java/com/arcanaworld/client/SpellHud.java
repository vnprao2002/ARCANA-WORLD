package com.arcanaworld.client;

import com.arcanaworld.presentation.CastFeedbackLabel;
import com.arcanaworld.presentation.HudLayout;
import com.arcanaworld.presentation.InnateTimers;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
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
    HudLayout render(DrawContext d,MinecraftClient client,NbtCompound state,long now,HudClearance clearance){
        if(!ArcanaPresentation.hudVisible(client))return null;
        var supplemental=state.getCompound("yin_yang");
        var school=supplemental.contains("revision")?supplemental:ArcanaPresentation.activeRow(state);
        if(school==null)return null;
        var font=client.textRenderer;
        var skills=school.getList("skills",NbtElement.COMPOUND_TYPE);
        int sw=client.getWindow().getScaledWidth(),sh=client.getWindow().getScaledHeight();
        if(sw<116||sh<102)return null;
        int casting=state.getInt("casting_slot"),maxMana=state.getInt("max_mana");
        double mana=state.getDouble("mana");
        long remaining=state.getLong("startup");
        String result=state.getString("cast_feedback");
        boolean denied=!result.isEmpty()&&!result.equals("CAST_RELEASED")&&!result.equals("CAST_STARTED")&&now<resultUntil;
        boolean active=SpellTargetingPreview.targeting()||state.getBoolean("in_combat")||casting>0||now<resultUntil||mana<maxMana-.001;
        if(!active&&!ArcanaUiSettings.enabled(ArcanaUiSettings.Option.SPELLS_ALWAYS))return null;
        var layout=clearance.fit();
        String castingName="";
        int castTicks=0;
        for(int i=0;i<skills.size();i++){
            var skill=skills.getCompound(i);int slot=skill.getInt("slot");if(slot<1||slot>4)continue;
            String id=skill.getString("id");
            var skillId=Identifier.tryParse(id);if(skillId==null||id.isBlank())continue;
            if(slot==casting){castingName=Text.translatable("skill."+id.replace(':','.')).getString();castTicks=skill.getInt("windup");}
            if(!layout.strip().present())continue;
            int x=layout.x()+(slot-1)*(layout.slot()+HudLayout.GAP),y=layout.y();
            int side=layout.slot(),art=Math.min(16,side-4),icon=(side-art)/2;
            long cd=Math.max(0,skill.getLong("cooldown"));
            boolean unlocked=skill.getBoolean("unlocked"),dry=mana<skill.getInt("mana_cost");
            ArcanaTheme.sprite(d,!unlocked?"slot_locked":slot==casting||SpellTargetingPreview.activeSlot()==slot-1?"slot_selected":"slot_idle",x,y,side,side);
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+skillId.getPath()+".png"),
                x+icon,y+icon,art,art,0,0,32,32,32,32);
            if(!unlocked||dry)d.fill(x+2,y+2,x+side-2,y+side-2,0xaa14101d);
            else if(cd>0){
                long full=skill.getLong("cooldown_total");
                // Older servers provide remaining time only: use a fixed curtain instead of inventing a percentage.
                int cover=full>0?(int)Math.ceil((side-4)*Math.clamp(cd/(double)full,0,1)):side-4;
                d.fill(x+2,y+side-2-cover,x+side-2,y+side-2,0xb3111221);
                d.fill(x+2,y+side-2-cover,x+side-2,y+side-1-cover,0x7775cddd);
            }
            if(slot==4&&unlocked){d.fill(x+1,y+1,x+5,y+2,0xffbc965e);d.fill(x+side-5,y+1,x+side-1,y+2,0xffbc965e);}
            if(slot==casting&&castTicks>0){
                int fill=(int)Math.round((side-6)*(1-Math.clamp(remaining/(double)castTicks,0,1)));
                if(fill>0)d.fill(x+3,y+side-2,x+3+fill,y+side-1,GOLD);
            }
            String status=!unlocked?"×":cd>0?seconds(cd):ArcanaPresentation.boundKey(slot);
            tiny(d,client,status,x+side/2,y+side-8,side-2,!unlocked?ArcanaTheme.MUTED:cd>0?GOLD:dry?BAD:ArcanaTheme.LIGHT);
        }
        if(layout.strip().present()){
            passive(d,client,school,layout);
            boolean low=denied&&result.equals("CAST_FAILED_INSUFFICIENT_MANA");
            ArcanaTheme.meter(d,layout.x(),layout.manaY(),layout.width(),4,maxMana>0?mana/maxMana:0,low?BAD:MANA);
        }
        boolean feedback=denied&&casting==0&&layout.feedback().present()&&!SpellTargetingPreview.targeting();
        if(feedback){
            var box=layout.feedback();
            String key=CastFeedbackLabel.key(result,state.getInt("cast_feedback_slot"),
                supplemental.contains("revision")&&state.contains("cast_feedback_slot"));
            if(net.minecraft.client.resource.language.I18n.hasTranslation(key))
                d.drawText(font,font.trimToWidth(Text.translatable(key).getString(),box.width()),box.x(),box.y(),BAD,true);
        }
        boolean windup=casting>0&&remaining>0&&castTicks>0&&!castingName.isEmpty()&&layout.cast().present()&&!SpellTargetingPreview.targeting();
        if(windup){
            var band=layout.cast();int meter=Math.min(casting==4?100:72,band.width()-2);
            d.drawCenteredTextWithShadow(font,font.trimToWidth(castingName,band.width()-2),sw/2,band.y(),ArcanaTheme.LIGHT);
            ArcanaTheme.meter(d,sw/2-meter/2,band.bottom()-4,meter,3,1-Math.clamp(remaining/(double)castTicks,0,1),GOLD);
        }
        if(now<hitUntil){
            int cx=sw/2,cy=sh/2;
            d.fill(cx-8,cy-8,cx-5,cy-7,GOLD);d.fill(cx+6,cy-8,cx+9,cy-7,GOLD);
            d.fill(cx-8,cy+7,cx-5,cy+8,GOLD);d.fill(cx+6,cy+7,cx+9,cy+8,GOLD);
        }
        return new HudLayout(layout.strip(),layout.slot(),windup?layout.cast():HudLayout.Box.NONE,
            feedback?layout.feedback():HudLayout.Box.NONE);
    }
    private static void passive(DrawContext d,MinecraftClient client,NbtCompound row,HudLayout layout){
        if(row.contains("revision")){
            int side=layout.slot(),x=layout.x()+layout.width()-side,y=layout.y();
            boolean yang=row.getBoolean("stance_alternate");
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/passive_socket.png"),x,y,side,side,0,0,32,32,32,32);
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/yin_yang_shift_"+(yang?"yang":"yin")+".png"),
                x+2,y+2,side-4,side-4,0,0,32,32,32,32);
            long cd=row.getLong("stance_cooldown");
            d.fill(x+2,y+side-8,x+side-2,y+side-1,0xbb151124);
            tiny(d,client,cd>0?seconds(cd):ArcanaPresentation.innateKey(),x+side/2,y+side-8,side-1,cd>0?GOLD:yang?0xffffc66e:0xffc0aeff);
            return;
        }
        var book=ArcanaGrimoire.catalog();
        if(book==null)return;
        var school=com.arcanaworld.magic.MagicSchool.byId(row.getString("id"));
        var entry=book.schools().get(school);
        if(entry==null)return;
        int side=layout.slot(),x=layout.x()+layout.width()-side,y=layout.y();
        int tint=ArcanaTheme.schoolColor(school.id());
        var timers=InnateTimers.from(school.id(),school.passiveType().name(),row.getLong("passive_cooldown"),row.getLong("stance_cooldown"));
        long cd=timers.primaryTicks();
        String label="";
        switch(school.passiveType()){
            case ALWAYS -> label="+";
            case STANCE -> {
                boolean pulse=timers.manual()==InnateTimers.Manual.ACTIVATE;
                String mode=row.getBoolean("stance_alternate")?"II":"I";
                label=ArcanaPresentation.innateKey()+(pulse?"":" "+mode);
                if(timers.separateProc()&&cd>0)label=mode+" "+InnateTimers.compactSeconds(cd);
            }
            case CONDITIONAL -> label="*";
            case ACCUMULATION -> {
                int charge=row.getInt("passive_charge");
                int cap=switch(school){case LIGHTNING->4;case CHRONO->2;default->3;};
                label=charge+"/"+cap;
                if(charge>=cap)tint=GOLD;
                for(int i=0;i<cap;i++)d.fill(x+side*i/cap,y-2,x+side*(i+1)/cap-1,y,i<charge?tint:0xff414152);
            }
        }
        d.drawTexture(Identifier.of("arcanaworld","textures/gui/passive_socket.png"),x,y,side,side,0,0,32,32,32,32);
        d.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+Identifier.of(entry.passiveId()).getPath()+".png"),
            x+2,y+2,side-4,side-4,0,0,32,32,32,32);
        if(cd>0)d.fill(x+3,y+3,x+side-3,y+side-3,0xa1131022);
        d.fill(x+2,y+side-8,x+side-2,y+side-1,0xb0121122);
        if(timers.separateProc()){
            // The upper, explicitly marked badge is the on-hit recharge: never disables the manual key.
            d.fill(x+2,y+1,x+side-2,y+8,0x94191522);
            String proc=InnateUi.mark("ambush")+InnateTimers.compactSeconds(timers.procTicks());
            tiny(d,client,proc,x+side/2,y+2,side-3,0xffd2b9e7,.66f);
            tiny(d,client,label,x+side/2,y+side-8,side-1,cd>0?GOLD:tint,.66f);
        }else tiny(d,client,cd>0?seconds(cd):label,x+side/2,y+side-8,side-1,cd>0?GOLD:tint);
    }
    private static String seconds(long ticks){
        return ticks>=200?Long.toString((ticks+19)/20):String.format(Locale.ROOT,"%.1f",Math.ceil(ticks/2.0)/10.0);
    }
    private static void tiny(DrawContext d,MinecraftClient client,String s,int cx,int y,int w,int color){
        tiny(d,client,s,cx,y,w,color,.76f);
    }
    private static void tiny(DrawContext d,MinecraftClient client,String s,int cx,int y,int w,int color,float scale){
        var matrices=d.getMatrices();matrices.push();
        try{
            matrices.translate(cx,y,0);matrices.scale(scale,scale,1);
            var font=client.textRenderer;
            d.drawCenteredTextWithShadow(font,font.trimToWidth(s,(int)(w/scale)),0,0,color);
        }finally{matrices.pop();}
    }
}
