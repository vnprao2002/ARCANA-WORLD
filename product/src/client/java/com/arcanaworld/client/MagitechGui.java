package com.arcanaworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Layered Magitech UI drawing helpers (9-slice panels, beveled sockets, textured bars). */
public final class MagitechGui {
    public static final Identifier WIDGETS = Identifier.of("arcanaworld", "textures/gui/magitech_widgets.png");
    public static final Identifier LOGO = Identifier.of("arcanaworld", "textures/gui/arcana_logo.png");

    private MagitechGui() {}

    public static void drawPanel(DrawContext draw, int x, int y, int w, int h) {
        drawNineSlice(draw, x, y, w, h, 0, 0, 48, 48, 10);
    }

    public static void drawInsetPanel(DrawContext draw, int x, int y, int w, int h) {
        drawNineSlice(draw, x, y, w, h, 48, 0, 48, 48, 8);
    }

    public static void drawNormalSocket(DrawContext draw, int x, int y, boolean active) {
        draw.drawTexture(WIDGETS, x, y, active ? 120 : 96, 0, 24, 24, 256, 256);
    }

    public static void drawPassiveSocket(DrawContext draw, int x, int y) {
        draw.drawTexture(WIDGETS, x, y, 144, 0, 28, 28, 256, 256);
    }

    public static void drawUltimateSocket(DrawContext draw, int x, int y) {
        draw.drawTexture(WIDGETS, x, y, 172, 0, 32, 32, 256, 256);
    }

    public static void drawSchoolPedestal(DrawContext draw, int x, int y) {
        draw.drawTexture(WIDGETS, x, y, 204, 0, 28, 28, 256, 256);
    }

    public static void drawTabButton(DrawContext draw, int x, int y, int w, int h, int state) {
        // state: 0=normal, 1=hover, 2=selected
        int v = 116 + Math.clamp(state, 0, 2) * 20;
        drawNineSlice(draw, x, y, w, h, 0, v, 80, 20, 4);
    }

    public static void drawManaBar(DrawContext draw, int x, int y, int w, double ratio, boolean flash) {
        drawNineSlice(draw, x, y, w, 12, 0, 48, 128, 12, 3);
        int fillW = (int) Math.round((w - 4) * Math.clamp(ratio, 0.0, 1.0));
        if (fillW > 0) {
            int v = flash ? 74 : 62;
            draw.drawTexture(WIDGETS, x + 2, y + 2, fillW, 8, 2, v, Math.min(fillW, 124), 8, 256, 256);
        }
    }

    public static void drawCastBar(DrawContext draw, int x, int y, int w, double ratio, boolean ultimate, int tintRgb) {
        drawNineSlice(draw, x, y, w, 14, 0, 84, 160, 14, 4);
        int fillW = (int) Math.round((w - 6) * Math.clamp(ratio, 0.0, 1.0));
        if (fillW > 0) {
            if (ultimate) {
                draw.drawTexture(WIDGETS, x + 3, y + 3, fillW, 8, 3, 101, Math.min(fillW, 154), 8, 256, 256);
            } else {
                float r = ((tintRgb >> 16) & 0xff) / 255f;
                float g = ((tintRgb >> 8) & 0xff) / 255f;
                float b = (tintRgb & 0xff) / 255f;
                RenderSystem.setShaderColor(r, g, b, 1f);
                draw.drawTexture(WIDGETS, x + 3, y + 3, fillW, 8, 2, 62, Math.min(fillW, 124), 8, 256, 256);
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            }
        }
    }

    private static void drawNineSlice(DrawContext draw, int x, int y, int w, int h, int u, int v, int sw, int sh, int border) {
        int b = Math.min(border, Math.min(w / 2, h / 2));
        int mw = Math.max(0, w - b * 2);
        int mh = Math.max(0, h - b * 2);
        int smw = sw - b * 2;
        int smh = sh - b * 2;
        // Corners
        draw.drawTexture(WIDGETS, x, y, b, b, u, v, b, b, 256, 256);
        draw.drawTexture(WIDGETS, x + w - b, y, b, b, u + sw - b, v, b, b, 256, 256);
        draw.drawTexture(WIDGETS, x, y + h - b, b, b, u, v + sh - b, b, b, 256, 256);
        draw.drawTexture(WIDGETS, x + w - b, y + h - b, b, b, u + sw - b, v + sh - b, b, b, 256, 256);
        // Edges
        if (mw > 0) {
            draw.drawTexture(WIDGETS, x + b, y, mw, b, u + b, v, smw, b, 256, 256);
            draw.drawTexture(WIDGETS, x + b, y + h - b, mw, b, u + b, v + sh - b, smw, b, 256, 256);
        }
        if (mh > 0) {
            draw.drawTexture(WIDGETS, x, y + b, b, mh, u, v + b, b, smh, 256, 256);
            draw.drawTexture(WIDGETS, x + w - b, y + b, b, mh, u + sw - b, v + b, b, smh, 256, 256);
        }
        // Center
        if (mw > 0 && mh > 0) {
            draw.drawTexture(WIDGETS, x + b, y + b, mw, mh, u + b, v + b, smw, smh, 256, 256);
        }
    }
}
