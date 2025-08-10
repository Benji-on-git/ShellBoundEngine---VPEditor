package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CloseContainerPacket implements JavaPacket {
    private int windowId;

    public int getWindowId() {
        return windowId;
    }

    public void setWindowId(int windowId) {
        this.windowId = windowId;
    }
}
