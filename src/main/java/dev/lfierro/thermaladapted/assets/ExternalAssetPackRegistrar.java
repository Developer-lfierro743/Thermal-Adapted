package dev.lfierro.thermaladapted.assets;

import net.minecraft.network.chat.Component;
import dev.lfierro.thermaladapted.client.ByojAliasingPackResources;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.PackMetadataResources;
import java.util.stream.Stream;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class ExternalAssetPackRegistrar {
    private static final Logger LOGGER = LoggerFactory.getLogger("ThermalAdapted/PackFinder");

    private ExternalAssetPackRegistrar() {}

    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        List<ExternalAssetLoader.MountedJar> jars = ExternalAssetLoader.scanAndValidate();
        if (jars.isEmpty()) {
            return;
        }

        event.addRepositorySource(consumer -> {
            for (ExternalAssetLoader.MountedJar jar : jars) {
                Path jarPath = jar.path();
                String packId = "thermal_adapted_byoj_" + jar.matchedId();
                Component title = Component.literal("Thermal Adapted BYOJ (" + jar.matchedId() + ")");

                PackLocationInfo info = new PackLocationInfo(
                        packId,
                        title,
                        PackSource.BUILT_IN,
                        Optional.empty()
                );

                Pack.ResourcesSupplier delegateSupplier = new FilePackResources.FileResourcesSupplier(jarPath);
                Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
                    @Override
                    public PackMetadataResources openMetadata(PackLocationInfo packLocationInfo) {
                        return delegateSupplier.openMetadata(packLocationInfo);
                    }

                    @Override
                    public Stream<PackResources> openResources(PackLocationInfo packLocationInfo, Pack.Metadata metadata) {
                        return delegateSupplier.openResources(packLocationInfo, metadata)
                                .map(ByojAliasingPackResources::new);
                    }
                };
                PackSelectionConfig selection = new PackSelectionConfig(true, Pack.Position.TOP, false);
                Pack pack = Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES, selection);

                if (pack != null) {
                    consumer.accept(pack);
                    LOGGER.info("Registered BYOJ client resource pack: {} -> {}", packId, jarPath.getFileName());
                } else {
                    LOGGER.warn("Skipped {} (missing/unreadable pack.mcmeta in 1.20.1 JAR)", jarPath.getFileName());
                }
            }
        });
    }
}
