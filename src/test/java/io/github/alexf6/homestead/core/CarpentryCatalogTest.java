package io.github.alexf6.homestead.core;

import io.github.alexf6.homestead.core.CarpentryCatalog.Entry;
import io.github.alexf6.homestead.core.CarpentryCatalog.Material;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.alexf6.homestead.core.CarpentryCatalog.*;
import static org.junit.jupiter.api.Assertions.*;

class CarpentryCatalogTest {

    @Test
    @DisplayName("Nothing is offered without material, or with a negative count")
    void nothingWithoutMaterial() {
        assertTrue(availableIndices(null, 64).isEmpty());
        assertTrue(availableIndices(Material.PLANKS, 0).isEmpty());
        assertTrue(availableIndices(Material.WOOL, -5).isEmpty());
    }

    @Test
    @DisplayName("Entries appear exactly when the input holds enough of their material")
    void availabilityFollowsCost() {
        assertEquals(List.of(0), availableIndices(Material.PLANKS, 3));
        assertEquals(List.of(0, 1), availableIndices(Material.PLANKS, 4));
        assertEquals(List.of(0, 1, 5), availableIndices(Material.PLANKS, 5));
        assertEquals(List.of(0, 1, 2, 5, 6), availableIndices(Material.PLANKS, 64));
        assertEquals(List.of(4), availableIndices(Material.WOOL, 2));
        assertEquals(List.of(3, 4), availableIndices(Material.WOOL, 5));
    }

    @Test
    @DisplayName("Planks never offer wool furniture and the other way round")
    void materialsDoNotMix() {
        for (int i : availableIndices(Material.PLANKS, 64)) {
            assertEquals(Material.PLANKS, ENTRIES.get(i).material());
        }
        for (int i : availableIndices(Material.WOOL, 64)) {
            assertEquals(Material.WOOL, ENTRIES.get(i).material());
        }
    }

    @Test
    @DisplayName("canCraft rejects out-of-range and negative indices, as a hostile client could send them")
    void rejectsBadIndices() {
        assertFalse(canCraft(-1, Material.PLANKS, 64));
        assertFalse(canCraft(ENTRIES.size(), Material.PLANKS, 64));
        assertFalse(canCraft(Integer.MAX_VALUE, Material.PLANKS, 64));
        assertFalse(canCraft(Integer.MIN_VALUE, Material.WOOL, 64));
    }

    @Test
    @DisplayName("Exactly the cost is enough, one less is not")
    void exactCost() {
        Entry chair = ENTRIES.get(0);
        assertTrue(canCraft(0, chair.material(), chair.cost()));
        assertFalse(canCraft(0, chair.material(), chair.cost() - 1));
    }

    @Test
    @DisplayName("Every entry costs something, has a unique id and fits in one input stack")
    void catalogIsSane() {
        Set<String> ids = new HashSet<>();
        for (Entry e : ENTRIES) {
            assertTrue(e.cost() > 0 && e.cost() <= 64, e.id());
            assertTrue(ids.add(e.id()), "Duplicate id: " + e.id());
        }
    }

    @Test
    @DisplayName("A non-positive cost is rejected")
    void rejectsNonPositiveCost() {
        assertThrows(IllegalArgumentException.class, () -> new Entry("x", Material.PLANKS, 0, true));
        assertThrows(IllegalArgumentException.class, () -> new Entry("x", Material.WOOL, -1, true));
    }
}
