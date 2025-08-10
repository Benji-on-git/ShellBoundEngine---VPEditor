package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBItemStack;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet representing container contents update (server → client).
 */
public class SetContainerContentPacket implements JavaPacket {

    private int windowId;
    private List<SBItemStack> items;  // Assuming you have an ItemStack class for inventory items

    public SetContainerContentPacket() {}

    public SetContainerContentPacket(int windowId, List<SBItemStack> items) {
        this.windowId = windowId;
        this.items = items;
    }

    public int getWindowId() {
        return windowId;
    }

    public void setWindowId(int windowId) {
        this.windowId = windowId;
    }

    public List<SBItemStack> getItems() {
        return items;
    }

    public void setItems(List<SBItemStack> items) {
        this.items = items;
    }
}
