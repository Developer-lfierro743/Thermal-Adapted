package dev.lfierro.thermaladapted.client;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.client.screen.EnergyCellScreen;
import dev.lfierro.thermaladapted.client.screen.InductionSmelterScreen;
import dev.lfierro.thermaladapted.client.screen.PulverizerScreen;
import dev.lfierro.thermaladapted.client.screen.RedstoneFurnaceScreen;
import dev.lfierro.thermaladapted.client.screen.StirlingDynamoScreen;
import dev.lfierro.thermaladapted.registry.ModMenuTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public final class ClientScreens {
    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(ThermalAdapted.MOD_ID);

    static {
        MENU_SCREENS.registerScreen(ModMenuTypes.REDSTONE_FURNACE, RedstoneFurnaceScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.PULVERIZER, PulverizerScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.INDUCTION_SMELTER, InductionSmelterScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.STIRLING_DYNAMO, StirlingDynamoScreen::new);
        MENU_SCREENS.registerScreen(ModMenuTypes.ENERGY_CELL, EnergyCellScreen::new);
    }

    public static void register(IEventBus modEventBus) {
        MENU_SCREENS.register(modEventBus);
    }

    private ClientScreens() {}
}
