package dev.byrichard.mc;

import dev.byrichard.mc.sceen.ModScreenHandlers;
import dev.byrichard.mc.sceen.UncraftingTableScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class TableOfUncraftingClient {

    @SubscribeEvent
    public static void onInitializeClient(RegisterMenuScreensEvent event) {
        Constants.LOG.info("Initializing Client");
        event.register(ModScreenHandlers.UNCRAFTING_SCREEN.get(),
                UncraftingTableScreen::new);
    }
}
