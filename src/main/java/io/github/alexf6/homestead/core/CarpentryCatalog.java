package io.github.alexf6.homestead.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Qué muebles se pueden fabricar en la mesa de carpintería y cuánto material cuesta cada uno.
 * <p>
 * Un mueble se fabrica a partir de un solo tipo de material (tablones o lana); lo que hay en la casilla
 * de entrada decide cuáles se ofrecen. Cada fabricación produce una unidad.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class CarpentryCatalog {

    public enum Material {
        PLANKS,
        WOOL
    }

    /**
     * @param id mod item id, without namespace
     * @param material the one material it is made from
     * @param cost units of {@code material} consumed per piece; always positive
     * @param varies si sale en la madera o el color del material (ver {@link FurnitureVariants})
     */
    public record Entry(String id, Material material, int cost, boolean varies) {
        public Entry {
            if (cost <= 0) {
                throw new IllegalArgumentException("cost must be positive: " + id);
            }
        }
    }

    /** The order here is the order shown to the player, and the index used in menu button clicks. */
    public static final List<Entry> ENTRIES = List.of(
            new Entry("chair", Material.PLANKS, 3, true),
            new Entry("table", Material.PLANKS, 4, true),
            new Entry("drawer", Material.PLANKS, 6, true),
            new Entry("sofa", Material.WOOL, 5, true),
            new Entry("curtain", Material.WOOL, 2, true),
            new Entry("mecedora", Material.PLANKS, 5, false),
            new Entry("armario", Material.PLANKS, 12, false));

    private CarpentryCatalog() {
    }

    /**
     * Time complexity: O(n) in the number of catalog entries, which is a small constant.
     *
     * @param material what the input slot holds, or {@code null} if it holds nothing usable
     * @param count how many units the input slot holds
     * @return the indices into {@link #ENTRIES} that can be made right now, in catalog order
     */
    public static List<Integer> availableIndices(Material material, int count) {
        List<Integer> available = new ArrayList<>();
        for (int i = 0; i < ENTRIES.size(); i++) {
            if (canCraft(i, material, count)) {
                available.add(i);
            }
        }
        return available;
    }

    /**
     * Time complexity: O(1).
     *
     * @param index an index into {@link #ENTRIES}; any value, including out of range ones from the network
     * @param material what the input slot holds, or {@code null} if it holds nothing usable
     * @param count how many units the input slot holds
     * @return whether that entry exists, matches the material and the input holds enough of it
     */
    public static boolean canCraft(int index, Material material, int count) {
        if (material == null || index < 0 || index >= ENTRIES.size()) {
            return false;
        }
        Entry entry = ENTRIES.get(index);
        return entry.material() == material && count >= entry.cost();
    }
}
