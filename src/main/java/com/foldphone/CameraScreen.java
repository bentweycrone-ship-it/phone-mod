package com.foldphone;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** The phone held up: its screen is a window onto the world, and only that window is saved. */
public class CameraScreen extends Screen {
    private static final int SIDE = 30;
    public static float zoom = 1;

    private CameraType baseView;
    private boolean baseHideGui;
    private boolean started;
    private boolean selfie;
    private boolean grid = true;
    private int timerSetting;
    private int countdown = -1;
    private int capture = -1;
    private String status = "";

    // Where the phone's screen sits, in GUI pixels, and how big it is drawn.
    private float scale;
    private float left;
    private float top;
    private int screenW;

    private final App controls = new App() {
        @Override
        protected void render() {
            int rx = x + w - SIDE;
            button(rx + 4, y + 6, 22, 18, "\u21BB", 0xFF333333, CameraScreen.this::flip);
            button(rx + 4, y + 30, 22, 18, timerSetting == 0 ? "off" : timerSetting + "s", 0xFF333333,
                    () -> timerSetting = timerSetting == 0 ? 3 : timerSetting == 3 ? 10 : 0);
            button(rx + 2, y + 80, 26, 26, "\u25CF", 0xFFE0E0E0, CameraScreen.this::shoot);
            button(rx + 4, y + 120, 22, 18, "#", grid ? 0xFFB8860B : 0xFF333333, () -> grid = !grid);
            icon(rx + 6, y + 142, 18, 0xFFC2477A, Icon.PHOTOS, () -> {
                Phone.showPhotos();
                CameraScreen.this.onClose();
            });
            button(rx + 4, y + 166, 22, 18, "X", 0xFF8B2635, CameraScreen.this::onClose);

            int cx = x + (w - SIDE) / 2;
            button(cx - 40, y + h - 22, 18, 16, "-", 0xAA000000, () -> addZoom(-0.5f));
            g.drawCenteredString(font, String.format("%.1fx", zoom), cx, y + h - 18, 0xFFFFD866);
            button(cx + 22, y + h - 22, 18, 16, "+", 0xAA000000, () -> addZoom(0.5f));
        }
    };

    public CameraScreen() {
        super(Component.literal("Camera"));
    }

    @Override
    protected void init() {
        if (started) return;
        started = true;
        zoom = 1;
        baseView = minecraft.options.getCameraType();
        baseHideGui = minecraft.options.hideGui;
        minecraft.options.setCameraType(CameraType.FIRST_PERSON);
    }

    private void addZoom(float by) {
        zoom = Math.max(1, Math.min(4, zoom + by));
    }

    private void flip() {
        selfie = !selfie;
        minecraft.options.setCameraType(selfie ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
    }

    private void shoot() {
        status = "";
        countdown = timerSetting * 20;
    }

    @Override
    public void tick() {
        if (countdown > 0) {
            countdown--;
        } else if (countdown == 0) {
            countdown = -1;
            minecraft.options.hideGui = true;
            capture = 3;
        }
        if (capture > 0) {
            capture--;
        } else if (capture == 0) {
            capture = -1;
            save();
        }
    }

    private void save() {
        Screenshot.takeScreenshot(minecraft.getMainRenderTarget(), image -> {
            double px = image.getWidth() / (double) width;
            double py = image.getHeight() / (double) height;
            int cropX = (int) (left * px);
            int cropY = (int) (top * py);
            int cropW = Math.min(image.getWidth() - cropX, (int) ((screenW - SIDE) * scale * px));
            int cropH = Math.min(image.getHeight() - cropY, (int) (Phone.PANE_H * scale * py));
            try (image; NativeImage photo = new NativeImage(cropW, cropH, false)) {
                image.resizeSubRectTo(cropX, cropY, cropW, cropH, photo);
                Files.createDirectories(PhotosApp.folder());
                photo.writeToFile(PhotosApp.folder().resolve("photo_" + System.currentTimeMillis() + ".png"));
                status = "Saved";
            } catch (IOException e) {
                status = "Could not save";
            }
            minecraft.options.hideGui = baseHideGui;
        });
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Keep the live view sharp.
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        screenW = Phone.isUnfolded() ? Phone.PANE_W * 2 : Phone.PANE_W;
        scale = Math.min((height - 24f) / Phone.PANE_H, (width - 24f) / screenW);
        left = (width - screenW * scale) / 2;
        top = (height - Phone.PANE_H * scale) / 2;
        if (minecraft.options.hideGui && !baseHideGui) return;

        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(scale, scale);
        int view = screenW - SIDE;
        int tall = Phone.PANE_H;
        // Phone frame around the viewfinder, which is left see-through.
        g.fill(-7, -7, screenW + 7, 0, 0xFF8D8A85);
        g.fill(-7, tall, screenW + 7, tall + 7, 0xFF8D8A85);
        g.fill(-7, 0, -4, tall, 0xFF8D8A85);
        g.fill(screenW + 4, 0, screenW + 7, tall, 0xFF8D8A85);
        g.fill(-4, -4, screenW + 4, 0, 0xFF050505);
        g.fill(-4, tall, screenW + 4, tall + 4, 0xFF050505);
        g.fill(-4, 0, 0, tall, 0xFF050505);
        g.fill(screenW, 0, screenW + 4, tall, 0xFF050505);
        g.fill(view, 0, screenW, tall, 0xFF101014);
        if (grid) {
            for (int i = 1; i < 3; i++) {
                g.fill(view * i / 3, 0, view * i / 3 + 1, tall, 0x55FFFFFF);
                g.fill(0, tall * i / 3, view, tall * i / 3 + 1, 0x55FFFFFF);
            }
        }
        g.drawCenteredString(font, countdown > 0 ? String.valueOf((countdown + 19) / 20) : status,
                view / 2, 8, 0xFFFFFFFF);
        controls.draw(g, font, 0, 0, screenW, tall);
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1) {
            onClose();
            return true;
        }
        return capture < 0 && event.button() == 0
                && controls.click((event.x() - left) / scale, (event.y() - top) / scale);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        addZoom(scrollY > 0 ? 0.25f : -0.25f);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (FoldPhoneClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_SPACE || event.key() == GLFW.GLFW_KEY_ENTER) {
            shoot();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }

    @Override
    public void removed() {
        zoom = 1;
        minecraft.options.setCameraType(baseView);
        minecraft.options.hideGui = baseHideGui;
    }
}
