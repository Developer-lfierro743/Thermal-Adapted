package dev.lfierro.thermaladapted.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class ThermalMachineScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected static final Identifier ENERGY_TEX =
            Identifier.fromNamespaceAndPath("cofh_core", "textures/gui/elements/storage_energy.png");
    protected static final Identifier PROGRESS_RIGHT_TEX =
            Identifier.fromNamespaceAndPath("cofh_core", "textures/gui/elements/progress_arrow_right.png");

    private final Identifier backgroundTex;
    private final int barXOffset;
    private final int barYOffset;
    private final int arrowXOffset;
    private final int arrowYOffset;

    protected ThermalMachineScreen(
            T menu,
            Inventory playerInventory,
            Component title,
            Identifier backgroundTex,
            int barXOffset,
            int barYOffset,
            int arrowXOffset,
            int arrowYOffset
    ) {
        super(menu, playerInventory, title, 176, 166);
        this.backgroundTex = backgroundTex;
        this.barXOffset = barXOffset;
        this.barYOffset = barYOffset;
        this.arrowXOffset = arrowXOffset;
        this.arrowYOffset = arrowYOffset;
        this.titleLabelX = 28;
    }

    protected abstract int getEnergyStored();
    protected abstract int getMaxEnergy();
    protected abstract int getProgress();
    protected abstract int getMaxProgress();

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        int x = this.leftPos;
        int y = this.topPos;

        // 1. Main Thermal machine container texture (256x256)
        graphics.blit(GuiPipeline.TEXTURED, backgroundTex, x, y, 0.0f, 0.0f, this.imageWidth, this.imageHeight, 256, 256);

        // 2. RF Energy Bar (16x42 on 32x64 sheet)
        int barX = x + barXOffset;
        int barY = y + barYOffset;
        int barW = 16;
        int barH = 42;
        graphics.blit(GuiPipeline.TEXTURED, ENERGY_TEX, barX, barY, 0.0f, 0.0f, barW, barH, 32, 64);

        int energy = getEnergyStored();
        int maxEnergy = Math.max(1, getMaxEnergy());
        if (energy > 0) {
            int filledH = Math.min(barH, (int) ((long) energy * barH / maxEnergy));
            if (filledH > 0) {
                int yOffset = barH - filledH;
                graphics.blit(GuiPipeline.TEXTURED, ENERGY_TEX, barX, barY + yOffset, 16.0f, (float) yOffset, barW, filledH, 32, 64);
            }
        }

        // 3. Optional Progress Arrow (24x16 on 64x16 sheet)
        if (arrowXOffset >= 0 && arrowYOffset >= 0) {
            int arrowX = x + arrowXOffset;
            int arrowY = y + arrowYOffset;
            int arrowW = 24;
            int arrowH = 16;
            graphics.blit(GuiPipeline.TEXTURED, PROGRESS_RIGHT_TEX, arrowX, arrowY, 0.0f, 0.0f, arrowW, arrowH, 64, 16);

            int progress = getProgress();
            int total = Math.max(1, getMaxProgress());
            if (progress > 0) {
                int filledW = Math.min(arrowW, (int) ((long) progress * arrowW / total));
                if (filledW > 0) {
                    graphics.blit(GuiPipeline.TEXTURED, PROGRESS_RIGHT_TEX, arrowX, arrowY, 24.0f, 0.0f, filledW, arrowH, 64, 16);
                }
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int relX = graphics.mouseX() - this.leftPos;
        int relY = graphics.mouseY() - this.topPos;
        if (relX >= barXOffset && relX <= barXOffset + 16 && relY >= barYOffset && relY <= barYOffset + 42) {
            graphics.setTooltipForNextFrame(
                    this.font,
                    Component.literal(String.format("%,d / %,d RF", getEnergyStored(), getMaxEnergy())),
                    graphics.mouseX(),
                    graphics.mouseY()
            );
        }
    }
}
