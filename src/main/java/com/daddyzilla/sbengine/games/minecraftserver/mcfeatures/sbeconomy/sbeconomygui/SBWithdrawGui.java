package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbeconomygui;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.SBGuiManager;
import com.daddyzilla.sbengine.sbcore.services.sbinventory.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet.SBWalletManager;

public class SBWithdrawGui {

    // Track current input amount per player as a string (e.g., "0", "15", "15.5")
    private static final Map<UUID, StringBuilder> inputBuffers = new HashMap<>();

    private static final int GUI_SIZE = 27;
    private static final String GUI_TITLE = "Withdraw";

    /**
     * Open the withdrawal GUI for a player.
     *
     * @param playerId UUID of the player
     */
    public static void open(UUID playerId) {
        inputBuffers.put(playerId, new StringBuilder());

        // Create inventory GUI
        SBInventory inventory = new SBInventoryImpl(GUI_SIZE, GUI_TITLE);

        // Populate GUI with buttons and display amount
        refreshGui(playerId, inventory);

        // Open GUI for player
        SBInventoryManager.openInventory(playerId, inventory);
    }

    private static void refreshGui(UUID playerId, SBInventory inventory) {
        // Clear inventory
        for (int i = 0; i < GUI_SIZE; i++) {
            inventory.setItem(i, null);
        }

        // Create number buttons (e.g., slots 10-18)
        for (int i = 0; i <= 9; i++) {
            inventory.setItem(10 + i, createNumberButton(i));
        }

        // Clear button (slot 28 or suitable)
        inventory.setItem(19, createClearButton());

        // Confirm button (slot 22)
        inventory.setItem(22, createConfirmButton());

        // Cancel button (slot 24)
        inventory.setItem(24, createCancelButton());

        // Display current input amount (slot 13)
        inventory.setItem(13, createDisplayAmount(playerId));
    }

    public static void onNumberButtonClick(UUID playerId, int number) {
        StringBuilder buffer = inputBuffers.get(playerId);
        if (buffer == null) return;

        if (buffer.length() >= 9) return; // Limit length
        if (buffer.length() == 0 && number == 0) return; // Prevent leading zero

        buffer.append(number);
        updateDisplay(playerId);
    }

    public static void onClearButtonClick(UUID playerId) {
        StringBuilder buffer = inputBuffers.get(playerId);
        if (buffer == null) return;

        buffer.setLength(0);
        updateDisplay(playerId);
    }

    public static void onCancelButtonClick(UUID playerId) {
        inputBuffers.remove(playerId);
        SBGuiManager.closeGui(playerId);
    }

    public static void onConfirmButtonClick(UUID playerId) {
        StringBuilder buffer = inputBuffers.get(playerId);
        if (buffer == null) return;

        if (buffer.length() == 0) {
            sendMessage(playerId, "Please enter an amount to withdraw.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(buffer.toString());
        } catch (NumberFormatException e) {
            sendMessage(playerId, "Invalid amount entered.");
            return;
        }

        if (amount <= 0) {
            sendMessage(playerId, "Withdrawal amount must be greater than zero.");
            return;
        }

        double balance = SBWalletManager.getBalance(playerId);
        if (balance < amount) {
            sendMessage(playerId, "Insufficient funds to withdraw that amount.");
            return;
        }

        // Convert amount to physical items
        Map<String, Integer> itemsToGive = SBVirtualToPhysicalCurrencyManager.convertAmountToPhysicalItems(
                amount, SBEconomySettings.getPhysicalCurrencyItems());

        // Attempt to add items to player inventory
        boolean success = addItemsToPlayerInventory(playerId, itemsToGive);
        if (!success) {
            sendMessage(playerId, "Not enough inventory space to withdraw that amount.");
            return;
        }

        // Withdraw amount from virtual balance
        SBWalletManager.withdraw(playerId, amount);

        // Clear input and close GUI
        inputBuffers.remove(playerId);
        SBGuiManager.closeGui(playerId);

        sendMessage(playerId, "Successfully withdrew " + SBCurrencyFormatter.format(amount) + ".");
    }

    private static void updateDisplay(UUID playerId) {
        // Update GUI display amount if GUI is open
        SBInventory openInventory = SBInventoryManager.getOpenInventory(playerId);
        if (openInventory == null) return;

        SBItem displayItem = createDisplayAmount(playerId);
        openInventory.setItem(13, displayItem);
        // TODO: Refresh inventory display for player if needed
    }

    private static SBItem createNumberButton(int number) {
        SBItemImpl item = new SBItemImpl("STONE_BUTTON");
        item.setDisplayName("Number " + number);
        return item;
    }

    private static SBItem createClearButton() {
        SBItemImpl item = new SBItemImpl("BARRIER");
        item.setDisplayName("Clear");
        return item;
    }

    private static SBItem createConfirmButton() {
        SBItemImpl item = new SBItemImpl("GREEN_WOOL");
        item.setDisplayName("Confirm");
        return item;
    }

    private static SBItem createCancelButton() {
        SBItemImpl item = new SBItemImpl("RED_WOOL");
        item.setDisplayName("Cancel");
        return item;
    }

    private static SBItem createDisplayAmount(UUID playerId) {
        StringBuilder buffer = inputBuffers.get(playerId);
        double amount = 0.0;
        if (buffer != null && buffer.length() > 0) {
            try {
                amount = Double.parseDouble(buffer.toString());
            } catch (NumberFormatException ignored) {}
        }
        String formatted = SBCurrencyFormatter.format(amount);

        SBItemImpl item = new SBItemImpl("PAPER");
        item.setDisplayName("Amount: " + formatted);
        return item;
    }

    private static boolean addItemsToPlayerInventory(UUID playerId, Map<String, Integer> itemsToGive) {
        // TODO: Implement adding physical items to player's inventory
        // Return false if inventory full or can't fit all items
        return true;
    }

    private static void sendMessage(UUID playerId, String message) {
        // TODO: Implement sending a formatted message to the player
    }
}
