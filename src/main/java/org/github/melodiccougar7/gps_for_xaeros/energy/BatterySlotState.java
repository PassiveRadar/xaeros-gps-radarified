package org.github.melodiccougar7.gps_for_xaeros.energy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class BatterySlotState {
    private static final String TAG_BATTERIES = "Batteries";
    private static final String TAG_BATTERY_LEGACY = "Battery";

    private BatterySlotState() {
    }

    public static boolean hasBattery(ItemStack hostStack) {
        return !getBatteries(hostStack).isEmpty();
    }

    public static ItemStack getBattery(ItemStack hostStack) {
        List<ItemStack> batteries = getBatteries(hostStack);
        return batteries.isEmpty() ? ItemStack.EMPTY : batteries.get(0);
    }

    public static List<ItemStack> getBatteries(ItemStack hostStack) {
        CompoundTag tag = hostStack.getTag();
        if (tag == null) {
            return List.of();
        }
        if (tag.contains(TAG_BATTERIES, Tag.TAG_LIST)) {
            ListTag listTag = tag.getList(TAG_BATTERIES, Tag.TAG_COMPOUND);
            List<ItemStack> batteries = new ArrayList<>(listTag.size());
            for (int i = 0; i < listTag.size(); i++) {
                ItemStack stack = ItemStack.of(listTag.getCompound(i));
                if (!stack.isEmpty()) {
                    stack.setCount(1);
                    batteries.add(stack);
                }
            }
            return batteries;
        }

        // Migration path for older single-battery format.
        if (tag.contains(TAG_BATTERY_LEGACY, Tag.TAG_COMPOUND)) {
            ItemStack legacy = ItemStack.of(tag.getCompound(TAG_BATTERY_LEGACY));
            if (!legacy.isEmpty()) {
                legacy.setCount(1);
                return List.of(legacy);
            }
        }
        return List.of();
    }

    public static void setBattery(ItemStack hostStack, ItemStack battery) {
        if (battery.isEmpty()) {
            setBatteries(hostStack, List.of());
        } else {
            setBatteries(hostStack, List.of(battery));
        }
    }

    public static void setBatteries(ItemStack hostStack, List<ItemStack> batteries) {
        if (batteries.isEmpty()) {
            clearBatteries(hostStack);
            return;
        }
        ListTag listTag = new ListTag();
        for (ItemStack battery : batteries) {
            if (battery.isEmpty()) {
                continue;
            }
            ItemStack single = battery.copy();
            single.setCount(1);
            listTag.add(single.save(new CompoundTag()));
        }
        if (listTag.isEmpty()) {
            clearBatteries(hostStack);
            return;
        }
        hostStack.getOrCreateTag().put(TAG_BATTERIES, listTag);
    }

    public static boolean addBattery(ItemStack hostStack, ItemStack battery, int maxSlots) {
        if (battery.isEmpty() || maxSlots <= 0) {
            return false;
        }
        List<ItemStack> batteries = new ArrayList<>(getBatteries(hostStack));
        if (batteries.size() >= maxSlots) {
            return false;
        }
        ItemStack single = battery.copy();
        single.setCount(1);
        batteries.add(single);
        setBatteries(hostStack, batteries);
        return true;
    }

    public static ItemStack removeBattery(ItemStack hostStack) {
        return removeBattery(hostStack, 0);
    }

    public static ItemStack removeLastBattery(ItemStack hostStack) {
        List<ItemStack> batteries = new ArrayList<>(getBatteries(hostStack));
        if (batteries.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = batteries.remove(batteries.size() - 1);
        setBatteries(hostStack, batteries);
        return removed;
    }

    public static ItemStack removeBattery(ItemStack hostStack, int index) {
        List<ItemStack> batteries = new ArrayList<>(getBatteries(hostStack));
        if (index < 0 || index >= batteries.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = batteries.remove(index);
        setBatteries(hostStack, batteries);
        return removed;
    }

    private static void clearBatteries(ItemStack hostStack) {
        CompoundTag tag = hostStack.getTag();
        if (tag == null) {
            return;
        }
        tag.remove(TAG_BATTERIES);
        tag.remove(TAG_BATTERY_LEGACY);
        if (tag.isEmpty()) {
            hostStack.setTag(null);
        }
    }
}