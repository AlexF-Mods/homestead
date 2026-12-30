package io.github.alexf6.homestead.menu;

import io.github.alexf6.homestead.ModBlocks;
import io.github.alexf6.homestead.ModMenus;
import io.github.alexf6.homestead.core.CarpentryCatalog;
import io.github.alexf6.homestead.core.CarpentryCatalog.Entry;
import io.github.alexf6.homestead.core.CarpentryCatalog.Material;
import io.github.alexf6.homestead.core.FurnitureVariants;
import io.github.alexf6.homestead.Homestead;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Menú de la mesa de carpintería: una casilla de entrada (tablones o lana), una de resultado y la lista
 * de muebles que se pueden fabricar con lo que haya en la entrada.
 * <p>
 * Qué se ofrece y cuánto cuesta lo decide {@link CarpentryCatalog}. El servidor revisa cada clic en un
 * botón ({@link #clickMenuButton}) contra lo que hay en la entrada: el índice que manda el cliente no se
 * da por bueno.
 */
public class CarpentryMenu extends AbstractContainerMenu {

    public static final int INPUT_SLOT = 0;
    public static final int RESULT_SLOT = 1;
    private static final int INVENTORY_START = 2;
    private static final int HOTBAR_START = INVENTORY_START + 27;
    private static final int INVENTORY_END = HOTBAR_START + 9;

    /** Tope de fabricaciones por clic con mayús; una pila de entrada nunca da más de esto. */
    private static final int MAX_QUICK_CRAFTS = 64;

    private final ContainerLevelAccess access;
    private final DataSlot selected = DataSlot.standalone();
    private final Container input = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            slotsChanged(this);
        }
    };
    private final Container result = new SimpleContainer(1);
    /** Muebles que salen del material de {@link #stacksFor}; se rehacen solo cuando cambia. */
    private List<ItemStack> stacks = List.of();
    private Item stacksFor;
    private final Slot resultSlot;

    public CarpentryMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public CarpentryMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.CARPENTRY, containerId);
        this.access = access;

        addSlot(new Slot(input, 0, 20, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return materialOf(stack) != null;
            }
        });
        resultSlot = addSlot(new Slot(result, 0, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                consumeCost();
                super.onTake(player, stack);
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlot(selected);
        selected.set(-1);
    }

    /** Qué material hay en la entrada, o {@code null} si está vacía o no sirve. */
    public Material inputMaterial() {
        return materialOf(input.getItem(0));
    }

    /** Índices de {@link CarpentryCatalog#ENTRIES} que se pueden fabricar con lo que hay en la entrada. */
    public List<Integer> availableEntries() {
        return CarpentryCatalog.availableIndices(inputMaterial(), input.getItem(0).getCount());
    }

    /** Índice elegido, o {@code -1} si no hay ninguno. */
    public int selectedIndex() {
        return selected.get();
    }

    /** El mueble de esa entrada, en la madera o el color de lo que hay en la entrada; no se debe modificar. */
    public ItemStack stackFor(int index) {
        Item material = input.getItem(0).getItem();
        if (material != stacksFor) {
            stacksFor = material;
            stacks = CarpentryCatalog.ENTRIES.stream().map(entry -> stackOf(entry, material)).toList();
        }
        return stacks.get(index);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        // el doble clic recoge pilas iguales al cursor: no debe fabricar ni gastar material
        return slot != resultSlot && super.canTakeItemForPickAll(stack, slot);
    }

    /** El mueble de esa entrada hecho con ese material. */
    public static ItemStack stackOf(Entry entry, Item material) {
        Identifier id = BuiltInRegistries.ITEM.getKey(material);
        String variant = entry.varies() && id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)
                ? FurnitureVariants.of(entry.id(), id.getPath()) : entry.id();
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(Homestead.MOD_ID, variant)));
    }

    private static Material materialOf(ItemStack stack) {
        if (stack.is(ItemTags.PLANKS)) {
            return Material.PLANKS;
        }
        if (stack.is(ItemTags.WOOL)) {
            return Material.WOOL;
        }
        return null;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!CarpentryCatalog.canCraft(id, inputMaterial(), input.getItem(0).getCount())) {
            return false;
        }
        selected.set(id);
        updateResult();
        return true;
    }

    @Override
    public void slotsChanged(Container container) {
        if (container == input) {
            updateResult();
        }
    }

    private void updateResult() {
        ItemStack in = input.getItem(0);
        int index = selected.get();
        if (CarpentryCatalog.canCraft(index, materialOf(in), in.getCount())) {
            result.setItem(0, stackOf(CarpentryCatalog.ENTRIES.get(index), in.getItem()));
        } else {
            selected.set(-1);
            result.setItem(0, ItemStack.EMPTY);
        }
        broadcastChanges();
    }

    private void consumeCost() {
        ItemStack in = input.getItem(0);
        int index = selected.get();
        if (CarpentryCatalog.canCraft(index, materialOf(in), in.getCount())) {
            in.shrink(CarpentryCatalog.ENTRIES.get(index).cost());
        }
        input.setChanged();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        if (index == RESULT_SLOT) {
            craftIntoInventory();
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index == INPUT_SLOT) {
            moved = moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true);
        } else if (materialOf(stack) != null) {
            moved = moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false);
        } else if (index < HOTBAR_START) {
            moved = moveItemStackTo(stack, HOTBAR_START, INVENTORY_END, false);
        } else {
            moved = moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    /** Fabrica con mayús hasta agotar el material o llenar el inventario. */
    private void craftIntoInventory() {
        for (int i = 0; i < MAX_QUICK_CRAFTS; i++) {
            ItemStack out = result.getItem(0);
            if (out.isEmpty()) {
                return;
            }
            ItemStack toMove = out.copy();
            if (!moveItemStackTo(toMove, INVENTORY_START, INVENTORY_END, true) || !toMove.isEmpty()) {
                return;
            }
            consumeCost();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.CARPENTRY_TABLE);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        result.removeItemNoUpdate(0);
        access.execute((level, pos) -> clearContainer(player, input));
    }
}
