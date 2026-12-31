package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Cajas de colisión (0..16) de los muebles sueltos, con el frente al norte; la mecedora, con quien se sienta
 * mirando al norte. Son más simples que sus modelos, que salen de {@code tools/build_furniture.py}.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class FurnitureBoxes {

    public static final List<BlockBox> ROCKING_CHAIR = List.of(
            new BlockBox(2, 0, 2, 14, 9, 13), new BlockBox(2, 9, 11.5, 14, 16, 13));
    public static final List<BlockBox> WARDROBE_LOWER = List.of(new BlockBox(0, 0, 1, 16, 16, 16));
    public static final List<BlockBox> WARDROBE_UPPER = List.of(
            new BlockBox(0, 0, 1, 16, 14, 16), new BlockBox(0, 14, 0, 16, 16, 16));
    public static final List<BlockBox> FRIDGE_LOWER = List.of(new BlockBox(1, 0, 1, 15, 16, 16));
    public static final List<BlockBox> FRIDGE_UPPER = List.of(new BlockBox(1, 0, 1, 15, 15, 16));
    public static final List<BlockBox> TELEVISION = List.of(new BlockBox(1, 0, 4, 15, 14, 15));
    public static final List<BlockBox> LAMP = List.of(new BlockBox(5, 0, 5, 11, 7, 11), new BlockBox(3, 7, 3, 13, 15, 13));

    /** Colchón de la cama colonial: lo único sólido, y donde se acuesta quien duerme. */
    public static final BlockBox BED_MATTRESS = new BlockBox(0, 3, 0, 16, 8, 16);
    /** Contorno de las mitades de la cama con la cabecera al norte. */
    public static final List<BlockBox> BED_HEAD = List.of(
            BED_MATTRESS, new BlockBox(0, 0, 0, 16, 16, 2.5));
    public static final List<BlockBox> BED_FOOT = List.of(
            BED_MATTRESS, new BlockBox(0, 0, 13.5, 16, 11, 16));

    private FurnitureBoxes() {
    }
}
