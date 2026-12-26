package dev.lfierro.thermaladapted.client.screen;

import dev.lfierro.thermaladapted.menu.StirlingDynamoMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class StirlingDynamoScreen extends ThermalMachineScreen<StirlingDynamoMenu> {
    private static final Identifier BACKGROUND_TEX =
            Identifier.fromNamespaceAndPath("thermal", "textures/gui/container/item_dynamo.png");
    private static final Identifier FLAME_TEX =
            Identifier.fromNamespaceAndPath("cofh_core", "textures/gui/elements/scale_flame.png");

    public StirlingDynamoScreen(StirlingDynamoMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, BACKGROUND_TEX, 80, 18, -1, -1);
    }

    @Override
    protected int getEnergyStored() {
        return menu.getEnergyStored();
    }

    @Override
    protected int getMaxEnergy() {
        return menu.getMaxEnergy();
    }

    @Override
    protected int getProgress() {
        return menu.getBurnTimeRemaining();
    }

    @Override
    protected int getMaxProgress() {
        return menu.getBurnTimeTotal();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        // Burn flame indicator at (44, 54), size 16x16 on 32x16 sheet
        int flameX = this.leftPos + 44;
        int flameY = this.topPos + 54;
        graphics.blit(GuiPipeline.TEXTURED, FLAME_TEX, flameX, flameY, 0.0f, 0.0f, 16, 16, 32, 16);

        int rem = menu.getBurnTimeRemaining();
        int total = menu.getBurnTimeTotal();
        if (rem > 0 && total > 0) {
            int filledH = Math.min(16, (int) ((long) rem * 16 / total));
            if (filledH > 0) {
                int yOffset = 16 - filledH;
                graphics.blit(GuiPipeline.TEXTURED, FLAME_TEX, flameX, flameY + yOffset, 16.0f, (float) yOffset, 16, filledH, 32, 16);
            }
        }
    }
}
