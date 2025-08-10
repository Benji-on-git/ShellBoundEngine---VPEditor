package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only packet representing player spawn (server → client).
 */
public class SpawnPlayerPacket implements JavaPacket {

    private int entityId;
    private UUID playerId;
    private double x, y, z;
    private float yaw, pitch;

    public SpawnPlayerPacket() {}

    public SpawnPlayerPacket(int entityId, UUID playerId, double x, double y, double z, float yaw, float pitch) {
        this.entityId = entityId;
        this.playerId = playerId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public int getEntityId() { return entityId; }
    public void setEntityId(int entityId) { this.entityId = entityId; }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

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
}
