package org.github.melodiccougar7.xaeros_gps.items;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.github.melodiccougar7.xaeros_gps.XaerosGPS;
import org.github.melodiccougar7.xaeros_gps.controls.ClientGPSState;
import org.github.melodiccougar7.xaeros_gps.network.GPSTogglePacket;
import org.github.melodiccougar7.xaeros_gps.network.XGPSNetwork;
import org.github.melodiccougar7.xaeros_gps.registry.ItemRegistry;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import javax.annotation.Nullable;
import java.util.List;

public class GPSItem extends AbstractEnergyItem implements ICurioItem {

    public static final int MAX_ENERGY = 1000;
    public static final int MAX_TRANSFER = 100;

    public GPSItem() {
        super(new Properties().stacksTo(1), MAX_ENERGY, MAX_TRANSFER, true, false, 1000);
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
        if (stack.hasTag() && stack.getTag().contains("BatteryStack")) {
            ItemStack batteryStack = ItemStack.of(stack.getTag().getCompound("BatteryStack"));
            if (batteryStack.hasTag() && batteryStack.getTag().contains("energy") && batteryStack.getItem() instanceof ItemBattery batteryItem) {
                int energy = batteryItem.getEnergy(batteryStack);
                return energy == 0;
            } else {
                return true; // if there's no tag, it's out of energy
            }
        }
        return false;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity().level().isClientSide())
            return;
        if (isGPSOn(stack)) {
            ItemStack battery = getInsertedBattery(stack);
            if (!battery.isEmpty() && battery.getItem() instanceof ItemBattery batteryItem) {
                if (slotContext.entity().tickCount % 20 == 0) {
                    int batteryEnergy = batteryItem.getEnergy(battery);
                    if (batteryEnergy > 0) {
                        batteryItem.setEnergy(battery, batteryEnergy - 1);
                        setInsertedBattery(stack, battery);
                    } else {
                        if (slotContext.entity() instanceof ServerPlayer player) {
                            setGPSOn(player, false);
                        }
                    }
                }
            } else {
                // Turn off when there's no power.
                if (slotContext.entity() instanceof ServerPlayer player) {
                    setGPSOn(player, false);
                }
            }
        }
    }

    //@Override
    // rework this entirely to consume batteries 100% if they aren't chargeable
    // or just to swap batteries out I guess
//    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack inc, Slot slot, ClickAction action, Player player, SlotAccess access) {
//        if (inc.is(BATTERY.get())) {
//            inc.shrink(1);
//            CompoundTag tag = stack.getOrCreateTag();
//            tag.putInt("energy", 1000);
//            return true;
//        }
//        return false;
//    }

    public static void setGPSOn(ServerPlayer player, boolean active) {
        ICuriosItemHandler curiosInventory = CuriosApi.getCuriosInventory(player).resolve().get();
        final ItemStack GPS = getGpsItem(player);
// Deprecated to make things easier for the player, and also to show the "GPS out of battery message ever"
//        // cut off toggle if the GPS is out of power
//        if (GPS.getTag().getInt("energy") == 0) {
//            CompoundTag tag = GPS.getOrCreateTag();
//            tag.putBoolean("on", false);
//            return;
//        }
            CompoundTag tag = GPS.getOrCreateTag();
            tag.putBoolean("on", active);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltipComponents,
            TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);

        int energy = getEnergy(getInsertedBattery(stack));
            tooltipComponents.add(Component.translatable("tooltip.xaeros_gps.charge")
                    .withStyle(ChatFormatting.YELLOW)
                    .append(energy + " / " + getCapacity()));

        boolean isShiftDown = false;
        if (level != null && level.isClientSide()) {
            isShiftDown = Screen.hasShiftDown();
        }
        //CompoundTag tag = stack.getTag();
        //if (tag != null && tag.contains("energy")) {
            if(isShiftDown) {
                tooltipComponents.add(Component.translatable("tooltip.xaeros_gps.gps1").withStyle(ChatFormatting.WHITE));
                tooltipComponents.add(Component.translatable("tooltip.xaeros_gps.gps2").withStyle(ChatFormatting.WHITE));
            } else {
                tooltipComponents.add(Component.translatable("tooltip.xaeros_gps.shift").withStyle(ChatFormatting.GRAY));
            }
        //}
    }

    public static ItemStack getGpsItem(Player player) {
        if (player == null) return ItemStack.EMPTY;

        return CuriosApi.getCuriosInventory(player).resolve().map(curiosInventory -> {
            var optStacks = curiosInventory.getStacksHandler("gps");
            if (optStacks.isPresent()) {
                var stacks = optStacks.get().getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty() && stack.getItem() == ItemRegistry.GPS.get()) {
                        return stack;
                    }
                }
            }
            return ItemStack.EMPTY;
        }).orElse(ItemStack.EMPTY);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(Item.MAX_BAR_WIDTH * getEnergy(getInsertedBattery(stack)) / getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float ratio = (float) getEnergy(getInsertedBattery(stack)) / getCapacity();
        int r = (int) (255 * (1.0f - ratio));
        int g = (int) (255 * ratio);
        int b = (int) (200 * ratio);
        return (r << 16) | (g << 8) | b;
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
//            player.displayClientMessage(Component.translatable("client.xaeros_gps.gps_off"), true);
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
