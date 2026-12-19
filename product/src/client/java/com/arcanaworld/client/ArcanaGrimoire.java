package com.arcanaworld.client;

import com.arcanaworld.magic.MagicCatalog;
import com.arcanaworld.magic.MagicSchool;
import com.arcanaworld.presentation.InnateTimers;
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
    private int index;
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
    private void change(int by){index=Math.floorMod(index+by,MagicSchool.values().length);resetLayout();}
    @Override protected void layout(){
        catalog();
        action(innerX(),top+21,22,Text.literal("<"),()->change(-1));
        tab(innerX()+25,top+21,w-70,ArcanaPresentation.schoolName(school().id()),()->change(1),true);
        action(left+w-32,top+21,22,Text.literal(">"),()->change(1));
        done();
    }
    @Override protected void content(DrawContext d,int mx,int my,float delta){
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
