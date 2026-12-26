package dev.lfierro.thermaladapted.registry;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.menu.EnergyCellMenu;
import dev.lfierro.thermaladapted.menu.InductionSmelterMenu;
import dev.lfierro.thermaladapted.menu.PulverizerMenu;
import dev.lfierro.thermaladapted.menu.RedstoneFurnaceMenu;
import dev.lfierro.thermaladapted.menu.StirlingDynamoMenu;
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

    public static final DeferredHolder<MenuType<?>, MenuType<InductionSmelterMenu>> INDUCTION_SMELTER =
            MENUS.register("smelter", () ->
                    new MenuType<>(InductionSmelterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<PulverizerMenu>> PULVERIZER =
            MENUS.register("pulverizer", () ->
                    new MenuType<>(PulverizerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<StirlingDynamoMenu>> STIRLING_DYNAMO =
            MENUS.register("stirling_dynamo", () ->
                    new MenuType<>(StirlingDynamoMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyCellMenu>> ENERGY_CELL =
            MENUS.register("energy_cell", () ->
                    new MenuType<>(EnergyCellMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModMenuTypes() {}
}
