package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbfonts.sbglyphlibrary;

public final class SBGlyphLib {
    private SBGlyphLib() {}

    public static final SBGlyphSet HUD_5x7 = new SBGlyphSet() {
        @Override public int width()  { return 5; }
        @Override public int height() { return 7; }
        @Override public int[] glyphRows(char ch) {
            switch (Character.toLowerCase(ch)) {
                case '0': return new int[]{0b01110,0b10001,0b10011,0b10101,0b11001,0b10001,0b01110};
                case '1': return new int[]{0b00100,0b01100,0b00100,0b00100,0b00100,0b00100,0b01110};
                case '2': return new int[]{0b01110,0b10001,0b00001,0b00010,0b00100,0b01000,0b11111};
                case '3': return new int[]{0b11110,0b00001,0b00001,0b01110,0b00001,0b00001,0b11110};
                case '4': return new int[]{0b00010,0b00110,0b01010,0b10010,0b11111,0b00010,0b00010};
                case '5': return new int[]{0b11111,0b10000,0b11110,0b00001,0b00001,0b10001,0b01110};
                case '6': return new int[]{0b00110,0b01000,0b10000,0b11110,0b10001,0b10001,0b01110};
                case '7': return new int[]{0b11111,0b00001,0b00010,0b00100,0b01000,0b01000,0b01000};
                case '8': return new int[]{0b01110,0b10001,0b10001,0b01110,0b10001,0b10001,0b01110};
                case '9': return new int[]{0b01110,0b10001,0b10001,0b01111,0b00001,0b00010,0b01100};
                case '.': return new int[]{0b00000,0b00000,0b00000,0b00000,0b00000,0b00110,0b00110};
                case '-': return new int[]{0b00000,0b00000,0b00000,0b01110,0b00000,0b00000,0b00000};
                case ',': return new int[]{0b00000,0b00000,0b00000,0b00000,0b00110,0b00100,0b01000};
                case ' ': return new int[]{0b00000,0b00000,0b00000,0b00000,0b00000,0b00000,0b00000};
                case ':': return new int[]{0b00000,0b00110,0b00110,0b00000,0b00110,0b00110,0b00000};
                case '(' : return new int[]{0b00010,0b00100,0b01000,0b01000,0b01000,0b00100,0b00010};
                case ')' : return new int[]{0b01000,0b00100,0b00010,0b00010,0b00010,0b00100,0b01000};
                case '/':  return new int[]{0b00001,0b00010,0b00100,0b01000,0b10000,0b00000,0b00000};
                case 'z': return new int[]{0b11111,0b00010,0b00100,0b01000,0b10000,0b10000,0b11111};
                case 'o': return new int[]{0b00000,0b00000,0b01110,0b10001,0b10001,0b10001,0b01110};
                case 'm': return new int[]{0b00000,0b00000,0b11010,0b10101,0b10101,0b10101,0b10101};
                case 'p': return new int[]{0b00000,0b11110,0b10001,0b11110,0b10000,0b10000,0b10000};
                case 's': return new int[]{0b00000,0b01111,0b10000,0b01110,0b00001,0b00001,0b11110};
                default:  return new int[]{0b11111,0b10001,0b10101,0b10001,0b10101,0b10001,0b11111};
            }
        }
    };
}
