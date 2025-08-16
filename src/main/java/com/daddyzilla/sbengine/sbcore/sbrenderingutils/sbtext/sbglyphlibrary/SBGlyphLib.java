package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbtext.sbglyphlibrary;

public final class SBGlyphLib {
    private SBGlyphLib() {}

    public static final SBGlyphSet HUD_5x7 = new SBGlyphSet() {
        @Override public int width()  { return 5; }
        @Override public int height() { return 7; }
        
        @Override public int[] glyphRows(char ch) {
            // Handle case-sensitive matching
            switch (ch) {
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

                // Uppercase Letters A-Z
                case 'A': return new int[]{0b01110, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001};
                case 'B': return new int[]{0b11110, 0b10001, 0b10001, 0b11110, 0b10001, 0b10001, 0b11110};
                case 'C': return new int[]{0b01110, 0b10001, 0b10000, 0b10000, 0b10000, 0b10001, 0b01110};
                case 'D': return new int[]{0b11110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b11110};
                case 'E': return new int[]{0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b11111};
                case 'F': return new int[]{0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b10000};
                case 'G': return new int[]{0b01110, 0b10001, 0b10000, 0b10111, 0b10001, 0b10001, 0b01110};
                case 'H': return new int[]{0b10001, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001};
                case 'I': return new int[]{0b01110, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110};
                case 'J': return new int[]{0b00111, 0b00010, 0b00010, 0b00010, 0b00010, 0b10010, 0b01100};
                case 'K': return new int[]{0b10001, 0b10010, 0b10100, 0b11000, 0b10100, 0b10010, 0b10001};
                case 'L': return new int[]{0b10000, 0b10000, 0b10000, 0b10000, 0b10000, 0b10000, 0b11111};
                case 'M': return new int[]{0b10001, 0b11011, 0b10101, 0b10001, 0b10001, 0b10001, 0b10001};
                case 'N': return new int[]{0b10001, 0b11001, 0b10101, 0b10011, 0b10001, 0b10001, 0b10001};
                case 'O': return new int[]{0b01110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110};
                case 'P': return new int[]{0b11110, 0b10001, 0b10001, 0b11110, 0b10000, 0b10000, 0b10000};
                case 'Q': return new int[]{0b01110, 0b10001, 0b10001, 0b10001, 0b10101, 0b10010, 0b01101};
                case 'R': return new int[]{0b11110, 0b10001, 0b10001, 0b11110, 0b10100, 0b10010, 0b10001};
                case 'S': return new int[]{0b01111, 0b10000, 0b10000, 0b01110, 0b00001, 0b00001, 0b11110};
                case 'T': return new int[]{0b11111, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100};
                case 'U': return new int[]{0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110};
                case 'V': return new int[]{0b10001, 0b10001, 0b10001, 0b10001, 0b01010, 0b01010, 0b00100};
                case 'W': return new int[]{0b10001, 0b10001, 0b10001, 0b10101, 0b10101, 0b10101, 0b01010};
                case 'X': return new int[]{0b10001, 0b10001, 0b01010, 0b00100, 0b01010, 0b10001, 0b10001};
                case 'Y': return new int[]{0b10001, 0b10001, 0b01010, 0b00100, 0b00100, 0b00100, 0b00100};
                case 'Z': return new int[]{0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b10000, 0b11111};

                // Lowercase Letters a-z
                case 'a': return new int[]{0b00000, 0b00000, 0b01110, 0b00001, 0b01111, 0b10001, 0b01111};
                case 'b': return new int[]{0b10000, 0b10000, 0b10110, 0b11001, 0b10001, 0b10001, 0b11110};
                case 'c': return new int[]{0b00000, 0b00000, 0b01110, 0b10000, 0b10000, 0b10001, 0b01110};
                case 'd': return new int[]{0b00001, 0b00001, 0b01101, 0b10011, 0b10001, 0b10001, 0b01111};
                case 'e': return new int[]{0b00000, 0b00000, 0b01110, 0b10001, 0b11111, 0b10000, 0b01110};
                case 'f': return new int[]{0b00110, 0b01001, 0b01000, 0b11100, 0b01000, 0b01000, 0b01000};
                case 'g': return new int[]{0b00000, 0b01111, 0b10001, 0b10001, 0b01111, 0b00001, 0b01110};
                case 'h': return new int[]{0b10000, 0b10000, 0b10110, 0b11001, 0b10001, 0b10001, 0b10001};
                case 'i': return new int[]{0b00100, 0b00000, 0b01100, 0b00100, 0b00100, 0b00100, 0b01110};
                case 'j': return new int[]{0b00010, 0b00000, 0b00110, 0b00010, 0b00010, 0b10010, 0b01100};
                case 'k': return new int[]{0b10000, 0b10000, 0b10010, 0b10100, 0b11000, 0b10100, 0b10010};
                case 'l': return new int[]{0b01100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110};
                case 'm': return new int[]{0b00000, 0b00000, 0b11010, 0b10101, 0b10101, 0b10101, 0b10101};
                case 'n': return new int[]{0b00000, 0b00000, 0b10110, 0b11001, 0b10001, 0b10001, 0b10001};
                case 'o': return new int[]{0b00000, 0b00000, 0b01110, 0b10001, 0b10001, 0b10001, 0b01110};
                case 'p': return new int[]{0b00000, 0b00000, 0b11110, 0b10001, 0b11110, 0b10000, 0b10000};
                case 'q': return new int[]{0b00000, 0b00000, 0b01101, 0b10011, 0b01111, 0b00001, 0b00001};
                case 'r': return new int[]{0b00000, 0b00000, 0b10110, 0b11001, 0b10000, 0b10000, 0b10000};
                case 's': return new int[]{0b00000, 0b00000, 0b01111, 0b10000, 0b01110, 0b00001, 0b11110};
                case 't': return new int[]{0b01000, 0b01000, 0b11100, 0b01000, 0b01000, 0b01001, 0b00110};
                case 'u': return new int[]{0b00000, 0b00000, 0b10001, 0b10001, 0b10001, 0b10011, 0b01101};
                case 'v': return new int[]{0b00000, 0b00000, 0b10001, 0b10001, 0b10001, 0b01010, 0b00100};
                case 'w': return new int[]{0b00000, 0b00000, 0b10001, 0b10001, 0b10101, 0b10101, 0b01010};
                case 'x': return new int[]{0b00000, 0b00000, 0b10001, 0b01010, 0b00100, 0b01010, 0b10001};
                case 'y': return new int[]{0b00000, 0b00000, 0b10001, 0b10001, 0b01111, 0b00001, 0b01110};
                case 'z': return new int[]{0b00000, 0b00000, 0b11111, 0b00010, 0b00100, 0b01000, 0b11111};

                // Common Symbols
                case ' ': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000};
                case '!': return new int[]{0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00000, 0b00100};
                case '?': return new int[]{0b01110, 0b10001, 0b00010, 0b00100, 0b00100, 0b00000, 0b00100};
                case '.': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00100};
                case ',': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00100, 0b01000};
                case ':': return new int[]{0b00000, 0b00100, 0b00100, 0b00000, 0b00100, 0b00100, 0b00000};
                case ';': return new int[]{0b00000, 0b00100, 0b00100, 0b00000, 0b00100, 0b00100, 0b01000};
                case '\'': return new int[]{0b00100, 0b00100, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000};
                case '"': return new int[]{0b01010, 0b01010, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000};
                case '-': return new int[]{0b00000, 0b00000, 0b00000, 0b11111, 0b00000, 0b00000, 0b00000};
                case '_': return new int[]{0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b11111};
                case '+': return new int[]{0b00000, 0b00100, 0b00100, 0b11111, 0b00100, 0b00100, 0b00000};
                case '=': return new int[]{0b00000, 0b00000, 0b11111, 0b00000, 0b11111, 0b00000, 0b00000};
                case '/': return new int[]{0b00001, 0b00010, 0b00010, 0b00100, 0b01000, 0b01000, 0b10000};
                case '\\': return new int[]{0b10000, 0b01000, 0b01000, 0b00100, 0b00010, 0b00010, 0b00001};
                case '|': return new int[]{0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100};
                case '(': return new int[]{0b00010, 0b00100, 0b01000, 0b01000, 0b01000, 0b00100, 0b00010};
                case ')': return new int[]{0b01000, 0b00100, 0b00010, 0b00010, 0b00010, 0b00100, 0b01000};
                case '[': return new int[]{0b01110, 0b01000, 0b01000, 0b01000, 0b01000, 0b01000, 0b01110};
                case ']': return new int[]{0b01110, 0b00010, 0b00010, 0b00010, 0b00010, 0b00010, 0b01110};
                case '{': return new int[]{0b00110, 0b00100, 0b00100, 0b01000, 0b00100, 0b00100, 0b00110};
                case '}': return new int[]{0b01100, 0b00100, 0b00100, 0b00010, 0b00100, 0b00100, 0b01100};
                case '<': return new int[]{0b00010, 0b00100, 0b01000, 0b10000, 0b01000, 0b00100, 0b00010};
                case '>': return new int[]{0b01000, 0b00100, 0b00010, 0b00001, 0b00010, 0b00100, 0b01000};
                case '@': return new int[]{0b01110, 0b10001, 0b10111, 0b10101, 0b10111, 0b10000, 0b01110};
                case '#': return new int[]{0b01010, 0b01010, 0b11111, 0b01010, 0b11111, 0b01010, 0b01010};
                case '$': return new int[]{0b00100, 0b01111, 0b10100, 0b01110, 0b00101, 0b11110, 0b00100};
                case '%': return new int[]{0b11001, 0b11010, 0b00100, 0b01000, 0b01011, 0b10011, 0b00000};
                case '^': return new int[]{0b00100, 0b01010, 0b10001, 0b00000, 0b00000, 0b00000, 0b00000};
                case '&': return new int[]{0b01100, 0b10010, 0b10100, 0b01000, 0b10101, 0b10010, 0b01101};
                case '*': return new int[]{0b00000, 0b00100, 0b10101, 0b01110, 0b10101, 0b00100, 0b00000};

                // Default missing glyph (visible pattern)
                default: return new int[]{0b10101, 0b01010, 0b10101, 0b01010, 0b10101, 0b01010, 0b10101};
            }
        }
    };
}