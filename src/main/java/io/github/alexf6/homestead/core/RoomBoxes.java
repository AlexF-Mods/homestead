package io.github.alexf6.homestead.core;

import java.util.List;

/**
 * Cajas de colisión (0..16) de los muebles por habitación, con el frente al norte y la pared al sur. Son más simples
 * que sus modelos, que salen de {@code tools/build_rooms.py}.
 * <p>
 * Zero {@code net.minecraft} dependencies.
 */
public final class RoomBoxes {

    /** Mitades de la bañera con la cabecera al norte: el fondo y las paredes, para poder entrar en ella. */
    public static final List<BlockBox> BATHTUB_HEAD = List.of(new BlockBox(0, 0, 0, 16, 3, 16),
            new BlockBox(0, 3, 0, 16, 11, 2), new BlockBox(0, 3, 2, 2, 11, 16), new BlockBox(14, 3, 2, 16, 11, 16));
    public static final List<BlockBox> BATHTUB_FOOT = List.of(new BlockBox(0, 0, 0, 16, 3, 16),
            new BlockBox(0, 3, 14, 16, 11, 16), new BlockBox(0, 3, 0, 2, 11, 14), new BlockBox(14, 3, 0, 16, 11, 14));
    public static final List<BlockBox> TOILET = List.of(new BlockBox(3, 0, 2, 13, 8, 12), new BlockBox(2, 0, 12, 14, 15, 16));
    public static final List<BlockBox> WASHBASIN = List.of(new BlockBox(5, 0, 7, 11, 10, 13), new BlockBox(1, 10, 3, 15, 14, 16));
    public static final List<BlockBox> SHOWER_HEAD = List.of(new BlockBox(6, 0, 13, 10, 14, 16), new BlockBox(5, 11, 4, 11, 14, 13));
    public static final List<BlockBox> SHOWER_TRAY = List.of(new BlockBox(0, 0, 0, 16, 2, 16));
    public static final List<BlockBox> SHOWER_SCREEN = List.of(new BlockBox(0, 0, 14, 16, 16, 16));
    /** Espejo, cuadros y lo que va pegado a la pared. */
    public static final List<BlockBox> FLAT = List.of(new BlockBox(1, 1, 15, 15, 15, 16));
    public static final List<BlockBox> TOWEL_RAIL = List.of(new BlockBox(1, 2, 12, 15, 14, 16));
    public static final List<BlockBox> MAT = List.of(new BlockBox(1, 0, 3, 15, 1, 13));
    public static final List<BlockBox> WALL_CABINET = List.of(new BlockBox(0, 1, 8, 16, 16, 16));

    public static final List<BlockBox> COFFEE_TABLE = List.of(new BlockBox(0, 5, 2, 16, 7, 14), new BlockBox(1, 0, 3, 15, 5, 13));
    public static final List<BlockBox> SHELF = List.of(new BlockBox(0, 0, 5, 16, 16, 16));
    public static final List<BlockBox> TV_UNIT = List.of(new BlockBox(0, 0, 2, 16, 9, 16));
    public static final List<BlockBox> FLAT_TV = List.of(new BlockBox(0, 2, 13, 16, 13, 16));
    public static final List<BlockBox> FLOOR_LAMP_LOWER = List.of(new BlockBox(4, 0, 4, 12, 1, 12), new BlockBox(7, 1, 7, 9, 16, 9));
    public static final List<BlockBox> FLOOR_LAMP_UPPER = List.of(new BlockBox(7, 0, 7, 9, 5, 9), new BlockBox(3, 5, 3, 13, 14, 13));
    public static final List<BlockBox> POTTED_PLANT = List.of(new BlockBox(4, 0, 4, 12, 7, 12));
    public static final List<BlockBox> FIREPLACE = List.of(new BlockBox(0, 0, 4, 16, 16, 16), new BlockBox(0, 0, 0, 16, 2, 4));

    public static final List<BlockBox> COUNTER = List.of(new BlockBox(0, 0, 1, 16, 16, 16));
    public static final List<BlockBox> HOOD = List.of(new BlockBox(0, 0, 3, 16, 5, 16), new BlockBox(4, 5, 8, 12, 16, 16));
    public static final List<BlockBox> STOOL = List.of(new BlockBox(4, 10, 4, 12, 12, 12), new BlockBox(5, 0, 5, 11, 10, 11));
    public static final List<BlockBox> NIGHTSTAND = List.of(new BlockBox(2, 0, 3, 14, 11, 16));
    public static final List<BlockBox> DESK = List.of(new BlockBox(0, 14, 1, 16, 16, 16), new BlockBox(1, 0, 2, 15, 14, 16));
    public static final List<BlockBox> CEILING_LAMP = List.of(new BlockBox(3, 4, 3, 13, 10, 13), new BlockBox(7, 10, 7, 9, 16, 9));
    public static final List<BlockBox> WALL_LAMP = List.of(new BlockBox(5, 4, 9, 11, 13, 16));

    public static final List<BlockBox> BENCH = List.of(new BlockBox(0, 0, 3, 16, 8, 14), new BlockBox(0, 8, 12, 16, 16, 14));
    public static final List<BlockBox> BIN = List.of(new BlockBox(3, 0, 3, 13, 15, 13));

    private RoomBoxes() {
    }
}
