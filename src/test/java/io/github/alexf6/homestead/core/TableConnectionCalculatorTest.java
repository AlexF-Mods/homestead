package io.github.alexf6.homestead.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableConnectionCalculatorTest {

    @Test
    @DisplayName("Isolated table has all four legs")
    void isolatedTableHasAllLegs() {
        var legs = TableConnectionCalculator.calculateCardinal(false, false, false, false);
        assertTrue(legs.hasAllLegs());
        assertEquals(4, legs.totalLegs());
        assertTrue(legs.northWest());
        assertTrue(legs.northEast());
        assertTrue(legs.southWest());
        assertTrue(legs.southEast());
    }

    @Test
    @DisplayName("Fully surrounded table has no legs")
    void fullySurroundedTableHasNoLegs() {
        var legs = TableConnectionCalculator.calculateCardinal(true, true, true, true);
        assertTrue(legs.hasNoLegs());
        assertEquals(0, legs.totalLegs());
    }

    @Test
    @DisplayName("Middle table of a north-south strip has no corner legs")
    void linearNorthSouthTable() {
        var legs = TableConnectionCalculator.calculateCardinal(true, true, false, false);
        assertEquals(0, legs.totalLegs(), "Middle table in a 1-wide strip has no corner legs under pure cardinal check");
    }

    @Test
    @DisplayName("End of a table strip keeps its outer legs")
    void tableEndKeepOuterLegs() {
        // Only connected to South
        var legs = TableConnectionCalculator.calculateCardinal(false, true, false, false);
        assertEquals(2, legs.totalLegs());
        assertTrue(legs.northWest());
        assertTrue(legs.northEast());
        assertFalse(legs.southWest());
        assertFalse(legs.southEast());
    }

    @Test
    @DisplayName("Diagonal inner corner check spawns leg when diagonal is missing")
    void diagonalInnerCornerChecks() {
        // Connected to North and West, but NorthWest diagonal is empty
        var legs = TableConnectionCalculator.calculateWithDiagonals(
                true, false, false, true,
                false, false, false, false
        );
        assertTrue(legs.northWest(), "Inner corner missing diagonal neighbor must render a leg");
        assertFalse(legs.northEast());
        assertFalse(legs.southWest());
        assertTrue(legs.southEast());
    }

    @Test
    @DisplayName("Only the inside of an L is an inner corner")
    void innerCornerNeedsBothSidesAndNoDiagonal() {
        assertTrue(TableConnectionCalculator.innerCorner(true, true, false));
        assertFalse(TableConnectionCalculator.innerCorner(true, true, true), "2x2: the middle stays clear");
        assertFalse(TableConnectionCalculator.innerCorner(true, false, false));
        assertFalse(TableConnectionCalculator.innerCorner(false, true, false));
        assertFalse(TableConnectionCalculator.innerCorner(false, false, false));
    }

    @Test
    @DisplayName("A cross has four inner legs, a T has two")
    void crossAndTee() {
        assertTrue(TableConnectionCalculator.calculateWithDiagonals(
                true, true, true, true, false, false, false, false).hasAllLegs());
        var tee = TableConnectionCalculator.calculateWithDiagonals(
                false, true, true, true, false, false, false, false);
        assertEquals(2, tee.totalLegs());
        assertTrue(tee.southWest() && tee.southEast());
    }
}
