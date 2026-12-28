package com.foldphone;

import net.minecraft.client.gui.GuiGraphics;

/** Our own little pictures, drawn with rectangles around (x, y). */
enum Icon {
    CAMERA, PHOTOS, CARDS, CLOCK, HOME, SPLIT, BACK, WEATHER, COMPASS, SETTINGS;

    void draw(GuiGraphics g, int x, int y, int background) {
        int white = 0xFFFFFFFF;
        switch (this) {
            case CAMERA -> {
                g.fill(x - 6, y - 3, x + 6, y + 5, white);
                g.fill(x - 3, y - 5, x + 3, y - 3, white);
                g.fill(x - 2, y - 1, x + 2, y + 3, background);
            }
            case PHOTOS -> {
                g.fill(x - 6, y - 5, x + 6, y + 5, white);
                g.fill(x - 5, y - 4, x + 5, y + 4, background);
                g.fill(x - 4, y + 1, x + 1, y + 4, white);
                g.fill(x - 2, y - 1, x, y + 1, white);
                g.fill(x + 2, y - 3, x + 4, y - 1, white);
            }
            case CARDS -> {
                g.fill(x - 6, y - 5, x + 1, y + 4, 0xFFDDDDDD);
                g.fill(x - 1, y - 3, x + 6, y + 6, white);
                g.fill(x + 1, y, x + 4, y + 3, 0xFFC0182B);
            }
            case CLOCK -> {
                Draw.round(g, x - 6, y - 6, 12, 12, 6, white);
                g.fill(x - 1, y - 4, x + 1, y + 1, 0xFF222222);
                g.fill(x, y - 1, x + 4, y + 1, 0xFF222222);
            }
            case HOME -> {
                for (int i = 0; i < 5; i++) g.fill(x - i - 1, y - 6 + i, x + i + 1, y - 5 + i, white);
                g.fill(x - 4, y - 1, x + 4, y + 5, white);
                g.fill(x - 1, y + 1, x + 1, y + 5, background);
            }
            case SPLIT -> {
                g.fill(x - 6, y - 5, x - 1, y + 5, white);
                g.fill(x + 1, y - 5, x + 6, y + 5, white);
            }
            case BACK -> {
                for (int i = 0; i < 5; i++) {
                    g.fill(x - 3 + i, y - i - 1, x - 1 + i, y - i + 1, white);
                    g.fill(x - 3 + i, y + i - 1, x - 1 + i, y + i + 1, white);
                }
            }
            case WEATHER -> {
                Draw.round(g, x - 6, y - 6, 8, 8, 4, 0xFFFFE066);
                Draw.round(g, x - 5, y - 1, 12, 6, 3, white);
                Draw.round(g, x - 2, y - 4, 7, 7, 3, white);
            }
            case COMPASS -> {
                Draw.round(g, x - 6, y - 6, 12, 12, 6, white);
                g.fill(x - 1, y - 5, x + 1, y, 0xFFD0263A);
                g.fill(x - 1, y, x + 1, y + 5, 0xFF333333);
            }
            case SETTINGS -> {
                g.fill(x - 1, y - 6, x + 1, y + 6, white);
                g.fill(x - 6, y - 1, x + 6, y + 1, white);
                g.fill(x - 4, y - 4, x - 2, y - 2, white);
                g.fill(x + 2, y - 4, x + 4, y - 2, white);
                g.fill(x - 4, y + 2, x - 2, y + 4, white);
                g.fill(x + 2, y + 2, x + 4, y + 4, white);
                Draw.round(g, x - 4, y - 4, 8, 8, 4, white);
                g.fill(x - 1, y - 1, x + 1, y + 1, background);
            }
        }
    }
}
