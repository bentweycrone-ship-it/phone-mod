package com.foldphone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Find the eight pairs. */
class MemoryApp extends App {
    private static final Icon[] PICTURES = {Icon.CAMERA, Icon.MUSIC, Icon.MINE, Icon.SNAKE, Icon.CARDS,
            Icon.WEATHER, Icon.ELYTRA, Icon.COMPASS};
    private final List<Integer> cards = new ArrayList<>();
    private final boolean[] found = new boolean[16];
    private int first = -1;
    private int second = -1;
    private int moves;
    private long turnedAt;

    MemoryApp() {
        reset();
    }

    private void reset() {
        cards.clear();
        for (int i = 0; i < 16; i++) {
            cards.add(i / 2);
            found[i] = false;
        }
        Collections.shuffle(cards);
        first = -1;
        second = -1;
        moves = 0;
    }

    private void tap(int card) {
        if (found[card] || card == first || second >= 0) return;
        if (first < 0) {
            first = card;
            return;
        }
        moves++;
        if (cards.get(first).equals(cards.get(card))) {
            found[first] = true;
            found[card] = true;
            first = -1;
        } else {
            second = card;
            turnedAt = System.currentTimeMillis();
        }
    }

    @Override
    int columns() {
        return 4;
    }

    @Override
    protected void render() {
        if (second >= 0 && System.currentTimeMillis() - turnedAt > 800) {
            first = -1;
            second = -1;
        }
        title("Moves " + moves);
        int left = x + (w - 102) / 2;
        for (int i = 0; i < 16; i++) {
            int card = i;
            int cx = left + i % 4 * 26;
            int cy = y + 26 + i / 4 * 26;
            if (found[i] || i == first || i == second) PICTURES[cards.get(i)].draw(g, cx, cy, 24);
            else Draw.round(g, cx, cy, 24, 24, 4, 0xFF3A56B0);
            hit(cx, cy, 24, 24, () -> tap(card));
        }
        button(x + w / 2 - 24, y + 140, 48, 18, "New", 0xFF2D5FA8, this::reset);
    }
}
