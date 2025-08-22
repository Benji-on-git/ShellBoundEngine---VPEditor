/**
 * ============================================================
 *  SBEngine – CameraUtils
 * ============================================================
 *  Layer: Helpers / CoreUtils
 *
 *  Purpose
 *  -------
 *  Provides static utility methods for working with cameras via
 *  {@link CoreCameraContract}. Encapsulates common operations
 *  such as clamping zoom, applying safe zoom bounds, and setting
 *  a centered viewport in a single call.
 *
 *  What it defines
 *  ---------------
 *  • {@link #clampZoom(CoreCameraContract, float, float)}  
 *    Forces the camera’s zoom to stay within the specified min/max.
 *
 *  • {@link #safeZoom(float, float, float)}  
 *    Returns a zoom value clamped to the given bounds without
 *    modifying the camera.
 *
 *  • {@link #setCenteredViewport(CoreCameraContract, float, float, float, float, float)}  
 *    Sets camera position, zoom, and viewport size in one call.
 *
 *  Usage
 *  -----
 *    CameraUtils.clampZoom(cam, 0.1f, 10f);
 *    float z = CameraUtils.safeZoom(cam.getZoom(), 0.1f, 10f);
 *    CameraUtils.setCenteredViewport(cam, 0f, 0f, 1f, 1920f, 1080f);
 *
 *  Rationale
 *  ---------
 *  Keeps common camera math and state adjustments centralized,
 *  avoiding code duplication in controllers, facades, and layers.
 *  Maintains clean separation between reusable utilities (helpers)
 *  and higher-level logic (controllers, facades).
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.helpers.coreutils;

import com.daddyzilla.sbengine.sbcore.frameworks.corecameramanager.CoreCameraContract;

public final class CameraUtils {
    private CameraUtils(){}

    public static void clampZoom(CoreCameraContract cam,float minZ,float maxZ){
        float z=cam.getZoom();
        if (z<minZ) cam.setZoom(minZ);
        if (z>maxZ) cam.setZoom(maxZ);
    }
    public static float safeZoom(float z,float minZ,float maxZ){
        return Math.max(minZ, Math.min(z, maxZ));
    }
    public static void setCenteredViewport(CoreCameraContract cam,float cx,float cy,float z,float w,float h){
        cam.setPosition(cx,cy); cam.setZoom(z); cam.setViewportSize(w,h);
    }
}
