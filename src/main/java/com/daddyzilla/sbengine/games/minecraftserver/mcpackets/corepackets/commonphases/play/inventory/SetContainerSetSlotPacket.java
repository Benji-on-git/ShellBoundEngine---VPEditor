package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for setting the held item slot (server → client).
 */
public class SetContainerSetSlotPacket implements JavaPacket {

    private int slot;

    public SetContainerSetSlotPacket() {}

    public SetContainerSetSlotPacket(int slot) {
        this.slot = slot;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }
}
