package com.arcanaworld.client;

import com.arcanaworld.network.SelectSchoolPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Reads server-owned school/skill/Mastery state; no local unlock, cost or cooldown authority. */
final class SkillBookScreen extends Screen {
    SkillBookScreen(){super(Text.translatable("screen.arcanaworld.skills"));}
    @Override public boolean shouldPause(){return false;}
    @Override protected void init(){
        var state=ArcanaPresentation.stateSnapshot();var schools=state.getList("schools",NbtElement.COMPOUND_TYPE);
        int start=Math.max(8,width/2-180);
        for(int i=0;i<schools.size();i++){
            String id=schools.getCompound(i).getString("id");
            var button=ButtonWidget.builder(Text.translatable("school."+id.replace(':','.')),b->{
                if(ClientPlayNetworking.canSend(SelectSchoolPayload.ID))ClientPlayNetworking.send(new SelectSchoolPayload(Identifier.of(id)));
            }).dimensions(start+72*i,Math.max(8,height/2-108),70,20).build();
            addDrawableChild(button);
        }
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"),button->close()).dimensions(width/2-45,Math.min(height-24,height/2+108),90,20).build());
    }
    @Override public void render(DrawContext draw,int mouseX,int mouseY,float delta){
        int x=Math.max(4,width/2-186),y=Math.max(4,height/2-116),w=Math.min(372,width-8);
        draw.fill(x,y,x+w,Math.min(height-4,y+232),0xf21c242e);draw.fill(x,y,x+2,Math.min(height-4,y+232),0xffb57949);
        var state=ArcanaPresentation.stateSnapshot();String active=state.getString("active_school");
        var schools=state.getList("schools",NbtElement.COMPOUND_TYPE);NbtCompound selected=null;
        for(int i=0;i<schools.size();i++)if(schools.getCompound(i).getString("id").equals(active))selected=schools.getCompound(i);
        if(selected!=null){
            draw.drawText(textRenderer,Text.translatable("screen.arcanaworld.mastery",selected.getInt("mastery_level"),selected.getLong("mastery_exp")/1000d),x+10,y+36,0xff99cbd0,false);
            var skills=selected.getList("skills",NbtElement.COMPOUND_TYPE);
            for(int i=0;i<skills.size();i++){
                var skill=skills.getCompound(i);String id=skill.getString("id");int row=y+55+i*34;
                draw.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+Identifier.of(id).getPath()+".png"),x+8,row,0,0,32,32,32,32);
                draw.drawText(textRenderer,Text.translatable("skill."+id.replace(':','.')),x+48,row+2,skill.getBoolean("unlocked")?0xffe0e6e9:0xff7b858b,false);
                draw.drawText(textRenderer,Text.translatable(skill.getBoolean("unlocked")?"screen.arcanaworld.skill_cost":"screen.arcanaworld.skill_locked",
                    skill.getInt("mana_cost"),skill.getLong("cooldown")/20d,skill.getInt("slot")),x+48,row+16,0xffa8b5ba,false);
            }
        }else draw.drawText(textRenderer,Text.translatable("screen.arcanaworld.no_school"),x+12,y+55,0xffc4d0d4,false);
        super.render(draw,mouseX,mouseY,delta);
    }
}
