package com.foldphone;

import net.minecraft.client.gui.GuiGraphics;

/** Our own little pictures, drawn with rectangles. */
enum Icon {
    CAMERA, PHOTOS, CARDS, CLOCK, HOME, SPLIT;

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
                g.fill(x - 4, y - 6, x + 4, y + 6, white);
                g.fill(x - 6, y - 4, x + 6, y + 4, white);
                g.fill(x - 1, y - 4, x + 1, y + 1, background);
                g.fill(x, y - 1, x + 4, y + 1, background);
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
        }
    }
}
