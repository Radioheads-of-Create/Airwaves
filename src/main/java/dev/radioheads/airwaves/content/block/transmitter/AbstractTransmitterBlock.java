package dev.radioheads.airwaves.content.block.transmitter;

import dev.radioheads.airwaves.api.annotations.NothingNullByDefault;
import dev.radioheads.airwaves.api.radio.RadioBand;
import dev.radioheads.airwaves.api.radio.Tuning;
import dev.radioheads.airwaves.content.block.CabledKineticBlock;
import dev.radioheads.airwaves.content.entity.block.TransmitterBlockEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.function.Supplier;

@NothingNullByDefault
public abstract class AbstractTransmitterBlock<T extends TransmitterBlockEntity> extends CabledKineticBlock<T> {
    public static final BooleanProperty ON_AIR = BooleanProperty.create("on_air");

    private final int ratedWatts;
    private final Supplier<RadioBand> band;

    protected AbstractTransmitterBlock(Properties properties, int ratedWatts, Supplier<RadioBand> band) {
        super(properties);
        this.ratedWatts = ratedWatts;
        this.band = band;
        registerDefaultState(defaultBlockState().setValue(ON_AIR, false));
    }

    public int ratedWatts() {
        return this.ratedWatts;
    }

    public Tuning defaultTuning() {
        return new Tuning(this.band.get().defaultHertz(), Holder.direct(this.band.get()));
    }

    protected Supplier<RadioBand> band() {
        return this.band;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ON_AIR);
    }
}
