package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfonts;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBBitmapSet;


/* * =============================================================
 *              This is the default engine font.
 *      Will fall back to this font if sbvector fails.
 * 
 *    Best used for debug and 2d pixel styled text for games. 
 *  
 *          Consolidated bitmap fonts for SBEngine.
 *================================================================
 *                       HUD_5x7:
 *  SBBitmapSet.width()/height() report the bitmap size only (5x7).
 *                      
 *                      DEBUG_6x8:
 *  Bit packing: MSB = leftmost pixel (bit 4 for a 5-bit row).
 *        Cell (6x8) implies spacing handled by caller.
 * 
 *                     Missing Bitmap:
 *          visible checkerboard pattern for debugging.
 * --------------------------------------------------------------*/
public final class SBBitmapFont {
    private SBBitmapFont() {}

    /*---------------------------------------------------------------
     * 0) Missing Bitmap - replaces any called non-existing Bitmap 
     -------------------------------------------------------------- */
    
     private static final int[] MISSING_5X7 = new int[]{
        0b10101, 0b01010, 0b10101, 0b01010, 0b10101, 0b01010, 0b10101
    };


    /* -------------------------------------------------------------
     * 1) Original HUD_5x7 font (from your SBBitmapLib)
     * ------------------------------------------------------------- */
    public static final SBBitmapSet HUD_5x7 = new SBBitmapSet() {
        @Override public int width()  { return 5; }
        @Override public int height() { return 7; }

        @Override public int[] BitmapRows(char ch) {
            // Handle case-sensitive matching exactly as provided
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

                // Default missing Bitmap (visible pattern)
                default: return MISSING_5X7.clone();
            }
        }
    };

    /* -------------------------------------------------------------
     * 2) DEBUG_6x8: merged from SBMiniFont6x8, but expressed as SBBitmapSet
     *    Bitmap size = 5x7; intended cell = 6x8 (use spacing=1 externally)
     * ------------------------------------------------------------- */
    public static final SBBitmapSet DEBUG_6x8 = new SBBitmapSet() {
        private final int W = 5, H = 7;
        private final Map<Character, int[]> map = build();

        @Override public int width()  { return W; }
        @Override public int height() { return H; }

        @Override
        public int[] BitmapRows(char ch) {
            int[] rows = map.get(Character.valueOf(ch));
            if (rows == null) {
                // try simple case fallback (A<->a)
                char alt = Character.isLowerCase(ch) ? Character.toUpperCase(ch) : Character.toLowerCase(ch);
                rows = map.get(Character.valueOf(alt));
            }
            if (rows == null) return MISSING_5X7.clone();
            return rows;
        }

        private Map<Character, int[]> build() {
            Map<Character, int[]> m = new HashMap<Character, int[]>(200);

            // helper to pack a 5-char "01" string into bits (MSB leftmost)
            java.util.function.Function<String,Integer> packRow = (row) -> {
                int bits = 0;
                for (int x = 0; x < W; x++) {
                    if (row.charAt(x) == '1') bits |= (1 << (W - 1 - x));
                }
                return Integer.valueOf(bits);
            };

            java.util.function.BiConsumer<Character, String[]> add = (c, rows) -> {
                int[] out = new int[H];
                for (int y = 0; y < H; y++) out[y] = packRow.apply(rows[y]).intValue();
                m.put(Character.valueOf(c), out);
            };

            // Space
            add.accept(' ', new String[]{"00000","00000","00000","00000","00000","00000","00000"});

            // Numbers 0-9
            add.accept('0', new String[]{"01110","10001","10001","10001","10001","10001","01110"});
            add.accept('1', new String[]{"00100","01100","00100","00100","00100","00100","01110"});
            add.accept('2', new String[]{"01110","10001","00001","00010","00100","01000","11111"});
            add.accept('3', new String[]{"01110","10001","00001","00110","00001","10001","01110"});
            add.accept('4', new String[]{"00010","00110","01010","10010","11111","00010","00010"});
            add.accept('5', new String[]{"11111","10000","11110","00001","00001","10001","01110"});
            add.accept('6', new String[]{"01110","10000","11110","10001","10001","10001","01110"});
            add.accept('7', new String[]{"11111","00001","00010","00100","01000","10000","10000"});
            add.accept('8', new String[]{"01110","10001","10001","01110","10001","10001","01110"});
            add.accept('9', new String[]{"01110","10001","10001","01111","00001","00001","01110"});

            // Uppercase A-Z
            add.accept('A', new String[]{"01110","10001","10001","11111","10001","10001","10001"});
            add.accept('B', new String[]{"11110","10001","11110","10001","10001","10001","11110"});
            add.accept('C', new String[]{"01110","10001","10000","10000","10000","10001","01110"});
            add.accept('D', new String[]{"11110","10001","10001","10001","10001","10001","11110"});
            add.accept('E', new String[]{"11111","10000","11110","10000","10000","10000","11111"});
            add.accept('F', new String[]{"11111","10000","11110","10000","10000","10000","10000"});
            add.accept('G', new String[]{"01110","10001","10000","10111","10001","10001","01110"});
            add.accept('H', new String[]{"10001","10001","11111","10001","10001","10001","10001"});
            add.accept('I', new String[]{"01110","00100","00100","00100","00100","00100","01110"});
            add.accept('J', new String[]{"00111","00010","00010","00010","10010","10010","01100"});
            add.accept('K', new String[]{"10001","10010","11100","10010","10001","10001","10001"});
            add.accept('L', new String[]{"10000","10000","10000","10000","10000","10000","11111"});
            add.accept('M', new String[]{"10001","11011","10101","10001","10001","10001","10001"});
            add.accept('N', new String[]{"10001","11001","10101","10011","10001","10001","10001"});
            add.accept('O', new String[]{"01110","10001","10001","10001","10001","10001","01110"});
            add.accept('P', new String[]{"11110","10001","11110","10000","10000","10000","10000"});
            add.accept('Q', new String[]{"01110","10001","10001","10001","10101","10010","01101"});
            add.accept('R', new String[]{"11110","10001","11110","10100","10010","10001","10001"});
            add.accept('S', new String[]{"01111","10000","01110","00001","00001","10001","01110"});
            add.accept('T', new String[]{"11111","00100","00100","00100","00100","00100","00100"});
            add.accept('U', new String[]{"10001","10001","10001","10001","10001","10001","01110"});
            add.accept('V', new String[]{"10001","10001","10001","10001","01010","01010","00100"});
            add.accept('W', new String[]{"10001","10001","10001","10101","10101","11011","10001"});
            add.accept('X', new String[]{"10001","01010","00100","00100","00100","01010","10001"});
            add.accept('Y', new String[]{"10001","01010","00100","00100","00100","00100","00100"});
            add.accept('Z', new String[]{"11111","00001","00010","00100","01000","10000","11111"});

            // Lowercase a-z
            add.accept('a', new String[]{"00000","00000","01110","00001","01111","10001","01111"});
            add.accept('b', new String[]{"10000","10000","10110","11001","10001","10001","11110"});
            add.accept('c', new String[]{"00000","00000","01110","10000","10000","10001","01110"});
            add.accept('d', new String[]{"00001","00001","01101","10011","10001","10001","01111"});
            add.accept('e', new String[]{"00000","00000","01110","10001","11111","10000","01110"});
            add.accept('f', new String[]{"00110","01001","01000","11100","01000","01000","01000"});
            add.accept('g', new String[]{"00000","01111","10001","01110","00001","10001","01110"});
            add.accept('h', new String[]{"10000","10000","10110","11001","10001","10001","10001"});
            add.accept('i', new String[]{"00100","00000","01100","00100","00100","00100","01110"});
            add.accept('j', new String[]{"00010","00000","00110","00010","00010","10010","01100"});
            add.accept('k', new String[]{"10000","10000","10010","10100","11000","10100","10010"});
            add.accept('l', new String[]{"01100","00100","00100","00100","00100","00100","01110"});
            add.accept('m', new String[]{"00000","00000","11010","10101","10101","10001","10001"});
            add.accept('n', new String[]{"00000","00000","10110","11001","10001","10001","10001"});
            add.accept('o', new String[]{"00000","00000","01110","10001","10001","10001","01110"});
            add.accept('p', new String[]{"00000","00000","11110","10001","11110","10000","10000"});
            add.accept('q', new String[]{"00000","00000","01101","10011","01111","00001","00001"});
            add.accept('r', new String[]{"00000","00000","10110","11001","10000","10000","10000"});
            add.accept('s', new String[]{"00000","00000","01110","10000","01110","00001","11110"});
            add.accept('t', new String[]{"01000","01000","11100","01000","01000","01001","00110"});
            add.accept('u', new String[]{"00000","00000","10001","10001","10001","10011","01101"});
            add.accept('v', new String[]{"00000","00000","10001","10001","10001","01010","00100"});
            add.accept('w', new String[]{"00000","00000","10001","10101","10101","01010","01010"});
            add.accept('x', new String[]{"00000","00000","10001","01010","00100","01010","10001"});
            add.accept('y', new String[]{"00000","00000","10001","10001","01111","00001","01110"});
            add.accept('z', new String[]{"00000","00000","11111","00010","00100","01000","11111"});

            // Punctuation & symbols
            add.accept('!', new String[]{"00100","00100","00100","00100","00100","00000","00100"});
            add.accept('"', new String[]{"01010","01010","01010","00000","00000","00000","00000"});
            add.accept('#', new String[]{"01010","01010","11111","01010","11111","01010","01010"});
            add.accept('$', new String[]{"00100","01111","10100","01110","00101","11110","00100"});
            add.accept('%', new String[]{"11000","11001","00010","00100","01000","10011","00011"});
            add.accept('&', new String[]{"01100","10010","01100","10101","10010","10010","01101"});
            add.accept('\'', new String[]{"00100","00100","00100","00000","00000","00000","00000"});
            add.accept('(', new String[]{"00010","00100","01000","01000","01000","00100","00010"});
            add.accept(')', new String[]{"01000","00100","00010","00010","00010","00100","01000"});
            add.accept('*', new String[]{"00000","00100","10101","01110","10101","00100","00000"});
            add.accept('+', new String[]{"00000","00100","00100","11111","00100","00100","00000"});
            add.accept(',', new String[]{"00000","00000","00000","00000","00100","00100","01000"});
            add.accept('-', new String[]{"00000","00000","00000","11111","00000","00000","00000"});
            add.accept('.', new String[]{"00000","00000","00000","00000","00000","00100","00100"});
            add.accept('/', new String[]{"00000","00001","00010","00100","01000","10000","00000"});
            add.accept(':', new String[]{"00000","00100","00100","00000","00100","00100","00000"});
            add.accept(';', new String[]{"00000","00100","00100","00000","00100","00100","01000"});
            add.accept('<', new String[]{"00000","00010","00100","01000","00100","00010","00000"});
            add.accept('=', new String[]{"00000","00000","11111","00000","11111","00000","00000"});
            add.accept('>', new String[]{"00000","01000","00100","00010","00100","01000","00000"});
            add.accept('?', new String[]{"01110","10001","00010","00100","00100","00000","00100"});
            add.accept('@', new String[]{"01110","10001","10101","10111","10110","10000","01110"});
            add.accept('[', new String[]{"01110","01000","01000","01000","01000","01000","01110"});
            add.accept('\\', new String[]{"00000","10000","01000","00100","00010","00001","00000"});
            add.accept(']', new String[]{"01110","00010","00010","00010","00010","00010","01110"});
            add.accept('^', new String[]{"00100","01010","10001","00000","00000","00000","00000"});
            add.accept('_', new String[]{"00000","00000","00000","00000","00000","00000","11111"});
            add.accept('`', new String[]{"00100","00010","00000","00000","00000","00000","00000"});
            add.accept('{', new String[]{"00010","00100","00100","01000","00100","00100","00010"});
            add.accept('|', new String[]{"00100","00100","00100","00100","00100","00100","00100"});
            add.accept('}', new String[]{"01000","00100","00100","00010","00100","00100","01000"});
            add.accept('~', new String[]{"00000","00000","01101","10010","00000","00000","00000"});

            return Collections.unmodifiableMap(m);
        }
    };
}
