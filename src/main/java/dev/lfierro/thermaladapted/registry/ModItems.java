package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ThermalAdapted.MOD_ID);

    public static final DeferredItem<BlockItem> MACHINE_FRAME = ITEMS.registerSimpleBlockItem(
            "machine_frame",
            ModBlocks.MACHINE_FRAME
    );

    public static final DeferredItem<BlockItem> REDSTONE_FURNACE = ITEMS.registerSimpleBlockItem(
            "redstone_furnace",
            ModBlocks.REDSTONE_FURNACE
    );

    public static final DeferredItem<Item> RF_COIL = ITEMS.registerSimpleItem(
            "rf_coil",
            new Item.Properties()
    );

    private ModItems() {}
}
