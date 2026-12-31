package io.github.alexf6.homestead.mixin;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Vanilla fija la lista de camas de los aldeanos antes de que carguen los mods; esto permite añadirle estados. */
@Mixin(PoiTypes.class)
public interface PoiTypesInvoker {

    @Invoker("registerBlockStates")
    static void homestead$registerBlockStates(Holder<PoiType> type, Set<BlockState> states) {
        throw new AssertionError();
    }
}
