package io.github.alexf6.homestead;

import io.github.alexf6.homestead.mixin.PoiTypesInvoker;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;

/** Hace que los aldeanos reclamen la cama colonial como casa, igual que las de vanilla: por su cabecera. */
final class VillagerBeds {

    private VillagerBeds() {
    }

    static void init() {
        PoiTypesInvoker.homestead$registerBlockStates(
                BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOrThrow(PoiTypes.HOME),
                ModBlocks.CAMA_COLONIAL.getStateDefinition().getPossibleStates().stream()
                        .filter(state -> state.getValue(BedBlock.PART) == BedPart.HEAD)
                        .collect(Collectors.toSet()));
    }
}
