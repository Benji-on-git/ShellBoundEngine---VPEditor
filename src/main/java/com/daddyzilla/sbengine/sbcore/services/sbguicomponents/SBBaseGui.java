package com.daddyzilla.sbengine.sbcore.services.sbguicomponents;

import java.util.UUID;

/**
 * Abstract base class for all GUIs in the SBCore GUI system.
 * Provides basic lifecycle methods and an interface for handling GUI events.
 */
public abstract class SBBaseGui {

    protected final String title;
    protected final int size;
    protected final Object[] inventoryItems; // Internal representation of GUI slots

    public SBBaseGui(String title, int size) {
        this.title = title;
        this.size = size;
        this.inventoryItems = new Object[size];
    }

    /**
     * Sets an item in the specified inventory slot.
     *
     * @param slot The slot index (zero-based)
     * @param item The item object to place (engine-specific type)
     */
    public void setItem(int slot, Object item) {
        if (slot < 0 || slot >= size) return;
        inventoryItems[slot] = item;
        // Optionally, update live GUI if it is already open for the player
    }

    /**
     * Gets the item in the specified inventory slot.
     *
     * @param slot The slot index (zero-based)
     * @return The item object or null if empty or out of range
     */
    public Object getItem(int slot) {
        if (slot < 0 || slot >= size) return null;
        return inventoryItems[slot];
    }

    /**
     * Opens this GUI for the specified player.
     * Concrete subclasses must implement the actual GUI display logic.
     *
     * @param playerId The UUID of the player to open the GUI for.
     */
    public abstract void open(UUID playerId);

    /**
     * Closes this GUI for the specified player.
     * Subclasses can override to handle cleanup if needed.
     *
     * @param playerId The UUID of the player to close the GUI for.
     */
    public void close(UUID playerId) {
        // Default no-op
    }

    /**
     * Handles a click event inside this GUI.
     * Subclasses should override to handle specific slot clicks.
     *
     * @param playerId The UUID of the player who clicked.
     * @param slotIndex The inventory slot index clicked.
     * @param clickType The type of click (left, right, shift, etc.)
     */
    public void onClick(UUID playerId, int slotIndex, ClickType clickType) {
        // Default no-op
    }

    /**
     * Handles an inventory close event.
     *
     * @param playerId The UUID of the player who closed the GUI.
     */
    public void onClose(UUID playerId) {
        // Default no-op
    }

    public String getTitle() {
        return title;
    }

    public int getSize() {
        return size;
    }

    /**
     * Enum for click types - you can expand as needed.
     */
    public enum ClickType {
        LEFT_CLICK,
        RIGHT_CLICK,
        SHIFT_LEFT_CLICK,
        SHIFT_RIGHT_CLICK
        // Add more as needed
    }
}
