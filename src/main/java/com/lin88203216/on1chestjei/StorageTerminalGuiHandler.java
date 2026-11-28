package com.lin88203216.on1chestjei;

import com.imoonday.on1chest.screen.StorageAssessorScreenHandler;
import com.imoonday.on1chest.screen.client.StorageAssessorScreen;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.runtime.IClickableIngredient;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Tells JEI what item sits under the mouse inside the storage terminal.
 *
 * <p>The terminal draws its item grid itself instead of using vanilla slots, so JEI has nothing to
 * inspect and its "show recipe / show uses" hotkeys (R and U) do nothing there. Registering this
 * handler gives JEI the item under the cursor, which restores both hotkeys and the ingredient
 * lookups for the storage network screens.
 */
public class StorageTerminalGuiHandler implements IGuiContainerHandler<StorageAssessorScreen> {

    private static final int SLOT_SIZE = 18;
    private static final int ICON_SIZE = 16;

    @Override
    public Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(IClickableIngredientFactory factory,
                                                                             StorageAssessorScreen screen,
                                                                             double mouseX, double mouseY) {
        StorageAssessorScreenHandler menu = screen.getMenu();
        if (menu == null || menu.storageSlotList == null) {
            return Optional.empty();
        }
        double relX = mouseX - screen.leftPos;
        double relY = mouseY - screen.topPos;
        for (StorageAssessorScreenHandler.StorageSlot slot : menu.storageSlotList) {
            if (slot.stack == null) {
                continue;
            }
            if (relX >= slot.x && relX < slot.x + SLOT_SIZE && relY >= slot.y && relY < slot.y + SLOT_SIZE) {
                ItemStack stack = slot.stack.getActualStack();
                if (stack == null || stack.isEmpty()) {
                    return Optional.empty();
                }
                return factory.createBuilder(stack)
                        .buildWithArea(screen.leftPos + slot.x, screen.topPos + slot.y, ICON_SIZE, ICON_SIZE)
                        .map(ingredient -> (IClickableIngredient<?>) ingredient);
            }
        }
        return Optional.empty();
    }
}
