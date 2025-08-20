package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraImpl;
import com.daddyzilla.sbengine.sbcore.frameworks.corelayers.CoreTileLayer;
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
public class CoreLayer implements CoreLayerContract {

    protected String name;
    protected boolean visible = true;
    protected int backgroundARGB;
    protected final List<CoreRenderable2D> elements = new ArrayList<>();
    protected final CoreTileLayer tileLayer = new CoreTileLayer(32);
    protected float opacity = 1.0f;
    protected boolean locked = false;
    protected boolean thumbDirty = true;

    private static final int DEFAULT_THUMB_BG = 0xFF3C3C3C;

    public CoreLayer(String name, int backgroundARGB) {
        this.name = (name != null ? name : "Layer");
        this.backgroundARGB = backgroundARGB;
    }

    @Override
    public void renderRaw(SBGraphics2D g, CoreCameraContract camera) {
        if ((backgroundARGB >>> 24) != 0) {
            g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
             .setColor(backgroundARGB)
             .fillRect(0, 0, g.width(), g.height());
        }

        g.setBlendMode(SBGraphics2D.BlendMode.ALPHA_OVER);
        tileLayer.render(g, camera);

        for (CoreRenderable2D r : elements) {
            if (r != null) r.render(g, camera);
        }
    }

    @Override
    public SBRawImage generateThumbnailRaw(int size) {
        final int s = Math.max(1, size);
        final int thumbBG = ((backgroundARGB >>> 24) == 0) ? DEFAULT_THUMB_BG : backgroundARGB;

        SBRawImage img = new SBRawImage(s, s, thumbBG);
        SBGraphics2D g = img.createGraphics();

        g.setBlendMode(SBGraphics2D.BlendMode.OVERWRITE)
         .setColor(thumbBG)
         .fillRect(0, 0, s, s);

        g.setBlendMode(SBGraphics2D.BlendMode.ALPHA_OVER);

        CoreCameraContract cam = new CoreCameraImpl();
        cam.setViewportSize(s, s);

        var tb = tileLayer.getBounds();
        boolean framed = false;
        if (tb != null && tb.width > 0 && tb.height > 0) {
            final int ts = tileLayer.getTileSize();
            float worldL = tb.x * ts;
            float worldT = tb.y * ts;
            float worldW = tb.width * ts;
            float worldH = tb.height * ts;

            float pad = ts;
            worldL -= pad; worldT -= pad;
            worldW += 2 * pad; worldH += 2 * pad;

            float cx = worldL + worldW * 0.5f;
            float cy = worldT + worldH * 0.5f;

            float zoomX = s / worldW;
            float zoomY = s / worldH;
            float zoom = Math.max(0.0001f, Math.min(zoomX, zoomY) * 0.98f);

            cam.setPosition(cx, cy);
            cam.setZoom(zoom);
            framed = true;
        }

        if (!framed) {
            float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
            float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;

            for (CoreRenderable2D r : elements) {
                if (r == null) continue;
                try {
                    float x = r.getX();
                    float y = r.getY();
                    int w = r.getWidth();
                    int h = r.getHeight();
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x + w);
                    maxY = Math.max(maxY, y + h);
                } catch (Throwable ignored) {}
            }

            if (minX < maxX && minY < maxY) {
                float worldL = minX, worldT = minY;
                float worldW = maxX - minX, worldH = maxY - minY;
                float pad = Math.max(1f, Math.max(worldW, worldH) * 0.05f);

                worldL -= pad; worldT -= pad;
                worldW += 2 * pad; worldH += 2 * pad;

                float cx = worldL + worldW * 0.5f;
                float cy = worldT + worldH * 0.5f;

                float zoomX = s / worldW;
                float zoomY = s / worldH;
                float zoom = Math.max(0.0001f, Math.min(zoomX, zoomY) * 0.98f);

                cam.setPosition(cx, cy);
                cam.setZoom(zoom);
                framed = true;
            }
        }

        if (!framed) {
            cam.setPosition(0f, 0f);
            cam.setZoom(1.0f);
        }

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
    @Override public List<CoreRenderable2D> getElements() { return Collections.unmodifiableList(elements); }
    @Override public boolean isSystemLayer() { return false; }

    @Override
    public CoreLayerContract duplicate(String newName) {
        CoreLayer copy = new CoreLayer(newName != null ? newName : name, backgroundARGB);
        copy.visible = this.visible;
        copy.opacity = this.opacity;
        copy.locked = this.locked;

        for (var e : tileLayer.getAllTiles().entrySet()) {
            CoreTileLayer.TileCoord p = e.getKey();
            copy.tileLayer.setTile(p.x, p.y, e.getValue());
        }

        for (CoreRenderable2D r : elements) {
            if (r != null) copy.elements.add(r.clone());
        }

        copy.thumbDirty = true;
        return copy;
    }

    @Override public float getOpacity() { return opacity; }

    @Override
    public void setOpacity(float a) {
        float clamped = Math.max(0f, Math.min(a, 1f));
        if (clamped != this.opacity) {
            this.opacity = clamped;
            markThumbnailDirty();
        }
    }

    @Override public boolean isLocked() { return locked; }
    @Override public void setLocked(boolean locked) { this.locked = locked; }

    public void setName(String newName) {
        if (newName == null) return;
        String n = newName.trim();
        if (!n.isEmpty() && !n.equals(this.name)) {
            this.name = n;
            markThumbnailDirty();
        }
    }

    public int getBackgroundARGB() { return backgroundARGB; }

    public void setBackgroundARGB(int argb) {
        this.backgroundARGB = argb;
        markThumbnailDirty();
    }

    public CoreTileLayer getTileLayer() { return tileLayer; }

    public void addRenderable(CoreRenderable2D r) {
        if (r != null) {
            elements.add(r);
            markThumbnailDirty();
        }
    }

    public void removeRenderable(CoreRenderable2D r) {
        if (elements.remove(r)) markThumbnailDirty();
    }

    public void clearRenderables() {
        if (!elements.isEmpty()) {
            elements.clear();
            markThumbnailDirty();
        }
    }

    // === Required by CoreLayerContract ===

    @Override
    public void addElement(CoreRenderable2D element) {
        addRenderable(element);
    }

    @Override
    public void removeElement(CoreRenderable2D element) {
        removeRenderable(element);
    }

    @Override
    public void clearElements() {
        clearRenderables();
    }
}
