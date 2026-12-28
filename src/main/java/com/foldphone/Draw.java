package com.foldphone;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

final class Draw {
    private Draw() {}

    /** A filled rectangle with rounded corners of radius r. */
    static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    /** Scaled text. With centred set, x is the middle of the text. */
    static void text(GuiGraphics g, Font font, String text, int x, int y, float scale, int color,
            boolean centred, boolean shadow) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.drawString(font, text, centred ? -font.width(text) / 2 : 0, 0, color, shadow);
        g.pose().popMatrix();
    }
}
