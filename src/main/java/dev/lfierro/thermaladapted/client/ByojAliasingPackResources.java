package dev.lfierro.thermaladapted.client;

import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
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
    public @Nullable IoSupplier<java.io.InputStream> getRootResource(String... path) {
        return delegate.getRootResource(path);
    }

    @Override
    public @Nullable IoSupplier<java.io.InputStream> getResource(PackType type, ResourceLocation location) {
        IoSupplier<java.io.InputStream> direct = delegate.getResource(type, location);
        if (direct != null) {
            return direct;
        }
        if (type == PackType.CLIENT_RESOURCES && "thermal".equals(location.getNamespace())) {
            String aliasPath = SPRITE_ALIASES.get(location.getPath());
            if (aliasPath != null) {
                ResourceLocation aliased = ResourceLocation.fromNamespaceAndPath("thermal", aliasPath);
                return delegate.getResource(type, aliased);
            }
        }
        return null;
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        delegate.listResources(type, namespace, path, output);
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return delegate.getNamespaces(type);
    }

    @Override
    public <T> @Nullable T getMetadataSection(MetadataSectionSerializer<T> serializer) {
        return delegate.getMetadataSection(serializer);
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
