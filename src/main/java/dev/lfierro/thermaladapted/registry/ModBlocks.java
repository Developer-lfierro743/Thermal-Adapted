package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.block.MachineFrameBlock;
import dev.lfierro.thermaladapted.block.RedstoneFurnaceBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ThermalAdapted.MOD_ID);

    public static final DeferredBlock<Block> MACHINE_FRAME = registerBlock(
            "machine_frame",
            props -> new MachineFrameBlock(props.noOcclusion())
    );

    public static final DeferredBlock<Block> REDSTONE_FURNACE = registerBlock(
            "redstone_furnace",
            props -> new RedstoneFurnaceBlock(
                    props.lightLevel(state -> state.getValue(RedstoneFurnaceBlock.LIT) ? 13 : 0)
            )
    );

    public static final DeferredBlock<Block> TIN_ORE = registerOre("tin_ore", 3.0f, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = registerOre("deepslate_tin_ore", 4.5f, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> LEAD_ORE = registerOre("lead_ore", 3.0f, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_LEAD_ORE = registerOre("deepslate_lead_ore", 4.5f, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> SILVER_ORE = registerOre("silver_ore", 3.0f, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_SILVER_ORE = registerOre("deepslate_silver_ore", 4.5f, SoundType.DEEPSLATE);
    public static final DeferredBlock<Block> NICKEL_ORE = registerOre("nickel_ore", 3.0f, SoundType.STONE);
    public static final DeferredBlock<Block> DEEPSLATE_NICKEL_ORE = registerOre("deepslate_nickel_ore", 4.5f, SoundType.DEEPSLATE);

    private static DeferredBlock<Block> registerOre(String name, float strength, SoundType sound) {
        return registerBlock(name, props -> new Block(props.strength(strength, 3.0f).sound(sound)));
    }

    private static DeferredBlock<Block> registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory) {
        ResourceKey<Block> key = ResourceKey.create(
                Registries.BLOCK,
                Identifier.fromNamespaceAndPath(ThermalAdapted.MOD_ID, name)
        );
        return BLOCKS.register(name, () -> factory.apply(
                BlockBehaviour.Properties.of()
                        .setId(key)
                        .strength(3.5f, 6.0f)
                        .requiresCorrectToolForDrops()
        ));
    }

    private ModBlocks() {}
}
