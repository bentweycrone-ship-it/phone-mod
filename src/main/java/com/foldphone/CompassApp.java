package com.foldphone;

import net.minecraft.client.Minecraft;

class CompassApp extends App {
    @Override
    protected void render() {
        title("Compass");
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        int cx = x + w / 2;
        int cy = y + 92;
        float yaw = mc.player.getYRot();
        Draw.round(g, cx - 48, cy - 48, 96, 96, 48, 0xFF2A2E3B);

        String[] letters = {"N", "E", "S", "W"};
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(180 - yaw + i * 90);
            g.drawCenteredString(font, letters[i], cx + (int) (Math.sin(angle) * 37),
                    cy - 4 - (int) (Math.cos(angle) * 37), i == 0 ? 0xFFFF5A68 : 0xFFFFFFFF);
        }
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().rotate((float) Math.toRadians(180 - yaw));
        g.fill(-2, -26, 2, 0, 0xFFFF5A68);
        g.fill(-2, 0, 2, 26, 0xFFD9DEE8);
        g.pose().popMatrix();

        int heading = Math.floorMod(Math.round(yaw + 180), 360);
        big(heading + "\u00B0", cx, y + 146, 1.5f, 0xFFFFFFFF);
        small("X " + mc.player.blockPosition().getX() + "   Y " + mc.player.blockPosition().getY()
                + "   Z " + mc.player.blockPosition().getZ(), cx, y + 168, 0xFFBFD0FF);
    }
}
