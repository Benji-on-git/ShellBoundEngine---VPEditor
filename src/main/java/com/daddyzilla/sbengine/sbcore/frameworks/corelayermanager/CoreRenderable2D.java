package com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

/**
 * A renderable object drawn in world space using SBEngine's native 2D context.
 * getBounds() must return world-space bounds (snapshot/immutable preferred).
 */
public interface CoreRenderable2D extends Cloneable {

    /**
     * Render this object using SBEngine's native 2D graphics API.
     */
    void render(SBGraphics2D g, CoreCameraContract camera);

    /**
     * Returns the bounding rectangle in world coordinates.
     */
    IntRect2D getBounds();

    default float getX() { return getBounds().x; }

    default float getY() { return getBounds().y; }

    default int getWidth() { return getBounds().width; }

    default int getHeight() { return getBounds().height; }

    default boolean intersects(IntRect2D worldRect) {
        return getBounds().intersects(worldRect);
    }

    default boolean contains(int worldX, int worldY) {
        return getBounds().contains(worldX, worldY);
    }

    CoreRenderable2D clone();
}
