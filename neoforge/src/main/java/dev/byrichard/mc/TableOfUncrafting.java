package dev.byrichard.mc;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import dev.byrichard.mc.blocks.ModBlocks;
import dev.byrichard.mc.platform.Services;
import dev.byrichard.mc.platform.NeoForgePlatformHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(Constants.MOD_ID)
public class TableOfUncrafting {

    public TableOfUncrafting(IEventBus eventBus) {

        CommonClass.init();
        ((NeoForgePlatformHelper)Services.PLATFORM).register(eventBus);
        eventBus.addListener(this::addCreative);

    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.TABLE_OF_UNCRAFTING.get());
        }
    }
}
