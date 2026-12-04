package dev.radioheads.airwaves.client.render.display;

import java.util.Arrays;
import java.util.function.Consumer;

public final class Display {
    public static final Palette GREEN = new Palette(0xFF3EF0AB, 0xFF62F7C0, 0xFF13241E, 0xFF03261B);
    public static final Palette AMBER = new Palette(0xFFE9A646, 0xFFF0AC4C, 0xFF2C2924, 0xFF3A2207);
    private static final float GHOST = 0.09F;

    public record Palette(int background, int transmit, int off, int ink) {}

    private Display() {}

    public static int background(Palette palette, boolean powered, boolean transmitting) {
        return !powered ? palette.off() : transmitting ? palette.transmit() : palette.background();
    }

    public static void paint(int[] pixels, int width, int height, Palette palette, int background, Consumer<Canvas> layout) {
        Arrays.fill(pixels, background);
        layout.accept(new Canvas(pixels, width, height, background, palette.ink(), mix(background, palette.ink(), GHOST)));
    }

    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
        int g = Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
        int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}