package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.block.MachineFrameBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ThermalAdapted.MOD_ID);

    public static final DeferredBlock<Block> MACHINE_FRAME = BLOCKS.register(
            "machine_frame",
            () -> new MachineFrameBlock(BlockBehaviour.Properties.of()
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
    );

    public static final DeferredBlock<Block> REDSTONE_FURNACE = BLOCKS.register(
            "redstone_furnace",
            () -> new MachineFrameBlock(BlockBehaviour.Properties.of()
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
    );

    private ModBlocks() {}
}
