package io.github.alexf6.homestead.core;

import java.util.HashSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarpentryAndCurtainBoxesTest {

    @Test
    @DisplayName("Carpentry table boxes are valid, stacked and symmetric")
    void carpentryTable() {
        for (BlockBox b : CarpentryBoxes.ALL) {
            assertTrue(b.minX() >= 0 && b.maxX() <= 16 && b.minY() >= 0 && b.maxY() <= 16
                    && b.minZ() >= 0 && b.maxZ() <= 16, b + " is outside the block");
            assertTrue(b.minX() < b.maxX() && b.minY() < b.maxY() && b.minZ() < b.maxZ(), b + " is empty");
        }
        assertEquals(CarpentryBoxes.TOP.minY(), CarpentryBoxes.LEG_NORTH_WEST.maxY());
        assertEquals(CarpentryBoxes.LEG_NORTH_WEST.mirroredX(), CarpentryBoxes.LEG_NORTH_EAST);
        assertEquals(CarpentryBoxes.LEG_SOUTH_WEST.mirroredX(), CarpentryBoxes.LEG_SOUTH_EAST);
        // symmetric under a half turn too, so the block needs no facing
        assertEquals(new HashSet<>(CarpentryBoxes.ALL),
                new HashSet<>(CarpentryBoxes.ALL.stream().map(b -> b.rotatedClockwise(2)).toList()));
    }

    @Test
    @DisplayName("A closed curtain is one full-width panel; an open one is two mirrored bundles")
    void curtain() {
        assertEquals(java.util.List.of(CurtainBoxes.CLOSED), CurtainBoxes.boxes(false));
        assertEquals(2, CurtainBoxes.boxes(true).size());
        assertEquals(CurtainBoxes.BUNDLE_LEFT.mirroredX(), CurtainBoxes.BUNDLE_RIGHT);
        assertEquals(0, CurtainBoxes.CLOSED.minX());
        assertEquals(16, CurtainBoxes.CLOSED.maxX());
    }

    @Test
    @DisplayName("Open bundles stay inside the closed panel's depth range or behind it")
    void bundlesStayOnTheWallSide() {
        for (BlockBox b : CurtainBoxes.boxes(true)) {
            assertEquals(16, b.maxZ());
            assertTrue(b.minZ() <= CurtainBoxes.CLOSED.minZ());
        }
    }
}
