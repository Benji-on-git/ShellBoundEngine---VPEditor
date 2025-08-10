package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWstate;

/** Affine 2D transform (a b; c d; tx ty). */
public final class NEWSBTransform2D {
    public final float a, b, c, d, tx, ty;
    public NEWSBTransform2D(float a, float b, float c, float d, float tx, float ty) {
        this.a = a; this.b = b; this.c = c; this.d = d; this.tx = tx; this.ty = ty;
    }
    public static NEWSBTransform2D identity() { return new NEWSBTransform2D(1,0,0,1,0,0); }
}
