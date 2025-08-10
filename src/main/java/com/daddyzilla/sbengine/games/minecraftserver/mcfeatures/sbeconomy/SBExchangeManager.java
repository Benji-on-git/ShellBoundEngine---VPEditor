package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manages exchange values for items loaded from a JSON config file.
 */
public class SBExchangeManager {

    private static final Map<String, Double> itemValues = new HashMap<>();
    private static boolean loaded = false;

    public static void load() {
        File configFile = new File("plugins/sbengine/economy/exchange.yml");
        SBConfigLogic configLogic = new SBConfigLogic(configFile);

        SBJsonObjectLogic root = configLogic.getRootLogic();

        SBJsonElementLogic exchangeSectionElement = root.get("exchange-values");
        if (!(exchangeSectionElement instanceof SBJsonObjectLogic exchangeSection)) {
            // No exchange-values section or wrong type - clear and mark loaded
            itemValues.clear();
            loaded = true;
            return;
        }

        Map<String, Double> tempMap = new HashMap<>();
        for (String key : exchangeSection.keySet()) {
            SBJsonElementLogic valElement = exchangeSection.get(key);
            if (valElement != null) {
                try {
                    double val = valElement.getAsDouble();
                    if (val > 0) {
                        tempMap.put(key.toUpperCase(), val);
                    }
                } catch (NumberFormatException | ClassCastException ignored) {
                    // Skip invalid values gracefully
                }
            }
        }
        itemValues.clear();
        itemValues.putAll(tempMap);
        loaded = true;
    }

    public static double getValue(String itemKey) {
        if (!loaded) load();
        return itemValues.getOrDefault(itemKey.toUpperCase(), 0.0);
    }

    public static boolean isSellable(String itemKey) {
        if (!loaded) load();
        return itemValues.containsKey(itemKey.toUpperCase());
    }

    public static Set<String> getAllExchangeableItems() {
        if (!loaded) load();
        return Collections.unmodifiableSet(itemValues.keySet());
    }
}
