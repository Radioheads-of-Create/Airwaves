package dev.radioheads.airwaves.client.render.foil_application;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.radioheads.airwaves.api.foil.FoilType;
import dev.radioheads.airwaves.content.block.FoilApplicatorBlock;
import dev.radioheads.airwaves.content.entity.block.FoilApplicatorBlockEntity;
import dev.radioheads.airwaves.registry.AirwavePartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class FoilApplicationRenderer extends SafeBlockEntityRenderer<FoilApplicatorBlockEntity> {
    private static final int MAX_FOIL_AMOUNT = 250;
    private static final float MIN_RADIAL_SCALE = 0.3f;

    public FoilApplicationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(@NotNull FoilApplicatorBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(FoilApplicatorBlockEntity be, float partialTicks, PoseStack ms,
                              MultiBufferSource buffer, int light, int overlay) {
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);

        BlockState blockState = be.getBlockState();
        Direction facing = blockState.getValue(FoilApplicatorBlock.HORIZONTAL_FACING);

        Vec3 offset = FoilApplicatorBlock.rollOffset(facing);
        float ox = (float) offset.x, oy = (float) offset.y, oz = (float) offset.z;

        Direction rollAxis = facing.getClockWise();
        float angle = be.getRollAngle(partialTicks) / 180f * (float) Math.PI;

        SuperByteBuffer roll = CachedBuffers.partialFacing(AirwavePartialModels.FOIL_ROLL, blockState, facing);
        roll.translate(ox, oy, oz)
                .rotateCentered(angle, rollAxis)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        FoilType type = be.getFoilType();
        if (type != null) {
            float radial = getRadialScale(be.getFoilAmount());
            float[] scale = radialScaleVector(rollAxis, radial);

            SuperByteBuffer foil = CachedBuffers.partialFacing(AirwavePartialModels.FOIL_ROLL_BLOCK, blockState, facing);
            foil.translate(ox, oy, oz)
                    .translate(0.5f, 0.5f, 0.5f)
                    .scale(scale[0], scale[1], scale[2])
                    .translate(-0.5f, -0.5f, -0.5f)
                    .rotateCentered(angle, rollAxis)
                    .light(light)
                    .color(type.color())
                    .renderInto(ms, buffer.getBuffer(RenderType.SOLID).setColor(type.color()));
        }
    }

    private static float getRadialScale(int amount) {
        float fraction = Mth.clamp(amount / (float) MAX_FOIL_AMOUNT, 0f, 1f);
        return Mth.clamp(Mth.sqrt(fraction), MIN_RADIAL_SCALE, 1f);
    }

    private static float[] radialScaleVector(Direction rollAxis, float radial) {
        float sx = rollAxis.getStepX() != 0 ? 1f : radial;
        float sz = rollAxis.getStepZ() != 0 ? 1f : radial;
        return new float[] { sx, radial, sz };
    }
}