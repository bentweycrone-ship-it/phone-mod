package com.foldphone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;

/** A top-down map of the land around the player, north at the top. */
final class MapView {
    private int[] colors = new int[0];
    private long sampledAt;
    private int scale;

    void draw(GuiGraphics g, int left, int top, int width, int height, int cell, int blocks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        int cols = width / cell;
        int rows = height / cell;
        long now = System.currentTimeMillis();
        if (colors.length != cols * rows || scale != blocks || now - sampledAt > 500) {
            colors = new int[cols * rows];
            scale = blocks;
            sampledAt = now;
            int px = mc.player.blockPosition().getX();
            int pz = mc.player.blockPosition().getZ();
            int[] above = new int[cols];
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    int bx = px + (col - cols / 2) * blocks;
                    int bz = pz + (row - rows / 2) * blocks;
                    int by = mc.level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz) - 1;
                    BlockPos pos = new BlockPos(bx, by, bz);
                    int rgb = mc.level.getBlockState(pos).getMapColor(mc.level, pos).col;
                    // Darker where the ground drops, so hills show.
                    if (row > 0 && by < above[col]) rgb = (rgb >> 1) & 0x7F7F7F | (rgb & 0x3F3F3F);
                    above[col] = by;
                    colors[row * cols + col] = rgb == 0 ? 0xFF303038 : 0xFF000000 | rgb;
                }
            }
        }
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                g.fill(left + col * cell, top + row * cell, left + (col + 1) * cell, top + (row + 1) * cell,
                        colors[row * cols + col]);
            }
        }
        g.pose().pushMatrix();
        g.pose().translate(left + cols * cell / 2f, top + rows * cell / 2f);
        g.pose().rotate((float) Math.toRadians(mc.player.getYRot() - 180));
        g.fill(-1, -5, 1, -3, 0xFFFFFFFF);
        g.fill(-2, -3, 2, -1, 0xFFFFFFFF);
        g.fill(-3, -1, 3, 1, 0xFFE0453A);
        g.fill(-1, 1, 1, 4, 0xFFE0453A);
        g.pose().popMatrix();
    }
}
