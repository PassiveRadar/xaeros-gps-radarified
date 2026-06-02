package org.github.melodiccougar7.gps_for_xaeros.client.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record BatteryTooltipComponent(List<ItemStack> batteries) implements TooltipComponent {

    public BatteryTooltipComponent(List<ItemStack> batteries) {
        List<ItemStack> copy = new ArrayList<>(batteries.size());
        for (ItemStack battery : batteries) {
            if (battery.isEmpty()) {
                continue;
            }
            ItemStack single = battery.copy();
            single.setCount(1);
            copy.add(single);
        }
        this.batteries = Collections.unmodifiableList(copy);
    }

}
