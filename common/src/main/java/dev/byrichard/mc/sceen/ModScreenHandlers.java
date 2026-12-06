package dev.byrichard.mc.sceen;

import dev.byrichard.mc.Constants;
import dev.byrichard.mc.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.resources.Identifier;
import java.util.function.Supplier;

public class ModScreenHandlers {
    public static final Supplier<MenuType<UncraftingTableScreenHandler>> UNCRAFTING_SCREEN =
            Services.PLATFORM.register(
                    BuiltInRegistries.MENU,
                    Identifier.fromNamespaceAndPath(Constants.MOD_ID, "uncrafting_screen"),
                    () -> new MenuType<>(
                            (syncId, inv) -> new UncraftingTableScreenHandler(
                                    syncId, inv, ContainerLevelAccess.NULL),
                            FeatureFlags.VANILLA_SET));

    public static void initialize() {
        Constants.LOG.info("Initializing Screen Handlers");
    }
}
