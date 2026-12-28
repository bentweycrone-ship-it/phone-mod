package com.foldphone;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Random;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** You are the bottom paddle. The ball and paddles are kept as fractions of the board. */
class PongApp extends App {
    private static final int BOARD_W = 104;
    private static final int BOARD_H = 130;
    private static final double HALF = 0.13;
    private final Random random = new Random();
    private double paddle = 0.5;
    private double cpu = 0.5;
    private double ballX = 0.5;
    private double ballY = 0.5;
    private double speedX;
    private double speedY;
    private int you;
    private int them;
    private boolean running;
    private long last = System.currentTimeMillis();

    private void serve() {
        if (running) return;
        ballX = 0.5;
        ballY = 0.5;
        speedX = random.nextBoolean() ? 0.4 : -0.4;
        speedY = 0.55;
        running = true;
    }

    private void move(double by) {
        paddle = Math.max(HALF, Math.min(1 - HALF, paddle + by));
    }

    private void update() {
        long now = System.currentTimeMillis();
        double seconds = Math.min(0.05, (now - last) / 1000.0);
        last = now;
        Minecraft mc = Minecraft.getInstance();
        if (InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_LEFT)) move(-0.9 * seconds);
        if (InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT)) move(0.9 * seconds);
        if (!running) return;
        ballX += speedX * seconds;
        ballY += speedY * seconds;
        if (ballX < 0.02 && speedX < 0 || ballX > 0.98 && speedX > 0) speedX = -speedX;
        cpu += Math.max(-0.42 * seconds, Math.min(0.42 * seconds, ballX - cpu));
        if (ballY > 0.93 && speedY > 0 && ballY < 0.97 && Math.abs(ballX - paddle) < HALF + 0.02) {
            speedY = -speedY * 1.05;
            speedX += (ballX - paddle) * 2;
        } else if (ballY < 0.07 && speedY < 0 && ballY > 0.03 && Math.abs(ballX - cpu) < HALF + 0.02) {
            speedY = -speedY * 1.05;
            speedX += (ballX - cpu) * 2;
        } else if (ballY < 0) {
            you++;
            running = false;
        } else if (ballY > 1) {
            them++;
            running = false;
        }
    }

    @Override
    boolean key(int key) {
        if (key == 32) serve();
        return key == 32 || key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT;
    }

    @Override
    protected void render() {
        update();
        title("You " + you + "  CPU " + them);
        int left = x + (w - BOARD_W) / 2;
        int top = y + 22;
        g.fill(left, top, left + BOARD_W, top + BOARD_H, 0xFF000000);
        g.fill(left, top + BOARD_H / 2, left + BOARD_W, top + BOARD_H / 2 + 1, 0x55FFFFFF);
        int half = (int) (HALF * BOARD_W);
        int mine = left + (int) (paddle * BOARD_W);
        int theirs = left + (int) (cpu * BOARD_W);
        g.fill(mine - half, top + BOARD_H - 6, mine + half, top + BOARD_H - 3, 0xFFFFFFFF);
        g.fill(theirs - half, top + 3, theirs + half, top + 6, 0xFFFF6B6B);
        int bx = left + (int) (ballX * BOARD_W);
        int by = top + (int) (ballY * BOARD_H);
        g.fill(bx - 2, by - 2, bx + 2, by + 2, 0xFFFFD866);
        if (!running) small("Tap to serve", x + w / 2, top + 48, 0xFFFFFFFF);
        hit(left, top, BOARD_W, BOARD_H, this::serve);
        button(x + w / 2 - 50, y + 158, 46, 18, "\u25C0", 0xFF3A3F4D, () -> move(-0.16));
        button(x + w / 2 + 4, y + 158, 46, 18, "\u25B6", 0xFF3A3F4D, () -> move(0.16));
    }
}
