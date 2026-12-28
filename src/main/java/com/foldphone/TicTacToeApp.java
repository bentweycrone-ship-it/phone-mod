package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class TicTacToeApp extends App {
    private static final int[][] LINES = {{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}};
    private static int wins;
    private static int losses;
    private final int[] cells = new int[9];
    private final Random random = new Random();
    private String message = "Your turn";
    private boolean over;

    private void reset() {
        java.util.Arrays.fill(cells, 0);
        message = "Your turn";
        over = false;
    }

    /** The empty cell that would complete a line for this player, or -1. */
    private int finishing(int player) {
        for (int[] line : LINES) {
            int mine = 0;
            int empty = -1;
            for (int cell : line) {
                if (cells[cell] == player) mine++;
                else if (cells[cell] == 0) empty = cell;
            }
            if (mine == 2 && empty >= 0) return empty;
        }
        return -1;
    }

    private void computer() {
        // Now and then it plays carelessly, so it can be beaten.
        int pick = random.nextInt(4) == 0 ? -1 : finishing(2);
        if (pick < 0 && random.nextInt(4) != 0) pick = finishing(1);
        if (pick < 0 && cells[4] == 0) pick = 4;
        if (pick < 0) {
            List<Integer> empty = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                if (cells[i] == 0) empty.add(i);
            }
            pick = empty.get(random.nextInt(empty.size()));
        }
        cells[pick] = 2;
    }

    private boolean finished() {
        for (int[] line : LINES) {
            int player = cells[line[0]];
            if (player != 0 && player == cells[line[1]] && player == cells[line[2]]) {
                if (player == 1) wins++;
                else losses++;
                message = player == 1 ? "You win!" : "Computer wins";
                over = true;
                return true;
            }
        }
        for (int cell : cells) {
            if (cell == 0) return false;
        }
        message = "Draw";
        over = true;
        return true;
    }

    private void tap(int cell) {
        if (over) {
            reset();
            return;
        }
        if (cells[cell] != 0) return;
        cells[cell] = 1;
        if (finished()) return;
        computer();
        finished();
    }

    @Override
    int columns() {
        return 3;
    }

    @Override
    protected void render() {
        title("You " + wins + "  CPU " + losses);
        int left = x + (w - 102) / 2;
        for (int i = 0; i < 9; i++) {
            int cell = i;
            int cx = left + i % 3 * 35;
            int cy = y + 26 + i / 3 * 35;
            Draw.round(g, cx, cy, 32, 32, 4, 0xFF2A2E3B);
            if (cells[i] == 1) {
                for (int d = 8; d < 24; d++) {
                    g.fill(cx + d - 1, cy + d, cx + d + 2, cy + d + 1, 0xFFFF6B6B);
                    g.fill(cx + 30 - d, cy + d, cx + 33 - d, cy + d + 1, 0xFFFF6B6B);
                }
            } else if (cells[i] == 2) {
                Draw.round(g, cx + 7, cy + 7, 18, 18, 9, 0xFF6FD3F0);
                Draw.round(g, cx + 10, cy + 10, 12, 12, 6, 0xFF2A2E3B);
            }
            hit(cx, cy, 32, 32, () -> tap(cell));
        }
        g.drawCenteredString(font, message, x + w / 2, y + 136, 0xFFFFD866);
        button(x + w / 2 - 24, y + 152, 48, 18, "New", 0xFF2D5FA8, this::reset);
    }
}
