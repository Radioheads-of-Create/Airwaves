package dev.radioheads.airwaves.content.block.transceiver.am;


import dev.radioheads.airwaves.api.annotations.NothingNullByDefault;
import dev.radioheads.airwaves.content.block.transmitter.AbstractTransmitterBlock;
import dev.radioheads.airwaves.content.entity.block.transceiver.am.AmTransmitterBlockEntity;
import dev.radioheads.airwaves.registry.AirwaveBlockEntities;
import dev.radioheads.airwaves.registry.AirwaveRadioBands;
import net.minecraft.world.level.block.entity.BlockEntityType;


@NothingNullByDefault
public class AmTransmitterBlock extends AbstractTransmitterBlock<AmTransmitterBlockEntity> {
    public AmTransmitterBlock(Properties properties, int ratedWatts) {
        super(properties, ratedWatts, AirwaveRadioBands.AM_BROADCAST);
    }

    @Override
    public Class<AmTransmitterBlockEntity> getBlockEntityClass() {
        return AmTransmitterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AmTransmitterBlockEntity> getBlockEntityType() {
        return AirwaveBlockEntities.AM_TRANSMITTER.get();
    }
}
