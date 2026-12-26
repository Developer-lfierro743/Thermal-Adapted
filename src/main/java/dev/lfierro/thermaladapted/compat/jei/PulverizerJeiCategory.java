package dev.lfierro.thermaladapted.compat.jei;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.recipe.PulverizerRecipes;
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

public class PulverizerJeiCategory implements IRecipeCategory<PulverizerRecipes.PulverizerEntry> {
    public static final IRecipeType<PulverizerRecipes.PulverizerEntry> RECIPE_TYPE =
            IRecipeType.create(ThermalAdapted.MOD_ID, "pulverizer", PulverizerRecipes.PulverizerEntry.class);

    private final IDrawable icon;

    public PulverizerJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.PULVERIZER.get()));
    }

    @Override
    public IRecipeType<PulverizerRecipes.PulverizerEntry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.thermal_adapted.pulverizer");
    }

    @Override
    public int getWidth() {
        return 120;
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
    public void setRecipe(IRecipeLayoutBuilder builder, PulverizerRecipes.PulverizerEntry recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 14, 18)
                .add(recipe.createInputStack());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 76, 8)
                .add(recipe.createPrimaryStack());

        ItemStack secondary = recipe.createSecondaryStack();
        if (!secondary.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 76, 30)
                    .add(secondary);
        }
    }

    @Override
    public void draw(PulverizerRecipes.PulverizerEntry recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        graphics.text(font, Component.literal("->"), 46, 22, 0xFF404040, false);
        graphics.text(font, Component.literal(String.format("%,d RF", recipe.energyRf())), 8, 44, 0xFF555555, false);
        if (!recipe.createSecondaryStack().isEmpty() && recipe.secondaryChance() > 0f) {
            graphics.text(font, Component.literal(Math.round(recipe.secondaryChance() * 100) + "%"), 96, 34, 0xFF555555, false);
        }
    }
}
