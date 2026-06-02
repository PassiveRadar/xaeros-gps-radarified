package org.github.melodiccougar7.gps_for_xaeros.energy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class EnergyState {
    private static final String TAG_ENERGY = "Energy";

    private EnergyState() {
    }

    public static int getEnergy(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? Math.max(0, tag.getInt(TAG_ENERGY)) : 0;
    }

    public static void setEnergy(ItemStack stack, int energy, int maxEnergy) {
        int clamped = Math.max(0, Math.min(energy, Math.max(0, maxEnergy)));
        stack.getOrCreateTag().putInt(TAG_ENERGY, clamped);
    }

    public static int receive(ItemStack stack, int amount, int maxEnergy, int maxReceive, boolean simulate) {
        if (amount <= 0 || maxReceive <= 0 || maxEnergy <= 0) {
            return 0;
        }
        int stored = getEnergy(stack);
        int accepted = Math.min(Math.min(amount, maxReceive), maxEnergy - stored);
        if (accepted > 0 && !simulate) {
            setEnergy(stack, stored + accepted, maxEnergy);
        }
        return accepted;
    }

    public static int extract(ItemStack stack, int amount, int maxExtract, boolean simulate) {
        if (amount <= 0 || maxExtract <= 0) {
            return 0;
        }
        int stored = getEnergy(stack);
        int removed = Math.min(Math.min(amount, maxExtract), stored);
        if (removed > 0 && !simulate) {
            setEnergy(stack, stored - removed, Integer.MAX_VALUE);
        }
        return removed;
    }
}