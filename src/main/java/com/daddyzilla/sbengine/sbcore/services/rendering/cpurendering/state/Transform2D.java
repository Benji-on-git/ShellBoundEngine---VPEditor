package com.daddyzilla.sbengine.sbcore.services.rendering.cpurendering.state;

/** Affine 2D transform (a b; c d; tx ty). */
public final class Transform2D {
    public final float a, b, c, d, tx, ty;
    public Transform2D(float a, float b, float c, float d, float tx, float ty) {
        this.a = a; this.b = b; this.c = c; this.d = d; this.tx = tx; this.ty = ty;
    }
    public static Transform2D identity() { return new Transform2D(1,0,0,1,0,0); }
}
