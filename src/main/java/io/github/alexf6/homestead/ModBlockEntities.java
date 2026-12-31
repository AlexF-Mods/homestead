package io.github.alexf6.homestead;

import io.github.alexf6.homestead.block.entity.DrawerBlockEntity;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Tipos de entidad de bloque del mod. Se registran después de los bloques que los usan. */
public final class ModBlockEntities {

    public static final BlockEntityType<DrawerBlockEntity> DRAWER =
            register("drawer", new BlockEntityType<>(DrawerBlockEntity::new, drawers()));

    private ModBlockEntities() {
    }

    private static Set<Block> drawers() {
        Set<Block> drawers = new HashSet<>(ModBlocks.DRAWER_VARIANTS);
        drawers.addAll(List.of(ModBlocks.DRAWER, ModBlocks.ARMARIO, ModBlocks.NEVERA));
        drawers.addAll(RoomBlocks.CABINETS);
        return drawers;
    }

    /** Fuerza la carga de la clase, y con ella los registros, desde {@code onInitialize}. */
    public static void init() {
    }

    private static <T extends BlockEntityType<?>> T register(String id, T type) {
        ResourceKey<BlockEntityType<?>> key = ResourceKey.create(
                Registries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath(Homestead.MOD_ID, id));
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, type);
    }
}
