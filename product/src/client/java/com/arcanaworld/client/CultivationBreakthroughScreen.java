package com.arcanaworld.client;

import java.math.BigDecimal;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Breakthrough controls are only enabled on explicit server eligibility; the client never spends XP. */
final class CultivationBreakthroughScreen extends ArcanaFrame {
    private boolean elemental;
    private ArcanaTheme.Button apply;
    private String renderedSchool="";
    private int debounce;

    CultivationBreakthroughScreen(Screen previous){super(ui("cultivation.breakthrough"),previous);}

    @Override protected void layout(){
        int split=(innerW()-3)/2,y=top+21;
        tab(innerX(),y,split,ui("cultivation.breakthrough_core"),()->select(false),!elemental);
        tab(innerX()+split+3,y,split,ui("cultivation.breakthrough_element"),()->select(true),elemental);
        apply=action(innerX(),top+h-21,Math.max(1,Math.min(136,w-92)),ui("cultivation.breakthrough_action"),this::applyBreakthrough);
        done();
        updateAction();
    }
    private void select(boolean mode){
        elemental=mode;
        renderedSchool="";
        resetLayout();
    }
    @Override public void tick(){
        if(debounce>0)debounce--;
        updateAction();
    }
    private NbtCompound row(NbtCompound state){return elemental?ArcanaPresentation.activeRow(state):state;}
    private String amountKey(){return elemental?"elemental_exp":"core_xp_milli";}
    private String goalKey(){return elemental?"elem_xp_threshold_milli":"core_xp_threshold_milli";}
    private String readyKey(){return elemental?"elem_breakthrough_available":"core_breakthrough_available";}

    private boolean eligible(NbtCompound state,NbtCompound row){
        if(!ArcanaPresentation.hasSnapshot()||row==null||!row.getBoolean(readyKey())
            ||client==null||client.getNetworkHandler()==null)return false;
        return !elemental||!renderedSchool.isEmpty()&&renderedSchool.equals(row.getString("id"));
    }
    private void updateAction(){
        if(apply==null)return;
        var state=ArcanaPresentation.stateView();
        var row=row(state);
        apply.active=debounce==0&&eligible(state,row);
        apply.setTooltip(Tooltip.of(status(row)));
    }
    private void applyBreakthrough(){
        var state=ArcanaPresentation.stateView();
        if(debounce>0||!eligible(state,row(state)))return;
        client.getNetworkHandler().sendChatCommand(elemental?"arcana_progress element":"arcana_progress core");
        debounce=12;
        updateAction();
    }
    private Text status(NbtCompound row){
        if(!ArcanaPresentation.hasSnapshot())return ui("waiting");
        if(row==null)return ui("no_school");
        var summary=row.getCompound("breakthrough_ui");
        String reason=summary.getString("state");
        if(!reason.isEmpty())return switch(reason){
            case "READY"->ui("cultivation.breakthrough_ready");
            case "NEED_XP"->ui("cultivation.breakthrough_need_xp");
            case "DATA_UNAVAILABLE"->ui("cultivation.breakthrough_data_unavailable");
            case "NEED_CATALYST"->ui(elemental?"cultivation.breakthrough_state.need_catalyst":"cultivation.breakthrough_state.need_catalyst_or_official");
            case "MAX_RANK","TEST_OFF","LATER_RANK","NEED_AWAKENING","WAIT_CONDITIONS"->
                ui("cultivation.breakthrough_state."+reason.toLowerCase(Locale.ROOT));
            default->ui("cultivation.breakthrough_data_unavailable");
        };
        if(row.getBoolean(readyKey()))return ui("cultivation.breakthrough_ready");
        if(!row.contains(readyKey(),NbtElement.BYTE_TYPE))return ui("cultivation.breakthrough_data_unavailable");
        if(syncedXp(row)&&row.getLong(amountKey())<row.getLong(goalKey()))
            return ui("cultivation.breakthrough_need_xp");
        return ui("cultivation.breakthrough_unavailable");
    }
    private boolean syncedXp(NbtCompound row){
        return row.contains(amountKey(),NbtElement.NUMBER_TYPE)&&row.contains(goalKey(),NbtElement.NUMBER_TYPE)
            &&row.getLong(amountKey())>=0&&row.getLong(goalKey())>0;
    }
    @Override protected void content(DrawContext d,int mx,int my,float delta){
        var state=ArcanaPresentation.stateView();
        var row=row(state);
        renderedSchool=elemental&&row!=null?row.getString("id"):"";
        if(!ArcanaPresentation.hasSnapshot()||row==null){line(d,status(row),ArcanaTheme.MUTED);return;}
        var summary=row.getCompound("breakthrough_ui");
        int current=summary.getInt("current"),next=summary.getInt("next");
        if(!summary.contains("current",NbtElement.NUMBER_TYPE))
            current=row.getInt(elemental?"elemental_realm":"core_realm");
        var title=elemental?ArcanaPresentation.schoolName(renderedSchool):ui("cultivation.breakthrough_core");
        int accent=elemental?ArcanaTheme.schoolColor(renderedSchool):ArcanaTheme.GOLD;
        rankCard(d,title,current,next,accent);
        line(d,status(row),row.getBoolean(readyKey())?ArcanaTheme.GOLD:ArcanaTheme.LIGHT);

        if(syncedXp(row)){
            section(d,ui("cultivation.breakthrough_xp_title"));
            long amount=row.getLong(amountKey()),goal=row.getLong(goalKey());
            boolean met=amount>=goal;
            meter(d,Math.min(1,amount/(double)goal),met?ArcanaTheme.GOLD:ArcanaTheme.BLUE);
            line(d,ui("cultivation.breakthrough_xp_progress",xp(amount),xp(goal)),ArcanaTheme.LIGHT);
            if(!met)line(d,ui("cultivation.breakthrough_xp_left",xp(goal-amount)),ArcanaTheme.MUTED);
        }
        String itemKey=elemental?"elem_breakthrough_item":"core_breakthrough_item";
        Identifier id=Identifier.tryParse(row.getString(itemKey));
        if(id!=null&&!id.equals(Identifier.ofVanilla("air"))&&row.contains(itemKey,NbtElement.STRING_TYPE))
            Registries.ITEM.getOrEmpty(id).ifPresent(item->catalystCard(d,item,summary));
    }

    private void rankCard(DrawContext d,Text title,int current,int next,int accent){
        int x=innerX(),y=flow,offset=innerW()>=86?28:7,boxW=Math.max(1,innerW()-offset-5);
        ArcanaTheme.card(d,x,y,innerW(),33,accent,false);
        if(offset==28){
            if(elemental)ArcanaTheme.schoolCrest(d,renderedSchool,x+5,y+7,18);
            else ArcanaTheme.mark(d,ArcanaTheme.Mark.CULTIVATION,x+6,y+8,16);
        }
        d.drawText(textRenderer,textRenderer.trimToWidth(title.getString(),boxW),x+offset,y+5,accent,false);
        if(current>0){
            var level=rank(current);
            var route=next>0?ui("cultivation.breakthrough_rank_next",level,rank(next))
                :ui("cultivation.breakthrough_rank_current",level);
            d.drawText(textRenderer,textRenderer.trimToWidth(route.getString(),boxW),x+offset,y+17,ArcanaTheme.LIGHT,false);
        }
        gap(38);
    }

    private Text rank(int value){
        return ui(elemental?"cultivation.breakthrough_rank_element":"cultivation.breakthrough_rank_core",value);
    }
    private void catalystCard(DrawContext d,net.minecraft.item.Item item,NbtCompound summary){
        section(d,ui("cultivation.breakthrough_catalyst_title"));
        int count=summary.getInt("catalyst_count"),y=flow;
        int icon=innerW()>=65?24:0;
        if(icon>0){
            ArcanaTheme.sprite(d,"slot_idle",innerX(),y,20,20);
            d.drawItem(new ItemStack(item),innerX()+2,y+2);
        }
        var desc=count>0?ui("cultivation.breakthrough_catalyst_count",count,item.getName())
            :ui("cultivation.breakthrough_item",item.getName());
        line(d,desc,ArcanaTheme.LIGHT,innerX()+icon,innerW()-icon);
        if(summary.contains("has_catalyst",NbtElement.BYTE_TYPE)){
            boolean have=summary.getBoolean("has_catalyst");
            line(d,ui(have?"cultivation.breakthrough_catalyst_have":"cultivation.breakthrough_catalyst_missing"),
                have?ArcanaTheme.BLUE:ArcanaTheme.MUTED,innerX()+icon,innerW()-icon);
        }
        flow=Math.max(flow,y+(icon>0?24:16));
        if(!elemental&&summary.contains("official_here",NbtElement.BYTE_TYPE)&&!summary.getBoolean("has_catalyst"))
            line(d,ui(summary.getBoolean("official_here")?"cultivation.breakthrough_official_here":"cultivation.breakthrough_official_hint"),
                ArcanaTheme.MUTED);
    }
    private static String xp(long milli){return BigDecimal.valueOf(milli,3).stripTrailingZeros().toPlainString();}
}
