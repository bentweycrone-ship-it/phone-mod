package com.foldphone;

class SettingsApp extends App {
    @Override
    protected void render() {
        title("Settings");
        card(x + 4, y + 26, w - 8, 88);
        g.drawString(font, "Wallpaper", x + 10, y + 34, 0xFFFFFFFF, false);
        int first = x + (w - 100) / 2;
        for (int i = 0; i < Wallpaper.NAMES.length; i++) {
            int left = first + i * 35;
            int kind = i;
            if (Wallpaper.chosen() == i) g.fill(left - 2, y + 48, left + 32, y + 96, 0xFFFFFFFF);
            Wallpaper.draw(g, i, left, y + 50, 30, 44);
            small(Wallpaper.NAMES[i], left + 15, y + 101, 0xFFFFFFFF);
            hit(left, y + 50, 30, 44, () -> Wallpaper.choose(kind));
        }
    }
}
