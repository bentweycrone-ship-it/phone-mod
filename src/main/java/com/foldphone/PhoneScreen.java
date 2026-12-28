package com.foldphone;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class PhoneScreen extends Screen {
    private static final int PANE_W = 134;
    private static final int PANE_H = 190;
    private static final Pane LEFT = new Pane();
    private static final Pane RIGHT = new Pane();
    private static boolean unfolded;
    private float fold = unfolded ? 1 : 0;
    private long lastFrame = System.currentTimeMillis();
    private final App chrome = new App() {
        @Override
        protected void render() {
            int by = y;
            button(x, by, 60, 16, unfolded ? "Fold" : "Unfold", 0xFF4A4A55, () -> unfolded = !unfolded);
            button(x + 66, by, 40, 16, "Home", 0xFF4A4A55, () -> {
                LEFT.open(new HomeApp());
                if (unfolded) RIGHT.open(new HomeApp());
            });
        }
    };

    public PhoneScreen() {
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
        long now = System.currentTimeMillis();
        float move = (now - lastFrame) / 350f;
        lastFrame = now;
        fold = unfolded ? Math.min(1, fold + move) : Math.max(0, fold - move);

        float eased = fold * fold * (3 - 2 * fold);
        int screenW = PANE_W + Math.round(PANE_W * eased);
        int left = (width - screenW) / 2;
        int top = Math.max(6, (height - PANE_H - 34) / 2);

        // Titanium-style frame, side button and screen.
        g.fill(left - 7, top - 5, left + screenW + 7, top + PANE_H + 5, 0xFF8D8A85);
        g.fill(left - 5, top - 7, left + screenW + 5, top + PANE_H + 7, 0xFF8D8A85);
        g.fill(left - 4, top - 4, left + screenW + 4, top + PANE_H + 4, 0xFF050505);
        g.fill(left + screenW + 7, top + 30, left + screenW + 9, top + 60, 0xFF6E6B66);
        g.fillGradient(left, top, left + screenW, top + PANE_H, 0xFF1B2440, 0xFF4B2A55);

        if (fold == 0 || fold == 1) {
            LEFT.app.draw(g, font, left, top, PANE_W, PANE_H);
            if (fold == 1) {
                RIGHT.app.draw(g, font, left + PANE_W, top, PANE_W, PANE_H);
                g.fill(left + PANE_W - 1, top, left + PANE_W + 1, top + PANE_H, 0x55000000);
            }
        } else {
            // The turning half: a shadow that moves with the hinge.
            int shade = (int) (150 * (1 - eased)) << 24;
            g.fill(left + screenW / 2, top, left + screenW, top + PANE_H, shade);
            g.fill(left + screenW / 2 - 1, top, left + screenW / 2 + 1, top + PANE_H, 0xAA000000);
        }
        chrome.draw(g, font, width / 2 - 53, top + PANE_H + 12, 106, 16);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return false;
        if (chrome.click(event.x(), event.y())) return true;
        if (fold != 0 && fold != 1) return false;
        if (LEFT.app.click(event.x(), event.y())) return true;
        return fold == 1 && RIGHT.app.click(event.x(), event.y());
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
