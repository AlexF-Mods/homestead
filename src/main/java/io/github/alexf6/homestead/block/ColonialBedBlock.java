package io.github.alexf6.homestead.block;

import io.github.alexf6.homestead.core.FurnitureBoxes;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Cama colonial: se comporta como la de vanilla y solo cambia la forma, con cabecero y piecero. */
public class ColonialBedBlock extends BedBlock {

    private static final Map<Direction, VoxelShape> HEAD = BlockShapes.facings(FurnitureBoxes.BED_HEAD);
    private static final Map<Direction, VoxelShape> FOOT = BlockShapes.facings(FurnitureBoxes.BED_FOOT);
    private static final VoxelShape MATTRESS = BlockShapes.of(List.of(FurnitureBoxes.BED_MATTRESS), 0);

    public ColonialBedBlock(Properties properties) {
        super(DyeColor.WHITE, properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(PART) == BedPart.HEAD ? HEAD : FOOT).get(state.getValue(FACING));
    }

    /**
     * Sin cabecero ni piecero: una criatura salta si el bloque que pisa es más alto que sus pies, así que con ellos
     * los aldeanos daban un brinco al acostarse y se despertaban.
     */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return MATTRESS;
    }

    /** Vanilla usa la altura máxima de la forma, que aquí es la del cabecero: se dormiría flotando. */
    @Override
    public OptionalDouble getSleepHeight(BlockState state, Level level, BlockPos pos) {
        return state.is(this) ? OptionalDouble.of(FurnitureBoxes.BED_MATTRESS.maxY() / 16.0) : OptionalDouble.empty();
    }
}
