/**
 * ===============================================================
 * 
 *                     PngLoader
 * 
 * ===============================================================
 * Minimal, dependency-free PNG decoder for SBEngine.
 *
 * PURPOSE
 *   - Load PNG images directly from a raw byte[] without using java.io or AWT.
 *   - Produces an {@link SBRawImage} with ARGB pixels (straight alpha).
 *
 * SUPPORTED FEATURES
 *   - Bit depth: 8-bit only.
 *   - Color types:
 *       0 → Grayscale
 *       2 → RGB
 *       3 → Indexed (palette, PLTE)
 *       4 → Grayscale + Alpha
 *       6 → RGBA
 *   - Transparency (tRNS chunk) for grayscale, RGB, and indexed.
 *   - Non-interlaced PNGs (interlace method 0).
 *   - PNG scanline filters: None, Sub, Up, Average, Paeth.
 *
 * UNSUPPORTED FEATURES
 *   - Adam7 interlacing (interlace method 1).
 *   - Bit depths other than 8.
 *   - PNGs requiring preset dictionaries for inflation.
 *
 * EXCEPTIONS
 *   - Throws {@link PngLoader.PngException} for all decode errors
 *     (invalid format, CRC mismatch, unsupported feature, etc.).
 *
 * USE CASES
 *   - Engine asset loading without relying on AWT or ImageIO.
 *   - Headless environments (e.g. server-side).
 *   - Minimal builds where external image libraries are not desired.
 */

package com.daddyzilla.sbengine.sbcore.assets.icons.loaders;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.zip.CRC32;
import java.util.zip.Inflater;

/**
 * Tiny, dependency-free PNG loader for SBEngine.
 * - Input: byte[] (no java.io)
 * - Supports: 8-bit depth; color types 0 (G), 2 (RGB), 3 (Indexed), 4 (GA), 6 (RGBA)
 * - Non-interlaced only (interlace method 0)
 * - Filters: None, Sub, Up, Average, Paeth
 * - tRNS transparency for types 0/2/3
 *
 * Returns SBRawImage with ARGB pixels (straight alpha).
 */
public final class PngLoader {

    private PngLoader() {}

    /** Unchecked exception for PNG decode errors (avoids java.io). */
    public static final class PngException extends RuntimeException {
        public PngException(String msg) { super(msg); }
        public PngException(String msg, Throwable cause) { super(msg, cause); }
    }

    // ---- Public API -------------------------------------------------------------

    /** Decode a PNG from a byte array into an SBRawImage (ARGB). */
    public static SBRawImage load(byte[] pngBytes) {
        if (pngBytes == null || pngBytes.length < 8) throw new PngException("Empty or invalid PNG data");
        DataInput di = new DataInput(pngBytes);

        // Signature
        byte[] sig = di.readN(8);
        byte[] expect = {(byte)137, 80, 78, 71, 13, 10, 26, 0x0A};
        for (int i = 0; i < 8; i++) if (sig[i] != expect[i])
            throw new PngException("Not a PNG file (bad signature)");

        // IHDR
        Chunk ihdr = readChunk(di);
        if (!"IHDR".equals(ihdr.type)) throw new PngException("PNG missing IHDR");
        IHDR header = IHDR.parse(ihdr.data);
        if (header.bitDepth != 8) throw new PngException("Unsupported PNG bit depth: " + header.bitDepth);
        if (header.interlace != 0) throw new PngException("Unsupported interlace method (Adam7 not supported)");
        if (!(header.colorType == 0 || header.colorType == 2 || header.colorType == 3
                || header.colorType == 4 || header.colorType == 6)) {
            throw new PngException("Unsupported color type: " + header.colorType);
        }

        // State for PLTE / tRNS / IDAT
        byte[] plte = null;        // palette RGB triples
        byte[] trns = null;        // transparency info
        ArrayList<byte[]> idatParts = new ArrayList<>();

        // Read chunks until IEND
        while (true) {
            Chunk c = readChunk(di);
            String t = c.type;
            if ("PLTE".equals(t)) {
                plte = c.data; // multiples of 3 bytes
            } else if ("tRNS".equals(t)) {
                trns = c.data; // format depends on color type
            } else if ("IDAT".equals(t)) {
                idatParts.add(c.data);
            } else if ("IEND".equals(t)) {
                break;
            } else {
                // ignore ancillary chunks
            }
        }

        // Concatenate IDAT payloads & inflate
        byte[] compressed = concat(idatParts);
        byte[] inflated = inflateAll(compressed);

        // Unfilter scanlines
        int bpp = bytesPerPixel(header.colorType); // at depth 8
        int stride = header.width * bpp;
        byte[] recon = new byte[header.height * stride];
        unfilterScanlines(inflated, recon, header.width, header.height, bpp);

        // Convert to ARGB
        int[] argb = toARGB(recon, header, plte, trns);

        SBRawImage out = new SBRawImage(header.width, header.height);
        System.arraycopy(argb, 0, out.getPixels(), 0, argb.length);
        return out;
    }

    // ---- PNG pieces -------------------------------------------------------------

    private static final class IHDR {
        final int width, height;
        final int bitDepth;
        final int colorType;
        final int compression;
        final int filter;
        final int interlace;

        private IHDR(int w, int h, int bd, int ct, int comp, int fil, int inter) {
            this.width = w; this.height = h; this.bitDepth = bd; this.colorType = ct;
            this.compression = comp; this.filter = fil; this.interlace = inter;
        }

        static IHDR parse(byte[] data) {
            if (data.length != 13) throw new PngException("IHDR length != 13");
            DataInput di = new DataInput(data);
            int w = di.readIntBE();
            int h = di.readIntBE();
            int bd = di.readU8();
            int ct = di.readU8();
            int comp = di.readU8();
            int fil = di.readU8();
            int inter = di.readU8();
            return new IHDR(w, h, bd, ct, comp, fil, inter);
        }
    }

    private static final class Chunk {
        final int length;
        final String type;
        final byte[] data;
        final int crc;
        Chunk(int length, String type, byte[] data, int crc) {
            this.length = length; this.type = type; this.data = data; this.crc = crc;
        }
    }

    private static Chunk readChunk(DataInput di) {
        int len = di.readIntBE();
        String type = new String(di.readN(4), StandardCharsets.US_ASCII);
        byte[] data = di.readN(len);
        int crc = di.readIntBE();

        // CRC check
        CRC32 c = new CRC32();
        c.update(type.getBytes(StandardCharsets.US_ASCII));
        c.update(data);
        long want = c.getValue();
        long have = crc & 0xFFFFFFFFL;
        if (want != have) {
            throw new PngException("PNG CRC mismatch in chunk " + type + " (expected " + want + ", got " + have + ")");
        }
        return new Chunk(len, type, data, crc);
    }

    // ---- Deflate (no java.io) --------------------------------------------------

    private static byte[] inflateAll(byte[] compressed) {
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        ByteBuilder bb = new ByteBuilder(Math.max(1024, compressed.length * 2));
        byte[] buf = new byte[8192];
        try {
            while (!inflater.finished()) {
                int n = inflater.inflate(buf);
                if (n == 0) {
                    if (inflater.needsInput()) break;
                    if (inflater.needsDictionary())
                        throw new PngException("PNG requires preset dictionary (unsupported)");
                } else {
                    bb.append(buf, 0, n);
                }
            }
        } catch (Exception ex) {
            throw new PngException("Failed to inflate PNG IDAT data", ex);
        } finally {
            inflater.end();
        }
        return bb.toArray();
    }

    // ---- Unfilter --------------------------------------------------------------

    private static void unfilterScanlines(byte[] src, byte[] dst, int width, int height, int bpp) {
        int stride = width * bpp;
        int srcOff = 0;
        int dstOff = 0;

        byte[] prev = new byte[stride];

        for (int y = 0; y < height; y++) {
            int filter = src[srcOff++] & 0xFF;
            switch (filter) {
                case 0 -> { // None
                    System.arraycopy(src, srcOff, dst, dstOff, stride);
                }
                case 1 -> { // Sub
                    for (int i = 0; i < stride; i++) {
                        int left = (i >= bpp) ? (dst[dstOff + i - bpp] & 0xFF) : 0;
                        int val = (src[srcOff + i] & 0xFF) + left;
                        dst[dstOff + i] = (byte) (val & 0xFF);
                    }
                }
                case 2 -> { // Up
                    for (int i = 0; i < stride; i++) {
                        int up = prev[i] & 0xFF;
                        int val = (src[srcOff + i] & 0xFF) + up;
                        dst[dstOff + i] = (byte) (val & 0xFF);
                    }
                }
                case 3 -> { // Average
                    for (int i = 0; i < stride; i++) {
                        int left = (i >= bpp) ? (dst[dstOff + i - bpp] & 0xFF) : 0;
                        int up = prev[i] & 0xFF;
                        int val = (src[srcOff + i] & 0xFF) + ((left + up) >> 1);
                        dst[dstOff + i] = (byte) (val & 0xFF);
                    }
                }
                case 4 -> { // Paeth
                    for (int i = 0; i < stride; i++) {
                        int a = (i >= bpp) ? (dst[dstOff + i - bpp] & 0xFF) : 0;
                        int b = prev[i] & 0xFF;
                        int c = (i >= bpp) ? (prev[i - bpp] & 0xFF) : 0;
                        int pr = paeth(a, b, c);
                        int val = (src[srcOff + i] & 0xFF) + pr;
                        dst[dstOff + i] = (byte) (val & 0xFF);
                    }
                }
                default -> throw new PngException("Unknown PNG filter: " + filter);
            }
            // save current row as prev
            System.arraycopy(dst, dstOff, prev, 0, stride);
            srcOff += stride;
            dstOff += stride;
        }
    }

    private static int paeth(int a, int b, int c) {
        int p = a + b - c;
        int pa = Math.abs(p - a);
        int pb = Math.abs(p - b);
        int pc = Math.abs(p - c);
        if (pa <= pb && pa <= pc) return a;
        if (pb <= pc) return b;
        return c;
    }

    // ---- Pixel conversion ------------------------------------------------------

    private static int[] toARGB(byte[] recon, IHDR ih, byte[] plte, byte[] trns) {
        int w = ih.width, h = ih.height;
        int[] out = new int[w * h];

        switch (ih.colorType) {
            case 6 -> { // RGBA
                int i = 0, p = 0;
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int r = recon[i++] & 0xFF;
                        int g = recon[i++] & 0xFF;
                        int b = recon[i++] & 0xFF;
                        int a = recon[i++] & 0xFF;
                        out[p++] = (a << 24) | (r << 16) | (g << 8) | b;
                    }
                }
            }
            case 2 -> { // RGB (+ optional tRNS single transparent color)
                int tr = -1, tg = -1, tb = -1;
                if (trns != null && trns.length >= 6) {
                    tr = ((trns[0] & 0xFF) << 8) | (trns[1] & 0xFF);
                    tg = ((trns[2] & 0xFF) << 8) | (trns[3] & 0xFF);
                    tb = ((trns[4] & 0xFF) << 8) | (trns[5] & 0xFF);
                    tr >>= 8; tg >>= 8; tb >>= 8;
                }
                int i = 0, p = 0;
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int r = recon[i++] & 0xFF;
                        int g = recon[i++] & 0xFF;
                        int b = recon[i++] & 0xFF;
                        int a = 0xFF;
                        if (tr >= 0 && r == tr && g == tg && b == tb) a = 0;
                        out[p++] = (a << 24) | (r << 16) | (g << 8) | b;
                    }
                }
            }
            case 0 -> { // Grayscale (+ optional tRNS single gray transparent)
                int tg = -1;
                if (trns != null && trns.length >= 2) {
                    tg = ((trns[0] & 0xFF) << 8) | (trns[1] & 0xFF);
                    tg >>= 8;
                }
                int i = 0, p = 0;
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int g = recon[i++] & 0xFF;
                        int a = (tg >= 0 && g == tg) ? 0 : 0xFF;
                        out[p++] = (a << 24) | (g << 16) | (g << 8) | g;
                    }
                }
            }
            case 4 -> { // Grayscale + Alpha
                int i = 0, p = 0;
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int g = recon[i++] & 0xFF;
                        int a = recon[i++] & 0xFF;
                        out[p++] = (a << 24) | (g << 16) | (g << 8) | g;
                    }
                }
            }
            case 3 -> { // Indexed (PLTE required; tRNS optional per palette entry)
                if (plte == null || (plte.length % 3) != 0)
                    throw new PngException("Indexed PNG missing valid PLTE");
                int numEntries = plte.length / 3;
                int[] palette = new int[numEntries];
                for (int i = 0, pi = 0; i < numEntries; i++) {
                    int r = plte[pi++] & 0xFF;
                    int g = plte[pi++] & 0xFF;
                    int b = plte[pi++] & 0xFF;
                    int a = 0xFF;
                    if (trns != null && i < trns.length) {
                        a = trns[i] & 0xFF;
                    }
                    palette[i] = (a << 24) | (r << 16) | (g << 8) | b;
                }
                int i = 0, p = 0;
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int idx = recon[i++] & 0xFF;
                        out[p++] = (idx < palette.length) ? palette[idx] : 0;
                    }
                }
            }
            default -> throw new PngException("Unhandled color type: " + ih.colorType);
        }

        return out;
    }

    private static int bytesPerPixel(int colorType) {
        return switch (colorType) {
            case 0 -> 1; // G
            case 2 -> 3; // RGB
            case 3 -> 1; // Indexed
            case 4 -> 2; // GA
            case 6 -> 4; // RGBA
            default -> throw new IllegalArgumentException("Unknown color type: " + colorType);
        };
    }

    // ---- Utils (no java.io) ----------------------------------------------------

    private static byte[] concat(ArrayList<byte[]> parts) {
        int total = 0;
        for (byte[] p : parts) total += p.length;
        byte[] out = new byte[total];
        int o = 0;
        for (byte[] p : parts) {
            System.arraycopy(p, 0, out, o, p.length);
            o += p.length;
        }
        return out;
    }

    /** Minimal big-endian reader backed by a byte[]. */
    private static final class DataInput {
        private final byte[] buf;
        private int pos = 0;
        DataInput(byte[] buf) { this.buf = buf; }

        int readU8() {
            if (pos >= buf.length) throw new PngException("Unexpected EOF");
            return buf[pos++] & 0xFF;
        }
        int readIntBE() {
            int a = readU8(), b = readU8(), c = readU8(), d = readU8();
            return (a << 24) | (b << 16) | (c << 8) | d;
        }
        byte[] readN(int n) {
            if (n < 0 || pos + n > buf.length) throw new PngException("Unexpected EOF");
            byte[] out = new byte[n];
            System.arraycopy(buf, pos, out, 0, n);
            pos += n;
            return out;
        }
    }

    /** Simple expandable byte array builder (no ByteArrayOutputStream). */
    private static final class ByteBuilder {
        private byte[] data;
        private int size;
        ByteBuilder(int cap) { data = new byte[Math.max(64, cap)]; }
        void append(byte[] src, int off, int len) {
            ensure(size + len);
            System.arraycopy(src, off, data, size, len);
            size += len;
        }
        private void ensure(int want) {
            if (want <= data.length) return;
            int n = data.length;
            while (n < want) n = n + (n >> 1) + 8; // grow ~1.5x
            byte[] nd = new byte[n];
            System.arraycopy(data, 0, nd, 0, size);
            data = nd;
        }
        byte[] toArray() {
            byte[] out = new byte[size];
            System.arraycopy(data, 0, out, 0, size);
            return out;
        }
    }
}
