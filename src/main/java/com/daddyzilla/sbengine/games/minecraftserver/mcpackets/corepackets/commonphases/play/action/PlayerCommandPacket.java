package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class PlayerCommandPacket implements JavaPacket {
    private String entityId;
    private String command;

    public PlayerCommandPacket() {}

    public PlayerCommandPacket(String entityId, String command) {
        this.entityId = entityId;
        this.command = command;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }
}
