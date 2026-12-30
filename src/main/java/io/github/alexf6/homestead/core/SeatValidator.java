package io.github.alexf6.homestead.core;

/**
 * Pure logic validator for seat interactions (chairs and sofas).
 * <p>
 * Contains zero {@code net.minecraft} dependencies and is strictly unit-testable.
 */
public final class SeatValidator {

    /** Hard cap for the interaction distance, in blocks; larger requested values are clamped. */
    public static final double MAX_INTERACTION_DISTANCE = 8.0;

    private SeatValidator() {
    }

    /**
     * Checks if a player interaction at {@code (px, py, pz)} is close enough to the seat at
     * {@code (bx, by, bz)} and if the seat can safely accept a passenger.
     *
     * <p>
     * Time complexity: O(1).
     *
     * @param bx block X coordinate
     * @param by block Y coordinate
     * @param bz block Z coordinate
     * @param px player X coordinate
     * @param py player Y coordinate
     * @param pz player Z coordinate
     * @param maxDistance maximum interaction distance in blocks; clamped to
     *                    {@link #MAX_INTERACTION_DISTANCE}, and {@code NaN} or non-positive values reject
     * @param isOccupied whether the seat currently has a passenger
     * @param isAboveClear whether the block directly above the seat is free of obstruction
     * @return {@code true} if all validation criteria pass; {@code false} otherwise
     */
    public static boolean canSit(double bx, double by, double bz,
                                 double px, double py, double pz,
                                 double maxDistance,
                                 boolean isOccupied,
                                 boolean isAboveClear) {
        if (isOccupied) {
            return false;
        }

        if (!isAboveClear) {
            return false;
        }

        if (!(maxDistance > 0.0)) {
            return false;
        }

        double dx = (bx + 0.5) - px;
        double dy = (by + 0.5) - py;
        double dz = (bz + 0.5) - pz;
        double distanceSquared = dx * dx + dy * dy + dz * dz;

        double limit = Math.min(maxDistance, MAX_INTERACTION_DISTANCE);
        return distanceSquared <= limit * limit;
    }
}
