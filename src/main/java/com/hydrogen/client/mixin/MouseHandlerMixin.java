package com.hydrogen.client.mixin;

import com.hydrogen.client.HydrogenClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void hydrogen$countClick(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (button == 0 && action == 1) HydrogenClient.recordClick();
    }
}
