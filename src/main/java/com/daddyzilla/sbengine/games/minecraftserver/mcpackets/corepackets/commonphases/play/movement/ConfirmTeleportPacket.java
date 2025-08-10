package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet sent by client to acknowledge teleportation.
 */
public class ConfirmTeleportPacket implements JavaPacket {

    private int teleportId;

    public ConfirmTeleportPacket() {}

    public ConfirmTeleportPacket(int teleportId) {
        this.teleportId = teleportId;
    }

    public int getTeleportId() {
        return teleportId;
    }

    public void setTeleportId(int teleportId) {
        this.teleportId = teleportId;
    }
}
