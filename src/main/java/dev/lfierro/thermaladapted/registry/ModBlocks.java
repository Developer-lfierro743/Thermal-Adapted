package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.block.EnergyCellBlock;
import dev.lfierro.thermaladapted.block.EnergyCellBlock.CellTier;
import dev.lfierro.thermaladapted.block.InductionSmelterBlock;
import dev.lfierro.thermaladapted.block.MachineFrameBlock;
import dev.lfierro.thermaladapted.block.PulverizerBlock;
import dev.lfierro.thermaladapted.block.RedstoneFurnaceBlock;
import dev.lfierro.thermaladapted.block.StirlingDynamoBlock;
import dev.lfierro.thermaladapted.block.StirlingDynamoBlock.DynamoType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ThermalAdapted.MOD_ID);

    // Frames & Machines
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

    public static final DeferredBlock<Block> PULVERIZER = registerBlock(
            "pulverizer",
            props -> new PulverizerBlock(
                    props.lightLevel(state -> state.getValue(PulverizerBlock.LIT) ? 13 : 0)
            )
    );

    public static final DeferredBlock<Block> INDUCTION_SMELTER = registerBlock(
            "smelter",
            props -> new InductionSmelterBlock(
                    props.lightLevel(state -> state.getValue(InductionSmelterBlock.LIT) ? 13 : 0)
            )
    );

    // Dynamos
    public static final DeferredBlock<Block> STIRLING_DYNAMO = registerDynamo(DynamoType.STIRLING);
    public static final DeferredBlock<Block> MAGMATIC_DYNAMO = registerDynamo(DynamoType.MAGMATIC);
    public static final DeferredBlock<Block> COMPRESSION_DYNAMO = registerDynamo(DynamoType.COMPRESSION);
    public static final DeferredBlock<Block> NUMISMATIC_DYNAMO = registerDynamo(DynamoType.NUMISMATIC);
    public static final DeferredBlock<Block> LAPIDARY_DYNAMO = registerDynamo(DynamoType.LAPIDARY);
    public static final DeferredBlock<Block> DISENCHANTMENT_DYNAMO = registerDynamo(DynamoType.DISENCHANTMENT);
    public static final DeferredBlock<Block> GOURMAND_DYNAMO = registerDynamo(DynamoType.GOURMAND);

    // Redstone Flux Cells
    public static final DeferredBlock<Block> ENERGY_CELL = registerCell(CellTier.BASIC, 4);
    public static final DeferredBlock<Block> HARDENED_ENERGY_CELL = registerCell(CellTier.HARDENED, 5);
    public static final DeferredBlock<Block> REINFORCED_ENERGY_CELL = registerCell(CellTier.REINFORCED, 6);
    public static final DeferredBlock<Block> SIGNALUM_ENERGY_CELL = registerCell(CellTier.SIGNALUM, 7);
    public static final DeferredBlock<Block> RESONANT_ENERGY_CELL = registerCell(CellTier.RESONANT, 8);
    public static final DeferredBlock<Block> CREATIVE_ENERGY_CELL = registerCell(CellTier.CREATIVE, 8);

    // Metal Ores
    public static final DeferredBlock<Block> TIN_ORE = registerOre("tin_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = registerOre("deepslate_tin_ore", 4.5f);
    public static final DeferredBlock<Block> LEAD_ORE = registerOre("lead_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_LEAD_ORE = registerOre("deepslate_lead_ore", 4.5f);
    public static final DeferredBlock<Block> SILVER_ORE = registerOre("silver_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_SILVER_ORE = registerOre("deepslate_silver_ore", 4.5f);
    public static final DeferredBlock<Block> NICKEL_ORE = registerOre("nickel_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_NICKEL_ORE = registerOre("deepslate_nickel_ore", 4.5f);

    // Mineral & Gem Ores
    public static final DeferredBlock<Block> APATITE_ORE = registerOre("apatite_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_APATITE_ORE = registerOre("deepslate_apatite_ore", 4.5f);
    public static final DeferredBlock<Block> CINNABAR_ORE = registerOre("cinnabar_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_CINNABAR_ORE = registerOre("deepslate_cinnabar_ore", 4.5f);
    public static final DeferredBlock<Block> NITER_ORE = registerOre("niter_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_NITER_ORE = registerOre("deepslate_niter_ore", 4.5f);
    public static final DeferredBlock<Block> SULFUR_ORE = registerOre("sulfur_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_SULFUR_ORE = registerOre("deepslate_sulfur_ore", 4.5f);
    public static final DeferredBlock<Block> SULFUR_ORE_NETHERRACK = registerOre("sulfur_ore_netherrack", 2.0f);
    public static final DeferredBlock<Block> RUBY_ORE = registerOre("ruby_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_RUBY_ORE = registerOre("deepslate_ruby_ore", 4.5f);
    public static final DeferredBlock<Block> SAPPHIRE_ORE = registerOre("sapphire_ore", 3.0f);
    public static final DeferredBlock<Block> DEEPSLATE_SAPPHIRE_ORE = registerOre("deepslate_sapphire_ore", 4.5f);

    // Oil Sands
    public static final DeferredBlock<Block> OIL_SAND = registerSand("oil_sand");
    public static final DeferredBlock<Block> OIL_RED_SAND = registerSand("oil_red_sand");

    private static DeferredBlock<Block> registerDynamo(DynamoType type) {
        return registerBlock(type.id, props -> new StirlingDynamoBlock(props.noOcclusion().lightLevel(state -> state.getValue(StirlingDynamoBlock.LIT) ? 13 : 0), type));
    }

    private static DeferredBlock<Block> registerCell(CellTier tier, int light) {
        return registerBlock(tier.id, props -> new EnergyCellBlock(props.noOcclusion().lightLevel(state -> light), tier));
    }

    private static DeferredBlock<Block> registerOre(String name, float strength) {
        return registerBlock(name, props -> new Block(props.strength(strength, 3.0f)));
    }

    private static DeferredBlock<Block> registerSand(String name) {
        ResourceKey<Block> key = ResourceKey.create(
                Registries.BLOCK,
                Identifier.fromNamespaceAndPath(ThermalAdapted.MOD_ID, name)
        );
        return BLOCKS.register(name, () -> new Block(
                BlockBehaviour.Properties.of()
                        .setId(key)
                        .strength(0.6f)
        ));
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
