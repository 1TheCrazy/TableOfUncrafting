package dev.byrichard.mc.inventory;

import net.minecraft.world.SimpleContainer;

public class TableOfUncraftingInventory extends SimpleContainer {
    public boolean hasPendingOutput;
    public int inputCount;

    public TableOfUncraftingInventory(int size){
        super(size);
    }
}
