package dev.radioheads.airwaves.client.render.display;

import java.util.Map;

public record Canvas(int[] pixels, int width, int height, int background, int ink, int ghost) {
    private static final int GLYPH_COLUMNS = 3, GLYPH_ROWS = 5, GLYPH_ADVANCE = 4;

    private static final Map<Character, String> SEVEN = Map.ofEntries(
            Map.entry('0', "abcdef"), Map.entry('1', "bc"), Map.entry('2', "abged"), Map.entry('3', "abgcd"), Map.entry('4', "fgbc"),
            Map.entry('5', "afgcd"), Map.entry('6', "afgedc"), Map.entry('7', "abc"), Map.entry('8', "abcdefg"), Map.entry('9', "abcdfg"), Map.entry(' ', ""));

    private static final Map<Character, String> FONT = Map.ofEntries(
            Map.entry('A', "010101111101101"), Map.entry('B', "110101110101110"), Map.entry('C', "011100100100011"), Map.entry('D', "110101101101110"),
            Map.entry('E', "111100110100111"), Map.entry('F', "111100110100100"), Map.entry('G', "011100101101011"), Map.entry('H', "101101111101101"),
            Map.entry('I', "111010010010111"), Map.entry('K', "101101110101101"), Map.entry('L', "100100100100111"), Map.entry('M', "101111111101101"),
            Map.entry('N', "110101101101101"), Map.entry('O', "010101101101010"), Map.entry('P', "110101110100100"), Map.entry('R', "110101110101101"),
            Map.entry('S', "011100010001110"), Map.entry('T', "111010010010010"), Map.entry('U', "101101101101111"), Map.entry('V', "101101101101010"),
            Map.entry('W', "101101111111101"), Map.entry('X', "101101010101101"), Map.entry('Y', "101101010010010"), Map.entry('Z', "111001010100111"),
            Map.entry('0', "111101101101111"), Map.entry('1', "010110010010111"), Map.entry('2', "110001010100111"), Map.entry('3', "110001010001110"),
            Map.entry('4', "101101111001001"), Map.entry('5', "111100110001110"), Map.entry('6', "011100111101111"), Map.entry('7', "111001010010010"),
            Map.entry('8', "111101111101111"), Map.entry('9', "111101111001110"), Map.entry('.', "000000000000010"), Map.entry('-', "000000111000000"),
            Map.entry(' ', "000000000000000"));

    public void fill(int x, int y, int w, int h, int color) {
        for (int j = Math.max(0, y); j < Math.min(height, y + h); j++) {
            for (int i = Math.max(0, x); i < Math.min(width, x + w); i++) {
                pixels[j * width + i] = color;
            }
        }
    }

    public void rect(int x, int y, int w, int h, boolean on) {
        fill(x, y, w, h, on ? ink : ghost);
    }

    public void text(String text, int x, int y, boolean on) {
        text(text, x, y, on ? ink : ghost);
    }

    public void text(String text, int x, int y, int color) {
        for (char c : text.toCharArray()) {
            String glyph = FONT.getOrDefault(c, FONT.get(' '));
            for (int i = 0; i < GLYPH_COLUMNS * GLYPH_ROWS; i++) {
                if (glyph.charAt(i) == '1') {
                    fill(x + i % GLYPH_COLUMNS, y + i / GLYPH_COLUMNS, 1, 1, color);
                }
            }
            x += GLYPH_ADVANCE;
        }
    }

    public void sevenSegment(char c, int x, int y, int w, int h, int stroke) {
        int half = h / 2;
        int lower = y + half + (stroke + 1) / 2;
        int lowerHeight = h - half - (stroke + 1) / 2 - stroke;
        int[][] segments = {
                {x + stroke, y, w - 2 * stroke, stroke},
                {x + w - stroke, y + stroke, stroke, half - stroke},
                {x + w - stroke, lower, stroke, lowerHeight},
                {x + stroke, y + h - stroke, w - 2 * stroke, stroke},
                {x, lower, stroke, lowerHeight},
                {x, y + stroke, stroke, half - stroke},
                {x + stroke, y + half - stroke / 2, w - 2 * stroke, stroke}
        };
        String on = SEVEN.getOrDefault(c, "");
        for (int i = 0; i < segments.length; i++) {
            int[] s = segments[i];
            rect(s[0], s[1], s[2], s[3], on.indexOf((char) ('a' + i)) >= 0);
        }
    }
}