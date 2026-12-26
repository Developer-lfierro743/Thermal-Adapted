package dev.lfierro.thermaladapted.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public abstract class ThermalMachineBlockEntity extends BaseContainerBlockEntity implements MenuProvider {
    protected NonNullList<ItemStack> items;
    protected final int capacityRf;
    protected final int maxReceiveRf;
    protected final int maxExtractRf;

    protected final SimpleEnergyHandler energyHandler;

    protected ThermalMachineBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int slotCount,
            int capacityRf,
            int maxReceiveRf,
            int maxExtractRf
    ) {
        super(type, pos, state);
        this.items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
        this.capacityRf = capacityRf;
        this.maxReceiveRf = maxReceiveRf;
        this.maxExtractRf = maxExtractRf;
        this.energyHandler = new SimpleEnergyHandler(capacityRf, maxReceiveRf, maxExtractRf) {
            @Override
            protected void onEnergyChanged(int previousAmount) {
                super.onEnergyChanged(previousAmount);
                setChanged();
            }
        };
    }

    public EnergyHandler getEnergyHandler() {
        return energyHandler;
    }

    public int getEnergyStored() {
        return energyHandler.getAmountAsInt();
    }

    public int getMaxEnergy() {
        return capacityRf;
    }

    protected int insertEnergyInternal(int amount) {
        if (amount <= 0) return 0;
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = energyHandler.insert(amount, tx);
            tx.commit();
            return inserted;
        }
    }

    protected int extractEnergyInternal(int amount) {
        if (amount <= 0) return 0;
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = energyHandler.extract(amount, tx);
            tx.commit();
            return extracted;
        }
    }

    /**
     * Drains RF from a charged EnergyHandler item (such as a Flux Capacitor) in the given slot.
     */
    protected void dischargeCapacitorSlot(int slotIndex, int maxTransfer) {
        if (slotIndex < 0 || slotIndex >= items.size()) return;
        int space = capacityRf - getEnergyStored();
        if (space <= 0) return;

        ItemStack stack = items.get(slotIndex);
        if (stack.isEmpty()) return;

        EnergyHandler itemEnergy = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(this), slotIndex));
        if (itemEnergy == null || itemEnergy.getAmountAsInt() <= 0) return;

        int toMove = Math.min(space, Math.min(maxTransfer, itemEnergy.getAmountAsInt()));
        try (Transaction tx = Transaction.openRoot()) {
            int extracted = itemEnergy.extract(toMove, tx);
            if (extracted > 0) {
                int inserted = energyHandler.insert(extracted, tx);
                if (inserted == extracted) {
                    tx.commit();
                    setChanged();
                }
            }
        }
    }

    /**
     * Pushes stored RF out to adjacent blocks exposing Capabilities.Energy.BLOCK.
     */
    protected void pushEnergyToNeighbors(Level level, BlockPos pos, int maxPerSide) {
        if (getEnergyStored() <= 0 || maxPerSide <= 0) return;

        for (Direction dir : Direction.values()) {
            int available = Math.min(maxPerSide, getEnergyStored());
            if (available <= 0) break;

            BlockPos neighborPos = pos.relative(dir);
            EnergyHandler neighbor = level.getCapability(Capabilities.Energy.BLOCK, neighborPos, dir.getOpposite());
            if (neighbor == null) continue;

            try (Transaction tx = Transaction.openRoot()) {
                int accepted = neighbor.insert(available, tx);
                if (accepted > 0) {
                    int extracted = energyHandler.extract(accepted, tx);
                    if (extracted == accepted) {
                        tx.commit();
                        setChanged();
                    }
                }
            }
        }
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    protected void loadMachineData(ValueInput input) {
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        int savedEnergy = input.getIntOr("Energy", 0);
        int current = getEnergyStored();
        try (Transaction tx = Transaction.openRoot()) {
            if (current > 0) energyHandler.extract(current, tx);
            if (savedEnergy > 0) energyHandler.insert(savedEnergy, tx);
            tx.commit();
        }
    }

    protected void saveMachineData(ValueOutput output) {
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("Energy", getEnergyStored());
    }
}
