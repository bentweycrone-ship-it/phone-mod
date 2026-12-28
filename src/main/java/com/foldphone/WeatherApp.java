package com.foldphone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

class WeatherApp extends App {
    private static boolean night() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.getDayTime() % 24000 >= 13000;
    }

    private static boolean noSky() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null || !mc.level.dimensionType().hasSkyLight();
    }

    static String describe() {
        Minecraft mc = Minecraft.getInstance();
        if (noSky()) return "No sky here";
        if (mc.level.isThundering()) return "Thunderstorm";
        if (mc.level.isRaining()) return "Rain or snow";
        return night() ? "Clear night" : "Sunny";
    }

    static String nextChange() {
        Minecraft mc = Minecraft.getInstance();
        if (noSky()) return "";
        long now = mc.level.getDayTime() % 24000;
        long seconds = ((night() ? 24000 : 13000) - now) / 20;
        return String.format("%s in %d:%02d", night() ? "Day" : "Night", seconds / 60, seconds % 60);
    }

    /** Sun, moon or cloud, about 30 pixels wide, centred on (x, y). */
    static void picture(GuiGraphics g, int x, int y) {
        Minecraft mc = Minecraft.getInstance();
        if (noSky()) return;
        boolean wet = mc.level.isRaining();
        Draw.round(g, x - 11, y - 14, 18, 18, 9, night() ? 0xFFE8E8F0 : 0xFFFFD94A);
        if (!wet) return;
        Draw.round(g, x - 14, y - 4, 30, 13, 6, 0xFFD9DEE8);
        Draw.round(g, x - 6, y - 11, 17, 17, 8, 0xFFD9DEE8);
        for (int i = 0; i < 4; i++) g.fill(x - 9 + i * 6, y + 11, x - 7 + i * 6, y + 16, 0xFF7FC4FF);
    }

    @Override
    int background() {
        return night() ? 0xFF1B2352 : 0xFF3F7FD0;
    }

    @Override
    protected void render() {
        title("Weather");
        int cx = x + w / 2;
        g.pose().pushMatrix();
        g.pose().translate(cx, y + 62);
        g.pose().scale(2, 2);
        picture(g, 0, 0);
        g.pose().popMatrix();
        big(describe(), cx, y + 104, 1.3f, 0xFFFFFFFF);
        card(cx - 50, y + 128, 100, 30);
        g.drawCenteredString(font, nextChange(), cx, y + 139, 0xFFFFFFFF);
    }
}
