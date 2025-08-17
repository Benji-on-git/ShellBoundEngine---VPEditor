package com.daddyzilla.sbengine.sbcore.services.sbgpu.gpurenderers;

public final class SBGPUFactory {
    private SBGPUFactory() {}
    public static SBGPUBackend createDefault(Object nativeWindowHandle) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return new com.daddyzilla.sbengine.sbcore.services.sbgpu.platform.windows.SBGPUBackendWindows((Long) nativeWindowHandle);
        }
        // TODO: mac -> Metal, linux -> OpenGL/Vulkan; for now:
        return new SBSoftwareBackend();
    }
}
