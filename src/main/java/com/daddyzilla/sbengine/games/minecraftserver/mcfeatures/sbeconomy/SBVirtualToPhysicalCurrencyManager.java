package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core manager responsible for converting between virtual currency amounts
 * and physical currency items based on configured denominations.
 */
public class SBVirtualToPhysicalCurrencyManager {

    /**
     * Converts a virtual currency amount into a map of physical currency item keys and quantities.
     *
     * @param amount The virtual currency amount to convert.
     * @param denominationsMap Map of denomination values to physical currency item keys,
     *                        typically from SBEconomySettings.getPhysicalCurrencyItems().
     * @return A map where keys are item keys (strings) and values are integer quantities.
     */
    public static Map<String, Integer> convertAmountToPhysicalItems(double amount, Map<Double, String> denominationsMap) {
        Map<String, Integer> result = new HashMap<>();
        if (amount <= 0 || denominationsMap.isEmpty()) return result;

        // Sort denominations descending for greedy algorithm
        List<Double> denominations = new ArrayList<>(denominationsMap.keySet());
        Collections.sort(denominations, Collections.reverseOrder());

        double remaining = amount;

        for (double denom : denominations) {
            int count = (int) (remaining / denom);
            if (count > 0) {
                String itemKey = denominationsMap.get(denom);
                result.put(itemKey, count);
                remaining -= denom * count;

                // Avoid floating point precision issues
                remaining = Math.round(remaining * 100.0) / 100.0;
            }
        }
        return result;
    }

    /**
     * Converts a map of physical currency items to their total virtual currency amount.
     *
     * @param items Map of item keys to quantities.
     * @param denominationsMap Map of denomination values to physical currency item keys,
     *                        typically from SBEconomySettings.getPhysicalCurrencyItems().
     * @return The total virtual currency amount.
     */
    public static double convertPhysicalItemsToAmount(Map<String, Integer> items, Map<Double, String> denominationsMap) {
        double total = 0.0;
        if (items == null || items.isEmpty() || denominationsMap.isEmpty()) return total;

        // Create reverse lookup from itemKey -> denomination for efficiency
        Map<String, Double> reverseMap = new HashMap<>();
        for (Map.Entry<Double, String> entry : denominationsMap.entrySet()) {
            reverseMap.put(entry.getValue(), entry.getKey());
        }

        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            String itemKey = entry.getKey();
            int count = entry.getValue();
            Double denom = reverseMap.get(itemKey);
            if (denom != null && count > 0) {
                total += denom * count;
            }
        }

        // Round to 2 decimal places for currency precision
        total = Math.round(total * 100.0) / 100.0;
        return total;
    }
}
