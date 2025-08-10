package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbeconomygui;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SBGuiManager {

    // Map to keep track of which GUI is open for each player
    private static final Map<UUID, String> openGuis = new HashMap<>();

    /**
     * Opens a GUI by name for the player.
     *
     * @param playerId The UUID of the player
     * @param guiName The name/key of the GUI to open
     */
    public static void openGui(UUID playerId, String guiName) {
        // Close any existing GUI first if necessary
        if (openGuis.containsKey(playerId)) {
            closeGui(playerId);
        }

        // TODO: Implement actual GUI creation and display logic here
        // Example: switch on guiName and open the appropriate GUI window

        openGuis.put(playerId, guiName);
        System.out.println("Opening GUI '" + guiName + "' for player " + playerId);
    }

    /**
     * Closes the currently open GUI for the player, if any.
     *
     * @param playerId The UUID of the player
     */
    public static void closeGui(UUID playerId) {
        if (openGuis.containsKey(playerId)) {
            String guiName = openGuis.remove(playerId);

            // TODO: Implement actual GUI close logic here
            System.out.println("Closing GUI '" + guiName + "' for player " + playerId);
        }
    }

    /**
     * Returns the name/key of the currently open GUI for the player,
     * or null if none is open.
     *
     * @param playerId The UUID of the player
     * @return The open GUI name or null
     */
    public static String getOpenGui(UUID playerId) {
        return openGuis.get(playerId);
    }
}
