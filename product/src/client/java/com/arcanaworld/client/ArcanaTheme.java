package com.arcanaworld.client;

import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Original pack sprites use Minecraft GUI nine-slice metadata, without stretching their corners. */
final class ArcanaTheme {
    static final int GOLD=0xffe9c691, LIGHT=0xfff2e9dd, MUTED=0xffbcb0c9, BLUE=0xff7bcde3;
    static final int WELL=0xff1d192a, DIVIDER=0xff574760;
    enum Mark { CHARACTER,CULTIVATION,JOURNAL,WORLD,TUNING,TRADE,MACHINE,INFO }
    private static final Identifier MARKS=Identifier.of("arcanaworld","textures/gui/interface_marks.png");
    private ArcanaTheme(){}
    static void mark(DrawContext d,Mark mark,int x,int y,int size){
        d.drawTexture(MARKS,x,y,size,size,mark.ordinal()*16,0,16,16,128,16);
    }
    static void meter(DrawContext d,int x,int y,int w,int h,double fraction,int color){
        d.fill(x-1,y-1,x+w+1,y+h+1,0xbb100b16);
        d.fill(x,y,x+w,y+h,0xff3e344d);
        int fill=(int)Math.round(w*Math.clamp(fraction,0,1));
        if(fill>0)d.fill(x,y,x+fill,y+h,color);
    }
    static void sprite(DrawContext draw,String key,int x,int y,int w,int h){
        if(w>0&&h>0)draw.drawGuiTexture(Identifier.of("arcanaworld","arcana/"+key),x,y,w,h);
    }
    static void mana(DrawContext draw,int x,int y,int w,double fraction){
        sprite(draw,"mana_track",x,y,w,8);
        int filled=(int)Math.floor(w*Math.clamp(fraction,0,1));
        if(filled<=0)return;
        draw.enableScissor(x,y,x+filled,y+8);
        try{sprite(draw,"mana_fill",x,y,w,8);}finally{draw.disableScissor();}
    }
    static final class Button extends ButtonWidget {
        private final boolean tab;
        private final BooleanSupplier selected;
        Button(int x,int y,int w,int h,Text title,PressAction action,boolean tab,BooleanSupplier selected){
            super(x,y,w,h,title,action,DEFAULT_NARRATION_SUPPLIER);
            this.tab=tab;this.selected=selected;
        }
        @Override protected void renderWidget(DrawContext draw,int mouseX,int mouseY,float delta){
            boolean chosen=selected.getAsBoolean(), hover=isHovered()||isFocused();
            String art=tab?(chosen?"tab_selected":hover?"tab_hover":"tab_idle"):(hover?"button_hover":"button_idle");
            sprite(draw,art,getX(),getY(),getWidth(),getHeight());
            if(!active)draw.fill(getX()+2,getY()+2,getX()+getWidth()-2,getY()+getHeight()-2,0x77100e16);
            else if(isFocused())draw.fill(getX()+5,getY()+getHeight()-3,getX()+getWidth()-5,getY()+getHeight()-2,GOLD);
            var font=MinecraftClient.getInstance().textRenderer;
            draw.drawCenteredTextWithShadow(font,font.trimToWidth(getMessage().getString(),Math.max(0,getWidth()-8)),
                getX()+getWidth()/2,getY()+(getHeight()-font.fontHeight)/2,chosen?0xffffe0bb:active?0xffe4dcee:0xff9c8bad);
        }
    }
}
