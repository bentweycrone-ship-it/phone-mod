package com.foldphone;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class FoldPhoneClient implements ClientModInitializer {
    public static KeyMapping openKey;
    private static final int[] PHONE_KEYS = {GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_LEFT,
            GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_ENTER};
    private final boolean[] held = new boolean[PHONE_KEYS.length];

    @Override
    public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.foldphone.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KeyMapping.Category.MISC));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("foldphone", "held_phone"),
                (graphics, delta) -> Phone.drawHeld(graphics));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.screen == null && mc.player != null) Phone.toggle();
            }
            boolean ours = mc.screen instanceof ExpandedScreen || mc.screen instanceof CameraScreen;
            if (mc.player == null) Phone.lock();
            if (mc.player == null || (mc.screen != null && !ours)) Phone.out = false;
            // Arrow keys and Enter drive the phone while it is in your hand.
            for (int i = 0; i < PHONE_KEYS.length; i++) {
                boolean down = InputConstants.isKeyDown(mc.getWindow(), PHONE_KEYS[i]);
                if (down && !held[i] && Phone.out && mc.screen == null) Phone.key(PHONE_KEYS[i], true);
                held[i] = down;
            }
        });
    }
}
