package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.StirlingDynamoBlock;
import dev.lfierro.thermaladapted.menu.StirlingDynamoMenu;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class StirlingDynamoBlockEntity extends ThermalMachineBlockEntity {
    public static final int CAPACITY_RF = 40_000;
    public static final int MAX_EXTRACT_RF = 1_000;
    public static final int RF_PER_TICK = 40;

    private int burnTimeRemaining = 0;
    private int burnTimeTotal = 0;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> getEnergyStored();
                case 1 -> CAPACITY_RF;
                case 2 -> burnTimeRemaining;
                case 3 -> burnTimeTotal;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 2 -> burnTimeRemaining = value;
                case 3 -> burnTimeTotal = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public StirlingDynamoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STIRLING_DYNAMO.get(), pos, state, 1, CAPACITY_RF, 0, MAX_EXTRACT_RF);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StirlingDynamoBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean wasLit = state.getValue(StirlingDynamoBlock.LIT);
        boolean isLit = false;

        if (be.burnTimeRemaining > 0) {
            be.burnTimeRemaining--;
            isLit = true;
            if (be.getEnergyStored() < CAPACITY_RF) {
                be.insertEnergyInternal(Math.min(RF_PER_TICK, CAPACITY_RF - be.getEnergyStored()));
            }
            be.setChanged();
        } else if (be.getEnergyStored() < CAPACITY_RF) {
            ItemStack fuel = be.items.get(0);
            int burnTicks = getBurnTicks(fuel);
            if (burnTicks > 0) {
                be.burnTimeTotal = burnTicks;
                be.burnTimeRemaining = burnTicks;
                isLit = true;
                ItemStackTemplate remainderTemplate = fuel.getCraftingRemainder();
                ItemStack remainder = remainderTemplate != null ? remainderTemplate.create() : ItemStack.EMPTY;
                fuel.shrink(1);
                if (fuel.isEmpty() && !remainder.isEmpty()) {
                    be.items.set(0, remainder);
                }
                be.insertEnergyInternal(Math.min(RF_PER_TICK, CAPACITY_RF - be.getEnergyStored()));
                be.setChanged();
            }
        }

        be.pushEnergyOutCoilFace(serverLevel, pos, state.getValue(StirlingDynamoBlock.FACING));

        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(StirlingDynamoBlock.LIT, isLit), Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    private static int getBurnTicks(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Item item = stack.getItem();
        if (item == Items.COAL_BLOCK) return 16_000;
        if (item == Items.DRIED_KELP_BLOCK) return 4_000;
        if (item == Items.BLAZE_ROD) return 2_400;
        if (item == Items.COAL || item == Items.CHARCOAL) return 1_600;
        if (stack.is(ItemTags.LOGS_THAT_BURN) || stack.is(ItemTags.PLANKS)) return 300;
        if (stack.is(ItemTags.WOODEN_SLABS)) return 150;
        if (item == Items.STICK || stack.is(ItemTags.SAPLINGS)) return 100;
        return 0;
    }

    private void pushEnergyOutCoilFace(Level level, BlockPos pos, Direction coilFace) {
        int available = Math.min(MAX_EXTRACT_RF, getEnergyStored());
        if (available <= 0) return;

        BlockPos targetPos = pos.relative(coilFace);
        EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, targetPos, coilFace.getOpposite());
        if (target == null) return;

        try (Transaction tx = Transaction.openRoot()) {
            int accepted = target.insert(available, tx);
            if (accepted > 0) {
                int extracted = energyHandler.extract(accepted, tx);
                if (extracted == accepted) {
                    tx.commit();
                    setChanged();
                }
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.thermal_adapted.stirling_dynamo");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new StirlingDynamoMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadMachineData(input);
        this.burnTimeRemaining = input.getIntOr("BurnTime", 0);
        this.burnTimeTotal = input.getIntOr("BurnTimeTotal", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        saveMachineData(output);
        output.putInt("BurnTime", this.burnTimeRemaining);
        output.putInt("BurnTimeTotal", this.burnTimeTotal);
    }
}
