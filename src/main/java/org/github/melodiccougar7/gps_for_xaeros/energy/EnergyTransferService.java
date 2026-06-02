package org.github.melodiccougar7.gps_for_xaeros.energy;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class EnergyTransferService {
    private EnergyTransferService() {
    }

    public static int tickSelfRecharge(IEnergyCapability energyItem, ItemStack stack, int rechargePerTick) {
        if (rechargePerTick <= 0) {
            return 0;
        }
        return energyItem.receiveEnergy(stack, rechargePerTick, false);
    }

    public static int tickSelfRecharge(IEnergyCapability energyItem, ItemStack stack) {
        return tickSelfRecharge(energyItem, stack, energyItem.getSelfRechargePerTick(stack));
    }

    public static int tickBatteryToHost(IEnergyCapability host, ItemStack hostStack, int transferRate) {
        if (transferRate <= 0) {
            return 0;
        }
        List<ItemStack> batteries = new ArrayList<>(BatterySlotState.getBatteries(hostStack));
        if (batteries.isEmpty()) {
            return 0;
        }

        int hostRoom = host.getMaxEnergyStored(hostStack) - host.getEnergyStored(hostStack);
        if (hostRoom <= 0) {
            return 0;
        }

        int remainingTransfer = Math.min(hostRoom, transferRate);
        int totalInserted = 0;
        boolean changed = false;

        for (ItemStack battery : batteries) {
            if (remainingTransfer <= 0) {
                break;
            }
            if (!(battery.getItem() instanceof IEnergyCapability batteryCap)) {
                continue;
            }
            int hostReceiveLimit = host.getMaxReceive(hostStack);
            if (hostReceiveLimit <= 0) {
                break;
            }

            int wanted = Math.min(remainingTransfer, hostReceiveLimit);
            int extracted = batteryCap.extractEnergy(battery, wanted, false);
            if (extracted <= 0) {
                continue;
            }
            int inserted = host.receiveEnergy(hostStack, extracted, false);
            totalInserted += inserted;
            remainingTransfer -= inserted;
            changed = true;

            if (inserted < extracted) {
                batteryCap.receiveEnergy(battery, extracted - inserted, false);
                break;
            }
        }

        if (changed) {
            BatterySlotState.setBatteries(hostStack, batteries);
        }
        return totalInserted;
    }

    public static int drainFromHostThenBattery(IEnergyCapability host, ItemStack hostStack, int amount, boolean simulate) {
        int extracted = host.extractEnergy(hostStack, amount, simulate);
        if (extracted >= amount) {
            return extracted;
        }

        List<ItemStack> batteries = new ArrayList<>(BatterySlotState.getBatteries(hostStack));
        if (batteries.isEmpty()) {
            return extracted;
        }

        int remaining = amount - extracted;
        int fromBatteries = 0;
        boolean changed = false;
        for (ItemStack battery : batteries) {
            if (remaining <= 0) {
                break;
            }
            if (!(battery.getItem() instanceof IEnergyCapability batteryCap)) {
                continue;
            }
            int fromBattery = batteryCap.extractEnergy(battery, remaining, simulate);
            if (fromBattery > 0) {
                fromBatteries += fromBattery;
                remaining -= fromBattery;
                changed = true;
            }
        }

        if (changed && !simulate) {
            BatterySlotState.setBatteries(hostStack, batteries);
        }
        return extracted + fromBatteries;
    }
}


