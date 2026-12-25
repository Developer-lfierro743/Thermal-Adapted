package dev.lfierro.thermaladapted.assets;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

public final class ExternalAssetLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("ThermalAdapted/BYOJ");
    public static final Path ASSETS_DIR = FMLPaths.CONFIGDIR.get()
            .resolve("thermal-adapted")
            .resolve("external-assets");

    private static final List<String> KNOWN_PREFIXES = List.of(
            "cofh_core",
            "thermal_foundation",
            "thermal_expansion",
            "thermal_innovation",
            "thermal_dynamics"
    );

    public record MountedJar(Path path, String matchedId, int assetCount) {}

    public static List<MountedJar> scanAndValidate() {
        List<MountedJar> mounted = new ArrayList<>();
        try {
            Files.createDirectories(ASSETS_DIR);
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(ASSETS_DIR, "*.jar")) {
                for (Path jar : stream) {
                    String name = jar.getFileName().toString().toLowerCase(Locale.ROOT);
                    String match = KNOWN_PREFIXES.stream()
                            .filter(name::contains)
                            .findFirst()
                            .orElse(null);

                    if (match == null) continue;

                    int assets = countAssetEntries(jar);
                    if (assets > 0) {
                        mounted.add(new MountedJar(jar, match, assets));
                        LOGGER.info("BYOJ mounted {} ({} asset entries) from {}", match, assets, jar.getFileName());
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Failed scanning BYOJ external-assets folder: {}", ASSETS_DIR, e);
        }

        if (mounted.isEmpty()) {
            LOGGER.warn("No 1.20.1 Thermal/CoFH JARs found in {}. Place your own copies there to load textures/sounds.", ASSETS_DIR);
        }
        return mounted;
    }

    private static int countAssetEntries(Path jarPath) throws IOException {
        int count = 0;
        try (ZipFile zip = new ZipFile(jarPath.toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                String entryName = entries.nextElement().getName();
                if (entryName.startsWith("assets/") && !entryName.endsWith("/")) {
                    count++;
                }
            }
        }
        return count;
    }
}
