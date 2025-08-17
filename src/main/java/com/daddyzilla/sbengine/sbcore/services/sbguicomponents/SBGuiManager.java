package com.daddyzilla.sbengine.sbcore.services.sbguicomponents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SBGuiManager {

    private static final Map<UUID, SBBaseGui> openGuis = new HashMap<>();

    public static void openGui(UUID playerId, SBBaseGui gui) {
        closeGui(playerId);
        openGuis.put(playerId, gui);
        gui.open(playerId);
    }

    public static void closeGui(UUID playerId) {
        SBBaseGui gui = openGuis.remove(playerId);
        if (gui != null) {
            gui.close(playerId);
        }
    }

    public static SBBaseGui getOpenGui(UUID playerId) {
        return openGuis.get(playerId);
    }
}
