package com.foldphone;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.lwjgl.glfw.GLFW;

class SnakeApp extends App {
    private static final int COLS = 13;
    private static final int ROWS = 14;
    private static final int STEP = 170;
    private static int best;
    private final List<Integer> body = new ArrayList<>();
    private final Random random = new Random();
    private int heading;
    private int next;
    private int food;
    private boolean running;
    private boolean dead;
    private long last;

    SnakeApp() {
        reset();
    }

    private void reset() {
        body.clear();
        body.add(7 * COLS + 4);
        body.add(7 * COLS + 3);
        body.add(7 * COLS + 2);
        heading = 1;
        next = 1;
        running = false;
        dead = false;
        placeFood();
    }

    private void placeFood() {
        do {
            food = random.nextInt(COLS * ROWS);
        } while (body.contains(food));
    }

    /** 0 up, 1 right, 2 down, 3 left. */
    private void turn(int way) {
        if (dead) reset();
        if ((way + 2) % 4 != heading) next = way;
        running = true;
    }

    private void step() {
        heading = next;
        int col = body.get(0) % COLS + (heading == 1 ? 1 : heading == 3 ? -1 : 0);
        int row = body.get(0) / COLS + (heading == 2 ? 1 : heading == 0 ? -1 : 0);
        int cell = row * COLS + col;
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS || body.subList(0, body.size() - 1).contains(cell)) {
            dead = true;
            running = false;
            return;
        }
        body.add(0, cell);
        if (cell == food) placeFood();
        else body.remove(body.size() - 1);
        best = Math.max(best, body.size() - 3);
    }

    @Override
    boolean key(int key) {
        if (key == GLFW.GLFW_KEY_UP) turn(0);
        else if (key == GLFW.GLFW_KEY_RIGHT) turn(1);
        else if (key == GLFW.GLFW_KEY_DOWN) turn(2);
        else if (key == GLFW.GLFW_KEY_LEFT) turn(3);
        else return false;
        return true;
    }

    @Override
    protected void render() {
        long now = System.currentTimeMillis();
        if (!running || now - last > 600) last = now;
        while (running && now - last >= STEP) {
            last += STEP;
            step();
        }
        title("Snake " + (body.size() - 3) + "  Best " + best);
        int left = x + (w - COLS * 8) / 2;
        int top = y + 22;
        g.fill(left, top, left + COLS * 8, top + ROWS * 8, 0xFF1E3A24);
        g.fill(left + food % COLS * 8 + 1, top + food / COLS * 8 + 1, left + food % COLS * 8 + 7,
                top + food / COLS * 8 + 7, 0xFFE0453A);
        for (int i = 0; i < body.size(); i++) {
            int col = body.get(i) % COLS * 8;
            int row = body.get(i) / COLS * 8;
            g.fill(left + col, top + row, left + col + 7, top + row + 7, i == 0 ? 0xFFD6F5A0 : 0xFF8CCB4A);
        }
        if (dead) big("Game over", x + w / 2, top + 50, 1.3f, 0xFFFFFFFF);
        dpad(x + w / 2, y + 140, this::turn);
    }
}
