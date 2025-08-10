package com.daddyzilla.sbengine.games.minecraftserver.mcdata;

public class SBBlockPosition {
    private final int x;
    private final short y;
    private final int z;

    public SBBlockPosition(int x, short y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public short getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    @Override
    public String toString() {
        return "SBBlockPosition{x=" + x + ", y=" + y + ", z=" + z + '}';
    }

    // Optionally, add equals(), hashCode(), and helper methods if needed
}
