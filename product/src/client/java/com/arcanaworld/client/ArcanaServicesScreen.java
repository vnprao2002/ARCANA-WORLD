package com.arcanaworld.client;

import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

/** Honest service states: previews never act like a trading menu or a native inventory. */
final class ArcanaServicesScreen extends ArcanaFrame {
    private enum Service { DIALOGUE, BUY, SELL, TERMINAL, CONTRACTS, WORKSHOP, PROFESSIONS, BEASTS, PARTY }
    private final boolean official;
    private final Service[] access;
    private int index;
    private ArcanaTheme.Button start,cancel;
    ArcanaServicesScreen(Screen previous,boolean official){
        super(official?Text.translatable("npc.arcanaworld.registration_official"):ui("services.title"),previous);
        this.official=official;
        access=official?new Service[]{Service.DIALOGUE,Service.BUY,Service.SELL}:
            new Service[]{Service.BUY,Service.SELL,Service.TERMINAL,Service.CONTRACTS,Service.WORKSHOP,Service.PROFESSIONS,Service.BEASTS,Service.PARTY};
    }
    private Service service(){return access[index];}
    private Text serviceLabel(Service s){return ui("service."+s.name().toLowerCase(Locale.ROOT));}
    private void select(int index){this.index=Math.floorMod(index,access.length);resetLayout();}
    @Override protected void layout(){
        start=cancel=null;
        int tx=left+10,y=top+21;
        if(official){
            int tabWidth=(w-24)/3;
            for(int i=0;i<access.length;i++){
                final int target=i;
                tab(tx+i*(tabWidth+2),y,tabWidth,serviceLabel(access[i]),()->select(target),index==i);
            }
        }else{
            action(tx,y,22,Text.literal("<"),()->select(index-1));

            action(left+w-32,y,22,Text.literal(">"),()->select(index+1));
        }
        if(official&&service()==Service.DIALOGUE){
            int bw=Math.min(90,(w-92)/2),foot=top+h-21;
            start=action(innerX(),foot,bw,Text.translatable("training.arcanaworld.start"),()->command("start"));
            cancel=action(innerX()+bw+3,foot,bw,Text.translatable("training.arcanaworld.cancel"),()->command("cancel"));
            tick();
        }
        done();
    }
    @Override public void tick(){
        if(start==null)return;
        var state=ArcanaPresentation.stateView();
        var status=state.getString("training_state");
        boolean enabled=state.getBoolean("training_enabled")&&client.getNetworkHandler()!=null;
        start.active=enabled&&(status.equals("not_started")||status.equals("failed")||status.equals("cancelled"));
        cancel.active=enabled&&(status.equals("active")||status.equals("preparing")||status.equals("failed"));
    }
    private void command(String verb){
        if(!official||client.getNetworkHandler()==null)return;
        // Existing command revalidates the live official, dimension, distance, line of sight and state.
        client.getNetworkHandler().sendChatCommand("arcana_training "+verb);
    }
    @Override protected void heading(DrawContext d){
        super.heading(d);
        ArcanaTheme.mark(d,service()==Service.WORKSHOP?ArcanaTheme.Mark.MACHINE:ArcanaTheme.Mark.TRADE,left+10,top+4,13);
        if(!official){
            int y=top+21;
            ArcanaTheme.sprite(d,"tab_idle",left+35,y,w-70,17);
            d.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(serviceLabel(service()).getString(),w-80),
                left+w/2,y+5,ArcanaTheme.LIGHT);
        }
    }
    private void locked(DrawContext d,Text text){
        ArcanaTheme.mark(d,ArcanaTheme.Mark.INFO,innerX(),flow,13);
        line(d,text,ArcanaTheme.MUTED,innerX()+17,innerW()-17);
        gap(4);
    }
    @Override protected void content(DrawContext d,int mx,int my,float delta){
        NbtCompound state=ArcanaPresentation.stateView();
        switch(service()){
            case DIALOGUE->{
                section(d,ui("service.dialogue"));
                line(d,ui("npc.welcome"),ArcanaTheme.LIGHT);
                section(d,ui("journal.training"));
                line(d,ArcanaPresentation.hasSnapshot()?ui("training."+state.getString("training_state")):ui("waiting"),ArcanaTheme.GOLD);
                if(state.getBoolean("training_enabled")){
                    line(d,ui("npc.safety"),ArcanaTheme.MUTED);
                    if(state.getString("training_state").equals("active"))line(d,ui("journal.objective"),ArcanaTheme.LIGHT);
                    if(state.getString("training_state").equals("completed"))line(d,ui(state.getBoolean("training_reward")?"training.received":"training.pending"),ArcanaTheme.MUTED);
                    int pending=state.getInt("pending_nature");
                    if(pending>0)line(d,ui("npc.nature_in_chat",pending),ArcanaTheme.BLUE);
                }else line(d,ui("npc.training_off"),ArcanaTheme.MUTED);
            }
            case BUY->{
                section(d,ui("service.buy"));
                locked(d,ui("trade.no_offers"));
                line(d,ui("trade.no_credit"),ArcanaTheme.MUTED);
            }
            case SELL->{
                section(d,ui("service.sell"));
                locked(d,ui("trade.no_offers"));
                section(d,ui("trade.bag"));
                sellInventory(d,mx,my);
            }
            default->{
                String service=service().name().toLowerCase(Locale.ROOT);
                section(d,serviceLabel(service()));
                line(d,ui("service."+service+".intro"),ArcanaTheme.LIGHT);
                locked(d,ui("unconnected"));
                gap(6);
                if(service().equals(Service.WORKSHOP)){
                    for(int i=1;i<=4;i++){
                        section(d,ui("machine."+i));
                        machineSlots(d,i,mx,my);
                        line(d,ui("machine."+i+".slots"),ArcanaTheme.MUTED);
                    }
                }
                if(service().equals(Service.TERMINAL))line(d,ui("trade.no_credit"),ArcanaTheme.MUTED);
            }
        }
    }
    private static final String[][] MACHINE_SLOTS={
        {"in","in","fuel","coolant","out","module","module"},
        {"in","in","matrix","out","module","module"},
        {"in","in","in","solvent","out","out","module","module"},
        {"in","infusion","infusion","infusion"}
    };
    private void machineSlots(DrawContext d,int machine,int mx,int my){
        int col=Math.clamp(innerW()/22,1,8);
        String[] slots=MACHINE_SLOTS[machine-1];
        for(int i=0;i<slots.length;i++){
            int x=innerX()+i%col*22,y=flow+i/col*22;
            ArcanaTheme.sprite(d,"slot_locked",x,y,20,20);
            String glyph=switch(slots[i]){
                case "in"->"+";case "out"->">";case "module"->"◇";
                case "fuel"->"F";case "coolant"->"C";case "matrix"->"M";case "solvent"->"S";default->"×";
            };
            d.drawCenteredTextWithShadow(textRenderer,glyph,x+10,y+6,ArcanaTheme.MUTED);
            if(mx>=x&&mx<x+20&&my>=Math.max(bodyTop,y)&&my<Math.min(bodyBottom,y+20))
                setTooltip(ui("slot."+slots[i]));
        }
        gap((slots.length+col-1)/col*22+3);
    }
    private void sellInventory(DrawContext d,int mx,int my){
        if(client.player==null)return;
        int col=Math.clamp(innerW()/21,1,9);
        int total=36;
        for(int i=0;i<total;i++){
            int x=innerX()+i%col*21,y=flow+i/col*21;
            var stack=client.player.getInventory().getStack(i<27?i+9:i-27);
            ArcanaTheme.sprite(d,"slot_locked",x,y,20,20);
            if(stack.isEmpty())continue;
            d.drawItem(stack,x+2,y+2);d.drawItemInSlot(textRenderer,stack,x+2,y+2);
            if(mx>=x&&mx<x+20&&my>=Math.max(bodyTop,y)&&my<Math.min(bodyBottom,y+20))
                setTooltip(getTooltipFromItem(client,stack).stream().map(Text::asOrderedText).toList());
        }
        gap(((total+col-1)/col)*21+4);
        line(d,ui("trade.read_only"),ArcanaTheme.MUTED);
    }
}
