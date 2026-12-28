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

    void close() {}

    /** Text at 70 percent size, centred on cx. */
    protected void small(String text, int cx, int top, int color) {
        g.pose().pushMatrix();
        g.pose().translate(cx, top);
        g.pose().scale(0.7f, 0.7f);
        g.drawCenteredString(font, text, 0, 0, color);
        g.pose().popMatrix();
    }

    /** A button with one of our own simple pictures on it. */
    protected void icon(int bx, int by, int size, int color, Icon picture, Runnable action) {
        button(bx, by, size, size, "", color, action);
        picture.draw(g, bx + size / 2, by + size / 2, color);
    }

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

    protected void button(int bx, int by, int bw, int bh, String label, int color, Runnable action) {
        g.fill(bx + 1, by, bx + bw - 1, by + bh, color);
        g.fill(bx, by + 1, bx + bw, by + bh - 1, color);
        g.drawCenteredString(font, label, bx + bw / 2, by + (bh - 8) / 2, 0xFFFFFFFF);
        buttons.add(new Button(bx, by, bw, bh, action));
    }

    protected void title(String text) {
        g.drawCenteredString(font, text, x + w / 2, y + 6, 0xFFFFFFFF);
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
