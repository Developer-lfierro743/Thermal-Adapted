package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.RedstoneFurnaceBlock;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class RedstoneFurnaceBlockEntity extends BaseContainerBlockEntity implements MenuProvider {
    public static final int CAPACITY_RF = 100_000;
    public static final int MAX_RECEIVE_RF = 1_000;
    public static final int RF_PER_TICK = 20;
    public static final int COOK_TIME_TOTAL = 100;

    private NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    private int cookProgress = 0;

    private final EnergyStorage energyStorage = new EnergyStorage(CAPACITY_RF, MAX_RECEIVE_RF, 0) {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int received = super.receiveEnergy(toReceive, simulate);
            if (received > 0 && !simulate) {
                setChanged();
            }
            return received;
        }
    };

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() > 0 ? 1 : 0; // litTime
                case 1 -> 1;                                            // litDuration
                case 2 -> cookProgress;                                 // cookingProgress
                case 3 -> COOK_TIME_TOTAL;                              // cookingTotalTime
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
        // Start with 20,000 RF pre-charged so you can test smelting immediately!
        this.energyStorage.receiveEnergy(20_000, false);
    }

    public EnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RedstoneFurnaceBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean wasLit = state.getValue(RedstoneFurnaceBlock.LIT);
        boolean isLit = false;

        ItemStack input = be.items.get(0);
        if (!input.isEmpty() && be.energyStorage.getEnergyStored() >= RF_PER_TICK) {
            SingleRecipeInput recipeInput = new SingleRecipeInput(input);
            Optional<RecipeHolder<SmeltingRecipe>> match = serverLevel.recipeAccess()
                    .getRecipeFor(RecipeType.SMELTING, recipeInput, serverLevel);

            if (match.isPresent()) {
                ItemStack result = match.get().value().assemble(recipeInput, serverLevel.registryAccess());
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
        // Internal extraction bypasses maxExtract=0
        int current = energyStorage.getEnergyStored();
        int next = Math.max(0, current - amount);
        energyStorage.deserializeNBT(null, net.minecraft.nbt.IntTag.valueOf(next));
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
        return new FurnaceMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.cookProgress = tag.getIntOr("CookProgress", 0);
        if (tag.contains("Energy")) {
            this.energyStorage.deserializeNBT(registries, tag.get("Energy"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putInt("CookProgress", this.cookProgress);
        tag.put("Energy", this.energyStorage.serializeNBT(registries));
    }
}