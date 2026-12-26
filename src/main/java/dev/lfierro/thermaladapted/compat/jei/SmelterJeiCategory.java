package dev.lfierro.thermaladapted.compat.jei;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.recipe.SmelterRecipes;
import dev.lfierro.thermaladapted.registry.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SmelterJeiCategory implements IRecipeCategory<SmelterRecipes.SmelterEntry> {
    public static final IRecipeType<SmelterRecipes.SmelterEntry> RECIPE_TYPE =
            IRecipeType.create(ThermalAdapted.MOD_ID, "smelter", SmelterRecipes.SmelterEntry.class);

    private final IDrawable icon;

    public SmelterJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.INDUCTION_SMELTER.get()));
    }

    @Override
    public IRecipeType<SmelterRecipes.SmelterEntry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.thermal_adapted.smelter");
    }

    @Override
    public int getWidth() {
        return 136;
    }

    @Override
    public int getHeight() {
        return 54;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SmelterRecipes.SmelterEntry recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 8, 18).add(recipe.createInputA());
        builder.addSlot(RecipeIngredientRole.INPUT, 28, 18).add(recipe.createInputB());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 88, 8).add(recipe.createPrimary());

        ItemStack secondary = recipe.createSecondary();
        if (!secondary.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 88, 30).add(secondary);
        }
    }

    @Override
    public void draw(SmelterRecipes.SmelterEntry recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        graphics.text(font, Component.literal("->"), 58, 22, 0xFF404040, false);
        graphics.text(font, Component.literal(String.format("%,d RF", recipe.energyRf())), 8, 44, 0xFF555555, false);
        if (!recipe.createSecondary().isEmpty() && recipe.secondaryChance() > 0f) {
            graphics.text(font, Component.literal(Math.round(recipe.secondaryChance() * 100) + "%"), 108, 34, 0xFF555555, false);
        }
    }
}
