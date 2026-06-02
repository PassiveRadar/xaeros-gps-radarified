package org.github.melodiccougar7.gps_for_xaeros.client.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class GPSTooltipHelper {

    private GPSTooltipHelper() {
    }

    public static MutableComponent holdShift(boolean highlighted) {
        ChatFormatting style = highlighted ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY;
        return Component.translatable(
                        "tooltip.gps_for_xaeros.hold_for_details",
                        Component.translatable("tooltip.gps_for_xaeros.key.shift").withStyle(ChatFormatting.GRAY))
                .withStyle(style);
    }

    public static boolean isShiftDown() {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return false;
        }
        try {
            return Screen.hasShiftDown();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
