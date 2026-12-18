package com.arcanaworld.client;

import java.math.BigDecimal;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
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
        apply=action(innerX(),top+h-21,Math.min(136,w-92),ui("cultivation.breakthrough_action"),this::applyBreakthrough);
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
        if(elemental){
            section(d,ArcanaPresentation.schoolName(renderedSchool));
            Text experience=row.contains(amountKey(),NbtElement.NUMBER_TYPE)?Text.literal(xp(row.getLong(amountKey()))):Text.literal("–");
            line(d,ui("cultivation.elemental",row.getInt("elemental_realm"),experience),ArcanaTheme.LIGHT);
        }else{
            section(d,ui("cultivation.core"));
            line(d,ui("core",row.getInt("core_realm")),ArcanaTheme.LIGHT);
        }
        if(syncedXp(row)){
            long amount=row.getLong(amountKey()),goal=row.getLong(goalKey());
            meter(d,amount/(double)goal,ArcanaTheme.BLUE);
            line(d,ui("cultivation.xp",xp(amount),xp(goal)),ArcanaTheme.MUTED);
        }
        String itemKey=elemental?"elem_breakthrough_item":"core_breakthrough_item";
        if(row.contains(itemKey,NbtElement.STRING_TYPE)){
            Identifier id=Identifier.tryParse(row.getString(itemKey));
            if(id!=null&&!id.equals(Identifier.ofVanilla("air")))
                Registries.ITEM.getOrEmpty(id).ifPresent(item->
                    line(d,ui("cultivation.breakthrough_item",item.getName()),ArcanaTheme.LIGHT));
        }
        if(!elemental&&state.getBoolean("progression_playtest")&&state.getInt("core_realm")==1)
            line(d,ui("npc.core_rite_hint"),ArcanaTheme.MUTED);
        line(d,status(row),row.getBoolean(readyKey())?ArcanaTheme.GOLD:ArcanaTheme.MUTED);
    }
    private static String xp(long milli){return BigDecimal.valueOf(milli,3).stripTrailingZeros().toPlainString();}
}
