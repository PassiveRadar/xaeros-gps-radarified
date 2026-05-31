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
    public static final RegistryObject<CreativeModeTab> GPS_TAB = CREATIVE_TABS.register("gps_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gps_for_xaeros"))
                    .icon(() -> new ItemStack(ItemRegistry.GPS.get()))
                    .displayItems((parameters, output) -> {
                        // GPS
                        output.accept(ItemRegistry.GPS.get());

                        // Full rechargeable battery
                        ItemStack fullRBattery = new ItemStack(ItemRegistry.RECHARGEABLE_BATTERY.get());
                        ItemBattery batteryRItem = (ItemBattery) fullRBattery.getItem();
                        batteryRItem.setEnergy(fullRBattery, batteryRItem.getCapacity());
                        output.accept(fullRBattery);

                        // Full battery
                        ItemStack fullBattery = new ItemStack(ItemRegistry.BATTERY.get());
                        ItemBattery batteryItem = (ItemBattery) fullBattery.getItem();
                        batteryItem.setEnergy(fullBattery, batteryItem.getCapacity());
                        output.accept(fullBattery);

                        // Empty rechargeable battery
                        ItemStack emptyRBattery = new ItemStack(ItemRegistry.RECHARGEABLE_BATTERY.get());
                        ItemBattery emptyRBatteryItem = (ItemBattery) fullRBattery.getItem();
                        emptyRBatteryItem.setEnergy(fullRBattery, 0);
                        output.accept(emptyRBattery);

                        // Empty battery
                        ItemStack emptyBattery = new ItemStack(ItemRegistry.BATTERY.get());
                        ItemBattery emptyBatteryItem = (ItemBattery) emptyBattery.getItem();
                        batteryItem.setEnergy(emptyBattery, emptyBatteryItem.getCapacity());
                        output.accept(emptyBattery);
                    })
                    .build());
}
