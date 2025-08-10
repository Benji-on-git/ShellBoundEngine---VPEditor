package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate;

/** Multiplicative tint + opacity (0..1). */
public final class NEWSBTint {
    public final float r, g, b, a;
    public NEWSBTint(float r, float g, float b, float a) {
        this.r = r; this.g = g; this.b = b; this.a = a;
    }
    public static NEWSBTint white() { return new NEWSBTint(1f,1f,1f,1f); }
}
