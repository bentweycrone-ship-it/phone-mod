package com.foldphone;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.lwjgl.glfw.GLFW;

class Game2048App extends App {
    private static int best;
    private final int[] cells = new int[16];
    private final Random random = new Random();
    private int score;

    Game2048App() {
        reset();
    }

    private void reset() {
        Arrays.fill(cells, 0);
        score = 0;
        spawn();
        spawn();
    }

    private void spawn() {
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            if (cells[i] == 0) empty.add(i);
        }
        if (!empty.isEmpty()) cells[empty.get(random.nextInt(empty.size()))] = random.nextInt(10) == 0 ? 4 : 2;
    }

    /** 0 up, 1 right, 2 down, 3 left. */
    private void move(int way) {
        boolean changed = false;
        for (int line = 0; line < 4; line++) {
            int[] at = new int[4];
            for (int j = 0; j < 4; j++) {
                at[j] = switch (way) {
                    case 0 -> j * 4 + line;
                    case 1 -> line * 4 + 3 - j;
                    case 2 -> (3 - j) * 4 + line;
                    default -> line * 4 + j;
                };
            }
            int[] slid = new int[4];
            int n = 0;
            boolean merged = false;
            for (int j = 0; j < 4; j++) {
                int value = cells[at[j]];
                if (value == 0) continue;
                if (n > 0 && slid[n - 1] == value && !merged) {
                    slid[n - 1] = value * 2;
                    score += value * 2;
                    merged = true;
                } else {
                    slid[n++] = value;
                    merged = false;
                }
            }
            for (int j = 0; j < 4; j++) {
                if (cells[at[j]] != slid[j]) changed = true;
                cells[at[j]] = slid[j];
            }
        }
        if (changed) spawn();
        best = Math.max(best, score);
    }

    private boolean stuck() {
        for (int i = 0; i < 16; i++) {
            if (cells[i] == 0) return false;
            if (i % 4 < 3 && cells[i] == cells[i + 1]) return false;
            if (i < 12 && cells[i] == cells[i + 4]) return false;
        }
        return true;
    }

    @Override
    boolean key(int key) {
        if (key == GLFW.GLFW_KEY_UP) move(0);
        else if (key == GLFW.GLFW_KEY_RIGHT) move(1);
        else if (key == GLFW.GLFW_KEY_DOWN) move(2);
        else if (key == GLFW.GLFW_KEY_LEFT) move(3);
        else return false;
        return true;
    }

    @Override
    protected void render() {
        title("Score " + score + "  Best " + best);
        int left = x + (w - 106) / 2;
        int top = y + 24;
        g.fill(left, top, left + 106, top + 106, 0xFF8F7F6E);
        for (int i = 0; i < 16; i++) {
            int cx = left + 2 + i % 4 * 26;
            int cy = top + 2 + i / 4 * 26;
            int value = cells[i];
            int level = value == 0 ? 0 : Integer.numberOfTrailingZeros(value);
            int color = value == 0 ? 0xFFB4A695 : 0xFF000000 | (0xEE << 16) | (Math.max(60, 228 - level * 18) << 8)
                    | Math.max(40, 210 - level * 30);
            Draw.round(g, cx, cy, 24, 24, 3, color);
            if (value > 0) {
                Draw.text(g, font, Integer.toString(value), cx + 12, cy + 9, value >= 1000 ? 0.75f : 1,
                        level < 3 ? 0xFF4A3F35 : 0xFFFFFFFF, true, false);
            }
        }
        if (stuck()) big("No more moves", x + w / 2, top + 48, 1.1f, 0xFFFFFFFF);
        dpad(x + w / 2, y + 134, this::move);
        button(x + w - 34, y + 172, 30, 14, "New", 0xFF8B2635, this::reset);
    }
}
