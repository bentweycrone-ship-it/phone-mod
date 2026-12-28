package com.foldphone.mixin;

import com.foldphone.PhoneInput;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void foldphone$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (PhoneInput.scroll(vertical)) ci.cancel();
    }

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void foldphone$button(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (PhoneInput.button(info.button(), action)) ci.cancel();
    }
}
