package com.arcanaworld.client.gui.widget;

import com.arcanaworld.client.gui.theme.InterfaceTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

public final class InterfaceButton extends PressableWidget {
    private final Runnable action;
    private boolean pressed,selected,primary;
    public InterfaceButton(int x,int y,int width,int height,Text text,Runnable action){super(x,y,width,height,text);this.action=action;}
    public InterfaceButton selected(boolean value){selected=value;return this;}
    public InterfaceButton primary(){primary=true;return this;}
    @Override public void onPress(){action.run();}
    @Override public void onClick(double x,double y){pressed=true;super.onClick(x,y);}
    @Override public void onRelease(double x,double y){pressed=false;super.onRelease(x,y);}
    @Override protected void renderWidget(DrawContext c,int mx,int my,float delta){
        String state=!active?"disabled":pressed?"pressed":isHovered()||isFocused()?"hover":"normal";
        InterfaceTheme.frame(c,(primary?"button_":"secondary_")+state,getX(),getY(),width,height);
        if(selected)c.drawBorder(getX(),getY(),width,height,InterfaceTheme.SELECTED);
        if(isFocused())c.drawBorder(getX()+2,getY()+2,width-4,height-4,InterfaceTheme.TEXT);
        drawMessage(c,MinecraftClient.getInstance().textRenderer,active?InterfaceTheme.TEXT:0xFFB4B9C2);
    }
    @Override protected void appendClickableNarrations(NarrationMessageBuilder builder){appendDefaultNarrations(builder);}
}
