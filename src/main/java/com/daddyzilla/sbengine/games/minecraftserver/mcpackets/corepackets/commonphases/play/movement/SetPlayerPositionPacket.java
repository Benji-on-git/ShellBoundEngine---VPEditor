package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for setting player position (server → client).
 */
public class SetPlayerPositionPacket implements JavaPacket {

    private double x;
    private double y;
    private double z;
    private boolean onGround;

    public SetPlayerPositionPacket() {}

    public SetPlayerPositionPacket(double x, double y, double z, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.onGround = onGround;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    public boolean isOnGround() { return onGround; }
    public void setOnGround(boolean onGround) { this.onGround = onGround; }
}
