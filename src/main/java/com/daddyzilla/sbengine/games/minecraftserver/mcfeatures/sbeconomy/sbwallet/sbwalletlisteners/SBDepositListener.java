package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.sbwalletlisteners;

import java.util.Map;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBEconomySettings;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBVirtualToPhysicalCurrencyManager;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.SBWalletHoverProvider;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.SBWalletManager;
import com.daddyzilla.sbengine.sbcore.services.sbinventory.SBInventory;
import com.daddyzilla.sbengine.sbcore.services.sbinventory.SBInventoryManager;
import com.daddyzilla.sbengine.sbcore.services.sbinventory.SBItem;

public class SBDepositListener {

    // The two deposit slots
    private static final int WALLET_GUI_DEPOSIT_SLOT = 1; // slot index 1 (2nd slot)
    private static final int PLAYER_INV_WALLET_SLOT = 8;  // slot index 8 (9th slot)

    /**
     * Handles item drop deposits in the wallet GUI or player inventory.
     * Converts physical currency items to virtual balance, removes them from inventory,
     * updates wallet hover, and notifies player.
     *
     * @param playerId The player's UUID
     * @param slotIndex The slot index where items were dropped
     * @param droppedItems Map of item keys to quantities dropped
     */
    public static void onItemDrop(UUID playerId, int slotIndex, Map<String, Integer> droppedItems) {
        // Only accept drops in designated slots
        if (slotIndex != WALLET_GUI_DEPOSIT_SLOT && slotIndex != PLAYER_INV_WALLET_SLOT) return;

        if (droppedItems == null || droppedItems.isEmpty()) return;

        double totalDepositValue = 0.0;

        // Calculate total value for physical currency items
        totalDepositValue += SBVirtualToPhysicalCurrencyManager.convertPhysicalItemsToAmount(
                droppedItems, SBEconomySettings.getPhysicalCurrencyItems());

        // TODO: Add item economy value calculation here if needed for item mode

        if (totalDepositValue <= 0) return; // No valid currency items dropped

        // Deposit total value to virtual wallet
        SBWalletManager.deposit(playerId, totalDepositValue);

        // Remove items from inventory slot
        removeItemsFromSlot(playerId, slotIndex, droppedItems);

        // Update wallet bag hover text with new balance
        SBWalletHoverProvider.updateWalletHover(playerId);

        // Notify player of successful deposit
        notifyPlayerDepositSuccess(playerId, totalDepositValue);
    }

    /**
     * Remove specified items from a given inventory slot for the player.
     * This should interact with your engine's inventory system.
     *
     * @param playerId Player's UUID
     * @param slotIndex Inventory slot index to remove items from
     * @param itemsToRemove Map of item keys and quantities to remove
     */
    private static void removeItemsFromSlot(UUID playerId, int slotIndex, Map<String, Integer> itemsToRemove) {
        SBInventory playerInventory = SBInventoryManager.getPlayerInventory(playerId);
        if (playerInventory == null) return;

        SBItem itemStack = playerInventory.getItem(slotIndex);
        if (itemStack == null) return;

        for (Map.Entry<String, Integer> entry : itemsToRemove.entrySet()) {
            String itemKey = entry.getKey();
            int amountToRemove = entry.getValue();

            if (itemKey.equalsIgnoreCase(itemStack.getMaterial())) {
                int currentAmount = itemStack.getAmount();
                int newAmount = currentAmount - amountToRemove;

                if (newAmount > 0) {
                    itemStack.setAmount(newAmount);
                    playerInventory.setItem(slotIndex, itemStack);
                } else {
                    playerInventory.setItem(slotIndex, null);
                }
                break;
            }
        }
    }

    /**
     * Notify the player that their deposit was successful.
     * Implement this method to send a message, play a sound, or show an animation.
     *
     * @param playerId Player's UUID
     * @param amount The amount deposited
     */
    private static void notifyPlayerDepositSuccess(UUID playerId, double amount) {
        // TODO: Implement notification logic here
        // For example:
        // SBPlayer player = SBPlayerManager.getPlayer(playerId);
        // player.sendMessage("Deposit successful: " + SBCurrencyFormatter.format(amount));
        // player.playSound("LEVEL_UP");
    }
}
