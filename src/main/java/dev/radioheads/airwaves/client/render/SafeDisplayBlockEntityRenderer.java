package dev.radioheads.airwaves.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.radioheads.airwaves.api.annotations.NothingNullByDefault;
import dev.radioheads.airwaves.client.cable.CableRenderer;
import dev.radioheads.airwaves.client.render.display.DisplayScreens;
import dev.radioheads.airwaves.client.render.display.ScreenQuad;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Base renderer for block entities with an optional screen.
 *
 * <p>Drawing order, all inside one push/pop of the pose stack:
 * {@link #applyOrientation}, then {@link #renderBlock}, then the screen.
 * Cables are drawn afterward, outside that transform.
 *
 * @param <T> The block entity type
 * @param <S> The screen state type. When the state changes, that triggers a repaint. A {@link Record} works best for this.
 * */
@NothingNullByDefault
public abstract class SafeDisplayBlockEntityRenderer<T extends BlockEntity, S> extends SafeBlockEntityRenderer<T> {
    public record DisplaySpec(String kind, int width, int height, float[] rect, float lift) {}

    protected SafeDisplayBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    protected boolean canRender(T be) {
        return be.getLevel() != null;
    }

    protected void applyOrientation(T be, PoseStack poseStack) {}

    protected abstract void renderBlock(T be, float partialTicks, PoseStack poseStack,
                                        MultiBufferSource buffer, int light, int overlay);

    @Nullable
    protected abstract S screenState(T be);

    protected abstract DisplaySpec displaySpec();

    protected abstract void paintScreen(S state, int[] pixels);

    protected int screenLight(T be, int light) {
        return light;
    }

    @Override
    protected final void renderSafe(T be, float partialTicks, PoseStack poseStack,
                                    MultiBufferSource buffer, int light, int overlay) {
        if (!canRender(be)) {
            return;
        }
        poseStack.pushPose();
        applyOrientation(be, poseStack);
        renderBlock(be, partialTicks, poseStack, buffer, light, overlay);
        drawScreen(be, poseStack, buffer, light);
        poseStack.popPose();

        CableRenderer.renderCables(be, poseStack, buffer);
    }

    private void drawScreen(T be, PoseStack poseStack, MultiBufferSource buffer, int light) {
        S state = screenState(be);
        if (state == null) {
            return;
        }
        DisplaySpec spec = displaySpec();
        ResourceLocation texture = DisplayScreens.show(spec.kind(), be.getBlockPos(),
                spec.width(), spec.height(), state, pixels -> paintScreen(state, pixels));
        ScreenQuad.draw(poseStack, buffer, texture, spec.rect(), spec.lift(), screenLight(be, light));
    }

    @Override
    public final boolean shouldRenderOffScreen(T be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return CableRenderer.VIEW_DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(T be) {
        return CableRenderer.bounds(be);
    }
}