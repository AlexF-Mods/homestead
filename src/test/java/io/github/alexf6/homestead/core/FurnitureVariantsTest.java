package io.github.alexf6.homestead.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

class FurnitureVariantsTest {

    private static final Path BLOCKSTATES = Path.of("src/main/resources/assets/homestead/blockstates");

    @Test
    void theMaterialDecidesTheVariant() {
        assertEquals("sofa_red", FurnitureVariants.of("sofa", "red_wool"));
        assertEquals("curtain_light_blue", FurnitureVariants.of("curtain", "light_blue_wool"));
        assertEquals("chair_dark_oak", FurnitureVariants.of("chair", "dark_oak_planks"));
    }

    @Test
    void unknownMaterialsGiveTheOriginal() {
        for (String material : List.of("oak_planks", "ebony_planks", "air", "", "_planks", "_wool", "red_carpet", "spruce_wool", "red_planks")) {
            assertEquals("chair", FurnitureVariants.of("chair", material), material);
        }
    }

    @Test
    void everyVariantHasResourcesAndNoneIsRepeated() {
        assertEquals(12, new HashSet<>(FurnitureVariants.WOODS).size());
        assertEquals(16, new HashSet<>(FurnitureVariants.COLORS).size());
        for (String furniture : List.of("chair", "table", "drawer")) {
            FurnitureVariants.WOODS.forEach(wood -> assertExists(furniture + "_" + wood));
        }
        for (String furniture : List.of("sofa", "curtain")) {
            FurnitureVariants.COLORS.forEach(color -> assertExists(furniture + "_" + color));
        }
    }

    private static void assertExists(String block) {
        assertTrue(Files.exists(BLOCKSTATES.resolve(block + ".json")), block);
    }
}
