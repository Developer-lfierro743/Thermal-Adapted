package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.EnergyCellBlock;
import dev.lfierro.thermaladapted.menu.EnergyCellMenu;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class EnergyCellBlockEntity extends ThermalMachineBlockEntity {
    public static final int CAPACITY_RF = 1_000_000;
    public static final int MAX_TRANSFER_RF = 5_000;

    private boolean creative;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> creative ? CAPACITY_RF : getEnergyStored();
                case 1 -> CAPACITY_RF;
                case 2 -> creative ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 2) creative = (value == 1);
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public EnergyCellBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof EnergyCellBlock cell && cell.isCreative());
    }

    public EnergyCellBlockEntity(BlockPos pos, BlockState state, boolean creative) {
        super(ModBlockEntities.ENERGY_CELL.get(), pos, state, 2, CAPACITY_RF, MAX_TRANSFER_RF, MAX_TRANSFER_RF);
        this.creative = creative;
        if (creative) {
            insertEnergyInternal(CAPACITY_RF);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnergyCellBlockEntity be) {
        if (!(level instanceof ServerLevel)) return;

        if (be.creative) {
            int missing = CAPACITY_RF - be.getEnergyStored();
            if (missing > 0) {
                be.insertEnergyInternal(missing);
            }
        }

        // Slot 0: Charge an RF item (such as Flux Capacitor / Fluxbore)
        be.chargeItemSlot(0, MAX_TRANSFER_RF);

        // Slot 1: Discharge an RF item into this cell
        if (!be.creative) {
            be.dischargeCapacitorSlot(1, MAX_TRANSFER_RF);
        }

        // Push RF out to adjacent machines
        be.pushEnergyToNeighbors(level, pos, MAX_TRANSFER_RF);

        if (be.creative) {
            int missing = CAPACITY_RF - be.getEnergyStored();
            if (missing > 0) {
                be.insertEnergyInternal(missing);
            }
        }
    }

    private void chargeItemSlot(int slotIndex, int maxTransfer) {
        int available = Math.min(maxTransfer, getEnergyStored());
        if (available <= 0) return;

        ItemStack stack = items.get(slotIndex);
        if (stack.isEmpty()) return;

        EnergyHandler itemEnergy = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(this), slotIndex));
        if (itemEnergy == null) return;

        try (Transaction tx = Transaction.openRoot()) {
            int accepted = itemEnergy.insert(available, tx);
            if (accepted > 0) {
                int extracted = creative ? accepted : energyHandler.extract(accepted, tx);
                if (extracted == accepted) {
                    tx.commit();
                    setChanged();
                }
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(creative
                ? "block.thermal_adapted.creative_energy_cell"
                : "block.thermal_adapted.energy_cell");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new EnergyCellMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadMachineData(input);
        this.creative = input.getIntOr("Creative", this.creative ? 1 : 0) == 1;
        if (this.creative) {
            insertEnergyInternal(CAPACITY_RF - getEnergyStored());
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveMachineData(output);
        output.putInt("Creative", this.creative ? 1 : 0);
    }
}
