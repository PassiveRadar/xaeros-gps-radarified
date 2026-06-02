package org.github.melodiccougar7.gps_for_xaeros.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.github.melodiccougar7.gps_for_xaeros.GPSMod;
import org.github.melodiccougar7.gps_for_xaeros.items.BatteryItem;
import org.github.melodiccougar7.gps_for_xaeros.energy.EnergyState;

public class GPSCreativeRegistry {

    enum energyType {
        EMPTY,
        FULL
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GPSMod.MODID);

    public static final RegistryObject<CreativeModeTab> GPS_TAB = CREATIVE_TABS.register("gps_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gps_for_xaeros"))
                    .icon(() -> new ItemStack(GPSItemRegistry.GPS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(GPSItemRegistry.GPS.get());
                        output.accept(addElementWithEnergyToTab(GPSItemRegistry.BATTERY.get().getDefaultInstance(), energyType.EMPTY));
                        output.accept(addElementWithEnergyToTab(GPSItemRegistry.BATTERY.get().getDefaultInstance(), energyType.FULL));
                        output.accept(addElementWithEnergyToTab(GPSItemRegistry.RECHARGEABLE_BATTERY.get().getDefaultInstance(), energyType.EMPTY));
                        output.accept(addElementWithEnergyToTab(GPSItemRegistry.RECHARGEABLE_BATTERY.get().getDefaultInstance(), energyType.FULL));
                    })
                    .build());

    // radar notes cute ig
    private static ItemStack addElementWithEnergyToTab(ItemStack batteryItem, energyType type) {
        BatteryItem itemBattery = (BatteryItem) batteryItem.getItem();
        if (type == energyType.FULL) {
            EnergyState.setEnergy(batteryItem, itemBattery.getMaxEnergyStored(batteryItem), itemBattery.getMaxEnergyStored(batteryItem));
        }
        else if (type == energyType.EMPTY) {
            EnergyState.setEnergy(batteryItem, 0, itemBattery.getMaxEnergyStored(batteryItem));
        }
        return batteryItem;
    }
}
