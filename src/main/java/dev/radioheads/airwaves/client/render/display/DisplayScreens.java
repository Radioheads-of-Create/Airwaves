package dev.radioheads.airwaves.client.render.display;

import com.mojang.blaze3d.platform.NativeImage;
import dev.radioheads.airwaves.Airwaves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

@EventBusSubscriber(modid = Airwaves.MOD_ID, value = Dist.CLIENT)
public final class DisplayScreens {
    private static final long IDLE_TICKS = 100L;
    private static final Map<Key, Screen> SCREENS = new HashMap<>();
    private static long clock;

    private record Key(String kind, long pos) {}

    private static final class Screen {
        final DynamicTexture texture;
        final ResourceLocation location;
        final int width;
        final int height;
        final int[] pixels;
        Object state;
        long usedAt;

        Screen(Key key, int width, int height) {
            this.width = width;
            this.height = height;
            this.pixels = new int[width * height];
            this.texture = new DynamicTexture(width, height, false);
            this.location = Airwaves.asResource(key.kind() + "_screen/" + Long.toHexString(key.pos()));
            Minecraft.getInstance().getTextureManager().register(this.location, this.texture);
        }

        void update(Object newState, Consumer<int[]> painter) {
            if (Objects.equals(newState, this.state)) {
                return;
            }
            painter.accept(this.pixels);
            NativeImage image = this.texture.getPixels();
            if (image == null) {
                return;
            }
            for (int y = 0; y < this.height; y++) {
                for (int x = 0; x < this.width; x++) {
                    int argb = this.pixels[y * this.width + x];
                    int abgr = (argb & 0xFF00FF00) | (argb & 0xFF) << 16 | (argb >> 16) & 0xFF;
                    image.setPixelRGBA(x, y, abgr);
                }
            }
            this.texture.upload();
            this.state = newState;
        }
    }

    private DisplayScreens() {}

    public static ResourceLocation show(String kind, BlockPos pos, int width, int height, Object state, Consumer<int[]> painter) {
        Screen screen = SCREENS.computeIfAbsent(new Key(kind, pos.asLong()), key -> new Screen(key, width, height));
        screen.usedAt = clock;
        screen.update(state, painter);
        return screen.location;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        clock++;
        if (clock % 20 != 0) {
            return;
        }
        Iterator<Screen> screens = SCREENS.values().iterator();
        while (screens.hasNext()) {
            Screen screen = screens.next();
            if (clock - screen.usedAt > IDLE_TICKS) {
                Minecraft.getInstance().getTextureManager().release(screen.location);
                screens.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            SCREENS.values().forEach(screen -> Minecraft.getInstance().getTextureManager().release(screen.location));
            SCREENS.clear();
        }
    }
}