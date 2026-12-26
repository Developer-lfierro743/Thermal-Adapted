package dev.lfierro.thermaladapted.client.screen;

import dev.lfierro.thermaladapted.menu.InductionSmelterMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class InductionSmelterScreen extends ThermalMachineScreen<InductionSmelterMenu> {
    private static final Identifier BACKGROUND_TEX =
            Identifier.fromNamespaceAndPath("thermal", "textures/gui/container/smelter.png");

    public InductionSmelterScreen(InductionSmelterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, BACKGROUND_TEX, 8, 8, 96, 35);
    }

    @Override protected int getEnergyStored() { return menu.getEnergyStored(); }
    @Override protected int getMaxEnergy() { return menu.getMaxEnergy(); }
    @Override protected int getProgress() { return menu.getProgress(); }
    @Override protected int getMaxProgress() { return menu.getMaxProgress(); }
}
