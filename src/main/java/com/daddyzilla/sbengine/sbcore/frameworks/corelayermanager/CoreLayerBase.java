package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Universal layer contract used by SBAccess. All layer types implement this.
 * This base class provides default behavior and convenience for internal engine layers.
 */
public abstract class CoreLayerBase implements CoreLayerContract {

    protected String name;
    protected boolean visible = true;
    protected boolean locked = false;
    protected float opacity = 1.0f;
    protected boolean systemLayer = false;
    protected boolean thumbnailDirty = true;

    protected final List<CoreRenderable2D> elements = new ArrayList<>();

    public CoreLayerBase(String name) {
        this.name = name;
    }

    // --- Identity ---
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = name; }

    // --- Visibility ---
    @Override public boolean isVisible() { return visible; }
    @Override public void setVisible(boolean visible) { this.visible = visible; }

    // --- Locking ---
    @Override public boolean isLocked() { return locked; }
    @Override public void setLocked(boolean locked) { this.locked = locked; }

    // --- Opacity ---
    @Override public float getOpacity() { return opacity; }
    @Override public void setOpacity(float opacity) {
        this.opacity = Math.max(0f, Math.min(1f, opacity));
    }

    // --- System Flag ---
    @Override public boolean isSystemLayer() { return systemLayer; }
    public void setSystemLayer(boolean isSystem) { this.systemLayer = isSystem; }

    // --- Elements ---
    @Override public List<CoreRenderable2D> getElements() {
        return Collections.unmodifiableList(elements);
    }
    @Override public void addElement(CoreRenderable2D obj) {
        if (obj != null) elements.add(obj);
    }
    @Override public void removeElement(CoreRenderable2D obj) {
        elements.remove(obj);
    }
    @Override public void clearElements() {
        elements.clear();
    }

    // --- Rendering ---
    @Override public void renderRaw(SBGraphics2D g, CoreCameraContract camera) {
        for (CoreRenderable2D obj : elements) {
            if (obj != null) obj.render(g, camera);
        }
    }

    // --- Thumbnail ---
    @Override public boolean isThumbnailDirty() { return thumbnailDirty; }
    @Override public void markThumbnailDirty() { this.thumbnailDirty = true; }
    @Override public void clearThumbnailDirty() { this.thumbnailDirty = false; }
    @Override public SBRawImage generateThumbnailRaw(int size) {
        SBRawImage thumb = new SBRawImage(size, size);
        SBGraphics2D g = new SBGraphics2D(thumb);
        CoreCameraContract cam = new CoreCameraStub(0, 0, 1.0f, size, size);
        renderRaw(g, cam);
        return thumb;
    }

    // --- Clone/Duplicate ---
    @Override public abstract CoreLayerContract duplicate(String newName);

    // --- Bounds ---
    @Override public int getX() { return 0; }
    @Override public int getY() { return 0; }
    @Override public int getWidth() { return 0; }
    @Override public int getHeight() { return 0; }

    // --- Meta ---
    @Override public String getTypeName() { return getClass().getSimpleName(); }
    @Override public String getDebugString() { return getName() + " (" + getTypeName() + ")"; }

    // --- Stub Camera for Thumbnails ---
    private static class CoreCameraStub implements CoreCameraContract {
        private float x, y, zoom, w, h;
        public CoreCameraStub(float x, float y, float zoom, float w, float h) {
            this.x = x; this.y = y; this.zoom = zoom; this.w = w; this.h = h;
        }
        public float getX() { return x; }
        public float getY() { return y; }
        public float getZoom() { return zoom; }
        public float getViewportWidth() { return w; }
        public float getViewportHeight() { return h; }
        public void setPosition(float x, float y) { this.x = x; this.y = y; }
        public void setZoom(float zoom) { this.zoom = zoom; }
        public void setViewportSize(float w, float h) { this.w = w; this.h = h; }
        public void translate(float dx, float dy) { this.x += dx; this.y += dy; }
    }
}
