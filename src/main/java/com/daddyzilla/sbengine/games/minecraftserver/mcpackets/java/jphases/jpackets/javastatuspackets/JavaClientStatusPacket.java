package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Sent by client to indicate certain actions like respawn or requesting stats.
 * 
 * Common action IDs:
 * 0 = Respawn
 * 1 = Request Stats
 */
public class JavaClientStatusPacket implements JavaPacket {
    private final int actionId;

    public JavaClientStatusPacket(int actionId) {
        this.actionId = actionId;
    }

    public int getActionId() {
        return actionId;
    }
}
