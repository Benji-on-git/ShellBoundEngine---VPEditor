package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;

public final class WorldScreenUtils {
    private WorldScreenUtils(){}

    public static FrameworkUtils.PointI worldToScreen(float wx,float wy, CoreCameraContract cam,int sw,int sh){
        float sx = (wx - cam.getX()) * cam.getZoom() + sw * 0.5f;
        float sy = (wy - cam.getY()) * cam.getZoom() + sh * 0.5f;
        return new FrameworkUtils.PointI(Math.round(sx), Math.round(sy));
    }

    public static FrameworkUtils.PointF screenToWorld(int sx,int sy, CoreCameraContract cam,int sw,int sh){
        float wx = (sx - sw * 0.5f) / cam.getZoom() + cam.getX();
        float wy = (sy - sh * 0.5f) / cam.getZoom() + cam.getY();
        return new FrameworkUtils.PointF(wx, wy);
    }

    public static FrameworkUtils.PointF screenToWorld(CoreCameraContract cam,int sx,int sy){
        return screenToWorld(sx, sy, cam, (int)cam.getViewportWidth(), (int)cam.getViewportHeight());
    }

    public static FrameworkUtils.PointI getScreenOffsetForWorldPoint(CoreCameraContract cam,float dx,float dy){
        int px = Math.round(dx * cam.getZoom());
        int py = Math.round(dy * cam.getZoom());
        return new FrameworkUtils.PointI(px, py);
    }

    public static IntRect2D worldRectToScreenRect(IntRect2D worldRect, CoreCameraContract cam,int sw,int sh){
        if (worldRect == null || worldRect.isEmpty()) return IntRect2D.empty();
        float z = cam.getZoom();
        int sx = Math.round((worldRect.x - cam.getX()) * z + sw * 0.5f);
        int sy = Math.round((worldRect.y - cam.getY()) * z + sh * 0.5f);
        int w  = Math.round(worldRect.width * z);
        int h  = Math.round(worldRect.height * z);
        return IntRect2D.of(sx, sy, w, h);
    }

    public static FrameworkUtils.PointF worldToScreenF(float wx,float wy, CoreCameraContract cam,int sw,int sh){
        float sx = (wx - cam.getX()) * cam.getZoom() + sw * 0.5f;
        float sy = (wy - cam.getY()) * cam.getZoom() + sh * 0.5f;
        return new FrameworkUtils.PointF(sx, sy);
    }

    public static FrameworkUtils.PointF worldToScreenF(float wx,float wy, CoreCameraContract cam){
        return worldToScreenF(wx, wy, cam, (int)cam.getViewportWidth(), (int)cam.getViewportHeight());
    }
}
