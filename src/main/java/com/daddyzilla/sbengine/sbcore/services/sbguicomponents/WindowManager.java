package com.daddyzilla.sbengine.sbcore.services.sbguicomponents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages window IDs for each player to uniquely identify open GUIs.
 */
public class WindowManager {

    private static final Map<UUID, Byte> currentWindowIds = new HashMap<>();

    /**
     * Gets the next window ID for the player.
     * Cycles IDs from 0 to 99.
     *
     * @param playerId The player's UUID
     * @return Next window ID as a byte
     */
    public static byte getNextWindowId(UUID playerId) {
        byte nextId = (byte) ((currentWindowIds.getOrDefault(playerId, (byte) -1) + 1) % 100);
        currentWindowIds.put(playerId, nextId);
        return nextId;
    }

    /**
     * Clears window ID tracking for a player (e.g., on disconnect).
     *
     * @param playerId The player's UUID
     */
    public static void clearWindowId(UUID playerId) {
        currentWindowIds.remove(playerId);
    }
}
