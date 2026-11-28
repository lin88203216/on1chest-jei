package com.lin88203216.on1chestjei;

import com.imoonday.on1chest.init.ModScreens;
import com.imoonday.on1chest.screen.StorageProcessorScreenHandler;
import com.imoonday.on1chest.screen.client.StorageProcessorScreen;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lets JEI's "+" fill the storage processor's 3x3 grid straight from the connected storage network.
 *
 * <p>The transfer has to happen on the server: the client menu is only a mirror and has no access
 * to the storage accessor. The mod already ships a client -&gt; server message for this
 * ({@code StorageProcessorScreenHandler#receive}), so we build the same tag it expects and hand it
 * to {@code sendMessage} instead of touching the container directly.
 *
 * <p>Tag layout (mirrors the mod's own REI/EMI transfer handlers):
 * <ul>
 *   <li>"i" - list, one entry per non-empty grid slot:</li>
 *   <li>"s" byte slot index (0-8), "l" byte number of candidates, "i0".."iN" ItemStack tags</li>
 *   <li>"m" - boolean, clear the grid before filling</li>
 * </ul>
 */
public class StorageProcessorTransferHandler implements IUniversalRecipeTransferHandler<StorageProcessorScreenHandler> {

    private static final int CRAFT_GRID_SIZE = 9;
    private static final int MAX_CANDIDATES_PER_SLOT = 64;

    @Override
    public Class<? extends StorageProcessorScreenHandler> getContainerClass() {
        return StorageProcessorScreenHandler.class;
    }

    @Override
    public Optional<MenuType<StorageProcessorScreenHandler>> getMenuType() {
        return Optional.of(ModScreens.STORAGE_PROCESSOR_SCREEN_HANDLER);
    }

    @Override
    public IRecipeTransferError transferRecipe(StorageProcessorScreenHandler container, Object recipe,
                                               IRecipeSlotsView slotsView, Player player,
                                               boolean maxTransfer, boolean doTransfer) {
        List<IRecipeSlotView> inputs = slotsView.getSlotViews(RecipeIngredientRole.INPUT);
        if (inputs.isEmpty()) {
            return null;
        }

        ListTag slots = new ListTag();
        int slotsUsed = Math.min(CRAFT_GRID_SIZE, inputs.size());
        for (int i = 0; i < slotsUsed; i++) {
            List<ItemStack> candidates = new ArrayList<>();
            inputs.get(i).getItemStacks()
                    .filter(stack -> !stack.isEmpty())
                    .limit(MAX_CANDIDATES_PER_SLOT)
                    .forEach(stack -> candidates.add(stack.copy()));
            if (candidates.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putByte("s", (byte) i);
            entry.putByte("l", (byte) candidates.size());
            for (int j = 0; j < candidates.size(); j++) {
                entry.put("i" + j, candidates.get(j).save(new CompoundTag()));
            }
            slots.add(entry);
        }

        if (doTransfer && !slots.isEmpty()) {
            CompoundTag tag = new CompoundTag();
            tag.put("i", slots);
            tag.putBoolean("m", false);
            // Shift-click fills the grid and keeps it filled: the block recrafts from the storage
            // network until the ingredients run out, instead of stopping after one result.
            tag.putBoolean("c", maxTransfer || StorageProcessorScreen.continuousCrafting);
            container.sendMessage(tag);
        }
        return null;
    }
}
