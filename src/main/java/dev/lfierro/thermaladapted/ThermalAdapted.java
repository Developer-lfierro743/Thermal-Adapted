package dev.lfierro.thermaladapted;

import dev.lfierro.thermaladapted.assets.ExternalAssetPackRegistrar;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ThermalAdapted.MOD_ID)
public final class ThermalAdapted {
    public static final String MOD_ID = "thermal_adapted";
    public static final Logger LOGGER = LoggerFactory.getLogger("ThermalAdapted");

    public ThermalAdapted(IEventBus modEventBus) {
        LOGGER.info("Thermal Adapted initializing (Clean-room BYOJ mode, unaffiliated with TeamCoFH).");
        modEventBus.addListener(ExternalAssetPackRegistrar::onAddPackFinders);
    }
}
