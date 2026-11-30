package dev.radioheads.airwaves.client.render.display;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public final class ScreenQuad {
    private ScreenQuad() {}

    public static void draw(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation texture, float[] rect, float lift, int light) {
        float x0 = rect[0] / 16.0F, y0 = rect[1] / 16.0F, x1 = rect[3] / 16.0F, y1 = rect[4] / 16.0F;
        float z = (rect[2] - lift) / 16.0F;
        VertexConsumer consumer = buffer.getBuffer(RenderType.text(texture));
        Matrix4f pose = poseStack.last().pose();
        consumer.addVertex(pose, x1, y1, z).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setLight(light);
        consumer.addVertex(pose, x1, y0, z).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setLight(light);
        consumer.addVertex(pose, x0, y0, z).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setLight(light);
        consumer.addVertex(pose, x0, y1, z).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setLight(light);
    }
}