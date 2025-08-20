package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbcompositor.Renderable;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBRawImage;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

import java.util.List;

public interface CoreLayerContract {
    // ===== Required (existing) =====
    
    void renderRaw(SBGraphics2D g, CoreCameraContract camera);

    SBRawImage generateThumbnailRaw(int size);

    boolean isThumbnailDirty();
    void markThumbnailDirty();
    void clearThumbnailDirty();

    String getName();
    boolean isVisible();
    void setVisible(boolean v);

    List<Renderable> getElements();

    /** Return true to hide from the UI layer list (system layer). */
    boolean isSystemLayer();

    /** Create a copy of this layer (name can be overridden). */
    CoreLayerContract duplicate(String newName);

    // ===== New: Layer opacity (0..1) =====
    /** Overall compositing opacity. Pipeline should respect this when compositing onto the framebuffer. */
    default float getOpacity() { return 1.0f; }

    /** Clamp to [0,1]. Default no-op so old implementors don’t break. */
    default void setOpacity(float a) { /* optional override */ }

    // ===== New: Locking =====
    /** If true, tools should not modify this layer (hit-testing/editing disabled). */
    default boolean isLocked() { return false; }

    /** Default no-op so old implementors don’t break. */
    default void setLocked(boolean locked) { /* optional override */ }
}
