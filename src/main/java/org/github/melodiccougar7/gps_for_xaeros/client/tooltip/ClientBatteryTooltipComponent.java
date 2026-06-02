package org.github.melodiccougar7.gps_for_xaeros.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ClientBatteryTooltipComponent implements ClientTooltipComponent {
    private static final int ICON_SIZE = 16;
    private static final int SPACING = 2;
    private final List<ItemStack> batteries;

    public ClientBatteryTooltipComponent(BatteryTooltipComponent component) {
        this.batteries = component.batteries();
    }

    @Override
    public int getHeight() {
        if (batteries.isEmpty()) {
            return 0;
        }
        return ICON_SIZE;
    }

    @Override
    public int getWidth(Font font) {
        return batteries.isEmpty() ? 0 : batteries.size() * (ICON_SIZE + SPACING) - SPACING;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        for (int i = 0; i < batteries.size(); i++) {
            ItemStack battery = batteries.get(i);
            int drawX = x + i * (ICON_SIZE + SPACING);
            graphics.renderItem(battery, drawX, y);
            graphics.renderItemDecorations(font, battery, drawX, y);
        }
    }
}