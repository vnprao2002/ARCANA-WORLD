package com.arcanaworld.client.gui;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.network.NpcDiagnosisC2SPayload;
import com.arcanaworld.network.NpcRegisterC2SPayload;
import com.arcanaworld.network.OpenOrganizationNpcS2CPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modern Organization Service NPC Screen (Phase 2 Vertical Slice).
 *
 * Implements a blocky Minecraft container-style GUI with 3 states:
 * - State A: Undiagnosed -> Attunement crystal diagnosis
 * - State B: Diagnosed but Unregistered -> Reveals affinities, registration
 * - State C: Registered Member -> 3-tab service interface (Dossier, Commissions, Vault)
 *
 * Full Vietnamese and English localization support.
 * Prevents double-blur by overriding renderBackground as NO-OP.
 */
public class ArcanaOrganizationNpcScreen extends Screen {

    private static final Identifier NPC_PANEL = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/npc/organization_npc_panel.png");

    private static final int PANEL_WIDTH = 256;
    private static final int PANEL_HEIGHT = 220;

    private final OpenOrganizationNpcS2CPayload payload;
    private int panelLeft;
    private int panelTop;
    private int currentTab = 0; // 0 = Dossier, 1 = Commissions, 2 = Vault

    public ArcanaOrganizationNpcScreen(OpenOrganizationNpcS2CPayload payload) {
        super(Text.translatable("gui.arcanaworld.npc.title"));
        this.payload = payload;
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

        if (!payload.diagnosed()) {
            // State A: Diagnose Button
            ButtonWidget diagnoseBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.npc.btn_diagnose"), btn -> {
                btn.active = false;
                ClientPlayNetworking.send(new NpcDiagnosisC2SPayload(payload.entityId()));
            }).dimensions(panelLeft + (PANEL_WIDTH - 120) / 2, panelTop + 158, 120, 20).build();
            addDrawableChild(diagnoseBtn);

            // Close button
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                    .dimensions(panelLeft + (PANEL_WIDTH - 60) / 2, panelTop + 188, 60, 16).build());
        } else if (!payload.registered()) {
            // State B: Register Button
            ButtonWidget regBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.npc.btn_register"), btn -> {
                btn.active = false;
                ClientPlayNetworking.send(new NpcRegisterC2SPayload(payload.entityId()));
            }).dimensions(panelLeft + (PANEL_WIDTH - 130) / 2, panelTop + 158, 130, 20).build();
            addDrawableChild(regBtn);

            // Close button
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                    .dimensions(panelLeft + (PANEL_WIDTH - 60) / 2, panelTop + 188, 60, 16).build());
        } else {
            // State C: 3 Service Tabs
            int tabY = panelTop + 36;
            ButtonWidget tab0 = ButtonWidget.builder(Text.translatable("gui.arcanaworld.npc.tab_dossier"), btn -> {
                currentTab = 0;
                refreshWidgets();
            }).dimensions(panelLeft + 20, tabY, 68, 16).build();
            tab0.active = (currentTab != 0);
            addDrawableChild(tab0);

            ButtonWidget tab1 = ButtonWidget.builder(Text.translatable("gui.arcanaworld.npc.tab_commissions"), btn -> {
                currentTab = 1;
                refreshWidgets();
            }).dimensions(panelLeft + 92, tabY, 74, 16).build();
            tab1.active = (currentTab != 1);
            addDrawableChild(tab1);

            ButtonWidget tab2 = ButtonWidget.builder(Text.translatable("gui.arcanaworld.npc.tab_vault"), btn -> {
                currentTab = 2;
                refreshWidgets();
            }).dimensions(panelLeft + 170, tabY, 66, 16).build();
            tab2.active = (currentTab != 2);
            addDrawableChild(tab2);

            // Close button
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                    .dimensions(panelLeft + (PANEL_WIDTH - 60) / 2, panelTop + 192, 60, 16).build());
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Intentionally NO-OP to prevent Minecraft 1.21 double blur pass
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Single blur pass
        super.renderBackground(context, mouseX, mouseY, delta);

        // 2. Draw NPC Container Panel Texture
        context.drawTexture(NPC_PANEL, panelLeft, panelTop, 0, 0, PANEL_WIDTH, PANEL_HEIGHT, 256, 220);

        // 3. Header Title & Subtitle
        Text title = Text.translatable("gui.arcanaworld.npc.title");
        int titleW = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, panelLeft + (PANEL_WIDTH - titleW) / 2, panelTop + 12, 0xFFFFD36A, true);

        Text subtitle = Text.translatable("gui.arcanaworld.npc.subtitle_tier", payload.tier());
        int subW = this.textRenderer.getWidth(subtitle);
        context.drawText(this.textRenderer, subtitle, panelLeft + (PANEL_WIDTH - subW) / 2, panelTop + 24, 0xFF5CE1FF, false);

        if (!payload.diagnosed()) {
            renderStateA(context);
        } else if (!payload.registered()) {
            renderStateB(context);
        } else {
            renderStateC(context);
        }

        // 4. Render buttons on top
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderStateA(DrawContext context) {
        int curY = panelTop + 48;
        Text header = Text.translatable("gui.arcanaworld.npc.state_a_header");
        context.drawText(this.textRenderer, header, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(header)) / 2, curY, 0xFFFFC95C, true);

        curY += 18;
        Text desc1 = Text.translatable("gui.arcanaworld.npc.state_a_desc1");
        context.drawText(this.textRenderer, desc1, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(desc1)) / 2, curY, 0xFFF2F7FF, false);

        curY += 14;
        Text desc2 = Text.translatable("gui.arcanaworld.npc.state_a_desc2");
        context.drawText(this.textRenderer, desc2, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(desc2)) / 2, curY, 0xFF8E9EB5, false);

        curY += 20;
        Text note = Text.translatable("gui.arcanaworld.npc.state_a_note");
        context.drawText(this.textRenderer, note, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(note)) / 2, curY, 0xFF5CE1FF, false);

        curY += 18;
        Text hint = Text.translatable("gui.arcanaworld.npc.state_a_hint");
        context.drawText(this.textRenderer, hint, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(hint)) / 2, curY, 0xFFB8C7DC, false);
    }

    private void renderStateB(DrawContext context) {
        int curY = panelTop + 46;
        Text header = Text.translatable("gui.arcanaworld.npc.state_b_header");
        context.drawText(this.textRenderer, header, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(header)) / 2, curY, 0xFFFFC95C, true);

        curY += 14;
        Text sub = Text.translatable("gui.arcanaworld.npc.state_b_schools_title");
        context.drawText(this.textRenderer, sub, panelLeft + 26, curY, 0xFF5CE1FF, false);

        // List schools with icons
        List<String> schools = payload.awakenedSchools();
        int listStartY = curY + 14;
        for (int i = 0; i < schools.size() && i < 5; i++) {
            String s = schools.get(i);
            int col = i % 2;
            int row = i / 2;
            int itemX = panelLeft + 28 + (col * 105);
            int itemY = listStartY + (row * 18);

            Identifier icon = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/schools/" + s.toLowerCase(Locale.ROOT) + ".png");
            context.drawTexture(icon, itemX, itemY, 0, 0, 16, 16, 16, 16);

            Text sName = Text.translatable("school.arcanaworld." + s.toLowerCase(Locale.ROOT));
            context.drawText(this.textRenderer, sName, itemX + 20, itemY + 4, 0xFFF2F7FF, false);
        }

        Text prompt = Text.translatable("gui.arcanaworld.npc.state_b_register_prompt");
        context.drawText(this.textRenderer, prompt, panelLeft + (PANEL_WIDTH - this.textRenderer.getWidth(prompt)) / 2, panelTop + 134, 0xFFFFD36A, false);
    }

    private void renderStateC(DrawContext context) {
        String playerName = MinecraftClient.getInstance().player != null
                ? MinecraftClient.getInstance().player.getName().getString() : "Hunter";

        if (currentTab == 0) {
            // Dossier Tab
            int lineY = panelTop + 62;
            int lineHeight = 13;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_title"), panelLeft + 26, lineY, 0xFFFFC95C, true);
            lineY += 15;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_holder", playerName), panelLeft + 26, lineY, 0xFFF2F7FF, false);
            lineY += lineHeight;

            String orgName = payload.registeredOrg().isEmpty() ? "Hunter Association" : payload.registeredOrg();
            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_org", orgName), panelLeft + 26, lineY, 0xFF5CE1FF, false);
            lineY += lineHeight;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_serial", payload.serial()), panelLeft + 26, lineY, 0xFFFFD36A, false);
            lineY += lineHeight;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_date", payload.date()), panelLeft + 26, lineY, 0xFF8E9EB5, false);
            lineY += lineHeight;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_status", payload.tier()), panelLeft + 26, lineY, 0xFF65E58A, false);
            lineY += 16;

            // Awakened schools miniature row
            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.dossier_schools"), panelLeft + 26, lineY, 0xFFB8C7DC, false);
            int iconX = panelLeft + 110;
            for (String s : payload.awakenedSchools()) {
                Identifier icon = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/progression/schools/" + s.toLowerCase(Locale.ROOT) + ".png");
                context.drawTexture(icon, iconX, lineY - 2, 0, 0, 14, 14, 16, 16);
                iconX += 18;
            }
        } else if (currentTab == 1) {
            // Commissions Tab
            int lineY = panelTop + 62;
            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.commissions_title"), panelLeft + 26, lineY, 0xFFFFC95C, true);
            lineY += 14;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.commissions_tier", payload.tier()), panelLeft + 26, lineY, 0xFF5CE1FF, false);
            lineY += 16;

            // Commission list entries
            drawCommissionEntry(context, panelLeft + 24, lineY, "gui.arcanaworld.npc.comm_1_title", "gui.arcanaworld.npc.status_open", 0xFF65E58A);
            lineY += 22;
            drawCommissionEntry(context, panelLeft + 24, lineY, "gui.arcanaworld.npc.comm_2_title", "gui.arcanaworld.npc.status_open", 0xFF65E58A);
            lineY += 22;
            drawCommissionEntry(context, panelLeft + 24, lineY, "gui.arcanaworld.npc.comm_3_title", "gui.arcanaworld.npc.status_locked", 0xFF8E9EB5);
        } else {
            // Vault Tab
            int lineY = panelTop + 62;
            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.vault_title"), panelLeft + 26, lineY, 0xFFFFC95C, true);
            lineY += 14;

            context.drawText(this.textRenderer, Text.translatable("gui.arcanaworld.npc.vault_access"), panelLeft + 26, lineY, 0xFF5CE1FF, false);
            lineY += 16;

            drawVaultEntry(context, panelLeft + 24, lineY, "gui.arcanaworld.npc.vault_item_1", "10 PTS");
            lineY += 22;
            drawVaultEntry(context, panelLeft + 24, lineY, "gui.arcanaworld.npc.vault_item_2", "25 PTS");
            lineY += 22;
            drawVaultEntry(context, panelLeft + 24, lineY, "gui.arcanaworld.npc.vault_item_3", "50 PTS");
        }
    }

    private void drawCommissionEntry(DrawContext context, int x, int y, String titleKey, String statusKey, int statusColor) {
        context.fill(x, y, x + 208, y + 18, 0xAA141F30);
        context.drawBorder(x, y, 208, 18, 0xFF2A3D5A);
        context.drawText(this.textRenderer, Text.translatable(titleKey), x + 6, y + 5, 0xFFF2F7FF, false);

        Text st = Text.translatable(statusKey);
        int stW = this.textRenderer.getWidth(st);
        context.drawText(this.textRenderer, st, x + 202 - stW, y + 5, statusColor, false);
    }

    private void drawVaultEntry(DrawContext context, int x, int y, String titleKey, String cost) {
        context.fill(x, y, x + 208, y + 18, 0xAA141F30);
        context.drawBorder(x, y, 208, 18, 0xFF2A3D5A);
        context.drawText(this.textRenderer, Text.translatable(titleKey), x + 6, y + 5, 0xFFF2F7FF, false);

        int costW = this.textRenderer.getWidth(cost);
        context.drawText(this.textRenderer, Text.literal(cost), x + 202 - costW, y + 5, 0xFFFFD36A, false);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
