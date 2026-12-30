package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Boxes (block-pixel units, 0..16) of a curtain whose panel lies against the south side of the block
 * ({@code z = 14..16}). Callers rotate them with {@link BlockBox#rotatedClockwise(int)}.
 * <p>
 * Closed, the cloth covers the whole width. Open, it gathers into a bundle at each side.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class CurtainBoxes {

    public static final BlockBox CLOSED = new BlockBox(0, 0, 14, 16, 16, 16);
    public static final BlockBox BUNDLE_LEFT = new BlockBox(0, 0, 12, 4, 16, 16);
    public static final BlockBox BUNDLE_RIGHT = new BlockBox(12, 0, 12, 16, 16, 16);

    private CurtainBoxes() {
    }

    /**
     * Time complexity: O(1).
     *
     * @param open whether the curtain is drawn open
     * @return the boxes that make up the curtain in that state
     */
    public static List<BlockBox> boxes(boolean open) {
        return open ? List.of(BUNDLE_LEFT, BUNDLE_RIGHT) : List.of(CLOSED);
    }
}
