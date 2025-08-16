package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbfonts;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;
import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbglyphlibrary.SBGlyphSet;

/**
 * Complete 5×7 pixel font renderer with:
 * - Full alphanumeric character set
 * - Common symbols and punctuation
 * - Configurable size, spacing and color
 */
public final class SBHudFont5x7 {
    private final int pixelSize;        // Pixel scale multiplier
    private final int spacing;         // Horizontal spacing between glyphs
    private int fontColor = 0xFFFFFFFF; // Default color (white)

    // Complete 5×7 glyph set
    public static final SBGlyphSet HUD_5x7 = new SBGlyphSet() {
        @Override public int width() { return 5; }
        @Override public int height() { return 7; }
        
        @Override public int[] glyphRows(char ch) {
            // Convert to lowercase for case-insensitive matching
            char lowerCh = Character.toLowerCase(ch);
            
            switch (lowerCh) {
                // Numbers 0-9
                case '0': return new int[]{0b01110, 0b10001, 0b10011, 0b10101, 0b11001, 0b10001, 0b01110};
                case '1': return new int[]{0b00100, 0b01100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110};
                case '2': return new int[]{0b01110, 0b10001, 0b00001, 0b00010, 0b00100, 0b01000, 0b11111};
                case '3': return new int[]{0b11110, 0b00001, 0b00001, 0b01110, 0b00001, 0b00001, 0b11110};
                case '4': return new int[]{0b00010, 0b00110, 0b01010, 0b10010, 0b11111, 0b00010, 0b00010};
                case '5': return new int[]{0b11111, 0b10000, 0b11110, 0b00001, 0b00001, 0b10001, 0b01110};
                case '6': return new int[]{0b00110, 0b01000, 0b10000, 0b11110, 0b10001, 0b10001, 0b01110};
                case '7': return new int[]{0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b01000, 0b01000};
                case '8': return new int[]{0b01110, 0b10001, 0b10001, 0b01110, 0b10001, 0b10001, 0b01110};
                case '9': return new int[]{0b01110, 0b10001, 0b10001, 0b01111, 0b00001, 0b00010, 0b01100};

                // Uppercase letters A-Z
                case 'a': return new int[]{0b01110, 0b00001, 0b01111, 0b10001, 0b01111};
                case 'b': return new int[]{0b10000, 0b10000, 0b11110, 0b10001, 0b11110};
                case 'c': return new int[]{0b01110, 0b10000, 0b10000, 0b10001, 0b01110};
                case 'd': return new int[]{0b00001, 0b00001, 0b01111, 0b10001, 0b01111};
                case 'e': return new int[]{0b01110, 0b10001, 0b11111, 0b10000, 0b01110};
                case 'f': return new int[]{0b00110, 0b01000, 0b11100, 0b01000, 0b01000};
                case 'g': return new int[]{0b01111, 0b10001, 0b01111, 0b00001, 0b01110};
                case 'h': return new int[]{0b10000, 0b10000, 0b11110, 0b10001, 0b10001};
                case 'i': return new int[]{0b00100, 0b00000, 0b00100, 0b00100, 0b00100};
                case 'j': return new int[]{0b00010, 0b00000, 0b00010, 0b10010, 0b01100};
                case 'k': return new int[]{0b10000, 0b10010, 0b11100, 0b10010, 0b10001};
                case 'l': return new int[]{0b01100, 0b00100, 0b00100, 0b00100, 0b01110};
                case 'm': return new int[]{0b10101, 0b10101, 0b10101, 0b10001, 0b10001};
                case 'n': return new int[]{0b10110, 0b11001, 0b10001, 0b10001, 0b10001};
                case 'o': return new int[]{0b01110, 0b10001, 0b10001, 0b10001, 0b01110};
                case 'p': return new int[]{0b11110, 0b10001, 0b11110, 0b10000, 0b10000};
                case 'q': return new int[]{0b01110, 0b10001, 0b10001, 0b01111, 0b00001};
                case 'r': return new int[]{0b10110, 0b11001, 0b10000, 0b10000, 0b10000};
                case 's': return new int[]{0b01110, 0b10000, 0b01110, 0b00001, 0b11110};
                case 't': return new int[]{0b01000, 0b11100, 0b01000, 0b01001, 0b00110};
                case 'u': return new int[]{0b10001, 0b10001, 0b10001, 0b10011, 0b01101};
                case 'v': return new int[]{0b10001, 0b10001, 0b10001, 0b01010, 0b00100};
                case 'w': return new int[]{0b10001, 0b10101, 0b10101, 0b10101, 0b01010};
                case 'x': return new int[]{0b10001, 0b01010, 0b00100, 0b01010, 0b10001};
                case 'y': return new int[]{0b10001, 0b10001, 0b01111, 0b00001, 0b01110};
                case 'z': return new int[]{0b11111, 0b00010, 0b00100, 0b01000, 0b11111};

                // Lowercase letters (simplified)
                // ... [include if you need case sensitivity] ...

                // Common symbols
                case ' ': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b00000};
                case '!': return new int[]{0b00100, 0b00100, 0b00100, 0b00000, 0b00100};
                case '?': return new int[]{0b01110, 0b10001, 0b00010, 0b00100, 0b00000};
                case '.': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b00100};
                case ',': return new int[]{0b00000, 0b00000, 0b00000, 0b00100, 0b01000};
                case ':': return new int[]{0b00000, 0b00100, 0b00000, 0b00100, 0b00000};
                case ';': return new int[]{0b00000, 0b00100, 0b00000, 0b00100, 0b01000};
                case '\'': return new int[]{0b00100, 0b00100, 0b00000, 0b00000, 0b00000};
                case '"': return new int[]{0b01010, 0b01010, 0b00000, 0b00000, 0b00000};
                case '-': return new int[]{0b00000, 0b00000, 0b11111, 0b00000, 0b00000};
                case '_': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b11111};
                case '+': return new int[]{0b00000, 0b00100, 0b11111, 0b00100, 0b00000};
                case '=': return new int[]{0b00000, 0b11111, 0b00000, 0b11111, 0b00000};
                case '/': return new int[]{0b00001, 0b00010, 0b00100, 0b01000, 0b10000};
                case '\\': return new int[]{0b10000, 0b01000, 0b00100, 0b00010, 0b00001};
                case '|': return new int[]{0b00100, 0b00100, 0b00100, 0b00100, 0b00100};
                case '(': return new int[]{0b00010, 0b00100, 0b01000, 0b00100, 0b00010};
                case ')': return new int[]{0b01000, 0b00100, 0b00010, 0b00100, 0b01000};
                case '[': return new int[]{0b01110, 0b01000, 0b01000, 0b01000, 0b01110};
                case ']': return new int[]{0b01110, 0b00010, 0b00010, 0b00010, 0b01110};
                case '{': return new int[]{0b00110, 0b00100, 0b01000, 0b00100, 0b00110};
                case '}': return new int[]{0b01100, 0b00100, 0b00010, 0b00100, 0b01100};
                case '<': return new int[]{0b00010, 0b00100, 0b01000, 0b00100, 0b00010};
                case '>': return new int[]{0b01000, 0b00100, 0b00010, 0b00100, 0b01000};
                case '@': return new int[]{0b01110, 0b10001, 0b10111, 0b10110, 0b01100};
                case '#': return new int[]{0b01010, 0b11111, 0b01010, 0b11111, 0b01010};
                case '$': return new int[]{0b00100, 0b01111, 0b10100, 0b01110, 0b00100};
                case '%': return new int[]{0b11000, 0b11010, 0b00100, 0b01011, 0b00011};
                case '^': return new int[]{0b00100, 0b01010, 0b10001, 0b00000, 0b00000};
                case '&': return new int[]{0b01100, 0b10010, 0b01101, 0b10010, 0b01101};
                case '*': return new int[]{0b00000, 0b00100, 0b10101, 0b01110, 0b10101};

                // Default missing glyph (visible as checkerboard pattern)
                default: return new int[]{0b10101, 0b01010, 0b10101, 0b01010, 0b10101};
            }
        }
    };

    public SBHudFont5x7(int pixelSize, int spacing) {
        this.pixelSize = Math.max(1, pixelSize);
        this.spacing = Math.max(0, spacing);
    }

    public SBHudFont5x7 setColor(int argb) {
        this.fontColor = argb;
        return this;
    }

    public int getColor() {
        return fontColor;
    }

    public void drawText(SBGraphics2D g, String text, int x, int y) {
        drawText(g, text, x, y, fontColor);
    }

    public void drawText(SBGraphics2D g, String text, int x, int y, int argbColor) {
        if (text == null || text.isEmpty()) return;
        g.setColor(argbColor);

        final int w = HUD_5x7.width();
        final int h = HUD_5x7.height();
        final int advance = (w + spacing) * pixelSize;

        int cursorX = x;
        for (int i = 0; i < text.length(); i++) {
            int[] rows = HUD_5x7.glyphRows(text.charAt(i));
            if (rows == null) continue;

            for (int row = 0; row < h; row++) {
                int bits = rows[row];
                for (int col = 0; col < w; col++) {
                    if (((bits >> (w - 1 - col)) & 1) != 0) {
                        g.fillRect(
                            cursorX + col * pixelSize,
                            y + row * pixelSize,
                            pixelSize, pixelSize
                        );
                    }
                }
            }
            cursorX += advance;
        }
    }

    public int[] measure(String text) {
        if (text == null) return new int[]{0, 0};
        int w = text.length() * (HUD_5x7.width() + spacing) * pixelSize;
        int h = HUD_5x7.height() * pixelSize;
        return new int[]{w, h};
    }
}