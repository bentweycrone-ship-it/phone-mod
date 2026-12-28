package com.foldphone;

import net.minecraft.client.Minecraft;

class MapApp extends App {
    private final MapView map = new MapView();
    private int blocks = 2;

    @Override
    protected void render() {
        title("Map");
        int width = (w - 6) / 3 * 3;
        map.draw(g, x + (w - width) / 2, y + 24, width, 141, 3, blocks);
        button(x + w / 2 - 50, y + 169, 20, 16, "-", 0xFF3A3F4D, () -> blocks = Math.min(8, blocks * 2));
        button(x + w / 2 + 30, y + 169, 20, 16, "+", 0xFF3A3F4D, () -> blocks = Math.max(1, blocks / 2));
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            small(mc.player.blockPosition().getX() + ", " + mc.player.blockPosition().getZ(), x + w / 2, y + 174,
                    0xFFFFFFFF);
        }
    }
}
