package dev.lfierro.thermaladapted.client.screen;

import dev.lfierro.thermaladapted.menu.RedstoneFurnaceMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class RedstoneFurnaceScreen extends ThermalMachineScreen<RedstoneFurnaceMenu> {
    private static final Identifier BACKGROUND_TEX =
            Identifier.fromNamespaceAndPath("thermal", "textures/gui/container/furnace.png");

    public RedstoneFurnaceScreen(RedstoneFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, BACKGROUND_TEX, 8, 8, 79, 34);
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
        return menu.getCookProgress();
    }

    @Override
    protected int getMaxProgress() {
        return menu.getCookTimeTotal();
    }
}
