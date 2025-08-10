package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBVectorTypeData {
    private final double x;
    private final double y;
    private final double z;

    public SBVectorTypeData(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }
}
