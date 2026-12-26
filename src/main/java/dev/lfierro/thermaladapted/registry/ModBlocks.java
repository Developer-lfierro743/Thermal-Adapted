package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.block.MachineFrameBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ThermalAdapted.MOD_ID);

    public static final DeferredBlock<Block> MACHINE_FRAME = registerBlock("machine_frame");
    public static final DeferredBlock<Block> REDSTONE_FURNACE = registerBlock("redstone_furnace");

    private static DeferredBlock<Block> registerBlock(String name) {
        ResourceKey<Block> key = ResourceKey.create(
                Registries.BLOCK,
                Identifier.fromNamespaceAndPath(ThermalAdapted.MOD_ID, name)
        );
        return BLOCKS.register(name, () -> new MachineFrameBlock(
                BlockBehaviour.Properties.of()
                        .setId(key)
                        .strength(3.5f, 6.0f)
                        .requiresCorrectToolForDrops()
        ));
    }

    private ModBlocks() {}
}
