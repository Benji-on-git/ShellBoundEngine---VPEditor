package com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state;

/** Multiplicative tint + opacity (0..1). */
public final class Tint {
    public final float r, g, b, a;
    public Tint(float r, float g, float b, float a) {
        this.r = r; this.g = g; this.b = b; this.a = a;
    }
    public static Tint white() { return new Tint(1f,1f,1f,1f); }
}
