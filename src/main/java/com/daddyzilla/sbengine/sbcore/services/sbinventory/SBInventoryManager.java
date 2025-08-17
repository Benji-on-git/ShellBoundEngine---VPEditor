package com.daddyzilla.sbengine.sbcore.services.sbinventory;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class SBInventoryManager {

    // Maps player UUIDs to their currently open inventory (if any)
    private static final Map<UUID, SBInventory> playerInventories = new HashMap<>();

    /**
     * Returns the SBInventory instance for the given player.
     * Creates a new inventory if none exists.
     *
     * @param playerId Player's UUID
     * @return The player's inventory instance
     */
    public static SBInventory getPlayerInventory(UUID playerId) {
        return playerInventories.computeIfAbsent(playerId, uuid -> {
    Objects.requireNonNull(uuid); // Use parameter explicitly
    return createNewInventory();
});

    }

    /**
     * Creates a new SBInventory instance.
     * Customize the size and title as needed.
     *
     * @return A new inventory instance
     */
    private static SBInventory createNewInventory() {
        return new SBInventoryImpl(36, "Player Inventory");
    }

    /**
     * Opens the given inventory for the specified player.
     * This method should be implemented with platform-specific code.
     *
     * @param playerId The UUID of the player
     * @param inventory  The inventory to open
     */
    public static void openInventory(UUID playerId, SBInventory inventory) {
        // TODO: Implement platform-specific GUI open logic here
        // Example: send packets or call server API to open GUI
        playerInventories.put(playerId, inventory);
    }

    /**
     * Closes the currently open inventory for the specified player.
     * This method should be implemented with platform-specific code.
     *
     * @param playerId The UUID of the player
     */
    public static void closeInventory(UUID playerId) {
        // TODO: Implement platform-specific GUI close logic here
        playerInventories.remove(playerId);
    }

    /**
     * Returns the currently open inventory for the given player, or null if none.
     *
     * @param playerId The UUID of the player
     * @return The open SBInventory or null if none is open
     */
    public static SBInventory getOpenInventory(UUID playerId) {
        return playerInventories.get(playerId);
    }
}
