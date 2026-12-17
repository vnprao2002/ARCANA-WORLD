package com.arcanaworld.client;

import com.arcanaworld.network.SelectSchoolPayload;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Listens to live server slot data. School tabs remain keyboard accessible. */
final class SkillBookScreen extends Screen {
    private static final Identifier FRAME=Identifier.of("arcanaworld","textures/gui/magitech/skill_frame.png");
    private int left,top,panelWidth,panelHeight,rowHeight;
    SkillBookScreen(){super(Text.translatable("screen.arcanaworld.skills"));}
    @Override public boolean shouldPause(){return false;}
    @Override protected void init(){
        panelWidth=Math.min(352,width-14);panelHeight=Math.min(218,height-14);
        left=(width-panelWidth)/2;top=(height-panelHeight)/2;
        rowHeight=Math.clamp((panelHeight-72)/4,18,32);
        var state=ArcanaPresentation.stateSnapshot();var schools=state.getList("schools",NbtElement.COMPOUND_TYPE);
        int count=schools.size(),w=(panelWidth-20-Math.max(0,count-1)*3)/Math.max(1,count);
        for(int i=0;i<count;i++){
            String id=schools.getCompound(i).getString("id");
            String name=Text.translatable("school."+id.replace(':','.')).getString();
            var button=ButtonWidget.builder(Text.literal(textRenderer.trimToWidth(name,Math.max(0,w-6))),b->{
                if(ClientPlayNetworking.canSend(SelectSchoolPayload.ID))ClientPlayNetworking.send(new SelectSchoolPayload(Identifier.of(id)));
            }).dimensions(left+10+i*(w+3),top+19,w,17).build();
            addDrawableChild(button);
        }
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"),button->close())
            .dimensions(width/2-34,top+panelHeight-20,68,16).build());
    }
    @Override public void render(DrawContext draw,int mouseX,int mouseY,float delta){
        draw.fill(0,0,width,height,0x550b1017);
        draw.fill(left,top,left+panelWidth,top+panelHeight,0xf313202b);
        draw.drawBorder(left,top,panelWidth,panelHeight,0xff61878b);
        draw.fill(left+4,top+2,left+panelWidth-4,top+4,0xffaa8056);
        draw.drawCenteredTextWithShadow(textRenderer,getTitle(),width/2,top+7,0xfff1cb92);
        var state=ArcanaPresentation.stateSnapshot();String active=state.getString("active_school");
        var schools=state.getList("schools",NbtElement.COMPOUND_TYPE);NbtCompound selected=null;
        for(int i=0;i<schools.size();i++)if(schools.getCompound(i).getString("id").equals(active))selected=schools.getCompound(i);
        if(selected!=null){
            String mastery=String.format(Locale.ROOT,"Mastery %d",selected.getInt("mastery_level"));
            String name=Text.translatable("school."+active.replace(':','.')).getString();
            draw.drawText(textRenderer,textRenderer.trimToWidth(name+"  /  "+mastery,panelWidth-20),left+10,top+39,0xff8ad7d5,false);
            var skills=selected.getList("skills",NbtElement.COMPOUND_TYPE);
            draw.enableScissor(left+3,top+50,left+panelWidth-3,top+panelHeight-23);
            try{
                for(int i=0;i<skills.size()&&i<4;i++){
                    var skill=skills.getCompound(i);String id=skill.getString("id");if(id.isEmpty())continue;
                    int row=top+51+i*rowHeight,w=panelWidth-20,pad=Math.min(rowHeight-4,24);
                    draw.fill(left+10,row,left+10+w,row+rowHeight-2,0xff223542);
                    draw.fill(left+10,row,left+11,row+rowHeight-2,skill.getBoolean("unlocked")?0xff81bcb4:0xff5c6373);
                    draw.drawTexture(FRAME,left+13,row+1,pad+2,pad+2,0,0,32,32,32,32);
                    draw.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+Identifier.of(id).getPath()+".png"),
                        left+14,row+2,pad,pad,0,0,32,32,32,32);
                    int tx=left+pad+21,bodyWidth=panelWidth-pad-31;
                    int slot=skill.getInt("slot");
                    String heading="["+ArcanaPresentation.boundKey(slot)+"] "+Text.translatable("skill."+id.replace(':','.')).getString();
                    draw.drawText(textRenderer,textRenderer.trimToWidth(heading,bodyWidth),tx,row+3,
                        skill.getBoolean("unlocked")?0xfff2e4d2:0xff99a7b5,false);
                    if(rowHeight>=23){
                        long cd=skill.getLong("cooldown");
                        String details=Text.translatable(skill.getBoolean("unlocked")?"screen.arcanaworld.skill_cost":"screen.arcanaworld.skill_locked",
                            skill.getInt("mana_cost"),cd/20.0,slot).getString();
                        draw.drawText(textRenderer,textRenderer.trimToWidth(details,bodyWidth),tx,row+13,cd>0?0xffeec587:0xffa8c4c7,false);
                    }
                }
            }finally{draw.disableScissor();}
        }else draw.drawText(textRenderer,Text.translatable("screen.arcanaworld.no_school"),left+12,top+55,0xffc4d0d4,false);
        super.render(draw,mouseX,mouseY,delta);
    }
}
