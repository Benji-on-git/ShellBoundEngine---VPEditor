package com.daddyzilla.sbengine.sbcore.services.sbinventory;

import java.util.Arrays;

public class SBItemFactory {

    /**
     * Creates a simple decorative blue glass pane item with no display name or lore.
     */
    public static SBItem createBlueGlassPane() {
        SBItemImpl item = new SBItemImpl("BLUE_STAINED_GLASS_PANE");
        item.setDisplayName(" ");
        item.setLore(null);
        item.setAmount(1);
        return item;
    }

    /**
     * Creates a currency item stack for the item-based economy.
     *
     * @param material The material/item key for the currency
     * @param displayName The display name showing the player's balance
     * @param lore Optional lore lines
     */
    public static SBItem createCurrencyItem(String material, String displayName, String... lore) {
        SBItemImpl item = new SBItemImpl(material);
        item.setDisplayName(displayName);
        if (lore != null && lore.length > 0) {
            item.setLore(Arrays.asList(lore));
        }
        item.setAmount(1);
        return item;
    }

    /**
     * Creates a physical currency item stack for the financial economy.
     *
     * @param material The material/item key for the physical currency
     * @param displayName The display name of the physical currency
     * @param lore Optional lore lines
     */
    public static SBItem createPhysicalCurrencyItem(String material, String displayName, String... lore) {
        SBItemImpl item = new SBItemImpl(material);
        item.setDisplayName(displayName);
        if (lore != null && lore.length > 0) {
            item.setLore(Arrays.asList(lore));
        }
        item.setAmount(1);
        return item;
    }
}
