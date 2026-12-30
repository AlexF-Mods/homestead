package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrawerBoxesTest {

    @Test
    @DisplayName("Every box is non-empty and inside the block")
    void boxesAreValid() {
        for (BlockBox b : DrawerBoxes.ALL) {
            assertTrue(b.minX() >= 0 && b.maxX() <= 16 && b.minY() >= 0 && b.maxY() <= 16
                    && b.minZ() >= 0 && b.maxZ() <= 16, b + " is outside the block");
            assertTrue(b.minX() < b.maxX() && b.minY() < b.maxY() && b.minZ() < b.maxZ(), b + " is empty");
        }
    }

    @Test
    @DisplayName("The pieces are stacked: legs under the body, body under the top")
    void piecesAreStacked() {
        assertEquals(DrawerBoxes.BODY.minY(), DrawerBoxes.LEG_NORTH_WEST.maxY());
        assertEquals(DrawerBoxes.TOP.minY(), DrawerBoxes.BODY.maxY());
        assertEquals(0, DrawerBoxes.LEG_SOUTH_EAST.minY());
    }

    @Test
    @DisplayName("The body sits inside the top's footprint, so the top overhangs it")
    void topOverhangsBody() {
        assertTrue(DrawerBoxes.TOP.minX() < DrawerBoxes.BODY.minX() && DrawerBoxes.TOP.maxX() > DrawerBoxes.BODY.maxX());
        assertTrue(DrawerBoxes.TOP.minZ() < DrawerBoxes.BODY.minZ() && DrawerBoxes.TOP.maxZ() > DrawerBoxes.BODY.maxZ());
    }

    @Test
    @DisplayName("The legs are symmetric left to right")
    void legsAreSymmetric() {
        assertEquals(DrawerBoxes.LEG_NORTH_WEST.mirroredX(), DrawerBoxes.LEG_NORTH_EAST);
        assertEquals(DrawerBoxes.LEG_SOUTH_WEST.mirroredX(), DrawerBoxes.LEG_SOUTH_EAST);
    }
}
