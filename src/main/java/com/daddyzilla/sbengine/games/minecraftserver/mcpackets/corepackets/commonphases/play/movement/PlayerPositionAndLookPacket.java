package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only packet for Player Position and Look (Server → Client).
 * Used to teleport and rotate the client.
 */
public class PlayerPositionAndLookPacket implements JavaPacket {

    private double x, y, z;
    private float yaw, pitch;
    private byte flags = 0x00; // Bitfield: relative position flags (e.g. X=0x01, Y=0x02)
    private int teleportId = 1;
    private boolean dismountVehicle = false;

    public PlayerPositionAndLookPacket() {}

    public PlayerPositionAndLookPacket(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    // === Getters & Setters ===

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    public float getYaw() { return yaw; }
    public void setYaw(float yaw) { this.yaw = yaw; }

    public float getPitch() { return pitch; }
    public void setPitch(float pitch) { this.pitch = pitch; }

    public byte getFlags() { return flags; }
    public void setFlags(byte flags) { this.flags = flags; }

    public int getTeleportId() { return teleportId; }
    public void setTeleportId(int teleportId) { this.teleportId = teleportId; }

    public boolean isDismountVehicle() { return dismountVehicle; }
    public void setDismountVehicle(boolean dismountVehicle) { this.dismountVehicle = dismountVehicle; }
}
