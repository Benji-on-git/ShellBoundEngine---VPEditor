package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
/**
 * Represents a player's look direction and ground status.
 * Used in both Java and Bedrock protocols.
 */
public class PlayerLookPacket implements JavaPacket {

    private float yaw, pitch;
    private boolean onGround;

    public PlayerLookPacket() {}

    public PlayerLookPacket(float yaw, float pitch, boolean onGround) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
