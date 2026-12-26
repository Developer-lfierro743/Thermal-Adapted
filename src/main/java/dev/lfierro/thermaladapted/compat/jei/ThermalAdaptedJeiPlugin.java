package dev.lfierro.thermaladapted.compat.jei;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.client.screen.InductionSmelterScreen;
import dev.lfierro.thermaladapted.client.screen.PulverizerScreen;
import dev.lfierro.thermaladapted.client.screen.RedstoneFurnaceScreen;
import dev.lfierro.thermaladapted.recipe.PulverizerRecipes;
import dev.lfierro.thermaladapted.recipe.SmelterRecipes;
import dev.lfierro.thermaladapted.registry.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class ThermalAdaptedJeiPlugin implements IModPlugin {
    private static final Identifier UID =
            Identifier.fromNamespaceAndPath(ThermalAdapted.MOD_ID, "jei_plugin");

    static {
        ThermalJeiRegistry.registerVanillaCatalyst(ModBlocks.REDSTONE_FURNACE, ThermalJeiRegistry.VanillaRecipeKind.SMELTING);
        ThermalJeiRegistry.registerVanillaClickArea(RedstoneFurnaceScreen.class, 79, 34, 24, 16, ThermalJeiRegistry.VanillaRecipeKind.SMELTING);
    }

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new PulverizerJeiCategory(guiHelper),
                new SmelterJeiCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PulverizerJeiCategory.RECIPE_TYPE, PulverizerRecipes.getAll());
        registration.addRecipes(SmelterJeiCategory.RECIPE_TYPE, SmelterRecipes.getAll());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (var entry : ThermalJeiRegistry.getCatalysts()) {
            registration.addCraftingStation(resolveType(entry.kind()), new ItemStack(entry.item().get()));
        }
        registration.addCraftingStation(PulverizerJeiCategory.RECIPE_TYPE, new ItemStack(ModBlocks.PULVERIZER.get()));
        registration.addCraftingStation(SmelterJeiCategory.RECIPE_TYPE, new ItemStack(ModBlocks.INDUCTION_SMELTER.get()));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        for (var area : ThermalJeiRegistry.getClickAreas()) {
            registration.addRecipeClickArea(area.screenClass(), area.x(), area.y(), area.width(), area.height(), resolveType(area.kind()));
        }
        registration.addRecipeClickArea(PulverizerScreen.class, 72, 35, 24, 16, PulverizerJeiCategory.RECIPE_TYPE);
        registration.addRecipeClickArea(InductionSmelterScreen.class, 96, 35, 24, 16, SmelterJeiCategory.RECIPE_TYPE);
    }

    private static IRecipeType<?> resolveType(ThermalJeiRegistry.VanillaRecipeKind kind) {
        return switch (kind) {
            case SMELTING -> RecipeTypes.SMELTING;
            case BLASTING -> RecipeTypes.BLASTING;
            case SMOKING -> RecipeTypes.SMOKING;
            case CRAFTING -> RecipeTypes.CRAFTING;
            case FUEL -> RecipeTypes.SMELTING;
        };
    }
}
