package dev.byrichard.mc.blocks;

import dev.byrichard.mc.Constants;
import dev.byrichard.mc.platform.Services;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.resources.Identifier;
import java.util.function.Supplier;

public class ModBlocks {

    public static final Supplier<Block> TABLE_OF_UNCRAFTING = register(
            () -> new TableOfUncraftingBlock(
                    BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "uncrafting_table"))).mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()
            ),
            "uncrafting_table",
            true
    );


    // Default Template from fabric docs: https://docs.fabricmc.net/1.21/develop/blocks/first-block
    public static Supplier<Block> register(Supplier<Block> factory, String name, boolean shouldRegisterItem) {
        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        Supplier<Block> block = Services.PLATFORM.register(BuiltInRegistries.BLOCK, id, factory);

        if (shouldRegisterItem) {
            Services.PLATFORM.register(BuiltInRegistries.ITEM, id,
                    () -> new BlockItem(block.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));
        }

        return block;
    }

    public static void initialize() {
        Constants.LOG.info("Registering items for: " + Constants.MOD_ID);
    }
}
