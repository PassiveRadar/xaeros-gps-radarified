package org.github.melodiccougar7.gps_for_xaeros.controls;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.github.melodiccougar7.gps_for_xaeros.ModClass;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.BatteryTooltipComponent;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.ClientBatteryTooltipComponent;

@Mod.EventBusSubscriber(modid = ModClass.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(BatteryTooltipComponent.class, ClientBatteryTooltipComponent::new);
    }
}
