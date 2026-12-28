package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** One app running in one half of the phone. Buttons are rebuilt every frame. */
abstract class App {
    private record Button(int x, int y, int w, int h, Runnable action) {}

    private final List<Button> buttons = new ArrayList<>();
    protected Pane pane;
    protected GuiGraphics g;
    protected Font font;
    protected int x, y, w, h;

    final void draw(GuiGraphics g, Font font, int x, int y, int w, int h) {
        this.g = g;
        this.font = font;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        buttons.clear();
        render();
    }

    protected abstract void render();

    /** Colour behind the app, or 0 to show the wallpaper. */
    int background() {
        return 0xFF15171E;
    }

    void close() {}

    final int count() {
        return buttons.size();
    }

    final void press(int i) {
        buttons.get(i).action.run();
    }

    /** White outline around the button the scroll wheel is on. */
    final void highlight(GuiGraphics g, int i) {
        Button b = buttons.get(i);
        g.fill(b.x - 2, b.y - 2, b.x + b.w + 2, b.y - 1, 0xFFFFFFFF);
        g.fill(b.x - 2, b.y + b.h + 1, b.x + b.w + 2, b.y + b.h + 2, 0xFFFFFFFF);
        g.fill(b.x - 2, b.y - 1, b.x - 1, b.y + b.h + 1, 0xFFFFFFFF);
        g.fill(b.x + b.w + 1, b.y - 1, b.x + b.w + 2, b.y + b.h + 1, 0xFFFFFFFF);
    }

    /** A tappable area with nothing drawn on it. */
    protected void hit(int bx, int by, int bw, int bh, Runnable action) {
        buttons.add(new Button(bx, by, bw, bh, action));
    }

    protected void button(int bx, int by, int bw, int bh, String label, int color, Runnable action) {
        Draw.round(g, bx, by, bw, bh, 5, color);
        g.drawCenteredString(font, label, bx + bw / 2, by + (bh - 8) / 2, 0xFFFFFFFF);
        hit(bx, by, bw, bh, action);
    }

    protected void card(int left, int top, int width, int height) {
        Draw.round(g, left, top, width, height, 7, 0x660E1424);
    }

    protected void title(String text) {
        g.drawString(font, text, x + 8, y + 9, 0xFFFFFFFF, true);
    }

    protected void big(String text, int cx, int top, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(cx, top);
        g.pose().scale(scale, scale);
        g.drawCenteredString(font, text, 0, 0, color);
        g.pose().popMatrix();
    }

    /** Text at 70 percent size, centred on cx. */
    protected void small(String text, int cx, int top, int color) {
        big(text, cx, top, 0.7f, color);
    }

    /** A rounded app tile with a glossy top and one of our pictures. */
    protected void icon(int bx, int by, int size, int color, Icon picture, Runnable action) {
        Draw.round(g, bx, by, size, size, size / 4, color);
        g.fillGradient(bx + 3, by + 1, bx + size - 3, by + size / 2, 0x40FFFFFF, 0x00FFFFFF);
        g.pose().pushMatrix();
        g.pose().translate(bx + size / 2f, by + size / 2f);
        g.pose().scale(size / 19f, size / 19f);
        picture.draw(g, 0, 0, color);
        g.pose().popMatrix();
        hit(bx, by, size, size, action);
    }

    final boolean click(double mx, double my) {
        for (Button b : buttons) {
            if (mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h) {
                b.action.run();
                return true;
            }
        }
        return false;
    }
}
