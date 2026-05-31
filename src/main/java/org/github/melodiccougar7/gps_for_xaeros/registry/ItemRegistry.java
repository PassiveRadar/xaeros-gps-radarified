package org.github.melodiccougar7.gps_for_xaeros.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.github.melodiccougar7.gps_for_xaeros.ModClass;
import org.github.melodiccougar7.gps_for_xaeros.items.GPSItem;
import org.github.melodiccougar7.gps_for_xaeros.items.ItemBattery;

import static org.github.melodiccougar7.gps_for_xaeros.ModClass.MODID;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final RegistryObject<Item> GPS = ITEMS.register("gps", () -> new GPSItem());
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery", () -> new ItemBattery(new Item.Properties().stacksTo(64), 1000, 100, 1000, false));
    public static final RegistryObject<Item> RECHARGEABLE_BATTERY = ITEMS.register("rechargeable_battery", () -> new ItemBattery(new Item.Properties().stacksTo(64), 1000, 100, 1000, true));
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModClass.MODID);
    enum energyType {
        EMPTY,
        FULL
    }
    private static ItemStack addElementWithEnergyToTab(ItemStack batteryItem, energyType type) {
        ItemBattery itemBattery = (ItemBattery) batteryItem.getItem();
        if (type == energyType.FULL) {
            itemBattery.setEnergy(batteryItem, itemBattery.getCapacity());
        }
        else if (type == energyType.EMPTY) {
            itemBattery.setEnergy(batteryItem, 0);
        }
       return batteryItem;
    }
    public static final RegistryObject<CreativeModeTab> GPS_TAB = CREATIVE_TABS.register("gps_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gps_for_xaeros"))
                    .icon(() -> new ItemStack(ItemRegistry.GPS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ItemRegistry.GPS.get());
                        output.accept(addElementWithEnergyToTab(ItemRegistry.BATTERY.get().getDefaultInstance(), energyType.EMPTY));
                        output.accept(addElementWithEnergyToTab(ItemRegistry.BATTERY.get().getDefaultInstance(), energyType.FULL));
                        output.accept(addElementWithEnergyToTab(ItemRegistry.RECHARGEABLE_BATTERY.get().getDefaultInstance(), energyType.EMPTY));
                        output.accept(addElementWithEnergyToTab(ItemRegistry.RECHARGEABLE_BATTERY.get().getDefaultInstance(), energyType.FULL));
                    })
                    .build());
}
