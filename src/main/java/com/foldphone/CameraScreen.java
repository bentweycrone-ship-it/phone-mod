package com.foldphone;

import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.client.CameraType;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Live viewfinder: the world itself is the preview. */
public class CameraScreen extends Screen {
    private int baseFov;
    private CameraType baseView;
    private boolean baseHideGui;
    private boolean started;
    private float zoom = 1;
    private boolean selfie;
    private int timerSetting;
    private int countdown = -1;
    private int capture = -1;
    private String status = "";

    private final App controls = new App() {
        @Override
        protected void render() {
            int cx = x + w / 2;
            button(cx - 20, y, 40, 22, "\u25CF", 0xFFD0D0D0, () -> countdown = timerSetting * 20);
            button(cx - 118, y + 2, 28, 18, "0.5x", zoom == 0.5f ? 0xFFB8860B : 0xAA222222, () -> setZoom(0.5f));
            button(cx - 86, y + 2, 28, 18, "1x", zoom == 1 ? 0xFFB8860B : 0xAA222222, () -> setZoom(1));
            button(cx - 54, y + 2, 28, 18, "2x", zoom == 2 ? 0xFFB8860B : 0xAA222222, () -> setZoom(2));
            button(cx + 26, y + 2, 30, 18, "Flip", 0xAA222222, CameraScreen.this::flip);
            button(cx + 60, y + 2, 26, 18, timerSetting == 0 ? "0s" : "3s", 0xAA222222,
                    () -> timerSetting = timerSetting == 0 ? 3 : 0);
            button(cx + 90, y + 2, 30, 18, "Back", 0xAA222222, CameraScreen.this::onClose);
        }
    };

    public CameraScreen() {
        super(Component.literal("Camera"));
    }

    @Override
    protected void init() {
        if (started) return;
        started = true;
        baseFov = minecraft.options.fov().get();
        baseView = minecraft.options.getCameraType();
        baseHideGui = minecraft.options.hideGui;
        minecraft.options.setCameraType(CameraType.FIRST_PERSON);
    }

    private void setZoom(float value) {
        zoom = value;
        double half = Math.atan(Math.tan(Math.toRadians(baseFov) / 2) / value);
        int fov = (int) Math.round(Math.toDegrees(half) * 2);
        minecraft.options.fov().set(Math.max(30, Math.min(110, fov)));
    }

    private void flip() {
        selfie = !selfie;
        minecraft.options.setCameraType(selfie ? CameraType.THIRD_PERSON_FRONT : CameraType.FIRST_PERSON);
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
            try (image) {
                Files.createDirectories(PhotosApp.folder());
                image.writeToFile(PhotosApp.folder().resolve("photo_" + System.currentTimeMillis() + ".png"));
                status = "Saved to Photos";
            } catch (IOException e) {
                status = "Could not save photo";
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
        if (minecraft.options.hideGui && !baseHideGui) return;
        g.fill(0, 0, width, 18, 0xCC000000);
        g.fill(0, height - 40, width, height, 0xCC000000);
        for (int i = 1; i < 3; i++) {
            g.fill(width * i / 3, 18, width * i / 3 + 1, height - 40, 0x44FFFFFF);
            g.fill(0, 18 + (height - 58) * i / 3, width, 19 + (height - 58) * i / 3, 0x44FFFFFF);
        }
        g.drawCenteredString(font, countdown > 0 ? String.valueOf((countdown + 19) / 20) : status,
                width / 2, 5, 0xFFFFFFFF);
        controls.draw(g, font, 0, height - 31, width, 22);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return capture < 0 && event.button() == 0 && controls.click(event.x(), event.y());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (FoldPhoneClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(new PhoneScreen());
    }

    @Override
    public void removed() {
        minecraft.options.fov().set(baseFov);
        minecraft.options.setCameraType(baseView);
        minecraft.options.hideGui = baseHideGui;
    }
}
