package com.foldphone;

import net.minecraft.client.Minecraft;

/**
 * Home screen. The page on the right is exactly what the closed phone shows.
 * Unfolding reveals a column of widgets to the left of it.
 */
class HomeApp extends App {
    private static final int PAGE = 110;
    private static final int WIDGETS = 134;

    @Override
    int background() {
        return 0;
    }

    @Override
    protected void render() {
        int page = x + w - PAGE;
        if (w > PAGE) widgets(page - WIDGETS);
        page(page);
    }

    private void widgets(int left) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean ready = w >= PAGE + WIDGETS;
        int cx = left + 8 + 59;

        card(left + 8, y + 8, 118, 64);
        WeatherApp.picture(g, left + 32, y + 34);
        small(WeatherApp.describe(), left + 84, y + 26, 0xFFFFFFFF);
        small(WeatherApp.nextChange(), left + 84, y + 40, 0xFFBFD0FF);
        small("Weather", cx, y + 60, 0xFFBFD0FF);
        if (ready) hit(left + 8, y + 8, 118, 64, () -> pane.open(new WeatherApp()));

        card(left + 8, y + 78, 118, 50);
        small("Facing " + mc.player.getDirection().getName(), cx, y + 87, 0xFFBFD0FF);
        big(mc.player.blockPosition().getX() + " " + mc.player.blockPosition().getY() + " "
                + mc.player.blockPosition().getZ(), cx, y + 101, 1, 0xFFFFFFFF);
        small("Position", cx, y + 117, 0xFFBFD0FF);
        if (ready) hit(left + 8, y + 78, 118, 50, () -> pane.open(new CompassApp()));

        card(left + 8, y + 134, 118, 48);
        bar(left + 18, y + 144, "Health", mc.player.getHealth() / mc.player.getMaxHealth(), 0xFFFF5A68);
        bar(left + 18, y + 163, "Food", mc.player.getFoodData().getFoodLevel() / 20f, 0xFFFFB347);
    }

    private void bar(int left, int top, String name, float amount, int color) {
        small(name, left + 14, top, 0xFFFFFFFF);
        Draw.round(g, left + 34, top, 64, 6, 3, 0x66FFFFFF);
        int filled = Math.round(64 * Math.max(0, Math.min(1, amount)));
        if (filled > 0) Draw.round(g, left + 34, top, filled, 6, 3, color);
    }

    private void page(int left) {
        Minecraft mc = Minecraft.getInstance();
        big(ClockApp.worldTime(), left + PAGE / 2, y + 14, 2.4f, 0xFFFFFFFF);
        small("Day " + (mc.level == null ? 0 : mc.level.getDayTime() / 24000 + 1), left + PAGE / 2, y + 37, 0xFFFFFFFF);
        app(left + 18, y + 62, 0xFF1F8A4C, Icon.CARDS, "Blackjack", () -> pane.open(new BlackjackApp()));
        app(left + 64, y + 62, 0xFF3D8BE0, Icon.WEATHER, "Weather", () -> pane.open(new WeatherApp()));
        app(left + 18, y + 108, 0xFF3A3F4D, Icon.COMPASS, "Compass", () -> pane.open(new CompassApp()));
        app(left + 64, y + 108, 0xFF7C808C, Icon.SETTINGS, "Settings", () -> pane.open(new SettingsApp()));
    }

    private void app(int left, int top, int color, Icon picture, String name, Runnable action) {
        icon(left, top, 28, color, picture, action);
        small(name, left + 14, top + 32, 0xFFFFFFFF);
    }
}
