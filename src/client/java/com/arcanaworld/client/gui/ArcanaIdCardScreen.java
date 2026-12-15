package com.arcanaworld.client.gui;

import com.arcanaworld.item.ArcanaIdCardItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Redesigned Crisp Magitech Arcana Identification Card GUI Screen.
 *
 * - Renders a clean, pixel-perfect procedural obsidian-navy Magitech frame with gold corner rivets
 *   and cyan accent trim (zero stretching, zero legacy texture artifacts).
 * - Automatically wraps long localized strings (Vietnamese / English) inside the panel bounds so
 *   text NEVER overflows the card borders at any GUI scale.
 */
public class ArcanaIdCardScreen extends Screen {

    private static final int PANEL_WIDTH = 276;
    private static final int PANEL_HEIGHT = 186;

    private final ItemStack cardStack;
    private int panelLeft;
    private int panelTop;

    public ArcanaIdCardScreen(ItemStack cardStack) {
        super(Text.translatable("gui.arcanaworld.id_card.title"));
        this.cardStack = cardStack;
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = Math.max(4, (this.width - PANEL_WIDTH) / 2);
        this.panelTop = Math.max(4, (this.height - PANEL_HEIGHT) / 2);

        ButtonWidget closeBtn = ButtonWidget.builder(Text.translatable("gui.arcanaworld.common.close"), btn -> close())
                .dimensions(panelLeft + (PANEL_WIDTH - 68) / 2, panelTop + PANEL_HEIGHT - 24, 68, 16)
                .build();
        addDrawableChild(closeBtn);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Intentionally NO-OP to prevent double blur
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);

        // 1. Crisp Magitech Metallic Card Frame
        drawMagitechCardFrame(context, panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT);

        // 2. Read NBT Metadata
        NbtComponent customData = cardStack != null
                ? cardStack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                : NbtComponent.DEFAULT;
        NbtCompound tag = customData.copyNbt();

        String holder = tag.contains(ArcanaIdCardItem.NBT_HOLDER, NbtElement.STRING_TYPE)
                ? tag.getString(ArcanaIdCardItem.NBT_HOLDER)
                : (MinecraftClient.getInstance().player != null ? MinecraftClient.getInstance().player.getName().getString() : "Hunter");
        String org = tag.contains(ArcanaIdCardItem.NBT_ORG, NbtElement.STRING_TYPE)
                ? tag.getString(ArcanaIdCardItem.NBT_ORG) : "Hunter Association";
        String serial = tag.contains(ArcanaIdCardItem.NBT_SERIAL, NbtElement.STRING_TYPE)
                ? tag.getString(ArcanaIdCardItem.NBT_SERIAL) : "AW-0000-ARC";
        String date = tag.contains(ArcanaIdCardItem.NBT_DATE, NbtElement.STRING_TYPE)
                ? tag.getString(ArcanaIdCardItem.NBT_DATE) : "2026-11-20";
        String rank = tag.contains(ArcanaIdCardItem.NBT_RANK, NbtElement.STRING_TYPE)
                ? tag.getString(ArcanaIdCardItem.NBT_RANK) : "F-Rank Initiate";

        // 3. Header Band
        Text title = Text.translatable("gui.arcanaworld.id_card.org_header");
        int tw = this.textRenderer.getWidth(title);
        context.drawText(this.textRenderer, title, panelLeft + (PANEL_WIDTH - tw) / 2, panelTop + 8, 0xFFFFD36A, true);

        Text subtitle = Text.translatable("gui.arcanaworld.id_card.doc_type");
        int sw = this.textRenderer.getWidth(subtitle);
        context.drawText(this.textRenderer, subtitle, panelLeft + (PANEL_WIDTH - sw) / 2, panelTop + 20, 0xFF5CE1FF, false);

        // Thin gold-cyan divider
        context.fill(panelLeft + 10, panelTop + 32, panelLeft + PANEL_WIDTH - 10, panelTop + 33, 0xFFD4AF37);
        context.fill(panelLeft + 10, panelTop + 33, panelLeft + PANEL_WIDTH - 10, panelTop + 34, 0x6642CFFF);

        // 4. Left Portrait Frame (clean 44x44 recessed box)
        int photoX = panelLeft + 14;
        int photoY = panelTop + 42;
        int photoSize = 44;
        context.fill(photoX, photoY, photoX + photoSize, photoY + photoSize, 0xFF0A101B);
        context.drawBorder(photoX, photoY, photoSize, photoSize, 0xFF42CFFF);
        context.drawBorder(photoX + 1, photoY + 1, photoSize - 2, photoSize - 2, 0xFF1F3654);

        if (MinecraftClient.getInstance().player != null) {
            PlayerSkinDrawer.draw(context, MinecraftClient.getInstance().player.getSkinTextures(), photoX + 6, photoY + 6, 32);
        }

        // Small Rank Badge under portrait
        context.fill(photoX, photoY + photoSize + 6, photoX + photoSize, photoY + photoSize + 20, 0xFF141E30);
        context.drawBorder(photoX, photoY + photoSize + 6, photoSize, 14, 0xFFD4AF37);
        String shortRank = rank.length() > 6 ? rank.substring(0, 6).trim() : rank;
        int srw = this.textRenderer.getWidth(shortRank);
        context.drawText(this.textRenderer, shortRank, photoX + (photoSize - srw) / 2, photoY + photoSize + 9, 0xFFFFD36A, false);

        // 5. Right Details Area (Strictly clipped inside panel width)
        int detailLeft = panelLeft + 68;
        int maxDetailWidth = PANEL_WIDTH - 80;
        int curY = panelTop + 42;
        int rowSpacing = 12;

        drawClippedLine(context, Text.translatable("gui.arcanaworld.id_card.holder", holder), detailLeft, curY, maxDetailWidth, 0xFFF2F7FF);
        curY += rowSpacing;
        drawClippedLine(context, Text.translatable("gui.arcanaworld.id_card.org", org), detailLeft, curY, maxDetailWidth, 0xFF5CE1FF);
        curY += rowSpacing;
        drawClippedLine(context, Text.translatable("gui.arcanaworld.id_card.serial", serial), detailLeft, curY, maxDetailWidth, 0xFFFFD36A);
        curY += rowSpacing;
        drawClippedLine(context, Text.translatable("gui.arcanaworld.id_card.date", date), detailLeft, curY, maxDetailWidth, 0xFF9EB0C8);
        curY += rowSpacing;
        drawClippedLine(context, Text.translatable("gui.arcanaworld.id_card.rank", rank), detailLeft, curY, maxDetailWidth, 0xFF65E58A);
        curY += rowSpacing;
        drawClippedLine(context, Text.translatable("gui.arcanaworld.id_card.status_valid"), detailLeft, curY, maxDetailWidth, 0xFF42CFFF);

        // 6. Soulbound Security Footer Box (Wrapped cleanly inside margins — ZERO overflow)
        int footerLeft = panelLeft + 10;
        int footerTop = panelTop + 118;
        int footerW = PANEL_WIDTH - 20;
        int footerH = 38;
        context.fill(footerLeft, footerTop, footerLeft + footerW, footerTop + footerH, 0xCC180F24);
        context.drawBorder(footerLeft, footerTop, footerW, footerH, 0xFF9B4DCA);

        Text soulbound = Text.translatable("gui.arcanaworld.id_card.soulbound_notice");
        int sbW = this.textRenderer.getWidth(soulbound);
        context.drawText(this.textRenderer, soulbound, panelLeft + (PANEL_WIDTH - sbW) / 2, footerTop + 5, 0xFFFFAAFF, true);

        Text soulDesc = Text.translatable("gui.arcanaworld.id_card.soulbound_desc");
        List<OrderedText> wrappedDesc = this.textRenderer.wrapLines(soulDesc, footerW - 12);
        int descY = footerTop + 16;
        for (int i = 0; i < Math.min(2, wrappedDesc.size()); i++) {
            OrderedText line = wrappedDesc.get(i);
            int lw = this.textRenderer.getWidth(line);
            context.drawText(this.textRenderer, line, panelLeft + (PANEL_WIDTH - lw) / 2, descY + (i * 9), 0xFFC8B4DF, false);
        }

        // 7. Render Close Button
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawClippedLine(DrawContext context, Text text, int x, int y, int maxWidth, int color) {
        List<OrderedText> lines = this.textRenderer.wrapLines(text, maxWidth);
        if (!lines.isEmpty()) {
            context.drawText(this.textRenderer, lines.get(0), x, y, color, false);
        }
    }

    private static void drawMagitechCardFrame(DrawContext context, int x, int y, int w, int h) {
        // Outer drop shadow
        context.fill(x + 3, y + 3, x + w + 3, y + h + 3, 0x66000000);
        // Main obsidian-navy body
        context.fill(x, y, x + w, y + h, 0xF50E1624);
        // Header darker band
        context.fill(x + 2, y + 2, x + w - 2, y + 32, 0xFF131E31);
        // Outer metallic border + inner bevel
        context.drawBorder(x, y, w, h, 0xFF2B3F5E);
        context.drawBorder(x + 1, y + 1, w - 2, h - 2, 0xFF162338);
        // Gold corner rivets (3x3)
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
