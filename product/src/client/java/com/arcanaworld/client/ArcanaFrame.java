package com.arcanaworld.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.text.Text;

/** One screen shell: scaled geometry, clipped reading area and normal Minecraft focus/narration. */
abstract class ArcanaFrame extends Screen {
    protected final Screen previous;
    protected int left,top,w,h,bodyTop,bodyBottom,scroll,flow,contentHeight;
    private static final int PAD=10;
    ArcanaFrame(Text title,Screen previous){super(title);this.previous=previous;}
    static Text ui(String key,Object... args){return Text.translatable("ui.arcanaworld."+key,args);}
    @Override public final void renderBackground(DrawContext draw,int mx,int my,float delta){}
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){if(client!=null)client.setScreen(previous);}
    @Override protected final void init(){
        w=Math.min(width-8,356);h=Math.min(height-8,234);left=(width-w)/2;top=(height-h)/2;
        bodyTop=top+(h<134?40:50);bodyBottom=top+h-25;
        layout();
    }
    protected abstract void layout();
    protected void heading(DrawContext d){
        d.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(getTitle().getString(),w-22),width/2,top+8,ArcanaTheme.GOLD);
    }
    protected abstract void content(DrawContext d,int mx,int my,float delta);
    protected int innerX(){return left+PAD;}
    protected int innerW(){return w-2*PAD-4;}
    protected ArcanaTheme.Button action(int x,int y,int width,Text label,Runnable run){
        var b=new ArcanaTheme.Button(x,y,width,17,label,key->run.run(),false,()->false);
        b.setTooltip(Tooltip.of(label));return addDrawableChild(b);
    }
    protected ArcanaTheme.Button tab(int x,int y,int width,Text label,Runnable run,boolean selected){
        var b=new ArcanaTheme.Button(x,y,width,17,label,key->run.run(),true,()->selected);
        b.setTooltip(Tooltip.of(label));return addDrawableChild(b);
    }
    protected void done(){action(left+w-74,top+h-21,64,Text.translatable("gui.done"),this::close);}
    protected void resetLayout(){scroll=0;contentHeight=0;clearChildren();init();}
    protected void gap(int pixels){flow+=pixels;}
    protected void section(DrawContext d,Text title){
        if(flow>bodyTop-scroll)flow+=3;
        line(d,title,ArcanaTheme.GOLD);
        d.fill(innerX(),flow,innerX()+innerW(),flow+1,ArcanaTheme.DIVIDER);flow+=5;
    }
    protected void line(DrawContext d,Text text,int color){line(d,text,color,innerX(),innerW());}
    protected void line(DrawContext d,Text text,int color,int x,int maxWidth){
        for(var run:textRenderer.wrapLines(text,Math.max(1,maxWidth))){
            d.drawText(textRenderer,run,x,flow,color,false);flow+=textRenderer.fontHeight+3;
        }
    }
    protected void meter(DrawContext d,double value,int color){
        ArcanaTheme.meter(d,innerX()+1,flow+2,innerW()-2,4,value,color);flow+=11;
    }
    @Override public final void render(DrawContext d,int mx,int my,float delta){
        d.fill(0,0,width,height,0x73100e1a);
        ArcanaTheme.sprite(d,"panel",left,top,w,h);
        ArcanaTheme.sprite(d,"crest",width/2-17,top-3,34,11);
        heading(d);
        if(bodyBottom>bodyTop){
            d.fill(innerX()-2,bodyTop-2,left+w-PAD+2,bodyBottom+1,ArcanaTheme.WELL);
            flow=bodyTop-scroll;
            d.enableScissor(innerX(),bodyTop,left+w-PAD+1,bodyBottom);
            try{content(d,mx,my,delta);}finally{d.disableScissor();}
            contentHeight=flow-bodyTop+scroll;
            scroll=Math.min(scroll,Math.max(0,contentHeight-(bodyBottom-bodyTop)));
            if(contentHeight>bodyBottom-bodyTop){
                int visible=bodyBottom-bodyTop,thumb=Math.max(5,visible*visible/contentHeight);
                int y=bodyTop+scroll*(visible-thumb)/Math.max(1,contentHeight-visible);
                d.fill(left+w-PAD-2,bodyTop,left+w-PAD,bodyBottom,0xff382d42);
                d.fill(left+w-PAD-2,y,left+w-PAD,y+thumb,ArcanaTheme.GOLD);
            }else scroll=0;
        }
        super.render(d,mx,my,delta);
    }
    private boolean move(int delta){
        int max=Math.max(0,contentHeight-(bodyBottom-bodyTop)),at=Math.clamp(scroll+delta,0,max);
        if(at==scroll)return false;
        scroll=at;return true;
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        return y>=bodyTop&&y<bodyBottom&&move((int)(-Math.signum(vertical)*20))||super.mouseScrolled(x,y,horizontal,vertical);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN&&move(Math.max(16,bodyBottom-bodyTop-12)))return true;
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP&&move(-Math.max(16,bodyBottom-bodyTop-12)))return true;
        return super.keyPressed(key,scan,modifiers);
    }
}
