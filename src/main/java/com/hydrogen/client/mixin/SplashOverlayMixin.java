package com.hydrogen.client.mixin;

import com.hydrogen.client.HydrogenClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void hydrogen$drawBrand(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        graphics.drawString(mc.font, "HYDROGEN CLIENT", 12, 12, 0xFF36C5F0, true);
        graphics.drawString(mc.font, "LIGHTWEIGHT  •  PVP READY", 12, 24, 0xFFFFFFFF, true);
    }
}
