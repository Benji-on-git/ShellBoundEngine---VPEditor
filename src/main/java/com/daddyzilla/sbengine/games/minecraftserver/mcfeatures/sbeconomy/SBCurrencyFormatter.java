package com.daddyzilla.sbengine.games.minecraftserver.mcfeatures.sbeconomy;

public class SBCurrencyFormatter {

    /**
     * Formats a currency amount using singular/plural names for whole and fractional parts.
     * Examples:
     *   1.00 -> "1 Dollar"
     *   5.00 -> "5 Dollars"
     *   0.01 -> "1 Cent"
     *   0.50 -> "50 Cents"
     *   3.27 -> "3 Dollars and 27 Cents"
     *
     * @param amount The currency amount to format
     * @return Human-readable formatted currency string
     */
    public static String format(double amount) {
        int whole = (int) amount;
        int cents = (int) Math.round((amount - whole) * 100);

        StringBuilder sb = new StringBuilder();

        if (whole > 0) {
            sb.append(whole).append(" ")
              .append(whole == 1
                      ? SBEconomySettings.getCurrencySingular()
                      : SBEconomySettings.getCurrencyPlural());
        }

        if (cents > 0) {
            if (whole > 0) {
                sb.append(" and ");
            }
            sb.append(cents).append(" ")
              .append(cents == 1
                      ? SBEconomySettings.getSubunitSingular()
                      : SBEconomySettings.getSubunitPlural());
        }

        if (whole == 0 && cents == 0) {
            sb.append("0 ").append(SBEconomySettings.getCurrencyPlural());
        }

        return sb.toString();
    }
}
