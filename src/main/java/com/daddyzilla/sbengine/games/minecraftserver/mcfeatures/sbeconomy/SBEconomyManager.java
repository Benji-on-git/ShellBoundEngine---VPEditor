package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SBEconomyManager {

    private static final Map<UUID, Integer> itemBalances = new HashMap<>();
    private static final Map<UUID, Double> financialBalances = new HashMap<>();

    public static TransactionResult addBalance(UUID uuid, double amount) {
        if (SBEconomySettings.isItemMode()) {
            if (amount != Math.floor(amount)) return TransactionResult.INVALID_AMOUNT;
            return addItemBalance(uuid, (int) amount);
        } else {
            return addFinancialBalance(uuid, amount);
        }
    }

    public static TransactionResult withdrawBalance(UUID uuid, double amount) {
        if (SBEconomySettings.isItemMode()) {
            if (amount != Math.floor(amount)) return TransactionResult.INVALID_AMOUNT;
            return withdrawItemBalance(uuid, (int) amount);
        } else {
            return withdrawFinancialBalance(uuid, amount);
        }
    }

    public static double getBalance(UUID uuid) {
        if (SBEconomySettings.isItemMode()) {
            return getItemBalance(uuid);
        } else {
            return getFinancialBalance(uuid);
        }
    }

    public static boolean hasEnough(UUID uuid, double amount) {
        return getBalance(uuid) >= amount;
    }

    public static void setBalance(UUID uuid, double amount) {
        if (SBEconomySettings.isItemMode()) {
            itemBalances.put(uuid, Math.max(0, (int) amount));
        } else {
            financialBalances.put(uuid, Math.max(0.0, amount));
        }
    }

    // Item mode methods
    private static TransactionResult addItemBalance(UUID uuid, int amount) {
        if (amount <= 0) return TransactionResult.INVALID_AMOUNT;
        itemBalances.put(uuid, getItemBalance(uuid) + amount);
        return TransactionResult.SUCCESS;
    }

    private static TransactionResult withdrawItemBalance(UUID uuid, int amount) {
        if (amount <= 0) return TransactionResult.INVALID_AMOUNT;
        int current = getItemBalance(uuid);
        if (current < amount) return TransactionResult.INSUFFICIENT_FUNDS;
        itemBalances.put(uuid, current - amount);
        return TransactionResult.SUCCESS;
    }

    private static int getItemBalance(UUID uuid) {
        return itemBalances.getOrDefault(uuid, 0);
    }

    public static Map<UUID, Integer> getAllItemBalances() {
        return new HashMap<>(itemBalances);
    }

    public static void loadItemBalances(Map<UUID, Integer> data) {
        itemBalances.clear();
        itemBalances.putAll(data);
    }

    // Financial mode methods
    private static TransactionResult addFinancialBalance(UUID uuid, double amount) {
        if (amount <= 0.0) return TransactionResult.INVALID_AMOUNT;
        financialBalances.put(uuid, getFinancialBalance(uuid) + amount);
        return TransactionResult.SUCCESS;
    }

    private static TransactionResult withdrawFinancialBalance(UUID uuid, double amount) {
        if (amount <= 0.0) return TransactionResult.INVALID_AMOUNT;
        double current = getFinancialBalance(uuid);
        if (current < amount) return TransactionResult.INSUFFICIENT_FUNDS;
        financialBalances.put(uuid, current - amount);
        return TransactionResult.SUCCESS;
    }

    private static double getFinancialBalance(UUID uuid) {
        return financialBalances.getOrDefault(uuid, 0.0);
    }

    public static Map<UUID, Double> getAllFinancialBalances() {
        return new HashMap<>(financialBalances);
    }

    public static void loadFinancialBalances(Map<UUID, Double> data) {
        financialBalances.clear();
        financialBalances.putAll(data);
    }

    public static class TransactionResult {
        public static final TransactionResult SUCCESS = new TransactionResult("SUCCESS");
        public static final TransactionResult INSUFFICIENT_FUNDS = new TransactionResult("INSUFFICIENT_FUNDS");
        public static final TransactionResult INVALID_AMOUNT = new TransactionResult("INVALID_AMOUNT");

        private final String name;

        private TransactionResult(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
