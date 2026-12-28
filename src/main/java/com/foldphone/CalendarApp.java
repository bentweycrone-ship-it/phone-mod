package com.foldphone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** The day's Minecraft schedule. */
class CalendarApp extends App {
    private static final String[] MOONS = {"Full moon", "Waning moon", "Half moon", "Thin moon",
            "New moon", "Thin moon", "Half moon", "Waxing moon"};
    private static final String[] EVENTS = {"06:00 Sunrise", "12:00 Noon", "18:00 Sunset", "19:00 Monsters", "00:00 Midnight"};
    private static final int[] TIMES = {0, 6000, 12000, 13000, 18000};
    private static final int[] TINTS = {0xFFFFF0C2, 0xFFCDE8FF, 0xFFFFDCC4, 0xFFFFD0D6, 0xFFE2D6FF};

    static void card(GuiGraphics g, Font font, int left, int top, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Draw.round(g, left, top, width, height, 8, 0xF2FFFFFF);
        if (mc.level == null) return;
        long time = mc.level.getDayTime();
        long day = time / 24000;
        long now = time % 24000;
        Draw.text(g, font, "TODAY", left + 6, top + 6, 0.55f, 0xFFD83A45, false, false);
        Draw.text(g, font, "Day " + (day + 1), left + 6, top + 13, 0.9f, 0xFF15171E, false, false);
        int column = width / 2 - 6;
        for (int i = 0; i < EVENTS.length; i++) {
            int rowTop = top + 26 + i * 15;
            Draw.round(g, left + 4, rowTop, column, 13, 3, now > TIMES[i] ? 0xFFE6E6EA : TINTS[i]);
            Draw.text(g, font, EVENTS[i], left + 7, rowTop + 4, 0.55f, now > TIMES[i] ? 0xFF8B8F9A : 0xFF15171E,
                    false, false);
        }
        int right = left + width / 2 + 2;
        Draw.text(g, font, "TOMORROW", right, top + 6, 0.55f, 0xFF8B8F9A, false, false);
        Draw.text(g, font, "Day " + (day + 2), right, top + 13, 0.9f, 0xFF15171E, false, false);
        Draw.round(g, right, top + 26, column, 13, 3, TINTS[0]);
        Draw.text(g, font, EVENTS[0], right + 3, top + 30, 0.55f, 0xFF15171E, false, false);
        Draw.round(g, right, top + 41, column, 13, 3, TINTS[4]);
        Draw.text(g, font, MOONS[(int) ((day + 1) % 8)], right + 3, top + 45, 0.55f, 0xFF15171E, false, false);
    }

    @Override
    protected void render() {
        title("Calendar");
        int width = Math.min(w - 4, 200);
        card(g, font, x + (w - width) / 2, y + 26, width, 106);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            small("Tonight: " + MOONS[(int) (mc.level.getDayTime() / 24000 % 8)], x + w / 2, y + 144, 0xFFFFFFFF);
        }
    }
}
