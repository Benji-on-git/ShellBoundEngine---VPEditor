package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBBlockPosTypeData {
    private final int x;
    private final int y;
    private final int z;

    public SBBlockPosTypeData(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }
}
