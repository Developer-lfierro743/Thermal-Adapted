package dev.lfierro.thermaladapted.menu;

import dev.lfierro.thermaladapted.registry.ModMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EnergyCellMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public EnergyCellMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(0), new SimpleContainerData(3));
    }

    public EnergyCellMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenuTypes.ENERGY_CELL.get(), containerId);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18, Slot.Section.INVENTORY));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142, Slot.Section.HOTBAR));
        }

        this.addDataSlots(data);
    }

    public int getEnergyStored() { return data.get(0); }
    public int getMaxEnergy() { return Math.max(1, data.get(1)); }
    public boolean isCreative() { return data.get(2) == 1; }

    @Override
    public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copied = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            copied = slotStack.copy();
            if (index < 27) {
                if (!this.moveItemStackTo(slotStack, 27, 36, false)) return ItemStack.EMPTY;
            } else if (!this.moveItemStackTo(slotStack, 0, 27, false)) {
                return ItemStack.EMPTY;
            }
            if (slotStack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (slotStack.getCount() == copied.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, slotStack);
        }
        return copied;
    }
}
