package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** The phone itself: shared by the held view and the expanded view. */
public final class Phone {
    static final int PANE_W = 134;
    static final int PANE_H = 190;
    static final int TOTAL_H = PANE_H + 34;
    private static final Pane LEFT = new Pane();
    private static final Pane RIGHT = new Pane();
    public static boolean out;
    private static boolean unfolded;
    private static float fold;
    private static long lastFrame;
    private static long takenOutAt;
    private static int selected;

    private static final App CHROME = new App() {
        @Override
        protected void render() {
            button(x, y, 60, 16, unfolded ? "Fold" : "Unfold", 0xFF4A4A55, () -> unfolded = !unfolded);
            button(x + 66, y, 40, 16, "Home", 0xFF4A4A55, Phone::home);
        }
    };

    private Phone() {}

    static void toggle() {
        out = !out;
        if (!out) return;
        takenOutAt = System.currentTimeMillis();
        selected = 0;
        Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
    }

    private static void home() {
        LEFT.open(new HomeApp());
        if (unfolded) RIGHT.open(new HomeApp());
        selected = 0;
    }

    static void back() {
        if (unfolded && !(RIGHT.app instanceof HomeApp)) RIGHT.open(new HomeApp());
        else if (!(LEFT.app instanceof HomeApp)) LEFT.open(new HomeApp());
        else out = false;
        selected = 0;
    }

    private static float eased() {
        return fold * fold * (3 - 2 * fold);
    }

    static int screenWidth() {
        return PANE_W + Math.round(PANE_W * eased());
    }

    private static List<App> visible() {
        List<App> apps = new ArrayList<>();
        if (fold == 0 || fold == 1) apps.add(LEFT.app);
        if (fold == 1) apps.add(RIGHT.app);
        apps.add(CHROME);
        return apps;
    }

    private static int total() {
        return visible().stream().mapToInt(App::count).sum();
    }

    static void scroll(int by) {
        if (total() > 0) selected = Math.floorMod(selected + by, total());
    }

    static void tapSelected() {
        int i = selected;
        for (App app : visible()) {
            if (i < app.count()) {
                app.press(i);
                return;
            }
            i -= app.count();
        }
    }

    static boolean click(double mx, double my) {
        for (App app : visible()) {
            if (app.click(mx, my)) return true;
        }
        return false;
    }

    /** Draws the phone with the top left corner of its screen at (left, top). */
    static void draw(GuiGraphics g, Font font, int left, int top) {
        long now = System.currentTimeMillis();
        float move = Math.min(100, now - lastFrame) / 350f;
        lastFrame = now;
        fold = unfolded ? Math.min(1, fold + move) : Math.max(0, fold - move);
        int screenW = screenWidth();

        g.fill(left - 7, top - 5, left + screenW + 7, top + PANE_H + 5, 0xFF8D8A85);
        g.fill(left - 5, top - 7, left + screenW + 5, top + PANE_H + 7, 0xFF8D8A85);
        g.fill(left - 4, top - 4, left + screenW + 4, top + PANE_H + 4, 0xFF050505);
        g.fill(left + screenW + 7, top + 30, left + screenW + 9, top + 60, 0xFF6E6B66);
        g.fillGradient(left, top, left + screenW, top + PANE_H, 0xFF1B2440, 0xFF4B2A55);

        if (fold == 0 || fold == 1) {
            LEFT.app.draw(g, font, left, top, PANE_W, PANE_H);
            if (fold == 1) {
                RIGHT.app.draw(g, font, left + PANE_W, top, PANE_W, PANE_H);
                g.fill(left + PANE_W - 1, top, left + PANE_W + 1, top + PANE_H, 0x55000000);
            }
        } else {
            int shade = (int) (150 * (1 - eased())) << 24;
            g.fill(left + screenW / 2, top, left + screenW, top + PANE_H, shade);
            g.fill(left + screenW / 2 - 1, top, left + screenW / 2 + 1, top + PANE_H, 0xAA000000);
        }
        CHROME.draw(g, font, left + screenW / 2 - 53, top + PANE_H + 12, 106, 16);
    }

    static void drawHeld(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!out || mc.screen != null || mc.options.hideGui) return;
        float scale = Math.min(0.8f, g.guiHeight() * 0.8f / TOTAL_H);
        float rise = 1 - Math.min(1, (System.currentTimeMillis() - takenOutAt) / 250f);
        int screenW = screenWidth();

        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() - (screenW + 40) * scale,
                g.guiHeight() - (TOTAL_H + 14) * scale + rise * TOTAL_H * scale);
        g.pose().scale(scale, scale);
        g.pose().rotate(-0.05f);

        // Arm coming up from the corner, behind the phone.
        g.fill(screenW - 30, PANE_H - 40, screenW + 36, TOTAL_H + 80, 0xFFB4826A);
        g.fill(screenW + 18, PANE_H - 40, screenW + 36, TOTAL_H + 80, 0xFF9A6C57);
        draw(g, mc.font, 0, 0);
        // Fingers wrapped round the right edge.
        for (int i = 0; i < 4; i++) {
            int fy = 92 + i * 22;
            g.fill(screenW + 2, fy, screenW + 16, fy + 19, 0xFFC2917A);
            g.fill(screenW + 2, fy + 16, screenW + 16, fy + 19, 0xFF9A6C57);
        }

        int i = total() == 0 ? 0 : Math.floorMod(selected, total());
        for (App app : visible()) {
            if (i < app.count()) {
                app.highlight(g, i);
                break;
            }
            i -= app.count();
        }
        g.pose().popMatrix();
    }
}
