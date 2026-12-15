package com.arcanaworld.client.hud;

import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.client.ArcanaWorldClient;
import com.arcanaworld.client.vfx.core.SkillIconResolver;
import com.arcanaworld.component.DualGateValidator;
import com.arcanaworld.skill.ArcanaSkill;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Locale;

/**
 * Combat HUD Overlay (Phase B1 localized & dynamic keybind compliant):
 * - Mana Bar (Current/Max, localized OOC vs COMBAT badge, 0.4s red border flash on mana depletion)
 * - Active School Passive Status Badge (zero legacy Heat/Flow bars)
 * - 5-Slot Dual-Gate Skill Bar (dynamic bound key labels from registered KeyBindings)
 * - Dynamic Cast Bar with 50% Mana-Refund Marker
 */
public final class ArcanaHudOverlay {

    private ArcanaHudOverlay() {}

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.options.hudHidden) {
            return;
        }
        ArcanaClientState state = ArcanaClientState.get();
        if (!state.isRegistered()) {
            return;
        }

        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();
        TextRenderer tr = client.textRenderer;

        renderManaAndPassive(context, tr, state, screenW, screenH);
        renderDualGateSkillBar(context, tr, state, screenW, screenH);
        renderCastBar(context, tr, state, screenW, screenH);
    }

    private static String slotKeyLabel(int slotIndex) {
        KeyBinding kb = switch (slotIndex) {
            case 0 -> ArcanaWorldClient.KEY_SLOT_1;
            case 1 -> ArcanaWorldClient.KEY_SLOT_2;
            case 2 -> ArcanaWorldClient.KEY_SLOT_3;
            case 3 -> ArcanaWorldClient.KEY_SLOT_4;
            case 4 -> ArcanaWorldClient.KEY_SLOT_5;
            default -> null;
        };
        if (kb == null) {
            return String.valueOf(slotIndex + 1);
        }
        String label = kb.getBoundKeyLocalizedText().getString();
        return label.length() > 3 ? label.substring(0, 3) : label;
    }

    private static void renderManaAndPassive(DrawContext context, TextRenderer tr,
                                             ArcanaClientState state, int screenW, int screenH) {
        int barX = 12;
        int barW = 128;
        int barH = 12;
        int barY = screenH - 28;

        // Passive / Active School Badge above Mana Bar
        String school = state.getActiveSchool();
        Text schoolText = (school == null || school.isBlank())
                ? Text.translatable("hud.arcanaworld.school_none")
                : Text.translatable("arcanaworld.school." + school.toLowerCase(Locale.ROOT));
        Text statusText = state.isInCombat()
                ? Text.translatable("hud.arcanaworld.status_combat", state.combatSecondsRemaining())
                : Text.translatable("hud.arcanaworld.status_ooc");
        int badgeY = barY - 14;
        context.fill(barX, badgeY, barX + barW, badgeY + 11, 0xCC0E1624);
        context.drawBorder(barX, badgeY, barW, 11, 0xFF2B3F5E);
        context.drawText(tr, schoolText, barX + 4, badgeY + 2, 0xFF5CE1FF, false);
        int tagW = tr.getWidth(statusText);
        int tagColor = state.isInCombat() ? 0xFFFFB84D : 0xFF65E58A;
        context.drawText(tr, statusText, barX + barW - tagW - 4, badgeY + 2, tagColor, false);

        // Mana Bar
        boolean lowManaFlash = state.lowManaFlashTicks() > 0 && (state.lowManaFlashTicks() % 2 == 0);
        int borderColor = lowManaFlash ? 0xFFFF3B4E : 0xFF2B3F5E;
        context.fill(barX, barY, barX + barW, barY + barH, 0xDD0A101B);
        int maxMana = Math.max(1, state.maxMana());
        float ratio = Math.min(1.0f, Math.max(0.0f, (float) state.mana() / (float) maxMana));
        int fillW = Math.round((barW - 2) * ratio);
        if (fillW > 0) {
            int fillColor = lowManaFlash ? 0xFFCC2E3E : 0xFF2BA8FF;
            context.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1, fillColor);
            context.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + 3, 0x66FFFFFF);
        }
        context.drawBorder(barX, barY, barW, barH, borderColor);

        String manaText = state.mana() + " / " + maxMana;
        int mw = tr.getWidth(manaText);
        context.drawText(tr, manaText, barX + (barW - mw) / 2, barY + 2, 0xFFF2F7FF, true);
    }

    private static void renderDualGateSkillBar(DrawContext context, TextRenderer tr,
                                               ArcanaClientState state, int screenW, int screenH) {
        int slotSize = 20;
        int gap = 3;
        int totalW = 5 * slotSize + 4 * gap;
        int startX = screenW / 2 + 100;
        if (startX + totalW > screenW - 8) {
            startX = Math.max(148, screenW - totalW - 8);
        }
        int startY = screenH - 26;

        int coreRealm = state.getCoreRealm();
        for (int i = 0; i < 5; i++) {
            int sx = startX + i * (slotSize + gap);
            boolean unlocked = DualGateValidator.isSlotUnlockedByCoreRealm(i, coreRealm);
            ArcanaSkill skill = i < 4 ? state.loadout().get(i) : null;

            context.fill(sx, startY, sx + slotSize, startY + slotSize, 0xDD0E1624);
            int border = !unlocked ? 0xFF4A2530 : (i == 3 ? 0xFFD4AF37 : 0xFF2B3F5E);
            context.drawBorder(sx, startY, slotSize, slotSize, border);

            if (i < 4 && skill != null) {
                Identifier icon = SkillIconResolver.resolve(skill);
                if (icon != null) {
                    context.drawTexture(icon, sx + 2, startY + 2, 0, 0, 16, 16, 16, 16);
                }
                int remTicks = state.cooldownRemaining(skill);
                if (remTicks > 0) {
                    int totalTicks = Math.max(1, skill.cooldownTicks());
                    float cdRatio = Math.min(1.0f, (float) remTicks / (float) totalTicks);
                    int sweepH = Math.max(1, Math.round((slotSize - 2) * cdRatio));
                    context.fill(sx + 1, startY + 1, sx + slotSize - 1, startY + 1 + sweepH, 0xAA05080F);

                    String cdStr = remTicks >= 20
                            ? ((remTicks + 19) / 20) + "s"
                            : String.format(Locale.ROOT, "%.1f", remTicks / 20.0f);
                    int cw = tr.getWidth(cdStr);
                    context.drawText(tr, cdStr, sx + (slotSize - cw) / 2, startY + 6, 0xFFFFD36A, true);
                }
            } else if (i == 4) {
                Text wLabel = unlocked
                        ? Text.translatable("hud.arcanaworld.slot_weapon")
                        : Text.translatable("hud.arcanaworld.slot_locked");
                int ww = tr.getWidth(wLabel);
                context.drawText(tr, wLabel, sx + (slotSize - ww) / 2, startY + 6,
                        unlocked ? 0xFF5CE1FF : 0xFF8A5260, false);
            }

            // Dynamic registered keybind badge in top-left corner
            context.drawText(tr, slotKeyLabel(i), sx + 2, startY + 1, 0xFF9EB0C8, false);
        }
    }

    private static void renderCastBar(DrawContext context, TextRenderer tr,
                                      ArcanaClientState state, int screenW, int screenH) {
        if (!state.isCasting()) {
            return;
        }
        ArcanaSkill skill = state.activeCastSkill();
        float progress = state.castProgress();
        int barW = 156;
        int barH = 12;
        int barX = (screenW - barW) / 2;
        int barY = screenH - 66;

        context.fill(barX, barY, barX + barW, barY + barH, 0xE60A101B);
        int fillW = Math.round((barW - 2) * progress);
        int fillColor = progress < 0.5f ? 0xFF42CFFF : 0xFFFFD36A;
        if (fillW > 0) {
            context.fill(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1, fillColor);
        }

        // 50% Mana-Refund Threshold Marker
        int markerX = barX + barW / 2;
        context.fill(markerX, barY - 1, markerX + 1, barY + barH + 1, 0xFFFFE066);
        context.drawBorder(barX, barY, barW, barH, 0xFFD4AF37);

        String title = skill.name().getString() + " ("
                + String.format(Locale.ROOT, "%.1fs", state.castRemainingSeconds()) + ")";
        int tw = tr.getWidth(title);
        context.drawText(tr, title, barX + (barW - tw) / 2, barY - 10, 0xFFF2F7FF, true);
    }
}
