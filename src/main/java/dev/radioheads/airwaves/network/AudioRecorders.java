package dev.radioheads.airwaves.network;

import dev.radioheads.airwaves.Airwaves;
import dev.radioheads.airwaves.api.annotations.NothingNullByDefault;
import dev.radioheads.airwaves.api.audio.AudioRecorder;
import dev.radioheads.airwaves.api.util.AirwaveUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;
import java.util.function.Function;

@EventBusSubscriber(modid = Airwaves.MOD_ID)
@NothingNullByDefault
public final class AudioRecorders {
    public static final double RANGE = 2.0;

    private static final Map<ResourceKey<Level>, Set<AudioRecorder>> LOADED = new HashMap<>();

    private AudioRecorders() {}

    public static void add(Level level, AudioRecorder recorder) {
        add(level.dimension(), recorder);
    }

    public static void add(ResourceKey<Level> level, AudioRecorder recorder) {
        LOADED.computeIfAbsent(level, key -> new LinkedHashSet<>()).add(recorder);
    }

    public static void remove(Level level, AudioRecorder recorder) {
        Set<AudioRecorder> recorders = LOADED.get(level.dimension());
        AirwaveUtil.callNonNull(recorder, recorders::remove);
    }

    public static @UnmodifiableView Set<AudioRecorder> in(Level level) {
        return in(level.dimension());
    }

    public static @UnmodifiableView Set<AudioRecorder> in(ResourceKey<Level> level) {
        return Collections.unmodifiableSet(LOADED.getOrDefault(level, Set.of()));
    }

    // Switched on, cabled recorders that hear a sound nearest first
    public static List<AudioRecorder> hearing(Level level, Vec3 sound, BlockPos source) {
        List<AudioRecorder> hearing = new ArrayList<>();
        for (AudioRecorder recorder : in(level)) {
            if (recorder.active() && hears(shapes(level), recorder.capsule(), recorder.getBlockPos(), sound, source)) {
                hearing.add(recorder);
            }
        }
        hearing.sort(Comparator.comparingDouble(recorder -> recorder.capsule().distanceToSqr(sound)));
        return hearing;
    }

    public static Function<BlockPos, VoxelShape> shapes(BlockGetter level) {
        return pos -> level.getBlockState(pos).getCollisionShape(level, pos);
    }

    // Range and line of sight past the source and microphone blocks
    public static boolean hears(Function<BlockPos, VoxelShape> shapes, Vec3 capsule, BlockPos microphone, Vec3 sound, BlockPos source) {
        return sound.closerThan(capsule, RANGE) && clear(shapes, sound, capsule, List.of(microphone, source));
    }

    // Line of sight through collision shapes
    public static boolean clear(Function<BlockPos, VoxelShape> shapes, Vec3 from, Vec3 to, Collection<BlockPos> ignored) {
        return BlockGetter.traverseBlocks(from, to, shapes, (blocks, pos) -> {
            if (ignored.contains(pos)) {
                return null;
            }
            return blocks.apply(pos).clip(from, to, pos) != null ? Boolean.FALSE : null;
        }, blocks -> Boolean.TRUE);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LOADED.clear();
    }
}
