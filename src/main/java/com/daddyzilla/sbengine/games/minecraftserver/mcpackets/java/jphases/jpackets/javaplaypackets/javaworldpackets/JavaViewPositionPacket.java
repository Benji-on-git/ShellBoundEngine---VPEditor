package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaViewPositionPacket implements JavaPacket {

    private int x, z;

    public JavaViewPositionPacket(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public JavaViewPositionPacket() {
        // For adapter to populate
    }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getZ() { return z; }
    public void setZ(int z) { this.z = z; }

    @Override
    public String toString() {
        return "JavaViewPositionPacket{x=" + x + ", z=" + z + '}';
    }
}
