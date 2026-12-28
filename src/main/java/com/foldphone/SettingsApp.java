package com.foldphone;

class SettingsApp extends App {
    @Override
    protected void render() {
        title("Settings");
        card(x + 2, y + 26, w - 4, 88);
        g.drawString(font, "Wallpaper", x + 8, y + 34, 0xFFFFFFFF, false);
        int first = x + (w - 104) / 2;
        for (int i = 0; i < Wallpaper.NAMES.length; i++) {
            int left = first + i * 27;
            int kind = i;
            if (Wallpaper.chosen() == i) g.fill(left - 2, y + 48, left + 25, y + 96, 0xFFFFFFFF);
            Wallpaper.draw(g, i, left, y + 50, 23, 44);
            caption(Wallpaper.NAMES[i], left + 11, y + 101);
            hit(left, y + 50, 23, 44, () -> Wallpaper.choose(kind));
        }
    }
}
