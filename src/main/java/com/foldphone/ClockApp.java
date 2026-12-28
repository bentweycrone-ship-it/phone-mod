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
        boolean wide = w > 200;
        int half = wide ? w / 2 : w;
        int top = y + 26;
        card(x + 6, top, half - 12, wide ? 120 : 52);
        big(worldTime(), x + half / 2, top + (wide ? 44 : 11), wide ? 3 : 2, 0xFFFFFFFF);
        small("World time", x + half / 2, top + (wide ? 84 : 36), 0xFFBFD0FF);

        int left = wide ? x + half : x;
        int second = wide ? top : top + 60;
        int mid = left + half / 2;
        card(left + 6, second, half - 12, wide ? 120 : 92);
        small("Stopwatch", mid, second + 10, 0xFFBFD0FF);
        long ms = saved + (running ? System.currentTimeMillis() - startedAt : 0);
        big(String.format("%02d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10), mid, second + 28, 2, 0xFFFFD866);
        button(mid - 46, second + 60, 42, 18, running ? "Stop" : "Start", 0xFF2D5FA8, () -> {
            if (running) saved += System.currentTimeMillis() - startedAt;
            else startedAt = System.currentTimeMillis();
            running = !running;
        });
        button(mid + 4, second + 60, 42, 18, "Reset", 0xFF4A4A55, () -> {
            saved = 0;
            running = false;
        });
    }
}
