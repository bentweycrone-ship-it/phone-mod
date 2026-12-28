package com.foldphone;

import net.minecraft.client.Minecraft;

/** Mouse controls while the phone is in your hand. Returns true to block the game's own action. */
public final class PhoneInput {
    private PhoneInput() {}

    private static boolean held() {
        Minecraft mc = Minecraft.getInstance();
        return Phone.out && mc.screen == null && mc.player != null && !mc.options.hideGui;
    }

    public static boolean scroll(double amount) {
        if (!held() || amount == 0) return false;
        Phone.scroll(amount > 0 ? -1 : 1);
        return true;
    }

    public static boolean button(int button, int action) {
        // Only presses are blocked, so a button held before can still be released.
        if (!held() || action != 1 || button > 2) return false;
        if (button == 0) Phone.tapSelected();
        else if (button == 1) Phone.back();
        else Minecraft.getInstance().setScreen(new ExpandedScreen());
        return true;
    }
}
