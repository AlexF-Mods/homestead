package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Maderas y colores con mueble propio, además del original de cada mueble. Añadir uno es añadirlo aquí y en
 * {@code tools/build_variants.py}, que genera sus recursos.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class FurnitureVariants {

    /** Prefijos de los tablones de vanilla. El roble, y los tablones de otros mods, dan el mueble original. */
    public static final List<String> WOODS = List.of("spruce", "birch", "jungle", "acacia", "dark_oak", "pale_oak",
            "cherry", "mangrove", "poplar", "bamboo", "crimson", "warped");

    /** Prefijos de las lanas de vanilla, en el orden de los tintes. */
    public static final List<String> COLORS = List.of("white", "orange", "magenta", "light_blue", "yellow", "lime",
            "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black");

    private static final String PLANKS = "_planks";
    private static final String WOOL = "_wool";

    private FurnitureVariants() {
    }

    /**
     * Mueble que sale de un material concreto: {@code sofa} con {@code red_wool} da {@code sofa_red}.
     * Complejidad: O(n) en el número de variantes, una constante pequeña.
     *
     * @param furniture id del mueble original, sin espacio de nombres
     * @param material id del material, sin espacio de nombres
     * @return el id de la variante, o el original si ese material no tiene una
     */
    public static String of(String furniture, String material) {
        String option = null;
        if (material.endsWith(PLANKS)) {
            option = material.substring(0, material.length() - PLANKS.length());
            option = WOODS.contains(option) ? option : null;
        } else if (material.endsWith(WOOL)) {
            option = material.substring(0, material.length() - WOOL.length());
            option = COLORS.contains(option) ? option : null;
        }
        return option == null ? furniture : furniture + "_" + option;
    }
}
