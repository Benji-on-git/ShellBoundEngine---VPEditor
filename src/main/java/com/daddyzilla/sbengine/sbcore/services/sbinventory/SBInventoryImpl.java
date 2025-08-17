package com.daddyzilla.sbengine.sbcore.services.sbinventory;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry.JavaPacketBuilder;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBNetworkManager;

/**
 * Concrete implementation of SBInventory with vanilla-compatible packet-based GUI.
 */
public class SBInventoryImpl implements SBInventory {

    private final SBItem[] items;
    private final int size;
    private final String title;

    private byte windowId;
    private boolean isOpen = false;
    private UUID currentplayerId;

    private static SBNetworkManager networkManager; // Set by your engine bootstrap

    public SBInventoryImpl(int size, String title) {
        this.size = size;
        this.title = title;
        this.items = new SBItem[size];
    }

    public static void setNetworkManager(SBNetworkManager manager) {
        networkManager = manager;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public SBItem getItem(int slot) {
        if (slot < 0 || slot >= size) return null;
        return items[slot];
    }

    @Override
    public void setItem(int slot, SBItem item) {
        if (slot < 0 || slot >= size) return;
        items[slot] = item;
        if (isOpen) {
            sendSetSlotPacket(slot, item);
        }
    }

    @Override
    public void open(UUID playerId) {
        if (networkManager == null) throw new IllegalStateException("NetworkManager not set");

        this.currentplayerId = playerId;

        windowId = com.daddyzilla.sbengine.sbcore.services.sbguicomponents.WindowManager.getNextWindowId(playerId);

        String jsonTitle = "{\"text\":\"" + title + "\"}"; // Basic JSON chat component

        byte[] openWindowPacket = JavaPacketBuilder.buildOpenWindowPacket(windowId, "minecraft:chest", jsonTitle);
        networkManager.sendPacket(playerId, openWindowPacket);

        java.util.List<SBItem> itemList = java.util.Arrays.asList(items);
        byte[] windowItemsPacket = JavaPacketBuilder.buildWindowItemsPacket(windowId, itemList);
        networkManager.sendPacket(playerId, windowItemsPacket);

        isOpen = true;
    }

    @Override
    public void close(UUID playerId) {
        if (networkManager == null) throw new IllegalStateException("NetworkManager not set");

        if (!playerId.equals(currentplayerId)) {
            // Ignore close requests from other players
            return;
        }

        byte[] closeWindowPacket = JavaPacketBuilder.buildCloseWindowPacket(windowId);
        networkManager.sendPacket(playerId, closeWindowPacket);

        isOpen = false;
        currentplayerId = null;
        com.daddyzilla.sbengine.sbcore.services.sbguicomponents.WindowManager.clearWindowId(playerId);
    }

    private void sendSetSlotPacket(int slot, SBItem item) {
        if (networkManager == null) throw new IllegalStateException("NetworkManager not set");
        if (!isOpen || currentplayerId == null) return;

        JavaPacketBuilder builder = new JavaPacketBuilder(32);
        builder.writeVarInt(0x2D) // Packet ID for SetSlot (Minecraft 1.16+)
               .writeByte(windowId)
               .writeShort(slot)
               .writeItem(item);

        byte[] packet = builder.build();
        networkManager.sendPacket(currentplayerId, packet);
    }
}
