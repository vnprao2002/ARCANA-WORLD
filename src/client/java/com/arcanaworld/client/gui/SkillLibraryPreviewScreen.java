package com.arcanaworld.client.gui;

import com.arcanaworld.client.RuntimeProtocolClient;
import com.arcanaworld.client.gui.theme.InterfaceTheme;
import com.arcanaworld.client.gui.widget.InterfaceButton;
import com.arcanaworld.data.ContentCatalog;
import com.google.gson.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.*;

/** Read-only catalog presentation; browsing never grants a school, unlock or loadout. */
public final class SkillLibraryPreviewScreen extends Screen {
    private record Entry(String id,String school,int tier) {}
    private static final List<Entry> ENTRIES=entries();
    private static final List<String> SCHOOLS=List.of("fire","water","earth","wind","plant","lightning","ice","metal","poison","light","shadow","sound","blood","gravity","spatial","chrono","chaos");
    private final Screen parent;
    private int schoolIndex,x,y,w,h,left,rowHeight,body,bottom,detailScroll;
    private String selectedId="arcanaworld:fire_spark_slash";
    public SkillLibraryPreviewScreen(Screen parent){super(Text.translatable("interface.arcanaworld.skill_library"));this.parent=parent;}
    private static List<Entry> entries(){
        try(var in=ContentCatalog.class.getResourceAsStream("/content_identities.json")){
            var result=new ArrayList<Entry>();
            for(var value:JsonParser.parseReader(new java.io.InputStreamReader(Objects.requireNonNull(in),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray()){
                var j=value.getAsJsonObject();result.add(new Entry(j.get("id").getAsString(),j.get("school").getAsString(),j.get("tier").getAsInt()));
            }
            return List.copyOf(result);
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    private List<Entry> skills(){return ENTRIES.stream().filter(e->e.school().equals("arcanaworld:"+SCHOOLS.get(schoolIndex))).sorted(Comparator.comparingInt(Entry::tier)).toList();}
    private Text skillName(String id){String path=id.substring(id.indexOf(':')+1),key="interface.arcanaworld.skill_name."+path;return Text.translatable(net.minecraft.client.resource.language.I18n.hasTranslation(key)?key:"arcanaworld.skill."+path);}
    private boolean equipped(String id){var state=RuntimeProtocolClient.ownerState();if(!state.has("loadout"))return false;for(var value:state.getAsJsonArray("loadout"))if(value.getAsString().equals(id))return true;return false;}
    private String stateKey(String id){
        if(equipped(id))return "interface.arcanaworld.equipped";
        var definition=RuntimeProtocolClient.skill(id);
        return definition.has("execution")&&!definition.get("execution").getAsString().equals("IMPLEMENTED")?"interface.arcanaworld.locked":"interface.arcanaworld.unavailable";
    }
    @Override protected void init(){
        w=Math.max(0,Math.min(420,width-16));h=Math.max(0,Math.min(272,height-16));x=(width-w)/2;y=(height-h)/2;
        if(w<292||h<196){addDrawableChild(new InterfaceButton(x+4,y+Math.max(0,h-24),Math.max(1,w-8),20,Text.translatable("gui.back"),this::close));return;}
        left=(w-28)*42/100;body=y+64;bottom=y+h-44;rowHeight=(bottom-body)/4;
        addDrawableChild(new InterfaceButton(x+w-28,y+8,18,18,Text.translatable("interface.arcanaworld.close"),this::close));
        int visible=Math.min(7,(w-74)/24),first=Math.min((schoolIndex/visible)*visible,17-visible);
        addDrawableChild(new InterfaceButton(x+10,y+36,18,20,Text.translatable("interface.arcanaworld.previous"),()->chooseSchool((schoolIndex+16)%17)));
        for(int i=0;i<visible;i++){
            int index=first+i;String school=SCHOOLS.get(index);
            addDrawableChild(new SchoolTab(x+32+i*24,y+36,index,school));
        }
        addDrawableChild(new InterfaceButton(x+36+visible*24,y+36,18,20,Text.translatable("interface.arcanaworld.next"),()->chooseSchool((schoolIndex+1)%17)));
        for(int i=0;i<skills().size();i++)addDrawableChild(new SkillCard(x+10,body+i*rowHeight,left,rowHeight-3,skills().get(i)));
        var unavailable=new InterfaceButton(x+w-142,y+h-30,130,20,Text.translatable("interface.arcanaworld.equip"),()->{}).primary();
        unavailable.active=false;unavailable.setTooltip(Tooltip.of(Text.translatable("interface.arcanaworld.preview_only")));addDrawableChild(unavailable);
    }
    private void chooseSchool(int index){schoolIndex=index;detailScroll=0;selectedId=skills().get(0).id();clearAndInit();}
    private void icon(DrawContext c,String id,int px,int py,int size){
        InterfaceTheme.frame(c,"slot",px,py,size,size);
        if(id.equals("arcanaworld:fire_spark_slash")){int pixels=size>=36?32:16,offset=(size-pixels)/2;c.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/fire_spark_slash.png"),px+offset,py+offset,pixels,pixels,0f,0f,16,16,16,16);}
        else InterfaceTheme.sprite(c,"slot_locked",px+(size-18)/2,py+(size-18)/2,18,18);
    }
    private final class SchoolTab extends PressableWidget {
        private final int index;private final String school;
        SchoolTab(int px,int py,int index,String school){super(px,py,22,20,Text.translatable("arcanaworld.school."+school));this.index=index;this.school=school;setTooltip(Tooltip.of(getMessage()));}
        @Override public void onPress(){chooseSchool(index);}
        @Override protected void renderWidget(DrawContext c,int mx,int my,float delta){InterfaceTheme.frame(c,"tab_"+(index==schoolIndex?"selected":isHovered()||isFocused()?"hover":"normal"),getX(),getY(),22,20);InterfaceTheme.sprite(c,"school_"+school,getX()+5,getY()+4,12,12);}
        @Override protected void appendClickableNarrations(NarrationMessageBuilder builder){appendDefaultNarrations(builder);}
    }
    private final class SkillCard extends PressableWidget {
        private final Entry entry;
        SkillCard(int px,int py,int width,int height,Entry entry){super(px,py,width,height,skillName(entry.id()));this.entry=entry;setTooltip(Tooltip.of(Text.translatable("arcanaworld.skill."+entry.id().split(":")[1]+".description")));}
        @Override public void onPress(){selectedId=entry.id();detailScroll=0;}
        @Override protected void renderWidget(DrawContext c,int mx,int my,float delta){
            InterfaceTheme.frame(c,"card_"+(entry.id().equals(selectedId)?"selected":isHovered()||isFocused()?"hover":"normal"),getX(),getY(),getWidth(),getHeight());
            int size=Math.min(28,getHeight()-6);icon(c,entry.id(),getX()+4,getY()+3,size);
            int tx=getX()+size+8;
            c.drawText(textRenderer,textRenderer.trimToWidth(getMessage().getString(),getWidth()-size-14),tx,getY()+5,InterfaceTheme.TEXT,false);
            if(getHeight()>=25)c.drawText(textRenderer,Text.translatable(stateKey(entry.id())),tx,getY()+16,equipped(entry.id())?InterfaceTheme.SUCCESS:InterfaceTheme.DISABLED,false);
            if(isFocused())c.drawBorder(getX()+2,getY()+2,getWidth()-4,getHeight()-4,InterfaceTheme.TEXT);
        }
        @Override protected void appendClickableNarrations(NarrationMessageBuilder builder){appendDefaultNarrations(builder);}
    }
    @Override public void renderBackground(DrawContext c,int mx,int my,float delta){
        super.renderBackground(c,mx,my,delta);InterfaceTheme.frame(c,"panel",x,y,w,h);
        if(w<292||h<196){c.drawTextWrapped(textRenderer,Text.translatable("interface.arcanaworld.compact"),x+8,y+8,Math.max(1,w-16),InterfaceTheme.TEXT);return;}
        InterfaceTheme.frame(c,"title",x+6,y+6,w-12,24);InterfaceTheme.sprite(c,"arcana_crest",x+12,y+10,16,16);
        c.drawText(textRenderer,title,x+34,y+10,InterfaceTheme.TEXT,false);c.drawText(textRenderer,"ARCANA WORLD",x+w-118,y+14,InterfaceTheme.SELECTED,false);
        c.drawText(textRenderer,Text.translatable("interface.arcanaworld.catalog_view"),x+34,y+21,InterfaceTheme.DISABLED,false);
        c.drawText(textRenderer,Text.translatable("arcanaworld.school."+SCHOOLS.get(schoolIndex)),x+w-96,y+42,schoolIndex==0?0xFFF39B57:InterfaceTheme.MANA,false);
        int rx=x+left+18,rw=w-left-28;InterfaceTheme.frame(c,"inset",rx,body,rw,bottom-body-3);
        c.enableScissor(rx+4,body+4,rx+rw-4,bottom-7);
        int panelTop=body;body-=detailScroll;
        icon(c,selectedId,rx+8,body+8,36);
        c.drawText(textRenderer,textRenderer.trimToWidth(skillName(selectedId).getString(),rw-56),rx+48,body+10,InterfaceTheme.TEXT,false);
        c.drawText(textRenderer,Text.translatable(stateKey(selectedId)),rx+48,body+23,equipped(selectedId)?InterfaceTheme.SUCCESS:InterfaceTheme.DISABLED,false);
        var definition=RuntimeProtocolClient.skill(selectedId);
        String[] labels={"mana_cost","cooldown","damage"},fields={"mana","cooldownTicks","damageHp"};
        for(int i=0;i<3;i++){
            int py=body+46+i*14;c.drawText(textRenderer,Text.translatable("interface.arcanaworld."+labels[i]),rx+8,py,0xFFB4BECA,false);
            String value=definition.has(fields[i])?definition.get(fields[i]).getAsString():"--";
            if(i==1&&definition.has(fields[i]))value=String.format(Locale.ROOT,"%.1f s",definition.get(fields[i]).getAsDouble()/20);
            c.drawText(textRenderer,value,rx+rw-8-textRenderer.getWidth(value),py,InterfaceTheme.TEXT,false);
        }
        c.drawTextWrapped(textRenderer,Text.translatable("arcanaworld.skill."+selectedId.split(":")[1]+".description"),rx+8,body+94,rw-16,InterfaceTheme.TEXT);
        var entry=skills().stream().filter(e->e.id().equals(selectedId)).findFirst().orElseThrow();
        c.drawTextWrapped(textRenderer,Text.translatable("interface.arcanaworld.requirements",Math.min(entry.tier(),3),entry.tier()),rx+8,body+146,rw-16,InterfaceTheme.SELECTED);
        body=panelTop;c.disableScissor();
        var state=RuntimeProtocolClient.ownerState();
        for(int i=0;i<5;i++){
            int sx=x+12+i*27,sy=y+h-32;
            String id=state.has("loadout")&&i<state.getAsJsonArray("loadout").size()?state.getAsJsonArray("loadout").get(i).getAsString():"";
            if(id.isEmpty()){InterfaceTheme.sprite(c,"slot",sx,sy,24,24);InterfaceTheme.sprite(c,"slot_locked",sx,sy,24,24);}else icon(c,id,sx,sy,24);
            c.drawText(textRenderer,Integer.toString(i+1),sx+2,sy+17,InterfaceTheme.TEXT,true);
        }
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(vertical!=0){if(x>=this.x+left+18&&y>=body&&y<bottom){detailScroll=Math.max(0,Math.min(Math.max(0,184-(bottom-body)),detailScroll+(vertical<0?14:-14)));}else chooseSchool((schoolIndex+(vertical<0?1:16))%17);return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
    @Override public boolean shouldPause(){return false;}
    @Override public void close(){if(client!=null)client.setScreen(parent);}
}
