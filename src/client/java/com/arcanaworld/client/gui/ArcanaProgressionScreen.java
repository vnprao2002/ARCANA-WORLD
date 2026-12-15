package com.arcanaworld.client.gui;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.component.PlayerProgressionData;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Modern Arcana Progression Screen (Phase 2 Vertical Slice).
 *
 * Implements a blocky, Minecraft-compatible pixel-art interface.
 * Double-blur issue resolved by eliminating redundant background shader passes.
 * Full Vietnamese & English localization support.
 */
public class ArcanaProgressionScreen extends Screen {

    private static final Identifier PROGRESSION_PANEL = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/progression_panel.png");
    private static final Identifier SLOT_NORMAL = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/slot_frame_normal.png");
    private static final Identifier SLOT_ULTIMATE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/slot_frame_ultimate.png");
    private static final Identifier SLOT_WEAPON = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/slot_frame_weapon.png");
    private static final Identifier SLOT_LOCKED = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/slot_frame_locked.png");
    private static final Identifier SCHOOL_FRAME_ACTIVE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/school_frame_active.png");

    private static final int PANEL_WIDTH = 256;
    private static final int PANEL_HEIGHT = 256;

    private final List<ButtonWidget> schoolSwitchButtons = new ArrayList<>();
    private int panelLeft;
    private int panelTop;

    public ArcanaProgressionScreen() {
        super(Text.translatable("gui.arcanaworld.progression.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = Math.max(0, (this.width - PANEL_WIDTH) / 2);
        this.panelTop = Math.max(0, (this.height - PANEL_HEIGHT) / 2);
        refreshWidgets();
    }

    private void refreshWidgets() {
        clearChildren();
        schoolSwitchButtons.clear();

        ArcanaClientState state = ArcanaClientState.get();

        // If not registered, progression controls are locked
        if (!state.isRegistered()) {
            ButtonWidget closeBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                    .dimensions(panelLeft + 98, panelTop + 228, 60, 16)
                    .build();
            addDrawableChild(closeBtn);
            return;
        }

        // Pre-create switch buttons for up to 5 awakened schools; visibility controlled dynamically in render()
        int startY = panelTop + 58;
        int rowHeight = 15;
        for (int i = 0; i < PlayerProgressionData.MAX_AWAKENED_SCHOOLS; i++) {
            final int slotIndex = i;
            ButtonWidget switchBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.progression.select"), btn -> {
                List<String> currentAwakened = ArcanaClientState.get().getAwakenedSchools();
                if (slotIndex < currentAwakened.size()) {
                    ArcanaClientState.get().requestSelectActiveSchool(currentAwakened.get(slotIndex));
                }
            }).dimensions(panelLeft + 188, startY + (i * rowHeight), 48, 13).build();
            switchBtn.visible = false;
            addDrawableChild(switchBtn);
            schoolSwitchButtons.add(switchBtn);
        }

        // Skills button (opens interactive Dual-Gate Skill & Loadout screen)
        ButtonWidget skillsBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.progression.open_skills"), btn -> {
            if (this.client != null) {
                this.client.setScreen(new ArcanaSkillLoadoutScreen());
            }
        }).dimensions(panelLeft + 54, panelTop + 226, 72, 16).build();
        addDrawableChild(skillsBtn);

        // Close button at bottom
        ButtonWidget closeBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                .dimensions(panelLeft + 132, panelTop + 226, 70, 16)
                .build();
        addDrawableChild(closeBtn);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Intentionally NO-OP.
        // Prevents Screen.render from calling applyBlur and renderDarkening again at the end of render()!
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Run single background pass (blurs and darkens world once)
        super.renderBackground(context, mouseX, mouseY, delta);

        ArcanaClientState state = ArcanaClientState.get();
        int coreRealm = Math.max(1, Math.min(6, state.getCoreRealm()));
        double progress = Math.max(0.0, Math.min(100.0, state.getCoreRealmProgress()));
        String activeSchool = state.getActiveSchool();
        List<String> awakened = state.getAwakenedSchools();
        Map<String, Integer> masteryMap = state.getSchoolMastery();
        Map<String, Integer> elemMap = state.getElementalRealms();

        // 2. Draw Main Panel Background (New Blocky Minecraft Pixel Art Texture)
        context.drawTexture(PROGRESSION_PANEL, panelLeft, panelTop, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 256, 256);

        // 3. Locked State Check: If player has not registered with an organization
        if (!state.isRegistered()) {
            Text lockedTitle = Text.translatable("gui.arcanaworld.progression.locked_title");
            int ltW = this.textRenderer.getWidth(lockedTitle);
            context.drawText(this.textRenderer, lockedTitle, panelLeft + (PANEL_WIDTH - ltW) / 2, panelTop + 14, 0xFFFF5555, true);

            // Shaded inner box
            context.fill(panelLeft + 18, panelTop + 36, panelLeft + PANEL_WIDTH - 18, panelTop + 220, 0xEE0D1420);
            context.drawBorder(panelLeft + 18, panelTop + 36, PANEL_WIDTH - 36, 184, 0xFF8B2525);

            int centerY = panelTop + 48;
            Text h1 = Text.translatable("gui.arcanaworld.progression.reg_required_h1");
            context.drawText(this.textRenderer, h1, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(h1)) / 2, centerY, 0xFFFF7373, true);

            centerY += 16;
            Text sub = Text.translatable("gui.arcanaworld.progression.reg_required_sub");
            context.drawText(this.textRenderer, sub, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(sub)) / 2, centerY, 0xFFFFD36A, false);

            centerY += 14;
            Text note1 = Text.translatable("gui.arcanaworld.progression.reg_required_note");
            context.drawText(this.textRenderer, note1, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(note1)) / 2, centerY, 0xFF9BB3D0, false);

            centerY += 20;
            Text s1 = Text.translatable("gui.arcanaworld.progression.reg_required_step1");
            context.drawText(this.textRenderer, s1, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(s1)) / 2, centerY, 0xFF5CE1FF, false);

            centerY += 12;
            Text s1b = Text.translatable("gui.arcanaworld.progression.reg_required_step1_sub");
            context.drawText(this.textRenderer, s1b, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(s1b)) / 2, centerY, 0xFF7D90AA, false);

            centerY += 18;
            Text s2 = Text.translatable("gui.arcanaworld.progression.reg_required_step2");
            context.drawText(this.textRenderer, s2, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(s2)) / 2, centerY, 0xFF5CE1FF, false);

            centerY += 12;
            Text s2b = Text.translatable("gui.arcanaworld.progression.reg_required_step2_sub");
            context.drawText(this.textRenderer, s2b, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(s2b)) / 2, centerY, 0xFF7D90AA, false);

            centerY += 24;
            Text esc = Text.translatable("gui.arcanaworld.common.press_esc");
            context.drawText(this.textRenderer, esc, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(esc)) / 2, centerY, 0xFF556677, false);

            super.render(context, mouseX, mouseY, delta);
            return;
        }

        // 4. Header Title & Core Realm
        Text title = Text.translatable("gui.arcanaworld.progression.title");
        int titleW = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, panelLeft + (PANEL_WIDTH - titleW) / 2, panelTop + 12, 0xFFFFD36A, true);

        Text realmName = Text.translatable("gui.arcanaworld.progression.core_realm_format", coreRealm, Text.translatable("realm.arcanaworld.core." + coreRealm));
        int realmW = this.textRenderer.getWidth(realmName);
        context.drawText(this.textRenderer, realmName, panelLeft + (PANEL_WIDTH - realmW) / 2, panelTop + 24, 0xFF5CE1FF, false);

        // 5. Core Realm Progress Bar
        int barX = panelLeft + 24;
        int barY = panelTop + 34;
        int barW = 208;
        int barH = 7;
        context.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF141D2D);
        context.drawBorder(barX - 1, barY - 1, barW + 2, barH + 2, 0xFF2A3D59);
        int fillW = (int) (barW * (progress / 100.0));
        if (fillW > 0) {
            context.fill(barX, barY, barX + fillW, barY + barH, 0xFF2292E6);
        }
        String pctStr = String.format(Locale.ROOT, "%.1f%%", progress);
        int pctW = this.textRenderer.getWidth(pctStr);
        context.drawText(this.textRenderer, pctStr, panelLeft + (PANEL_WIDTH - pctW) / 2, barY - 1, 0xFFFFFFFF, true);

        // 6. Section 1: Awakened Schools
        Text schoolSecTitle = Text.translatable("gui.arcanaworld.progression.awakened_header", awakened.size(), 5);
        context.drawText(this.textRenderer, schoolSecTitle, panelLeft + 18, panelTop + 47, 0xFFFFC95C, false);

        if (awakened.isEmpty()) {
            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.progression.no_schools"), panelLeft + 24, panelTop + 64, 0xFFB8C7DC, false);
            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.progression.awaken_hint"), panelLeft + 24, panelTop + 76, 0xFF7D90AA, false);
        } else {
            // Reset all switch buttons to hidden by default
            for (ButtonWidget btn : schoolSwitchButtons) {
                btn.visible = false;
            }

            int startY = panelTop + 58;
            int rowHeight = 15;
            for (int i = 0; i < awakened.size() && i < PlayerProgressionData.MAX_AWAKENED_SCHOOLS; i++) {
                String school = awakened.get(i);
                int rowY = startY + (i * rowHeight);

                boolean isActive = school.equalsIgnoreCase(activeSchool);

                // School Badge icon (16x16)
                Identifier schoolIcon = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/schools/" + school.toLowerCase(Locale.ROOT) + ".png");
                context.drawTexture(schoolIcon, panelLeft + 20, rowY - 1, 0, 0, 16, 16, 16, 16);

                if (isActive) {
                    context.drawTexture(SCHOOL_FRAME_ACTIVE, panelLeft + 16, rowY - 5, 0, 0, 24, 24, 24, 24);
                }

                // School Title (Left-aligned, max 36px)
                Text schoolLabel = Text.translatable("school.arcanaworld." + school.toLowerCase(Locale.ROOT));
                context.drawText(this.textRenderer, schoolLabel, panelLeft + 40, rowY + 3, isActive ? 0xFF5CE1FF : 0xFFF2F7FF, false);

                // Tier badge
                int tier = elemMap.getOrDefault(school, 1);
                Text tierText = Text.translatable("gui.arcanaworld.progression.tier_fmt", tier);
                context.drawText(this.textRenderer, tierText, panelLeft + 78, rowY + 3, 0xFF65E58A, false);

                // Mastery progression
                int mastery = masteryMap.getOrDefault(school, 0);
                Text masteryText = Text.translatable("gui.arcanaworld.progression.mastery_fmt", mastery, 1000);
                context.drawText(this.textRenderer, masteryText, panelLeft + 118, rowY + 3, 0xFF8E9EB5, false);

                // Active Badge Text vs Select Button (Exclusively one or the other)
                if (isActive) {
                    context.drawBorder(panelLeft + 188, rowY, 48, 13, 0xFF42CFFF);
                    Text actText = Text.translatable("gui.arcanaworld.progression.active");
                    int actW = this.textRenderer.getWidth(actText);
                    context.drawText(this.textRenderer, actText, panelLeft + 188 + (48 - actW) / 2, rowY + 3, 0xFF42CFFF, false);
                } else if (i < schoolSwitchButtons.size()) {
                    ButtonWidget btn = schoolSwitchButtons.get(i);
                    btn.visible = true;
                    btn.setX(panelLeft + 188);
                    btn.setY(rowY);
                }
            }
        }

        // 7. Section 2: Dual-Gate Loadout Preview
        Text dualGateHeader = Text.translatable("gui.arcanaworld.progression.dualgate_title");
        context.drawText(this.textRenderer, dualGateHeader, panelLeft + 18, panelTop + 142, 0xFFFFC95C, false);

        int slotStartY = panelTop + 154;
        int slotSpacing = 44;
        int slotStartX = panelLeft + 20;

        String[] slotLabels = {"S1", "S2", "S3", "ULT", "WEP"};
        boolean[] unlocked = {
                coreRealm >= 1,
                coreRealm >= 2,
                coreRealm >= 3,
                coreRealm >= 3,
                coreRealm >= 4
        };
        Identifier[] slotFrames = {
                SLOT_NORMAL,
                SLOT_NORMAL,
                SLOT_NORMAL,
                SLOT_ULTIMATE,
                SLOT_WEAPON
        };

        for (int s = 0; s < 5; s++) {
            int sx = slotStartX + (s * slotSpacing);
            Identifier frame = unlocked[s] ? slotFrames[s] : SLOT_LOCKED;
            context.drawTexture(frame, sx, slotStartY, 0, 0, 24, 24, 24, 24);

            // If unlocked and equipped with a skill, render the canonical skill icon inside the slot
            com.arcanaworld.skill.ArcanaSkill equipped = state.loadout().get(s);
            if (unlocked[s] && equipped != null) {
                Identifier skillIcon = com.arcanaworld.client.vfx.core.SkillIconResolver.resolve(equipped);
                context.drawTexture(skillIcon, sx + 4, slotStartY + 4, 0, 0, 16, 16, 16, 16);
            }

            String label = slotLabels[s];
            int lw = this.textRenderer.getWidth(label);
            int color = unlocked[s] ? (s == 3 ? 0xFFFFD36A : (s == 4 ? 0xFFE0A060 : 0xFFB8C7DC)) : 0xFF656565;
            context.drawText(this.textRenderer, label, sx + (24 - lw) / 2, slotStartY + 26, color, false);

            if (mouseX >= sx && mouseX < sx + 24 && mouseY >= slotStartY && mouseY < slotStartY + 24) {
                renderSlotTooltip(context, s, unlocked[s], mouseX, mouseY);
            }
        }

        // 8. Section 3: Status Message
        String statusMsg = state.getProgressionStatusMessage();
        Text statusText;
        if (statusMsg.isEmpty()) {
            statusText = Text.translatable("gui.arcanaworld.progression.switch_cooldown_hint");
        } else if (statusMsg.contains("Registration successful")) {
            statusText = Text.translatable("gui.arcanaworld.progression.status.registered_success");
        } else if (statusMsg.contains("Active school switched")) {
            statusText = Text.translatable("gui.arcanaworld.progression.status.switched_success");
        } else if (statusMsg.contains("Spiritual Core diagnosis complete")) {
            statusText = Text.translatable("gui.arcanaworld.progression.status.diagnosed_success");
        } else if (statusMsg.contains("cooldown")) {
            statusText = Text.translatable("gui.arcanaworld.progression.status.cooldown_active");
        } else {
            statusText = Text.literal(statusMsg);
        }
        int statusColor = statusMsg.contains("cooldown") || statusMsg.contains("not awakened") ? 0xFFFF8555 : 0xFF7D90AA;
        List<net.minecraft.text.OrderedText> wrappedStatus = this.textRenderer.wrapLines(statusText, PANEL_WIDTH - 28);
        if (!wrappedStatus.isEmpty()) {
            net.minecraft.text.OrderedText line = wrappedStatus.get(0);
            int statusW = this.textRenderer.getWidth(line);
            context.drawText(this.textRenderer, line, panelLeft + (PANEL_WIDTH - statusW) / 2, panelTop + 208, statusColor, false);
        }

        // 9. Draw child widgets (buttons) on top
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderSlotTooltip(DrawContext context, int slot, boolean isUnlocked, int mouseX, int mouseY) {
        List<Text> tooltip = new ArrayList<>();
        com.arcanaworld.skill.ArcanaSkill equipped = ArcanaClientState.get().loadout().get(slot);
        String[] slotKeyNames = {"[Z]", "[X]", "[C]", "[V]", "[B]"};

        switch (slot) {
            case 0 -> tooltip.add(Text.translatable("gui.arcanaworld.progression.slot0.title"));
            case 1 -> tooltip.add(Text.translatable("gui.arcanaworld.progression.slot1.title"));
            case 2 -> tooltip.add(Text.translatable("gui.arcanaworld.progression.slot2.title"));
            case 3 -> tooltip.add(Text.translatable("gui.arcanaworld.progression.slot3.title"));
            case 4 -> tooltip.add(Text.translatable("gui.arcanaworld.progression.slot4.title"));
        }

        if (equipped != null && isUnlocked) {
            tooltip.add(Text.literal("§a✔ " + equipped.name().getString() + " §e" + slotKeyNames[slot]));
            tooltip.add(Text.literal("§bMana: " + equipped.manaCost() + "  §7|  §eCD: " + String.format(Locale.ROOT, "%.1fs", equipped.cooldownTicks() / 20.0f)));
        } else if (isUnlocked) {
            tooltip.add(Text.literal("§7[Empty]"));
        }

        switch (slot) {
            case 0 -> {
                tooltip.add(Text.translatable("gui.arcanaworld.progression.slot0.core"));
                tooltip.add(Text.translatable("gui.arcanaworld.progression.slot0.elem"));
            }
            case 1 -> {
                tooltip.add(Text.translatable(isUnlocked ? "gui.arcanaworld.progression.slot1.unlocked" : "gui.arcanaworld.progression.slot1.locked"));
                tooltip.add(Text.translatable("gui.arcanaworld.progression.slot1.elem"));
            }
            case 2 -> {
                tooltip.add(Text.translatable(isUnlocked ? "gui.arcanaworld.progression.slot2.unlocked" : "gui.arcanaworld.progression.slot2.locked"));
                tooltip.add(Text.translatable("gui.arcanaworld.progression.slot2.elem"));
            }
            case 3 -> {
                tooltip.add(Text.translatable(isUnlocked ? "gui.arcanaworld.progression.slot3.unlocked" : "gui.arcanaworld.progression.slot3.locked"));
                tooltip.add(Text.translatable("gui.arcanaworld.progression.slot3.elem"));
            }
            case 4 -> {
                tooltip.add(Text.translatable(isUnlocked ? "gui.arcanaworld.progression.slot4.unlocked" : "gui.arcanaworld.progression.slot4.locked"));
                tooltip.add(Text.translatable("gui.arcanaworld.progression.slot4.elem"));
            }
        }
        tooltip.add(Text.translatable(isUnlocked ? "gui.arcanaworld.progression.status.unlocked" : "gui.arcanaworld.progression.status.locked"));
        context.drawTooltip(this.textRenderer, tooltip, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
