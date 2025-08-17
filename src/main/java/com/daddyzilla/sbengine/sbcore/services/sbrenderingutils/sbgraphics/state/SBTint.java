package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.state;

/** Multiplicative tint + opacity (0..1). */
public final class SBTint {
    public final float r, g, b, a;
    public SBTint(float r, float g, float b, float a) {
        this.r = r; this.g = g; this.b = b; this.a = a;
    }
    public static SBTint white() { return new SBTint(1f,1f,1f,1f); }
}
