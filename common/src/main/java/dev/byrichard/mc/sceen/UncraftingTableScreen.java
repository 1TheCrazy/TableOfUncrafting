package dev.byrichard.mc.sceen;

import dev.byrichard.mc.Constants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class UncraftingTableScreen extends AbstractContainerScreen<UncraftingTableScreenHandler> {
    private static final Identifier BG_TEXTURE =
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/uncrafting_table.png");

    public UncraftingTableScreen(UncraftingTableScreenHandler handler,
                         Inventory inv,
                         Component title) {
        super(handler, inv, title, 176, 166);
    }

    @Override protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
        super.extractRenderState(ctx, mouseX, mouseY, delta);
    }


    @Override
    public void extractBackground(GuiGraphicsExtractor ctx,
                                  int mouseX,
                                  int mouseY,
                                  float delta) {
        super.extractBackground(ctx, mouseX, mouseY, delta);
        int x = (width  - imageWidth)  / 2;
        int y = (height - imageHeight) / 2;

        ctx.blit(RenderPipelines.GUI_TEXTURED, BG_TEXTURE, x, y, 0, 0,
                imageWidth, imageHeight, 256, 256);
    }
}
