package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.graphics2d.SBGraphics2D;

import java.util.List;

/**
 * Universal layer contract used by SBAccess. All layer types implement this.
 * Exposed dynamically via SBAccess.getLayer(...) with method access mapping.
 */
public interface CoreLayerContract {

    // --- Identity ---
    String getName();
    void setName(String name); // Optional override

    // --- Visibility ---
    boolean isVisible();
    void setVisible(boolean visible);

    // --- Locking ---
    default boolean isLocked() { return false; }
    default void setLocked(boolean locked) { }

    // --- Opacity ---
    default float getOpacity() { return 1.0f; }
    default void setOpacity(float alpha) { }

    // --- System Layer Flag (hidden from UI) ---
    boolean isSystemLayer();

    // --- Elements (child objects) ---
    List<CoreRenderable2D> getElements();
    void addElement(CoreRenderable2D obj);      // Optional
    void removeElement(CoreRenderable2D obj);   // Optional
    void clearElements();                       // Optional

    // --- Rendering (main layer render) ---
    void renderRaw(SBGraphics2D g, CoreCameraContract camera);

    // --- Thumbnail ---
    RawImage generateThumbnailRaw(int size);
    boolean isThumbnailDirty();
    void markThumbnailDirty();
    void clearThumbnailDirty();

    // --- Duplicates & Cloning ---
    CoreLayerContract duplicate(String newName);

    // --- Layer Bounds (optional override if needed) ---
    default int getX() { return 0; }
    default int getY() { return 0; }
    default int getWidth() { return 0; }
    default int getHeight() { return 0; }

    // --- Debug / Meta ---
    default String getTypeName() { return getClass().getSimpleName(); }
    default String getDebugString() { return getName() + " (" + getTypeName() + ")"; }
}
