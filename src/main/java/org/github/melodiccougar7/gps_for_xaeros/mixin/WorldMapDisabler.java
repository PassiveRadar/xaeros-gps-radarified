package org.github.melodiccougar7.gps_for_xaeros.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.github.melodiccougar7.gps_for_xaeros.items.GPSItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.gui.GuiMap;

@Mixin(Screen.class)
public abstract class WorldMapDisabler {

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void gps$onRender(GuiGraphics guiGraphics, int scaledMouseX, int scaledMouseY, float partialTicks, CallbackInfo ci) {

        if ((Object) this instanceof GuiMap guiMap) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;

            ItemStack gps = GPSItem.getGpsItem(player);

            if (!(gps.getItem() instanceof GPSItem)) {
                ci.cancel();
                renderMessageScreenInvoker invoker = (renderMessageScreenInvoker) (Object) guiMap; //still don't like how it says the cast is not needed in intellji
                invoker.invokeRenderMessageScreen(guiGraphics, I18n.get("gui.xaero_no_worldmap_no_gps_message"));
                return;
            }

            if (GPSItem.isGPSOutOfEnergy(gps)) {
                ci.cancel();
                renderMessageScreenInvoker invoker = (renderMessageScreenInvoker) (Object) guiMap;
                invoker.invokeRenderMessageScreen(guiGraphics, I18n.get("gui.xaero_no_worldmap_gps_out_of_energy_message"));
            }
        }
    }
}
