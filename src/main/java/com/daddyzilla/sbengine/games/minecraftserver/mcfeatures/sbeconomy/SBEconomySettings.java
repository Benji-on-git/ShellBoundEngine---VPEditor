package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonArrayLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;

import java.io.File;
import java.util.*;

/**
 * Loads and holds economy settings from config file.
 */
public class SBEconomySettings {

    public enum EconomyMode {
        ITEM,
        FINANCIAL
    }

    private static EconomyMode mode = EconomyMode.ITEM; // default

    // Map of physical currency denominations to their item keys
    private static final Map<Double, String> physicalCurrencyItems = new HashMap<>();

    // Currency display names with defaults
    private static String currencySingular = "Dollar";
    private static String currencyPlural = "Dollars";
    private static String subunitSingular = "Cent";
    private static String subunitPlural = "Cents";
    private static String currencySymbol = "$";

    private static boolean physicalCurrencyEnabled = false;

    private static List<String> currencyItems = new ArrayList<>();

    public static void load() {
        File configFile = new File("plugins/sbengine/economy/sbeconomy.yml");
        SBConfigLogic configLogic = new SBConfigLogic(configFile);

        SBJsonObjectLogic root = configLogic.getRootLogic();

        // Use "use-item-economy" boolean, default true
        boolean useItemEconomy = root.get("use-item-economy") != null
                ? root.get("use-item-economy").getAsBoolean()
                : true;
        mode = useItemEconomy ? EconomyMode.ITEM : EconomyMode.FINANCIAL;

        // physical-currency.enabled boolean
        SBJsonElementLogic physicalEnabledElement = root.get("physical-currency");
        if (physicalEnabledElement instanceof SBJsonObjectLogic physicalCurrencyObj) {
            physicalCurrencyEnabled = physicalCurrencyObj.get("enabled") != null
                    && physicalCurrencyObj.get("enabled").getAsBoolean();
        } else {
            physicalCurrencyEnabled = false;
        }

        // Clear previous data
        physicalCurrencyItems.clear();

        // Find keys ending with "_ITEM" and parse denomination from key
        for (String key : root.keySet()) {
            if (key.endsWith("_ITEM")) {
                SBJsonElementLogic valueElement = root.get(key);
                String valueStr = valueElement != null ? valueElement.getAsString().trim() : "";
                if (valueStr.isEmpty()) {
                    // Ignore blank → virtual only
                    continue;
                }
                try {
                    String valPart = key.substring(0, key.indexOf("_ITEM"));
                    double denomination = Double.parseDouble(valPart);
                    physicalCurrencyItems.put(denomination, valueStr.toUpperCase());
                } catch (NumberFormatException ignored) {
                    // Ignore invalid key format
                }
            }
        }

        // Load currency names from "currency-names" section
        SBJsonElementLogic namesSectionElement = root.get("currency-names");
        if (namesSectionElement instanceof SBJsonObjectLogic namesSection) {
            currencySingular = namesSection.get("singular") != null
                    ? namesSection.get("singular").getAsString()
                    : currencySingular;

            currencyPlural = namesSection.get("plural") != null
                    ? namesSection.get("plural").getAsString()
                    : currencyPlural;

            subunitSingular = namesSection.get("subunit-singular") != null
                    ? namesSection.get("subunit-singular").getAsString()
                    : subunitSingular;

            subunitPlural = namesSection.get("subunit-plural") != null
                    ? namesSection.get("subunit-plural").getAsString()
                    : subunitPlural;

            currencySymbol = namesSection.get("symbol") != null
                    ? namesSection.get("symbol").getAsString()
                    : currencySymbol;
        }

        // Load currency items list from "currency-items" array
        SBJsonElementLogic currencyItemsElement = root.get("currency-items");
        if (currencyItemsElement instanceof SBJsonArrayLogic jsonArray) {
            List<String> loadedItems = new ArrayList<>();
            for (SBJsonElementData itemData : jsonArray.getElements()) {
                SBJsonElementLogic itemElement = SBJsonElementLogic.wrap(itemData);
                loadedItems.add(itemElement.getAsString());
            }
            currencyItems = loadedItems;
        } else {
            currencyItems = new ArrayList<>();
        }
    }

    public static EconomyMode getMode() {
        return mode;
    }

    public static boolean isItemMode() {
        return mode == EconomyMode.ITEM;
    }

    public static boolean isFinancialMode() {
        return mode == EconomyMode.FINANCIAL;
    }

    public static boolean isPhysicalCurrencyEnabled() {
        return physicalCurrencyEnabled;
    }

    public static Map<Double, String> getPhysicalCurrencyItems() {
        return Collections.unmodifiableMap(physicalCurrencyItems);
    }

    public static boolean isPhysicalCurrencyItem(String itemKey) {
        return physicalCurrencyItems.containsValue(itemKey.toUpperCase());
    }

    public static Double getDenominationForItem(String itemKey) {
        for (Map.Entry<Double, String> entry : physicalCurrencyItems.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(itemKey)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static String getCurrencySingular() {
        return currencySingular;
    }

    public static String getCurrencyPlural() {
        return currencyPlural;
    }

    public static String getSubunitSingular() {
        return subunitSingular;
    }

    public static String getSubunitPlural() {
        return subunitPlural;
    }

    public static String getCurrencySymbol() {
        return currencySymbol;
    }

    public static List<String> getCurrencyItems() {
        return Collections.unmodifiableList(currencyItems);
    }
}
