/**
 * ============================================================
 *  SBEngine - TextStringUtil
 * ------------------------------------------------------------
 *  Pure static helper for string-safe operations.
 *
 *  Responsibilities:
 *   • Null/empty safety checks
 *   • Capitalization utilities
 *   • Placeholder replacement (%key% or custom delimiters)
 *   • Truncation with ellipsis
 *   • Padding (left/right)
 *
 *  Scope:
 *   • General-purpose string/text handling across SBEngine.
 *   • Independent of rendering or color subsystems.
 *   • Can be used anywhere (UI, serialization, configs).
 *
 *  Notes:
 *   • Final class, not instantiable.
 *   • Engine-agnostic, no external dependencies.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textutils;

import java.util.Map;

/**
 * Utility class for string-safe operations and simple placeholder replacement.
 */
public class TextStringUtil {

    /**
     * Returns true if the string is null or empty after trimming.
     */
    public static boolean isBlank(String input) {
        return input == null || input.trim().isEmpty();
    }

    /**
     * Capitalizes the first character of the string.
     */
    public static String capitalize(String input) {
        if (isBlank(input)) return "";
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    /**
     * Replaces %key% placeholders in a string with values from a map.
     * @param base The input string
     * @param values Map of placeholders (e.g. key → value)
     * @return Resolved string
     */
    public static String replacePlaceholders(String base, Map<String, String> values) {
        if (base == null || values == null || values.isEmpty()) return base;
        String result = base;
        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace("%" + entry.getKey() + "%", entry.getValue());
        }
        return result;
    }

    /**
     * Truncates a string to a maximum length, adding ellipsis if needed.
     */
    public static String truncate(String input, int maxLength) {
        if (input == null || maxLength < 1) return "";
        if (input.length() <= maxLength) return input;
        return input.substring(0, maxLength - 3) + "...";
    }

    /**
     * Pads a string to a fixed length with spaces.
     */
    public static String padRight(String input, int length) {
        if (input == null) input = "";
        return String.format("%-" + length + "s", input);
    }

    public static String padLeft(String input, int length) {
        if (input == null) input = "";
        return String.format("%" + length + "s", input);
    }
}
