package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.PulverizerBlock;
import dev.lfierro.thermaladapted.menu.PulverizerMenu;
import dev.lfierro.thermaladapted.recipe.PulverizerRecipes;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class PulverizerBlockEntity extends ThermalMachineBlockEntity {
    public static final int CAPACITY_RF = 100_000;
    public static final int MAX_RECEIVE_RF = 1_000;
    public static final int RF_PER_TICK = 25;

    private int progress = 0;
    private int maxProgress = 100;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> getEnergyStored();
                case 1 -> CAPACITY_RF;
                case 2 -> progress;
                case 3 -> maxProgress;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 2 -> progress = value;
                case 3 -> maxProgress = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public PulverizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PULVERIZER.get(), pos, state, 4, CAPACITY_RF, MAX_RECEIVE_RF, 0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PulverizerBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        // Slot 1: Discharge RF Capacitor / Battery
        be.dischargeCapacitorSlot(1, MAX_RECEIVE_RF);

        boolean wasLit = state.getValue(PulverizerBlock.LIT);
        boolean isLit = false;

        ItemStack input = be.items.get(0);
        PulverizerRecipes.PulverizerEntry recipe = PulverizerRecipes.findMatch(input);

        if (recipe != null && be.canAcceptOutputs(recipe)) {
            be.maxProgress = Math.max(20, recipe.energyRf() / RF_PER_TICK);
            if (be.getEnergyStored() >= RF_PER_TICK) {
                be.extractEnergyInternal(RF_PER_TICK);
                be.progress++;
                isLit = true;

                if (be.progress >= be.maxProgress) {
                    be.progress = 0;
                    input.shrink(1);
                    be.insertOutput(2, recipe.createPrimaryStack());
                    ItemStack sec = recipe.createSecondaryStack();
                    if (!sec.isEmpty() && serverLevel.getRandom().nextFloat() < recipe.secondaryChance()) {
                        be.insertOutput(3, sec);
                    }
                    be.setChanged();
                }
            }
        } else if (be.progress > 0) {
            be.progress = 0;
            be.setChanged();
        }

        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(PulverizerBlock.LIT, isLit), Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    private boolean canAcceptOutputs(PulverizerRecipes.PulverizerEntry recipe) {
        ItemStack primary = recipe.createPrimaryStack();
        ItemStack secondary = recipe.createSecondaryStack();
        return canFitInSlot(2, primary) && (secondary.isEmpty() || canFitInSlot(3, secondary));
    }

    private boolean canFitInSlot(int slot, ItemStack stack) {
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(existing, stack)) return false;
        return existing.getCount() + stack.getCount() <= existing.getMaxStackSize();
    }

    private void insertOutput(int slot, ItemStack stack) {
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) {
            items.set(slot, stack);
        } else {
            existing.grow(stack.getCount());
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.thermal_adapted.pulverizer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new PulverizerMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadMachineData(input);
        this.progress = input.getIntOr("Progress", 0);
        this.maxProgress = input.getIntOr("MaxProgress", 100);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveMachineData(output);
        output.putInt("Progress", this.progress);
        output.putInt("MaxProgress", this.maxProgress);
    }
}
