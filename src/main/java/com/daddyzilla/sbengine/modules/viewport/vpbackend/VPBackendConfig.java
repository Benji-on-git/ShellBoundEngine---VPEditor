package com.daddyzilla.sbengine.modules.viewport.vpbackend;

/** Tiny config reader for choosing backend at runtime. */
public final class VPBackendConfig {
    public enum Backend { SOFTWARE, GPU }

    private final Backend backend;

    public VPBackendConfig() {
        String v = System.getProperty("sbengine.viewport.backend", "software").trim().toLowerCase();
        this.backend = switch (v) {
            case "gpu", "native" -> Backend.GPU;
            default -> Backend.SOFTWARE;
        };
    }

    public Backend backend() { return backend; }
}
