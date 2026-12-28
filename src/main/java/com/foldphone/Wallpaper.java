package com.foldphone;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Our own wallpapers, drawn with rectangles. Everything is measured from the right edge,
 * so the closed screen stays put while unfolding reveals more of the same picture.
 */
final class Wallpaper {
    static final String[] NAMES = {"Hills", "Night", "Plain"};
    private static int chosen = -1;

    private Wallpaper() {}

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("foldphone_wallpaper.txt");
    }

    static int chosen() {
        if (chosen < 0) {
            chosen = 0;
            try {
                if (Files.exists(file())) {
                    chosen = Math.floorMod(Integer.parseInt(Files.readString(file()).trim()), NAMES.length);
                }
            } catch (IOException | NumberFormatException ignored) {
                // Keep the first wallpaper.
            }
        }
        return chosen;
    }

    static void choose(int kind) {
        chosen = kind;
        try {
            Files.writeString(file(), Integer.toString(kind));
        } catch (IOException ignored) {
            // The choice still applies until the game closes.
        }
    }

    static void draw(GuiGraphics g, int kind, int x, int y, int w, int h) {
        int orb = Math.max(4, h / 10);
        int orbX = x + w - Math.min(60, w / 2 + orb / 2);
        if (kind == 0) {
            g.fillGradient(x, y, x + w, y + h, 0xFF4A86E0, 0xFFC4E6FF);
            Draw.round(g, orbX, y + h / 4, orb, orb, 2, 0xFFFFF2A8);
            int[] colors = {0xFF83B96C, 0xFF5B9C4C, 0xFF3A7536};
            double[] levels = {0.56, 0.70, 0.84};
            int block = Math.max(2, h / 32);
            for (int layer = 0; layer < 3; layer++) {
                for (int d = 0; d < w; d += block) {
                    double wave = Math.sin(d * 0.045 + layer * 2.1) + 0.5 * Math.sin(d * 0.11 + layer);
                    int top = (int) (h * levels[layer] + wave * h * 0.05) / block * block;
                    g.fill(Math.max(x, x + w - d - block), y + top, x + w - d, y + h, colors[layer]);
                }
            }
        } else if (kind == 1) {
            g.fillGradient(x, y, x + w, y + h, 0xFF070B1F, 0xFF33285E);
            for (int i = 0; i < 70; i++) {
                int d = (i * 47) % 268;
                int sy = (i * 31) % Math.max(1, h * 3 / 4);
                if (d < w - 1) g.fill(x + w - d - 1, y + sy, x + w - d, y + sy + 1, i % 3 == 0 ? 0xFFFFFFFF : 0x88FFFFFF);
            }
            Draw.round(g, orbX, y + h / 5, orb, orb, 2, 0xFFE8E8F0);
        } else {
            g.fillGradient(x, y, x + w, y + h, 0xFF1B2440, 0xFF4B2A55);
        }
    }
}
