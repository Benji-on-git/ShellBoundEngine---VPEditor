package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for notifying a held item slot change (hotbar).
 */
public class HeldItemChangePacket implements JavaPacket {

    private int slot; // Hotbar slot index

    public HeldItemChangePacket() {}

    public HeldItemChangePacket(int slot) {
        this.slot = slot;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }
}
