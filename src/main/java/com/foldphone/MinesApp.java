package com.foldphone;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

class MinesApp extends App {
    private static final int SIZE = 8;
    private static final int MINES = 10;
    private final boolean[] mine = new boolean[SIZE * SIZE];
    private final boolean[] open = new boolean[SIZE * SIZE];
    private final boolean[] flag = new boolean[SIZE * SIZE];
    private boolean placed;
    private boolean lost;
    private boolean flagging;

    private void reset() {
        Arrays.fill(mine, false);
        Arrays.fill(open, false);
        Arrays.fill(flag, false);
        placed = false;
        lost = false;
    }

    private void place(int safe) {
        Random random = new Random();
        for (int left = MINES; left > 0; ) {
            int cell = random.nextInt(mine.length);
            if (cell != safe && !mine[cell]) {
                mine[cell] = true;
                left--;
            }
        }
        placed = true;
    }

    private int around(int cell) {
        int count = 0;
        for (int row = cell / SIZE - 1; row <= cell / SIZE + 1; row++) {
            for (int col = cell % SIZE - 1; col <= cell % SIZE + 1; col++) {
                if (row >= 0 && row < SIZE && col >= 0 && col < SIZE && mine[row * SIZE + col]) count++;
            }
        }
        return count;
    }

    private void reveal(int start) {
        Deque<Integer> todo = new ArrayDeque<>();
        todo.add(start);
        while (!todo.isEmpty()) {
            int cell = todo.pop();
            if (open[cell] || mine[cell]) continue;
            open[cell] = true;
            if (around(cell) > 0) continue;
            for (int row = cell / SIZE - 1; row <= cell / SIZE + 1; row++) {
                for (int col = cell % SIZE - 1; col <= cell % SIZE + 1; col++) {
                    if (row >= 0 && row < SIZE && col >= 0 && col < SIZE) todo.add(row * SIZE + col);
                }
            }
        }
    }

    private boolean won() {
        int count = 0;
        for (boolean o : open) {
            if (o) count++;
        }
        return count == SIZE * SIZE - MINES;
    }

    private void tap(int cell) {
        if (lost || won()) {
            reset();
        } else if (flagging) {
            if (!open[cell]) flag[cell] = !flag[cell];
        } else if (!flag[cell] && !open[cell]) {
            if (!placed) place(cell);
            if (mine[cell]) lost = true;
            else reveal(cell);
        }
    }

    @Override
    int columns() {
        return SIZE;
    }

    @Override
    protected void render() {
        title(lost ? "Boom! Tap to retry" : won() ? "Cleared!" : "Mines: " + MINES);
        int left = x + (w - SIZE * 13) / 2;
        int top = y + 24;
        int[] colors = {0xFF2D5FA8, 0xFF2E7D32, 0xFFC62828, 0xFF6A1B9A, 0xFF8D4004, 0xFF00695C, 0xFF222222, 0xFF555555};
        for (int i = 0; i < SIZE * SIZE; i++) {
            int cell = i;
            int cx = left + i % SIZE * 13;
            int cy = top + i / SIZE * 13;
            g.fill(cx, cy, cx + 12, cy + 12, open[i] ? 0xFFD7DAE0 : 0xFF7C8496);
            if (!open[i]) g.fill(cx, cy, cx + 12, cy + 1, 0xFFAEB5C4);
            if (lost && mine[i]) {
                g.fill(cx + 3, cy + 3, cx + 9, cy + 9, 0xFF111111);
            } else if (flag[i]) {
                Draw.text(g, font, "F", cx + 6, cy + 2, 1, 0xFFFF5A68, true, true);
            } else if (open[i] && around(i) > 0) {
                Draw.text(g, font, Integer.toString(around(i)), cx + 6, cy + 2, 1, colors[around(i) - 1], true, false);
            }
            hit(cx, cy, 12, 12, () -> tap(cell));
        }
        button(x + w / 2 - 50, y + 140, 48, 18, flagging ? "Flag" : "Dig", flagging ? 0xFFB8860B : 0xFF2D5FA8,
                () -> flagging = !flagging);
        button(x + w / 2 + 2, y + 140, 48, 18, "New", 0xFF8B2635, this::reset);
    }
}
