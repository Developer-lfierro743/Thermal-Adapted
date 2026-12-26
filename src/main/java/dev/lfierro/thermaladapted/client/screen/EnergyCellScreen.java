package dev.lfierro.thermaladapted.client.screen;

import dev.lfierro.thermaladapted.menu.EnergyCellMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EnergyCellScreen extends ThermalMachineScreen<EnergyCellMenu> {
    private static final Identifier BACKGROUND_TEX =
            Identifier.fromNamespaceAndPath("thermal", "textures/gui/container/energy_cell.png");

    public EnergyCellScreen(EnergyCellMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, BACKGROUND_TEX, 8, 18, -1, -1);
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
        return 0;
    }

    @Override
    protected int getMaxProgress() {
        return 1;
    }
}
