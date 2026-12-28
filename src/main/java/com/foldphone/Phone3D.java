package com.foldphone;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.joml.Matrix4f;

/** The 3D arm and folding phone body. The live screen is drawn over its front face by the HUD. */
public final class Phone3D {
    private static final Identifier WHITE = Identifier.withDefaultNamespace("textures/misc/white.png");
    private static final float DEPTH = 0.45f;

    private Phone3D() {}

    public static void render(SubmitNodeCollector collector, LocalPlayer player, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.options.hideGui) return;

        // Camera space without view bobbing, so the body stays lined up with the HUD screen.
        PoseStack pose = new PoseStack();
        pose.mulPose(new Matrix4f(RenderSystem.getModelViewMatrix()).invert());
        arm(mc, pose, collector, player, light);
        body(mc, pose, collector, light);
        mc.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
        mc.renderBuffers().bufferSource().endBatch();
    }

    /** The player's own right arm, placed like the game's empty hand. */
    private static void arm(Minecraft mc, PoseStack pose, SubmitNodeCollector collector, LocalPlayer player, int light) {
        AvatarRenderer<AbstractClientPlayer> renderer = mc.getEntityRenderDispatcher().getPlayerRenderer(player);
        pose.pushPose();
        pose.translate(0.64f, -0.6f, -0.72f);
        pose.mulPose(Axis.YP.rotationDegrees(45));
        pose.translate(-1, 3.6f, 3.5f);
        pose.mulPose(Axis.ZP.rotationDegrees(120));
        pose.mulPose(Axis.XP.rotationDegrees(200));
        pose.mulPose(Axis.YP.rotationDegrees(-135));
        pose.translate(5.6f, 0, 0);
        renderer.renderRightHand(pose, collector, light, player.getSkin().body().texturePath(),
                player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        pose.popPose();
    }

    private static void body(Minecraft mc, PoseStack pose, SubmitNodeCollector collector, int light) {
        int guiW = mc.getWindow().getGuiScaledWidth();
        int guiH = mc.getWindow().getGuiScaledHeight();
        float[] at = Phone.held(guiW, guiH);
        // The hand is always drawn with a 70 degree field of view: this is one GUI pixel at DEPTH.
        float pixel = (float) (2 * DEPTH * Math.tan(Math.toRadians(35)) / guiH);
        float unit = pixel * at[2];
        float w = Phone.screenWidth() * unit;
        float h = Phone.PANE_H * unit;
        float cx = (at[0] - guiW / 2f) * pixel + w / 2;
        float cy = (guiH / 2f - at[1]) * pixel - h / 2;
        float hw = w / 2;
        float hh = h / 2;
        float m = 6 * unit;
        float t = (11 - 5 * Phone.openAmount()) * unit; // thinner when open

        pose.pushPose();
        pose.translate(cx, cy, -DEPTH - t / 2);
        pose.mulPose(Axis.YP.rotationDegrees(180 * (1 - Phone.takeOut())));
        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(WHITE), (p, v) -> {
            float z = t / 2;
            // Frame, inset back glass and black front.
            box(p, v, light, -hw - m, -hh - m, -z, hw + m, hh + m, z - unit, 0xFF9B978F);
            box(p, v, light, -hw - m / 2, -hh - m / 2, z - unit, hw + m / 2, hh + m / 2, z, 0xFF08080A);
            box(p, v, light, -hw, -hh, -z - unit, hw, hh, -z, 0xFF2A2F45);
            // Side button and volume keys.
            box(p, v, light, hw + m, hh * 0.3f, -z / 2, hw + m + 2 * unit, hh * 0.65f, z / 2, 0xFF6E6B66);
            box(p, v, light, -hw * 0.6f, hh + m, -z / 2, -hw * 0.2f, hh + m + 2 * unit, z / 2, 0xFF6E6B66);
            // Hinge.
            box(p, v, light, -2 * unit, -hh - m - unit, -z - unit, 2 * unit, -hh - m, z, 0xFF55524E);
            // Camera bar with two lenses on the back.
            float top = hh - 6 * unit;
            box(p, v, light, -hw, top - 26 * unit, -z - 5 * unit, -hw + 58 * unit, top, -z, 0xFF7E7A73);
            for (int i = 0; i < 2; i++) {
                float x = -hw + (7 + i * 25) * unit;
                box(p, v, light, x, top - 22 * unit, -z - 8 * unit, x + 18 * unit, top - 4 * unit, -z - 5 * unit, 0xFF111114);
                box(p, v, light, x + 5 * unit, top - 17 * unit, -z - 9 * unit, x + 13 * unit, top - 9 * unit, -z - 8 * unit, 0xFF24405E);
            }
        });
        pose.popPose();
    }

    private static void box(PoseStack.Pose p, VertexConsumer v, int light,
            float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        face(p, v, light, color, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        face(p, v, light, color, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        face(p, v, light, color, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        face(p, v, light, color, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        face(p, v, light, color, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        face(p, v, light, color, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    private static void face(PoseStack.Pose p, VertexConsumer v, int light, int color,
            float nx, float ny, float nz, float... c) {
        for (int i = 0; i < 4; i++) {
            v.addVertex(p, c[i * 3], c[i * 3 + 1], c[i * 3 + 2])
                    .setColor(color)
                    .setUv(0.5f, 0.5f)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(p, nx, ny, nz);
        }
    }
}
