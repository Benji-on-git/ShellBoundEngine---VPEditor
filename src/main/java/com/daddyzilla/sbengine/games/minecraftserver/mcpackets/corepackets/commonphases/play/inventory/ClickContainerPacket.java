package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;

public class ClickContainerPacket implements JavaPacket {  // <-- Implement JavaPacket
    private byte windowId;
    private int stateId;
    private int slot;
    private byte button;
    private int mode;
    private short actionNumber;

    private NBTTagInterface itemNBT; // <-- Add this field

    public byte getWindowId() {
        return windowId;
    }

    public void setWindowId(byte windowId) {
        this.windowId = windowId;
    }

    public int getStateId() {
        return stateId;
    }

    public void setStateId(int stateId) {
        this.stateId = stateId;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public byte getButton() {
        return button;
    }

    public void setButton(byte button) {
        this.button = button;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public short getActionNumber() {
        return actionNumber;
    }

    public void setActionNumber(short actionNumber) {
        this.actionNumber = actionNumber;
    }

    // Getter and setter for NBT tag
    public NBTTagInterface getItemNBT() {
        return itemNBT;
    }

    public void setItemNBT(NBTTagInterface itemNBT) {
        this.itemNBT = itemNBT;
    }
}
