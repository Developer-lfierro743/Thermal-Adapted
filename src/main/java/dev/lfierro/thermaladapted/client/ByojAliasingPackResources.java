package dev.lfierro.thermaladapted.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

public final class ByojAliasingPackResources implements PackResources {
    private static final Map<String, String> SPRITE_ALIASES = Map.of(
            "textures/block/machine_frame.png", "textures/block/bronze_block.png",
            "textures/block/machines/machine_top.png", "textures/block/bronze_block.png",
            "textures/block/machines/machine_bottom.png", "textures/block/bronze_block.png",
            "textures/block/machines/machine_side.png", "textures/block/constantan_block.png",
            "textures/block/machines/machine_furnace.png", "textures/block/copper_block.png",
            "textures/item/rf_coil.png", "textures/item/copper_ingot.png"
    );

    private final PackResources delegate;

    public ByojAliasingPackResources(PackResources delegate) {
        this.delegate = delegate;
    }

    @Override
    public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
        return delegate.getRootResource(path);
    }

    @Override
    public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
        IoSupplier<InputStream> direct = delegate.getResource(type, location);
        if (direct != null) {
            return direct;
        }
        if (type == PackType.CLIENT_RESOURCES && "thermal".equals(location.getNamespace())) {
            String aliasPath = SPRITE_ALIASES.get(location.getPath());
            if (aliasPath != null) {
                Identifier aliased = Identifier.fromNamespaceAndPath("thermal", aliasPath);
                return delegate.getResource(type, aliased);
            }
        }
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        delegate.listResources(type, namespace, path, output);

        if (type == PackType.CLIENT_RESOURCES && "thermal".equals(namespace)) {
            String prefix = path.endsWith("/") ? path : path + "/";
            SPRITE_ALIASES.forEach((virtualPath, targetPath) -> {
                if (virtualPath.startsWith(prefix)) {
                    Identifier targetId = Identifier.fromNamespaceAndPath("thermal", targetPath);
                    IoSupplier<InputStream> supplier = delegate.getResource(type, targetId);
                    if (supplier != null) {
                        output.accept(Identifier.fromNamespaceAndPath("thermal", virtualPath), supplier);
                    }
                }
            });
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        Set<String> namespaces = new HashSet<>(delegate.getNamespaces(type));
        if (type == PackType.CLIENT_RESOURCES) {
            namespaces.add("thermal");
        }
        return Collections.unmodifiableSet(namespaces);
    }

    @Override
    public <T> @Nullable T getMetadataSection(MetadataSectionType<T> serializer) {
        try {
            return delegate.getMetadataSection(serializer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public PackLocationInfo location() {
        return delegate.location();
    }

    @Override
    public String packId() {
        return delegate.packId();
    }

    @Override
    public void close() {
        delegate.close();
    }
}