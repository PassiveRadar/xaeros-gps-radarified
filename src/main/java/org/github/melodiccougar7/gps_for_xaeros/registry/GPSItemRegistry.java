package org.github.melodiccougar7.gps_for_xaeros.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.github.melodiccougar7.gps_for_xaeros.items.GPSItem;
import org.github.melodiccougar7.gps_for_xaeros.items.BatteryItem;

import static org.github.melodiccougar7.gps_for_xaeros.GPSMod.MODID;

public class GPSItemRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> GPS = ITEMS.register("gps", GPSItem::new);
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery", () -> new BatteryItem(new Item.Properties(), 1000, 100, 1000, 0, false));
    public static final RegistryObject<Item> RECHARGEABLE_BATTERY = ITEMS.register("rechargeable_battery", () -> new BatteryItem(new Item.Properties(), 1000, 100, 1000, 0, true));

}
