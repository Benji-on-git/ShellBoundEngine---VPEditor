package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet;

import java.util.Map;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBEconomySettings;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBVirtualToPhysicalCurrencyManager;

public class SBDepositHandler {

    /**
     * Processes a deposit: removes physical items from player inventory,
     * updates virtual balance according to economy mode, and updates UI.
     *
     * @param playerId Player making the deposit
     * @param droppedItems Map of item keys to quantities dropped
     * @return true if deposit successful, false otherwise
     */
    public static boolean processDeposit(UUID playerId, Map<String, Integer> droppedItems) {
        if (droppedItems == null || droppedItems.isEmpty()) {
            return false;
        }

        // Calculate total deposit value from physical items
        double totalValue = SBVirtualToPhysicalCurrencyManager.convertPhysicalItemsToAmount(
                droppedItems, SBEconomySettings.getPhysicalCurrencyItems());

        if (totalValue <= 0) {
            return false; // Nothing to deposit
        }

        // Remove the physical items from player's inventory or GUI slot
        boolean removed = removeItemsFromPlayerInventory(playerId, droppedItems);
        if (!removed) {
            return false; // Could not remove items properly
        }

        // Deposit the calculated value into virtual wallet balance
        SBWalletManager.deposit(playerId, totalValue);

        // Update wallet bag hover text
        SBWalletHoverProvider.updateWalletHover(playerId);

        // Compose and send deposit confirmation message
        if (SBEconomySettings.isFinancialMode()) {
            // Financial system message example
            String formattedAmount = String.format("%.2f", totalValue);
            String currencyName = SBEconomySettings.getCurrencyPlural(); // Or singular based on amount
            sendPlayerMessage(playerId,
                "You deposited " + formattedAmount + " " + currencyName + ".");
        } else {
            // Item system message example
            int itemCount = (int) Math.round(totalValue); // totalValue equals item count in item mode
            String itemName = getFirstItemName(droppedItems); // Implement this to get a readable item name
            sendPlayerMessage(playerId,
                "You've stored " + itemCount + " " + itemName + (itemCount == 1 ? "" : "s") + ".");
        }

        return true;
    }

    private static void sendPlayerMessage(UUID playerId, String message) {
        // TODO: Replace this with your engine's player messaging API
        System.out.println("[Message to " + playerId + "]: " + message);
    }

    private static String getFirstItemName(Map<String, Integer> items) {
        // TODO: Replace with actual logic to get display name of first item key
        if (items.isEmpty()) return "item";
        return items.keySet().iterator().next().toLowerCase().replace('_', ' ');
    }

    private static boolean removeItemsFromPlayerInventory(UUID playerId, Map<String, Integer> itemsToRemove) {
        // TODO: Your inventory removal implementation here (see previous code)
        return false;
    }
}
