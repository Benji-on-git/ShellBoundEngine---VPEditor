package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet used by client to confirm teleportation.
 */
public class TeleportConfirmPacket implements JavaPacket {

    private int teleportId;

    public TeleportConfirmPacket() {}

    public TeleportConfirmPacket(int teleportId) {
        this.teleportId = teleportId;
    }

    public int getTeleportId() {
        return teleportId;
    }

    public void setTeleportId(int teleportId) {
        this.teleportId = teleportId;
    }
}
