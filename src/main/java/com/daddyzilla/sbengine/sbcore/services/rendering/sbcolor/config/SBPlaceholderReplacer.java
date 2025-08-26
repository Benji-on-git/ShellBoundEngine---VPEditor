package com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.config;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Performs simple string-based placeholder replacement using {key} notation.
 * Use before parsing a string into an SBSBComponent.
 */
public class SBPlaceholderReplacer {

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([a-zA-Z0-9_]+)}");

    /**
     * Replaces all {placeholders} in the input string using values from the map.
     *
     * @param input The raw message string
     * @param values A map of placeholder keys to values
     * @return The string with placeholders replaced
     */
    public static String apply(String input, Map<String, String> values) {
        if (input == null || values == null || values.isEmpty()) {
            return input;
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(input);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1);
            String replacement = values.getOrDefault(key, matcher.group(0)); // fallback to {key}
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Replaces a single placeholder in the format {key} with a value.
     *
     * @param input The message string
     * @param key The key to replace (without braces)
     * @param value The replacement value
     * @return Updated string
     */
    public static String applySingle(String input, String key, String value) {
        if (input == null || key == null || value == null) return input;
        return input.replace("{" + key + "}", value);
    }
}
