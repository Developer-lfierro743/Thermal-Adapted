package dev.lfierro.thermaladapted.item;

import dev.lfierro.thermaladapted.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;

import java.util.function.Consumer;

public class FluxCapacitorItem extends Item {
    public static final int CAPACITY_RF = 500_000;
    public static final int MAX_TRANSFER_RF = 5_000;

    public FluxCapacitorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static EnergyHandler createEnergyHandler(ItemStack stack, ItemAccess access) {
        return new ItemAccessEnergyHandler(access, ModDataComponents.ENERGY_RF.get(), CAPACITY_RF, MAX_TRANSFER_RF, MAX_TRANSFER_RF);
    }

    public static int getStoredRf(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENERGY_RF.get(), 0);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getStoredRf(stack) / CAPACITY_RF);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float ratio = Math.clamp((float) getStoredRf(stack) / CAPACITY_RF, 0.0f, 1.0f);
        return Mth.hsvToRgb(ratio * 0.05f, 1.0f, 1.0f);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.literal(String.format("Charge: %,d / %,d RF", getStoredRf(stack), CAPACITY_RF))
                .withStyle(ChatFormatting.RED));
    }
}
