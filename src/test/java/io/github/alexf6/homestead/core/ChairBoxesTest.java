package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChairBoxesTest {

    @Test
    @DisplayName("Every chair box is non-empty and inside the block")
    void boxesAreValid() {
        for (BlockBox b : ChairBoxes.ALL) {
            assertTrue(b.minX() >= 0 && b.maxX() <= 16 && b.minY() >= 0 && b.maxY() <= 16
                    && b.minZ() >= 0 && b.maxZ() <= 16, b + " is outside the block");
            assertTrue(b.minX() < b.maxX() && b.minY() < b.maxY() && b.minZ() < b.maxZ(), b + " is empty");
        }
    }

    @Test
    @DisplayName("Legs reach the seat, the back rises from the seat on the south side")
    void piecesAreStacked() {
        assertEquals(ChairBoxes.SEAT.minY(), ChairBoxes.LEG_NORTH_WEST.maxY());
        assertEquals(ChairBoxes.SEAT.maxY(), ChairBoxes.BACK.minY());
        assertTrue(ChairBoxes.BACK.minZ() > ChairBoxes.SEAT.minZ() + 8, "the back belongs on the south side");
    }

    @Test
    @DisplayName("The chair is symmetric left to right")
    void symmetric() {
        assertEquals(ChairBoxes.LEG_NORTH_WEST.mirroredX(), ChairBoxes.LEG_NORTH_EAST);
        assertEquals(ChairBoxes.LEG_SOUTH_WEST.mirroredX(), ChairBoxes.LEG_SOUTH_EAST);
        assertEquals(ChairBoxes.SEAT, ChairBoxes.SEAT.mirroredX());
        assertEquals(ChairBoxes.BACK, ChairBoxes.BACK.mirroredX());
    }
}
