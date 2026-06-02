package org.github.melodiccougar7.gps_for_xaeros.items;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.github.melodiccougar7.gps_for_xaeros.client.tooltip.GPSTooltipHelper;
import org.github.melodiccougar7.gps_for_xaeros.registry.GPSItemRegistry;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

public class GPSItem extends BatteryPoweredItem implements ICurioItem {

    public static final int MAX_ENERGY = 0; // Additive for batteries ontop ie if they have an internal power buffer.
    public static final int MAX_TRANSFER = 100;

    public GPSItem() {
        super(new Properties().stacksTo(1), MAX_ENERGY, MAX_TRANSFER, MAX_TRANSFER, 0, 10);
    }

    @Override
    // technically, I don't believe this is still needed
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.getItem().equals(newStack.getItem());
    }

    public static boolean isGPSOn(ItemStack stack) {
        if (stack.hasTag() && stack.getTag().contains("on")) {
            return stack.getTag().getBoolean("on");
        }
        // return false if no tag is present (create tag when turned on)
        return false;
    }
    public static boolean isGPSOutOfEnergy(ItemStack stack) {
        if (stack.getItem() instanceof GPSItem gpsItem) {
            return gpsItem.getCombinedEnergyStored(stack) <= 0;
        }
        return true;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity().level().isClientSide())
            return;
        if (isGPSOn(stack)) {
            if (isGPSOutOfEnergy(stack)) {
                setGPSOn(stack, false);
            } else if (slotContext.entity().tickCount % 20 == 0) {
                int extracted = this.extractForAction(stack, 1, false);
                if (extracted == 0) {
                    setGPSOn(stack, false);
                }
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }

        if (isGPSOn(stack)) {
            if (isGPSOutOfEnergy(stack)) {
                setGPSOn(stack, false);
            } else if (entity.tickCount % 20 == 0) {
                int extracted = this.extractForAction(stack, 1, false);
                if (extracted == 0) {
                    setGPSOn(stack, false);
                }
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        if (player.isShiftKeyDown()) {
            return super.use(level, player, hand);
        }

        if (!level.isClientSide()) {
            boolean isOn = isGPSOn(stack);
            if (!isOn && isGPSOutOfEnergy(stack)) {
                if (!hasBattery(stack)) {
                    player.displayClientMessage(Component.translatable("client.gps_for_xaeros.no_battery"), true);
                } else {
                    player.displayClientMessage(Component.translatable("client.gps_for_xaeros.no_battery_power"), true);
                }
                return InteractionResultHolder.fail(stack);
            }
            setGPSOn(stack, !isOn);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void setGPSOn(ItemStack stack, boolean active) {
        if (stack.isEmpty()) return;
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean("on", active);
    }

    @Override
    protected void appendUnshiftedHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltipComponents,
            TooltipFlag isAdvanced
    ) {
        tooltipComponents.add(Component.translatable("tooltip.gps_for_xaeros.gps2").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    protected void appendShiftHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltipComponents,
            TooltipFlag isAdvanced
    ) {
        tooltipComponents.add(Component.translatable("tooltip.gps_for_xaeros.gps1").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static ItemStack getGpsItem(Player player) {
        if (player == null) return ItemStack.EMPTY;

        java.util.List<ItemStack> stacksToCheck = new java.util.ArrayList<>();

        var curiosInvOpt = CuriosApi.getCuriosInventory(player).resolve();
        if (curiosInvOpt.isPresent()) {
            var optStacks = curiosInvOpt.get().getStacksHandler("gps");
            if (optStacks.isPresent()) {
                var stacks = optStacks.get().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty() && stack.getItem() == GPSItemRegistry.GPS.get()) {
                        stacksToCheck.add(stack);
                    }
                }
            }
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == GPSItemRegistry.GPS.get()) {
                stacksToCheck.add(stack);
            }
        }

        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.getItem() == GPSItemRegistry.GPS.get()) {
            stacksToCheck.add(offhand);
        }

        ItemStack firstPowered = ItemStack.EMPTY;
        ItemStack firstFound = ItemStack.EMPTY;

        for (ItemStack stack : stacksToCheck) {
            if (isGPSOn(stack)) {
                return stack;
            }
            if (firstPowered.isEmpty() && !isGPSOutOfEnergy(stack)) {
                firstPowered = stack;
            }
            if (firstFound.isEmpty()) {
                firstFound = stack;
            }
        }

        if (!firstPowered.isEmpty()) {
            return firstPowered;
        }

        return firstFound;
    }

// Does not work due to a bug with Curios. In the vanilla code, the item stack is copied over before any changes from this event are applied
//    @Override
//    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
//        if (!newStack.isEmpty() && newStack.getItem() == stack.getItem()) return; // check to see if the GPS was swapped or removed
//        Player player = (Player) slotContext.entity();
//        if (!player.level().isClientSide) {
//            XaerosGPS.LOGGER.info("level is serverside, check for tag");
//            if (stack.hasTag() && stack.getTag().contains("on")) {
//                stack.getOrCreateTag().putBoolean("on", false);
//                XaerosGPS.LOGGER.info(String.valueOf(stack.getOrCreateTag().getBoolean("on")));
//            }
//            player.displayClientMessage(Component.translatable("client.gps_for_xaeros.gps_off"), true);
//        } else {
//            ClientGPSState.gpsEnabled = false;
//            player.level().playLocalSound(
//                    new BlockPos(
//                            (int) player.getX(),
//                            (int) player.getY(),
//                            (int) player.getZ()
//                    ),
//                    SoundEvents.UI_BUTTON_CLICK.get(),
//                    SoundSource.PLAYERS,
//                    0.35f,
//                    0.8f, // don't query state because it is getting turned off
//                    false
//            );
//        }
//    }
}
