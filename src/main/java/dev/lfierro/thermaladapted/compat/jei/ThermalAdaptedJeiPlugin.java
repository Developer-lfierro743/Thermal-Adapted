package dev.lfierro.thermaladapted.compat.jei;

import dev.lfierro.thermaladapted.ThermalAdapted;
import dev.lfierro.thermaladapted.client.screen.RedstoneFurnaceScreen;
import dev.lfierro.thermaladapted.registry.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class ThermalAdaptedJeiPlugin implements IModPlugin {
    private static final Identifier UID =
            Identifier.fromNamespaceAndPath(ThermalAdapted.MOD_ID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(
                RecipeTypes.SMELTING,
                new ItemStack(ModBlocks.REDSTONE_FURNACE.get())
        );
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                RedstoneFurnaceScreen.class,
                79, 34, 24, 16,
                RecipeTypes.SMELTING
        );
    }
}
