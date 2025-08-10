package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class SBPhysicalCurrencyManager {

    // Map of denomination value → physical currency item key (uppercase string)
    private static final Map<Double, String> physicalCurrencyItems = new HashMap<>();

    /**
     * Initialize or update the physical currency items map.
     * Should be called with data from SBEconomySettings on startup or reload.
     */
    public static void setPhysicalCurrencyItems(Map<Double, String> items) {
        physicalCurrencyItems.clear();
        physicalCurrencyItems.putAll(items);
    }

    /**
     * Check if the provided item key is a registered physical currency item.
     */
    public static boolean isPhysicalCurrencyItem(String itemKey) {
        if (itemKey == null) return false;
        return physicalCurrencyItems.containsValue(itemKey.toUpperCase());
    }

    /**
     * Get the denomination value for a given physical currency item key.
     * Returns null if not a physical currency item.
     */
    public static Double getDenominationForItem(String itemKey) {
        if (itemKey == null) return null;
        for (Map.Entry<Double, String> entry : physicalCurrencyItems.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(itemKey)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Returns an unmodifiable map of all physical currency items.
     */
    public static Map<Double, String> getAllPhysicalCurrencyItems() {
        return Collections.unmodifiableMap(physicalCurrencyItems);
    }

    // Additional methods can be added later for:
    // - Adding/removing physical currency items to/from inventories
    // - Calculating total value of physical currency in an inventory
    // - Validating physical currency transactions
}
