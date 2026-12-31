package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomBoxesTest {

    @Test
    @DisplayName("Every box of every piece is non-empty and inside the block")
    void boxesAreValid() throws IllegalAccessException {
        int pieces = 0;
        for (Field field : RoomBoxes.class.getFields()) {
            for (Object box : (List<?>) field.get(null)) {
                BlockBox b = (BlockBox) box;
                assertTrue(b.minX() >= 0 && b.maxX() <= 16 && b.minY() >= 0 && b.maxY() <= 16
                        && b.minZ() >= 0 && b.maxZ() <= 16, field.getName() + " " + b + " is outside the block");
                assertTrue(b.minX() < b.maxX() && b.minY() < b.maxY() && b.minZ() < b.maxZ(), field.getName() + " " + b + " is empty");
            }
            pieces++;
        }
        assertTrue(pieces > 20, "only " + pieces + " pieces");
    }

    @Test
    @DisplayName("The two halves of the bathtub are open where they meet, so a player fits inside")
    void bathtubIsOpenInTheMiddle() {
        for (BlockBox b : RoomBoxes.BATHTUB_HEAD.subList(1, 2)) {
            assertTrue(b.maxZ() < 16, "the head wall closes the tub");
        }
        for (BlockBox b : RoomBoxes.BATHTUB_FOOT.subList(1, 2)) {
            assertTrue(b.minZ() > 0, "the foot wall closes the tub");
        }
    }
}
