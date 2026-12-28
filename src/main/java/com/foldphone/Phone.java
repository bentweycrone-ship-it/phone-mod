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

    private static boolean showingTwo() {
        return split && fold == 1;
    }

    /** Status circle, dock or app controls down the sides, and the fold button under the phone. */
    private static final App CHROME = new App() {
        @Override
        protected void render() {
            int rx = x + w - RAIL;
            Draw.round(g, rx + 4, y + 4, 16, 16, 8, 0xDD000000);
            g.fill(rx + 8, y + 13, rx + 10, y + 15, 0xFFFFFFFF);
            g.fill(rx + 11, y + 11, rx + 13, y + 15, 0xFFFFFFFF);
            g.fill(rx + 14, y + 9, rx + 16, y + 15, 0xFFFFFFFF);
            small(ClockApp.worldTime(), rx + RAIL / 2, y + 23, 0xFFFFFFFF);
            Draw.round(g, rx + 8, y + 33, 8, 20, 4, 0xFF000000);

            int dark = 0xCC2A2D38;
            if (LEFT.app instanceof HomeApp && !showingTwo()) {
                Draw.round(g, rx + 1, y + 60, RAIL - 2, 76, 9, 0x55FFFFFF);
                icon(rx + 3, y + 63, 18, 0xFF50535F, Icon.CAMERA, Phone::openCamera);
                icon(rx + 3, y + 89, 18, 0xFFD0487F, Icon.PHOTOS, () -> LEFT.open(new PhotosApp()));
                icon(rx + 3, y + 115, 18, 0xFF2D5FA8, Icon.CLOCK, () -> LEFT.open(new ClockApp()));
            } else {
                Pane right = showingTwo() ? RIGHT : LEFT;
                icon(rx + 3, y + 92, 18, dark, Icon.BACK, () -> back(right));
                icon(rx + 3, y + 116, 18, dark, Icon.HOME, Phone::home);
                if (fold == 1) {
                    icon(rx + 3, y + 164, 18, split ? 0xFFB8860B : dark, Icon.SPLIT, Phone::toggleSplit);
                }
                if (showingTwo()) icon(x + 3, y + 92, 18, dark, Icon.BACK, () -> back(LEFT));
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
        split = false;
        LEFT.open(new HomeApp());
        RIGHT.open(new HomeApp());
        selected = 0;
    }

    private static void toggleSplit() {
        split = !split;
        if (split) RIGHT.open(new PickerApp());
        else if (LEFT.app instanceof PickerApp) home();
        selected = 0;
    }

    /** Back button beside one app. In split view it first offers another app, then closes that half. */
    private static void back(Pane pane) {
        if (!showingTwo()) {
            home();
        } else if (!(pane.app instanceof PickerApp)) {
            pane.open(new PickerApp());
        } else {
            if (pane == LEFT) {
                App moved = RIGHT.app;
                RIGHT.app = null;
                LEFT.open(moved);
            }
            toggleSplit();
        }
        selected = 0;
    }

    static void back() {
        if (split && unfolded) back(RIGHT);
        else if (!(LEFT.app instanceof HomeApp)) home();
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
        if (showingTwo()) apps.add(RIGHT.app);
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
        // One wallpaper and one layout across the whole screen, also while it is unfolding.
        g.enableScissor(left, top, left + screenW, top + PANE_H);
        Wallpaper.draw(g, Wallpaper.chosen(), left, top, screenW, PANE_H);
        if (showingTwo()) {
            int half = screenW / 2;
            pane(g, font, LEFT.app, left, left + RAIL, top, half, half - RAIL);
            pane(g, font, RIGHT.app, left + half, left + half, top, half, half - RAIL);
            g.fill(left + half - 2, top, left + half + 2, top + PANE_H, 0xFF000000);
            Draw.round(g, left + half - 1, top + PANE_H / 2 - 14, 2, 28, 1, 0xFFAAAAAA);
        } else {
            pane(g, font, LEFT.app, left, left, top, screenW, screenW - RAIL);
        }
        g.disableScissor();
        CHROME.draw(g, font, left, top, screenW, PANE_H);
    }

    private static void pane(GuiGraphics g, Font font, App app, int areaX, int appX, int top, int areaW, int appW) {
        if (app.background() != 0) g.fill(areaX, top, areaX + areaW, top + PANE_H, app.background());
        app.draw(g, font, appX, top, appW, PANE_H);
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
