package dev.byrichard.mc.sceen;

import dev.byrichard.mc.inventory.TableOfUncraftingInputSlot;
import dev.byrichard.mc.inventory.TableOfUncraftingInventory;
import dev.byrichard.mc.inventory.TableOfUncraftingOutputSlot;
import dev.byrichard.mc.blocks.ModBlocks;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;


public class UncraftingTableScreenHandler extends AbstractContainerMenu {

    private final TableOfUncraftingInventory input = new TableOfUncraftingInventory(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            UncraftingTableScreenHandler.this.slotsChanged(this);
        }
    };
    private final TableOfUncraftingInventory result = new TableOfUncraftingInventory(9);
    private final Level world;
    private final ContainerLevelAccess ctx;

    public UncraftingTableScreenHandler(int syncId, Inventory playerInv, ContainerLevelAccess context) {
        super(ModScreenHandlers.UNCRAFTING_SCREEN.get(), syncId);
        this.world = playerInv.player.level();
        this.ctx = context;

        /* ----- input slot ----- */
        // slot‑index 0
        this.addSlot(new TableOfUncraftingInputSlot(input, result, 0, 48, 35, playerInv.player.level()));

        /* ----- output grid ----- */
        // slot‑indexes 1‑9
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 3; ++col) {
                this.addSlot(new TableOfUncraftingOutputSlot(result,
                        input,
                        this.ctx,
                        this.world,
                        col + row * 3,
                        94 + col * 18,
                        17 + row * 18));
            }
        }

        // Player Inv
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv,
                        col + row * 9 + 9,
                        8 + col * 18,
                        84 + row * 18));
            }
        }

        /* ----- hot‑bar (9) ----- */
        // slot‑indexes 37‑45
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv,
                    col,
                    8 + col * 18,
                    142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if(index < 0 || index >= this.slots.size()) return ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;

        ItemStack original = slot.getItem();
        ItemStack copy     = original.copy();

        // slot index map
        final int INPUT          = 0;// 1 slot
        final int INV_START      = 10;// player inventory 9×3
        final int INV_END        = 37; // exclusive
        final int HOTBAR_START   = 37;// hot‑bar 9
        final int HOTBAR_END     = 46;// exclusive

        if (index == INPUT) {
            // input -> player
            if (!this.moveItemStackTo(original, INV_START, INV_END, false) && // inventory first
                    !this.moveItemStackTo(original, HOTBAR_START, HOTBAR_END, false))// then hot‑bar
                return ItemStack.EMPTY;
            slot.onQuickCraft(original, copy);
        } else if (index >= INV_START) {
            // inventory or hot‑bar -> input
            if (!this.moveItemStackTo(original, INPUT, INPUT + 1, false))
                return ItemStack.EMPTY;

        } else {
            // any output slot -> player
            if (!this.moveItemStackTo(original, INV_START, INV_END, false) &&   // inventory first
                    !this.moveItemStackTo(original, HOTBAR_START, HOTBAR_END, false))
                return ItemStack.EMPTY;

            slot.onQuickCraft(original, copy);
        }

        if(original.getCount() == copy.getCount()) return ItemStack.EMPTY;
        if (original.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        // Explicitly call onTake when shift clicking
        slot.onTake(player, copy);
        return copy;
    }

    @Override
    public void slotsChanged(Container inventory) {
        TableOfUncraftingInputSlot.updateResult(this.input, this.result, this.world);
        super.slotsChanged(inventory);
    }

    @Override
    public boolean stillValid(Player player) { return stillValid(this.ctx, player, ModBlocks.TABLE_OF_UNCRAFTING.get()); }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // Default Behaviour
        this.ctx.execute((world, pos) -> {
            if(this.result.hasPendingOutput)
                this.clearContainer(player, this.result);
            this.clearContainer(player, this.input);
            this.result.clearContent();
        });
    }
}
