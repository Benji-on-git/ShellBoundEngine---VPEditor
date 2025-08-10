package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

import java.util.UUID;

/**
 * Core data-only movement packet shared by both Java and Bedrock.
 */
public class MovePlayerPacket extends PlayerMovementPacket {

    private UUID playerId;
    private double x, y, z;
    private float yaw, pitch;
    private byte mode = 0; // Optional (e.g., Bedrock movement mode)

    public MovePlayerPacket() {
        super();
    }

    public MovePlayerPacket(UUID playerId, double x, double y, double z, float yaw, float pitch, boolean onGround) {
        super(onGround);
        this.playerId = playerId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }

    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }

    public byte getMode() { return mode; }
    public void setMode(byte mode) { this.mode = mode; }
}
