/**
 * ============================================================
 *  SBEngine – StatelessFacadeImpl
 * ============================================================
 *  Layer: Frameworks / CoreKits
 *
 *  Purpose
 *  -------
 *  Concrete implementation of {@link StatelessFacade}. Delegates
 *  core world/screen math and zoom calculations to utility classes
 *  in {@code sbcore.helpers.coreutils}, exposing them through the
 *  lightweight facade contract for access via
 *  {@link com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager}.
 *
 *  What it implements
 *  ------------------
 *  • {@link #worldToScreenF(float, float, CoreCameraContract, int, int)}  
 *    → delegates to {@link WorldScreenUtils#worldToScreenF}.
 *
 *  • {@link #screenToWorld(int, int, CoreCameraContract, int, int)}  
 *    → delegates to {@link WorldScreenUtils#screenToWorld}.
 *
 *  • {@link #computeFramingZoom(int, float, float, float)}  
 *    → delegates to {@link WorldSpaceUtils#computeFramingZoom}.
 *
 *  • {@link #worldRectToScreenRect(IntRect2D, CoreCameraContract, int, int)}  
 *    → delegates to {@link WorldScreenUtils#worldRectToScreenRect}.
 *
 *  Usage
 *  -----
 *  This class is installed during bootstrap by
 *  {@code StatelessKit.install(accessManager)}. After installation,
 *  modules and scripts can resolve and use it:
 *
 *    StatelessFacade sf = accessManager.resolve(StatelessFacade.class);
 *    StatelessFacade.PointF pt = sf.worldToScreenF(wx, wy, cam, sw, sh);
 *
 *  Rationale
 *  ---------
 *  Keeps stateless geometric and projection helpers centralized
 *  and accessible via a stable contract, while isolating the
 *  actual math inside core utility classes. This separation
 *  allows easy testing, swapping, or extension without breaking
 *  consumers of the facade.
 * ============================================================
 */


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
