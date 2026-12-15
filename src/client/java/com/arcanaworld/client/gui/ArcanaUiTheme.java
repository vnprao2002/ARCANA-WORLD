package com.arcanaworld.client.gui;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.MagicSchool;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Shared visual theme and rendering helpers for Arcana World's RPG UI and HUD,
 * matching the reference design system in assets/ref/library.png and HUD sprite sheets.
 */
public final class ArcanaUiTheme {
    // Textures
    public static final Identifier HUD_BARS_TEXTURE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/hud-bars.png");
    public static final Identifier SLOT_ATLAS_TEXTURE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/skill-slot-atlas.png");
    public static final Identifier CULTIVATION_ORB_TEXTURE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/cultivation-orb.png");
    public static final Identifier REALM_BADGES_TEXTURE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/realm-badges.png");
    public static final Identifier MANA_BAR_TEXTURE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/mana-bar.png");
    public static final Identifier SKILL_FRAME_TEXTURE = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/skill-slot-frame.png");

    //Normalized icon resolution (all school & fire skill icons normalized to 64x64)
    public static final int ICON_TEX_SIZE = 64;

    // Color Palette (matching assets/ref/library.png)
    public static final int BG_WINDOW = 0xF20A101D;
    public static final int BG_HEADER = 0xFF0E1729;
    public static final int BG_PANEL = 0xE80D1626;
    public static final int BG_CARD = 0xD8132036;
    public static final int BG_CARD_HOVER = 0xE81A2C47;
    public static final int BG_CARD_SELECTED = 0xF01E3658;
    public static final int BG_STAT_BOX = 0xE00A1220;

    public static final int BORDER_OUTER = 0xFF283B57;
    public static final int BORDER_INNER = 0xFF1A283D;
    public static final int BORDER_HIGHLIGHT = 0xFF3E5A82;
    public static final int BORDER_CYAN = 0xFF42CFFF;
    public static final int BORDER_GOLD = 0xFFD99B38;
    public static final int STUD_GOLD = 0xFFFFD36A;

    public static final int TEXT_GOLD = 0xFFFFC95C;
    public static final int TEXT_WHITE = 0xFFF2F7FF;
    public static final int TEXT_SILVER = 0xFFB8C7DC;
    public static final int TEXT_MUTED = 0xFF7D90AA;
    public static final int TEXT_CYAN = 0xFF5CE1FF;
    public static final int TEXT_EQUIPPED = 0xFF42CFFF;
    public static final int TEXT_AVAILABLE = 0xFF65E58A;
    public static final int TEXT_LOCKED = 0xFF788294;

    // Slot Atlas Indices (in skill-slot-atlas.png, 96x24, 4 frames of 24x24)
    public static final int SLOT_STATE_NORMAL = 0;
    public static final int SLOT_STATE_SELECTED = 1;
    public static final int SLOT_STATE_COOLDOWN = 2;
    public static final int SLOT_STATE_LOCKED = 3;

    // Stat Icon Indices (in hud-bars.png row y=46, 12x12 each)
    public static final int ICON_BOOK = 0;
    public static final int ICON_MANA = 1;
    public static final int ICON_CAST = 2;
    public static final int ICON_COOLDOWN = 3;

    private ArcanaUiTheme() {
    }

    /**
     * Draws an ornate dark-slate RPG outer window frame with bevelled borders and golden corner studs.
     */
    public static void drawWindowFrame(DrawContext context, int x, int y, int width, int height) {
        // Drop shadow
        context.fill(x + 2, y + 2, x + width + 2, y + height + 2, 0x88000000);
        // Main fill
        context.fill(x, y, x + width, y + height, BG_WINDOW);
        // Outer & inner bevel borders
        context.drawBorder(x, y, width, height, BORDER_OUTER);
        context.drawBorder(x + 1, y + 1, width - 2, height - 2, BORDER_INNER);
        // Top specular edge
        context.fill(x + 2, y + 1, x + width - 2, y + 2, BORDER_HIGHLIGHT);

        // Golden corner studs (2x2)
        drawCornerStuds(context, x, y, width, height, STUD_GOLD);
    }

    /**
     * Draws a sectioned RPG sub-panel with a bevelled header bar and optional title.
     */
    public static void drawSectionPanel(DrawContext context, TextRenderer textRenderer,
                                        int x, int y, int width, int height, Text title) {
        context.fill(x, y, x + width, y + height, BG_PANEL);
        context.drawBorder(x, y, width, height, BORDER_OUTER);
        context.drawBorder(x + 1, y + 1, width - 2, height - 2, BORDER_INNER);

        if (title != null) {
            int headerH = 18;
            context.fill(x + 1, y + 1, x + width - 1, y + headerH, BG_HEADER);
            context.fill(x + 1, y + headerH, x + width - 1, y + headerH + 1, BORDER_OUTER);
            // Small gold accent diamond before section title
            context.fill(x + 6, y + 8, x + 9, y + 11, STUD_GOLD);
            context.drawText(textRenderer, title, x + 13, y + 5, TEXT_WHITE, true);
        }
    }

    /**
     * Draws a selectable card row (used for School rows and Skill rows in the library).
     */
    public static void drawSelectableCard(DrawContext context, int x, int y, int width, int height,
                                          boolean selected, boolean hovered) {
        int bg = selected ? BG_CARD_SELECTED : (hovered ? BG_CARD_HOVER : BG_CARD);
        int border = selected ? BORDER_CYAN : (hovered ? BORDER_HIGHLIGHT : BORDER_OUTER);
        context.fill(x, y, x + width, y + height, bg);
        context.drawBorder(x, y, width, height, border);
        if (selected) {
            // Left cyan accent bar + corner highlights
            context.fill(x, y, x + 2, y + height, BORDER_CYAN);
            context.fill(x + 1, y + 1, x + width - 1, y + 2, 0x5542CFFF);
        }
    }

    /**
     * Draws a 24x24 (or scaled) skill slot frame from skill-slot-atlas.png.
     */
    public static void drawSlotAtlasFrame(DrawContext context, int x, int y, int size, int stateIndex) {
        int u = Math.max(0, Math.min(3, stateIndex)) * 24;
        context.drawTexture(SLOT_ATLAS_TEXTURE, x, y, size, size, u, 0.0f, 24, 24, 96, 24);
    }

    /**
     * Draws a 12x12 mini stat icon from hud-bars.png.
     */
    public static void drawStatIcon(DrawContext context, int x, int y, int iconIndex) {
        int u = 4 + Math.max(0, Math.min(3, iconIndex)) * 16;
        context.drawTexture(HUD_BARS_TEXTURE, x, y, 12, 12, u, 46.0f, 12, 12, 160, 64);
    }

    /**
     * Draws a 24x24 realm crest badge from realm-badges.png.
     */
    public static void drawRealmBadge(DrawContext context, int x, int y, int size, int realmIndex) {
        int u = Math.max(0, Math.min(7, realmIndex)) * 24;
        context.drawTexture(REALM_BADGES_TEXTURE, x, y, size, size, u, 0.0f, 24, 24, 192, 24);
    }

    /**
     * Draws a framed school icon at the requested pixel size.
     */
    public static void drawSchoolIcon(DrawContext context, MagicSchool school, int x, int y, int size, boolean selected) {
        int frameColor = selected ? BORDER_CYAN : BORDER_OUTER;
        context.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFF09101C);
        if (school != null && school.iconPath() != null) {
            Identifier icon = Identifier.of(ArcanaWorld.MOD_ID, "textures/gui/schools/" + school.iconPath() + ".png");
            context.drawTexture(icon, x, y, size, size, 0.0f, 0.0f, ICON_TEX_SIZE, ICON_TEX_SIZE, ICON_TEX_SIZE, ICON_TEX_SIZE);
        } else {
            context.fill(x, y, x + size, y + size, school != null ? rarityColor(school.rarity()) : BORDER_HIGHLIGHT);
        }
        context.drawBorder(x - 1, y - 1, size + 2, size + 2, frameColor);
    }

    /**
     * Draws a framed skill icon at the requested pixel size.
     */
    public static void drawSkillIcon(DrawContext context, ArcanaSkill skill, int x, int y, int size, boolean highlighted) {
        int frameColor = highlighted ? BORDER_CYAN : BORDER_OUTER;
        context.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFF09101C);
        if (skill != null) {
            Identifier icon = com.arcanaworld.client.vfx.core.SkillIconResolver.resolve(skill);
            context.drawTexture(icon, x, y, size, size, 0.0f, 0.0f, ICON_TEX_SIZE, ICON_TEX_SIZE, ICON_TEX_SIZE, ICON_TEX_SIZE);
        } else {
            context.fill(x, y, x + size, y + size, 0xFF1B3046);
            int inset = Math.max(2, size / 4);
            context.fill(x + inset, y + inset, x + size - inset, y + size - inset, 0xFFB9F6FF);
        }
        context.drawBorder(x - 1, y - 1, size + 2, size + 2, frameColor);
    }

    private static boolean isMissingWaterIcon(String id) {
        return "purifying_mist".equals(id) || "hydro_snare".equals(id) || "torrential_overload".equals(id);
    }

    /**
     * Draws a clean RPG scrollbar track and thumb on the right edge of a list area.
     */
    public static void drawScrollbar(DrawContext context, int x, int y, int height,
                                     int scroll, int visibleRows, int totalRows) {
        context.fill(x, y, x + 4, y + height, 0xAA080E1A);
        context.drawBorder(x, y, 4, height, BORDER_INNER);
        if (totalRows <= visibleRows || totalRows <= 0) {
            context.fill(x + 1, y + 1, x + 3, y + height - 1, 0xFF283B57);
            return;
        }
        int maxScroll = Math.max(1, totalRows - visibleRows);
        int thumbHeight = Math.max(14, Math.round(height * (visibleRows / (float) totalRows)));
        int trackScrollable = Math.max(1, height - thumbHeight - 2);
        int thumbY = y + 1 + Math.round(trackScrollable * (Math.min(scroll, maxScroll) / (float) maxScroll));
        context.fill(x + 1, thumbY, x + 3, thumbY + thumbHeight, BORDER_CYAN);
    }

    /**
     * Draws a small pill badge (used for School and Rarity tags in the Skill Details panel).
     */
    public static int drawBadgePill(DrawContext context, TextRenderer textRenderer,
                                    int x, int y, String text, int borderColor, int bgColor, int textColor) {
        int textW = textRenderer.getWidth(text);
        int pillW = textW + 10;
        int pillH = 12;
        context.fill(x, y, x + pillW, y + pillH, bgColor);
        context.drawBorder(x, y, pillW, pillH, borderColor);
        context.drawText(textRenderer, text, x + 5, y + 2, textColor, false);
        return pillW;
    }

    public static void drawCornerStuds(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x + 1, y + 1, x + 3, y + 3, color);
        context.fill(x + width - 3, y + 1, x + width - 1, y + 3, color);
        context.fill(x + 1, y + height - 3, x + 3, y + height - 1, color);
        context.fill(x + width - 3, y + height - 3, x + width - 1, y + height - 1, color);
    }

    public static int rarityColor(String rarity) {
        if (rarity == null) {
            return TEXT_SILVER;
        }
        return switch (rarity) {
            case "common" -> 0xFFB9C7D8;
            case "uncommon" -> 0xFF65E58A;
            case "rare" -> 0xFF55C8FF;
            case "very_rare" -> 0xFFD18AFF;
            case "ultra_rare" -> 0xFFFFB85C;
            default -> 0xFFFF8AE2;
        };
    }
}
