package dev.byrichard.mc;

import dev.byrichard.mc.blocks.ModBlocks;
import dev.byrichard.mc.sceen.ModScreenHandlers;

public class CommonClass {

    public static void init() {
        ModBlocks.initialize();
        ModScreenHandlers.initialize();
    }
}
