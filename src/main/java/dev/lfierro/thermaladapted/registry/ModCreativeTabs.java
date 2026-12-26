package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ThermalAdapted.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> THERMAL_ADAPTED_TAB =
            CREATIVE_TABS.register("thermal_adapted", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thermal_adapted.main"))
                    .icon(() -> new ItemStack(ModItems.REDSTONE_FURNACE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.MACHINE_FRAME.get());
                        output.accept(ModItems.REDSTONE_FURNACE.get());
                        output.accept(ModItems.RF_COIL.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
