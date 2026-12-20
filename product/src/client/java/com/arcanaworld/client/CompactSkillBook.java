package com.arcanaworld.client;

import com.arcanaworld.network.SelectSchoolPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Reads live server slots; paging schools never changes the equipped school by itself. */
final class CompactSkillBook extends Screen {
    private static final int ROW_TOP=46, FOOTER=24, ROW_COUNT=5;
    private final List<ArcanaTheme.Button> tabs=new ArrayList<>();
    private List<String> schoolIds=List.of();
    private ArcanaTheme.Button previous,next;
    private int left,top,panelWidth,panelHeight,rowHeight,visibleRows,firstRow,page;
    private String renderedSchool="";
    private final Screen back;
    CompactSkillBook(){this(null);}
    CompactSkillBook(Screen back){super(Text.translatable("screen.arcanaworld.skills"));this.back=back;}
    @Override public void close(){if(client!=null)client.setScreen(back);}
    @Override public boolean shouldPause(){return false;}
    // Screen.render in 1.21.1 draws background (including blur) before its widgets.
    // The book paints its own background before any content instead.
    @Override public void renderBackground(DrawContext draw,int mouseX,int mouseY,float delta){}
    @Override protected void init(){
        panelWidth=Math.min(392,width-12);panelHeight=Math.min(250,height-12);
        left=(width-panelWidth)/2;top=(height-panelHeight)/2;
        int usableHeight=Math.max(20,panelHeight-ROW_TOP-FOOTER);
        visibleRows=Math.clamp(usableHeight/20,1,ROW_COUNT);
        rowHeight=Math.clamp(usableHeight/visibleRows,20,40);
        firstRow=Math.clamp(firstRow,0,ROW_COUNT-visibleRows);
        tabs.clear();
        int tabCount=Math.clamp((panelWidth-58)/72,1,4);
        int tabWidth=(panelWidth-58-3*(tabCount-1))/tabCount;
        previous=addDrawableChild(new ArcanaTheme.Button(left+9,top+17,18,17,Text.literal("<"),b->{page--;refreshTabs();},false,()->false));
        previous.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.translatable("screen.arcanaworld.previous_schools")));
        for(int i=0;i<tabCount;i++){
            final int slot=i;
            tabs.add(addDrawableChild(new ArcanaTheme.Button(left+29+i*(tabWidth+3),top+17,tabWidth,17,Text.empty(),
                b->equip(idAt(slot)),true,()->idAt(slot).equals(ArcanaPresentation.activeSchool()))));
        }
        next=addDrawableChild(new ArcanaTheme.Button(left+panelWidth-27,top+17,18,17,Text.literal(">"),b->{page++;refreshTabs();},false,()->false));
        next.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.translatable("screen.arcanaworld.next_schools")));
        addDrawableChild(new ArcanaTheme.Button(width/2-34,top+panelHeight-20,68,16,
            Text.translatable("gui.done"),button->close(),false,()->false));
        refreshSchools(true);
    }
    @Override public void tick(){refreshSchools(false);}
    private void refreshSchools(boolean focusActive){
        var schools=ArcanaPresentation.stateSnapshot().getList("schools",NbtElement.COMPOUND_TYPE);
        List<String> ids=new ArrayList<>();
        for(int i=0;i<schools.size();i++)ids.add(schools.getCompound(i).getString("id"));
        boolean changed=!ids.equals(schoolIds);
        if(!focusActive&&!changed)return;
        schoolIds=List.copyOf(ids);
        int active=schoolIds.indexOf(ArcanaPresentation.activeSchool());
        if(active>=0)page=active/tabs.size();
        refreshTabs();
    }
    private void refreshTabs(){
        int pages=Math.max(1,(schoolIds.size()+tabs.size()-1)/tabs.size());
        page=Math.clamp(page,0,pages-1);
        previous.visible=next.visible=pages>1;
        previous.active=page>0;next.active=page+1<pages;
        for(int i=0;i<tabs.size();i++){
            var button=tabs.get(i);String id=idAt(i);
            button.active=button.visible=!id.isEmpty();
            if(button.visible){
                var name=Text.translatable("school."+id.replace(':','.'));
                button.setMessage(name);
                button.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(name));
            }
        }
    }
    private String idAt(int slot){
        int index=page*tabs.size()+slot;
        return index<schoolIds.size()?schoolIds.get(index):"";
    }
    private static void equip(String id){
        if(!id.isEmpty()&&ClientPlayNetworking.canSend(SelectSchoolPayload.ID))
            ClientPlayNetworking.send(new SelectSchoolPayload(Identifier.of(id)));
    }
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontal,double vertical){
        if(visibleRows<ROW_COUNT&&vertical!=0&&mouseX>=left&&mouseX<left+panelWidth&&mouseY>=top+ROW_TOP&&mouseY<top+panelHeight-FOOTER){
            firstRow=Math.clamp(firstRow+(vertical>0?-1:1),0,ROW_COUNT-visibleRows);
            return true;
        }
        return super.mouseScrolled(mouseX,mouseY,horizontal,vertical);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(visibleRows<ROW_COUNT&&(key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP||key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN)){
            firstRow=Math.clamp(firstRow+(key==org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP?-1:1),0,ROW_COUNT-visibleRows);
            return true;
        }
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public void render(DrawContext draw,int mouseX,int mouseY,float delta){
        ArcanaTheme.backdrop(draw,width,height);
        String tip=null,body=null,detail=null;
        ArcanaTheme.sprite(draw,"panel",left,top,panelWidth,panelHeight);
        ArcanaTheme.sprite(draw,"crest",width/2-20,top-5,40,12);
        draw.drawCenteredTextWithShadow(textRenderer,getTitle(),width/2,top+5,0xffffdaa2);
        var state=ArcanaPresentation.stateSnapshot();String active=state.getString("active_school");
        if(!active.equals(renderedSchool)){renderedSchool=active;firstRow=0;}
        var schools=state.getList("schools",NbtElement.COMPOUND_TYPE);
        for(int i=0;i<schools.size();i++){
            var school=schools.getCompound(i);
            if(!school.getString("id").equals(active))continue;
            var mastery=Text.translatable("screen.arcanaworld.book_mastery",school.getInt("mastery_level")).getString();
            String name=Text.translatable("school."+active.replace(':','.')).getString();
            draw.drawText(textRenderer,textRenderer.trimToWidth(name+"  /  "+mastery,panelWidth-20),left+10,top+37,0xffd2a6ef,false);
            var skills=school.getList("skills",NbtElement.COMPOUND_TYPE);
            draw.enableScissor(left+6,top+ROW_TOP,left+panelWidth-6,top+panelHeight-FOOTER);
            try{
                var live=ArcanaPresentation.state().activeSchoolView();
                int size=skills.size()+(live!=null?1:0);
                for(int j=firstRow;j<size&&j<firstRow+visibleRows;j++){
                    int row=top+ROW_TOP+(j-firstRow)*rowHeight,pad=Math.min(rowHeight-7,20);
                    boolean hover=mouseX>=left+10&&mouseX<left+panelWidth-10&&mouseY>=row&&mouseY<row+rowHeight-2;
                    if(j==skills.size()&&live!=null){
                        int tx=left+pad+21,bw=Math.max(0,panelWidth-pad-31);
                        ArcanaTheme.card(draw,left+10,row,panelWidth-20,rowHeight-3,ArcanaTheme.schoolColor(active),hover);
                        draw.drawTexture(Identifier.of("arcanaworld","textures/gui/passive_socket.png"),left+13,row+1,pad+2,pad+2,0,0,32,32,32,32);
                        draw.drawTexture(live.passiveIconTexture(),left+14,row+2,0,0,pad,pad,pad,pad);
                        String title=Text.translatable("passive."+live.passiveId().replace(':','.')).getString();
                        var timers=InnateUi.timers(live);
                        long time=timers.primaryTicks();
                        boolean sound=timers.manual()==com.arcanaworld.presentation.InnateTimers.Manual.ACTIVATE;
                        String tag=time>0?ArcanaHudOverlay.formatCooldown(time):live.passiveType().equals("STANCE")?ArcanaPresentation.innateKey():
                            live.passiveType().equals("ACCUMULATION")?live.passiveCharge()+"/"+(active.endsWith(":lightning")?4:active.endsWith(":chrono")?2:3):"";
                        String key="passive."+live.passiveId().replace(':','.')+".details";
                        String help=net.minecraft.client.resource.language.I18n.hasTranslation(key)?Text.translatable(key).getString():"";
                        String head=title,second=help;
                        if(timers.separateProc()){
                            String summary=InnateUi.mixedSummary(timers);
                            head=(live.stanceAlternate()?"II · ":"I · ")+(rowHeight>=25?title:summary+" · "+title);
                            second=summary;
                        }else if(!tag.isEmpty())head+=" · "+tag;
                        if(sound)second=InnateUi.track("activation",time).getString();
                        draw.drawText(textRenderer,textRenderer.trimToWidth(head,bw),tx,row+(rowHeight>=25?2:4),ArcanaTheme.GOLD,false);
                        if(rowHeight>=25)draw.drawText(textRenderer,textRenderer.trimToWidth(second,bw),tx,row+13,ArcanaTheme.MUTED,false);
                        if(hover){
                            tip=title;
                            body=timers.separateProc()?InnateUi.track("switch",time).getString():sound?second:help;
                            detail=timers.separateProc()?InnateUi.track("ambush",timers.procTicks()).getString():null;
                        }
                        continue;
                    }
                    var skill=skills.getCompound(j);String id=skill.getString("id");if(id.isEmpty())continue;
                    boolean unlocked=skill.getBoolean("unlocked");
                    ArcanaTheme.card(draw,left+10,row,panelWidth-20,rowHeight-3,unlocked?ArcanaTheme.schoolColor(active):0xff514360,hover);
                    ArcanaTheme.sprite(draw,unlocked?"slot_idle":"slot_locked",left+13,row+1,pad+2,pad+2);
                    draw.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+Identifier.of(id).getPath()+".png"),
                        left+14,row+2,pad,pad,0,0,32,32,32,32);
                    int tx=left+pad+21,bodyWidth=Math.max(0,panelWidth-pad-31);
                    int slot=skill.getInt("slot");
                    String heading="["+ArcanaPresentation.boundKey(slot)+"] "+Text.translatable("skill."+id.replace(':','.')).getString();
                    draw.drawText(textRenderer,textRenderer.trimToWidth(heading,bodyWidth),tx,row+(rowHeight>=25?2:4),unlocked?0xfff2e4d2:0xff99a7b5,false);
                    long cd=skill.getLong("cooldown");
                    String details=unlocked
                        ?Text.translatable("screen.arcanaworld.book_skill_cost",skill.getInt("mana_cost"),cd>0
                            ?Text.translatable("screen.arcanaworld.book_cooldown",String.format(Locale.ROOT,"%.1f",cd/20.0))
                            :Text.translatable("screen.arcanaworld.book_ready")).getString()
                        :Text.translatable("screen.arcanaworld.skill_locked").getString();
                    if(rowHeight>=25)draw.drawText(textRenderer,textRenderer.trimToWidth(details,bodyWidth),tx,row+13,cd>0?0xffeec587:0xffa8c4c7,false);
                    if(rowHeight>=35)ArcanaTheme.meter(draw,tx,row+rowHeight-9,bodyWidth-4,3,
                        unlocked?(cd>0?0:1):0,cd>0?ArcanaTheme.GOLD:ArcanaTheme.schoolColor(active));
                    if(hover){
                        tip=heading;body=details;
                        if(unlocked){
                            var damage=SkillDamageUi.headline(SkillDamageUi.read(skill)).getString();
                            if(!damage.isEmpty())detail=damage;
                        }
                    }
                }
            }finally{draw.disableScissor();}
            if(visibleRows<ROW_COUNT)draw.drawText(textRenderer,(firstRow+1)+"–"+(firstRow+visibleRows)+"/"+ROW_COUNT,left+11,top+panelHeight-16,0xffa8c4c7,false);
            super.render(draw,mouseX,mouseY,delta);
            if(tip!=null){
                int tw=Math.min(width-8,14+Math.max(Math.max(textRenderer.getWidth(tip),textRenderer.getWidth(body)),detail==null?0:textRenderer.getWidth(detail)));
                int th=detail==null?30:41;
                int tx=Math.max(4,Math.min(mouseX+9,width-tw-4)),ty=Math.clamp(mouseY>th+8?mouseY-th-5:mouseY+9,4,Math.max(4,height-th-4));
                ArcanaTheme.sprite(draw,"inscription",tx,ty,tw,th);
                draw.drawText(textRenderer,textRenderer.trimToWidth(tip,tw-12),tx+6,ty+5,ArcanaTheme.GOLD,false);
                draw.drawText(textRenderer,textRenderer.trimToWidth(body,tw-12),tx+6,ty+16,ArcanaTheme.BLUE,false);
                if(detail!=null)draw.drawText(textRenderer,textRenderer.trimToWidth(detail,tw-12),tx+6,ty+27,ArcanaTheme.BLUE,false);
            }
            return;
        }
        draw.drawText(textRenderer,Text.translatable("screen.arcanaworld.no_school"),left+12,top+ROW_TOP+3,0xffc4d0d4,false);
        super.render(draw,mouseX,mouseY,delta);
    }
}
