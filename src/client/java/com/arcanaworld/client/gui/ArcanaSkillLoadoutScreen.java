package com.arcanaworld.client.gui;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.component.DualGateValidator;
import com.arcanaworld.mana.ManaEconomyManager;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Clean Magitech Dual-Gate Skill & Loadout Screen (Accessible from H -> Skills).
 *
 * - Displays active awakened school with crisp 32x32 school emblem.
 * - Lists available skills for the active school with scroll support.
 * - Allows selecting one of the 5 Dual-Gate slots ([Z], [X], [C], [V], [B]) and equipping/clearing skills.
 * - Zero text overflow via wrapped/clipped lines inside crisp procedural Magitech borders.
 */
public class ArcanaSkillLoadoutScreen extends Screen {

    private static final int PANEL_WIDTH = 310;
    private static final int PANEL_HEIGHT = 216;
    private static final int VISIBLE_ROWS = 6;

    private int panelLeft;
    private int panelTop;
    private int scrollOffset = 0;
    private int selectedSlot = 0;
    private ArcanaSkill selectedSkill = null;
    private List<ArcanaSkill> schoolSkills = new ArrayList<>();
    private String feedbackMsg = "";

    private ButtonWidget equipBtn;
    private ButtonWidget clearBtn;

    public ArcanaSkillLoadoutScreen() {
        super(Text.translatable("gui.arcanaworld.skills.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = Math.max(4, (this.width - PANEL_WIDTH) / 2);
        this.panelTop = Math.max(4, (this.height - PANEL_HEIGHT) / 2);

        rebuildSkillList();

        // Equip & Clear buttons in right details pane
        equipBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.skills.equip"), btn -> handleEquip())
                .dimensions(panelLeft + 158, panelTop + 162, 68, 16)
                .build();
        addDrawableChild(equipBtn);

        clearBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.skills.clear"), btn -> {
            ArcanaClientState.get().clearSlotAndSync(selectedSlot);
            feedbackMsg = "§eCleared slot " + (selectedSlot + 1);
        }).dimensions(panelLeft + 230, panelTop + 162, 68, 16).build();
        addDrawableChild(clearBtn);

        // Back button to Progression Screen
        ButtonWidget backBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.skills.back"), btn -> {
            if (this.client != null) {
                this.client.setScreen(new ArcanaProgressionScreen());
            }
        }).dimensions(panelLeft + 12, panelTop + PANEL_HEIGHT - 24, 72, 16).build();
        addDrawableChild(backBtn);

        // Close button
        ButtonWidget closeBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                .dimensions(panelLeft + PANEL_WIDTH - 76, panelTop + PANEL_HEIGHT - 24, 64, 16)
                .build();
        addDrawableChild(closeBtn);
    }

    private void rebuildSkillList() {
        String active = ArcanaClientState.get().getActiveSchool();
        schoolSkills = new ArrayList<>();
        if (active != null && !active.isEmpty()) {
            for (ArcanaSkill skill : SkillRegistry.all()) {
                if (skill.schoolId().getPath().equalsIgnoreCase(active)) {
                    schoolSkills.add(skill);
                }
            }
        }
        if (selectedSkill == null && !schoolSkills.isEmpty()) {
            selectedSkill = schoolSkills.get(0);
        }
    }

    private void handleEquip() {
        if (selectedSkill == null) {
            return;
        }
        ArcanaClientState state = ArcanaClientState.get();
        int coreRealm = Math.max(1, state.getCoreRealm());
        String active = state.getActiveSchool();
        int elemTier = state.getElementalRealms().getOrDefault(active, 1);
        boolean isWeapon = (selectedSlot == DualGateValidator.WEAPON_SKILL_SLOT);

        if (!DualGateValidator.canAssignSkill(selectedSlot, coreRealm, active, selectedSkill.schoolId().getPath(), selectedSkill.tier(), isWeapon, elemTier, false)) {
            feedbackMsg = "§cDual-Gate locked for slot " + (selectedSlot + 1);
            return;
        }
        if (state.assignAndSync(selectedSlot, selectedSkill)) {
            feedbackMsg = "§aEquipped " + selectedSkill.name().getString() + " -> Slot " + (selectedSlot + 1);
        } else {
            feedbackMsg = "§cSlot type mismatch!";
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // NO-OP to prevent double blur
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        // 1. Crisp Magitech Panel Frame
        drawFrame(context, panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT);

        ArcanaClientState state = ArcanaClientState.get();
        String activeSchool = state.getActiveSchool();
        int coreRealm = Math.max(1, state.getCoreRealm());

        // 2. Header
        Text title = Text.translatable("gui.arcanaworld.skills.title");
        context.drawText(this.textRenderer, title, panelLeft + 12, panelTop + 9, 0xFFFFD36A, true);

        if (activeSchool != null && !activeSchool.isEmpty()) {
            Identifier icon = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/schools/" + activeSchool.toLowerCase(Locale.ROOT) + ".png");
            context.drawTexture(icon, panelLeft + PANEL_WIDTH - 108, panelTop + 5, 0, 0, 16, 16, 16, 16);
            Text schoolName = Text.translatable("school.arcanaworld." + activeSchool.toLowerCase(Locale.ROOT));
            context.drawText(this.textRenderer, schoolName, panelLeft + PANEL_WIDTH - 88, panelTop + 9, 0xFF5CE1FF, false);
        }
        context.fill(panelLeft + 8, panelTop + 24, panelLeft + PANEL_WIDTH - 8, panelTop + 25, 0xFFD4AF37);

        // 3. Left Column: Skill List
        int listX = panelLeft + 10;
        int listY = panelTop + 30;
        int listW = 138;
        int listH = 152;
        context.fill(listX, listY, listX + listW, listY + listH, 0xCC0A101B);
        context.drawBorder(listX, listY, listW, listH, 0xFF283E5C);

        if (schoolSkills.isEmpty()) {
            List<OrderedText> emptyLines = this.textRenderer.wrapLines(Text.translatable("gui.arcanaworld.skills.none"), listW - 12);
            for (int i = 0; i < emptyLines.size(); i++) {
                context.drawText(this.textRenderer, emptyLines.get(i), listX + 6, listY + 12 + i * 10, 0xFF8E9EB5, false);
            }
        } else {
            int rowH = 24;
            for (int i = 0; i < VISIBLE_ROWS; i++) {
                int idx = scrollOffset + i;
                if (idx >= schoolSkills.size()) break;
                ArcanaSkill skill = schoolSkills.get(idx);
                int ry = listY + 4 + (i * rowH);
                boolean isSelected = (skill == selectedSkill);
                boolean isHovered = mouseX >= listX + 3 && mouseX < listX + listW - 3 && mouseY >= ry && mouseY < ry + rowH - 2;

                int bg = isSelected ? 0xFF1A3554 : (isHovered ? 0xFF13243B : 0xFF0E1726);
                int border = isSelected ? 0xFF5CE1FF : 0xFF22344D;
                context.fill(listX + 3, ry, listX + listW - 3, ry + rowH - 2, bg);
                context.drawBorder(listX + 3, ry, listW - 6, rowH - 2, border);

                Identifier rowIcon = com.arcanaworld.client.vfx.core.SkillIconResolver.resolve(skill);
                context.drawTexture(rowIcon, listX + 6, ry + 3, 0, 0, 16, 16, 16, 16);

                int effMana = ManaEconomyManager.calculateEffectiveManaCost(skill.manaCost(), 0.0);
                List<OrderedText> nameLines = this.textRenderer.wrapLines(skill.name(), listW - 34);
                if (!nameLines.isEmpty()) {
                    context.drawText(this.textRenderer, nameLines.get(0), listX + 26, ry + 3, isSelected ? 0xFFFFD36A : 0xFFF2F7FF, false);
                }
                String meta = "Mana " + effMana + " • CD " + String.format(Locale.ROOT, "%.1fs", skill.cooldownTicks() / 20.0f);
                context.drawText(this.textRenderer, meta, listX + 26, ry + 13, 0xFF7D9BB8, false);
            }
        }

        // 4. Right Column: Details & 5 Dual-Gate Slots
        int rightX = panelLeft + 154;
        int rightW = PANEL_WIDTH - 164;

        // Top details box
        context.fill(rightX, listY, rightX + rightW, listY + 74, 0xCC0A101B);
        context.drawBorder(rightX, listY, rightW, 74, 0xFF283E5C);
        if (selectedSkill != null) {
            context.drawText(this.textRenderer, selectedSkill.name(), rightX + 6, listY + 6, 0xFFFFD36A, true);
            int effMana = ManaEconomyManager.calculateEffectiveManaCost(selectedSkill.manaCost(), 0.0);
            String stats = "Tier " + selectedSkill.tier() + "  |  Mana: " + effMana + "  |  CD: " + String.format(Locale.ROOT, "%.1fs", selectedSkill.cooldownTicks() / 20.0f);
            context.drawText(this.textRenderer, stats, rightX + 6, listY + 18, 0xFF5CE1FF, false);

            List<OrderedText> desc = this.textRenderer.wrapLines(selectedSkill.description(), rightW - 12);
            for (int i = 0; i < Math.min(4, desc.size()); i++) {
                context.drawText(this.textRenderer, desc.get(i), rightX + 6, listY + 31 + (i * 10), 0xFFB8C7DC, false);
            }
        }

        // 5 Dual-Gate Slots Selector
        int slotBoxY = listY + 80;
        context.fill(rightX, slotBoxY, rightX + rightW, slotBoxY + 46, 0xCC0A101B);
        context.drawBorder(rightX, slotBoxY, rightW, 46, 0xFF283E5C);
        context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.skills.slots_header"), rightX + 6, slotBoxY + 4, 0xFFFFC95C, false);

        String[] keys = {"Z", "X", "C", "V", "B"};
        boolean[] unlocked = {coreRealm >= 1, coreRealm >= 2, coreRealm >= 3, coreRealm >= 3, coreRealm >= 4};
        int slotStartX = rightX + 8;
        int slotY = slotBoxY + 16;
        for (int s = 0; s < 5; s++) {
            int sx = slotStartX + (s * 27);
            boolean isSel = (s == selectedSlot);
            int sBg = !unlocked[s] ? 0xFF1A1014 : (isSel ? 0xFF1D3B5E : 0xFF111C2E);
            int sBorder = !unlocked[s] ? 0xFF6B242B : (isSel ? 0xFFFFD36A : 0xFF3A557A);
            context.fill(sx, slotY, sx + 22, slotY + 22, sBg);
            context.drawBorder(sx, slotY, 22, 22, sBorder);

            ArcanaSkill eq = state.loadout().get(s);
            if (!unlocked[s]) {
                int bw = this.textRenderer.getWidth("X");
                context.drawText(this.textRenderer, "X", sx + (22 - bw) / 2, slotY + 7, 0xFFAA4444, false);
            } else if (eq != null) {
                Identifier eqIcon = com.arcanaworld.client.vfx.core.SkillIconResolver.resolve(eq);
                context.drawTexture(eqIcon, sx + 3, slotY + 3, 0, 0, 16, 16, 16, 16);
            } else {
                int bw = this.textRenderer.getWidth(keys[s]);
                context.drawText(this.textRenderer, keys[s], sx + (22 - bw) / 2, slotY + 7, 0xFF8E9EB5, false);
            }
        }

        // Feedback line
        if (!feedbackMsg.isEmpty()) {
            List<OrderedText> fbLines = this.textRenderer.wrapLines(Text.literal(feedbackMsg), rightW);
            if (!fbLines.isEmpty()) {
                context.drawText(this.textRenderer, fbLines.get(0), rightX, panelTop + 182, 0xFFFFFFFF, false);
            }
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Click skill list row
        int listX = panelLeft + 10;
        int listY = panelTop + 30;
        int listW = 138;
        int rowH = 24;
        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int idx = scrollOffset + i;
            if (idx >= schoolSkills.size()) break;
            int ry = listY + 4 + (i * rowH);
            if (mouseX >= listX + 3 && mouseX < listX + listW - 3 && mouseY >= ry && mouseY < ry + rowH - 2) {
                selectedSkill = schoolSkills.get(idx);
                return true;
            }
        }

        // Click one of 5 slots
        int rightX = panelLeft + 154;
        int slotStartX = rightX + 8;
        int slotY = listY + 80 + 16;
        for (int s = 0; s < 5; s++) {
            int sx = slotStartX + (s * 27);
            if (mouseX >= sx && mouseX < sx + 22 && mouseY >= slotY && mouseY < slotY + 22) {
                selectedSlot = s;
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (schoolSkills.size() > VISIBLE_ROWS) {
            int maxScroll = schoolSkills.size() - VISIBLE_ROWS;
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private static void drawFrame(DrawContext context, int x, int y, int w, int h) {
        context.fill(x + 3, y + 3, x + w + 3, y + h + 3, 0x66000000);
        context.fill(x, y, x + w, y + h, 0xF50E1624);
        context.fill(x + 2, y + 2, x + w - 2, y + 24, 0xFF131E31);
        context.drawBorder(x, y, w, h, 0xFF2B3F5E);
        context.drawBorder(x + 1, y + 1, w - 2, h - 2, 0xFF162338);
        int gold = 0xFFE5B94E;
        context.fill(x + 2, y + 2, x + 5, y + 5, gold);
        context.fill(x + w - 5, y + 2, x + w - 2, y + 5, gold);
        context.fill(x + 2, y + h - 5, x + 5, y + h - 2, gold);
        context.fill(x + w - 5, y + h - 5, x + w - 2, y + h - 2, gold);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
