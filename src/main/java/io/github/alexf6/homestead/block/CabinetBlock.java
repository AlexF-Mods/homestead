package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.block.entity.DrawerBlockEntity;
import io.github.alexf6.homestead.core.BlockBox;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Mueble de un bloque con 27 casillas, como la cómoda: estantería, encimera, armarios de pared, mesita de noche. */
public class CabinetBlock extends DecorBlock implements EntityBlock {

    public CabinetBlock(Properties properties, List<BlockBox> boxes) {
        super(properties, boxes);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DrawerBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DrawerBlockEntity storage) {
            player.openMenu(storage);
        }
        return InteractionResult.SUCCESS;
    }
}
