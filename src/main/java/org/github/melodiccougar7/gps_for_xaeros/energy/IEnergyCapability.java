package org.github.melodiccougar7.gps_for_xaeros.energy;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Radar's overkill energy item capability.
 *
 * Stack aware energy contract used by portable items.
 * Compatible with Forge FE through {@link #asForgeStorage(ItemStack)}.
 *
 */
public interface IEnergyCapability {

    int receiveEnergy(ItemStack stack, int maxReceive, boolean simulate);

    int extractEnergy(ItemStack stack, int maxExtract, boolean simulate);

    int getEnergyStored(ItemStack stack);

    int getMaxEnergyStored(ItemStack stack);

    int getMaxReceive(ItemStack stack);

    int getMaxExtract(ItemStack stack);

    default int getSelfRechargePerTick(ItemStack stack) {
        return 0;
    }

    default boolean canExtract(ItemStack stack) {
        return getMaxExtract(stack) > 0;
    }

    default boolean canReceive(ItemStack stack) {
        return getMaxReceive(stack) > 0;
    }

    default IEnergyStorage asForgeStorage(ItemStack stack) {
        return new IEnergyStorage() {
            @Override
            public int receiveEnergy(int maxReceive, boolean simulate) {
                return IEnergyCapability.this.receiveEnergy(stack, maxReceive, simulate);
            }

            @Override
            public int extractEnergy(int maxExtract, boolean simulate) {
                return IEnergyCapability.this.extractEnergy(stack, maxExtract, simulate);
            }

            @Override
            public int getEnergyStored() {
                return IEnergyCapability.this.getEnergyStored(stack);
            }

            @Override
            public int getMaxEnergyStored() {
                return IEnergyCapability.this.getMaxEnergyStored(stack);
            }

            @Override
            public boolean canExtract() {
                return IEnergyCapability.this.canExtract(stack);
            }

            @Override
            public boolean canReceive() {
                return IEnergyCapability.this.canReceive(stack);
            }
        };
    }
}
