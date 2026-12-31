package io.github.alexf6.homestead;

import io.github.alexf6.homestead.block.BathtubBlock;
import io.github.alexf6.homestead.block.CabinetBlock;
import io.github.alexf6.homestead.block.DecorBlock;
import io.github.alexf6.homestead.block.FireplaceBlock;
import io.github.alexf6.homestead.block.FloorLampBlock;
import io.github.alexf6.homestead.block.SeatBlock;
import io.github.alexf6.homestead.block.ShowerBlock;
import io.github.alexf6.homestead.block.SwitchableBlock;
import io.github.alexf6.homestead.block.TapBlock;
import io.github.alexf6.homestead.block.ToiletBlock;
import io.github.alexf6.homestead.core.RoomBoxes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

/**
 * Muebles por habitación: baño, salón, cocina, dormitorio, luces y calle. Añadir uno es añadir una línea aquí y su
 * modelo en {@code tools/build_rooms.py}.
 */
public final class RoomBlocks {

    /** Todos, en el orden del inventario creativo. */
    static final List<Block> ALL = new ArrayList<>();
    /** Los que guardan objetos. */
    static final List<Block> CABINETS = new ArrayList<>();

    // Baño
    public static final Block BANERA = add("banera", porcelain().pushReaction(PushReaction.IMMOVEABLE), BathtubBlock::new);
    public static final Block INODORO = add("inodoro", porcelain(), p -> new ToiletBlock(p, RoomBoxes.TOILET, 0.35));
    public static final Block LAVABO = add("lavabo", porcelain(), p -> new TapBlock(p, RoomBoxes.WASHBASIN, new Vec3(8, 15.5, 9)));
    public static final Block DUCHA = add("ducha", metal(), p -> new ShowerBlock(p, RoomBoxes.SHOWER_HEAD, new Vec3(8, 10.5, 7)));
    public static final Block PLATO_DUCHA = add("plato_ducha", porcelain(), p -> new DecorBlock(p, RoomBoxes.SHOWER_TRAY));
    public static final Block MAMPARA_DUCHA = add("mampara_ducha", glass(), p -> new DecorBlock(p, RoomBoxes.SHOWER_SCREEN));
    public static final Block ESPEJO = add("espejo", glass(), p -> new DecorBlock(p, RoomBoxes.FLAT));
    public static final Block TOALLERO = add("toallero", metal(), p -> new DecorBlock(p, RoomBoxes.TOWEL_RAIL));
    public static final Block ALFOMBRA_BANO = add("alfombra_bano", cloth(), p -> new DecorBlock(p, RoomBoxes.MAT));
    public static final Block ARMARIO_BANO = cabinet("armario_bano", wood(), p -> new CabinetBlock(p, RoomBoxes.WALL_CABINET));

    // Salón
    public static final Block MESA_CENTRO = add("mesa_centro", wood(), p -> new DecorBlock(p, RoomBoxes.COFFEE_TABLE));
    public static final Block ESTANTERIA = cabinet("estanteria", wood(), p -> new CabinetBlock(p, RoomBoxes.SHELF));
    public static final Block MUEBLE_TV = cabinet("mueble_tv", wood(), p -> new CabinetBlock(p, RoomBoxes.TV_UNIT));
    public static final Block TELEVISOR_PLANO = add("televisor_plano", lit(metal(), 9), p -> new SwitchableBlock(p, RoomBoxes.FLAT_TV));
    public static final Block LAMPARA_PIE = add("lampara_pie", metal().pushReaction(PushReaction.IMMOVEABLE).lightLevel(state ->
                    state.getValue(SwitchableBlock.LIT) && state.getValue(FloorLampBlock.HALF) == DoubleBlockHalf.UPPER ? 15 : 0),
            p -> new FloorLampBlock(p, RoomBoxes.FLOOR_LAMP_LOWER, RoomBoxes.FLOOR_LAMP_UPPER));
    public static final Block CUADRO_PAISAJE = add("cuadro_paisaje", wood(), p -> new DecorBlock(p, RoomBoxes.FLAT));
    public static final Block CUADRO_ABSTRACTO = add("cuadro_abstracto", wood(), p -> new DecorBlock(p, RoomBoxes.FLAT));
    public static final Block PLANTA_INTERIOR = add("planta_interior", porcelain().strength(0.6F), p -> new DecorBlock(p, RoomBoxes.POTTED_PLANT));
    public static final Block CHIMENEA = add("chimenea", lit(stone(), 14), p -> new FireplaceBlock(p, RoomBoxes.FIREPLACE));

    // Cocina
    public static final Block ENCIMERA = cabinet("encimera", wood(), p -> new CabinetBlock(p, RoomBoxes.COUNTER));
    public static final Block FREGADERO = add("fregadero", wood(), p -> new TapBlock(p, RoomBoxes.COUNTER, new Vec3(8, 19.5, 8)));
    public static final Block COCINA = add("cocina", metal().lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 13 : 0),
            SmokerBlock::new);
    public static final Block CAMPANA_EXTRACTORA = add("campana_extractora", lit(metal(), 12), p -> new SwitchableBlock(p, RoomBoxes.HOOD));
    public static final Block ARMARIO_COCINA = cabinet("armario_cocina", wood(), p -> new CabinetBlock(p, RoomBoxes.WALL_CABINET));
    public static final Block TABURETE = add("taburete", wood(), p -> new SeatBlock(p, RoomBoxes.STOOL, 0.6));

    // Dormitorio y estudio
    public static final Block MESITA_NOCHE = cabinet("mesita_noche", wood(), p -> new CabinetBlock(p, RoomBoxes.NIGHTSTAND));
    public static final Block ESCRITORIO = cabinet("escritorio", wood(), p -> new CabinetBlock(p, RoomBoxes.DESK));

    // Luces
    public static final Block LAMPARA_TECHO = add("lampara_techo", lit(metal(), 15), p -> new SwitchableBlock(p, RoomBoxes.CEILING_LAMP));
    public static final Block APLIQUE = add("aplique", lit(metal(), 13), p -> new SwitchableBlock(p, RoomBoxes.WALL_LAMP));

    // Calle y parque
    public static final Block BANCO_PARQUE = add("banco_parque", wood(), p -> new SeatBlock(p, RoomBoxes.BENCH, 0.35));
    public static final Block PAPELERA = cabinet("papelera", metal(), p -> new CabinetBlock(p, RoomBoxes.BIN));

    private RoomBlocks() {
    }

    /** La cocina usa el ahumador de vanilla, que solo admite los bloques que conoce. */
    static void init() {
        BlockEntityTypes.SMOKER.addValidBlock(COCINA);
    }

    private static Block add(String id, Properties properties, Function<Properties, Block> factory) {
        Block block = ModBlocks.registerBlock(id, factory.apply(properties.setId(ModBlocks.blockKey(id)).noOcclusion()));
        ALL.add(block);
        return block;
    }

    private static Block cabinet(String id, Properties properties, Function<Properties, Block> factory) {
        Block block = add(id, properties, factory);
        CABINETS.add(block);
        return block;
    }

    private static Properties lit(Properties properties, int light) {
        return properties.lightLevel(state -> state.getValue(SwitchableBlock.LIT) ? light : 0);
    }

    private static Properties porcelain() {
        return Properties.of().mapColor(MapColor.SNOW).strength(1.5F, 3.0F).sound(SoundType.CALCITE);
    }

    private static Properties metal() {
        return Properties.of().mapColor(MapColor.METAL).strength(1.5F, 4.0F).sound(SoundType.METAL);
    }

    private static Properties glass() {
        return Properties.of().mapColor(MapColor.NONE).strength(0.5F).sound(SoundType.GLASS);
    }

    private static Properties cloth() {
        return Properties.of().mapColor(MapColor.WOOL).strength(0.3F).sound(SoundType.WOOL);
    }

    private static Properties wood() {
        return Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD);
    }

    private static Properties stone() {
        return Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(SoundType.STONE);
    }
}
