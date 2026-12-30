package io.github.alexf6.homestead.core;

import io.github.alexf6.homestead.core.TableConnectionCalculator.LegConfiguration;
import java.util.ArrayList;
import java.util.List;

/**
 * Boxes (block-pixel units, 0..16) that make up a table: the top slab plus the corner legs that
 * {@link TableConnectionCalculator} says must be present.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class TableShape {

    public static final BlockBox TOP = new BlockBox(0, 13, 0, 16, 16, 16);
    public static final BlockBox LEG_NORTH_WEST = new BlockBox(1, 0, 1, 4, 13, 4);
    public static final BlockBox LEG_NORTH_EAST = new BlockBox(12, 0, 1, 15, 13, 4);
    public static final BlockBox LEG_SOUTH_WEST = new BlockBox(1, 0, 12, 4, 13, 15);
    public static final BlockBox LEG_SOUTH_EAST = new BlockBox(12, 0, 12, 15, 13, 15);

    private TableShape() {
    }

    /**
     * Time complexity: O(1).
     *
     * @param legs which corner legs are present
     * @return the top slab followed by each present leg, in NW, NE, SW, SE order
     */
    public static List<BlockBox> boxes(LegConfiguration legs) {
        List<BlockBox> boxes = new ArrayList<>(5);
        boxes.add(TOP);
        if (legs.northWest()) boxes.add(LEG_NORTH_WEST);
        if (legs.northEast()) boxes.add(LEG_NORTH_EAST);
        if (legs.southWest()) boxes.add(LEG_SOUTH_WEST);
        if (legs.southEast()) boxes.add(LEG_SOUTH_EAST);
        return boxes;
    }
}
