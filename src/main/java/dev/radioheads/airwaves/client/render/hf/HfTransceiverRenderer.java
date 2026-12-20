package dev.radioheads.airwaves.client.render.hf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.radioheads.airwaves.api.annotations.NothingNullByDefault;
import dev.radioheads.airwaves.api.antenna.AntennaProfile;
import dev.radioheads.airwaves.client.render.SafeDisplayBlockEntityRenderer;
import dev.radioheads.airwaves.client.render.display.Display;
import dev.radioheads.airwaves.content.block.transceiver.hf.HfTransceiverBlock;
import dev.radioheads.airwaves.content.block.transceiver.hf.HfTransceiverControl;
import dev.radioheads.airwaves.content.block.transceiver.hf.HfTransceiverPanel;
import dev.radioheads.airwaves.content.entity.block.HfTransceiverBlockEntity;
import dev.radioheads.airwaves.registry.AirwavePartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

@NothingNullByDefault
public class HfTransceiverRenderer extends SafeDisplayBlockEntityRenderer<HfTransceiverBlockEntity, HfTransceiverLayout.Frame> {
    private static final float KEY_TRAVEL = 0.12F / 16.0F;
    private static final float EASE = 0.35F;
    private static final float SCREEN_LIFT = 0.01F;
    private static final DisplaySpec SCREEN_SPEC = new DisplaySpec("hf_transceiver", HfTransceiverLayout.WIDTH, HfTransceiverLayout.HEIGHT, HfTransceiverControl.SCREEN, SCREEN_LIFT);

    private final Map<HfTransceiverBlockEntity, float[]> angles = new WeakHashMap<>();

    public HfTransceiverRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean canRender(HfTransceiverBlockEntity transceiver) {
        return transceiver.getLevel() != null && transceiver.getBlockState().getBlock() instanceof HfTransceiverBlock;
    }

    @Override
    protected void applyOrientation(HfTransceiverBlockEntity transceiver, PoseStack poseStack) {
        BlockState state = transceiver.getBlockState();
        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-HfTransceiverPanel.modelRotation(state.getValue(HfTransceiverBlock.HORIZONTAL_FACING))));
        poseStack.translate(-0.5, 0.0, -0.5);
    }

    @Override
    protected void renderBlock(HfTransceiverBlockEntity transceiver, float partialTicks, PoseStack poseStack,
                               MultiBufferSource buffer, int light, int overlay) {
        BlockState state = transceiver.getBlockState();
        HfTransceiverBlock.Finish finish = state.getValue(HfTransceiverBlock.FINISH);
        long now = transceiver.getLevel().getGameTime();
        VertexConsumer cutout = buffer.getBuffer(RenderType.cutout());
        float[] shown = this.angles.computeIfAbsent(transceiver, key -> new float[] {
                angle(key, HfTransceiverControl.VFO), angle(key, HfTransceiverControl.SQL), angle(key, HfTransceiverControl.AF)});

        int knob = 0;
        for (HfTransceiverControl control : HfTransceiverControl.values()) {
            poseStack.pushPose();
            if (control.kind == HfTransceiverControl.Kind.KEY) {
                if (transceiver.pressedRecently(control, now)) {
                    poseStack.translate(0.0, 0.0, KEY_TRAVEL);
                }
            } else {
                int index = knob++;
                shown[index] += (angle(transceiver, control) - shown[index]) * EASE;
                float[] pivot = control.pivot;
                poseStack.translate(pivot[0] / 16.0F, pivot[1] / 16.0F, pivot[2] / 16.0F);
                poseStack.mulPose(control.axis == 'x' ? Axis.XP.rotationDegrees(shown[index]) : Axis.ZP.rotationDegrees(shown[index]));
                poseStack.translate(-pivot[0] / 16.0F, -pivot[1] / 16.0F, -pivot[2] / 16.0F);
            }
            CachedBuffers.partial(AirwavePartialModels.hfTransceiver(finish, control.id()), state).light(light).renderInto(poseStack, cutout);
            poseStack.popPose();
        }

        boolean onAir = state.getValue(HfTransceiverBlock.ON_AIR);
        led(poseStack, cutout, state, finish, "on_air", onAir, light);
        led(poseStack, cutout, state, finish, "rx", !onAir && transceiver.receiving(), light);
    }

    @Override
    protected HfTransceiverLayout.Frame screenState(HfTransceiverBlockEntity transceiver) {
        BlockState state = transceiver.getBlockState();
        boolean onAir = state.getValue(HfTransceiverBlock.ON_AIR);
        HfTransceiverBlock.Finish finish = state.getValue(HfTransceiverBlock.FINISH);
        long now = transceiver.getLevel().getGameTime();

        AntennaProfile antenna = transceiver.antennaProfile();
        String antennaText = transceiver.antennaShown(now) ? switch (antenna.shape()) {
            case NONE -> "NONE";
            case WHIP -> "WHIP";
            case DIPOLE -> "DIPOLE";
            case YAGI -> "YAGI " + antenna.elements();
            case TOP_LOADED -> "TOP HAT";
        } : null;

        return new HfTransceiverLayout.Frame(
                !transceiver.standby(), onAir, transceiver.slotB(), transceiver.locked(), transceiver.fast(), transceiver.megahertz(),
                Math.round(transceiver.signal() * 15.0F), transceiver.receiving(), transceiver.hertz(), transceiver.displayWatts(),
                transceiver.powerShown(now) && now / 3 % 2 == 0,
                antennaText, antennaText == null ? null : String.format(Locale.ROOT, "-%.1fDB", transceiver.feedLossDb()),
                transceiver.volumeShown(now) ? Math.round(transceiver.knobVolume() * 100.0F) : -1,
                finish == HfTransceiverBlock.Finish.BLACK ? Display.AMBER : Display.GREEN);
    }

    @Override
    protected DisplaySpec displaySpec() {
        return SCREEN_SPEC;
    }

    @Override
    protected void paintScreen(HfTransceiverLayout.Frame frame, int[] pixels) {
        HfTransceiverLayout.paint(pixels, frame);
    }

    @Override
    protected int screenLight(HfTransceiverBlockEntity transceiver, int light) {
        return transceiver.standby() ? light : LightTexture.FULL_BRIGHT;
    }

    private static float angle(HfTransceiverBlockEntity transceiver, HfTransceiverControl control) {
        return switch (control) {
            case VFO -> transceiver.tuningSteps() * 3.6F;
            case SQL -> transceiver.knobSquelch() * 270.0F;
            case AF -> transceiver.knobVolume() * 540.0F;
            default -> 0.0F;
        };
    }

    private static void led(PoseStack poseStack, VertexConsumer consumer, BlockState state, HfTransceiverBlock.Finish finish, String name, boolean lit, int light) {
        CachedBuffers.partial(AirwavePartialModels.hfTransceiver(finish, lit ? name + "_lit" : name), state)
                .light(lit ? LightTexture.FULL_BRIGHT : light)
                .renderInto(poseStack, consumer);
    }
}