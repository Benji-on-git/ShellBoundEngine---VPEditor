/**
 * ============================================================
 *  SBEngine – WorldSpaceUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides geometry and framing helpers in world-space,
 *  independent of camera projection. Used to compute bounds,
 *  centers, and zoom levels for fitting content to the viewport.
 *
 *  Features
 *  --------
 *  • {@link #computeBoundsFromRenderables(List)}  
 *    - Iterates over a list of {@code CoreRenderable2D} objects.  
 *    - Computes min/max extents from their x,y,width,height.  
 *    - Returns {@link IntRect2D} bounding box in world units.  
 *    - Returns empty if no valid extents found.  
 *
 *  • {@link #computeFramingZoom(int, float, float, float)}  
 *    - Calculates a zoom factor that frames a world rectangle
 *      (width × height) inside a given screen dimension.  
 *    - Applies optional padding on all sides.  
 *    - Returns a zoom clamped to >= 0.0001.  
 *
 *  • {@link #computeCenter(float, float, float, float)}  
 *    - Computes the center point (cx,cy) of a rectangle.  
 *    - Returns float[2] with { centerX, centerY }.  
 *
 *  Usage
 *  -----
 *    IntRect2D bounds = WorldSpaceUtils.computeBoundsFromRenderables(layers);
 *    float zoom = WorldSpaceUtils.computeFramingZoom(screenW, worldW, worldH, 16f);
 *    float[] center = WorldSpaceUtils.computeCenter(x, y, w, h);
 *
 *  Rationale
 *  ---------
 *  Centralizes world-space math that is not tied to the camera’s
 *  screen projection. This allows layer managers, editors, and
 *  thumbnails to share consistent logic for fitting and centering
 *  content.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corelayermanager.CoreRenderable2D;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgeometry.IntRect2D;

import java.util.List;

public final class WorldSpaceUtils {
    private WorldSpaceUtils(){}

    public static IntRect2D computeBoundsFromRenderables(List<CoreRenderable2D> rs){
        float minX=Float.POSITIVE_INFINITY, minY=Float.POSITIVE_INFINITY;
        float maxX=Float.NEGATIVE_INFINITY, maxY=Float.NEGATIVE_INFINITY;
        for (CoreRenderable2D r: rs){
            if (r==null) continue;
            try{
                float x=r.getX(), y=r.getY();
                int w=r.getWidth(), h=r.getHeight();
                minX=Math.min(minX,x); minY=Math.min(minY,y);
                maxX=Math.max(maxX,x+w); maxY=Math.max(maxY,y+h);
            }catch(Throwable ignored){}
        }
        if (minX<maxX && minY<maxY){
            return IntRect2D.of((int)minX,(int)minY,(int)(maxX-minX),(int)(maxY-minY));
        }
        return IntRect2D.empty();
    }

    public static float computeFramingZoom(int screenSize,float ww,float wh,float pad){
        float zx = screenSize / (ww + pad*2f);
        float zy = screenSize / (wh + pad*2f);
        return Math.max(0.0001f, Math.min(zx, zy) * 0.98f);
    }

    public static float[] computeCenter(float l,float t,float w,float h){
        return new float[]{ l + w/2f, t + h/2f };
    }
}
