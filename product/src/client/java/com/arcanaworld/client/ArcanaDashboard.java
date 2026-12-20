package com.arcanaworld.client;

import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

/** Real player data stays in windows; Minecraft inventory remains the editable inventory. */
final class ArcanaDashboard extends ArcanaFrame {
    private enum Page { CHARACTER, CULTIVATION, JOURNAL, WORLD, SETTINGS }
    private Page page=Page.CHARACTER;
    ArcanaDashboard(){super(ui("title"),null);}
    @Override protected void layout(){
        int count=Page.values().length,span=w-20,gap=2,step=(span-(count-1)*gap)/count;
        for(Page p:Page.values()){
            String name=p.name().toLowerCase(Locale.ROOT);
            tab(left+10+p.ordinal()*(step+gap),top+21,step,ui("tab."+name),()->{page=p;resetLayout();},page==p);
        }
        done();
        int y=top+h-21,button=Math.min(128,w-98);
        switch(page){
            case CHARACTER->action(innerX(),y,button,ui("open_inventory"),()->{if(client.player!=null)client.setScreen(new InventoryScreen(client.player));});
            case CULTIVATION->{
                int split=Math.min(88,(w-94)/3);
                action(innerX(),y,split,ui("cultivation.breakthrough"),()->client.setScreen(new CultivationBreakthroughScreen(this)));
                action(innerX()+split+3,y,split,ui("open_skills"),()->client.setScreen(ArcanaPresentation.stateView().contains("yin_yang")?new YinYangBook(this):new SkillBookScreen(this)));
                action(innerX()+(split+3)*2,y,split,ui("open_grimoire"),()->client.setScreen(new ArcanaGrimoire(this)));
            }
            case WORLD->action(innerX(),y,button,ui("open_services"),()->client.setScreen(new ArcanaServicesScreen(this,false)));
            default->{}
        }
        if(page==Page.SETTINGS){
            settingButtons.clear();
            settingPage=Math.min(settingPage,(4-1)/settingRows());
            // Settings controls are paged on small viewports, not drawn outside the frame.
            int index=0;
            for(var option:ArcanaUiSettings.Option.values()){
                final int row=index++;
                if(row/settingRows()!=settingPage)continue;
                var label=settingLabel(option);
                final var toggle=action(innerX(),bodyTop+(row%settingRows())*20,innerW(),label,()->ArcanaUiSettings.toggle(option));
                settingButtons.put(option,toggle);
                toggle.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(ui("option."+option.name().toLowerCase(Locale.ROOT)+".help")));
            }
            if(settingRows()<4)action(innerX(),y,button,ui("next_options"),()->{
                settingPage=(settingPage+1)%((4+settingRows()-1)/settingRows());resetLayout();
            });
        }
    }
    private int settingPage;
    private final java.util.EnumMap<ArcanaUiSettings.Option,ArcanaTheme.Button> settingButtons=new java.util.EnumMap<>(ArcanaUiSettings.Option.class);
    private int settingRows(){return Math.clamp((bodyBottom-bodyTop)/20,1,4);}
    private static Text settingLabel(ArcanaUiSettings.Option option){
        return ui("option."+option.name().toLowerCase(Locale.ROOT),Text.translatable(ArcanaUiSettings.enabled(option)?"options.on":"options.off"));
    }
    @Override public void tick(){if(page==Page.SETTINGS)settingButtons.forEach((option,button)->button.setMessage(settingLabel(option)));}
    @Override protected void content(DrawContext d,int mx,int my,float delta){
        NbtCompound state=ArcanaPresentation.stateView();
        switch(page){
            case CHARACTER->character(d,mx,my,state);
            case CULTIVATION->cultivation(d,state);
            case JOURNAL->journal(d,state);
            case WORLD->world(d);
            case SETTINGS->{}
        }
    }
    @Override protected void heading(DrawContext d){
        if(w>=182)d.drawTexture(net.minecraft.util.Identifier.of("arcanaworld","textures/gui/arcana_world.png"),width/2-46,top+5,92,16,0,0,184,32,184,32);
        else super.heading(d);
        ArcanaTheme.mark(d,ArcanaTheme.Mark.values()[page.ordinal()],left+10,top+4,13);
    }
    private void character(DrawContext d,int mx,int my,NbtCompound state){
        if(client.player==null)return;
        if(innerW()>=358){characterSpread(d,mx,my,state);return;}
        int y=flow,available=innerW(),portrait=available>=181?52:36;
        ArcanaTheme.card(d,innerX(),y,portrait,58,ArcanaTheme.schoolColor(state.getString("active_school")),false);
        InventoryScreen.drawEntity(d,innerX()+1,y+2,innerX()+portrait-1,y+57,Math.min(25,portrait/2),.0625f,mx,my,client.player);
        int x=innerX()+portrait+8,max=available-portrait-8;
        line(d,client.player.getName(),ArcanaTheme.GOLD,x,max);
        if(state.getBoolean("fixture"))line(d,ui("fixture"),ArcanaTheme.MUTED,x,max);
        if(!ArcanaPresentation.hasSnapshot())line(d,ui("waiting"),ArcanaTheme.MUTED,x,max);
        else{
            line(d,ui("core",state.getInt("core_realm")),ArcanaTheme.LIGHT,x,max);
            line(d,ui("mana_value",Math.round(state.getDouble("mana")),state.getInt("max_mana")),ArcanaTheme.BLUE,x,max);
            String school=state.contains("yin_yang")?"arcanaworld:yin_yang":state.getString("active_school");
            line(d,ui("equipped_school",school.isEmpty()?ui("no_school"):ArcanaPresentation.schoolName(school)),ArcanaTheme.MUTED,x,max);
        }
        flow=Math.max(flow,y+64);
        section(d,ui("equipment"));
        var equipped=java.util.List.of(client.player.getInventory().getArmorStack(3),client.player.getInventory().getArmorStack(2),
            client.player.getInventory().getArmorStack(1),client.player.getInventory().getArmorStack(0),client.player.getMainHandStack(),client.player.getOffHandStack());
        int columns=Math.clamp(innerW()/22,1,equipped.size());
        for(int i=0;i<equipped.size();i++){
            int px=innerX()+i%columns*22,py=flow+i/columns*22;
            equipmentSlot(d,equipped.get(i),i,px,py,mx,my);
        }
        gap((equipped.size()+columns-1)/columns*22+3);line(d,ui("equipment_hint"),ArcanaTheme.MUTED);
    }
    private static final String[] EQUIPMENT_NAMES={"helmet","chest","legs","boots","mainhand","offhand"};
    // Original 7×7 placeholder sprites. Each is just a slot legend, never a usable item.
    private static final String[][] EQUIPMENT_GLYPHS={
        {".#####.","##...##","#.....#","#.###.#","#.#.#.#","..#.#..","......."},
        {"##...##",".#####.","..###..","..###..","..###..","..###..","..###.."},
        {".#####.",".#####.",".##.##.",".##.##.",".#...#.",".#...#.","......."},
        {".......",".#...#.",".#...#.",".#...#.","###.###","###.###","......."},
        {".....##","....##.","...##..","#.##...","###....",".##....","#......"},
        {".#####.","##...##","#.....#","#.....#",".#...#.","..#.#..","...#..."}
    };
    private void equipmentSlot(DrawContext d,net.minecraft.item.ItemStack item,int slot,int x,int y,int mx,int my){
        ArcanaTheme.sprite(d,"slot_idle",x,y,20,20);
        if(item.isEmpty()){
            String[] glyph=EQUIPMENT_GLYPHS[slot];
            for(int row=0;row<glyph.length;row++)for(int col=0;col<glyph[row].length();col++)
                if(glyph[row].charAt(col)=='#')d.fill(x+3+col*2,y+3+row*2,x+5+col*2,y+5+row*2,0x685a5870);
        }else{
            d.drawItem(item,x+2,y+2);d.drawItemInSlot(textRenderer,item,x+2,y+2);
        }
        if(mx>=x&&mx<x+20&&my>=Math.max(bodyTop,y)&&my<Math.min(bodyBottom,y+20)){
            if(item.isEmpty())setTooltip(ui("equipment."+EQUIPMENT_NAMES[slot]));
            else setTooltip(getTooltipFromItem(client,item).stream().map(Text::asOrderedText).toList());
        }
    }
    private void characterSpread(DrawContext d,int mx,int my,NbtCompound state){
        int x=innerX(),y=flow,portrait=123,gutter=5,stats=104,power=innerW()-portrait-2*gutter-stats;
        int mid=x+portrait+gutter,right=mid+power+gutter,cardHeight=142;
        int schoolColor=ArcanaTheme.schoolColor(state.getString("active_school"));
        ArcanaTheme.card(d,x,y,portrait,cardHeight,schoolColor,false);
        ArcanaTheme.card(d,mid,y,power,cardHeight,schoolColor,false);
        ArcanaTheme.card(d,right,y,stats,cardHeight,0xff706781,false);
        // The inner entity viewport is kept clear of the side sockets.
        InventoryScreen.drawEntity(d,x+27,y+12,x+portrait-27,y+98,35,.0625f,mx,my,client.player);
        var p=client.player;
        var gear=java.util.List.of(p.getInventory().getArmorStack(3),p.getInventory().getArmorStack(2),
            p.getInventory().getArmorStack(1),p.getInventory().getArmorStack(0),p.getMainHandStack(),p.getOffHandStack());
        for(int i=0;i<gear.size();i++)equipmentSlot(d,gear.get(i),i,
            i<3?x+5:x+portrait-25,y+23+(i%3)*24,mx,my);
        flow=y+6;
        line(d,p.getName(),ArcanaTheme.GOLD,mid+6,power-12);
        if(state.getBoolean("fixture"))line(d,ui("fixture"),ArcanaTheme.MUTED,mid+6,power-12);
        if(!ArcanaPresentation.hasSnapshot())line(d,ui("waiting"),ArcanaTheme.MUTED,mid+6,power-12);
        else{
            String school=state.contains("yin_yang")?"arcanaworld:yin_yang":state.getString("active_school");
            line(d,ui("equipped_school",school.isEmpty()?ui("no_school"):ArcanaPresentation.schoolName(school)),ArcanaTheme.LIGHT,mid+6,power-12);
            line(d,ui("core",state.getInt("core_realm")),ArcanaTheme.GOLD,mid+6,power-12);
            long xp=state.getLong("core_xp_milli"),need=state.getLong("core_xp_threshold_milli");
            if(state.contains("core_xp_milli",NbtElement.NUMBER_TYPE)&&need>0){
                ArcanaTheme.meter(d,mid+6,flow+1,power-12,4,xp/(double)need,schoolColor);flow+=8;
                line(d,ui("cultivation.xp",xp(xp),xp(need)),ArcanaTheme.MUTED,mid+6,power-12);
            }
            int maxMana=state.getInt("max_mana");double mana=state.getDouble("mana");
            line(d,ui("mana_value",Math.round(mana),maxMana),ArcanaTheme.BLUE,mid+6,power-12);
            if(maxMana>0){ArcanaTheme.meter(d,mid+6,flow+1,power-12,4,mana/maxMana,ArcanaTheme.BLUE);flow+=8;}
        }
        int midBottom=flow;
        flow=y+6;
        attribute(d,"generic.armor",p.getArmor(),right,stats);
        attribute(d,"generic.attack_damage",p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE),right,stats);
        attribute(d,"generic.attack_speed",p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_SPEED),right,stats);
        flow=Math.max(Math.max(midBottom,flow),y+cardHeight)+7;
        line(d,ui("equipment_hint"),ArcanaTheme.MUTED);
    }
    private void attribute(DrawContext d,String id,double value,int x,int w){
        line(d,Text.translatable("attribute.name."+id),ArcanaTheme.MUTED,x+6,w-12);
        line(d,Text.literal(String.format(java.util.Locale.ROOT,"%.1f",value)),ArcanaTheme.LIGHT,x+6,w-12);
    }

    private void cultivation(DrawContext d,NbtCompound state){
        if(!ArcanaPresentation.hasSnapshot()){line(d,ui("waiting"),ArcanaTheme.MUTED);return;}
        section(d,ui("cultivation.core"));
        line(d,ui("core",state.getInt("core_realm")),ArcanaTheme.LIGHT);
        if(!progress(d,state,"core_xp_milli","core_xp_threshold_milli"))
            line(d,ui("cultivation.core_hint"),ArcanaTheme.MUTED);
        var schools=state.getList("schools",NbtElement.COMPOUND_TYPE);
        if(state.contains("yin_yang"))
            line(d,Text.translatable("ui.arcanaworld.yin_yang.fixture_note"),ArcanaTheme.MUTED);
        else if(schools.isEmpty())line(d,ui("no_school"),ArcanaTheme.MUTED);
        for(int i=0;i<schools.size();i++){
            var school=schools.getCompound(i);
            section(d,ArcanaPresentation.schoolName(school.getString("id")));
            int level=school.getInt("mastery_level");
            Text experience=school.contains("elemental_exp",NbtElement.NUMBER_TYPE)?Text.literal(xp(school.getLong("elemental_exp")))
                :Text.literal("–");
            line(d,ui("cultivation.elemental",school.getInt("elemental_realm"),experience),ArcanaTheme.LIGHT);
            progress(d,school,"elemental_exp","elem_xp_threshold_milli");
            line(d,ui("cultivation.mastery",level),ArcanaTheme.GOLD);
            long value=school.getLong("mastery_exp"),threshold=school.getLong("mastery_threshold");
            if(level>=1000){meter(d,1,ArcanaTheme.GOLD);line(d,ui("cultivation.mastery_max"),ArcanaTheme.MUTED);}
            else if(threshold>0){
                meter(d,value/(double)threshold,ArcanaTheme.BLUE);
                line(d,ui("cultivation.xp",xp(value),xp(threshold)),ArcanaTheme.MUTED);
            }
        }
        section(d,ui("cultivation.methods"));
        line(d,ui("cultivation.method_list"),ArcanaTheme.LIGHT);
        line(d,ui("cultivation.method_note"),ArcanaTheme.MUTED);
    }
    private boolean progress(DrawContext d,NbtCompound state,String valueKey,String thresholdKey){
        if(!state.contains(valueKey,NbtElement.NUMBER_TYPE)||!state.contains(thresholdKey,NbtElement.NUMBER_TYPE))return false;
        long current=state.getLong(valueKey),needed=state.getLong(thresholdKey);
        if(current<0||needed<=0)return false;
        meter(d,current/(double)needed,ArcanaTheme.BLUE);
        line(d,ui("cultivation.xp",xp(current),xp(needed)),ArcanaTheme.MUTED);
        return true;
    }
    private void journal(DrawContext d,NbtCompound state){
        section(d,ui("journal.training"));
        if(!ArcanaPresentation.hasSnapshot()){line(d,ui("waiting"),ArcanaTheme.MUTED);return;}
        if(!state.getBoolean("training_enabled")&&state.getString("training_state").equals("not_started"))line(d,ui("journal.no_active"),ArcanaTheme.MUTED);
        else{
            line(d,ui("training."+state.getString("training_state")),ArcanaTheme.LIGHT);
            if(state.getString("training_state").equals("active"))line(d,ui("journal.objective"),ArcanaTheme.MUTED);
            if(state.getString("training_state").equals("completed"))line(d,ui(state.getBoolean("training_reward")?"training.received":"training.pending"),ArcanaTheme.MUTED);
        }
        int pending=state.getInt("pending_nature");
        if(pending>0)line(d,ui("journal.nature",pending),ArcanaTheme.BLUE);
        section(d,ui("journal.contracts"));
        line(d,ui("unconnected"),ArcanaTheme.MUTED);
    }
    private void world(DrawContext d){
        section(d,ui("world.map"));
        if(client.player!=null){
            var pos=client.player.getBlockPos();
            line(d,ui("world.coordinates",pos.getX(),pos.getY(),pos.getZ()),ArcanaTheme.LIGHT);
            int scale=innerW()>=156?3:2;
            ArcanaPresentation.MAP.render(d,client,innerX()+3,flow+4,scale);
            gap(ArcanaMap.SIZE*scale+11);
        }
        line(d,ui("world.map_hint"),ArcanaTheme.MUTED);
        section(d,ui("world.directory"));
        line(d,ui("world.directory_hint"),ArcanaTheme.LIGHT);
    }
    boolean wantsMap(){return page==Page.WORLD;}
    private static String xp(long milli){return java.math.BigDecimal.valueOf(milli,3).stripTrailingZeros().toPlainString();}
}
