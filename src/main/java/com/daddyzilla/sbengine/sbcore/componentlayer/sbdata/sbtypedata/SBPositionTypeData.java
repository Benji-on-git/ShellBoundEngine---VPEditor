package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata;

public class SBPositionTypeData {
    private final double x, y, z;

    public SBPositionTypeData(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }

    public long encodeToLong() {
        long lx = ((long) x) & 0x3FFFFFF;
        long ly = ((long) y) & 0xFFF;
        long lz = ((long) z) & 0x3FFFFFF;
        return (lx << 38) | (ly << 26) | lz;
    }

    public static SBPositionTypeData decodeFromLong(long val) {
        long x = val >> 38;
        long y = (val >> 26) & 0xFFF;
        long z = val & 0x3FFFFFF;
        return new SBPositionTypeData(x, y, z);
    }

    // 🔍 Add this method to support distance calculation
    public double distanceTo(SBPositionTypeData other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        double dz = this.z - other.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
