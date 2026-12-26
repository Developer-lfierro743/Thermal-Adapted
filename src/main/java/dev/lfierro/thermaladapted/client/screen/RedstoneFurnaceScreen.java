package dev.lfierro.thermaladapted.client.screen;

import dev.lfierro.thermaladapted.menu.RedstoneFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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
        super(menu, playerInventory, title, 176, 166);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = this.leftPos;
        int y = this.topPos;

        // 1. Main Thermal Redstone Furnace background (256x256 sheet)
        blitRegion(graphics, BACKGROUND_TEX, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        // 2. RF Energy Bar background + filled bar at (8, 16), size 16x42 on 32x64 sheet
        int barX = x + 8;
        int barY = y + 16;
        int barW = 16;
        int barH = 42;
        blitRegion(graphics, ENERGY_TEX, barX, barY, 0, 0, barW, barH, 32, 64);

        int energy = menu.getEnergyStored();
        int maxEnergy = menu.getMaxEnergy();
        if (energy > 0) {
            int filledH = Math.min(barH, (int) ((long) energy * barH / maxEnergy));
            if (filledH > 0) {
                int yOffset = barH - filledH;
                blitRegion(graphics, ENERGY_TEX, barX, barY + yOffset, 16, yOffset, barW, filledH, 32, 64);
            }
        }

        // 3. Smelting Progress Arrow at (79, 34), size 24x16 on 48x16 sheet
        int arrowX = x + 79;
        int arrowY = y + 34;
        int arrowW = 24;
        int arrowH = 16;
        blitRegion(graphics, PROGRESS_TEX, arrowX, arrowY, 0, 0, arrowW, arrowH, 48, 16);

        int progress = menu.getCookProgress();
        int total = menu.getCookTimeTotal();
        if (progress > 0) {
            int filledW = Math.min(arrowW, (int) ((long) progress * arrowW / total));
            if (filledW > 0) {
                blitRegion(graphics, PROGRESS_TEX, arrowX, arrowY, 24, 0, filledW, arrowH, 48, 16);
            }
        }

        // 4. Slots, labels, carried item, and item tooltips
        super.extractRenderState(graphics);

        // 5. RF Energy hover tooltip
        int relX = graphics.mouseX() - x;
        int relY = graphics.mouseY() - y;
        if (relX >= 8 && relX <= 24 && relY >= 16 && relY <= 58) {
            graphics.setTooltipForNextFrame(
                    this.font,
                    Component.literal(String.format("%,d / %,d RF", menu.getEnergyStored(), menu.getMaxEnergy())),
                    graphics.mouseX(),
                    graphics.mouseY()
            );
        }
    }

    private static void blitRegion(GuiGraphicsExtractor graphics, Identifier tex, int x, int y, int u, int v, int w, int h, int texW, int texH) {
        graphics.blit(
                tex,
                x, x + w,
                y, y + h,
                (float) u / texW, (float) (u + w) / texW,
                (float) v / texH, (float) (v + h) / texH
        );
    }
}
