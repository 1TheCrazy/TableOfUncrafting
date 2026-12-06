// TableOfUncraftingClient.java
package dev.byrichard.mc;

import dev.byrichard.mc.sceen.ModScreenHandlers;
import dev.byrichard.mc.sceen.UncraftingTableScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.MenuScreens;

@Environment(EnvType.CLIENT)
public final class TableOfUncraftingClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Constants.LOG.info("Initializing Client");
        MenuScreens.register(ModScreenHandlers.UNCRAFTING_SCREEN.get(),
                UncraftingTableScreen::new);
    }
}
