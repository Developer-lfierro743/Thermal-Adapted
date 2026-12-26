package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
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

    // Ore BlockItems
    public static final DeferredItem<BlockItem> TIN_ORE = registerBlockItem("tin_ore", ModBlocks.TIN_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TIN_ORE = registerBlockItem("deepslate_tin_ore", ModBlocks.DEEPSLATE_TIN_ORE);
    public static final DeferredItem<BlockItem> LEAD_ORE = registerBlockItem("lead_ore", ModBlocks.LEAD_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_LEAD_ORE = registerBlockItem("deepslate_lead_ore", ModBlocks.DEEPSLATE_LEAD_ORE);
    public static final DeferredItem<BlockItem> SILVER_ORE = registerBlockItem("silver_ore", ModBlocks.SILVER_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SILVER_ORE = registerBlockItem("deepslate_silver_ore", ModBlocks.DEEPSLATE_SILVER_ORE);
    public static final DeferredItem<BlockItem> NICKEL_ORE = registerBlockItem("nickel_ore", ModBlocks.NICKEL_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_NICKEL_ORE = registerBlockItem("deepslate_nickel_ore", ModBlocks.DEEPSLATE_NICKEL_ORE);

    // Core Components
    public static final DeferredItem<Item> RF_COIL = ITEMS.registerSimpleItem("rf_coil", Item.Properties::new);
    public static final DeferredItem<Item> REDSTONE_SERVO = registerSimple("redstone_servo");

    // Vanilla Metal Gears
    public static final DeferredItem<Item> COPPER_GEAR = registerSimple("copper_gear");
    public static final DeferredItem<Item> IRON_GEAR = registerSimple("iron_gear");
    public static final DeferredItem<Item> GOLD_GEAR = registerSimple("gold_gear");

    // Raw Ores
    public static final DeferredItem<Item> RAW_TIN = registerSimple("raw_tin");
    public static final DeferredItem<Item> RAW_LEAD = registerSimple("raw_lead");
    public static final DeferredItem<Item> RAW_SILVER = registerSimple("raw_silver");
    public static final DeferredItem<Item> RAW_NICKEL = registerSimple("raw_nickel");

    // Primary Metals (Ingots, Dusts, Gears)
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

    // Starter Alloys (Bronze, Invar, Electrum, Constantan)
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

    private static DeferredItem<BlockItem> registerBlockItem(String name, DeferredBlock<?> block) {
        return ITEMS.registerSimpleBlockItem(name, block);
    }

    private static DeferredItem<Item> registerSimple(String name) {
        DeferredItem<Item> item = ITEMS.registerSimpleItem(name, Item.Properties::new);
        SIMPLE_ITEMS.put(name, item);
        return item;
    }

    private ModItems() {}
}
