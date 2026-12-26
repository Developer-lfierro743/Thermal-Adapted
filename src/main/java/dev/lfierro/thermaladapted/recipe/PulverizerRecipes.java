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

public final class PulverizerRecipes {
    public record PulverizerEntry(
            Supplier<? extends ItemLike> input,
            Supplier<? extends ItemLike> primaryOutput,
            int primaryCount,
            @Nullable Supplier<? extends ItemLike> secondaryOutput,
            int secondaryCount,
            float secondaryChance,
            int energyRf
    ) {
        public ItemStack createInputStack() {
            return new ItemStack(input.get());
        }

        public ItemStack createPrimaryStack() {
            return new ItemStack(primaryOutput.get(), primaryCount);
        }

        public ItemStack createSecondaryStack() {
            return secondaryOutput == null ? ItemStack.EMPTY : new ItemStack(secondaryOutput.get(), secondaryCount);
        }
    }

    private static final List<PulverizerEntry> ENTRIES = new ArrayList<>();
    private static boolean initialized = false;

    public static List<PulverizerEntry> getAll() {
        ensureInitialized();
        return Collections.unmodifiableList(ENTRIES);
    }

    public static @Nullable PulverizerEntry findMatch(ItemStack inputStack) {
        if (inputStack.isEmpty()) return null;
        ensureInitialized();
        Item item = inputStack.getItem();
        for (PulverizerEntry entry : ENTRIES) {
            if (entry.input().get().asItem() == item) {
                return entry;
            }
        }
        return null;
    }

    private static void ensureInitialized() {
        if (initialized) return;
        initialized = true;

        // Thermal Ores -> 2x Dust + Authentic Secondary Byproduct
        addOre(ModItems.TIN_ORE, ModItems.TIN_DUST, ModItems.APATITE_DUST, 0.10f);
        addOre(ModItems.DEEPSLATE_TIN_ORE, ModItems.TIN_DUST, ModItems.APATITE_DUST, 0.15f);
        addRaw(ModItems.RAW_TIN, ModItems.TIN_DUST, ModItems.APATITE_DUST, 0.05f);

        addOre(ModItems.LEAD_ORE, ModItems.LEAD_DUST, ModItems.SILVER_DUST, 0.10f);
        addOre(ModItems.DEEPSLATE_LEAD_ORE, ModItems.LEAD_DUST, ModItems.SILVER_DUST, 0.15f);
        addRaw(ModItems.RAW_LEAD, ModItems.LEAD_DUST, ModItems.SILVER_DUST, 0.10f);

        addOre(ModItems.SILVER_ORE, ModItems.SILVER_DUST, ModItems.LEAD_DUST, 0.10f);
        addOre(ModItems.DEEPSLATE_SILVER_ORE, ModItems.SILVER_DUST, ModItems.LEAD_DUST, 0.15f);
        addRaw(ModItems.RAW_SILVER, ModItems.SILVER_DUST, ModItems.LEAD_DUST, 0.10f);

        addOre(ModItems.NICKEL_ORE, ModItems.NICKEL_DUST, ModItems.COPPER_GEAR, 0.0f);
        ENTRIES.remove(ENTRIES.size() - 1);
        addOre(ModItems.NICKEL_ORE, ModItems.NICKEL_DUST, () -> Items.RAW_COPPER, 0.10f);
        addOre(ModItems.DEEPSLATE_NICKEL_ORE, ModItems.NICKEL_DUST, () -> Items.RAW_COPPER, 0.15f);
        addRaw(ModItems.RAW_NICKEL, ModItems.NICKEL_DUST, null, 0.0f);

        // Vanilla Ores -> Thermal Dusts + Secondary Byproducts
        addOre(() -> Items.IRON_ORE, () -> Items.RAW_IRON, ModItems.NICKEL_DUST, 0.10f);
        addOre(() -> Items.DEEPSLATE_IRON_ORE, () -> Items.RAW_IRON, ModItems.NICKEL_DUST, 0.15f);
        addOre(() -> Items.COPPER_ORE, () -> Items.RAW_COPPER, () -> Items.GOLD_NUGGET, 0.15f);
        addOre(() -> Items.DEEPSLATE_COPPER_ORE, () -> Items.RAW_COPPER, () -> Items.GOLD_NUGGET, 0.20f);
        addOre(() -> Items.GOLD_ORE, () -> Items.RAW_GOLD, ModItems.CINNABAR, 0.10f);
        addOre(() -> Items.DEEPSLATE_GOLD_ORE, () -> Items.RAW_GOLD, ModItems.CINNABAR, 0.15f);

        // Mineral & Gem Ores
        addOre(ModItems.APATITE_ORE, ModItems.APATITE, ModItems.APATITE_DUST, 0.25f);
        addOre(ModItems.DEEPSLATE_APATITE_ORE, ModItems.APATITE, ModItems.APATITE_DUST, 0.35f);
        addOre(ModItems.CINNABAR_ORE, ModItems.CINNABAR, () -> Items.REDSTONE, 0.25f);
        addOre(ModItems.DEEPSLATE_CINNABAR_ORE, ModItems.CINNABAR, () -> Items.REDSTONE, 0.35f);
        addOre(ModItems.NITER_ORE, ModItems.NITER, ModItems.NITER_DUST, 0.25f);
        addOre(ModItems.DEEPSLATE_NITER_ORE, ModItems.NITER, ModItems.NITER_DUST, 0.35f);
        addOre(ModItems.SULFUR_ORE, ModItems.SULFUR, ModItems.SULFUR_DUST, 0.25f);
        addOre(ModItems.DEEPSLATE_SULFUR_ORE, ModItems.SULFUR, ModItems.SULFUR_DUST, 0.35f);
        addOre(ModItems.SULFUR_ORE_NETHERRACK, ModItems.SULFUR, ModItems.SULFUR_DUST, 0.35f);
        addOre(ModItems.RUBY_ORE, ModItems.RUBY, ModItems.RUBY_DUST, 0.15f);
        addOre(ModItems.DEEPSLATE_RUBY_ORE, ModItems.RUBY, ModItems.RUBY_DUST, 0.20f);
        addOre(ModItems.SAPPHIRE_ORE, ModItems.SAPPHIRE, ModItems.SAPPHIRE_DUST, 0.15f);
        addOre(ModItems.DEEPSLATE_SAPPHIRE_ORE, ModItems.SAPPHIRE, ModItems.SAPPHIRE_DUST, 0.20f);

        // Ingots & Gems -> 1x Dust
        addCrush(ModItems.TIN_INGOT, ModItems.TIN_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.LEAD_INGOT, ModItems.LEAD_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.SILVER_INGOT, ModItems.SILVER_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.NICKEL_INGOT, ModItems.NICKEL_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.BRONZE_INGOT, ModItems.BRONZE_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.INVAR_INGOT, ModItems.INVAR_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.ELECTRUM_INGOT, ModItems.ELECTRUM_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.CONSTANTAN_INGOT, ModItems.CONSTANTAN_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.RUBY, ModItems.RUBY_DUST, 1, null, 0.0f, 1600);
        addCrush(ModItems.SAPPHIRE, ModItems.SAPPHIRE_DUST, 1, null, 0.0f, 1600);

        // Classic Cobblestone -> Gravel -> Sand chain
        addCrush(() -> Items.COBBLESTONE, () -> Items.GRAVEL, 1, () -> Items.SAND, 0.10f, 1600);
        addCrush(() -> Items.GRAVEL, () -> Items.SAND, 1, () -> Items.FLINT, 0.15f, 1600);
        addCrush(() -> Items.SANDSTONE, () -> Items.SAND, 2, ModItems.NITER_DUST, 0.20f, 1600);
        addCrush(() -> Items.RED_SANDSTONE, () -> Items.RED_SAND, 2, ModItems.NITER_DUST, 0.20f, 1600);
        addCrush(() -> Items.BONE, () -> Items.BONE_MEAL, 6, null, 0.0f, 1200);
        addCrush(() -> Items.BLAZE_ROD, () -> Items.BLAZE_POWDER, 4, ModItems.SULFUR_DUST, 0.50f, 2000);
    }

    private static void addOre(Supplier<? extends ItemLike> ore, Supplier<? extends ItemLike> dust, @Nullable Supplier<? extends ItemLike> sec, float secChance) {
        ENTRIES.add(new PulverizerEntry(ore, dust, 2, sec, 1, secChance, 3000));
    }

    private static void addRaw(Supplier<? extends ItemLike> raw, Supplier<? extends ItemLike> dust, @Nullable Supplier<? extends ItemLike> sec, float secChance) {
        ENTRIES.add(new PulverizerEntry(raw, dust, 2, sec, 1, secChance, 2400));
    }

    private static void addCrush(Supplier<? extends ItemLike> in, Supplier<? extends ItemLike> out, int count, @Nullable Supplier<? extends ItemLike> sec, float secChance, int rf) {
        ENTRIES.add(new PulverizerEntry(in, out, count, sec, 1, secChance, rf));
    }

    private PulverizerRecipes() {}
}
