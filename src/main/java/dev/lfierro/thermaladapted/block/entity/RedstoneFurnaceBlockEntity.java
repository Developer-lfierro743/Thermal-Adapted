package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.RedstoneFurnaceBlock;
import dev.lfierro.thermaladapted.menu.RedstoneFurnaceMenu;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Optional;

public class RedstoneFurnaceBlockEntity extends BaseContainerBlockEntity implements MenuProvider {
    public static final int CAPACITY_RF = 100_000;
    public static final int MAX_RECEIVE_RF = 1_000;
    public static final int RF_PER_TICK = 20;
    public static final int COOK_TIME_TOTAL = 100;

    private NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    private int cookProgress = 0;

    private final SimpleEnergyHandler energyHandler = new SimpleEnergyHandler(CAPACITY_RF, MAX_RECEIVE_RF, CAPACITY_RF) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            super.onEnergyChanged(previousAmount);
            setChanged();
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyHandler.getAmountAsInt();
                case 1 -> CAPACITY_RF;
                case 2 -> cookProgress;
                case 3 -> COOK_TIME_TOTAL;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 2) cookProgress = value;
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public RedstoneFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REDSTONE_FURNACE.get(), pos, state);
        try (Transaction tx = Transaction.openRoot()) {
            this.energyHandler.insert(20_000, tx);
            tx.commit();
        }
    }

    public EnergyHandler getEnergyHandler() {
        return energyHandler;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RedstoneFurnaceBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean wasLit = state.getValue(RedstoneFurnaceBlock.LIT);
        boolean isLit = false;

        ItemStack input = be.items.get(0);
        if (!input.isEmpty() && be.energyHandler.getAmountAsInt() >= RF_PER_TICK) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(input);
            Optional<RecipeHolder<SmeltingRecipe>> match = serverLevel.recipeAccess()
                    .getRecipeFor(RecipeType.SMELTING, recipeInput, serverLevel);

            if (match.isPresent()) {
                ItemStack result = match.get().value().assemble(recipeInput);
                if (be.canOutput(result)) {
                    isLit = true;
                    be.consumeEnergy(RF_PER_TICK);
                    be.cookProgress++;

                    if (be.cookProgress >= COOK_TIME_TOTAL) {
                        be.cookProgress = 0;
                        be.smeltItem(result);
                    }
                    be.setChanged();
                } else {
                    be.cookProgress = 0;
                }
            } else {
                be.cookProgress = 0;
            }
        } else if (be.cookProgress > 0) {
            be.cookProgress = Math.max(0, be.cookProgress - 2);
            be.setChanged();
        }

        if (wasLit != isLit) {
            BlockState updated = state.setValue(RedstoneFurnaceBlock.LIT, isLit);
            level.setBlock(pos, updated, Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    private void consumeEnergy(int amount) {
        try (Transaction tx = Transaction.openRoot()) {
            energyHandler.extract(amount, tx);
            tx.commit();
        }
    }

    private boolean canOutput(ItemStack result) {
        if (result.isEmpty()) return false;
        ItemStack output = items.get(2);
        if (output.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(output, result)) return false;
        return output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void smeltItem(ItemStack result) {
        ItemStack input = items.get(0);
        ItemStack output = items.get(2);
        if (output.isEmpty()) {
            items.set(2, result.copy());
        } else {
            output.grow(result.getCount());
        }
        input.shrink(1);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.thermal_adapted.redstone_furnace");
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
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new RedstoneFurnaceMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cookProgress = input.getIntOr("CookProgress", 0);
        int savedEnergy = input.getIntOr("Energy", 0);
        int current = this.energyHandler.getAmountAsInt();
        try (Transaction tx = Transaction.openRoot()) {
            if (current > 0) this.energyHandler.extract(current, tx);
            if (savedEnergy > 0) this.energyHandler.insert(savedEnergy, tx);
            tx.commit();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("CookProgress", this.cookProgress);
        output.putInt("Energy", this.energyHandler.getAmountAsInt());
    }
}
