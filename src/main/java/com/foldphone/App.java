package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** One app on the phone. Buttons are rebuilt every frame. */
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

    /** An arrow key, Enter or Space. True if the app used it. */
    boolean key(int key) {
        return false;
    }

    /** How many buttons the up and down arrows skip. */
    int columns() {
        return 1;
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
        g.fill(b.x - 1, b.y - 1, b.x + b.w + 1, b.y, 0xFFFFFFFF);
        g.fill(b.x - 1, b.y + b.h, b.x + b.w + 1, b.y + b.h + 1, 0xFFFFFFFF);
        g.fill(b.x - 1, b.y, b.x, b.y + b.h, 0xFFFFFFFF);
        g.fill(b.x + b.w, b.y, b.x + b.w + 1, b.y + b.h, 0xFFFFFFFF);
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

    /** A tappable area with nothing drawn on it. */
    protected void hit(int bx, int by, int bw, int bh, Runnable action) {
        buttons.add(new Button(bx, by, bw, bh, action));
    }

    protected void button(int bx, int by, int bw, int bh, String label, int color, Runnable action) {
        Draw.round(g, bx, by, bw, bh, 5, color);
        g.drawCenteredString(font, label, bx + bw / 2, by + (bh - 8) / 2, 0xFFFFFFFF);
        hit(bx, by, bw, bh, action);
    }

    protected void icon(int bx, int by, int size, Icon picture, Runnable action) {
        picture.draw(g, bx, by, size);
        hit(bx, by, size, size, action);
    }

    /** A round 18 pixel control with a picture in it. */
    protected void circle(int bx, int by, int color, Icon picture, Runnable action) {
        Draw.round(g, bx, by, 18, 18, 9, color);
        picture.draw(g, bx + 3, by + 3, 12);
        hit(bx, by, 18, 18, action);
    }

    /** Four arrow buttons: 0 up, 1 right, 2 down, 3 left. */
    protected void dpad(int cx, int top, IntConsumer press) {
        button(cx - 11, top, 22, 16, "\u25B2", 0xFF3A3F4D, () -> press.accept(0));
        button(cx - 35, top + 18, 22, 16, "\u25C0", 0xFF3A3F4D, () -> press.accept(3));
        button(cx - 11, top + 18, 22, 16, "\u25BC", 0xFF3A3F4D, () -> press.accept(2));
        button(cx + 13, top + 18, 22, 16, "\u25B6", 0xFF3A3F4D, () -> press.accept(1));
    }

    protected void card(int left, int top, int width, int height) {
        Draw.round(g, left, top, width, height, 7, 0x660E1424);
    }

    protected void title(String text) {
        g.drawString(font, text, x + 8, y + 9, 0xFFFFFFFF, true);
    }

    protected void big(String text, int cx, int top, float scale, int color) {
        Draw.text(g, font, text, cx, top, scale, color, true, true);
    }

    protected void small(String text, int cx, int top, int color) {
        big(text, cx, top, 0.7f, color);
    }

    /** The tiny name under an icon or widget. */
    protected void caption(String text, int cx, int top) {
        big(text, cx, top, 0.55f, 0xFFFFFFFF);
    }
}
