package dev.lfierro.thermaladapted.compat.jei;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class ThermalJeiRegistry {
    public record VanillaCatalystEntry(Supplier<? extends ItemLike> item, VanillaRecipeKind kind) {}

    public record VanillaClickAreaEntry(
            Class<? extends AbstractContainerScreen<?>> screenClass,
            int x,
            int y,
            int width,
            int height,
            VanillaRecipeKind kind
    ) {}

    public enum VanillaRecipeKind {
        SMELTING,
        BLASTING,
        SMOKING,
        CRAFTING,
        FUEL
    }

    private static final List<VanillaCatalystEntry> CATALYSTS = new ArrayList<>();
    private static final List<VanillaClickAreaEntry> CLICK_AREAS = new ArrayList<>();

    public static void registerVanillaCatalyst(Supplier<? extends ItemLike> item, VanillaRecipeKind kind) {
        CATALYSTS.add(new VanillaCatalystEntry(item, kind));
    }

    public static void registerVanillaClickArea(
            Class<? extends AbstractContainerScreen<?>> screenClass,
            int x,
            int y,
            int width,
            int height,
            VanillaRecipeKind kind
    ) {
        CLICK_AREAS.add(new VanillaClickAreaEntry(screenClass, x, y, width, height, kind));
    }

    public static List<VanillaCatalystEntry> getCatalysts() {
        return Collections.unmodifiableList(CATALYSTS);
    }

    public static List<VanillaClickAreaEntry> getClickAreas() {
        return Collections.unmodifiableList(CLICK_AREAS);
    }

    private ThermalJeiRegistry() {}
}
