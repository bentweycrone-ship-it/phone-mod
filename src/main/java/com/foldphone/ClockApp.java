package com.foldphone;

import net.minecraft.client.Minecraft;

class ClockApp extends App {
    private static long startedAt;
    private static long saved;
    private static boolean running;

    static String worldTime() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return "--:--";
        long t = (mc.level.getDayTime() + 6000) % 24000;
        return String.format("%02d:%02d", t / 1000, (t % 1000) * 60 / 1000);
    }

    @Override
    protected void render() {
        title("Clock");
        g.drawCenteredString(font, "World " + worldTime(), x + w / 2, y + 30, 0xFFFFFFFF);
        long ms = saved + (running ? System.currentTimeMillis() - startedAt : 0);
        g.drawCenteredString(font, String.format("%02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10),
                x + w / 2, y + 60, 0xFFFFD866);
        button(x + 14, y + 80, 50, 18, running ? "Stop" : "Start", 0xFF2D5FA8, () -> {
            if (running) saved += System.currentTimeMillis() - startedAt;
            else startedAt = System.currentTimeMillis();
            running = !running;
        });
        button(x + w - 64, y + 80, 50, 18, "Reset", 0xFF4A4A55, () -> {
            saved = 0;
            running = false;
        });
    }
}
