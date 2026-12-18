package com.arcanaworld.client.gui.theme;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Shared logical-pixel rendering. No gameplay mutation, allocation-heavy IO or durability work. */
public final class InterfaceTheme {
    public static final int BACKGROUND=0xFF171B24,PANEL=0xFF292F3B,BORDER=0xFF515B6A,PRIMARY=0xFF9575CD,SELECTED=0xFFD5B35C,
        SUCCESS=0xFF65B879,DANGER=0xFFCF5C5C,MANA=0xFF4BAACD,DISABLED=0xFF777D87,TEXT=0xFFE7EAF0;
    public static final Identifier ATLAS=Identifier.of("arcanaworld","textures/gui/interface_widgets.png");
    public static void sprite(DrawContext c,String name,int x,int y,int w,int h){
        if(w<=0||h<=0)return;var r=InterfaceSprites.REGIONS.get(name);if(r==null)throw new IllegalArgumentException(name);
        RenderSystem.enableBlend();c.drawTexture(ATLAS,x,y,w,h,(float)r.x(),(float)r.y(),r.width(),r.height(),256,256);
    }
    public static void frame(DrawContext c,String name,int x,int y,int w,int h){
        if(w<=0||h<=0)return;var r=InterfaceSprites.REGIONS.get(name);int b=r.border();if(b==0){sprite(c,name,x,y,w,h);return;}
        int bx=Math.min(b,w/2),by=Math.min(b,h/2);int[] dx={x,x+bx,x+w-bx},dy={y,y+by,y+h-by};
        int[] dw={bx,w-2*bx,bx},dh={by,h-2*by,by},sx={r.x(),r.x()+b,r.x()+r.width()-b},sy={r.y(),r.y()+b,r.y()+r.height()-b};
        int[] sw={b,r.width()-2*b,b},sh={b,r.height()-2*b,b};RenderSystem.enableBlend();
        for(int row=0;row<3;row++)for(int col=0;col<3;col++)if(dw[col]>0&&dh[row]>0)c.drawTexture(ATLAS,dx[col],dy[row],dw[col],dh[row],(float)sx[col],(float)sy[row],sw[col],sh[row],256,256);
    }
    public static void progress(DrawContext c,String color,int x,int y,int w,int h,double ratio){
        frame(c,"progress_track",x,y,w,h);double safe=Double.isFinite(ratio)?Math.max(0,Math.min(1,ratio)):0;
        sprite(c,"progress_"+color,x+2,y+2,(int)((w-4)*safe),Math.max(0,h-4));
    }
    private InterfaceTheme(){}
}
