package com.foldphone;

import net.minecraft.client.Minecraft;

class HomeApp extends App {
    @Override
    protected void render() {
        Minecraft mc = Minecraft.getInstance();
        g.drawCenteredString(font, ClockApp.worldTime(), x + w / 2, y + 14, 0xFFFFFFFF);
        int left = x + (w - 108) / 2;
        button(left, y + 40, 50, 34, "Camera", 0xFF4A4A55, () -> mc.setScreen(new CameraScreen()));
        button(left + 58, y + 40, 50, 34, "Photos", 0xFFC2477A, () -> pane.open(new PhotosApp()));
        button(left, y + 84, 50, 34, "21", 0xFF1F7A45, () -> pane.open(new BlackjackApp()));
        button(left + 58, y + 84, 50, 34, "Clock", 0xFF2D5FA8, () -> pane.open(new ClockApp()));
    }
}
