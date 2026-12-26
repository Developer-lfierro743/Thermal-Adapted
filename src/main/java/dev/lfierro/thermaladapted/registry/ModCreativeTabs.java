package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ThermalAdapted.MOD_ID);

    private static final Set<String> EXPANSION_ITEMS = Set.of(
            "machine_frame",
            "redstone_furnace",
            "pulverizer",
            "smelter",
            "stirling_dynamo",
            "magmatic_dynamo",
            "compression_dynamo",
            "numismatic_dynamo",
            "lapidary_dynamo",
            "disenchantment_dynamo",
            "gourmand_dynamo",
            "rf_coil",
            "redstone_servo",
            "wrench",
            "flux_capacitor"
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> THERMAL_FOUNDATION_TAB =
            CREATIVE_TABS.register("thermal_foundation", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thermal_adapted.foundation"))
                    .icon(() -> new ItemStack(ModItems.TIN_INGOT.get()))
                    .displayItems((parameters, output) -> {
                        for (DeferredHolder<Item, ? extends Item> entry : ModItems.ITEMS.getEntries()) {
                            if (!EXPANSION_ITEMS.contains(entry.getId().getPath())) {
                                output.accept(entry.get());
                            }
                        }
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> THERMAL_EXPANSION_TAB =
            CREATIVE_TABS.register("thermal_expansion", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thermal_adapted.expansion"))
                    .icon(() -> new ItemStack(ModItems.REDSTONE_FURNACE.get()))
                    .displayItems((parameters, output) -> {
                        for (DeferredHolder<Item, ? extends Item> entry : ModItems.ITEMS.getEntries()) {
                            if (EXPANSION_ITEMS.contains(entry.getId().getPath())) {
                                output.accept(entry.get());
                            }
                        }
                    })
                    .build());

    private ModCreativeTabs() {}
}
