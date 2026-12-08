package dev.radioheads.airwaves.core;

import dev.radioheads.airwaves.api.annotations.NothingNullByDefault;
import dev.radioheads.airwaves.api.radio.Tuning;
import dev.radioheads.airwaves.network.RadioSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

@NothingNullByDefault
public interface ServerLevelAirwave {
    default ServerLevel airwave$self() {
        return (ServerLevel) this;
    }

    default void playRadio(BlockPos pos, SoundEvent sound, Tuning frequency) {
        playRadio(pos, sound, frequency, 1.0F, 1.0F);
    }

    default void playRadio(BlockPos pos, SoundEvent sound, Tuning frequency, float volume, float pitch) {
        playRadio(pos, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.RECORDS, frequency, volume, pitch);
    }

    default void playRadio(BlockPos pos, SoundEvent sound, SoundSource category, Tuning frequency, float volume, float pitch) {
        playRadio(pos, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), category, frequency, volume, pitch);
    }

    default void playRadio(BlockPos pos, Holder<SoundEvent> sound, Tuning frequency) {
        playRadio(pos, sound, frequency, 1.0F, 1.0F);
    }

    default void playRadio(BlockPos pos, Holder<SoundEvent> sound, Tuning frequency, float volume, float pitch) {
        playRadio(pos, sound, SoundSource.RECORDS, frequency, volume, pitch);
    }

    default void playRadio(BlockPos pos, Holder<SoundEvent> sound, SoundSource category, Tuning frequency, float volume, float pitch) {
        long hertz = frequency.clamped().hertz();
        broadcastRadio(pos, sound, category, frequency, hertz, hertz, volume, pitch);
    }

    default void playRadioBetween(BlockPos pos, SoundEvent sound, Tuning band, long fromHertz, long toHertz) {
        playRadioBetween(pos, sound, band, fromHertz, toHertz, 1.0F, 1.0F);
    }

    default void playRadioBetween(BlockPos pos, SoundEvent sound, Tuning band, long fromHertz, long toHertz, float volume, float pitch) {
        playRadioBetween(pos, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.RECORDS, band, fromHertz, toHertz, volume, pitch);
    }

    default void playRadioBetween(BlockPos pos, SoundEvent sound, SoundSource category, Tuning band, long fromHertz, long toHertz, float volume, float pitch) {
        playRadioBetween(pos, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), category, band, fromHertz, toHertz, volume, pitch);
    }

    default void playRadioBetween(BlockPos pos, Holder<SoundEvent> sound, Tuning band, long fromHertz, long toHertz) {
        playRadioBetween(pos, sound, band, fromHertz, toHertz, 1.0F, 1.0F);
    }

    default void playRadioBetween(BlockPos pos, Holder<SoundEvent> sound, Tuning band, long fromHertz, long toHertz, float volume, float pitch) {
        playRadioBetween(pos, sound, SoundSource.RECORDS, band, fromHertz, toHertz, volume, pitch);
    }

    default void playRadioBetween(BlockPos pos, Holder<SoundEvent> sound, SoundSource category, Tuning band, long fromHertz, long toHertz, float volume, float pitch) {
        broadcastRadio(pos, sound, category, band, fromHertz, toHertz, volume, pitch);
    }

    default void broadcastRadio(BlockPos pos, Holder<SoundEvent> sound, SoundSource category, Tuning band, long fromHertz, long toHertz, float volume, float pitch) {
        RadioSounds.broadcast(airwave$self(), pos, sound, category, band.clamped().band(), fromHertz, toHertz, volume, pitch);
    }
}
