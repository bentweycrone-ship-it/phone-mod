package com.foldphone.mixin;

import com.foldphone.Phone;
import com.foldphone.Phone3D;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void foldphone$holdPhone(float partial, PoseStack pose, SubmitNodeCollector collector,
            LocalPlayer player, int light, CallbackInfo ci) {
        if (!Phone.out) return;
        Phone3D.render(collector, player, light);
        ci.cancel();
    }
}
