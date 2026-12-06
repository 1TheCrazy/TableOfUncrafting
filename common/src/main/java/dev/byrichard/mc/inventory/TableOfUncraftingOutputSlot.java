package dev.byrichard.mc.inventory;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class TableOfUncraftingOutputSlot extends Slot {
    private final Container input;
    private final TableOfUncraftingInventory output;
    private final Level world;
    private final ContainerLevelAccess ctx;

    public TableOfUncraftingOutputSlot(TableOfUncraftingInventory inventory, Container inputInventory, ContainerLevelAccess context, Level world, int index, int x, int y) {
        super(inventory, index, x, y);
        this.input = inputInventory;
        this.output = inventory;
        this.world = world;
        this.ctx = context;
    }

    @Override public boolean mayPlace(ItemStack stack) { return false; }

    @Override
    public void onTake(Player player, ItemStack stack) {
        super.onTake(player, stack);   // keep vanilla stat/advancement hooks

        if(!(this.world instanceof ServerLevel))
            return;

        if(!this.output.hasPendingOutput){
            this.output.hasPendingOutput = true;

            // Spawn experience if the item is enchanted
            if(EnchantmentHelper.hasAnyEnchantments(this.input.getItem(0))){
                this.ctx.execute((world, pos) -> {
                    if (world instanceof ServerLevel) {
                        ExperienceOrb.award((ServerLevel)world, Vec3.atCenterOf(pos), this.getExperience(world));
                    }
                });
            }

            // Consume the same recipe count that was used for the preview, once per output grid.
            this.input.removeItem(0, this.output.inputCount);
        }

        if(this.output.isEmpty()){
            this.output.hasPendingOutput = false;
            TableOfUncraftingInputSlot.updateResult(this.input, this.output, this.world);
        }
    }

    // Stolen from Grindstone
    private int getExperience(Level world) {
        int i = 0;
        i += this.getExperience(this.input.getItem(0));
        if (i > 0) {
            int j = (int)Math.ceil(i / 2.0);
            return j + world.getRandom().nextInt(j);
        } else {
            return 0;
        }
    }

    private int getExperience(ItemStack stack) {
        int i = 0;
        ItemEnchantments itemEnchantmentsComponent = EnchantmentHelper.getEnchantmentsForCrafting(stack);

        for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantmentsComponent.entrySet()) {
            Holder<Enchantment> registryEntry = entry.getKey();
            int j = entry.getIntValue();
            if (!registryEntry.is(EnchantmentTags.CURSE)) {
                i += registryEntry.value().getMinCost(j);
            }
        }

        return i;
    }
}
