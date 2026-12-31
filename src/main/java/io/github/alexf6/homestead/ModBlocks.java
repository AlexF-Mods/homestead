package io.github.alexf6.homestead;

import io.github.alexf6.homestead.block.CarpentryTableBlock;
import io.github.alexf6.homestead.block.ChairBlock;
import io.github.alexf6.homestead.block.ColonialBedBlock;
import io.github.alexf6.homestead.block.CurtainBlock;
import io.github.alexf6.homestead.block.DrawerBlock;
import io.github.alexf6.homestead.block.HammockBlock;
import io.github.alexf6.homestead.block.RimaxChairBlock;
import io.github.alexf6.homestead.block.RockingChairBlock;
import io.github.alexf6.homestead.block.SofaBlock;
import io.github.alexf6.homestead.block.SwitchableBlock;
import io.github.alexf6.homestead.block.TableBlock;
import io.github.alexf6.homestead.block.TallCabinetBlock;
import io.github.alexf6.homestead.core.FurnitureBoxes;
import io.github.alexf6.homestead.core.FurnitureVariants;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Bloques e ítems de bloque del mod. Primero el bloque y después su ítem. */
public final class ModBlocks {

    public static final Block CHAIR = registerBlock("chair", new ChairBlock(
            properties("chair").mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final Item CHAIR_ITEM = registerBlockItem("chair", CHAIR);
    public static final Block TABLE = registerBlock("table", new TableBlock(
            properties("table").mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final Item TABLE_ITEM = registerBlockItem("table", TABLE);
    public static final Block SOFA = registerBlock("sofa", new SofaBlock(
            properties("sofa").mapColor(MapColor.COLOR_RED).strength(1.5F, 3.0F).sound(SoundType.WOOL).noOcclusion()));
    public static final Item SOFA_ITEM = registerBlockItem("sofa", SOFA);
    public static final Block DRAWER = registerBlock("drawer", new DrawerBlock(
            properties("drawer").mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final Item DRAWER_ITEM = registerBlockItem("drawer", DRAWER);
    public static final Block CURTAIN = registerBlock("curtain", new CurtainBlock(
            properties("curtain").mapColor(MapColor.COLOR_BLUE).strength(0.5F).sound(SoundType.WOOL)
                    .noOcclusion().noCollision()));
    public static final Item CURTAIN_ITEM = registerBlockItem("curtain", CURTAIN);
    public static final Block CARPENTRY_TABLE = registerBlock("carpentry_table", new CarpentryTableBlock(
            properties("carpentry_table").mapColor(MapColor.WOOD).strength(2.5F, 3.0F).sound(SoundType.WOOD)
                    .noOcclusion()));
    public static final Item CARPENTRY_TABLE_ITEM = registerBlockItem("carpentry_table", CARPENTRY_TABLE);

    public static final Block SILLA_RIMAX_BLANCA = registerBlock("silla_rimax_blanca",
            new RimaxChairBlock(rimaxProperties("silla_rimax_blanca", MapColor.SNOW)));
    public static final Item SILLA_RIMAX_BLANCA_ITEM = registerBlockItem("silla_rimax_blanca", SILLA_RIMAX_BLANCA);
    public static final Block SILLA_RIMAX_ROJA = registerBlock("silla_rimax_roja",
            new RimaxChairBlock(rimaxProperties("silla_rimax_roja", MapColor.COLOR_RED)));
    public static final Item SILLA_RIMAX_ROJA_ITEM = registerBlockItem("silla_rimax_roja", SILLA_RIMAX_ROJA);
    public static final Block SILLA_RIMAX_AZUL = registerBlock("silla_rimax_azul",
            new RimaxChairBlock(rimaxProperties("silla_rimax_azul", MapColor.COLOR_BLUE)));
    public static final Item SILLA_RIMAX_AZUL_ITEM = registerBlockItem("silla_rimax_azul", SILLA_RIMAX_AZUL);
    public static final Block HAMACA = registerBlock("hamaca", new HammockBlock(
            properties("hamaca").mapColor(MapColor.COLOR_ORANGE).strength(0.6F).sound(SoundType.WOOL).noOcclusion()
                    .pushReaction(PushReaction.POPPED)));
    public static final Item HAMACA_ITEM = registerBlockItem("hamaca", HAMACA);

    public static final Block MECEDORA = registerBlock("mecedora", new RockingChairBlock(
            properties("mecedora").mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()));
    public static final Item MECEDORA_ITEM = registerBlockItem("mecedora", MECEDORA);
    public static final Block ARMARIO = registerBlock("armario", new TallCabinetBlock(
            properties("armario").mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD).noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE), 6, FurnitureBoxes.WARDROBE_LOWER, FurnitureBoxes.WARDROBE_UPPER));
    public static final Item ARMARIO_ITEM = registerBlockItem("armario", ARMARIO);
    public static final Block NEVERA = registerBlock("nevera", new TallCabinetBlock(
            properties("nevera").mapColor(MapColor.WARPED_WART_BLOCK).strength(2.5F, 4.0F).sound(SoundType.METAL).noOcclusion()
                    .pushReaction(PushReaction.IMMOVEABLE), 3, FurnitureBoxes.FRIDGE_LOWER, FurnitureBoxes.FRIDGE_UPPER));
    public static final Item NEVERA_ITEM = registerBlockItem("nevera", NEVERA);
    public static final Block TELEVISOR = registerBlock("televisor", new SwitchableBlock(
            properties("televisor").mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(SoundType.WOOD).noOcclusion()
                    .lightLevel(state -> state.getValue(SwitchableBlock.LIT) ? 8 : 0), FurnitureBoxes.TELEVISION));
    public static final Item TELEVISOR_ITEM = registerBlockItem("televisor", TELEVISOR);
    public static final Block LAMPARA = registerBlock("lampara", new SwitchableBlock(
            properties("lampara").mapColor(MapColor.SAND).strength(0.8F).sound(SoundType.DECORATED_POT).noOcclusion()
                    .lightLevel(state -> state.getValue(SwitchableBlock.LIT) ? 14 : 0), FurnitureBoxes.LAMP));
    public static final Item LAMPARA_ITEM = registerBlockItem("lampara", LAMPARA);

    /** Rebote y caída amortiguada, como las camas de vanilla. */
    public static final Block CAMA_COLONIAL = registerBlock("cama_colonial", new ColonialBedBlock(
            properties("cama_colonial").mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noOcclusion()
                    .bounceRestitution(0.75F).fallDistanceReduction(0.5F).pushReaction(PushReaction.POPPED)));
    public static final Item CAMA_COLONIAL_ITEM = registerBlockItem("cama_colonial", CAMA_COLONIAL);

    private static final List<Item> VARIANT_ITEMS = new ArrayList<>();

    /** Un mueble por madera y por color; el original de cada uno conserva su id de siempre. */
    public static final List<Block> CHAIR_VARIANTS = variants("chair", FurnitureVariants.WOODS, "_planks", CHAIR, ChairBlock::new);
    public static final List<Block> TABLE_VARIANTS = variants("table", FurnitureVariants.WOODS, "_planks", TABLE, TableBlock::new);
    public static final List<Block> DRAWER_VARIANTS = variants("drawer", FurnitureVariants.WOODS, "_planks", DRAWER, DrawerBlock::new);
    public static final List<Block> SOFA_VARIANTS = variants("sofa", FurnitureVariants.COLORS, "_wool", SOFA, SofaBlock::new);
    public static final List<Block> CURTAIN_VARIANTS = variants("curtain", FurnitureVariants.COLORS, "_wool", CURTAIN, CurtainBlock::new);

    private static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, Homestead.MOD_ID));

    private ModBlocks() {
    }

    /** Fuerza la carga de la clase, y con ella los registros, desde {@code onInitialize}. */
    public static void init() {
        RoomBlocks.init();
        List<Item> rooms = RoomBlocks.ALL.stream()
                .map(block -> registerBlockItem(BuiltInRegistries.BLOCK.getKey(block).getPath(), block)).toList();
        List<Item> originals = List.of(CHAIR_ITEM, TABLE_ITEM, DRAWER_ITEM, SOFA_ITEM, CURTAIN_ITEM, CARPENTRY_TABLE_ITEM,
                SILLA_RIMAX_BLANCA_ITEM, SILLA_RIMAX_ROJA_ITEM, SILLA_RIMAX_AZUL_ITEM, HAMACA_ITEM,
                MECEDORA_ITEM, CAMA_COLONIAL_ITEM, ARMARIO_ITEM, NEVERA_ITEM, TELEVISOR_ITEM, LAMPARA_ITEM);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, FabricCreativeModeTab.builder()
                .icon(() -> new ItemStack(SOFA_ITEM))
                .title(Component.translatable("itemGroup.homestead.homestead"))
                .displayItems((params, output) -> {
                    originals.forEach(output::accept);
                    rooms.forEach(output::accept);
                    VARIANT_ITEMS.forEach(output::accept);
                })
                .build());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> {
                    originals.forEach(tab::accept);
                    rooms.forEach(tab::accept);
                });
    }

    /** Copia las propiedades del original y toma el color de mapa del material de vanilla. */
    private static List<Block> variants(String furniture, List<String> options, String material, Block original,
                                        Function<BlockBehaviour.Properties, Block> factory) {
        return options.stream().map(option -> {
            String id = furniture + "_" + option;
            Block source = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(option + material));
            Block block = registerBlock(id, factory.apply(BlockBehaviour.Properties.ofFullCopy(original)
                    .setId(blockKey(id)).mapColor(source.defaultMapColor())));
            VARIANT_ITEMS.add(registerBlockItem(id, block));
            return block;
        }).toList();
    }

    private static BlockBehaviour.Properties properties(String id) {
        return BlockBehaviour.Properties.of().setId(blockKey(id));
    }

    private static BlockBehaviour.Properties rimaxProperties(String id, MapColor color) {
        return properties(id).mapColor(color).strength(1.0F, 3_600_000.0F).sound(SoundType.BAMBOO_WOOD).noOcclusion();
    }

    static ResourceKey<Block> blockKey(String id) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, id));
    }

    static Block registerBlock(String id, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, blockKey(id), block);
    }

    private static Item registerBlockItem(String id, Block block) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, id));
        return Registry.register(BuiltInRegistries.ITEM, key,
                new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    }
}
