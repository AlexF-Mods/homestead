package io.github.alexf6.homestead.client;

import io.github.alexf6.homestead.core.CarpentryCatalog;
import io.github.alexf6.homestead.core.CarpentryCatalog.Entry;
import io.github.alexf6.homestead.menu.CarpentryMenu;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Pantalla de la mesa de carpintería. Se dibuja con rectángulos, sin textura propia: la lista de muebles
 * sale de {@link CarpentryMenu#availableEntries()} y un clic solo manda al servidor el índice elegido.
 */
public class CarpentryScreen extends AbstractContainerScreen<CarpentryMenu> {

    private static final int COLUMNS = 4;
    private static final int LIST_X = 52;
    private static final int LIST_Y = 14;
    private static final int CELL_W = 16;
    private static final int CELL_H = 18;
    private static final int MAX_VISIBLE = 12;

    private static final int PANEL = 0xFFC6C6C6;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int DARK = 0xFF555555;
    private static final int SLOT_BG = 0xFF8B8B8B;
    private static final int SELECTED = 0xFF8FB5E0;
    private static final int HOVER = 0xFFDDDDDD;

    /** Muebles que se muestran; se refresca una vez por tick, no en cada fotograma. */
    private List<Integer> visible = List.of();

    public CarpentryScreen(CarpentryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        List<Integer> available = menu.availableEntries();
        visible = available.size() > MAX_VISIBLE ? List.copyOf(available.subList(0, MAX_VISIBLE)) : available;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, DARK);
        graphics.fill(x, y, x + imageWidth - 1, y + imageHeight - 1, LIGHT);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, PANEL);

        for (Slot slot : menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, DARK);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 17, y + slot.y + 17, SLOT_BG);
        }

        List<Integer> available = visible;
        for (int i = 0; i < available.size(); i++) {
            int cx = x + LIST_X + (i % COLUMNS) * CELL_W;
            int cy = y + LIST_Y + (i / COLUMNS) * CELL_H;
            int index = available.get(i);
            int color = index == menu.selectedIndex() ? SELECTED
                    : isHovering(LIST_X + (i % COLUMNS) * CELL_W, LIST_Y + (i / COLUMNS) * CELL_H, CELL_W, CELL_H,
                            mouseX, mouseY) ? HOVER : SLOT_BG;
            graphics.fill(cx, cy, cx + CELL_W, cy + CELL_H, color);
            graphics.item(menu.stackFor(index), cx, cy + 1);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        List<Integer> available = visible;
        for (int i = 0; i < available.size(); i++) {
            if (isHovering(LIST_X + (i % COLUMNS) * CELL_W, LIST_Y + (i / COLUMNS) * CELL_H, CELL_W, CELL_H,
                    mouseX, mouseY)) {
                Entry entry = CarpentryCatalog.ENTRIES.get(available.get(i));
                ItemStack stack = menu.stackFor(available.get(i));
                Component material = Component.translatable(
                        "container.homestead.carpentry.material." + entry.material().name().toLowerCase(Locale.ROOT));
                graphics.setComponentTooltipForNextFrame(font, List.of(
                        stack.getHoverName(),
                        Component.translatable("container.homestead.carpentry.cost", entry.cost(), material)),
                        mouseX, mouseY);
                return;
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            List<Integer> available = visible;
            for (int i = 0; i < available.size(); i++) {
                if (isHovering(LIST_X + (i % COLUMNS) * CELL_W, LIST_Y + (i / COLUMNS) * CELL_H, CELL_W, CELL_H,
                        event.x(), event.y())) {
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, available.get(i));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
