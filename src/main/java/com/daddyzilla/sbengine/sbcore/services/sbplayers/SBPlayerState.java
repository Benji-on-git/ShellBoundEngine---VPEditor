package com.daddyzilla.sbengine.sbcore.services.sbplayers;

import java.util.UUID;

public class SBPlayerState {

    private final UUID uuid;
    private double x, y, z;
    private float yaw, pitch;
    private boolean onGround;
    private byte gamemode;
    private long lastUpdated;

    public SBPlayerState(UUID uuid) {
        this.uuid = uuid;
        this.lastUpdated = System.currentTimeMillis();
    }

    public UUID getUuid() {
        return uuid;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }

    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }

    public boolean isOnGround() { return onGround; }
    public byte getGamemode() { return gamemode; }

    public long getLastUpdated() { return lastUpdated; }

    public void updatePosition(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
        this.lastUpdated = System.currentTimeMillis();
    }

    public void updateRotation(float yaw, float pitch, boolean onGround) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
        this.lastUpdated = System.currentTimeMillis();
    }

    public void setGamemode(byte gamemode) {
        this.gamemode = gamemode;
    }
}
