package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.block.entity.RedstoneFurnaceBlockEntity;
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

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                REDSTONE_FURNACE.get(),
                (be, side) -> be.getEnergyStorage()
        );
    }

    private ModBlockEntities() {}
}