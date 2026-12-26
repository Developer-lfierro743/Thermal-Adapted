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

public class InductionSmelterMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public InductionSmelterMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(4));
    }

    public InductionSmelterMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenuTypes.INDUCTION_SMELTER.get(), containerId);
        checkContainerSize(container, 5);
        checkContainerDataCount(data, 4);
        this.container = container;
        this.data = data;

        // 0: Input A (smelter.png top-left box at 35, 17)
        this.addSlot(new Slot(container, 0, 35, 17, Slot.Section.INPUT));

        // 1: Input B / Flux (smelter.png top-middle box at 53, 17)
        this.addSlot(new Slot(container, 1, 53, 17, Slot.Section.INPUT));

        // 2: RF Capacitor / Battery discharge slot (bottom-left box at 8, 53)
        this.addSlot(new Slot(container, 2, 8, 53, Slot.Section.FUEL));

        // 3: Primary output slot (2x2 output top-left box at 125, 26)
        this.addSlot(new Slot(container, 3, 125, 26, Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // 4: Secondary slag output slot (2x2 output bottom-left box at 125, 44)
        this.addSlot(new Slot(container, 4, 125, 44, Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // 5..31: Player inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18, Slot.Section.INVENTORY));
            }
        }

        // 32..40: Player hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142, Slot.Section.HOTBAR));
        }

        this.addDataSlots(data);
    }

    public int getEnergyStored() { return data.get(0); }
    public int getMaxEnergy() { return Math.max(1, data.get(1)); }
    public int getProgress() { return data.get(2); }
    public int getMaxProgress() { return Math.max(1, data.get(3)); }

    @Override
    public boolean stillValid(Player player) { return container.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copied = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            copied = slotStack.copy();
            if (index == 3 || index == 4) {
                if (!this.moveItemStackTo(slotStack, 5, 41, true)) return ItemStack.EMPTY;
                slot.onQuickCraft(slotStack, copied);
            } else if (index <= 2) {
                if (!this.moveItemStackTo(slotStack, 5, 41, false)) return ItemStack.EMPTY;
            } else {
                if (!this.moveItemStackTo(slotStack, 0, 2, false)) {
                    if (index < 32) {
                        if (!this.moveItemStackTo(slotStack, 32, 41, false)) return ItemStack.EMPTY;
                    } else if (!this.moveItemStackTo(slotStack, 5, 32, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
            if (slotStack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            if (slotStack.getCount() == copied.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, slotStack);
        }
        return copied;
    }
}
