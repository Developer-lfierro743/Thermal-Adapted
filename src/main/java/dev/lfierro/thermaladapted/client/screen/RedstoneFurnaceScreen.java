package dev.lfierro.thermaladapted.client.screen;

import dev.lfierro.thermaladapted.menu.RedstoneFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class RedstoneFurnaceScreen extends AbstractContainerScreen<RedstoneFurnaceMenu> {
    private static final Identifier BACKGROUND_TEX =
            Identifier.fromNamespaceAndPath("thermal", "textures/gui/container/furnace.png");
    private static final Identifier ENERGY_TEX =
            Identifier.fromNamespaceAndPath("cofh_core", "textures/gui/elements/storage_energy.png");
    private static final Identifier PROGRESS_TEX =
            Identifier.fromNamespaceAndPath("cofh_core", "textures/gui/elements/progress_arrow_right.png");

    public RedstoneFurnaceScreen(RedstoneFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Main Thermal Redstone Furnace container background (256x256 sheet)
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEX, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        // RF Energy Bar background + filled bar at (8, 16), size 16x42
        int barX = x + 8;
        int barY = y + 16;
        int barW = 16;
        int barH = 42;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ENERGY_TEX, barX, barY, 0.0f, 0.0f, barW, barH, 32, 64);

        int energy = menu.getEnergyStored();
        int maxEnergy = menu.getMaxEnergy();
        if (energy > 0) {
            int filledH = Math.min(barH, (int) ((long) energy * barH / maxEnergy));
            if (filledH > 0) {
                int yOffset = barH - filledH;
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ENERGY_TEX, barX, barY + yOffset, 16.0f, (float) yOffset, barW, filledH, 32, 64);
            }
        }

        // Smelting Progress Arrow at (79, 34), size 24x16
        int arrowX = x + 79;
        int arrowY = y + 34;
        int arrowW = 24;
        int arrowH = 16;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, PROGRESS_TEX, arrowX, arrowY, 0.0f, 0.0f, arrowW, arrowH, 48, 16);

        int progress = menu.getCookProgress();
        int total = menu.getCookTimeTotal();
        if (progress > 0) {
            int filledW = Math.min(arrowW, (int) ((long) progress * arrowW / total));
            if (filledW > 0) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, PROGRESS_TEX, arrowX, arrowY, 24.0f, 0.0f, filledW, arrowH, 48, 16);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        // Tooltip when hovering over the RF bar (8..24, 16..58)
        int relX = mouseX - this.leftPos;
        int relY = mouseY - this.topPos;
        if (relX >= 8 && relX <= 24 && relY >= 16 && relY <= 58) {
            guiGraphics.renderTooltip(
                    this.font,
                    Component.literal(String.format("%,d / %,d RF", menu.getEnergyStored(), menu.getMaxEnergy())),
                    mouseX,
                    mouseY
            );
        }
    }
}
