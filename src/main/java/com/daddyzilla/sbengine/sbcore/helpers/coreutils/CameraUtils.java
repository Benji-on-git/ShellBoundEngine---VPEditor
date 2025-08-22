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
