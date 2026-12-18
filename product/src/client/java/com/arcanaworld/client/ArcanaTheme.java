package com.arcanaworld.client;

import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Original pack sprites use Minecraft GUI nine-slice metadata, without stretching their corners. */
final class ArcanaTheme {
    static final int GOLD=0xffdfc293, LIGHT=0xffeeeaf0, MUTED=0xffb5b3c7, BLUE=0xff75d8e8;
    static final int WELL=0xff141722, DIVIDER=0xff484154;
    enum Mark { CHARACTER,CULTIVATION,JOURNAL,WORLD,TUNING,TRADE,MACHINE,INFO }
    private static final Identifier MARKS=Identifier.of("arcanaworld","textures/gui/interface_marks.png");
    private ArcanaTheme(){}
    static void mark(DrawContext d,Mark mark,int x,int y,int size){
        d.drawTexture(MARKS,x,y,size,size,mark.ordinal()*16,0,16,16,128,16);
    }
    static void backdrop(DrawContext d,int width,int height){
        d.fillGradient(0,0,width,height,0x99100e1b,0xc0070c15);
        d.fillGradient(0,0,width,Math.min(36,height/4),0x66000000,0x00000000);
    }
    static void card(DrawContext d,int x,int y,int w,int h,int accent,boolean hover){
        if(w<3||h<3)return;
        d.fillGradient(x,y,x+w,y+h,hover?0xff292638:0xff1d1d2b,0xff141622);
        d.fill(x,y,x+w,y+1,0xff454054);
        d.fill(x,y+h-1,x+w,y+h,0xff0b1018);
        d.fill(x,y,x+2,y+h,accent);
        d.fill(x+2,y+1,x+w-1,y+2,0x143cbed2);
    }
    static int schoolColor(String id){
        int split=id.indexOf(':');String school=split<0?id:id.substring(split+1);
        return 0xff000000|switch(school){
            case "fire"->0xf2aa65;case "water"->0x6fd1df;case "earth"->0xc9a477;case "wind"->0xa4d9bd;
            case "plant"->0x9bc67c;case "lightning"->0xb8b9f6;case "ice"->0xb5e3ef;case "metal"->0xc7d0df;
            case "poison"->0xbdce76;case "light"->0xf4dba0;case "shadow"->0xb09bd3;case "sound"->0x7dd2cd;
            case "blood"->0xde8599;case "gravity"->0xbc9eeb;case "spatial"->0x7ee2d8;case "chrono"->0xdcc693;
            case "chaos"->0xda9cda;default->0xc3abc9;
        };
    }
    static void schoolCrest(DrawContext d,String id,int x,int y,int size){
        var schools=com.arcanaworld.magic.MagicSchool.values();
        for(int i=0;i<schools.length;i++)if(schools[i].id().equals(id)){
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/school_crests.png"),x,y,size,size,i*24,0,24,24,408,24);return;
        }
    }
    static void meter(DrawContext d,int x,int y,int w,int h,double fraction,int color){
        if(w<=0||h<=0)return;
        d.fill(x-1,y-1,x+w+1,y+h+1,0xff0c101a);
        d.fillGradient(x,y,x+w,y+h,0xff302a3d,0xff222431);
        int fill=(int)Math.round(w*Math.clamp(fraction,0,1));
        if(fill>0){
            d.fillGradient(x,y,x+fill,y+h,color,0xff000000|((color&0xfefefe)>>1));
            d.fill(x,y,x+fill,y+1,0x88ffffff);
            if(fill<w)d.fill(x+fill-1,y,x+fill,y+h,0xcce9faff);
        }
        if(h>=4)for(int step=24;step<w;step+=24)d.fill(x+step,y+1,x+step+1,y+h,0x30070910);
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
            boolean down=active&&isHovered()&&org.lwjgl.glfw.GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(),0)==1;
            if(!active)art="button_disabled";
            else if(down)art="button_pressed";
            sprite(draw,art,getX(),getY(),getWidth(),getHeight());
            if(chosen)draw.fill(getX()+5,getY()+getHeight()-3,getX()+getWidth()-5,getY()+getHeight()-2,BLUE);
            if(!active)draw.fill(getX()+2,getY()+2,getX()+getWidth()-2,getY()+getHeight()-2,0x77100e16);
            else if(isFocused())draw.fill(getX()+5,getY()+getHeight()-3,getX()+getWidth()-5,getY()+getHeight()-2,GOLD);
            var font=MinecraftClient.getInstance().textRenderer;
            draw.drawCenteredTextWithShadow(font,font.trimToWidth(getMessage().getString(),Math.max(0,getWidth()-8)),
                getX()+getWidth()/2,getY()+(down?1:0)+(getHeight()-font.fontHeight)/2,chosen?0xffffe0bb:active?0xffe4dcee:0xff9c8bad);
        }
    }
}
