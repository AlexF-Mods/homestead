package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockBoxTest {

    private static final BlockBox BACK = new BlockBox(2, 9, 12, 14, 16, 14);

    @Test
    @DisplayName("Zero turns returns the same box")
    void zeroTurns() {
        assertEquals(BACK, BACK.rotatedClockwise(0));
    }

    @Test
    @DisplayName("One clockwise turn moves a south-side back to the west side")
    void oneTurn() {
        assertEquals(new BlockBox(2, 9, 2, 4, 16, 14), BACK.rotatedClockwise(1));
    }

    @Test
    @DisplayName("Two turns mirror the box through the centre")
    void twoTurns() {
        assertEquals(new BlockBox(2, 9, 2, 14, 16, 4), BACK.rotatedClockwise(2));
    }

    @Test
    @DisplayName("Four turns, and negative turns, normalise modulo four")
    void fullAndNegativeTurns() {
        assertEquals(BACK, BACK.rotatedClockwise(4));
        assertEquals(BACK.rotatedClockwise(3), BACK.rotatedClockwise(-1));
        assertEquals(BACK.rotatedClockwise(1), BACK.rotatedClockwise(5));
    }

    @Test
    @DisplayName("Rotation never changes height or box volume")
    void preservesVolume() {
        for (int t = 0; t < 4; t++) {
            BlockBox r = BACK.rotatedClockwise(t);
            assertEquals(BACK.minY(), r.minY());
            assertEquals(BACK.maxY(), r.maxY());
            assertEquals(12.0 * 2.0, (r.maxX() - r.minX()) * (r.maxZ() - r.minZ()), 1e-9);
        }
    }
}
