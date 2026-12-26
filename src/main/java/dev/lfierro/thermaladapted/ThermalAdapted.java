package dev.lfierro.thermaladapted;

import dev.lfierro.thermaladapted.assets.ExternalAssetPackRegistrar;
import dev.lfierro.thermaladapted.client.screen.RedstoneFurnaceScreen;
import dev.lfierro.thermaladapted.registry.ModBlockEntities;
import dev.lfierro.thermaladapted.registry.ModBlocks;
import dev.lfierro.thermaladapted.registry.ModCreativeTabs;
import dev.lfierro.thermaladapted.registry.ModItems;
import dev.lfierro.thermaladapted.registry.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ThermalAdapted.MOD_ID)
public final class ThermalAdapted {
    public static final String MOD_ID = "thermal_adapted";
    public static final Logger LOGGER = LoggerFactory.getLogger("ThermalAdapted");

    public ThermalAdapted(IEventBus modEventBus) {
        LOGGER.info("Thermal Adapted initializing (Clean-room BYOJ mode, unaffiliated with TeamCoFH).");
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        modEventBus.addListener(ModBlockEntities::registerCapabilities);
        modEventBus.addListener(ExternalAssetPackRegistrar::onAddPackFinders);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modEventBus.addListener(ThermalAdapted::onRegisterMenuScreens);
        }
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.REDSTONE_FURNACE.get(), RedstoneFurnaceScreen::new);
    }
}
