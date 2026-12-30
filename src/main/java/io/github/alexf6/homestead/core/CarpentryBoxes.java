package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Boxes (block-pixel units, 0..16) of the carpentry table: top, four legs and a lower shelf. The table is
 * symmetric, so there is no orientation.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class CarpentryBoxes {

    public static final BlockBox TOP = new BlockBox(0, 12, 0, 16, 16, 16);
    public static final BlockBox LEG_NORTH_WEST = new BlockBox(1, 0, 1, 4, 12, 4);
    public static final BlockBox LEG_NORTH_EAST = new BlockBox(12, 0, 1, 15, 12, 4);
    public static final BlockBox LEG_SOUTH_WEST = new BlockBox(1, 0, 12, 4, 12, 15);
    public static final BlockBox LEG_SOUTH_EAST = new BlockBox(12, 0, 12, 15, 12, 15);
    public static final BlockBox SHELF = new BlockBox(1, 3, 1, 15, 5, 15);

    public static final List<BlockBox> ALL = List.of(
            TOP, LEG_NORTH_WEST, LEG_NORTH_EAST, LEG_SOUTH_WEST, LEG_SOUTH_EAST, SHELF);

    private CarpentryBoxes() {
    }
}
