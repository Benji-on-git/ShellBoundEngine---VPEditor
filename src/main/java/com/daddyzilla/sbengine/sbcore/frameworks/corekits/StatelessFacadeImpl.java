package com.daddyzilla.sbengine.sbcore.frameworks.corekits;

import com.daddyzilla.sbengine.sbcore.frameworks.coreinterfaces.StatelessFacade;
import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.WorldScreenUtils;
import com.daddyzilla.sbengine.sbcore.helpers.coreutils.WorldSpaceUtils;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;

public final class StatelessFacadeImpl implements StatelessFacade {
    @Override
    public StatelessFacade.PointF worldToScreenF(float wx, float wy, CoreCameraContract cam, int sw, int sh) {
        var p = WorldScreenUtils.worldToScreenF(wx, wy, cam, sw, sh);
        return new PointF(p.x, p.y);
    }

    @Override
    public StatelessFacade.PointF screenToWorld(int sx, int sy, CoreCameraContract cam, int sw, int sh) {
        var p = WorldScreenUtils.screenToWorld(sx, sy, cam, sw, sh);
        return new PointF(p.x, p.y);
    }

    @Override
    public float computeFramingZoom(int screenSize, float worldW, float worldH, float pad) {
        return WorldSpaceUtils.computeFramingZoom(screenSize, worldW, worldH, pad);
    }

    @Override
    public IntRect2D worldRectToScreenRect(IntRect2D r, CoreCameraContract cam, int sw, int sh) {
        return WorldScreenUtils.worldRectToScreenRect(r, cam, sw, sh);
    }
}
