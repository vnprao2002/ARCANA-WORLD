package com.arcanaworld.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RadialWheelGeometryTest {

    private static final int COUNT = RadialWheelGeometry.CANONICAL_SCHOOL_COUNT;

    @Test
    void createsSeventeenClockwiseNodesStartingAtTwelveOClock() {
        RadialWheelGeometry.Layout layout = RadialWheelGeometry.layout(640, 360, COUNT);

        assertEquals(COUNT, layout.nodes().size());
        RadialWheelGeometry.Node fire = layout.nodes().get(0);
        assertEquals(layout.centerX(), fire.x());
        assertEquals(layout.centerY() - layout.radius(), fire.y());
        assertTrue(layout.nodes().get(1).x() > fire.x(), "Second node must proceed clockwise");
    }

    @Test
    void mapsEverySectorMidpointBackToItsIndex() {
        double distance = 90.0;
        for (int i = 0; i < COUNT; i++) {
            double angle = RadialWheelGeometry.centerAngleRadians(i, COUNT);
            double dx = Math.cos(angle) * distance;
            double dy = Math.sin(angle) * distance;
            assertEquals(i, RadialWheelGeometry.sectorIndexForOffset(dx, dy, COUNT, 22.0));
        }
    }

    @Test
    void mapsTwelveOClockToFire() {
        assertEquals(0, RadialWheelGeometry.sectorIndexForOffset(0.0, -80.0, COUNT, 22.0));
    }

    @Test
    void deadZoneIncludesItsBoundary() {
        assertEquals(-1, RadialWheelGeometry.sectorIndexForOffset(0.0, 0.0, COUNT, 22.0));
        assertEquals(-1, RadialWheelGeometry.sectorIndexForOffset(22.0, 0.0, COUNT, 22.0));
        assertEquals(-1, RadialWheelGeometry.sectorIndexForOffset(200.0, 0.0, 0, 22.0));
    }

    @Test
    void selectionDependsOnDirectionNotDistance() {
        double angle = RadialWheelGeometry.centerAngleRadians(6, COUNT);
        int near = RadialWheelGeometry.sectorIndexForOffset(
                Math.cos(angle) * 30.0, Math.sin(angle) * 30.0, COUNT, 22.0);
        int far = RadialWheelGeometry.sectorIndexForOffset(
                Math.cos(angle) * 300.0, Math.sin(angle) * 300.0, COUNT, 22.0);
        assertEquals(6, near);
        assertEquals(near, far);
    }

    @Test
    void wrapsDeterministicallyAcrossTheSignedAngleBoundary() {
        double indexThirteenAngle = RadialWheelGeometry.centerAngleRadians(13, COUNT);
        double epsilon = Math.toRadians(0.01);
        int before = RadialWheelGeometry.sectorIndexForOffset(
                Math.cos(indexThirteenAngle - epsilon) * 80.0,
                Math.sin(indexThirteenAngle - epsilon) * 80.0,
                COUNT,
                22.0);
        int after = RadialWheelGeometry.sectorIndexForOffset(
                Math.cos(indexThirteenAngle + epsilon) * 80.0,
                Math.sin(indexThirteenAngle + epsilon) * 80.0,
                COUNT,
                22.0);
        assertEquals(13, before);
        assertEquals(13, after);
    }

    @Test
    void usesDeterministicClockwiseTieBreakAtSectorBoundary() {
        double slice = (Math.PI * 2.0) / COUNT;
        double boundary = -Math.PI / 2.0 + slice / 2.0;
        double distance = 80.0;
        int selected = RadialWheelGeometry.sectorIndexForOffset(
                Math.cos(boundary) * distance,
                Math.sin(boundary) * distance,
                COUNT,
                22.0);
        assertEquals(1, selected);
    }

    @Test
    void adaptiveLayoutsFitAndDoNotOverlapAtAcceptanceSizes() {
        List<int[]> sizes = List.of(
                new int[]{320, 180},
                new int[]{426, 240},
                new int[]{480, 270},
                new int[]{640, 360},
                new int[]{854, 480},
                new int[]{960, 540}
        );

        for (int[] size : sizes) {
            RadialWheelGeometry.Layout layout = RadialWheelGeometry.layout(size[0], size[1], COUNT);
            int halfIcon = (layout.iconSize() + 1) / 2;
            for (RadialWheelGeometry.Node node : layout.nodes()) {
                assertTrue(node.x() - halfIcon >= 0, label(size, "left clip"));
                assertTrue(node.y() - halfIcon >= 0, label(size, "top clip"));
                assertTrue(node.x() + halfIcon < size[0], label(size, "right clip"));
                assertTrue(node.y() + halfIcon < size[1], label(size, "bottom clip"));
            }

            for (int i = 0; i < layout.nodes().size(); i++) {
                RadialWheelGeometry.Node first = layout.nodes().get(i);
                RadialWheelGeometry.Node second = layout.nodes().get((i + 1) % layout.nodes().size());
                double distance = Math.hypot(first.x() - second.x(), first.y() - second.y());
                assertTrue(distance >= layout.iconSize() + 1.0, label(size, "adjacent icons overlap"));
            }
        }
    }

    @Test
    void clampsRadiusIconAndDeadZoneAtApprovedBounds() {
        RadialWheelGeometry.Layout smallest = RadialWheelGeometry.layout(100, 80, COUNT);
        assertEquals(RadialWheelGeometry.MIN_RADIUS, smallest.radius());
        assertEquals(RadialWheelGeometry.MIN_ICON_SIZE, smallest.iconSize());
        assertEquals(RadialWheelGeometry.MIN_DEAD_ZONE, smallest.deadZoneRadius());

        RadialWheelGeometry.Layout largest = RadialWheelGeometry.layout(3840, 2160, COUNT);
        assertEquals(RadialWheelGeometry.MAX_RADIUS, largest.radius());
        assertEquals(RadialWheelGeometry.MAX_ICON_SIZE, largest.iconSize());
        assertEquals(RadialWheelGeometry.MAX_DEAD_ZONE, largest.deadZoneRadius());
    }

    private static String label(int[] size, String message) {
        return size[0] + "x" + size[1] + ": " + message;
    }
}
