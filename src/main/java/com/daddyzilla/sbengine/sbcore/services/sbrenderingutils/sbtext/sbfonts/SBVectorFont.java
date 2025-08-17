package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfonts;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontsetlist.SBVectorSet;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.sbfontutils.SBFontPath;

/**
 * Reference vector font implementation for SBEngine.
 * - Units are FONT UNITS (not pixels). Typical unitsPerEm = 1000.
 * - Renderer scales paths by (pxSize / unitsPerEm()) and fills/strokes.
 * - Kerning map is optional (default empty).
 *
 * NOTE: This ships a few demo glyphs so you can test plumbing.
 * Extend via the Builder to add your full set.
 */
public final class SBVectorFont implements SBVectorSet {

    // ---- Immutable state ----
    private final int unitsPerEm;
    private final int ascent;
    private final int descent;
    private final int lineGap;
    private final boolean monospaced;
    private final int defaultAdvance;
    private final char missingGlyph;

    private final Map<Character, Glyph> glyphs; // immutable
    private final Map<Integer, Integer> kern;   // immutable, key = (l<<16)|r

    // Simple glyph record
    private static final class Glyph {
        final int advance;
        final SBFontPath path; // may be null for whitespace
        Glyph(int advance, SBFontPath path) { this.advance = advance; this.path = path; }
    }

    private SBVectorFont(
            int unitsPerEm, int ascent, int descent, int lineGap,
            boolean monospaced, int defaultAdvance, char missingGlyph,
            Map<Character, Glyph> glyphs, Map<Integer, Integer> kern) {
        this.unitsPerEm = unitsPerEm;
        this.ascent = ascent;
        this.descent = descent;
        this.lineGap = lineGap;
        this.monospaced = monospaced;
        this.defaultAdvance = defaultAdvance;
        this.missingGlyph = missingGlyph;
        this.glyphs = Collections.unmodifiableMap(new HashMap<Character, Glyph>(glyphs));
        this.kern   = Collections.unmodifiableMap(new HashMap<Integer, Integer>(kern));
    }

    // ---- SBVectorSet ----
    @Override public int unitsPerEm() { return unitsPerEm; }
    @Override public int ascent()     { return ascent; }
    @Override public int descent()    { return descent; }
    @Override public int lineGap()    { return lineGap; }
    @Override public boolean monospaced() { return monospaced; }
    @Override public char missingGlyph()  { return missingGlyph; }

    @Override
    public SBFontPath glyphPath(char ch) {
        Glyph g = glyphs.get(Character.valueOf(ch));
        return (g != null) ? g.path : null; // renderer should fallback to missingGlyph() if null
    }

    @Override
    public int advance(char ch) {
        Glyph g = glyphs.get(Character.valueOf(ch));
        return (g != null) ? g.advance : defaultAdvance;
    }

    @Override
    public int kerning(char left, char right) {
        Integer v = kern.get(Integer.valueOf((left << 16) | right));
        return (v != null) ? v.intValue() : 0;
    }

    // ---- Builder ----
    public static final class Builder {
        private int unitsPerEm = 1000;
        private int ascent = 800;
        private int descent = 200;
        private int lineGap = 200;
        private boolean monospaced = false;
        private int defaultAdvance = 600;
        private char missingGlyph = '?';

        private final Map<Character, Glyph> glyphs = new HashMap<Character, Glyph>();
        private final Map<Integer, Integer> kern = new HashMap<Integer, Integer>();

        public Builder unitsPerEm(int v) { this.unitsPerEm = Math.max(1, v); return this; }
        public Builder ascent(int v)     { this.ascent = Math.max(0, v);     return this; }
        public Builder descent(int v)    { this.descent = Math.max(0, v);    return this; }
        public Builder lineGap(int v)    { this.lineGap = Math.max(0, v);    return this; }
        public Builder monospaced(boolean v) { this.monospaced = v;          return this; }
        public Builder defaultAdvance(int v) { this.defaultAdvance = Math.max(0, v); return this; }
        public Builder missingGlyph(char c)  { this.missingGlyph = c;              return this; }

        public Builder glyph(char c, int advance, SBFontPath path) {
            glyphs.put(Character.valueOf(c), new Glyph(Math.max(0, advance), path));
            return this;
        }

        public Builder kern(char left, char right, int adjust) {
            kern.put(Integer.valueOf((left << 16) | right), Integer.valueOf(adjust));
            return this;
        }

        public SBVectorFont build() {
            // Ensure missing glyph exists; create a simple fallback if not defined
            if (!glyphs.containsKey(Character.valueOf(missingGlyph))) {
                glyph(missingGlyph, defaultAdvance, demoQuestionMarkPath());
            }
            // Ensure space exists
            if (!glyphs.containsKey(Character.valueOf(' '))) {
                glyph(' ', defaultAdvance / 2, null); // no path, just advance
            }
            return new SBVectorFont(unitsPerEm, ascent, descent, lineGap,
                                    monospaced, defaultAdvance, missingGlyph,
                                    glyphs, kern);
        }
    }

    // ---- Demo: small built-in font to smoke-test rendering ----
    public static SBVectorFont demo() {
        Builder b = new Builder()
                .unitsPerEm(1000).ascent(800).descent(200).lineGap(200)
                .defaultAdvance(600).missingGlyph('?');

        // SPACE
        b.glyph(' ', 300, null);

        // 'A' – stylized blocky A with crossbar (nonzero winding)
        b.glyph('A', 700, demoAPath());

        // 'B' – stem + two bowls (outer CCW, inner CW for holes)
        b.glyph('B', 700, demoBPath());

        // '0' and '1'
        b.glyph('0', 600, demoZeroPath());
        b.glyph('1', 600, demoOnePath());

        // '?' missing glyph path
        b.glyph('?', 600, demoQuestionMarkPath());

        // a couple of classic kerning pairs (optional)
        b.kern('A','V', -70);
        b.kern('A','W', -60);
        b.kern('A','Y', -80);

        return b.build();
    }

    // ---- Demo path constructors (very simple approximations) ----
    private static SBFontPath demoAPath() {
        SBFontPath.Builder p = SBFontPath.builder();
        // Outer shape (CCW)
        p.moveTo(120,   0)
         .lineTo(360, 800)
         .lineTo(640, 800)
         .lineTo(880,   0)
         .lineTo(720,   0)
         .lineTo(620, 320)
         .lineTo(380, 320)
         .lineTo(280,   0)
         .close();
        // Crossbar (fill)
        p.moveTo(360, 420)
         .lineTo(640, 420)
         .lineTo(620, 500)
         .lineTo(380, 500)
         .close();
        return p.build();
    }

    private static SBFontPath demoBPath() {
        SBFontPath.Builder p = SBFontPath.builder();
        // Stem + outer top bowl (CCW)
        p.moveTo(120,   0)
         .lineTo(120, 800)
         .lineTo(420, 800)
         .quadTo(700, 800, 700, 600) // rough curve
         .quadTo(700, 480, 560, 440)
         .quadTo(700, 400, 700, 220)
         .quadTo(700,   0, 420,   0)
         .close();
        // Inner top counter (CW)
        p.moveTo(420, 680)
         .quadTo(580, 680, 580, 600)
         .quadTo(580, 520, 420, 520)
         .lineTo(240, 520)
         .lineTo(240, 680)
         .close();
        // Inner bottom counter (CW)
        p.moveTo(420, 320)
         .quadTo(560, 320, 560, 220)
         .quadTo(560, 120, 420, 120)
         .lineTo(240, 120)
         .lineTo(240, 320)
         .close();
        return p.build();
    }

    private static SBFontPath demoZeroPath() {
        SBFontPath.Builder p = SBFontPath.builder();
        // Outer oval (CCW)
        p.moveTo(300,  20)
         .quadTo( 80,  20,  80, 400)
         .quadTo( 80, 780, 300, 780)
         .quadTo(520, 780, 520, 400)
         .quadTo(520,  20, 300,  20)
         .close();
        // Inner oval (CW) – hole
        p.moveTo(300, 160)
         .quadTo(200, 160, 200, 400)
         .quadTo(200, 640, 300, 640)
         .quadTo(400, 640, 400, 400)
         .quadTo(400, 160, 300, 160)
         .close();
        return p.build();
    }

    private static SBFontPath demoOnePath() {
        SBFontPath.Builder p = SBFontPath.builder();
        p.moveTo(180, 600).lineTo(340, 800).lineTo(340, 0).lineTo(220, 0).lineTo(220, 600).close();
        // base
        p.moveTo(120, 0).lineTo(520, 0).lineTo(520, 100).lineTo(120, 100).close();
        return p.build();
    }

    private static SBFontPath demoQuestionMarkPath() {
        SBFontPath.Builder p = SBFontPath.builder();
        // hook
        p.moveTo(160, 540)
         .quadTo(160, 760, 380, 760)
         .quadTo(600, 760, 600, 560)
         .quadTo(600, 440, 500, 380)
         .quadTo(420, 330, 420, 260)
         .lineTo(300, 260)
         .quadTo(300, 380, 380, 430)
         .quadTo(480, 490, 480, 560)
         .quadTo(480, 650, 380, 650)
         .quadTo(260, 650, 260, 540)
         .close();
        // dot
        p.moveTo(340, 120).lineTo(460, 120).lineTo(460, 0).lineTo(340, 0).close();
        return p.build();
    }
}
