package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SeatValidatorTest {

    @Test
    @DisplayName("Player within reach and unobstructed can sit")
    void validSit() {
        // Block centre (10.5, 64.5, 10.5), player at (10.5, 64.0, 11.5) -> distance approx 1.1 blocks
        boolean result = SeatValidator.canSit(10.0, 64.0, 10.0, 10.5, 64.0, 11.5, 3.0, false, true);
        assertTrue(result, "Player should be able to sit when close and unobstructed");
    }

    @Test
    @DisplayName("Cannot sit if seat is already occupied")
    void cannotSitWhenOccupied() {
        boolean result = SeatValidator.canSit(10.0, 64.0, 10.0, 10.5, 64.0, 11.5, 3.0, true, true);
        assertFalse(result, "Player should not be able to sit if seat is occupied");
    }

    @Test
    @DisplayName("Cannot sit if space above is obstructed")
    void cannotSitWhenObstructedAbove() {
        boolean result = SeatValidator.canSit(10.0, 64.0, 10.0, 10.5, 64.0, 11.5, 3.0, false, false);
        assertFalse(result, "Player should not be able to sit if space above is obstructed");
    }

    @Test
    @DisplayName("Cannot sit if player is too far away")
    void cannotSitWhenTooFar() {
        // Player 10 blocks away
        boolean result = SeatValidator.canSit(0.0, 64.0, 0.0, 10.0, 64.0, 0.0, 3.0, false, true);
        assertFalse(result, "Player should not be able to sit from 10 blocks away");
    }

    @Test
    @DisplayName("Distance exactly equal to the maximum is accepted")
    void exactMaxDistanceAccepted() {
        // Block centre at (0.5, 64.5, 0.5); player 3 blocks away on X
        assertTrue(SeatValidator.canSit(0.0, 64.0, 0.0, 3.5, 64.5, 0.5, 3.0, false, true));
    }

    @Test
    @DisplayName("Infinite maxDistance is clamped to the hard cap")
    void infiniteDistanceIsClamped() {
        assertFalse(SeatValidator.canSit(0.0, 64.0, 0.0, 100.0, 64.0, 0.0, Double.POSITIVE_INFINITY, false, true));
        assertTrue(SeatValidator.canSit(0.0, 64.0, 0.0, 7.5, 64.5, 0.5, Double.POSITIVE_INFINITY, false, true));
    }

    @Test
    @DisplayName("NaN maxDistance or NaN player position reject sitting")
    void nanRejected() {
        assertFalse(SeatValidator.canSit(0.0, 64.0, 0.0, 0.5, 64.5, 0.5, Double.NaN, false, true));
        assertFalse(SeatValidator.canSit(0.0, 64.0, 0.0, Double.NaN, 64.5, 0.5, 3.0, false, true));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -5.5})
    @DisplayName("Invalid or non-positive maxDistance returns false")
    void nonPositiveDistanceFails(double distance) {
        boolean result = SeatValidator.canSit(10.0, 64.0, 10.0, 10.5, 64.0, 10.5, distance, false, true);
        assertFalse(result, "Non-positive max distance must reject sitting");
    }
}
