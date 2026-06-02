package org.github.melodiccougar7.gps_for_xaeros.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;
import org.github.melodiccougar7.gps_for_xaeros.GPSMod;
import org.github.melodiccougar7.gps_for_xaeros.items.BatteryPoweredItem;

public class NoBatteryDecorator implements IItemDecorator {
    public static final NoBatteryDecorator INSTANCE = new NoBatteryDecorator();
    private static final ResourceLocation NO_BATTERY_OVERLAY = ResourceLocation.fromNamespaceAndPath(GPSMod.MODID, "textures/overlay/no_battery_overlay.png");

    private NoBatteryDecorator() {
    }

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        if (stack.getItem() instanceof BatteryPoweredItem batteryPoweredItem) {
            if (batteryPoweredItem.getMaxEnergyStored(stack) == 0 && !batteryPoweredItem.hasBattery(stack)) {
                RenderSystem.enableBlend();
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0, 0, 200);
                guiGraphics.blit(NO_BATTERY_OVERLAY, xOffset, yOffset, 0, 0, 16, 16, 16, 16);
                guiGraphics.pose().popPose();
                RenderSystem.disableBlend();
                return true;
            }
        }
        return false;
    }
}
