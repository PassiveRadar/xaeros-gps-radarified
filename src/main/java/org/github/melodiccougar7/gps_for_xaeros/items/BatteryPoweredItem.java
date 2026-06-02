package org.github.melodiccougar7.gps_for_xaeros.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.SlotAccess;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.BatteryTooltipComponent;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.GPSTooltipHelper;
import org.github.melodiccougar7.gps_for_xaeros.energy.BatterySlotState;
import org.github.melodiccougar7.gps_for_xaeros.energy.EnergyState;
import org.github.melodiccougar7.gps_for_xaeros.energy.EnergyTransferService;
import org.github.melodiccougar7.gps_for_xaeros.energy.IEnergyCapability;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BatteryPoweredItem extends Item implements IEnergyCapability {
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;
    private final int selfRechargePerTick;
    private final int batteryToHostTransferPerTick;
    private final int batterySlots;

    public BatteryPoweredItem(Properties properties, int capacity, int maxReceive, int maxExtract,
                              int selfRechargePerTick, int batteryToHostTransferPerTick) {
        this(properties, capacity, maxReceive, maxExtract, selfRechargePerTick, batteryToHostTransferPerTick, 1);
    }

    public BatteryPoweredItem(Properties properties, int capacity, int maxReceive, int maxExtract,
                              int selfRechargePerTick, int batteryToHostTransferPerTick, int batterySlots) {
        super(properties);
        this.capacity = Math.max(0, capacity);
        this.maxReceive = Math.max(0, maxReceive);
        this.maxExtract = Math.max(0, maxExtract);
        this.selfRechargePerTick = Math.max(0, selfRechargePerTick);
        this.batteryToHostTransferPerTick = Math.max(0, batteryToHostTransferPerTick);
        this.batterySlots = Math.max(1, batterySlots);
    }

    @Override
    public int receiveEnergy(ItemStack stack, int maxReceive, boolean simulate) {
        return EnergyState.receive(stack, maxReceive, capacity, Math.min(maxReceive, this.maxReceive), simulate);
    }

    @Override
    public int extractEnergy(ItemStack stack, int maxExtract, boolean simulate) {
        return EnergyState.extract(stack, maxExtract, Math.min(maxExtract, this.maxExtract), simulate);
    }

    @Override
    public int getEnergyStored(ItemStack stack) {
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
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

    public int getBatterySlots() {
        return batterySlots;
    }

    public boolean hasBattery(ItemStack hostStack) {
        return BatterySlotState.hasBattery(hostStack);
    }

    public ItemStack getBattery(ItemStack hostStack) {
        return BatterySlotState.getBattery(hostStack);
    }

    public List<ItemStack> getBatteries(ItemStack hostStack) {
        return BatterySlotState.getBatteries(hostStack);
    }

    protected boolean canAcceptBattery(ItemStack batteryStack) {
        return batteryStack.getItem() instanceof BatteryItem;
    }

    public int getCombinedEnergyStored(ItemStack hostStack) {
        int total = getEnergyStored(hostStack);
        for (ItemStack battery : getBatteries(hostStack)) {
            if (battery.getItem() instanceof IEnergyCapability batteryCap) {
                total += batteryCap.getEnergyStored(battery);
            }
        }
        return total;
    }

    public int getCombinedMaxEnergy(ItemStack hostStack) {
        int total = getMaxEnergyStored(hostStack);
        for (ItemStack battery : getBatteries(hostStack)) {
            if (battery.getItem() instanceof IEnergyCapability batteryCap) {
                total += batteryCap.getMaxEnergyStored(battery);
            }
        }
        return total;
    }

    public int extractForAction(ItemStack hostStack, int amount, boolean simulate) {
        return EnergyTransferService.drainFromHostThenBattery(this, hostStack, amount, simulate);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide()) {
            EnergyTransferService.tickSelfRecharge(this, stack);

            List<ItemStack> batteries = new ArrayList<>(getBatteries(stack));
            boolean changed = false;
            for (ItemStack battery : batteries) {
                if (battery.getItem() instanceof IEnergyCapability batteryCap) {
                    int recharged = EnergyTransferService.tickSelfRecharge(batteryCap, battery);
                    if (recharged > 0) {
                        changed = true;
                    }
                }
            }
            if (changed) {
                BatterySlotState.setBatteries(stack, batteries);
            }

            EnergyTransferService.tickBatteryToHost(this, stack, batteryToHostTransferPerTick);
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack incoming, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }

        if (incoming.isEmpty()) {
            if (!hasBattery(stack)) {
                return false;
            }
            access.set(BatterySlotState.removeLastBattery(stack));
            return true;
        }

        if (!canAcceptBattery(incoming)) {
            return false;
        }

        ItemStack singleBattery = incoming.copy();
        singleBattery.setCount(1);
        if (!BatterySlotState.addBattery(stack, singleBattery, batterySlots)) {
            if (hasBattery(stack) && incoming.getCount() == 1) {
                ItemStack removed = BatterySlotState.removeLastBattery(stack);
                BatterySlotState.addBattery(stack, singleBattery, batterySlots);
                access.set(removed);
                slot.setChanged();
                return true;
            }
            return false;
        }
        incoming.shrink(1);
        slot.setChanged();
        return true;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }

        ItemStack slotStack = slot.getItem();
        if (!slotStack.isEmpty()) {
            if (!canAcceptBattery(slotStack)) {
                return false;
            }

            ItemStack singleBattery = slotStack.copy();
            singleBattery.setCount(1);
            if (!BatterySlotState.addBattery(stack, singleBattery, batterySlots)) {
                if (hasBattery(stack) && slotStack.getCount() == 1) {
                    ItemStack removed = BatterySlotState.removeLastBattery(stack);
                    BatterySlotState.addBattery(stack, singleBattery, batterySlots);
                    slot.set(removed);
                    slot.setChanged();
                    return true;
                }
                return false;
            }
            slotStack.shrink(1);
            slot.setChanged();
            return true;
        }

        if (!hasBattery(stack)) {
            return false;
        }

        ItemStack removed = BatterySlotState.removeLastBattery(stack);
        ItemStack remainder = slot.safeInsert(removed);
        if (!remainder.isEmpty()) {
            BatterySlotState.addBattery(stack, remainder, batterySlots);
        }
        slot.setChanged();
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() || !hasBattery(stack)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide()) {
            ItemStack removed = BatterySlotState.removeLastBattery(stack);
            if (!removed.isEmpty() && !player.addItem(removed)) {
                player.drop(removed, false);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        if (stack.isDamageableItem()) {
            return super.isBarVisible(stack);
        }
        return getCombinedMaxEnergy(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (stack.isDamageableItem()) {
            return super.getBarWidth(stack);
        }
        int max = getCombinedMaxEnergy(stack);
        if (max <= 0) {
            return 0;
        }
        return Math.round((13.0F * getCombinedEnergyStored(stack)) / (float) max);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (stack.isDamageableItem()) {
            return super.getBarColor(stack);
        }
        return 0xFF0000; //TODO: Ur flavoring Pond
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        if (GPSTooltipHelper.isShiftDown()) {
            List<ItemStack> batteries = getBatteries(stack);
            if (!batteries.isEmpty()) {
                return Optional.of(new BatteryTooltipComponent(batteries));
            }
        }
        return super.getTooltipImage(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int combinedStored = getCombinedEnergyStored(stack);
        int combinedMax = getCombinedMaxEnergy(stack);

        if (!GPSTooltipHelper.isShiftDown()) {
            appendUnshiftedHoverText(stack, level, tooltip, flag);
            
            int pct = combinedMax <= 0 ? 0 : (int) Math.round((combinedStored * 100.0D) / combinedMax);
            tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.percent", pct).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            
            tooltip.add(GPSTooltipHelper.holdShift(false));
        } else {
            appendShiftHoverText(stack, level, tooltip, flag);
            
            tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.charge_exact", combinedStored, combinedMax).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));

            if (selfRechargePerTick > 0) {
                tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.self_recharge", selfRechargePerTick).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            }

            List<ItemStack> batteries = getBatteries(stack);
            if (!batteries.isEmpty()) {
                if (batterySlots > 1) {
                    tooltip.add(Component.translatable("tooltip.gps_for_xaeros.energy.battery_count", batteries.size(), batterySlots).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
                }
            }
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    protected void appendUnshiftedHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
    }

    protected void appendShiftHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
    }
}
