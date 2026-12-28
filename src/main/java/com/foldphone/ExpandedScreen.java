package com.foldphone;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Phone in the middle of the screen with a normal mouse cursor. */
public class ExpandedScreen extends Screen {
    public ExpandedScreen() {
        super(Component.literal("Phone"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // No blur: the world stays visible around the phone.
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Phone.draw(g, font, (width - Phone.screenWidth()) / 2, Math.max(8, (height - Phone.TOTAL_H) / 2));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) return Phone.click(event.x(), event.y());
        if (event.button() == 1) {
            Phone.back();
            if (!Phone.out) onClose();
            return true;
        }
        if (event.button() == 2) onClose();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (FoldPhoneClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
