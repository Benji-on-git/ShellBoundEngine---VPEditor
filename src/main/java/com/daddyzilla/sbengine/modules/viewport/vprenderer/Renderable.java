package com.daddyzilla.sbengine.modules.viewport.vprenderer;

import com.daddyzilla.sbengine.modules.viewport.vpcamera.Camera;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * A renderable object drawn in world space using SBEngine's native 2D context.
 * getBounds() must return world-space bounds (snapshot/immutable preferred).
 */
public interface Renderable extends Cloneable {

    /**
     * Render this object using SBEngine's native 2D graphics API.
     */
    void render(SBGraphics2D g, Camera camera);

    /**
     * Returns the bounding rectangle in world coordinates.
     * Used for culling, picking, and thumbnail generation.
     * Should represent the minimal axis-aligned rectangle that contains the renderable.
     */
    IntRect2D getBounds();

    /**
     * Convenience: world X position (left edge).
     */
    default float getX() {
        return getBounds().x;
    }

    /**
     * Convenience: world Y position (top edge).
     */
    default float getY() {
        return getBounds().y;
    }

    /**
     * Convenience: width in world units.
     */
    default int getWidth() {
        return getBounds().width;
    }

    /**
     * Convenience: height in world units.
     */
    default int getHeight() {
        return getBounds().height;
    }

    /**
     * Fast AABB test: does this intersect a given world-space rect?
     */
    default boolean intersects(IntRect2D worldRect) {
        return getBounds().intersects(worldRect);
    }

    /**
     * Point hit-test in world space.
     */
    default boolean contains(int worldX, int worldY) {
        return getBounds().contains(worldX, worldY);
    }

    Renderable clone();
}
