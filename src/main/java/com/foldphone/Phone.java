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

    static final int RAIL = 24;
    private static boolean split;

    /** Controls down the right side of the screen, plus the fold button under the phone. */
    private static final App CHROME = new App() {
        @Override
        protected void render() {
            int rx = x + w - RAIL;
            g.fill(rx, y, x + w, y + h, 0x66000000);
            g.fill(rx + 3, y + 3, rx + RAIL - 3, y + 19, 0xAA000000);
            small(ClockApp.worldTime(), rx + RAIL / 2, y + 8, 0xFFFFFFFF);
            if (fold == 0) g.fill(rx + 8, y + 24, rx + RAIL - 8, y + 52, 0xFF000000);

            boolean atHome = LEFT.app instanceof HomeApp && !(split && fold == 1);
            if (atHome) {
                icon(rx + 3, y + 62, 18, 0xFF4A4A55, Icon.CAMERA, Phone::openCamera);
                icon(rx + 3, y + 86, 18, 0xFFC2477A, Icon.PHOTOS, () -> LEFT.open(new PhotosApp()));
                icon(rx + 3, y + 110, 18, 0xFF1F7A45, Icon.CARDS, () -> LEFT.open(new BlackjackApp()));
                icon(rx + 3, y + 134, 18, 0xFF2D5FA8, Icon.CLOCK, () -> LEFT.open(new ClockApp()));
            } else {
                icon(rx + 3, y + 110, 18, 0xFF4A4A55, Icon.HOME, Phone::home);
            }
            if (fold == 1) {
                icon(rx + 3, y + 164, 18, split ? 0xFFB8860B : 0xFF4A4A55, Icon.SPLIT, Phone::toggleSplit);
            }
            button(x + w / 2 - 30, y + h + 12, 60, 16, unfolded ? "Fold" : "Unfold", 0xFF4A4A55,
                    () -> unfolded = !unfolded);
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

    static void openCamera() {
        Minecraft.getInstance().setScreen(new CameraScreen());
    }

    static void showPhotos() {
        LEFT.open(new PhotosApp());
        selected = 0;
    }

    static boolean isUnfolded() {
        return unfolded;
    }

    private static void home() {
        LEFT.open(new HomeApp());
        RIGHT.open(new HomeApp());
        selected = 0;
    }

    private static void toggleSplit() {
        split = !split;
        RIGHT.open(new HomeApp());
        selected = 0;
    }

    static void back() {
        boolean two = split && unfolded;
        if (two && !(RIGHT.app instanceof HomeApp)) RIGHT.open(new HomeApp());
        else if (!(LEFT.app instanceof HomeApp)) LEFT.open(new HomeApp());
        else if (two) split = false;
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
        if (fold == 1 && split) apps.add(RIGHT.app);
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
            int room = screenW - RAIL;
            if (fold == 1 && split) {
                LEFT.app.draw(g, font, left, top, room / 2, PANE_H);
                RIGHT.app.draw(g, font, left + room / 2, top, room / 2, PANE_H);
                g.fill(left + room / 2 - 1, top + 4, left + room / 2 + 1, top + PANE_H - 4, 0xCCFFFFFF);
            } else {
                LEFT.app.draw(g, font, left, top, room, PANE_H);
            }
            CHROME.draw(g, font, left, top, screenW, PANE_H);
        } else {
            int shade = (int) (150 * (1 - eased())) << 24;
            g.fill(left + screenW / 2, top, left + screenW, top + PANE_H, shade);
            g.fill(left + screenW / 2 - 1, top, left + screenW / 2 + 1, top + PANE_H, 0xAA000000);
            CHROME.draw(g, font, left, top, screenW, PANE_H);
        }
    }

    /** How far the take-out spin has got, 0 to 1. */
    static float takeOut() {
        float t = Math.min(1, (System.currentTimeMillis() - takenOutAt) / 500f);
        return t * t * (3 - 2 * t);
    }

    /** Held position in GUI pixels: left and top of the screen, then its scale. */
    static float[] held(int guiWidth, int guiHeight) {
        float scale = Math.min(0.75f, guiHeight * 0.75f / TOTAL_H);
        float left = guiWidth - (screenWidth() + 40) * scale;
        float top = guiHeight - (TOTAL_H + 10) * scale + (1 - takeOut()) * TOTAL_H * scale;
        return new float[] {left, top, scale};
    }

    static void drawHeld(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!out || mc.screen != null || mc.options.hideGui || takeOut() < 1) return;
        float[] at = held(g.guiWidth(), g.guiHeight());

        g.pose().pushMatrix();
        g.pose().translate(at[0], at[1]);
        g.pose().scale(at[2], at[2]);
        draw(g, mc.font, 0, 0);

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

    static float openAmount() {
        return eased();
    }
}
