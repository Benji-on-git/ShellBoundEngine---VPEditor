package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for opening a container window (server → client).
 */
public class SetContainerOpenPacket implements JavaPacket {

    private int windowId;
    private String inventoryType; // e.g. "minecraft:chest"
    private String windowTitle;

    public SetContainerOpenPacket() {}

    public SetContainerOpenPacket(int windowId, String inventoryType, String windowTitle) {
        this.windowId = windowId;
        this.inventoryType = inventoryType;
        this.windowTitle = windowTitle;
    }

    public int getWindowId() {
        return windowId;
    }

    public void setWindowId(int windowId) {
        this.windowId = windowId;
    }

    public String getInventoryType() {
        return inventoryType;
    }

    public void setInventoryType(String inventoryType) {
        this.inventoryType = inventoryType;
    }

    public String getWindowTitle() {
        return windowTitle;
    }

    public void setWindowTitle(String windowTitle) {
        this.windowTitle = windowTitle;
    }
}
