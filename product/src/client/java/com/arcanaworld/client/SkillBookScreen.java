package com.arcanaworld.client;

import com.arcanaworld.network.SelectSchoolPayload;
import com.arcanaworld.network.ToggleStancePayload;
import java.util.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Deep Magitech Grimoire: School emblems, 5-ability cards (3 Active + Passive + Ultimate), Mastery & UX/VFX config. */
final class SkillBookScreen extends Screen {
    private int panelX, panelY, panelW, panelH;

    private String shown="";
    private int schoolPage;
    private final Screen back;
    SkillBookScreen(){this(null);}
    SkillBookScreen(Screen back) {
        super(Text.translatable("screen.arcanaworld.skills"));this.back=back;
    }

    @Override public void renderBackground(DrawContext draw,int x,int y,float delta){}
    @Override public void close(){client.setScreen(back);}
    @Override public boolean shouldPause() { return false; }

    @Override
    protected void init() {
        if(width<410||height<238){client.setScreen(new CompactSkillBook(back));return;}
        panelW = Math.min(416, width - 16);
        panelH = Math.min(266, height - 16);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        var state = ArcanaPresentation.state();
        String selected=state.activeSchool();boolean changed=!shown.equals(selected);shown=selected;
        var schools=state.schools();
        int tabY=panelY+29,inner=panelW-68;
        int perPage=Math.max(1,Math.min(5,inner/66)),pages=Math.max(1,(schools.size()+perPage-1)/perPage);
        if(changed)for(int i=0;i<schools.size();i++)if(schools.get(i).id().equals(shown)){schoolPage=i/perPage;break;}
        schoolPage=Math.clamp(schoolPage,0,pages-1);
        int tabX=panelX+34,tabW=(inner-3*(perPage-1))/perPage;
        if(pages>1){
            var prev=addDrawableChild(new ArcanaTheme.Button(panelX+12,tabY,18,18,Text.literal("<"),b->{schoolPage--;clearChildren();init();},false,()->false));
            prev.active=schoolPage>0;
            prev.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.translatable("screen.arcanaworld.previous_schools")));
            var next=addDrawableChild(new ArcanaTheme.Button(panelX+panelW-30,tabY,18,18,Text.literal(">"),b->{schoolPage++;clearChildren();init();},false,()->false));
            next.active=schoolPage+1<pages;
            next.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.translatable("screen.arcanaworld.next_schools")));
        }
        for(int col=0;col<perPage&&schoolPage*perPage+col<schools.size();col++){
            String id=schools.get(schoolPage*perPage+col).id();var title=Text.translatable("school."+id.replace(':','.'));
            var btn=addDrawableChild(new ArcanaTheme.Button(tabX+col*(tabW+3),tabY,tabW,18,title,b->{
                if(ClientPlayNetworking.canSend(SelectSchoolPayload.ID))ClientPlayNetworking.send(new SelectSchoolPayload(Identifier.of(id)));
            },true,()->id.equals(shown)));
            btn.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(title));
        }

        // Bottom control bar: UX/VFX settings & Passive Stance toggle (when applicable) + Done
        int footerY = panelY + panelH - 26;
        addDrawableChild(new ArcanaTheme.Button(panelX + 12, footerY, 96, 18,flashLabel(), b -> {
            ClientPreferences.toggleReducedFlash();
            b.setMessage(flashLabel());
        },false,()->false));

        addDrawableChild(new ArcanaTheme.Button(panelX + 112, footerY, 76, 18,qualityLabel(), b -> {
            ClientPreferences.cycleVfxQuality();
            b.setMessage(qualityLabel());
        },false,()->false));

        addDrawableChild(new ArcanaTheme.Button(panelX + 192, footerY, 68, 18,shakeLabel(), b -> {
            ClientPreferences.toggleCameraShake();
            b.setMessage(shakeLabel());
        },false,()->false));

        var active = state.activeSchoolView();
        if (active != null && active.passiveType().equals("STANCE") && panelW>=394) {
            addDrawableChild(new ArcanaTheme.Button(panelX + panelW - 122, footerY, 54, 18,Text.literal(ArcanaPresentation.innateKey()), b -> {
                if (ClientPlayNetworking.canSend(ToggleStancePayload.ID)) {
                    ClientPlayNetworking.send(new ToggleStancePayload((byte) 1));
                }
            },false,()->false));
        }

        addDrawableChild(new ArcanaTheme.Button(panelX + panelW - 64, footerY, 52, 18,Text.translatable("gui.done"), b -> close(),false,()->false));
    }

    private static String label(String key,Object... args){
        return Text.translatable("ui.arcanaworld.magitech."+key,args).getString();
    }
    private Text flashLabel() {
        return Text.literal(label("flash",label(ClientPreferences.reducedFlash()?"off":"on")));
    }

    private Text qualityLabel() {
        return Text.literal("VFX: " + ClientPreferences.vfxQuality().name());
    }

    private Text shakeLabel() {
        return Text.literal(label("shake",label(ClientPreferences.cameraShake()?"on":"off")));
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        if(!shown.equals(ArcanaPresentation.activeSchool())){clearChildren();init();}
        ArcanaTheme.backdrop(draw,width,height);
        MagitechGui.drawPanel(draw, panelX, panelY, panelW, panelH);

        // Leave the title/logo as a single line; let the skills use the freed vertical space.
        draw.drawCenteredTextWithShadow(textRenderer,getTitle(),width/2,panelY+12,ArcanaTheme.LIGHT);

        var state = ArcanaPresentation.state();
        var active = state.activeSchoolView();
        if (active == null) {
            draw.drawText(textRenderer, Text.translatable("screen.arcanaworld.no_school"), panelX + 18, panelY + 72, 0xffc4d0d4, false);
            super.render(draw, mouseX, mouseY, delta);
            return;
        }

        var theme = SchoolTheme.of(active.id());
        // Inset sub-panel for active school summary + 5 abilities
        int bodyX = panelX + 12;
        int bodyY = panelY + 51;
        int bodyW = panelW - 24;
        int bodyH = panelH - 83;
        MagitechGui.drawInsetPanel(draw, bodyX, bodyY, bodyW, bodyH);

        // School Emblem + Mastery header
        MagitechGui.drawSchoolPedestal(draw, bodyX + 6, bodyY + 5);
        draw.drawTexture(theme.emblemTexture(), bodyX + 8, bodyY + 7, 0, 0, 24, 24, 24, 24);
        String schoolName = Text.translatable("school." + active.id().replace(':', '.')).getString();
        draw.drawText(textRenderer, schoolName + "  ·  Core C" + state.coreRealm() + " / Elem E" + active.elementalRealm(),
            bodyX + 38, bodyY + 8, theme.highlightArgb(255), true);
        draw.drawText(textRenderer, Text.translatable("screen.arcanaworld.mastery", active.masteryLevel(), active.masteryExp() / 1000L),
            bodyX + 38, bodyY + 19, 0xff99cbd0, false);

        List<Text> hoverTooltip = null;

        // Render 3 regular active skills + Passive Slot + Ultimate Showcase
        int rowY = bodyY + 34;
        int col1W = (bodyW - 18) / 2;
        int col2X = bodyX + col1W + 12;

        for (int i = 0; i < 3 && i < active.skills().size(); i++) {
            var skill = active.skills().get(i);
            int sy = rowY + i * 30;
            MagitechGui.drawNormalSocket(draw, bodyX + 8, sy, false);
            draw.drawTexture(skill.iconTexture(), bodyX + 11, sy + 3, 0, 0, 18, 18, 18, 18);
            draw.drawText(textRenderer, textRenderer.trimToWidth("["+ArcanaPresentation.boundKey(i+1)+"] "+Text.translatable("skill." + skill.id().replace(':', '.')).getString(),col1W-36),
                bodyX + 36, sy + 2, skill.unlocked() ? 0xffe4edf2 : 0xff707c86, true);
            String meta = skill.unlocked()
                ? stats(skill)+" · "+ArcanaHudOverlay.formatCooldown(skill.cooldownTicks())
                : Text.translatable("screen.arcanaworld.skill_locked").getString();
            draw.drawText(textRenderer, textRenderer.trimToWidth(meta,col1W-36), bodyX + 36, sy + 13, 0xff97aab5, false);
            if (mouseX >= bodyX + 8 && mouseX <= bodyX + col1W && mouseY >= sy && mouseY <= sy + 26) {
                hoverTooltip = buildSkillTooltip(skill, state.mana());
            }
        }

        // Right column top: PASSIVE Card
        int py = rowY;
        MagitechGui.drawPassiveSocket(draw, col2X, py);
        draw.drawTexture(active.passiveIconTexture(), col2X + 5, py + 5, 0, 0, 18, 18, 18, 18);
        var timers=InnateUi.timers(active);
        String passiveKey="passive."+active.passiveId().replace(':','.');
        String title=Text.translatable(passiveKey).getString();
        if(timers.separateProc())title=(active.stanceAlternate()?"II · ":"I · ")+title;
        draw.drawText(textRenderer,textRenderer.trimToWidth(title,col1W-34),col2X+32,py+2,0xff8df0e8,true);
        var statuses=new ArrayList<Text>();
        if(timers.separateProc()){
            statuses.add(InnateUi.track("switch",timers.primaryTicks()));
            statuses.add(InnateUi.track("ambush",timers.procTicks()));
        }else if(timers.manual()==com.arcanaworld.presentation.InnateTimers.Manual.ACTIVATE){
            statuses.add(InnateUi.track("activation",timers.primaryTicks()));
        }else statuses.add(Text.literal(describePassiveStatus(active)));
        for(int j=0;j<statuses.size();j++)draw.drawText(textRenderer,textRenderer.trimToWidth(statuses.get(j).getString(),col1W-34),
            col2X+32,py+13+j*10,0xffa6bcc4,false);
        if(mouseX>=col2X&&mouseX<=bodyX+bodyW-8&&mouseY>=py&&mouseY<=py+32){
            hoverTooltip=new ArrayList<>();
            hoverTooltip.add(Text.translatable(passiveKey));
            hoverTooltip.add(Text.translatable(passiveKey+".details"));
            if(timers.separateProc())hoverTooltip.add(Text.translatable(passiveKey+(active.stanceAlternate()?".alternate":".default")));
            hoverTooltip.addAll(statuses);
        }

        // Right column bottom: ULTIMATE Showcase Card
        if (active.skills().size() >= 4) {
            var ult = active.skills().get(3);
            int uy = rowY + 34;
            MagitechGui.drawInsetPanel(draw, col2X - 2, uy - 2, col1W + 2, 54);
            MagitechGui.drawUltimateSocket(draw, col2X + 4, uy + 6);
            draw.drawTexture(ult.iconTexture(), col2X + 9, uy + 11, 0, 0, 22, 22, 22, 22);
            draw.drawText(textRenderer, textRenderer.trimToWidth("["+ArcanaPresentation.boundKey(4)+"] "+Text.translatable("skill." + ult.id().replace(':', '.')).getString(),col1W-42),
                col2X + 40, uy + 6, ult.unlocked() ? 0xffffdf7a : 0xff7b858b, true);
            draw.drawText(textRenderer,
                textRenderer.trimToWidth(stats(ult),col1W-42),
                col2X + 40, uy + 18, 0xffc8d4dc, false);
            draw.drawText(textRenderer,
                textRenderer.trimToWidth(label("timing",String.format(Locale.ROOT,"%.2f",ult.castTicks()/20.),ArcanaHudOverlay.formatCooldown(ult.cooldownTicks())),col1W-42),
                col2X + 40, uy + 29, 0xffa6b8c4, false);
            if (mouseX >= col2X && mouseX <= bodyX + bodyW - 8 && mouseY >= uy && mouseY <= uy + 52) {
                hoverTooltip = buildSkillTooltip(ult, state.mana());
            }
        }

        super.render(draw, mouseX, mouseY, delta);
        if (hoverTooltip != null) {
            var lines=new ArrayList<net.minecraft.text.OrderedText>();
            for(var line:hoverTooltip)lines.addAll(textRenderer.wrapLines(line,Math.min(230,width-28)));
            draw.drawOrderedTooltip(textRenderer,lines,mouseX,mouseY);
        }
    }

    private String describePassiveStatus(ClientArcanaState.SchoolView active) {
        return switch (active.passiveType()) {
            case "STANCE" -> {
                String mode = Text.translatable("passive."+active.passiveId().replace(':','.')+(active.stanceAlternate()?".alternate":".default")).getString();
                yield active.stanceCooldown() > 0 ? mode + " (CD " + ArcanaHudOverlay.formatCooldown(active.stanceCooldown()) + ")" : mode;
            }
            case "CONDITIONAL" -> active.passiveCooldown() > 0 ? "ICD: " + ArcanaHudOverlay.formatCooldown(active.passiveCooldown()) : label("ready");
            case "ACCUMULATION" -> {
                int cap = active.id().equals("arcanaworld:lightning") ? 4 : active.id().endsWith(":chrono")?2:3;
                String extra = active.id().equals("arcanaworld:chaos") ? " [" + SchoolTheme.entropyLabel(active.entropyCycle()) + "]" : "";
                yield "Charge " + active.passiveCharge() + "/" + cap + extra
                    + (active.passiveCooldown() > 0 ? " · ICD " + ArcanaHudOverlay.formatCooldown(active.passiveCooldown()) : "");
            }
            default -> label("always");
        };
    }

    private String stats(ClientArcanaState.SkillView skill) {
        String damage=SkillDamageUi.headline(skill.damagePreview()).getString();
        String mana=Text.translatable("ui.arcanaworld.skill_damage.mana",skill.manaCost()).getString();
        return damage.isEmpty()?mana:damage+" · "+mana;
    }

    private List<Text> buildSkillTooltip(ClientArcanaState.SkillView skill, double currentMana) {
        List<Text> lines = new ArrayList<>();
        lines.add(Text.translatable("skill." + skill.id().replace(':', '.')));
        lines.add(Text.literal(String.format(Locale.ROOT, "Shape: %s · Range: %.1fm · Max Targets: %d", skill.shape(), skill.range(), skill.maxTargets())));
        lines.addAll(SkillDamageUi.details(skill.damagePreview()));
        lines.add(Text.translatable("ui.arcanaworld.skill_damage.cast",SkillDamageUi.number(skill.castTicks()/20.0)));
        lines.add(Text.literal(String.format(Locale.ROOT, "Mana: %d (You: %.0f) · Cooldown: %.1fs", skill.manaCost(), currentMana, skill.cooldownTicks() / 20.0)));
        if (skill.cooldown() > 0) {
            lines.add(Text.literal("Remaining CD: " + ArcanaHudOverlay.formatCooldown(skill.cooldown())));
        }
        return lines;
    }
}
