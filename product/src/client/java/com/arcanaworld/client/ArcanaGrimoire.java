package com.arcanaworld.client;

import com.arcanaworld.magic.MagicCatalog;
import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.presentation.InnateTimers;
import com.arcanaworld.presentation.GrimoireIndex;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

/** Reads the packaged File 03 catalog, never the player's permissions or mutable server tuning. */
public final class ArcanaGrimoire extends ArcanaFrame {
    private static MagicCatalog catalog;
    private static final int INDEX_WIDTH=126, SPINE=9;
    private int index,indexPage;
    private boolean contents,spread,detailColumn;
    ArcanaGrimoire(Screen parent){super(ui("grimoire.title"),parent);}
    public static MagicCatalog catalog(){
        if(catalog==null){
            try(var stream=ArcanaGrimoire.class.getResourceAsStream("/data/arcanaworld/magic/catalog.json")){
                if(stream==null)return null;
                catalog=MagicCatalog.parse(JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject());
            }catch(Exception error){com.arcanaworld.ArcanaWorld.LOGGER.warn("Cannot read packaged grimoire",error);}
        }
        return catalog;
    }
    private MagicSchool school(){return MagicSchool.values()[index];}
    private void change(int by){choose(Math.floorMod(index+by,MagicSchool.values().length));}
    private void choose(int selected){index=selected;contents=false;resetLayout();}
    private GrimoireIndex grid(){return GrimoireIndex.fit(super.innerW(),bodyBottom-bodyTop,MagicSchool.values().length,spread);}
    private void openContents(){contents=true;indexPage=grid().pageFor(index);resetLayout();}
    private void page(int by){indexPage=Math.floorMod(indexPage+by,grid().pages());resetLayout();}
    @Override protected void layout(){
        catalog();
        spread=GrimoireIndex.spread(w,bodyBottom-bodyTop,MagicSchool.values().length);
        boolean narrowIndex=contents&&!spread;
        var gr=grid();
        indexPage=Math.clamp(indexPage,0,gr.pages()-1);
        var back=action(super.innerX(),top+21,22,Text.literal("<"),()->{if(narrowIndex)page(-1);else change(-1);});
        back.active=!narrowIndex||gr.pages()>1;
        if(!spread&&!narrowIndex){
            tab(super.innerX()+25,top+21,Math.max(1,w-70),
                Text.literal("≡  ").append(ArcanaPresentation.schoolName(school().id())),this::openContents,false);
        }else if(narrowIndex){
            var pageLabel=Text.translatable("gui.back").append(" · "+(indexPage+1)+"/"+gr.pages());
            action(super.innerX()+25,top+21,Math.max(1,w-70),pageLabel,()->choose(index));
        }
        var next=action(left+w-32,top+21,22,Text.literal(">"),()->{if(narrowIndex)page(1);else change(1);});
        next.active=!narrowIndex||gr.pages()>1;
        if((spread||narrowIndex)&&bodyBottom-bodyTop>=GrimoireIndex.STEP+2){
            int first=spread?0:gr.start(indexPage);
            int available=(spread?INDEX_WIDTH:super.innerW())-4;
            int bw=Math.max(1,(available-(gr.columns()-1)*3)/gr.columns());
            for(int n=0;n<gr.pageSize()&&first+n<MagicSchool.values().length;n++){
                int entry=first+n;
                int x=super.innerX()+2+(n%gr.columns())*(bw+3);
                int y=bodyTop+2+(n/gr.columns())*GrimoireIndex.STEP;
                tab(x,y,bw,ArcanaPresentation.schoolName(MagicSchool.values()[entry].id()),()->choose(entry),entry==index);
            }
        }
        done();
    }
    @Override protected void heading(DrawContext d){
        super.heading(d);
        if(spread){
            var label=ArcanaPresentation.schoolName(school().id()).getString();
            d.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(label,w-78),
                width/2,top+25,ArcanaTheme.schoolColor(school().id()));
        }
    }
    @Override protected int innerX(){return super.innerX()+(detailColumn?INDEX_WIDTH+SPINE:0);}
    @Override protected int innerW(){return super.innerW()-(detailColumn?INDEX_WIDTH+SPINE:0);}
    @Override public void close(){
        if(contents&&!spread){choose(index);return;}
        super.close();
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(spread&&x<super.innerX()+INDEX_WIDTH+SPINE&&y>=bodyTop&&y<bodyBottom)return false;
        return super.mouseScrolled(x,y,horizontal,vertical);
    }
    @Override protected void content(DrawContext d,int mx,int my,float delta){
        if(contents&&!spread)return; // The narrow contents view uses native focusable widgets.
        if(spread){
            int x=super.innerX(),spine=x+INDEX_WIDTH;
            d.fillGradient(x,bodyTop,spine,bodyBottom,0xff252033,0xff191624);
            d.fill(spine+2,bodyTop,spine+4,bodyBottom,0xff120f1e);
            d.fill(spine+5,bodyTop+2,spine+6,bodyBottom-2,0xff745f54);
            d.fillGradient(spine+SPINE,bodyTop,x+super.innerW(),bodyBottom,0xff292238,0xff1b1828);
        }
        detailColumn=spread;
        try{chapter(d);}finally{detailColumn=false;}
    }
    private void chapter(DrawContext d){
        if(catalog==null){line(d,ui("unconnected"),ArcanaTheme.MUTED);return;}
        var school=catalog.schools().get(school());
        ArcanaTheme.schoolCrest(d,school.school().id(),innerX()+innerW()-26,flow,24);
        line(d,ui("grimoire.page",index+1,MagicSchool.values().length,school.school().tier()),ArcanaTheme.schoolColor(school.school().id()),innerX(),innerW()-30);
        line(d,ui("grimoire.read_only"),ArcanaTheme.MUTED);
        String passive="passive."+school.passiveId().replace(':','.');
        section(d,Text.translatable(passive));
        if(net.minecraft.client.resource.language.I18n.hasTranslation(passive+".details"))
            line(d,Text.translatable(passive+".details"),ArcanaTheme.LIGHT);
        if(school.school().passiveType()==MagicSchool.PassiveType.STANCE)
            line(d,Text.translatable("ui.arcanaworld.grimoire.innate_key",ArcanaPresentation.innateKey()),ArcanaTheme.GOLD);
        var snapshot=ArcanaPresentation.stateSnapshot();
        if(school.school().id().equals(ArcanaPresentation.activeSchool())){
            for(var nbt:snapshot.getList("schools",net.minecraft.nbt.NbtElement.COMPOUND_TYPE)){
                var row=(net.minecraft.nbt.NbtCompound)nbt;
                if(!row.getString("id").equals(school.school().id()))continue;
                var timers=InnateTimers.from(school.school().id(),school.school().passiveType().name(),
                    row.getLong("passive_cooldown"),row.getLong("stance_cooldown"));
                long cool=timers.primaryTicks();
                if(school.school().passiveType()==MagicSchool.PassiveType.STANCE&&school.school()!=MagicSchool.SOUND){
                    String stance=passive+(row.getBoolean("stance_alternate")?".alternate":".default");
                    line(d,Text.translatable(stance),ArcanaTheme.LIGHT);
                }
                if(school.school().passiveType()==MagicSchool.PassiveType.ACCUMULATION){
                    int cap=school.school()==MagicSchool.LIGHTNING?4:school.school()==MagicSchool.CHRONO?2:3;
                    line(d,Text.translatable("ui.arcanaworld.grimoire.innate_charge",row.getInt("passive_charge"),cap),ArcanaTheme.GOLD);
                }
                if(timers.separateProc()){
                    line(d,InnateUi.track("switch",cool),ArcanaTheme.MUTED);
                    line(d,InnateUi.track("ambush",timers.procTicks()),ArcanaTheme.MUTED);
                }else if(timers.manual()==InnateTimers.Manual.ACTIVATE){
                    line(d,InnateUi.track("activation",cool),ArcanaTheme.MUTED);
                }else if(cool>0)line(d,Text.translatable("ui.arcanaworld.grimoire.innate_cooldown",seconds((int)Math.min(cool,Integer.MAX_VALUE))),ArcanaTheme.MUTED);
                break;
            }
        }
        gap(2);
        for(var spec:school.skills()){
            String path=Identifier.of(spec.id()).getPath();
            int y=flow;
            int textWidth=innerW()-38;
            int nameLines=textRenderer.wrapLines(Text.translatable("skill."+spec.id().replace(':','.')),Math.max(1,textWidth)).size();
            int valueLines=textRenderer.wrapLines(ui("grimoire.numbers",spec.manaCost(),seconds(spec.castTicks()),seconds(spec.cooldownTicks())),Math.max(1,textWidth)).size();
            int cardHeight=Math.max(35,(nameLines+valueLines)*(textRenderer.fontHeight+3)+8);
            ArcanaTheme.card(d,innerX(),y,innerW(),cardHeight,ArcanaTheme.schoolColor(school.school().id()),false);
            flow+=4;
            ArcanaTheme.sprite(d,"slot_idle",innerX()+5,y+5,22,22);
            d.drawTexture(Identifier.of("arcanaworld","textures/gui/skills/"+path+".png"),
                innerX()+8,y+8,16,16,0,0,32,32,32,32);
            int x=innerX()+33,w=innerW()-38;
            line(d,Text.translatable("skill."+spec.id().replace(':','.')),ArcanaTheme.GOLD,x,w);
            line(d,ui("grimoire.numbers",spec.manaCost(),seconds(spec.castTicks()),seconds(spec.cooldownTicks())),ArcanaTheme.LIGHT,x,w);
            flow=Math.max(y+cardHeight+5,flow+7);
        }
    }
    private static String seconds(int ticks){return String.format(Locale.ROOT,"%.2f",ticks/20.0);}
}
