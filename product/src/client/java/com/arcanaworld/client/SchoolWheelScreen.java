package com.arcanaworld.client;

import com.arcanaworld.network.SelectSchoolPayload;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Up to five awakened schools. Browsing/opening never equips one by itself. */
final class SchoolWheelScreen extends Screen {
    private final KeyBinding binding;
    private final List<ArcanaTheme.Button> sectors=new ArrayList<>();
    private final List<String> ids=new ArrayList<>();
    SchoolWheelScreen(KeyBinding binding){super(ArcanaFrame.ui("wheel.title"));this.binding=binding;}
    @Override public boolean shouldPause(){return false;}
    @Override public void renderBackground(DrawContext d,int x,int y,float delta){}
    @Override protected void init(){
        sectors.clear();ids.clear();
        var rows=ArcanaPresentation.stateView().getList("schools",NbtElement.COMPOUND_TYPE);
        for(int i=0;i<Math.min(5,rows.size());i++)ids.add(rows.getCompound(i).getString("id"));
        int cx=width/2,cy=height/2,radius=Math.clamp(Math.min(width,height)/3,25,54),w=Math.min(61,(width-10)/3);
        for(int i=0;i<ids.size();i++){
            double angle=-Math.PI/2+Math.TAU*i/ids.size();
            int x=Math.clamp(cx+(int)Math.round(radius*Math.cos(angle))-w/2,4,width-w-4);
            int y=Math.clamp(cy+(int)Math.round(radius*Math.sin(angle))-9,7,height-25);
            String id=ids.get(i);
            var name=ArcanaPresentation.schoolName(id);
            var b=new ArcanaTheme.Button(x,y,w,18,name,button->choose(id),true,()->id.equals(ArcanaPresentation.activeSchool()));
            b.setTooltip(Tooltip.of(name));sectors.add(addDrawableChild(b));
        }
    }
    private void choose(String id){
        if(!id.equals(ArcanaPresentation.activeSchool())&&ClientPlayNetworking.canSend(SelectSchoolPayload.ID)){
            var selected=Identifier.tryParse(id);
            if(selected!=null)ClientPlayNetworking.send(new SelectSchoolPayload(selected));
        }
        close();
    }
    private void release(){
        double x=client.mouse.getX()*width/client.getWindow().getWidth();
        double y=client.mouse.getY()*height/client.getWindow().getHeight();
        for(int i=0;i<sectors.size();i++)if(sectors.get(i).isMouseOver(x,y)){choose(ids.get(i));return;}
        close();
    }
    @Override public boolean keyReleased(int key,int scan,int modifiers){
        if(binding.matchesKey(key,scan)){release();return true;}
        return super.keyReleased(key,scan,modifiers);
    }
    @Override public boolean mouseReleased(double x,double y,int button){
        if(binding.matchesMouse(button)){release();return true;}
        return super.mouseReleased(x,y,button);
    }
    @Override public void render(DrawContext draw,int x,int y,float delta){
        ArcanaTheme.backdrop(draw,width,height);
        int cx=width/2,cy=height/2;
        int r=Math.clamp(Math.min(width,height)/3,25,54);
        for(int i=0;i<48;i++){
            double angle=i*Math.TAU/48;
            int px=cx+(int)Math.round(Math.cos(angle)*(r-9)),py=cy+(int)Math.round(Math.sin(angle)*(r-9));
            draw.fill(px,py,px+1,py+1,i%4==0?0xaae3c799:0x664d586c);
        }
        for(int i=0;i<sectors.size();i++){
            var sector=sectors.get(i);String id=ids.get(i);
            int sx=sector.getX()+sector.getWidth()/2,sy=sector.getY()+sector.getHeight()/2;
            for(int j=1;j<7;j++){
                int px=cx+(sx-cx)*j/8,py=cy+(sy-cy)*j/8;
                draw.fill(px,py,px+1,py+1,0x66568b9f);
            }
            int iconY=sector.getY()-17;
            if(iconY>=0)draw.drawTexture(SchoolTheme.of(id).emblemTexture(),sx-8,iconY,16,16,0,0,24,24,24,24);
        }
        MagitechGui.drawSchoolPedestal(draw,width/2-14,height/2-24);
        draw.drawTexture(net.minecraft.util.Identifier.of("arcanaworld","icon.png"),cx-10,cy-20,20,20,0,0,128,128,128,128);
        Text hint=ids.isEmpty()?ArcanaFrame.ui("no_school"):getTitle();
        draw.drawCenteredTextWithShadow(textRenderer,hint,width/2,height/2+6,ArcanaTheme.GOLD);
        super.render(draw,x,y,delta);
    }
}
