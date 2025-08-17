package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet;

import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBCurrencyFormatter;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBEconomySettings;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbeconomygui.SBGuiManager;
import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.SBBaseGui;

import java.util.UUID;

public class SBWalletGui extends SBBaseGui {

    private static final int[] DECO_SLOTS = {0, 2, 4, 6, 8};
    private static final int[] COVEN_SLOTS = {3, 5, 7};
    private static final int DEPOSIT_SLOT = 1;

    private final UUID playerId;

    public SBWalletGui(UUID playerId) {
        super("Wallet", 9);
        this.playerId = playerId;
    }

    public static void openForPlayer(UUID playerId) {
        SBWalletGui gui = new SBWalletGui(playerId);
        gui.open(playerId);
    }

    @Override
    public void open(UUID uuid) {
        // TODO: Replace with your engine's inventory creation and display logic

        // Populate decorative blue glass panes
        for (int slot : DECO_SLOTS) {
            setItem(slot, createBlueGlassPane());
        }

        // Populate deposit slot based on economy mode and physical currency enabled flag
        if (SBEconomySettings.isItemMode()) {
            setItem(DEPOSIT_SLOT, createCurrencyItemStack(playerId));
        } else if (SBEconomySettings.isPhysicalCurrencyEnabled()) {
            setItem(DEPOSIT_SLOT, createPhysicalCurrencyItemStack());
        } else {
            // If physical currency disabled, fallback or show virtual wallet info item
            setItem(DEPOSIT_SLOT, createVirtualCurrencyDisplay(playerId));
        }

        // Clear coven reserved slots
        clearCovenItems();

        // TODO: Open the GUI inventory to the player via your engine's method
    }

    @Override
    public void onClick(UUID uuid, int slot, ClickType clickType) {
        if (slot == DEPOSIT_SLOT) {
            if (clickType == ClickType.RIGHT_CLICK) {
                SBGuiManager.openGui(playerId, "withdraw");
            }
        }
        // Add more click handling as needed
    }

    public void setCovenItem(int slot, Object item) {
        boolean valid = false;
        for (int s : COVEN_SLOTS) {
            if (s == slot) {
                valid = true;
                break;
            }
        }
        if (!valid) return;

        setItem(slot, item);
    }

    public void clearCovenItems() {
        for (int slot : COVEN_SLOTS) {
            setItem(slot, null);
        }
    }

    private static Object createBlueGlassPane() {
        // TODO: Implement with your engine's item creation
        return null;
    }

    private static Object createCurrencyItemStack(UUID playerId) {
        int balance = (int) SBWalletManager.getBalance(playerId);
        if (SBEconomySettings.getCurrencyItems().isEmpty()) {
            // Return a placeholder item if no currency item is configured
            return createFallbackItem("No currency item configured");
        }
        @SuppressWarnings("unused")
        String currencyItemKey = SBEconomySettings.getCurrencyItems().get(0);

        @SuppressWarnings("unused")
        String displayName = SBCurrencyFormatter.format(balance);
        // TODO: Build and return item stack with currencyItemKey and displayName
        return null;
    }

    private static Object createPhysicalCurrencyItemStack() {

        @SuppressWarnings("unused")
        String physicalItemKey = SBEconomySettings.getPhysicalCurrencyItems()
                .getOrDefault(1.00, "NAUTILUS_SHELL");

        // TODO: Build and return item stack with physicalItemKey and styled name/lore
        return null;
    }

    private static Object createVirtualCurrencyDisplay(UUID playerId) {
        double balance = SBWalletManager.getBalance(playerId);
        
        @SuppressWarnings("unused")
        String formattedBalance = SBCurrencyFormatter.format(balance);
        // TODO: Build and return an item stack (e.g., paper) with formattedBalance as display name/lore
        return null;
    }

    private static Object createFallbackItem(String message) {
        // TODO: Build and return a placeholder item stack with message as display name or lore
        return null;
    }
}
