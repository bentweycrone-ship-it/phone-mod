package com.foldphone.mixin;

import com.foldphone.CameraScreen;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Camera zoom: narrows the world's field of view while the phone camera is open. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void foldphone$zoom(Camera camera, float partial, boolean world, CallbackInfoReturnable<Float> cir) {
        if (!world || CameraScreen.zoom == 1) return;
        double half = Math.atan(Math.tan(Math.toRadians(cir.getReturnValueF()) / 2) / CameraScreen.zoom);
        cir.setReturnValue((float) Math.toDegrees(half * 2));
    }
}
