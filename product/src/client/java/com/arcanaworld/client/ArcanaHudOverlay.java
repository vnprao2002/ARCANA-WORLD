package com.arcanaworld.client;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

/** Layered Magitech HUD: school emblem, Mana/Mastery, 5-slot tactical bar (3 Active + 1 Passive + 1 Ultimate), & cast/preview bars. */
public final class ArcanaHudOverlay {
    private ArcanaHudOverlay() {}
    static boolean fits(int w,int h){return w>=422&&h>=232;}

    public static void render(DrawContext draw, ClientArcanaState state, long ticks, long flashUntil,
                              KeyBinding[] castKeys, KeyBinding stanceKey) {
        var client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null || client.options.hudHidden
                || !state.registered() || client.getDebugHud().shouldShowDebugHud()) return;

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        var theme = SchoolTheme.of(state.activeSchool());
        var schoolView = state.activeSchoolView();

        // 1. Left-side Magitech Status Panel (preserves Vanilla hotbar/hearts/crosshair)
        int panelX = 8;
        int panelW = 176;
        int panelH = 108;
        int panelY = Math.max(8, screenH - 178);
        MagitechGui.drawPanel(draw, panelX, panelY, panelW, panelH);

        // School Emblem Pedestal
        MagitechGui.drawSchoolPedestal(draw, panelX + 7, panelY + 7);
        if (!state.activeSchool().isEmpty()) {
            draw.drawTexture(theme.emblemTexture(), panelX + 9, panelY + 9, 0, 0, 24, 24, 24, 24);
        }

        String schoolLabel = state.activeSchool().isEmpty()
            ? Text.translatable("screen.arcanaworld.no_school").getString()
            : Text.translatable("school." + state.activeSchool().replace(':', '.')).getString();
        draw.drawText(client.textRenderer, client.textRenderer.trimToWidth(schoolLabel + (state.fixture() ? " [TEST]" : ""),panelW-88),
            panelX + 39, panelY + 8, theme.highlightArgb(255), true);

        String realmLine = "C" + state.coreRealm() + " · E" + state.elementalRealm() + " · M" + state.masteryLevel();
        draw.drawText(client.textRenderer, realmLine, panelX + 39, panelY + 19, 0xffa6b8c4, false);

        // Combat / OOC Pill
        boolean combat = state.inCombat();
        int pillColor = combat ? 0xbb8a2626 : 0xbb1d5961;
        String pillText = combat ? "COMBAT" : "OOC";
        int pillW = client.textRenderer.getWidth(pillText) + 8;
        draw.fill(panelX + panelW - pillW - 7, panelY + 7, panelX + panelW - 7, panelY + 17, pillColor);
        draw.drawText(client.textRenderer, pillText, panelX + panelW - pillW - 3, panelY + 8, combat ? 0xffffb8b0 : 0xffaef2f5, false);

        // Mana Bar + numeric label
        boolean flash = ticks < flashUntil;
        double manaRatio = state.mana() / Math.max(1.0, state.maxMana());
        MagitechGui.drawManaBar(draw, panelX + 8, panelY + 38, panelW - 16, manaRatio, flash);
        String manaText = String.format(Locale.ROOT, "%.0f / %d", state.mana(), state.maxMana());
        draw.drawText(client.textRenderer, manaText, panelX + (panelW - client.textRenderer.getWidth(manaText)) / 2, panelY + 40, 0xfff2fbff, true);

        // Mastery progress sliver
        double masteryRatio = state.masteryLevel() >= 1000 ? 1.0
            : Math.clamp(state.masteryExp() / (double) Math.max(1L, state.masteryThreshold()), 0.0, 1.0);
        draw.fill(panelX + 9, panelY + 52, panelX + panelW - 9, panelY + 55, 0xff0d131c);
        draw.fill(panelX + 9, panelY + 52, panelX + 9 + (int) ((panelW - 18) * masteryRatio), panelY + 55, theme.argb(230));

        // 2. Five-Slot Tactical Skill Bar inside/below status area: [S1] [S2] [S3] [PASSIVE] [ULT]
        int barY = panelY + 65;
        int sx = panelX + 9;
        if (schoolView != null) {
            for (int i = 0; i < 3 && i < schoolView.skills().size(); i++) {
                var skill = schoolView.skills().get(i);
                drawActiveSlot(draw, client, sx + i * 28, barY, skill, state.mana(),
                    SpellTargetingPreview.activeSlot() == i, keyShort(castKeys[i]), false);
            }
            // Slot 4: PASSIVE Medallion Slot (always visible: shows Stance toggle/CD or Conditional ICD or Charge)
            drawPassiveSlot(draw, client, sx + 86, barY - 2, schoolView, ticks, keyShort(stanceKey));

            // Slot 5: ULTIMATE Gilded Crowned Slot (distinct size, crown frame, golden ready aura)
            if (schoolView.skills().size() >= 4) {
                var ult = schoolView.skills().get(3);
                drawActiveSlot(draw, client, sx + 120, barY - 1, ult, state.mana(),
                    SpellTargetingPreview.activeSlot() == 3, keyShort(castKeys[3]), true);
            }
        }

        if (state.startupRemaining() > 0 && state.castingTotal() > 0) {
            boolean isUlt = state.castingSkill().equals(schoolView != null && schoolView.skills().size() >= 4 ? schoolView.skills().get(3).id() : "");
            double progress = 1.0 - Math.clamp(state.startupRemaining() / (double) state.castingTotal(), 0.0, 1.0);
            int bw = isUlt ? 200 : 148;
            int bx = (screenW - bw) / 2;
            int by = screenH/2+31;
            int center=(screenW+202)/2;bw=Math.min(screenW-210,bw);bx=center-bw/2;
            MagitechGui.drawCastBar(draw, bx, by, bw, progress, isUlt, theme.primaryRgb());
            String label = (isUlt ? "★ " : "") + Text.translatable("skill." + state.castingSkill().replace(':', '.')).getString()
                + String.format(Locale.ROOT, " %.2fs", state.startupRemaining() / 20.0);
            label=client.textRenderer.trimToWidth(label,screenW-210);
            draw.drawText(client.textRenderer, label, center-client.textRenderer.getWidth(label)/2, by - 11, isUlt ? 0xffffe28c : 0xffe0edf2, true);
        }
    }

    private static void drawActiveSlot(DrawContext draw, MinecraftClient client, int x, int y,
                                       ClientArcanaState.SkillView skill, double currentMana,
                                       boolean aiming, String keyLabel, boolean ultimate) {
        int size = ultimate ? 32 : 24;
        int iconSize = ultimate ? 22 : 18;
        int iconOff = (size - iconSize) / 2;

        if (ultimate) {
            MagitechGui.drawUltimateSocket(draw, x, y);
            if (skill.ready(currentMana)) {
                // Subtle golden-amber readiness halo around Ultimate socket
                draw.fill(x - 1, y + 1, x, y + size - 1, 0x99ffd86b);
                draw.fill(x + size, y + 1, x + size + 1, y + size - 1, 0x99ffd86b);
            }
        } else {
            MagitechGui.drawNormalSocket(draw, x, y, aiming);
        }

        draw.drawTexture(skill.iconTexture(), x + iconOff, y + iconOff, 0, 0, iconSize, iconSize, iconSize, iconSize);

        if (!skill.unlocked()) {
            draw.fill(x + 2, y + 2, x + size - 2, y + size - 2, 0xb8080a0e);
            draw.drawText(client.textRenderer, "x", x + size / 2 - 2, y + size / 2 - 4, 0xff8a929a, false);
        } else if (skill.cooldown() > 0) {
            double cdRatio = Math.clamp(skill.cooldown() / (double) Math.max(1, skill.cooldownTicks()), 0.0, 1.0);
            int curtainH = Math.max(2, (int) Math.round((size - 4) * cdRatio));
            draw.fill(x + 2, y + size - 2 - curtainH, x + size - 2, y + size - 2, 0xb80a0e16);
            String cdText = skill.cooldown() >= 200
                ? String.format(Locale.ROOT, "%.0fs", skill.cooldown() / 20.0)
                : String.format(Locale.ROOT, "%.1f", skill.cooldown() / 20.0);
            draw.drawText(client.textRenderer, cdText, x + (size - client.textRenderer.getWidth(cdText)) / 2, y + size / 2 - 4, 0xfff5d790, true);
        } else if (currentMana < skill.manaCost()) {
            draw.fill(x + 2, y + 2, x + size - 2, y + size - 2, 0x55a82020);
        }

        if (aiming) {
            draw.fill(x, y, x + size, y + 1, 0xff70f7ff);
            draw.fill(x, y + size - 1, x + size, y + size, 0xff70f7ff);
        }

        // Keybind tag (top-left) & Mana cost tag (bottom-right)
        if (!keyLabel.isEmpty()) {
            draw.drawText(client.textRenderer, keyLabel, x + 1, y - 6, ultimate ? 0xffffdf7a : 0xffb8c9d4, true);
        }
        String cost = Integer.toString(skill.manaCost());
        int costCol = currentMana >= skill.manaCost() ? 0xff75e8eb : 0xffff6f69;
        draw.drawText(client.textRenderer, cost, x + size - client.textRenderer.getWidth(cost), y + size - 7, costCol, true);
    }

    private static void drawPassiveSlot(DrawContext draw, MinecraftClient client, int x, int y,
                                        ClientArcanaState.SchoolView school, long ticks, String stanceKeyLabel) {
        MagitechGui.drawPassiveSocket(draw, x, y);
        draw.drawTexture(school.passiveIconTexture(), x + 5, y + 5, 0, 0, 18, 18, 18, 18);

        String type = school.passiveType();
        var theme = SchoolTheme.of(school.id());
        long cd = type.equals("STANCE") && !school.id().endsWith(":sound") ? school.stanceCooldown() : school.passiveCooldown();

        if (cd > 0) {
            draw.fill(x + 4, y + 4, x + 24, y + 24, 0xaa0a0e16);
            String cdText = formatCooldown(cd);
            draw.drawText(client.textRenderer, cdText, x + (28 - client.textRenderer.getWidth(cdText)) / 2, y + 10, 0xffffd87c, true);
        }

        // Bottom badge: Stance mode, Charge meter, or Ready/Active tag
        String badge;
        int badgeColor;
        if (type.equals("STANCE")) {
            badge = school.id().endsWith(":sound")?"*":school.stanceAlternate() ? theme.stanceAlternateKey() : theme.stanceDefaultKey();
            badgeColor = school.stanceAlternate() ? 0xffffca6e : 0xff7cecf0;
            if (!stanceKeyLabel.isEmpty()) {
                draw.drawText(client.textRenderer, stanceKeyLabel, x + 2, y - 6, 0xff7cecf0, true);
            }
        } else if (type.equals("ACCUMULATION")) {
            int maxCharge = school.id().equals("arcanaworld:lightning") ? 4 : school.id().endsWith(":chrono")?2:3;
            badge = school.passiveCharge() + "/" + maxCharge;
            badgeColor = school.passiveCharge() >= maxCharge ? 0xffffe57f : 0xff9bd4de;
        } else if (type.equals("CONDITIONAL")) {
            badge = cd > 0 ? "ICD" : "RDY";
            badgeColor = cd > 0 ? 0xffa89a78 : 0xff7ee89c;
        } else {
            badge = "ON";
            badgeColor = 0xff9ee8d6;
        }
        draw.drawText(client.textRenderer, badge, x + (28 - client.textRenderer.getWidth(badge)) / 2, y + 27, badgeColor, true);
    }

    static String formatCooldown(long ticks) {
        double sec = ticks / 20.0;
        if (sec >= 60.0) {
            int mins = (int) (sec / 60);
            int rem = (int) (sec % 60);
            return String.format(Locale.ROOT, "%d:%02d", mins, rem);
        }
        return sec >= 10.0 ? String.format(Locale.ROOT, "%.0fs", sec) : String.format(Locale.ROOT, "%.1fs", sec);
    }

    private static String keyShort(KeyBinding key) {
        if (key == null || key.isUnbound()) return "";
        String s = key.getBoundKeyLocalizedText().getString();
        return s.length() > 3 ? s.substring(0, 3) : s;
    }
}
