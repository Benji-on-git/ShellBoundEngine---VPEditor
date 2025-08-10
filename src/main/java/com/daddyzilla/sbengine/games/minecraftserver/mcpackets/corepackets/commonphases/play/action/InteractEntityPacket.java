package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for interacting with an entity (e.g. right-click).
 */
public class InteractEntityPacket implements JavaPacket {

    private int entityId;

    public InteractEntityPacket() {}

    public InteractEntityPacket(int entityId) {
        this.entityId = entityId;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }
}
