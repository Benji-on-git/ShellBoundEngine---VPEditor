package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only representation of a player command (e.g. start/stop sneaking).
 */
public class PlayerCommandPacket implements JavaPacket {

    private int entityId;
    private int commandId; // 0 = start sneak, 1 = stop sneak, etc.

    public PlayerCommandPacket() {}

    public PlayerCommandPacket(int entityId, int commandId) {
        this.entityId = entityId;
        this.commandId = commandId;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public int getCommandId() {
        return commandId;
    }

    public void setCommandId(int commandId) {
        this.commandId = commandId;
    }
}
