package io.github.alexf6.homestead;

import io.github.alexf6.homestead.block.CarpentryTableBlock;
import io.github.alexf6.homestead.block.ChairBlock;
import io.github.alexf6.homestead.block.CurtainBlock;
import io.github.alexf6.homestead.block.DrawerBlock;
import io.github.alexf6.homestead.block.HammockBlock;
import io.github.alexf6.homestead.block.RimaxChairBlock;
import io.github.alexf6.homestead.block.SofaBlock;
import io.github.alexf6.homestead.block.TableBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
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

    private ModBlocks() {
    }

    /** Fuerza la carga de la clase, y con ella los registros, desde {@code onInitialize}. */
    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> {
                    tab.accept(CHAIR_ITEM);
                    tab.accept(TABLE_ITEM);
                    tab.accept(SOFA_ITEM);
                    tab.accept(DRAWER_ITEM);
                    tab.accept(CURTAIN_ITEM);
                    tab.accept(CARPENTRY_TABLE_ITEM);
                    tab.accept(SILLA_RIMAX_BLANCA_ITEM);
                    tab.accept(SILLA_RIMAX_ROJA_ITEM);
                    tab.accept(SILLA_RIMAX_AZUL_ITEM);
                    tab.accept(HAMACA_ITEM);
                });
    }

    private static BlockBehaviour.Properties properties(String id) {
        return BlockBehaviour.Properties.of().setId(blockKey(id));
    }

    private static BlockBehaviour.Properties rimaxProperties(String id, MapColor color) {
        return properties(id).mapColor(color).strength(1.0F, 3_600_000.0F).sound(SoundType.BAMBOO_WOOD).noOcclusion();
    }

    private static ResourceKey<Block> blockKey(String id) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, id));
    }

    private static Block registerBlock(String id, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, blockKey(id), block);
    }

    private static Item registerBlockItem(String id, Block block) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, id));
        return Registry.register(BuiltInRegistries.ITEM, key,
                new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
    }
}
