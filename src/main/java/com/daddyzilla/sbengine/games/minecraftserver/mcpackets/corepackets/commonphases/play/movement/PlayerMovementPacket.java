package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Abstract base for all movement packets.
 * Contains only shared movement data (e.g., onGround state).
 * Protocol logic (e.g., serialization) belongs in adapters.
 */
public abstract class PlayerMovementPacket implements JavaPacket  {

    protected boolean onGround;

    public PlayerMovementPacket() {}

    public PlayerMovementPacket(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public String describeMovement() {
        return "[Movement] onGround=" + onGround;
    }
}
