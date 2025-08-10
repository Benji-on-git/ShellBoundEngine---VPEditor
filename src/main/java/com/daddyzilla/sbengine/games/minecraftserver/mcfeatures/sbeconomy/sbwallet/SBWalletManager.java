package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.sbwallet;

import java.util.Map;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBEconomyManager;
import com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy.SBEconomySettings;

public class SBWalletManager {

    /**
     * Deposit currency into player's wallet.
     * If physical currency is enabled, adds physical items to inventory (stubbed here).
     * Otherwise, adds to virtual wallet balance.
     *
     * @param uuid   Player UUID
     * @param amount Amount to deposit
     * @return TransactionResult status
     */
    public static SBEconomyManager.TransactionResult deposit(UUID uuid, double amount) {
        if (SBEconomySettings.isPhysicalCurrencyEnabled()) {
            // TODO: Implement physical item deposit logic, e.g., add physical currency items to inventory
            // This requires integration with inventory system outside core economy manager
            // For now, just return SUCCESS to allow continuation
            return SBEconomyManager.TransactionResult.SUCCESS;
        } else {
            return SBEconomyManager.addBalance(uuid, amount);
        }
    }

    /**
     * Withdraw currency from player's wallet.
     * If physical currency is enabled, removes physical items from inventory (stubbed here).
     * Otherwise, removes from virtual wallet balance.
     *
     * @param uuid   Player UUID
     * @param amount Amount to withdraw
     * @return TransactionResult status
     */
    public static SBEconomyManager.TransactionResult withdraw(UUID uuid, double amount) {
        if (SBEconomySettings.isPhysicalCurrencyEnabled()) {
            // TODO: Implement physical item withdrawal logic, e.g., remove physical currency items from inventory
            // Requires inventory management
            return SBEconomyManager.TransactionResult.SUCCESS;
        } else {
            return SBEconomyManager.withdrawBalance(uuid, amount);
        }
    }

    public static double getBalance(UUID uuid) {
        return SBEconomyManager.getBalance(uuid);
    }

    public static boolean hasEnough(UUID uuid, double amount) {
        return SBEconomyManager.hasEnough(uuid, amount);
    }

    public static void setBalance(UUID uuid, double amount) {
        SBEconomyManager.setBalance(uuid, amount);
    }

    public static Map<UUID, ?> getAllBalances() {
        if (SBEconomySettings.isItemMode()) {
            return SBEconomyManager.getAllItemBalances();
        } else {
            return SBEconomyManager.getAllFinancialBalances();
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadFrom(Map<UUID, ?> data) {
        if (SBEconomySettings.isItemMode()) {
            SBEconomyManager.loadItemBalances((Map<UUID, Integer>) data);
        } else {
            SBEconomyManager.loadFinancialBalances((Map<UUID, Double>) data);
        }
    }
}
