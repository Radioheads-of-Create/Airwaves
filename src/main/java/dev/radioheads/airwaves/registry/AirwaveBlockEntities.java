package dev.radioheads.airwaves.registry;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import dev.radioheads.airwaves.Airwaves;
import dev.radioheads.airwaves.client.cable.CableRenderer;
import dev.radioheads.airwaves.client.render.foil_application.FoilApplicationRenderer;
import dev.radioheads.airwaves.client.render.hf.HfTransceiverRenderer;
import dev.radioheads.airwaves.client.render.microphone.MicrophoneRenderer;
import dev.radioheads.airwaves.client.render.telephone.TelephoneRenderer;
import dev.radioheads.airwaves.client.render.transmitter.TransmitterVisual;
import dev.radioheads.airwaves.content.entity.block.*;
import dev.radioheads.airwaves.content.entity.block.transceiver.am.AmTransmitterBlockEntity;

public final class AirwaveBlockEntities {
    private AirwaveBlockEntities() {}

    public static final BlockEntityEntry<RadioBlockEntity> RADIO =
            Airwaves.registrate().blockEntity("radio", RadioBlockEntity::new)
                    .validBlock(AirwaveBlocks.RADIO::get)
                    .register();

    public static final BlockEntityEntry<FoilApplicatorBlockEntity> FOIL_APPLICATOR =
            Airwaves.registrate().blockEntity("foil_applicator", FoilApplicatorBlockEntity::new)
                    .validBlock(AirwaveBlocks.FOIL_APPLICATOR::get)
                    .renderer(() -> FoilApplicationRenderer::new)
                    .register();

    public static final BlockEntityEntry<InsulatorBlockEntity> INSULATOR = Airwaves.registrate().blockEntity("insulator", InsulatorBlockEntity::new)
            .validBlocks(AirwaveBlocks.ANDESITE_INSULATOR, AirwaveBlocks.BRASS_INSULATOR, AirwaveBlocks.SILVER_INSULATOR)
            .renderer(() -> CableRenderer::new)
            .register();

    public static final BlockEntityEntry<RodBaseBlockEntity> ROD_BASE = Airwaves.registrate().blockEntity("rod_base", RodBaseBlockEntity::new)
            .validBlocks(AirwaveBlocks.COPPER_ROD_BASE, AirwaveBlocks.GOLD_ROD_BASE, AirwaveBlocks.SILVER_ROD_BASE)
            .renderer(() -> CableRenderer::new)
            .register();

    public static final BlockEntityEntry<HfTransceiverBlockEntity> HF_TRANSCEIVER = Airwaves.registrate().blockEntity("hf_transceiver", HfTransceiverBlockEntity::new)
            .visual(() -> TransmitterVisual::new)
            .validBlock(AirwaveBlocks.HF_TRANSCEIVER::get)
            .renderer(() -> HfTransceiverRenderer::new)
            .register();

    public static final BlockEntityEntry<AmTransmitterBlockEntity> AM_TRANSMITTER = Airwaves.registrate().blockEntity("am_transmitter", AmTransmitterBlockEntity::new)
            .visual(() -> TransmitterVisual::new)
            .validBlock(AirwaveBlocks.AM_TRANSMITTER::get)
            .register();

    public static final BlockEntityEntry<MicrophoneBlockEntity> MICROPHONE = Airwaves.registrate().blockEntity("microphone", MicrophoneBlockEntity::new)
            .validBlock(AirwaveBlocks.MICROPHONE::get)
            .validBlock(AirwaveBlocks.TURTLE_MIC::get)
            .renderer(() -> MicrophoneRenderer::new)
            .register();

    public static final BlockEntityEntry<TelephoneBlockEntity> TELEPHONE = Airwaves.registrate().blockEntity("telephone", TelephoneBlockEntity::new)
            .validBlock(AirwaveBlocks.TELEPHONE::get)
            .renderer(() -> TelephoneRenderer::new)
            .register();

    public static void init() {}
}
