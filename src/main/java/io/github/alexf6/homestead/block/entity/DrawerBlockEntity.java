package io.github.alexf6.homestead.block.entity;

import io.github.alexf6.homestead.ModBlockEntities;
import io.github.alexf6.homestead.block.DrawerBlock;
import io.github.alexf6.homestead.block.TallCabinetBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Inventario de la cómoda y de los demás muebles que guardan: tres filas de nueve casillas (el tamaño es fijo, no hay nada que acotar).
 * Usa la pantalla del baúl de vanilla, así que no necesita código de cliente. Al romperse suelta su
 * contenido {@code BlockEntity.preRemoveSideEffects}, que ya lo hace para cualquier contenedor.
 */
public class DrawerBlockEntity extends BaseContainerBlockEntity {

    private static final int DRAWER_ROWS = 3;
    private static final int COLUMNS = 9;

    private final int rows;
    private NonNullList<ItemStack> items;

    public DrawerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRAWER, pos, state);
        this.rows = state.getBlock() instanceof TallCabinetBlock cabinet ? cabinet.rows() : DRAWER_ROWS;
        this.items = NonNullList.withSize(rows * COLUMNS, ItemStack.EMPTY);
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock() instanceof DrawerBlock
                ? Component.translatable("container.homestead.drawer") : getBlockState().getBlock().getName();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return rows * COLUMNS;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return rows > DRAWER_ROWS ? ChestMenu.sixRows(containerId, inventory, this) : ChestMenu.threeRows(containerId, inventory, this);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(rows * COLUMNS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }
}
