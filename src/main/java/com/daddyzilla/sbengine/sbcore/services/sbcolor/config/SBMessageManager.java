package com.daddyzilla.sbengine.sbcore.services.sbcolor.config;

import java.util.*;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textapi.TextApi;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;

/**
 * Loads and provides access to formatted messages using markup and placeholders.
 */
public class SBMessageManager {

    private final Map<String, String> messages = new HashMap<>();

    /**
     * Loads the message map from a raw config source.
     *
     * @param input Map of message keys to raw markup strings
     */
    public void load(Map<String, String> input) {
        if (input != null) {
            messages.clear();
            messages.putAll(input);
        }
    }

    /**
     * Retrieves a parsed message for a key with optional placeholder values.
     *
     * @param key Message key
     * @param placeholders Map of placeholder values (e.g., %name% → "Zilla")
     * @return List of parsed SBComponents
     */
    public List<TextElement> get(String key, Map<String, String> placeholders) {
        String base = messages.getOrDefault(key, "");
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                String token = "%" + entry.getKey() + "%";
                base = base.replace(token, entry.getValue());
            }
        }
        return TextApi.parse(base);
    }

    /**
     * Overload without placeholders.
     *
     * @param key Message key
     * @return Parsed SBComponents
     */
    public List<TextElement> get(String key) {
        return get(key, null);
    }

    /**
     * Gets the raw message string before parsing.
     *
     * @param key Message key
     * @return Raw string or empty
     */
    public String getRaw(String key) {
        return messages.getOrDefault(key, "");
    }

    /**
     * Returns true if a message key exists.
     *
     * @param key Message key
     * @return true if found
     */
    public boolean contains(String key) {
        return messages.containsKey(key);
    }
}
