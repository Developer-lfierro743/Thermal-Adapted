package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.item.FluxCapacitorItem;
import dev.lfierro.thermaladapted.block.entity.EnergyCellBlockEntity;
import dev.lfierro.thermaladapted.block.entity.InductionSmelterBlockEntity;
import dev.lfierro.thermaladapted.block.entity.PulverizerBlockEntity;
import dev.lfierro.thermaladapted.block.entity.RedstoneFurnaceBlockEntity;
import dev.lfierro.thermaladapted.block.entity.StirlingDynamoBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ThermalAdapted.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedstoneFurnaceBlockEntity>> REDSTONE_FURNACE =
            BLOCK_ENTITIES.register("redstone_furnace", () ->
                    new BlockEntityType<>(RedstoneFurnaceBlockEntity::new, ModBlocks.REDSTONE_FURNACE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InductionSmelterBlockEntity>> INDUCTION_SMELTER =
            BLOCK_ENTITIES.register("smelter", () ->
                    new BlockEntityType<>(InductionSmelterBlockEntity::new, ModBlocks.INDUCTION_SMELTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PulverizerBlockEntity>> PULVERIZER =
            BLOCK_ENTITIES.register("pulverizer", () ->
                    new BlockEntityType<>(PulverizerBlockEntity::new, ModBlocks.PULVERIZER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StirlingDynamoBlockEntity>> STIRLING_DYNAMO =
            BLOCK_ENTITIES.register("stirling_dynamo", () ->
                    new BlockEntityType<>(StirlingDynamoBlockEntity::new, ModBlocks.STIRLING_DYNAMO.get(), ModBlocks.MAGMATIC_DYNAMO.get(), ModBlocks.COMPRESSION_DYNAMO.get(), ModBlocks.NUMISMATIC_DYNAMO.get(), ModBlocks.LAPIDARY_DYNAMO.get(), ModBlocks.DISENCHANTMENT_DYNAMO.get(), ModBlocks.GOURMAND_DYNAMO.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCellBlockEntity>> ENERGY_CELL =
            BLOCK_ENTITIES.register("energy_cell", () ->
                    new BlockEntityType<>(EnergyCellBlockEntity::new, ModBlocks.ENERGY_CELL.get(), ModBlocks.HARDENED_ENERGY_CELL.get(), ModBlocks.REINFORCED_ENERGY_CELL.get(), ModBlocks.SIGNALUM_ENERGY_CELL.get(), ModBlocks.RESONANT_ENERGY_CELL.get(), ModBlocks.CREATIVE_ENERGY_CELL.get()));

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, REDSTONE_FURNACE.get(), (be, side) -> be.getEnergyHandler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, PULVERIZER.get(), (be, side) -> be.getEnergyHandler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, INDUCTION_SMELTER.get(), (be, side) -> be.getEnergyHandler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, STIRLING_DYNAMO.get(), (be, side) -> be.getEnergyHandler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ENERGY_CELL.get(), (be, side) -> be.getEnergyHandler());
        event.registerItem(Capabilities.Energy.ITEM, FluxCapacitorItem::createEnergyHandler, ModItems.FLUX_CAPACITOR.get());
    }

    private ModBlockEntities() {}
}
