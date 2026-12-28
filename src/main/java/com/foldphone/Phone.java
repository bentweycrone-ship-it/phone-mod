package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/** The phone itself: shared by the held view and the expanded view. */
public final class Phone {
    static final int PANE_W = 134;
    static final int PANE_H = 190;
    static final int TOTAL_H = PANE_H + 34;
    static final int RAIL = 24;
    private static final Pane LEFT = new Pane();
    private static final Pane RIGHT = new Pane();
    public static boolean out;
    private static boolean unfolded;
    private static boolean split;
    private static boolean locked = true;
    private static float fold;
    private static long lastFrame;
    private static long takenOutAt;
    private static int selected;
    private static App shownLeft;
    private static App shownRight;

    private static boolean showingTwo() {
        return split && fold == 1;
    }

    private static final App FOLD_BUTTON = new App() {
        @Override
        protected void render() {
            button(x, y, w, h, unfolded ? "Fold" : "Unfold", 0xFF4A4A55, () -> unfolded = !unfolded);
        }
    };

    private static final App LOCK = new App() {
        @Override
        protected void render() {
            Minecraft mc = Minecraft.getInstance();
            int cx = x + w / 2;
            hit(x, y, w, h - 40, Phone::unlock);
            small("Day " + (mc.level == null ? 1 : mc.level.getDayTime() / 24000 + 1), cx, y + 22, 0xFFFFFFFF);
            big(ClockApp.worldTime(), cx, y + 32, 4, 0xFFFFFFFF);
            hit(x + 10, y + h - 30, w - 50, 30, Phone::unlock);
            small("Click to unlock", cx, y + h - 22, 0xFFFFFFFF);
            Draw.round(g, cx - 24, y + h - 9, 48, 3, 1, 0xFFFFFFFF);
            icon(x + w - 26, y + h - 30, 20, Icon.CAMERA, Phone::openCamera);
        }
    };

    /** Status and dock on the right edge, or back and home controls while in an app. */
    private static final App CHROME = new App() {
        @Override
        protected void render() {
            int rx = x + w - RAIL;
            status(g, font, rx, y);
            int dark = 0xCC2A2D38;
            if (LEFT.app instanceof HomeApp && !showingTwo()) {
                Draw.round(g, rx + 1, y + 56, RAIL - 2, 86, 10, 0x66FFFFFF);
                for (int i = 0; i < Apps.DOCK.length; i++) {
                    Apps app = Apps.DOCK[i];
                    icon(rx + 3, y + 60 + i * 20, 18, app.icon, () -> app.open(LEFT));
                }
                circle(rx + 3, y + 166, 0x88202430, Icon.SEARCH, () -> LEFT.open(new PickerApp()));
            } else {
                Pane right = showingTwo() ? RIGHT : LEFT;
                circle(rx + 3, y + 92, dark, Icon.BACK, () -> back(right));
                circle(rx + 3, y + 116, dark, Icon.HOME, Phone::home);
                if (fold == 1) circle(rx + 3, y + 164, split ? 0xFFB8860B : dark, Icon.SPLIT, Phone::toggleSplit);
                if (showingTwo()) circle(x + 3, y + 92, dark, Icon.BACK, () -> back(LEFT));
            }
        }
    };

    private Phone() {}

    private static void status(GuiGraphics g, Font font, int rx, int top) {
        Draw.text(g, font, ClockApp.worldTime(), rx + RAIL / 2, top + 9, 0.7f, 0xFFFFFFFF, true, true);
        Draw.round(g, rx + 3, top + 18, 18, 18, 9, 0x99202430);
        Icon.WIFI.draw(g, rx + 6, top + 21, 12);
    }

    static void toggle() {
        out = !out;
        if (!out) return;
        takenOutAt = System.currentTimeMillis();
        selected = 0;
        Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
    }

    /** Called when the player leaves the world. */
    static void lock() {
        if (locked) return;
        locked = true;
        MusicApp.stop();
        home();
    }

    private static void unlock() {
        locked = false;
        selected = 0;
    }

    static void openCamera() {
        Minecraft.getInstance().setScreen(new CameraScreen());
    }

    static void showPhotos() {
        locked = false;
        LEFT.open(new PhotosApp());
    }

    static boolean isUnfolded() {
        return unfolded;
    }

    private static void home() {
        split = false;
        LEFT.open(new HomeApp());
        RIGHT.open(new HomeApp());
    }

    private static void toggleSplit() {
        split = !split;
        if (split) RIGHT.open(new PickerApp());
        else if (LEFT.app instanceof PickerApp) home();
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
    }

    static void back() {
        if (locked) out = false;
        else if (split && unfolded) back(RIGHT);
        else if (!(LEFT.app instanceof HomeApp)) home();
        else out = false;
    }

    static boolean key(int key, boolean held) {
        if (locked) {
            if (key != GLFW.GLFW_KEY_ENTER) return false;
            unlock();
            return true;
        }
        if (showingTwo() && RIGHT.app.key(key)) return true;
        if (LEFT.app.key(key)) return true;
        if (!held) return false;
        if (key == GLFW.GLFW_KEY_LEFT) scroll(-1);
        else if (key == GLFW.GLFW_KEY_RIGHT) scroll(1);
        else if (key == GLFW.GLFW_KEY_UP) scroll(-LEFT.app.columns());
        else if (key == GLFW.GLFW_KEY_DOWN) scroll(LEFT.app.columns());
        else if (key == GLFW.GLFW_KEY_ENTER) tapSelected();
        else return false;
        return true;
    }

    private static float eased() {
        return fold * fold * (3 - 2 * fold);
    }

    static int screenWidth() {
        return PANE_W + Math.round(PANE_W * eased());
    }

    private static List<App> visible() {
        List<App> apps = new ArrayList<>();
        if (locked) {
            apps.add(LOCK);
        } else {
            if (fold == 0 || fold == 1) apps.add(LEFT.app);
            if (showingTwo()) apps.add(RIGHT.app);
            apps.add(CHROME);
        }
        apps.add(FOLD_BUTTON);
        return apps;
    }

    private static int total() {
        return visible().stream().mapToInt(App::count).sum();
    }

    static void scroll(int by) {
        if (total() > 0) selected = Math.floorMod(selected + by, total());
    }

    static void tapSelected() {
        int i = total() == 0 ? 0 : Math.floorMod(selected, total());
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
        if (LEFT.app != shownLeft || RIGHT.app != shownRight) {
            shownLeft = LEFT.app;
            shownRight = RIGHT.app;
            selected = 0;
        }
        int screenW = screenWidth();

        g.fill(left - 7, top - 5, left + screenW + 7, top + PANE_H + 5, 0xFF8D8A85);
        g.fill(left - 5, top - 7, left + screenW + 5, top + PANE_H + 7, 0xFF8D8A85);
        g.fill(left - 4, top - 4, left + screenW + 4, top + PANE_H + 4, 0xFF050505);
        g.fill(left + screenW + 7, top + 30, left + screenW + 9, top + 60, 0xFF6E6B66);

        // One wallpaper and one layout across the whole screen, also while it is unfolding.
        g.enableScissor(left, top, left + screenW, top + PANE_H);
        Wallpaper.draw(g, Wallpaper.chosen(), left, top, screenW, PANE_H);
        if (locked) {
            LOCK.draw(g, font, left, top, screenW, PANE_H);
            status(g, font, left + screenW - RAIL, top);
        } else if (showingTwo()) {
            int half = screenW / 2;
            pane(g, font, LEFT.app, left, left + RAIL, top, half, half - RAIL);
            pane(g, font, RIGHT.app, left + half, left + half, top, half, half - RAIL);
            g.fill(left + half - 2, top, left + half + 2, top + PANE_H, 0xFF000000);
            Draw.round(g, left + half - 1, top + PANE_H / 2 - 14, 2, 28, 1, 0xFFAAAAAA);
        } else {
            pane(g, font, LEFT.app, left, left, top, screenW, screenW - RAIL);
        }
        g.disableScissor();
        if (!locked) CHROME.draw(g, font, left, top, screenW, PANE_H);
        if (fold == 0) Draw.round(g, left + screenW - 7, top + 2, 5, 5, 2, 0xFF000000);
        FOLD_BUTTON.draw(g, font, left + screenW / 2 - 30, top + PANE_H + 12, 60, 16);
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
        float scale = Math.min(0.85f, guiHeight * 0.75f / TOTAL_H);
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
