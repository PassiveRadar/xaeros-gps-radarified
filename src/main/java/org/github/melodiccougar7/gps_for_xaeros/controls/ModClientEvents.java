package org.github.melodiccougar7.gps_for_xaeros.controls;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.github.melodiccougar7.gps_for_xaeros.GPSMod;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.BatteryTooltipComponent;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.ClientBatteryTooltipComponent;

import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import org.github.melodiccougar7.gps_for_xaeros.client.NoBatteryDecorator;
import org.github.melodiccougar7.gps_for_xaeros.registry.GPSItemRegistry;

@Mod.EventBusSubscriber(modid = GPSMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(BatteryTooltipComponent.class, ClientBatteryTooltipComponent::new);
    }

    @SubscribeEvent
    public static void onRegisterItemDecorations(RegisterItemDecorationsEvent event) {
        for (var entry : GPSItemRegistry.ITEMS.getEntries()) {
            if (entry.get() instanceof org.github.melodiccougar7.gps_for_xaeros.items.BatteryPoweredItem) {
                event.register(entry.get(), NoBatteryDecorator.INSTANCE);
            }
        }
    }
}
