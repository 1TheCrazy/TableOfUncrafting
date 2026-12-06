package dev.byrichard.mc.blocks;

import dev.byrichard.mc.sceen.UncraftingTableScreenHandler;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;



public class TableOfUncraftingBlock extends Block {

    private static final Component TITLE = Component.translatable("container.tableofuncrafting.uncrafting");

    public TableOfUncraftingBlock(Properties settings) {
        super(settings);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!world.isClientSide()) {
            player.openMenu(new SimpleMenuProvider(
                    (syncId, inventory, playerEntity) -> new UncraftingTableScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)), TITLE
            ));
            return InteractionResult.CONSUME;
        }

        return InteractionResult.SUCCESS;
    }
}
