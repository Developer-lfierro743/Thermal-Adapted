package dev.lfierro.thermaladapted.assets;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class ExternalAssetLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("ThermalAdapted/BYOJ");
    public static final Path ASSETS_DIR = FMLPaths.CONFIGDIR.get()
            .resolve("thermal-adapted")
            .resolve("external-assets");
    private static final Path EXTRACTED_DIR = ASSETS_DIR.resolve(".extracted");

    private static final List<String> KNOWN_PREFIXES = List.of(
            "cofh_core",
            "thermal_core",
            "thermal_foundation",
            "thermal_expansion",
            "thermal_innovation",
            "thermal_dynamics",
            "thermal_cultivation",
            "thermal_integration",
            "thermal_locomotion"
    );

    public record MountedJar(Path path, String matchedId, int assetCount) {}

    public static List<MountedJar> scanAndValidate() {
        List<MountedJar> mounted = new ArrayList<>();
        Set<String> mountedIds = new HashSet<>();
        try {
            Files.createDirectories(ASSETS_DIR);
            Files.createDirectories(EXTRACTED_DIR);

            try (DirectoryStream<Path> stream = Files.newDirectoryStream(ASSETS_DIR, "*.jar")) {
                for (Path jar : stream) {
                    mountJarIfMatching(jar, mounted, mountedIds);
                    extractAndMountNestedJars(jar, mounted, mountedIds);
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

    private static void mountJarIfMatching(Path jar, List<MountedJar> mounted, Set<String> mountedIds) throws IOException {
        String name = jar.getFileName().toString().toLowerCase(Locale.ROOT);
        String match = KNOWN_PREFIXES.stream()
                .filter(name::contains)
                .findFirst()
                .orElse(null);

        if (match == null || mountedIds.contains(match)) return;

        int assets = countAssetEntries(jar);
        if (assets > 0) {
            mountedIds.add(match);
            mounted.add(new MountedJar(jar, match, assets));
            LOGGER.info("BYOJ mounted {} ({} asset entries) from {}", match, assets, jar.getFileName());
        }
    }

    private static void extractAndMountNestedJars(Path outerJar, List<MountedJar> mounted, Set<String> mountedIds) throws IOException {
        try (ZipFile zip = new ZipFile(outerJar.toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String entryName = entry.getName();
                if (!entry.isDirectory() && entryName.startsWith("META-INF/jarjar/") && entryName.endsWith(".jar")) {
                    String innerFileName = Paths.get(entryName).getFileName().toString();
                    Path extractedPath = EXTRACTED_DIR.resolve(innerFileName);
                    try (InputStream in = zip.getInputStream(entry)) {
                        Files.copy(in, extractedPath, StandardCopyOption.REPLACE_EXISTING);
                    }
                    mountJarIfMatching(extractedPath, mounted, mountedIds);
                }
            }
        }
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
