package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.item.CrescentHammerItem;
import dev.lfierro.thermaladapted.item.FluxCapacitorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ThermalAdapted.MOD_ID);

    public static final Map<String, DeferredItem<Item>> SIMPLE_ITEMS = new LinkedHashMap<>();

    // Machines & Frames
    public static final DeferredItem<BlockItem> MACHINE_FRAME = ITEMS.registerSimpleBlockItem("machine_frame", ModBlocks.MACHINE_FRAME);
    public static final DeferredItem<BlockItem> REDSTONE_FURNACE = ITEMS.registerSimpleBlockItem("redstone_furnace", ModBlocks.REDSTONE_FURNACE);
    public static final DeferredItem<BlockItem> PULVERIZER = ITEMS.registerSimpleBlockItem("pulverizer", ModBlocks.PULVERIZER);
    public static final DeferredItem<BlockItem> INDUCTION_SMELTER = ITEMS.registerSimpleBlockItem("smelter", ModBlocks.INDUCTION_SMELTER);

    // Dynamos
    public static final DeferredItem<BlockItem> STIRLING_DYNAMO = ITEMS.registerSimpleBlockItem("stirling_dynamo", ModBlocks.STIRLING_DYNAMO);
    public static final DeferredItem<BlockItem> MAGMATIC_DYNAMO = ITEMS.registerSimpleBlockItem("magmatic_dynamo", ModBlocks.MAGMATIC_DYNAMO);
    public static final DeferredItem<BlockItem> COMPRESSION_DYNAMO = ITEMS.registerSimpleBlockItem("compression_dynamo", ModBlocks.COMPRESSION_DYNAMO);
    public static final DeferredItem<BlockItem> NUMISMATIC_DYNAMO = ITEMS.registerSimpleBlockItem("numismatic_dynamo", ModBlocks.NUMISMATIC_DYNAMO);
    public static final DeferredItem<BlockItem> LAPIDARY_DYNAMO = ITEMS.registerSimpleBlockItem("lapidary_dynamo", ModBlocks.LAPIDARY_DYNAMO);
    public static final DeferredItem<BlockItem> DISENCHANTMENT_DYNAMO = ITEMS.registerSimpleBlockItem("disenchantment_dynamo", ModBlocks.DISENCHANTMENT_DYNAMO);
    public static final DeferredItem<BlockItem> GOURMAND_DYNAMO = ITEMS.registerSimpleBlockItem("gourmand_dynamo", ModBlocks.GOURMAND_DYNAMO);

    // Redstone Flux Cells
    public static final DeferredItem<BlockItem> ENERGY_CELL = ITEMS.registerSimpleBlockItem("energy_cell", ModBlocks.ENERGY_CELL);
    public static final DeferredItem<BlockItem> HARDENED_ENERGY_CELL = ITEMS.registerSimpleBlockItem("hardened_energy_cell", ModBlocks.HARDENED_ENERGY_CELL);
    public static final DeferredItem<BlockItem> REINFORCED_ENERGY_CELL = ITEMS.registerSimpleBlockItem("reinforced_energy_cell", ModBlocks.REINFORCED_ENERGY_CELL);
    public static final DeferredItem<BlockItem> SIGNALUM_ENERGY_CELL = ITEMS.registerSimpleBlockItem("signalum_energy_cell", ModBlocks.SIGNALUM_ENERGY_CELL);
    public static final DeferredItem<BlockItem> RESONANT_ENERGY_CELL = ITEMS.registerSimpleBlockItem("resonant_energy_cell", ModBlocks.RESONANT_ENERGY_CELL);
    public static final DeferredItem<BlockItem> CREATIVE_ENERGY_CELL = ITEMS.registerSimpleBlockItem("creative_energy_cell", ModBlocks.CREATIVE_ENERGY_CELL);

    // Metal Ores
    public static final DeferredItem<BlockItem> TIN_ORE = registerBlockItem("tin_ore", ModBlocks.TIN_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TIN_ORE = registerBlockItem("deepslate_tin_ore", ModBlocks.DEEPSLATE_TIN_ORE);
    public static final DeferredItem<BlockItem> LEAD_ORE = registerBlockItem("lead_ore", ModBlocks.LEAD_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_LEAD_ORE = registerBlockItem("deepslate_lead_ore", ModBlocks.DEEPSLATE_LEAD_ORE);
    public static final DeferredItem<BlockItem> SILVER_ORE = registerBlockItem("silver_ore", ModBlocks.SILVER_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SILVER_ORE = registerBlockItem("deepslate_silver_ore", ModBlocks.DEEPSLATE_SILVER_ORE);
    public static final DeferredItem<BlockItem> NICKEL_ORE = registerBlockItem("nickel_ore", ModBlocks.NICKEL_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_NICKEL_ORE = registerBlockItem("deepslate_nickel_ore", ModBlocks.DEEPSLATE_NICKEL_ORE);

    // Mineral, Gem & Oil Sand Ores
    public static final DeferredItem<BlockItem> APATITE_ORE = registerBlockItem("apatite_ore", ModBlocks.APATITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_APATITE_ORE = registerBlockItem("deepslate_apatite_ore", ModBlocks.DEEPSLATE_APATITE_ORE);
    public static final DeferredItem<BlockItem> CINNABAR_ORE = registerBlockItem("cinnabar_ore", ModBlocks.CINNABAR_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CINNABAR_ORE = registerBlockItem("deepslate_cinnabar_ore", ModBlocks.DEEPSLATE_CINNABAR_ORE);
    public static final DeferredItem<BlockItem> NITER_ORE = registerBlockItem("niter_ore", ModBlocks.NITER_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_NITER_ORE = registerBlockItem("deepslate_niter_ore", ModBlocks.DEEPSLATE_NITER_ORE);
    public static final DeferredItem<BlockItem> SULFUR_ORE = registerBlockItem("sulfur_ore", ModBlocks.SULFUR_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SULFUR_ORE = registerBlockItem("deepslate_sulfur_ore", ModBlocks.DEEPSLATE_SULFUR_ORE);
    public static final DeferredItem<BlockItem> SULFUR_ORE_NETHERRACK = registerBlockItem("sulfur_ore_netherrack", ModBlocks.SULFUR_ORE_NETHERRACK);
    public static final DeferredItem<BlockItem> RUBY_ORE = registerBlockItem("ruby_ore", ModBlocks.RUBY_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_RUBY_ORE = registerBlockItem("deepslate_ruby_ore", ModBlocks.DEEPSLATE_RUBY_ORE);
    public static final DeferredItem<BlockItem> SAPPHIRE_ORE = registerBlockItem("sapphire_ore", ModBlocks.SAPPHIRE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SAPPHIRE_ORE = registerBlockItem("deepslate_sapphire_ore", ModBlocks.DEEPSLATE_SAPPHIRE_ORE);
    public static final DeferredItem<BlockItem> OIL_SAND = registerBlockItem("oil_sand", ModBlocks.OIL_SAND);
    public static final DeferredItem<BlockItem> OIL_RED_SAND = registerBlockItem("oil_red_sand", ModBlocks.OIL_RED_SAND);

    // Core Components & Tools
    public static final DeferredItem<Item> RF_COIL = ITEMS.registerSimpleItem("rf_coil", Item.Properties::new);
    public static final DeferredItem<Item> REDSTONE_SERVO = registerSimple("redstone_servo");
    public static final DeferredItem<Item> CRESCENT_HAMMER = ITEMS.registerItem("wrench", CrescentHammerItem::new);
    public static final DeferredItem<Item> FLUX_CAPACITOR = ITEMS.registerItem("flux_capacitor", FluxCapacitorItem::new);

    // Vanilla Metal Gears
    public static final DeferredItem<Item> COPPER_GEAR = registerSimple("copper_gear");
    public static final DeferredItem<Item> IRON_GEAR = registerSimple("iron_gear");
    public static final DeferredItem<Item> GOLD_GEAR = registerSimple("gold_gear");

    // Raw Ores
    public static final DeferredItem<Item> RAW_TIN = registerSimple("raw_tin");
    public static final DeferredItem<Item> RAW_LEAD = registerSimple("raw_lead");
    public static final DeferredItem<Item> RAW_SILVER = registerSimple("raw_silver");
    public static final DeferredItem<Item> RAW_NICKEL = registerSimple("raw_nickel");

    // Primary Metals
    public static final DeferredItem<Item> TIN_INGOT = registerSimple("tin_ingot");
    public static final DeferredItem<Item> TIN_DUST = registerSimple("tin_dust");
    public static final DeferredItem<Item> TIN_GEAR = registerSimple("tin_gear");

    public static final DeferredItem<Item> LEAD_INGOT = registerSimple("lead_ingot");
    public static final DeferredItem<Item> LEAD_DUST = registerSimple("lead_dust");
    public static final DeferredItem<Item> LEAD_GEAR = registerSimple("lead_gear");

    public static final DeferredItem<Item> SILVER_INGOT = registerSimple("silver_ingot");
    public static final DeferredItem<Item> SILVER_DUST = registerSimple("silver_dust");
    public static final DeferredItem<Item> SILVER_GEAR = registerSimple("silver_gear");

    public static final DeferredItem<Item> NICKEL_INGOT = registerSimple("nickel_ingot");
    public static final DeferredItem<Item> NICKEL_DUST = registerSimple("nickel_dust");
    public static final DeferredItem<Item> NICKEL_GEAR = registerSimple("nickel_gear");

    // Alloys
    public static final DeferredItem<Item> BRONZE_INGOT = registerSimple("bronze_ingot");
    public static final DeferredItem<Item> BRONZE_DUST = registerSimple("bronze_dust");
    public static final DeferredItem<Item> BRONZE_GEAR = registerSimple("bronze_gear");

    public static final DeferredItem<Item> INVAR_INGOT = registerSimple("invar_ingot");
    public static final DeferredItem<Item> INVAR_DUST = registerSimple("invar_dust");
    public static final DeferredItem<Item> INVAR_GEAR = registerSimple("invar_gear");

    public static final DeferredItem<Item> ELECTRUM_INGOT = registerSimple("electrum_ingot");
    public static final DeferredItem<Item> ELECTRUM_DUST = registerSimple("electrum_dust");
    public static final DeferredItem<Item> ELECTRUM_GEAR = registerSimple("electrum_gear");

    public static final DeferredItem<Item> CONSTANTAN_INGOT = registerSimple("constantan_ingot");
    public static final DeferredItem<Item> CONSTANTAN_DUST = registerSimple("constantan_dust");
    public static final DeferredItem<Item> CONSTANTAN_GEAR = registerSimple("constantan_gear");

    // Minerals, Gems & Byproducts
    public static final DeferredItem<Item> APATITE = registerSimple("apatite");
    public static final DeferredItem<Item> APATITE_DUST = registerSimple("apatite_dust");
public static final DeferredItem CINNABAR = registerSimple("cinnabar");
public static final DeferredItem CINNABAR_DUST = registerSimple("cinnabar_dust");
public static final DeferredItem NITER = registerSimple("niter");
public static final DeferredItem NITER_DUST = registerSimple("niter_dust");
public static final DeferredItem SULFUR = registerSimple("sulfur");
public static final DeferredItem SULFUR_DUST = registerSimple("sulfur_dust");
public static final DeferredItem SLAG = registerSimple("slag");
public static final DeferredItem RICH_SLAG = registerSimple("rich_slag");
public static final DeferredItem RUBY = registerSimple("ruby");
public static final DeferredItem RUBY_DUST = registerSimple("ruby_dust");
public static final DeferredItem RUBY_GEAR = registerSimple("ruby_gear");
public static final DeferredItem SAPPHIRE = registerSimple("sapphire");
public static final DeferredItem SAPPHIRE_DUST = registerSimple("sapphire_dust");
public static final DeferredItem SAPPHIRE_GEAR = registerSimple("sapphire_gear");
private static DeferredItem registerBlockItem(String name, DeferredBlock<?> block) {
return ITEMS.registerSimpleBlockItem(name, block);
}
private static DeferredItem registerSimple(String name) {
DeferredItem item = ITEMS.registerSimpleItem(name, Item.Properties::new);
SIMPLE_ITEMS.put(name, item);
return item;
}
private ModItems() {}
}
