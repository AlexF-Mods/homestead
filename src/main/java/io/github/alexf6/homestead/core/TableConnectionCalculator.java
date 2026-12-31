package io.github.alexf6.homestead.core;

/**
 * Pure calculation engine for procedural table legs and connections.
 * <p>
 * Given neighboring connections, determines which of the four corner legs
 * (North-West, North-East, South-West, South-East) should be rendered.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class TableConnectionCalculator {

    public record LegConfiguration(
            boolean northWest,
            boolean northEast,
            boolean southWest,
            boolean southEast
    ) {
        public int totalLegs() {
            int count = 0;
            if (northWest) count++;
            if (northEast) count++;
            if (southWest) count++;
            if (southEast) count++;
            return count;
        }

        public boolean hasAllLegs() {
            return northWest && northEast && southWest && southEast;
        }

        public boolean hasNoLegs() {
            return !northWest && !northEast && !southWest && !southEast;
        }
    }

    private TableConnectionCalculator() {
    }

    /**
     * Calculates leg configuration from 4 cardinal connections.
     * <p>
     * Time complexity: O(1).
     *
     * @param north whether connected to a table to the north
     * @param south whether connected to a table to the south
     * @param east  whether connected to a table to the east
     * @param west  whether connected to a table to the west
     * @return an immutable {@link LegConfiguration} with corner leg flags
     */
    public static LegConfiguration calculateCardinal(boolean north, boolean south, boolean east, boolean west) {
        boolean nw = !north && !west;
        boolean ne = !north && !east;
        boolean sw = !south && !west;
        boolean se = !south && !east;
        return new LegConfiguration(nw, ne, sw, se);
    }

    /**
     * Calculates leg configuration with 8-neighbor diagonal awareness for inner corners.
     * <p>
     * Time complexity: O(1).
     *
     * @param north     connected to north
     * @param south     connected to south
     * @param east      connected to east
     * @param west      connected to west
     * @param northWest connected to diagonal north-west
     * @param northEast connected to diagonal north-east
     * @param southWest connected to diagonal south-west
     * @param southEast connected to diagonal south-east
     * @return an immutable {@link LegConfiguration}
     */
    public static LegConfiguration calculateWithDiagonals(
            boolean north, boolean south, boolean east, boolean west,
            boolean northWest, boolean northEast, boolean southWest, boolean southEast) {
        boolean nw = (!north && !west) || innerCorner(north, west, northWest);
        boolean ne = (!north && !east) || innerCorner(north, east, northEast);
        boolean sw = (!south && !west) || innerCorner(south, west, southWest);
        boolean se = (!south && !east) || innerCorner(south, east, southEast);
        return new LegConfiguration(nw, ne, sw, se);
    }

    /**
     * Whether a corner is the inside of an L: tables on both sides, none on the diagonal between them.
     * <p>
     * Time complexity: O(1).
     */
    public static boolean innerCorner(boolean oneSide, boolean otherSide, boolean diagonal) {
        return oneSide && otherSide && !diagonal;
    }
}
