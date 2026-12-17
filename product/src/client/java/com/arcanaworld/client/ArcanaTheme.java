package com.arcanaworld.client;

import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Original pack sprites use Minecraft GUI nine-slice metadata, without stretching their corners. */
final class ArcanaTheme {
    private ArcanaTheme(){}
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
            var font=MinecraftClient.getInstance().textRenderer;
            draw.drawCenteredTextWithShadow(font,font.trimToWidth(getMessage().getString(),Math.max(0,getWidth()-8)),
                getX()+getWidth()/2,getY()+(getHeight()-font.fontHeight)/2,chosen?0xffffe0bb:active?0xffe4dcee:0xff9c8bad);
        }
    }
}
