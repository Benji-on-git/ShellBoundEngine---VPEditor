package com.daddyzilla.sbengine.sbcore.sbnetwork.materialidmapper;

/**
 * MaterialMapManager dynamically chooses the correct material ID mapping
 * based on the detected Minecraft version (legacy numeric IDs vs modern string IDs).
 */
public class SBMaterialMapManager {

    private static boolean useLegacy = true; // Default to legacy mode; set on init

    /**
     * Initialize the manager with the server/client Minecraft version info.
     * Use legacy mode for MC 1.12 and below, modern mode for 1.13+.
     *
     * @param isLegacy true if legacy numeric IDs should be used, false for modern string IDs
     */
    public static void initialize(boolean isLegacy) {
        useLegacy = isLegacy;
    }

    /**
     * Gets the appropriate material ID (Integer or String) based on current mode.
     *
     * @param materialName The uppercase material name (e.g., "DIAMOND_SWORD")
     * @return Object representing either Integer (legacy) or String (modern) material ID
     */
    public static Object getMaterialId(String materialName) {
        if (useLegacy) {
            return MaterialIdLegacy.getId(materialName);
        } else {
            return MaterialIdModern.getId(materialName);
        }
    }

    /**
     * Convenience method to check if running in legacy mode.
     *
     * @return true if legacy numeric IDs are active
     */
    public static boolean isLegacy() {
        return useLegacy;
    }

    /**
     * Convenience method to check if running in modern mode.
     *
     * @return true if modern string IDs are active
     */
    public static boolean isModern() {
        return !useLegacy;
    }
}
