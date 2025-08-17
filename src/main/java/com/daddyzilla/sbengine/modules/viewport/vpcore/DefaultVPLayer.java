package com.daddyzilla.sbengine.modules.viewport.vpcore;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.modules.viewport.vprenderer.Renderable;
import com.daddyzilla.sbengine.modules.viewport.vptilemap.TileLayer;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Default concrete layer:
 * - Stores name/visibility/background color
 * - Holds an editable list of Renderable elements + a TileLayer
 * - Adds per-layer opacity + locking
 * - Renders AWT-free using SBGraphics2D
 */
public class DefaultVPLayer implements VPLayer {

    // ---- Identity / state ----
    protected String name;
    protected boolean visible = true;

    // Per-layer background; 0x00000000 means transparent
    protected int backgroundARGB;

    // Content
    protected final List<Renderable> elements = new ArrayList<>();
    protected final TileLayer tileLayer = new TileLayer(32); // default tile size; adjust as needed

    // New features
    protected float opacity = 1.0f;        // [0..1]
    protected boolean locked = false;

    // Thumbnail bookkeeping
    protected boolean thumbDirty = true;

    // Fallback color for thumbnails when layer bg is transparent
    private static final int DEFAULT_THUMB_BG = 0xFF3C3C3C;

    public DefaultVPLayer(String name, int backgroundARGB) {
        this.name = (name != null ? name : "Layer");
        this.backgroundARGB = backgroundARGB;
    }

    /* ===================== VPLayer contract ===================== */

    @Override
    public void renderRaw(SBGraphics2D g, Camera camera) {
        // Fill bg if non-transparent (reset surface)
        if ((backgroundARGB >>> 24) != 0) {
            g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
             .setColor(backgroundARGB)
             .fillRect(0, 0, g.width(), g.height());
        }

        // Ensure subsequent draws are alpha composited
        g.setBlendMode(SBGraphics2D.BlendMode.ALPHA_OVER);

        // (Optional future hook for per-layer opacity)
        // g.pushState().setGlobalAlpha(opacity);

        // Draw tiles first
        tileLayer.render(g, camera);

        // Then draw vector/other renderables
        for (Renderable r : elements) {
            if (r == null) continue;
            r.render(g, camera);
        }

        // If you use push/pop state for alpha, pop here:
        // g.popState();
    }

    @Override
    public SBRawImage generateThumbnailRaw(int size) {
        final int s = Math.max(1, size);

        // If layer bg is transparent, show a neutral dark so content reads well.
        final int thumbBG = ((backgroundARGB >>> 24) == 0) ? DEFAULT_THUMB_BG : backgroundARGB;

        SBRawImage img = new SBRawImage(s, s, thumbBG);
        SBGraphics2D g = img.createGraphics();

        // Hard fill the background with OVERWRITE to reset any prior pixels
        g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
         .setColor(thumbBG)
         .fillRect(0, 0, s, s);

        // Switch to alpha blending for content
        g.setBlendMode(SBGraphics2D.BlendMode.ALPHA_OVER);
        // If available: g.setGlobalAlpha(1.0f);

        // Tiny camera for the thumbnail
        Camera cam = new Camera();
        cam.setViewportSize(s, s);

        // ---- 1) Try to frame tiles ----
        var tb = tileLayer.getBounds(); // tile coords (x,y,w,h) in tiles
        boolean framed = false;
        if (tb != null && tb.width > 0 && tb.height > 0) {
            final int ts = tileLayer.getTileSize();
            float worldL = tb.x * (float) ts;
            float worldT = tb.y * (float) ts;
            float worldW = tb.width  * (float) ts;
            float worldH = tb.height * (float) ts;

            // padding: one tile around content
            float pad = ts;
            worldL -= pad; worldT -= pad;
            worldW += 2 * pad; worldH += 2 * pad;

            float cx = worldL + worldW * 0.5f;
            float cy = worldT + worldH * 0.5f;

            float zoomX = s / worldW;
            float zoomY = s / worldH;
            float zoom  = Math.max(0.0001f, Math.min(zoomX, zoomY) * 0.98f);

            cam.setPosition(cx, cy);
            cam.setZoom(zoom);
            framed = true;
        }

        // ---- 2) If no tiles, try to frame renderables ----
        if (!framed) {
            float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
            float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;

            for (Renderable r : elements) {
                if (r == null) continue;
                try {
                    float x = (float) r.getX();
                    float y = (float) r.getY();
                    int   w = r.getWidth();
                    int   h = r.getHeight();
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x + w);
                    maxY = Math.max(maxY, y + h);
                } catch (Throwable ignored) {
                    // Some renderables may not expose bounds; just skip them
                }
            }

            if (minX < maxX && minY < maxY) {
                float worldL = minX, worldT = minY;
                float worldW = (maxX - minX), worldH = (maxY - minY);
                float pad = Math.max(1f, Math.max(worldW, worldH) * 0.05f);

                worldL -= pad; worldT -= pad;
                worldW += 2 * pad; worldH += 2 * pad;

                float cx = worldL + worldW * 0.5f;
                float cy = worldT + worldH * 0.5f;

                float zoomX = s / worldW;
                float zoomY = s / worldH;
                float zoom  = Math.max(0.0001f, Math.min(zoomX, zoomY) * 0.98f);

                cam.setPosition(cx, cy);
                cam.setZoom(zoom);
                framed = true;
            }
        }

        // ---- 3) If still nothing, show origin with a reasonable zoom ----
        if (!framed) {
            cam.setPosition(0f, 0f);
            cam.setZoom(1.0f);
        }

        // Render ONLY this layer into the thumb (renderRaw will keep ALPHA_OVER after bg fill)
        this.renderRaw(g, cam);

        thumbDirty = false;
        return img;
    }

    @Override public boolean isThumbnailDirty() { return thumbDirty; }
    @Override public void markThumbnailDirty()  { thumbDirty = true; }
    @Override public void clearThumbnailDirty() { thumbDirty = false; }

    @Override public String getName() { return name; }
    @Override public boolean isVisible() { return visible; }
    @Override public void setVisible(boolean v) { visible = v; markThumbnailDirty(); }

    @Override public List<Renderable> getElements() { return Collections.unmodifiableList(elements); }

    @Override public boolean isSystemLayer() { return false; }

    @Override
    public VPLayer duplicate(String newName) {
        DefaultVPLayer copy = new DefaultVPLayer(newName != null ? newName : name, backgroundARGB);
        copy.visible = this.visible;
        copy.opacity = this.opacity;
        copy.locked  = this.locked;

        // Copy tiles
        for (var e : tileLayer.getAllTiles().entrySet()) {
            TileLayer.TileCoord p = e.getKey();
            copy.tileLayer.setTile(p.x, p.y, e.getValue());
        }

        // Shallow clone of elements via Renderable.clone()
        for (Renderable r : elements) {
            if (r != null) copy.elements.add(r.clone());
        }

        copy.thumbDirty = true;
        return copy;
    }

    /* ===================== opacity + locked ===================== */

    @Override public float getOpacity() { return opacity; }

    @Override
    public void setOpacity(float a) {
        float clamped = (a < 0f) ? 0f : (a > 1f ? 1f : a);
        if (clamped != this.opacity) {
            this.opacity = clamped;
            markThumbnailDirty();
        }
    }

    @Override public boolean isLocked() { return locked; }
    @Override public void setLocked(boolean locked) { this.locked = locked; }

    /* ===================== Extras / mutators ===================== */

    public void setName(String newName) {
        if (newName == null) return;
        String n = newName.trim();
        if (n.isEmpty() || n.equals(this.name)) return;
        this.name = n;
        markThumbnailDirty();
    }

    public int getBackgroundARGB() { return backgroundARGB; }

    public void setBackgroundARGB(int argb) {
        this.backgroundARGB = argb;
        markThumbnailDirty();
    }

    public TileLayer getTileLayer() { return tileLayer; }

    public void addRenderable(Renderable r) {
        if (r != null) {
            elements.add(r);
            markThumbnailDirty();
        }
    }

    public void removeRenderable(Renderable r) {
        if (elements.remove(r)) markThumbnailDirty();
    }

    public void clearRenderables() {
        if (!elements.isEmpty()) {
            elements.clear();
            markThumbnailDirty();
        }
    }
}
