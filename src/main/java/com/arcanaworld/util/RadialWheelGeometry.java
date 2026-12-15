package com.arcanaworld.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pure geometry for an adaptive, single-ring radial selector.
 *
 * <p>The class intentionally has no Minecraft client dependencies so rendering and hit-testing use
 * the same calculations and the contract can be covered by ordinary unit tests.</p>
 */
public final class RadialWheelGeometry {

    public static final int CANONICAL_SCHOOL_COUNT = 17;
    public static final int MIN_RADIUS = 56;
    public static final int MAX_RADIUS = 104;
    public static final int MIN_ICON_SIZE = 18;
    public static final int MAX_ICON_SIZE = 28;
    public static final int MIN_DEAD_ZONE = 22;
    public static final int MAX_DEAD_ZONE = 34;

    private RadialWheelGeometry() {
    }

    public record Node(int index, int x, int y, double angleRadians) {
    }

    public record Layout(
            int centerX,
            int centerY,
            int radius,
            int iconSize,
            int deadZoneRadius,
            List<Node> nodes
    ) {
        public Layout {
            nodes = Collections.unmodifiableList(new ArrayList<>(nodes));
        }
    }

    /**
     * Builds an adaptive layout centered in the scaled GUI coordinate space.
     */
    public static Layout layout(int screenWidth, int screenHeight, int count) {
        int safeWidth = Math.max(1, screenWidth);
        int safeHeight = Math.max(1, screenHeight);
        int safeCount = Math.max(0, count);
        int shortestSide = Math.min(safeWidth, safeHeight);

        int radius = clamp((int) Math.floor(shortestSide * 0.28), MIN_RADIUS, MAX_RADIUS);
        double chord = safeCount > 0
                ? 2.0 * radius * Math.sin(Math.PI / safeCount)
                : 0.0;
        int iconSize = safeCount > 0
                ? clamp((int) Math.floor(chord - 4.0), MIN_ICON_SIZE, MAX_ICON_SIZE)
                : MIN_ICON_SIZE;
        int deadZoneRadius = clamp((int) Math.round(radius * 0.34), MIN_DEAD_ZONE, MAX_DEAD_ZONE);
        int centerX = safeWidth / 2;
        int centerY = safeHeight / 2;

        List<Node> nodes = new ArrayList<>(safeCount);
        if (safeCount > 0) {
            double sliceAngle = (Math.PI * 2.0) / safeCount;
            for (int i = 0; i < safeCount; i++) {
                double angle = -Math.PI / 2.0 + i * sliceAngle;
                int x = centerX + (int) Math.round(Math.cos(angle) * radius);
                int y = centerY + (int) Math.round(Math.sin(angle) * radius);
                nodes.add(new Node(i, x, y, angle));
            }
        }

        return new Layout(centerX, centerY, radius, iconSize, deadZoneRadius, nodes);
    }

    /**
     * Maps a pointer offset from the wheel center to exactly one clockwise sector, starting at
     * twelve o'clock. Returns {@code -1} inside or on the dead-zone boundary, or for an empty wheel.
     */
    public static int sectorIndexForOffset(double dx, double dy, int count, double deadZoneRadius) {
        if (count <= 0 || Math.hypot(dx, dy) <= Math.max(0.0, deadZoneRadius)) {
            return -1;
        }

        double fullCircle = Math.PI * 2.0;
        double sliceAngle = fullCircle / count;
        double clockwiseFromTop = positiveModulo(Math.atan2(dy, dx) + Math.PI / 2.0, fullCircle);
        double sectorPosition = (clockwiseFromTop + sliceAngle / 2.0) / sliceAngle;
        return (int) Math.floor(sectorPosition + 1.0e-12) % count;
    }

    public static double centerAngleRadians(int index, int count) {
        if (count <= 0 || index < 0 || index >= count) {
            throw new IllegalArgumentException("Index must be within a non-empty wheel");
        }
        return -Math.PI / 2.0 + index * ((Math.PI * 2.0) / count);
    }

    private static double positiveModulo(double value, double modulus) {
        double result = value % modulus;
        return result < 0.0 ? result + modulus : result;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
