package com.daddyzilla.sbengine.sbcore.frameworks.corelayers;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreLayerContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.FrameworkUtils.PointF;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CoreFreeDrawLayer — pixel-based free drawing layer (chunked & sparse).
 * - No CoreLayerContract changes.
 * - UI label via getTypeName(): "FreeDraw Layer".
 * - Uses FrameworkUtils for clamping, naming, world→screen conversion, culling, image ops, and SBGraphics2D adapters.
 */
public final class CoreFreeDrawLayer implements CoreLayerContract {

    // --- Identity / flags ---
    private String name;
    private volatile boolean visible = true;
    private volatile boolean locked = false;
    private volatile float opacity = 1.0f; // 0..1 (respected in blend)
    private final boolean systemLayer = false;

    // --- Thumbnail dirtiness ---
    private volatile boolean thumbDirty = true;

    // --- Storage: sparse chunked canvas (WORLD pixels) ---
    private final int chunkSize;
    private final Map<Long, SBRawImage> chunks = new ConcurrentHashMap<>();

    // --- Elements (none; paint layer has no CoreRenderable2D children) ---
    private static final List<CoreRenderable2D> NO_ELEMENTS = Collections.emptyList();

    // --- Defaults ---
    private int defaultBrushARGB = 0xFFFFFFFF; // white

    // ---------- Ctors ----------
    public CoreFreeDrawLayer(String name) {
        this(name, 256);
    }

    public CoreFreeDrawLayer(String name, int chunkSize) {
        if (chunkSize <= 0) throw new IllegalArgumentException("chunkSize must be > 0");
        this.name = FrameworkUtils.cleanName(name, "freedraw");
        this.chunkSize = chunkSize;
    }

    // ---------- CoreLayerContract: Identity ----------
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = FrameworkUtils.cleanName(name, "freedraw"); }
    @Override public String getTypeName() { return "FreeDraw Layer"; }

    // ---------- CoreLayerContract: Visibility / Locking / Opacity ----------
    @Override public boolean isVisible() { return visible; }
    @Override public void setVisible(boolean visible) { this.visible = visible; }
    @Override public boolean isLocked() { return locked; }
    @Override public void setLocked(boolean locked) { this.locked = locked; }
    @Override public float getOpacity() { return opacity; }
    @Override public void setOpacity(float alpha) { this.opacity = FrameworkUtils.clampOpacity(alpha); }

    // ---------- CoreLayerContract: System flag ----------
    @Override public boolean isSystemLayer() { return systemLayer; }

    // ---------- CoreLayerContract: Elements (none) ----------
    @Override public List<CoreRenderable2D> getElements() { return NO_ELEMENTS; }
    @Override public void addElement(CoreRenderable2D obj) { /* no-op */ }
    @Override public void removeElement(CoreRenderable2D obj) { /* no-op */ }
    @Override public void clearElements() { /* no-op */ }

    // ---------- CoreLayerContract: Render ----------
    @Override
    public void renderRaw(SBGraphics2D g, CoreCameraContract cam) {
        if (!visible || opacity <= 0f) return;

        final int screenW = (int) cam.getViewportWidth();
        final int screenH = (int) cam.getViewportHeight();
        if (screenW <= 0 || screenH <= 0) return;

        final float zoom = cam.getZoom();

        for (Map.Entry<Long, SBRawImage> e : chunks.entrySet()) {
            long key = e.getKey();
            int cx = FrameworkUtils.unpackX(key);
            int cy = FrameworkUtils.unpackY(key);
            int worldX = cx * chunkSize;
            int worldY = cy * chunkSize;

            // WORLD → SCREEN origin
            PointF s = FrameworkUtils.worldToScreenF(worldX, worldY, cam, screenW, screenH);
            int sx = Math.round(s.x);
            int sy = Math.round(s.y);

            // Chunk size in SCREEN pixels
            int sw = Math.round(chunkSize * zoom);
            int sh = Math.round(chunkSize * zoom);
            if (sw <= 0 || sh <= 0) continue;

            // Frustum cull in screen space
            if (sx >= screenW || sy >= screenH || (sx + sw) <= 0 || (sy + sh) <= 0) continue;

            SBRawImage img = e.getValue();

            // Scale & opacity preparation (we pre-bake both for compatibility)
            SBRawImage prepared = (sw != img.getWidth() || sh != img.getHeight() || opacity < 0.9999f)
                    ? FrameworkUtils.scaleAndApplyOpacityNN(img, sw, sh, opacity)
                    : img;

            // Draw using reflection-based adapters (works with many SBGraphics2D variants)
            boolean ok = FrameworkUtils.drawImageAt(g, prepared, sx, sy);
            if (!ok) {
                // Try scaled signature too (some APIs require width/height even if already scaled)
                FrameworkUtils.drawImageScaled(g, prepared, sx, sy, prepared.getWidth(), prepared.getHeight());
            }
        }
    }

    // ---------- CoreLayerContract: Thumbnail ----------
    @Override
    public SBRawImage generateThumbnailRaw(int size) {
        if (size <= 0) size = 128;
        if (chunks.isEmpty()) return new SBRawImage(size, size);

        // Bounds in WORLD
        int minCx = Integer.MAX_VALUE, minCy = Integer.MAX_VALUE;
        int maxCx = Integer.MIN_VALUE, maxCy = Integer.MIN_VALUE;
        for (long k : chunks.keySet()) {
            int cx = FrameworkUtils.unpackX(k), cy = FrameworkUtils.unpackY(k);
            if (cx < minCx) minCx = cx; if (cy < minCy) minCy = cy;
            if (cx > maxCx) maxCx = cx; if (cy > maxCy) maxCy = cy;
        }
        int worldMinX = minCx * chunkSize;
        int worldMinY = minCy * chunkSize;
        int worldMaxX = (maxCx + 1) * chunkSize;
        int worldMaxY = (maxCy + 1) * chunkSize;
        int worldW = Math.max(1, worldMaxX - worldMinX);
        int worldH = Math.max(1, worldMaxY - worldMinY);

        // Fit into square (nearest-Neighbor sampling)
        SBRawImage thumb = new SBRawImage(size, size);
        float sx = (float) worldW / size;
        float sy = (float) worldH / size;
        float s  = Math.max(sx, sy);

        for (int ty = 0; ty < size; ty++) {
            for (int tx = 0; tx < size; tx++) {
                int wx = worldMinX + Math.round((tx + 0.5f) * s);
                int wy = worldMinY + Math.round((ty + 0.5f) * s);
                int argb = sampleWorldNearest(wx, wy);
                FrameworkUtils.writeARGB(thumb, tx, ty, argb);
            }
        }
        return thumb;
    }

    @Override public boolean isThumbnailDirty() { return thumbDirty; }
    @Override public void markThumbnailDirty() { thumbDirty = true; }
    @Override public void clearThumbnailDirty() { thumbDirty = false; }

    // ---------- CoreLayerContract: Duplicate ----------
    @Override
    public CoreLayerContract duplicate(String newName) {
        CoreFreeDrawLayer copy = new CoreFreeDrawLayer(
                FrameworkUtils.cleanName(newName, (this.name + "_copy")),
                this.chunkSize
        );
        copy.visible = this.visible;
        copy.locked = this.locked;
        copy.opacity = this.opacity;
        copy.defaultBrushARGB = this.defaultBrushARGB;

        for (Map.Entry<Long, SBRawImage> e : this.chunks.entrySet()) {
            copy.chunks.put(e.getKey(), FrameworkUtils.copyImage(e.getValue()));
        }
        copy.thumbDirty = true;
        return copy;
    }

    // ---------- Bounds (conservative over painted chunks) ----------
    @Override public int getX() { return chunks.isEmpty() ? 0 : minChunkX() * chunkSize; }
    @Override public int getY() { return chunks.isEmpty() ? 0 : minChunkY() * chunkSize; }
    @Override public int getWidth()  { return chunks.isEmpty() ? 0 : (maxChunkX() - minChunkX() + 1) * chunkSize; }
    @Override public int getHeight() { return chunks.isEmpty() ? 0 : (maxChunkY() - minChunkY() + 1) * chunkSize; }

    // ---------- Public Painting API ----------
    public void paintStroke(Stroke stroke, Brush brush) {
        if (locked || stroke == null || stroke.points.isEmpty()) return;
        Brush b = (brush != null) ? brush : Brush.defaultBrush(defaultBrushARGB);
        int spacingPx = Math.max(1, Math.round(b.sizePx * b.spacingFactor));
        List<PointF> pts = resample(stroke.points, spacingPx);
        BrushMask mask = BrushMask.get(b.sizePx, b.hardness);

        for (PointF p : pts) {
            stampAtWorld((int) Math.floor(p.x), (int) Math.floor(p.y), b.colorARGB, mask, false, b.opacity);
        }
        thumbDirty = true;
    }

    public void eraseStroke(Stroke stroke, Brush brush) {
        if (locked || stroke == null || stroke.points.isEmpty()) return;
        Brush b = (brush != null) ? brush : Brush.defaultBrush(defaultBrushARGB);
        int spacingPx = Math.max(1, Math.round(b.sizePx * b.spacingFactor));
        List<PointF> pts = resample(stroke.points, spacingPx);
        BrushMask mask = BrushMask.get(b.sizePx, b.hardness);

        for (PointF p : pts) {
            stampAtWorld((int) Math.floor(p.x), (int) Math.floor(p.y), 0, mask, true, b.opacity);
        }
        thumbDirty = true;
    }

    // ---------- Internals: stamping ----------
    private void stampAtWorld(int wx, int wy, int colorARGB, BrushMask mask, boolean erase, float brushOpacity) {
        final int size = mask.size;
        final int half = size / 2;
        final int left = wx - half;
        final int top  = wy - half;

        int startCx = FrameworkUtils.floorDiv(left, chunkSize);
        int endCx   = FrameworkUtils.floorDiv(left + size - 1, chunkSize);
        int startCy = FrameworkUtils.floorDiv(top,  chunkSize);
        int endCy   = FrameworkUtils.floorDiv(top + size - 1, chunkSize);

        for (int cy = startCy; cy <= endCy; cy++) {
            for (int cx = startCx; cx <= endCx; cx++) {
                SBRawImage chunk = getOrCreateChunk(cx, cy);
                int ox = cx * chunkSize;
                int oy = cy * chunkSize;
                stampIntoChunk(chunk, left - ox, top - oy, colorARGB, mask, erase, brushOpacity);
            }
        }
    }

    private void stampIntoChunk(SBRawImage dst, int lx, int ly, int colorARGB, BrushMask mask, boolean erase, float brushOpacity) {
        final int size = mask.size;
        final int w = dst.getWidth();
        final int h = dst.getHeight();

        int x0 = Math.max(0, lx);
        int y0 = Math.max(0, ly);
        int x1 = Math.min(w, lx + size);
        int y1 = Math.min(h, ly + size);
        if (x0 >= x1 || y0 >= y1) return;

        int sr = (colorARGB >> 16) & 0xFF;
        int sg = (colorARGB >> 8)  & 0xFF;
        int sb = (colorARGB)       & 0xFF;
        int sa = (colorARGB >>> 24) & 0xFF;

        final float layerOp = opacity;
        final float brushOp = FrameworkUtils.clampOpacity(brushOpacity);

        for (int y = y0; y < y1; y++) {
            int my = y - ly;
            for (int x = x0; x < x1; x++) {
                int mx = x - lx;
                float aMask = mask.alpha(mx, my); // 0..1 soft edge
                if (aMask <= 0f) continue;

                int dstARGB = FrameworkUtils.readARGB(dst, x, y);

                if (erase) {
                    // Reduce alpha by mask*brushOp (keep RGB)
                    int da = (dstARGB >>> 24) & 0xFF;
                    float outA = (da / 255f) * (1f - aMask * brushOp);
                    int out = (FrameworkUtils.clamp8(Math.round(outA * 255f)) << 24) | (dstARGB & 0x00FFFFFF);
                    FrameworkUtils.writeARGB(dst, x, y, out);
                } else {
                    // Source-over blend; respect brush + layer opacity
                    float srcA = (sa / 255f) * aMask * brushOp * layerOp;
                    int out = blendOver(dstARGB, sr, sg, sb, srcA);
                    FrameworkUtils.writeARGB(dst, x, y, out);
                }
            }
        }
    }

    private static int blendOver(int dstARGB, int sr, int sg, int sb, float srcA) {
        int dr = (dstARGB >> 16) & 0xFF;
        int dg = (dstARGB >> 8)  & 0xFF;
        int db = (dstARGB)       & 0xFF;
        int da = (dstARGB >>> 24) & 0xFF;

        float dAf = da / 255f;
        float outA = srcA + dAf * (1f - srcA);
        if (outA <= 0f) return 0;

        float outR = (sr * srcA + dr * dAf * (1f - srcA)) / outA;
        float outG = (sg * srcA + dg * dAf * (1f - srcA)) / outA;
        float outB = (sb * srcA + db * dAf * (1f - srcA)) / outA;

        int a = FrameworkUtils.clamp8(Math.round(outA * 255f));
        int r = FrameworkUtils.clamp8(Math.round(outR));
        int g = FrameworkUtils.clamp8(Math.round(outG));
        int b = FrameworkUtils.clamp8(Math.round(outB));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // ---------- Sampling for thumbnail ----------
    private int sampleWorldNearest(int wx, int wy) {
        int cx = FrameworkUtils.floorDiv(wx, chunkSize);
        int cy = FrameworkUtils.floorDiv(wy, chunkSize);
        SBRawImage chunk = chunks.get(FrameworkUtils.pack2i(cx, cy));
        if (chunk == null) return 0;
        int lx = wx - cx * chunkSize;
        int ly = wy - cy * chunkSize;
        if (lx < 0 || ly < 0 || lx >= chunk.getWidth() || ly >= chunk.getHeight()) return 0;
        return FrameworkUtils.readARGB(chunk, lx, ly);
    }

    // ---------- Chunk helpers ----------
    private SBRawImage getOrCreateChunk(int cx, int cy) {
        return chunks.computeIfAbsent(FrameworkUtils.pack2i(cx, cy), _ -> new SBRawImage(chunkSize, chunkSize));
    }

    private int minChunkX() { int m = Integer.MAX_VALUE; for (long k: chunks.keySet()) { int x = FrameworkUtils.unpackX(k); if (x < m) m = x; } return m; }
    private int minChunkY() { int m = Integer.MAX_VALUE; for (long k: chunks.keySet()) { int y = FrameworkUtils.unpackY(k); if (y < m) m = y; } return m; }
    private int maxChunkX() { int m = Integer.MIN_VALUE; for (long k: chunks.keySet()) { int x = FrameworkUtils.unpackX(k); if (x > m) m = x; } return m; }
    private int maxChunkY() { int m = Integer.MIN_VALUE; for (long k: chunks.keySet()) { int y = FrameworkUtils.unpackY(k); if (y > m) m = y; } return m; }

    // ---------- Minimal stroke/brush types ----------
    public static final class Stroke {
        public final List<PointF> points;
        public Stroke(List<PointF> points) { this.points = Objects.requireNonNull(points); }
    }

    public static final class Brush {
        public final int sizePx;          // diameter in px
        public final float hardness;      // 0..1 (1 = hard edge)
        public final float spacingFactor; // e.g., 0.25f
        public final float opacity;       // 0..1 (brush opacity)
        public final int colorARGB;       // brush color

        public Brush(int sizePx, float hardness, float spacingFactor, float opacity, int colorARGB) {
            if (sizePx <= 0) throw new IllegalArgumentException("sizePx must be > 0");
            this.sizePx = sizePx;
            this.hardness = FrameworkUtils.clampOpacity(hardness);
            this.spacingFactor = Math.max(0.01f, spacingFactor);
            this.opacity = FrameworkUtils.clampOpacity(opacity);
            this.colorARGB = colorARGB;
        }

        public static Brush defaultBrush(int colorARGB) {
            return new Brush(24, 0.85f, 0.25f, 1.0f, colorARGB);
        }
    }

    private static final class BrushMask {
        private static final Map<Long, BrushMask> CACHE = new HashMap<>();
        final int size;
        final float[] a; // premade alpha mask 0..1

        private BrushMask(int size, float hardness) {
            this.size = size;
            this.a = new float[size * size];
            final float radius = (size - 1) * 0.5f;
            final float hardR = radius * hardness;
            for (int y = 0; y < size; y++) {
                float dy = y - radius;
                for (int x = 0; x < size; x++) {
                    float dx = x - radius;
                    float d = (float) Math.sqrt(dx * dx + dy * dy);
                    float alpha;
                    if (d <= hardR) alpha = 1f;
                    else if (d >= radius) alpha = 0f;
                    else alpha = (radius - d) / (radius - hardR); // soft falloff
                    a[y * size + x] = alpha;
                }
            }
        }

        static BrushMask get(int size, float hardness) {
            long key = (((long) size) << 32) ^ (Float.floatToIntBits(hardness) & 0xFFFFFFFFL);
            BrushMask m = CACHE.get(key);
            if (m != null) return m;
            m = new BrushMask(size, hardness);
            CACHE.put(key, m);
            return m;
        }

        float alpha(int x, int y) { return a[y * size + x]; }
    }

    // Fixed-spacing resample for smooth dabs along stroke
    private static List<PointF> resample(List<PointF> input, int spacingPx) {
        final List<PointF> out = new ArrayList<>();
        if (input == null || input.isEmpty()) return out;

        PointF prev = input.get(0);
        out.add(prev);
        float carry = 0f;

        for (int i = 1; i < input.size(); i++) {
            PointF cur = input.get(i);
            float dx = cur.x - prev.x, dy = cur.y - prev.y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);
            float remain = dist;

            while (carry + remain >= spacingPx) {
                float t = (spacingPx - carry) / dist;
                float nx = prev.x + dx * t;
                float ny = prev.y + dy * t;
                PointF np = new PointF(nx, ny);
                out.add(np);
                prev = np;
                dx = cur.x - prev.x; dy = cur.y - prev.y;
                dist = (float) Math.sqrt(dx * dx + dy * dy);
                remain = dist;
                carry = 0f;
            }
            carry += remain;
            prev = cur;
        }
        return out;
    }
}
