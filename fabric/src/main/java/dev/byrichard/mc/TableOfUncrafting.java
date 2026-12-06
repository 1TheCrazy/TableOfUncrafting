package dev.byrichard.mc;

import net.fabricmc.api.ModInitializer;
import dev.byrichard.mc.blocks.ModBlocks;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.item.CreativeModeTabs;

public class TableOfUncrafting implements ModInitializer {

    @Override
    public void onInitialize() {

        CommonClass.init();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> entries.accept(ModBlocks.TABLE_OF_UNCRAFTING.get()));
    }
}
