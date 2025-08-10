package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for closing a container window (server → client).
 */
public class SetContainerClosePacket implements JavaPacket {

    private int windowId;

    public SetContainerClosePacket() {}

    public SetContainerClosePacket(int windowId) {
        this.windowId = windowId;
    }

    public int getWindowId() {
        return windowId;
    }

    public void setWindowId(int windowId) {
        this.windowId = windowId;
    }
}
