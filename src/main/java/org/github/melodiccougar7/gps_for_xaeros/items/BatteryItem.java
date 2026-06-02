package org.github.melodiccougar7.gps_for_xaeros.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.GPSTooltipHelper;
import org.github.melodiccougar7.gps_for_xaeros.energy.EnergyState;
import org.github.melodiccougar7.gps_for_xaeros.energy.EnergyTransferService;
import org.github.melodiccougar7.gps_for_xaeros.energy.IEnergyCapability;

import javax.annotation.Nullable;
import java.util.List;

public class BatteryItem extends Item implements IEnergyCapability {
    private static final String TAG_INITIALIZED = "EnergyInitialized";
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;
    private final int selfRechargePerTick;
    private final boolean startsFull;

    public BatteryItem(Properties properties, int capacity, int maxReceive, int maxExtract, int selfRechargePerTick) {
        this(properties, capacity, maxReceive, maxExtract, selfRechargePerTick, false);
    }

    public BatteryItem(Properties properties, int capacity, int maxReceive, int maxExtract, int selfRechargePerTick,
                       boolean startsFull) {
        super(properties.stacksTo(1));
        this.capacity = Math.max(0, capacity);
        this.maxReceive = Math.max(0, maxReceive);
        this.maxExtract = Math.max(0, maxExtract);
        this.selfRechargePerTick = Math.max(0, selfRechargePerTick);
        this.startsFull = startsFull;
    }

    @Override
    public int receiveEnergy(ItemStack stack, int maxReceive, boolean simulate) {
        ensureInitializedEnergy(stack);
        return EnergyState.receive(stack, maxReceive, capacity, Math.min(maxReceive, this.maxReceive), simulate);
    }

    @Override
    public int extractEnergy(ItemStack stack, int maxExtract, boolean simulate) {
        ensureInitializedEnergy(stack);
        return EnergyState.extract(stack, maxExtract, Math.min(maxExtract, this.maxExtract), simulate);
    }

    @Override
    public int getEnergyStored(ItemStack stack) {
        ensureInitializedEnergy(stack);
        return EnergyState.getEnergy(stack);
    }

    @Override
    public int getMaxEnergyStored(ItemStack stack) {
        return capacity;
    }

    @Override
    public int getMaxReceive(ItemStack stack) {
        return maxReceive;
    }

    @Override
    public int getMaxExtract(ItemStack stack) {
        return maxExtract;
    }

    @Override
    public int getSelfRechargePerTick(ItemStack stack) {
        return selfRechargePerTick;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        ensureInitializedEnergy(stack);
        if (!level.isClientSide()) {
            EnergyTransferService.tickSelfRecharge(this, stack);
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getMaxEnergyStored(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int max = getMaxEnergyStored(stack);
        if (max <= 0) {
            return 0;
        }
        int stored = getEnergyStored(stack);
        return Math.round((13.0F * stored) / (float) max);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF0000;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ensureInitializedEnergy(stack);
        int stored = getEnergyStored(stack);
        int max = getMaxEnergyStored(stack);
        
        if (!GPSTooltipHelper.isShiftDown()) {
            int pct = max <= 0 ? 0 : (int) Math.round((stored * 100.0D) / max);
            tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.percent", pct).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(GPSTooltipHelper.holdShift(false));
        } else {
            tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.charge_exact", stored, max).withStyle(ChatFormatting.DARK_GRAY));
            if (selfRechargePerTick > 0) {
                tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.self_recharge", selfRechargePerTick).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    private void ensureInitializedEnergy(ItemStack stack) {
        if (!startsFull) {
            return;
        }
        if (stack.getOrCreateTag().getBoolean(TAG_INITIALIZED)) {
            return;
        }
        EnergyState.setEnergy(stack, capacity, capacity);
        stack.getOrCreateTag().putBoolean(TAG_INITIALIZED, true);
    }
}
