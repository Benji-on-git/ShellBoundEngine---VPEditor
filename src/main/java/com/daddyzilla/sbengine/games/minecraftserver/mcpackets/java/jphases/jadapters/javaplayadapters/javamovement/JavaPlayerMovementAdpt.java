package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.PlayerMovementPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Abstract base adapter for all movement packets.
 */
public abstract class JavaPlayerMovementAdpt extends JavaPacketAdapter<PlayerMovementPacket> {

    public JavaPlayerMovementAdpt(PlayerMovementPacket packet) {
        super(packet);
    }

    public boolean isOnGround() {
        return core.isOnGround();
    }

    public void setOnGround(boolean onGround) {
        core.setOnGround(onGround);
    }

    public String describeMovement() {
        return "[Movement] onGround=" + core.isOnGround();
    }
        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
