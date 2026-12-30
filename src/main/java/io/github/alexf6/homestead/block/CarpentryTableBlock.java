package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.CarpentryBoxes;
import io.github.alexf6.homestead.menu.CarpentryMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mesa de carpintería: al usarla abre {@link CarpentryMenu}. Es simétrica, no tiene orientación. */
public class CarpentryTableBlock extends Block {

    private static final Component TITLE = Component.translatable("container.homestead.carpentry");
    private static final VoxelShape SHAPE = buildShape();

    public CarpentryTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, p) ->
                            new CarpentryMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                    TITLE));
        }
        return InteractionResult.SUCCESS;
    }

    private static VoxelShape buildShape() {
        return BlockShapes.of(CarpentryBoxes.ALL, 0);
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
