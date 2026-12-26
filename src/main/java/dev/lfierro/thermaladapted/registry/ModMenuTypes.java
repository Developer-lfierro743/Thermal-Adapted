package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.menu.RedstoneFurnaceMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ThermalAdapted.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<RedstoneFurnaceMenu>> REDSTONE_FURNACE =
            MENUS.register("redstone_furnace", () ->
                    new MenuType<>(RedstoneFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenuTypes() {}
}
