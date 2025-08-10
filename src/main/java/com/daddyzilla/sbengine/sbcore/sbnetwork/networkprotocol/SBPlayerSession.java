package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.util.UUID;

/**
 * Represents runtime state of a player.
 */
public class SBPlayerSession {

    private final UUID uuid;
    private double x, y, z;
    private float yaw, pitch;
    private boolean onGround;
    private byte gamemode;
    private int teleportId = 1;

    // Protocol phase tracking
    private SBProtocolState currentPhase;

    // Optional player info
    private String username;

    // Encryption and compression
    private boolean encrypted = false;
    private int compressionThreshold = -1;

    public SBPlayerSession(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setPosition(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setRotation(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public void setGamemode(byte gamemode) {
        this.gamemode = gamemode;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public boolean isOnGround() { return onGround; }
    public byte getGamemode() { return gamemode; }

    public int getAndIncrementTeleportId() {
        return teleportId++;
    }

    public void setPhase(SBProtocolState phase) {
        this.currentPhase = phase;
    }

    public SBProtocolState getPhase() {
        return currentPhase;
    }

    public void setEncrypted(boolean encrypted) {
        this.encrypted = encrypted;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public void setCompressionThreshold(int threshold) {
        this.compressionThreshold = threshold;
    }

    public int getCompressionThreshold() {
        return compressionThreshold;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
