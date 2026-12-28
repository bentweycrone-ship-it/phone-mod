package com.foldphone;

import net.minecraft.client.Minecraft;

/**
 * Home screen. The page on the right is exactly what the closed phone shows: two widgets
 * over a grid four apps wide. Unfolding reveals larger widgets to the left of it.
 */
class HomeApp extends App {
    private static final int PAGE = 110;
    private static final int WIDGETS = 134;
    private final MapView map = new MapView();

    @Override
    int background() {
        return 0;
    }

    @Override
    int columns() {
        return 4;
    }

    @Override
    protected void render() {
        int page = x + w - PAGE;
        if (w > PAGE) widgets(page - WIDGETS);
        page(page);
    }

    private void widgets(int left) {
        Draw.round(g, left + 10, y + 12, 114, 42, 8, 0xFFE0506E);
        Icon.MUSIC.draw(g, left + 16, y + 18, 30);
        Draw.text(g, font, MusicApp.playing() ? "NOW PLAYING" : "MUSIC DISC", left + 52, y + 18, 0.55f,
                0xFFFFD6DE, false, false);
        Draw.text(g, font, MusicApp.title(), left + 52, y + 26, 0.9f, 0xFFFFFFFF, false, true);
        button(left + 52, y + 37, 36, 13, MusicApp.playing() ? "Stop" : "Play", 0x66FFFFFF, MusicApp::toggle);
        hit(left + 10, y + 12, 40, 42, () -> pane.open(new MusicApp()));
        caption("Music", left + 67, y + 56);

        CalendarApp.card(g, font, left + 10, y + 66, 114, 106);
        hit(left + 10, y + 66, 114, 106, () -> pane.open(new CalendarApp()));
        caption("Calendar", left + 67, y + 175);
    }

    private void page(int left) {
        weather(left + 7, y + 12);
        caption("Weather", left + 30, y + 56);
        map.draw(g, left + 57, y + 12, 46, 42, 2, 2);
        hit(left + 57, y + 12, 46, 42, () -> pane.open(new MapApp()));
        caption("Map", left + 80, y + 56);

        for (int i = 0; i < Apps.GRID.length; i++) {
            Apps app = Apps.GRID[i];
            int ix = left + 7 + (i % 4) * 26;
            int iy = y + 66 + (i / 4) * 28;
            icon(ix, iy, 18, app.icon, () -> app.open(pane));
            caption(app.label, ix + 9, iy + 20);
        }
        Draw.round(g, left + PAGE / 2 - 5, y + 182, 4, 4, 2, 0xFFFFFFFF);
        Draw.round(g, left + PAGE / 2 + 2, y + 182, 4, 4, 2, 0x66FFFFFF);
    }

    private void weather(int left, int top) {
        Minecraft mc = Minecraft.getInstance();
        Draw.round(g, left, top, 46, 42, 7, 0xFF2F66B8);
        if (mc.level == null || mc.player == null) return;
        String biome = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                .map(key -> key.identifier().getPath().replace('_', ' ')).orElse("here");
        String name = biome.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + biome.substring(1);
        Draw.text(g, font, font.plainSubstrByWidth(name, 70), left + 4, top + 4, 0.55f, 0xFFFFFFFF, false, false);
        g.pose().pushMatrix();
        g.pose().translate(left + 23, top + 21);
        g.pose().scale(0.6f, 0.6f);
        WeatherApp.picture(g, 0, 0);
        g.pose().popMatrix();
        Draw.text(g, font, WeatherApp.describe(), left + 4, top + 34, 0.55f, 0xFFFFFFFF, false, false);
        hit(left, top, 46, 42, () -> pane.open(new WeatherApp()));
    }
}
