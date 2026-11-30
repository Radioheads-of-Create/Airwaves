package dev.radioheads.airwaves.client.render.hf;

import dev.radioheads.airwaves.client.render.display.Canvas;
import dev.radioheads.airwaves.client.render.display.Display;
import dev.radioheads.airwaves.client.render.display.Display.Palette;

public final class HfTransceiverLayout {
    public static final int WIDTH = 140;
    public static final int HEIGHT = 60;

    private static final int TOP = 3, NUMBERS = 11, BAR = 18, BAR_HEIGHT = 5, BUSY = 38, BOTTOM = HEIGHT - 8;
    private static final int DIGIT_WIDTH = 9, DIGIT_HEIGHT = 22, STROKE = 3, DIGIT_TOP = 13, SEGMENTS = 15;

    public record Frame(boolean powered, boolean transmitting, boolean slotB, boolean locked, boolean fast, boolean megahertz,
                        int meter, boolean busy, long hertz, int watts, boolean wattsHidden,
                        String antenna, String loss, int volumePercent, Palette palette) {}

    private HfTransceiverLayout() {}

    public static void paint(int[] pixels, Frame frame) {
        Palette palette = frame.palette();
        int background = Display.background(palette, frame.powered(), frame.transmitting());
        Display.paint(pixels, WIDTH, HEIGHT, palette, background, canvas -> {
            if (frame.powered()) {
                draw(canvas, frame);
            }
        });
    }

    private static void draw(Canvas canvas, Frame frame) {
        canvas.text("A", 3, TOP, !frame.slotB());
        canvas.text("B", 8, TOP, frame.slotB());
        canvas.text("LOCK", 60, TOP, frame.locked());
        canvas.text("FAST", 103, TOP, frame.fast());
        canvas.text("1MHZ", 122, TOP, frame.megahertz());

        boolean antenna = drawLowerPanel(canvas, frame);
        if (frame.busy() && !frame.transmitting() && !antenna) {
            canvas.fill(3, BUSY, 19, 7, canvas.ink());
            canvas.text("BUSY", 5, BUSY + 1, canvas.background());
        }

        drawFrequency(canvas, frame);

        canvas.text("SSB", 62, BOTTOM, true);
        String watts = frame.watts() + "W";
        canvas.text(watts, WIDTH - 3 - watts.length() * 4 + 1, BOTTOM, !frame.wattsHidden());
    }

    private static void drawFrequency(Canvas canvas, Frame frame) {
        long megahertz = frame.hertz() / 1_000_000L;
        long kilohertz = frame.hertz() / 1_000L % 1_000L;
        String digits = (megahertz >= 10 ? String.valueOf(megahertz / 10) : " ") + (megahertz % 10) + "." + String.format("%03d", kilohertz);

        int dot = STROKE + 2, step = DIGIT_WIDTH + 2;
        int width = 0;
        for (char c : digits.toCharArray()) {
            width += c == '.' ? dot : step;
        }
        int x = WIDTH - 3 - width + 2;
        for (char c : digits.toCharArray()) {
            if (c == '.') {
                canvas.fill(x, DIGIT_TOP + DIGIT_HEIGHT - STROKE, STROKE, STROKE, canvas.ink());
                x += dot;
            } else {
                canvas.sevenSegment(c, x, DIGIT_TOP, DIGIT_WIDTH, DIGIT_HEIGHT, STROKE);
                x += step;
            }
        }
    }

    private static boolean drawLowerPanel(Canvas canvas, Frame frame) {
        boolean antenna = frame.antenna() != null;
        boolean volume = !antenna && !frame.transmitting() && frame.volumePercent() >= 0;
        if (antenna) {
            canvas.text(frame.antenna(), 3, NUMBERS, true);
            canvas.text(frame.loss() == null ? "" : frame.loss(), 3, BAR, true);
            return true;
        }

        int level = frame.transmitting() ? Math.min(SEGMENTS, Math.round(frame.watts() / 100.0F * SEGMENTS))
                : volume ? Math.round(frame.volumePercent() / 100.0F * SEGMENTS) : frame.meter();
        for (int i = 0; i < SEGMENTS; i++) {
            int height = volume || frame.transmitting() || i >= 9 ? BAR_HEIGHT : BAR_HEIGHT - 1;
            canvas.rect(3 + i * 3, BAR + BAR_HEIGHT - height, 2, height, i < level);
        }

        if (frame.transmitting()) {
            canvas.text("PO", 3, NUMBERS, true);
        } else if (volume) {
            canvas.text("AF " + String.format("%3d", frame.volumePercent()), 3, NUMBERS, true);
        } else {
            String[] labels = {"1", "3", "5", "7", "9", "20", "60"};
            int[] at = {0, 2, 4, 6, 8, 10, 14};
            for (int i = 0; i < labels.length; i++) {
                canvas.text(labels[i], 3 + at[i] * 3, NUMBERS, true);
            }
        }
        return false;
    }
}