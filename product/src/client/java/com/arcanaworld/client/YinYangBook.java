package com.arcanaworld.client;

import com.arcanaworld.magic.yinyang.YinYangRules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** A compact two-page book for the optional pilot; does not add a school to the canonical book. */
final class YinYangBook extends Screen {
    private final Screen back;
    private boolean yang, picked;
    YinYangBook(Screen back){super(Text.translatable("school.arcanaworld.yin_yang"));this.back=back;}
    @Override protected void init(){
        if(!picked)yang=ArcanaPresentation.stateView().getCompound("yin_yang").getBoolean("stance_alternate");
        int button=Math.min(90,(width-24)/2);
        addDrawableChild(ButtonWidget.builder(Text.translatable("ui.arcanaworld.yin_yang.other_form"),w->{yang=!yang;picked=true;})
            .dimensions(width/2-button-3,height-22,button,18).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"),w->close()).dimensions(width/2+3,height-22,button,18).build());
    }
    @Override public void render(DrawContext d,int mx,int my,float delta){
        super.render(d,mx,my,delta);
        var active=ArcanaPresentation.stateView().getCompound("yin_yang");
        boolean live=active.getBoolean("stance_alternate")==yang;
        int w=Math.min(width-16,240),x=(width-w)/2;
        int tint=yang?0xffffca76:0xffc3acff;
        d.drawCenteredTextWithShadow(textRenderer,title,width/2,7,tint);
        var form=YinYangRules.Form.valueOf(yang?"YANG":"YIN");
        var label=Text.translatable("ui.arcanaworld.yin_yang.form_"+(yang?"yang":"yin"));
        d.drawCenteredTextWithShadow(textRenderer,label,width/2,19,tint);
        int h=Math.max(13,Math.min(25,(height-62)/4));
        var snapshot=active.getList("skills",NbtElement.COMPOUND_TYPE);
        for(var spec:YinYangRules.skills(form)){
            int y=30+(spec.slot()-1)*h;
            d.fill(x,y,x+w,y+h-1,0xdc1b1726);
            int size=Math.min(h-2,16);
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+Identifier.of(spec.id()).getPath()+".png"),
                x+3,y+1,size,size,0,0,32,32,32,32);
            var row=Text.translatable("skill."+spec.id().replace(':','.')).getString();
            String suffix=spec.mana()+" MP";
            if(live&&snapshot.size()>=spec.slot()){
                long cd=snapshot.getCompound(spec.slot()-1).getLong("cooldown");
                suffix=cd>0?ArcanaHudOverlay.formatCooldown(cd):ArcanaPresentation.boundKey(spec.slot())+" · "+suffix;
            }
            d.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(row,Math.max(8,w-35-textRenderer.getWidth(suffix))),x+size+7,y+2,tint);
            d.drawTextWithShadow(textRenderer,suffix,x+w-5-textRenderer.getWidth(suffix),y+2,0xffe0d9dc);
        }
        if(height>100){
            var line=Text.translatable("ui.arcanaworld.yin_yang.switch",ArcanaPresentation.innateKey());
            d.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(line.getString(),w),width/2,Math.min(height-34,34+h*4),0xffbab0c9);
        }
    }
    @Override public void close(){if(client!=null)client.setScreen(back);}
    @Override public boolean shouldPause(){return false;}
}
