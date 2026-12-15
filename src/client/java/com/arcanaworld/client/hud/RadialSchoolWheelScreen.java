package com.arcanaworld.client.hud;

import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.client.ArcanaWorldClient;
import com.arcanaworld.magic.MagicSchoolRegistry;
import com.arcanaworld.sound.ArcanaSoundEvents;
import com.arcanaworld.util.RadialWheelGeometry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Non-pausing icon-first selector for all canonical magic schools.
 * Held via the rebindable radial key (default G) and confirmed on release.
 */
public class RadialSchoolWheelScreen extends Screen {

    private static final double POINTER_ARM_DISTANCE = 7.0;
    private static final int VEIL_COLOR = 0x55060A12;
    private static final int MEDALLION_FILL = 0xDD09111E;
    private static final int RING_GUIDE_COLOR = 0x553A5A78;
    private static final int BORDER_NORMAL = 0xFF2B3F5E;
    private static final int BORDER_AWAKENED = 0xFF52708F;
    private static final int BORDER_LOCKED = 0xFF4A5260;
    private static final int BORDER_ACTIVE = 0xFFD4AF37;
    private static final int BORDER_HOVERED = 0xFF5CE1FF;
    private static final int TEXT_GOLD = 0xFFFFD36A;
    private static final int TEXT_CYAN = 0xFF5CE1FF;
    private static final int TEXT_MUTED = 0xFF9EB0C8;
    private static final int TEXT_LOCKED = 0xFF7D8798;

    private int hoveredIndex = -1;
    private boolean pointerInitialized;
    private boolean pointerArmed;
    private boolean pointerStartedInsideDeadZone;
    private double initialMouseX;
    private double initialMouseY;
    private boolean confirmationHandled;

    public RadialSchoolWheelScreen() {
        super(Text.translatable("gui.arcanaworld.radial_wheel.title"));
    }

    @Override
    public void tick() {
        super.tick();
        if (com.arcanaworld.client.qa.VisualQaRunner.isEnabled()) {
            return;
        }
        if (ArcanaWorldClient.KEY_RADIAL_WHEEL == null || !ArcanaWorldClient.KEY_RADIAL_WHEEL.isPressed()) {
            confirmAndClose();
        }
    }

    private void confirmAndClose() {
        if (confirmationHandled) {
            return;
        }
        confirmationHandled = true;

        ArcanaClientState state = ArcanaClientState.get();
        List<MagicSchoolRegistry.SchoolDefinition> schools = canonicalSchools();
        Set<String> awakened = normalizedSchoolSet(state.getAwakenedSchools());
        if (pointerArmed && hoveredIndex >= 0 && hoveredIndex < schools.size()) {
            String selected = schools.get(hoveredIndex).id();
            if (awakened.contains(selected) && !selected.equalsIgnoreCase(state.getActiveSchool())) {
                state.requestSelectActiveSchool(selected);
                if (this.client != null && this.client.player != null) {
                    this.client.player.playSound(ArcanaSoundEvents.UI_WHEEL_SELECT, 0.7f, 1.15f);
                }
            }
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.currentScreen == this) {
            mc.setScreen(null);
        }
    }

    private static Text schoolDisplayText(MagicSchoolRegistry.SchoolDefinition school) {
        if (school == null) {
            return Text.translatable("gui.arcanaworld.radial_wheel.center_default");
        }
        return Text.translatable(school.translationKey());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Intentional NO-OP: keep world live and crisp behind radial wheel
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        ArcanaClientState state = ArcanaClientState.get();
        List<MagicSchoolRegistry.SchoolDefinition> schools = canonicalSchools();
        Set<String> awakened = normalizedSchoolSet(state.getAwakenedSchools());
        String activeId = normalizeSchoolId(state.getActiveSchool());
        RadialWheelGeometry.Layout layout = RadialWheelGeometry.layout(this.width, this.height, schools.size());

        updatePointerState(mouseX, mouseY, layout);
        this.hoveredIndex = pointerArmed
                ? RadialWheelGeometry.sectorIndexForOffset(
                        mouseX - layout.centerX(),
                        mouseY - layout.centerY(),
                        schools.size(),
                        layout.deadZoneRadius())
                : -1;

        context.fill(0, 0, this.width, this.height, VEIL_COLOR);
        drawCircleOutline(context, layout.centerX(), layout.centerY(), layout.radius(), RING_GUIDE_COLOR);

        for (RadialWheelGeometry.Node node : layout.nodes()) {
            drawLine(context, layout.centerX(), layout.centerY(), node.x(), node.y(), 0x243A5A78);
        }

        for (int i = 0; i < schools.size(); i++) {
            drawSchoolMedallion(context, layout, schools.get(i), i, awakened, activeId);
        }

        drawCenterMedallion(context, layout, schools, awakened, activeId);
    }

    private void updatePointerState(int mouseX, int mouseY, RadialWheelGeometry.Layout layout) {
        double centerDistance = Math.hypot(mouseX - layout.centerX(), mouseY - layout.centerY());
        if (!pointerInitialized) {
            pointerInitialized = true;
            initialMouseX = mouseX;
            initialMouseY = mouseY;
            pointerStartedInsideDeadZone = centerDistance <= layout.deadZoneRadius();
            return;
        }

        double movement = Math.hypot(mouseX - initialMouseX, mouseY - initialMouseY);
        if (movement >= POINTER_ARM_DISTANCE
                || (pointerStartedInsideDeadZone && centerDistance > layout.deadZoneRadius())) {
            pointerArmed = true;
        }
    }

    private void drawSchoolMedallion(
            DrawContext context,
            RadialWheelGeometry.Layout layout,
            MagicSchoolRegistry.SchoolDefinition school,
            int index,
            Set<String> awakened,
            String activeId
    ) {
        RadialWheelGeometry.Node node = layout.nodes().get(index);
        boolean isAwakened = awakened.contains(school.id());
        boolean isActive = school.id().equals(activeId);
        boolean isHovered = index == hoveredIndex;
        int medallionRadius = layout.iconSize() / 2 + 1;

        drawFilledCircle(context, node.x(), node.y(), medallionRadius, MEDALLION_FILL);
        drawCircleOutline(context, node.x(), node.y(), medallionRadius,
                isAwakened ? BORDER_AWAKENED : BORDER_LOCKED);

        int renderedIconSize = isHovered ? layout.iconSize() + 2 : layout.iconSize();
        int iconX = node.x() - renderedIconSize / 2;
        int iconY = node.y() - renderedIconSize / 2;
        context.drawTexture(
                school.iconLocation(),
                iconX,
                iconY,
                renderedIconSize,
                renderedIconSize,
                0.0f,
                0.0f,
                64,
                64,
                64,
                64);

        if (!isAwakened) {
            drawFilledCircle(context, node.x(), node.y(), medallionRadius - 1, 0x99030A12);
            int lockX = node.x() + medallionRadius - 4;
            int lockY = node.y() + medallionRadius - 4;
            drawFilledCircle(context, lockX, lockY, 4, 0xE0161D29);
            context.drawText(this.textRenderer, Text.literal("×"), lockX - 2, lockY - 4, TEXT_LOCKED, false);
        }

        if (isActive) {
            drawCircleOutline(context, node.x(), node.y(), medallionRadius + 1, BORDER_ACTIVE);
        }
        if (isHovered) {
            drawCircleOutline(context, node.x(), node.y(), medallionRadius + 2, BORDER_HOVERED);
            drawCircleOutline(context, node.x(), node.y(), medallionRadius + 3, 0x885CE1FF);
        }
    }

    private void drawCenterMedallion(
            DrawContext context,
            RadialWheelGeometry.Layout layout,
            List<MagicSchoolRegistry.SchoolDefinition> schools,
            Set<String> awakened,
            String activeId
    ) {
        MagicSchoolRegistry.SchoolDefinition selected = hoveredIndex >= 0 && hoveredIndex < schools.size()
                ? schools.get(hoveredIndex)
                : MagicSchoolRegistry.get(activeId);
        boolean hovered = hoveredIndex >= 0 && hoveredIndex < schools.size();
        boolean selectedAwakened = selected != null && awakened.contains(selected.id());
        boolean selectedActive = selected != null && selected.id().equals(activeId);
        int centerRadius = layout.deadZoneRadius() + 7;

        drawFilledCircle(context, layout.centerX(), layout.centerY(), centerRadius, 0xE60A1321);
        drawCircleOutline(context, layout.centerX(), layout.centerY(), centerRadius, BORDER_NORMAL);
        drawCircleOutline(context, layout.centerX(), layout.centerY(), centerRadius - 2,
                hovered ? BORDER_HOVERED : BORDER_ACTIVE);

        Text label = schoolDisplayText(selected);
        int labelColor = hovered ? (selectedAwakened ? TEXT_CYAN : TEXT_LOCKED) : TEXT_GOLD;
        drawCenteredText(context, label, layout.centerX(), layout.centerY() - 8, labelColor);

        Text status;
        int statusColor;
        if (awakened.isEmpty()) {
            status = Text.translatable("gui.arcanaworld.radial_wheel.empty");
            statusColor = TEXT_MUTED;
        } else if (selectedActive) {
            status = Text.translatable("gui.arcanaworld.progression.active");
            statusColor = TEXT_GOLD;
        } else if (selected != null && !selectedAwakened) {
            status = Text.translatable("arcanaworld.skill.locked");
            statusColor = TEXT_LOCKED;
        } else if (selected != null) {
            status = Text.translatable("screen.arcanaworld.status_available");
            statusColor = TEXT_CYAN;
        } else {
            status = Text.empty();
            statusColor = TEXT_MUTED;
        }
        drawCenteredText(context, status, layout.centerX(), layout.centerY() + 5, statusColor);
    }

    private void drawCenteredText(DrawContext context, Text text, int centerX, int y, int color) {
        int width = this.textRenderer.getWidth(text);
        context.drawText(this.textRenderer, text, centerX - width / 2, y, color, true);
    }

    private static List<MagicSchoolRegistry.SchoolDefinition> canonicalSchools() {
        return new ArrayList<>(MagicSchoolRegistry.getAllSchools().values());
    }

    private static Set<String> normalizedSchoolSet(List<String> schoolIds) {
        Set<String> normalized = new HashSet<>();
        for (String schoolId : schoolIds) {
            String id = normalizeSchoolId(schoolId);
            if (!id.isEmpty()) {
                normalized.add(id);
            }
        }
        return normalized;
    }

    private static String normalizeSchoolId(String schoolId) {
        return schoolId == null ? "" : schoolId.trim().toLowerCase(Locale.ROOT);
    }

    private static void drawFilledCircle(DrawContext context, int centerX, int centerY, int radius, int color) {
        int safeRadius = Math.max(0, radius);
        for (int y = -safeRadius; y <= safeRadius; y++) {
            int span = (int) Math.floor(Math.sqrt((double) safeRadius * safeRadius - (double) y * y));
            context.fill(centerX - span, centerY + y, centerX + span + 1, centerY + y + 1, color);
        }
    }

    private static void drawCircleOutline(DrawContext context, int centerX, int centerY, int radius, int color) {
        int x = Math.max(0, radius);
        int y = 0;
        int error = 1 - x;
        while (x >= y) {
            plotCircleOctants(context, centerX, centerY, x, y, color);
            y++;
            if (error < 0) {
                error += 2 * y + 1;
            } else {
                x--;
                error += 2 * (y - x) + 1;
            }
        }
    }

    private static void plotCircleOctants(
            DrawContext context,
            int centerX,
            int centerY,
            int x,
            int y,
            int color
    ) {
        plot(context, centerX + x, centerY + y, color);
        plot(context, centerX + y, centerY + x, color);
        plot(context, centerX - y, centerY + x, color);
        plot(context, centerX - x, centerY + y, color);
        plot(context, centerX - x, centerY - y, color);
        plot(context, centerX - y, centerY - x, color);
        plot(context, centerX + y, centerY - x, color);
        plot(context, centerX + x, centerY - y, color);
    }

    private static void plot(DrawContext context, int x, int y, int color) {
        context.fill(x, y, x + 1, y + 1, color);
    }

    private static void drawLine(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0);
        int sy = y0 < y1 ? 1 : -1;
        int error = dx + dy;

        while (true) {
            plot(context, x0, y0, color);
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int doubled = 2 * error;
            if (doubled >= dy) {
                error += dy;
                x0 += sx;
            }
            if (doubled <= dx) {
                error += dx;
                y0 += sy;
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
