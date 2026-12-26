package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.EnergyCellBlock;
import dev.lfierro.thermaladapted.block.EnergyCellBlock.CellTier;
import dev.lfierro.thermaladapted.menu.EnergyCellMenu;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class EnergyCellBlockEntity extends ThermalMachineBlockEntity {
    private final CellTier tier;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tier.creative ? tier.capacityRf : getEnergyStored();
                case 1 -> tier.capacityRf;
                case 2 -> tier.creative ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 3;
        }
    };

    public EnergyCellBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, state.getBlock() instanceof EnergyCellBlock cell ? cell.getTier() : CellTier.BASIC);
    }

    public EnergyCellBlockEntity(BlockPos pos, BlockState state, CellTier tier) {
        super(ModBlockEntities.ENERGY_CELL.get(), pos, state, 0, tier.capacityRf, tier.maxTransferRf, tier.maxTransferRf);
        this.tier = tier;
        if (tier.creative) {
            insertEnergyInternal(tier.capacityRf);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnergyCellBlockEntity be) {
        if (!(level instanceof ServerLevel)) return;

        if (be.tier.creative) {
            int missing = be.tier.capacityRf - be.getEnergyStored();
            if (missing > 0) be.insertEnergyInternal(missing);
        }

        be.pushEnergyToNeighbors(level, pos, be.tier.maxTransferRf);

        if (be.tier.creative) {
            int missing = be.tier.capacityRf - be.getEnergyStored();
            if (missing > 0) be.insertEnergyInternal(missing);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.thermal_adapted." + tier.id);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new EnergyCellMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadMachineData(input);
        if (this.tier.creative) {
            insertEnergyInternal(this.tier.capacityRf - getEnergyStored());
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveMachineData(output);
    }
}
