package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.lwjgl.glfw.GLFW;

/** Flap through the gaps in the pillars. */
class ElytraApp extends App {
    private static final int BOARD_H = 150;
    private static final int GAP = 52;
    private static int best;

    private static final class Pillar {
        double x;
        final int gapTop;
        boolean passed;

        Pillar(double x, int gapTop) {
            this.x = x;
            this.gapTop = gapTop;
        }
    }

    private final List<Pillar> pillars = new ArrayList<>();
    private final Random random = new Random();
    private double height = 60;
    private double fall;
    private int score;
    private boolean running;
    private boolean dead;
    private long last = System.currentTimeMillis();

    private void flap() {
        if (dead) {
            pillars.clear();
            height = 60;
            fall = 0;
            score = 0;
            dead = false;
            return;
        }
        running = true;
        fall = -105;
    }

    private void update(int width) {
        long now = System.currentTimeMillis();
        double seconds = Math.min(0.05, (now - last) / 1000.0);
        last = now;
        if (!running) return;
        fall += 320 * seconds;
        height += fall * seconds;
        if (pillars.isEmpty() || pillars.get(pillars.size() - 1).x < width - 70) {
            pillars.add(new Pillar(width, 15 + random.nextInt(BOARD_H - GAP - 30)));
        }
        boolean crashed = height < 0 || height + 8 > BOARD_H;
        for (Pillar p : pillars) {
            p.x -= 55 * seconds;
            if (p.x < 34 && p.x + 16 > 22 && (height < p.gapTop || height + 8 > p.gapTop + GAP)) crashed = true;
            if (!p.passed && p.x + 16 < 22) {
                p.passed = true;
                best = Math.max(best, ++score);
            }
        }
        pillars.removeIf(p -> p.x < -16);
        if (crashed) {
            dead = true;
            running = false;
        }
    }

    @Override
    boolean key(int key) {
        if (key != 32 && key != GLFW.GLFW_KEY_UP) return false;
        flap();
        return true;
    }

    @Override
    protected void render() {
        int width = w - 8;
        update(width);
        title("Score " + score + "  Best " + best);
        int left = x + 4;
        int top = y + 22;
        g.fillGradient(left, top, left + width, top + BOARD_H, 0xFF5E9BE6, 0xFFBFE0FF);
        for (Pillar p : pillars) {
            int from = Math.max(left, left + (int) p.x);
            int to = Math.min(left + width, left + (int) p.x + 16);
            if (from >= to) continue;
            g.fill(from, top, to, top + p.gapTop, 0xFF6E7178);
            g.fill(from, top + p.gapTop + GAP, to, top + BOARD_H, 0xFF7A5A3A);
            g.fill(from, top + p.gapTop + GAP, to, top + p.gapTop + GAP + 4, 0xFF5B9C4C);
        }
        int bird = top + (int) height;
        g.fill(left + 22, bird, left + 28, bird + 3, 0xFF8A56C9);
        g.fill(left + 24, bird + 2, left + 34, bird + 6, 0xFF20222A);
        g.fill(left + 22, bird + 5, left + 28, bird + 8, 0xFF8A56C9);
        if (dead) big("Tap to retry", x + w / 2, top + 60, 1.1f, 0xFFFFFFFF);
        else if (!running) big("Tap to fly", x + w / 2, top + 100, 1.1f, 0xFFFFFFFF);
        hit(left, top, width, BOARD_H, this::flap);
    }
}
