package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.InductionSmelterBlock;
import dev.lfierro.thermaladapted.menu.InductionSmelterMenu;
import dev.lfierro.thermaladapted.recipe.SmelterRecipes;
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

public class InductionSmelterBlockEntity extends ThermalMachineBlockEntity {
    public static final int CAPACITY_RF = 120_000;
    public static final int MAX_RECEIVE_RF = 1_500;
    public static final int RF_PER_TICK = 40;

    private int progress = 0;
    private int maxProgress = 80;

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

    public InductionSmelterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INDUCTION_SMELTER.get(), pos, state, 5, CAPACITY_RF, MAX_RECEIVE_RF, 0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, InductionSmelterBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        // Slot 2: Discharge RF Capacitor / Battery
        be.dischargeCapacitorSlot(2, MAX_RECEIVE_RF);

        boolean wasLit = state.getValue(InductionSmelterBlock.LIT);
        boolean isLit = false;

        ItemStack in0 = be.items.get(0);
        ItemStack in1 = be.items.get(1);
        SmelterRecipes.SmelterEntry recipe = SmelterRecipes.findMatch(in0, in1);

        if (recipe != null && be.canAcceptOutputs(recipe)) {
            be.maxProgress = Math.max(20, recipe.energyRf() / RF_PER_TICK);
            if (be.getEnergyStored() >= RF_PER_TICK) {
                be.extractEnergyInternal(RF_PER_TICK);
                be.progress++;
                isLit = true;

                if (be.progress >= be.maxProgress) {
                    be.progress = 0;
                    if (SmelterRecipes.matchesOrder(recipe, in0, in1)) {
                        in0.shrink(recipe.countA());
                        in1.shrink(recipe.countB());
                    } else {
                        in0.shrink(recipe.countB());
                        in1.shrink(recipe.countA());
                    }
                    be.insertOutput(3, recipe.createPrimary());
                    ItemStack sec = recipe.createSecondary();
                    if (!sec.isEmpty() && serverLevel.getRandom().nextFloat() < recipe.secondaryChance()) {
                        be.insertOutput(4, sec);
                    }
                    be.setChanged();
                }
            }
        } else if (be.progress > 0) {
            be.progress = 0;
            be.setChanged();
        }

        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(InductionSmelterBlock.LIT, isLit), Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    private boolean canAcceptOutputs(SmelterRecipes.SmelterEntry recipe) {
        ItemStack primary = recipe.createPrimary();
        ItemStack secondary = recipe.createSecondary();
        return canFitInSlot(3, primary) && (secondary.isEmpty() || canFitInSlot(4, secondary));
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
        return Component.translatable("block.thermal_adapted.smelter");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new InductionSmelterMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadMachineData(input);
        this.progress = input.getIntOr("Progress", 0);
        this.maxProgress = input.getIntOr("MaxProgress", 80);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveMachineData(output);
        output.putInt("Progress", this.progress);
        output.putInt("MaxProgress", this.maxProgress);
    }
}
