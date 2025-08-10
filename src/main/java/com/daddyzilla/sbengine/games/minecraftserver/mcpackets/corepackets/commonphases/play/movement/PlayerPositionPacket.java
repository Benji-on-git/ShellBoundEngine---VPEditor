package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

/**
 * Data-only packet representing player position (client → server).
 */
public class PlayerPositionPacket extends PlayerMovementPacket {

    private double x, y, z;

    public PlayerPositionPacket() {}

    public PlayerPositionPacket(double x, double y, double z, boolean onGround) {
        super(onGround);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }
}
