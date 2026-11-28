package com.lin88203216.on1chestjei;

import com.imoonday.on1chest.screen.client.StorageAssessorScreen;
import com.imoonday.on1chest.screen.client.StorageProcessorScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class On1ChestJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = new ResourceLocation("on1chest_jei", "plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addUniversalRecipeTransferHandler(new StorageProcessorTransferHandler());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        StorageTerminalGuiHandler handler = new StorageTerminalGuiHandler();
        registration.addGuiContainerHandler(StorageAssessorScreen.class, handler);
        registration.addGuiContainerHandler(StorageProcessorScreen.class, handler);
    }
}
