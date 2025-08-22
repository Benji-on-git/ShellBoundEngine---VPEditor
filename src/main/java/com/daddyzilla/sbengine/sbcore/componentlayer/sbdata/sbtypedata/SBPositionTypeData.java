/**
 * ===============================================================
 *  SBEngine - SBPositionTypeData
 * ===============================================================
 *  Layer: Component (Data) — SBType
 *
 *  Purpose
 *  -------
 *  • Immutable container for a 3D position (x, y, z).
 *  • Provides utility methods for encoding/decoding to a long
 *    (Minecraft-style packed position format).
 *  • Offers convenience math (e.g., distance calculation).
 *
 *  Responsibilities
 *  ----------------
 *  • Store raw coordinate data (x, y, z).
 *  • Encode to and decode from a compact long representation.
 *  • Provide basic spatial math operations.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBPositionTypeData pos = new SBPositionTypeData(10, 64, -5);
 *  long encoded = pos.encodeToLong();
 *  SBPositionTypeData decoded = SBPositionTypeData.decodeFromLong(encoded);
 *  double d = pos.distanceTo(decoded);
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • This is still a "data-first" class, but it includes minimal
 *    utility functions since these are tightly coupled with how
 *    positions are represented in-game.
 *  • Values are stored as doubles but truncated when encoded.
 * ===============================================================
 */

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
