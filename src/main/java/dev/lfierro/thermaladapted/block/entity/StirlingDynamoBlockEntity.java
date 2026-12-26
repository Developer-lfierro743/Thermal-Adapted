package dev.lfierro.thermaladapted.block.entity;

import dev.lfierro.thermaladapted.block.StirlingDynamoBlock;
import dev.lfierro.thermaladapted.block.StirlingDynamoBlock.DynamoType;
import dev.lfierro.thermaladapted.menu.StirlingDynamoMenu;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import dev.lfierro.thermaladapted.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class StirlingDynamoBlockEntity extends ThermalMachineBlockEntity {
    public static final int MAX_EXTRACT_RF = 2_000;

    private final DynamoType dynamoType;
    private int burnTimeRemaining = 0;
    private int burnTimeTotal = 0;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> getEnergyStored();
                case 1 -> dynamoType.capacityRf;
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
        this(pos, state, state.getBlock() instanceof StirlingDynamoBlock d ? d.getDynamoType() : DynamoType.STIRLING);
    }

    public StirlingDynamoBlockEntity(BlockPos pos, BlockState state, DynamoType dynamoType) {
        super(ModBlockEntities.STIRLING_DYNAMO.get(), pos, state, 1, dynamoType.capacityRf, 0, MAX_EXTRACT_RF);
        this.dynamoType = dynamoType;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StirlingDynamoBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean wasLit = state.getValue(StirlingDynamoBlock.LIT);
        boolean isLit = false;
        int cap = be.dynamoType.capacityRf;
        int rft = be.dynamoType.rfPerTick;

        if (be.burnTimeRemaining > 0) {
            be.burnTimeRemaining--;
            isLit = true;
            if (be.getEnergyStored() < cap) {
                be.insertEnergyInternal(Math.min(rft, cap - be.getEnergyStored()));
            }
            be.setChanged();
        } else if (be.getEnergyStored() < cap) {
            ItemStack fuel = be.items.get(0);
            int burnTicks = getBurnTicks(be.dynamoType, fuel);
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
                be.insertEnergyInternal(Math.min(rft, cap - be.getEnergyStored()));
                be.setChanged();
            }
        }

        be.pushEnergyOutCoilFace(serverLevel, pos, state.getValue(StirlingDynamoBlock.FACING));

        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(StirlingDynamoBlock.LIT, isLit), Block.UPDATE_ALL);
            be.setChanged();
        }
    }

    private static int getBurnTicks(DynamoType type, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Item item = stack.getItem();

        return switch (type) {
            case STIRLING -> {
                if (item == Items.COAL_BLOCK) yield 16_000;
                if (item == Items.DRIED_KELP_BLOCK) yield 4_000;
                if (item == Items.BLAZE_ROD) yield 2_400;
                if (item == Items.COAL || item == Items.CHARCOAL) yield 1_600;
                if (stack.is(ItemTags.LOGS_THAT_BURN) || stack.is(ItemTags.PLANKS)) yield 300;
                if (stack.is(ItemTags.WOODEN_SLABS)) yield 150;
                if (item == Items.STICK || stack.is(ItemTags.SAPLINGS)) yield 100;
                yield 0;
            }
            case MAGMATIC -> {
                if (item == Items.LAVA_BUCKET) yield 2_500;
                if (item == Items.MAGMA_BLOCK) yield 1_000;
                if (item == Items.BLAZE_ROD) yield 1_500;
                if (item == Items.BLAZE_POWDER || item == Items.MAGMA_CREAM) yield 750;
                yield 0;
            }
            case COMPRESSION -> {
                if (item == ModItems.OIL_SAND.get() || item == ModItems.OIL_RED_SAND.get()) yield 2_000;
                if (item == ModItems.SULFUR.get() || item == ModItems.SULFUR_DUST.get()) yield 1_000;
                if (item == Items.DRIED_KELP_BLOCK) yield 2_000;
                if (item == Items.COAL || item == Items.CHARCOAL) yield 1_200;
                if (item == Items.SUGAR || item == Items.GUNPOWDER) yield 500;
                yield 0;
            }
            case NUMISMATIC -> {
                if (item == Items.EMERALD) yield 2_000;
                if (item == Items.GOLD_INGOT || item == ModItems.ELECTRUM_INGOT.get()) yield 1_500;
                if (item == ModItems.SILVER_INGOT.get() || item == ModItems.INVAR_INGOT.get() || item == ModItems.BRONZE_INGOT.get() || item == ModItems.CONSTANTAN_INGOT.get()) yield 1_000;
                if (item == Items.IRON_INGOT || item == Items.COPPER_INGOT || item == ModItems.TIN_INGOT.get() || item == ModItems.LEAD_INGOT.get() || item == ModItems.NICKEL_INGOT.get()) yield 600;
                if (item == Items.GOLD_NUGGET || item == Items.IRON_NUGGET) yield 100;
                yield 0;
            }
            case LAPIDARY -> {
                if (item == Items.DIAMOND || item == Items.EMERALD) yield 6_250;
                if (item == ModItems.RUBY.get() || item == ModItems.SAPPHIRE.get()) yield 5_000;
                if (item == ModItems.APATITE.get() || item == Items.LAPIS_LAZULI || item == Items.QUARTZ || item == Items.AMETHYST_SHARD) yield 1_250;
                yield 0;
            }
            case DISENCHANTMENT -> {
                if (item == Items.EXPERIENCE_BOTTLE) yield 1_000;
                ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
                if (stored != null && !stored.isEmpty()) yield 1_500 + stored.size() * 1_000;
                ItemEnchantments ench = stack.get(DataComponents.ENCHANTMENTS);
                if (ench != null && !ench.isEmpty()) yield 1_000 + ench.size() * 800;
                yield 0;
            }
            case GOURMAND -> {
                FoodProperties food = stack.get(DataComponents.FOOD);
                if (food != null && food.nutrition() > 0) {
                    yield Math.max(100, (food.nutrition() + Math.round(food.saturation())) * 150);
                }
                yield 0;
            }
        };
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
        return Component.translatable("block.thermal_adapted." + dynamoType.id);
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
