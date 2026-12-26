package dev.lfierro.thermaladapted.recipe;

import dev.lfierro.thermaladapted.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public final class SmelterRecipes {
    public record SmelterEntry(
            Supplier<? extends ItemLike> inputA,
            int countA,
            Supplier<? extends ItemLike> inputB,
            int countB,
            Supplier<? extends ItemLike> primaryOutput,
            int primaryCount,
            @Nullable Supplier<? extends ItemLike> secondaryOutput,
            int secondaryCount,
            float secondaryChance,
            int energyRf
    ) {
        public ItemStack createInputA() { return new ItemStack(inputA.get(), countA); }
        public ItemStack createInputB() { return new ItemStack(inputB.get(), countB); }
        public ItemStack createPrimary() { return new ItemStack(primaryOutput.get(), primaryCount); }
        public ItemStack createSecondary() {
            return secondaryOutput == null ? ItemStack.EMPTY : new ItemStack(secondaryOutput.get(), secondaryCount);
        }
    }

    private static final List<SmelterEntry> ENTRIES = new ArrayList<>();
    private static boolean initialized = false;

    public static List<SmelterEntry> getAll() {
        ensureInitialized();
        return Collections.unmodifiableList(ENTRIES);
    }

    public static @Nullable SmelterEntry findMatch(ItemStack slot0, ItemStack slot1) {
        if (slot0.isEmpty() || slot1.isEmpty()) return null;
        ensureInitialized();
        for (SmelterEntry e : ENTRIES) {
            if (matchesOrder(e, slot0, slot1) || matchesSwapped(e, slot0, slot1)) {
                return e;
            }
        }
        return null;
    }

    public static boolean matchesOrder(SmelterEntry e, ItemStack s0, ItemStack s1) {
        return s0.getItem() == e.inputA().get().asItem() && s0.getCount() >= e.countA()
                && s1.getItem() == e.inputB().get().asItem() && s1.getCount() >= e.countB();
    }

    public static boolean matchesSwapped(SmelterEntry e, ItemStack s0, ItemStack s1) {
        return s0.getItem() == e.inputB().get().asItem() && s0.getCount() >= e.countB()
                && s1.getItem() == e.inputA().get().asItem() && s1.getCount() >= e.countA();
    }

    private static void ensureInitialized() {
        if (initialized) return;
        initialized = true;

        // Direct Alloy Smelting (Ingots or Dusts)
        addAlloy(() -> Items.COPPER_INGOT, 3, ModItems.TIN_INGOT, 1, ModItems.BRONZE_INGOT, 4, 3200);
        addAlloy(() -> Items.IRON_INGOT, 2, ModItems.NICKEL_INGOT, 1, ModItems.INVAR_INGOT, 3, 3200);
        addAlloy(() -> Items.GOLD_INGOT, 1, ModItems.SILVER_INGOT, 1, ModItems.ELECTRUM_INGOT, 2, 2400);
        addAlloy(() -> Items.COPPER_INGOT, 1, ModItems.NICKEL_INGOT, 1, ModItems.CONSTANTAN_INGOT, 2, 2400);

        // Ore + Sand -> 2x Ingot + Slag
        addOreSand(ModItems.TIN_ORE, ModItems.TIN_INGOT);
        addOreSand(ModItems.DEEPSLATE_TIN_ORE, ModItems.TIN_INGOT);
        addOreSand(ModItems.LEAD_ORE, ModItems.LEAD_INGOT);
        addOreSand(ModItems.DEEPSLATE_LEAD_ORE, ModItems.LEAD_INGOT);
        addOreSand(ModItems.SILVER_ORE, ModItems.SILVER_INGOT);
        addOreSand(ModItems.DEEPSLATE_SILVER_ORE, ModItems.SILVER_INGOT);
        addOreSand(ModItems.NICKEL_ORE, ModItems.NICKEL_INGOT);
        addOreSand(ModItems.DEEPSLATE_NICKEL_ORE, ModItems.NICKEL_INGOT);
        addOreSand(() -> Items.IRON_ORE, () -> Items.IRON_INGOT);
        addOreSand(() -> Items.DEEPSLATE_IRON_ORE, () -> Items.IRON_INGOT);
        addOreSand(() -> Items.COPPER_ORE, () -> Items.COPPER_INGOT);
        addOreSand(() -> Items.DEEPSLATE_COPPER_ORE, () -> Items.COPPER_INGOT);
        addOreSand(() -> Items.GOLD_ORE, () -> Items.GOLD_INGOT);
        addOreSand(() -> Items.DEEPSLATE_GOLD_ORE, () -> Items.GOLD_INGOT);

        // Ore + Cinnabar -> 3x Ingot + Rich Slag!
        addOreCinnabar(ModItems.TIN_ORE, ModItems.TIN_INGOT);
        addOreCinnabar(ModItems.LEAD_ORE, ModItems.LEAD_INGOT);
        addOreCinnabar(ModItems.SILVER_ORE, ModItems.SILVER_INGOT);
        addOreCinnabar(ModItems.NICKEL_ORE, ModItems.NICKEL_INGOT);
        addOreCinnabar(() -> Items.IRON_ORE, () -> Items.IRON_INGOT);
        addOreCinnabar(() -> Items.GOLD_ORE, () -> Items.GOLD_INGOT);
    }

    private static void addAlloy(Supplier<? extends ItemLike> a, int ca, Supplier<? extends ItemLike> b, int cb, Supplier<? extends ItemLike> out, int cout, int rf) {
        ENTRIES.add(new SmelterEntry(a, ca, b, cb, out, cout, ModItems.SLAG, 1, 0.15f, rf));
    }

    private static void addOreSand(Supplier<? extends ItemLike> ore, Supplier<? extends ItemLike> ingot) {
        ENTRIES.add(new SmelterEntry(ore, 1, () -> Items.SAND, 1, ingot, 2, ModItems.SLAG, 1, 0.75f, 3600));
    }

    private static void addOreCinnabar(Supplier<? extends ItemLike> ore, Supplier<? extends ItemLike> ingot) {
        ENTRIES.add(new SmelterEntry(ore, 1, ModItems.CINNABAR, 1, ingot, 3, ModItems.RICH_SLAG, 1, 0.75f, 4800));
    }

    private SmelterRecipes() {}
}
