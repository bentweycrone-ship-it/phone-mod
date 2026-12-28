package com.foldphone;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Phone enlarged in the middle of the screen with a normal mouse cursor. */
public class ExpandedScreen extends Screen {
    private float scale = 1;
    private float left;
    private float top;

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
        scale = Math.min(1.75f, Math.min((height - 12f) / Phone.TOTAL_H, (width - 30f) / (Phone.PANE_W * 2)));
        left = (width - Phone.screenWidth() * scale) / 2;
        top = (height - Phone.TOTAL_H * scale) / 2 + 7 * scale;
        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(scale, scale);
        Phone.draw(g, font, 0, 0);
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) return Phone.click((event.x() - left) / scale, (event.y() - top) / scale);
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
        if (Phone.key(event.key(), false)) return true;
        return super.keyPressed(event);
    }
}
