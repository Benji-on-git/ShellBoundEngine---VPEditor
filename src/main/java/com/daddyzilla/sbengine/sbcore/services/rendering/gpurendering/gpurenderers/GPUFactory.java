package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers;

public final class GPUFactory {
    private GPUFactory() {}

    public static GPUBackend create() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return new com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.platform.windows.SBGPUBackendWindows();
        }
        // Fallback (can throw or return a no-op until other backends exist)
        throw new UnsupportedOperationException("No GPU backend for OS: " + os);
    }
}
