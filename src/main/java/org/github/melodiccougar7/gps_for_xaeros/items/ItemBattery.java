package org.github.melodiccougar7.gps_for_xaeros.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ItemBattery extends AbstractEnergyItem {

    public ItemBattery(Properties properties,
                       int capacity,
                       int transferRate,
                       int initialCapacity,
                       boolean allowRecharge) {
        super(properties, capacity, transferRate, allowRecharge, true, initialCapacity);
    }

    @Override
    public void appendHoverText(ItemStack stack,
                                @Nullable Level level,
                                List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        int energy = getEnergy(stack);
        tooltipComponents.add(Component.translatable("tooltip.gps_for_xaeros.charge")
                .withStyle(ChatFormatting.YELLOW)
                .append(energy + " / " + getCapacity()));
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(Item.MAX_BAR_WIDTH * getEnergy(stack) / getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float ratio = (float) getEnergy(stack) / getCapacity();
        int r = (int) (255 * (1.0f - ratio));
        int g = (int) (255 * ratio);
        int b = (int) (200 * ratio);
        return (r << 16) | (g << 8) | b;
    }
}