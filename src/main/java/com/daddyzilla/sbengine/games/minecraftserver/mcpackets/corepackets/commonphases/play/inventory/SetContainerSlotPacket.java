package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBItemStack;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for updating a single slot in a container (server → client).
 */
public class SetContainerSlotPacket implements JavaPacket {

    private int windowId;
    private int slot;
    private SBItemStack item; // Use your existing ItemStack class

    public SetContainerSlotPacket() {}

    public SetContainerSlotPacket(int windowId, int slot, SBItemStack item) {
        this.windowId = windowId;
        this.slot = slot;
        this.item = item;
    }

    public int getWindowId() {
        return windowId;
    }

    public void setWindowId(int windowId) {
        this.windowId = windowId;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public SBItemStack getItem() {
        return item;
    }

    public void setItem(SBItemStack item) {
        this.item = item;
    }
}
