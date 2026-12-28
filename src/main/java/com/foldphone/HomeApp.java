package com.foldphone;

import net.minecraft.client.Minecraft;

/** Home screen. When it has the whole inner screen it shows widgets on the left and apps on the right. */
class HomeApp extends App {
    @Override
    protected void render() {
        if (w > 200) {
            widgets(x, w / 2);
            apps(x + w / 2, w / 2);
        } else {
            apps(x, w);
        }
    }

    private void widgets(int left, int width) {
        Minecraft mc = Minecraft.getInstance();
        int cx = left + width / 2;
        card(left, width, y + 10, 52);
        g.drawCenteredString(font, ClockApp.worldTime(), cx, y + 24, 0xFFFFFFFF);
        small("Day " + (mc.level == null ? 0 : mc.level.getDayTime() / 24000 + 1), cx, y + 42, 0xFFBFD0FF);
        card(left, width, y + 70, 52);
        if (mc.player != null) {
            small("You are at", cx, y + 80, 0xFFBFD0FF);
            small(mc.player.blockPosition().getX() + ", " + mc.player.blockPosition().getY() + ", "
                    + mc.player.blockPosition().getZ(), cx, y + 94, 0xFFFFFFFF);
            small("Facing " + mc.player.getDirection().getName(), cx, y + 108, 0xFFFFFFFF);
        }
        card(left, width, y + 130, 50);
        if (mc.player != null) {
            small("Health " + Math.round(mc.player.getHealth()), cx, y + 144, 0xFFFF9A9A);
            small("Food " + mc.player.getFoodData().getFoodLevel(), cx, y + 160, 0xFFFFD866);
        }
    }

    private void card(int left, int width, int top, int height) {
        g.fill(left + 9, top, left + width - 9, top + height, 0x55FFFFFF);
        g.fill(left + 8, top + 1, left + width - 8, top + height - 1, 0x33FFFFFF);
    }

    private void apps(int left, int width) {
        int first = left + (width - 80) / 2;
        app(first, y + 18, 0xFF4A4A55, Icon.CAMERA, "Camera", Phone::openCamera);
        app(first + 50, y + 18, 0xFFC2477A, Icon.PHOTOS, "Photos", () -> pane.open(new PhotosApp()));
        app(first, y + 66, 0xFF1F7A45, Icon.CARDS, "Blackjack", () -> pane.open(new BlackjackApp()));
        app(first + 50, y + 66, 0xFF2D5FA8, Icon.CLOCK, "Clock", () -> pane.open(new ClockApp()));
    }

    private void app(int left, int top, int color, Icon picture, String name, Runnable action) {
        icon(left, top, 30, color, picture, action);
        small(name, left + 15, top + 33, 0xFFFFFFFF);
    }
}
