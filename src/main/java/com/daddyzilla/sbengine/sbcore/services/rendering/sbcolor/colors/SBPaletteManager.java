package com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.colors;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class SBPaletteManager {
    private static final SBPaletteManager INSTANCE = new SBPaletteManager();
    private final Map<String, String> namedColors = new HashMap<>();
    private final Map<String, String> legacyCache = new ConcurrentHashMap<>();

    private SBPaletteManager() {
        // Initialize all color groups with their 5 shades
        
        // BLUE
        namedColors.put("BLU.1", "#8799ff");
        namedColors.put("BLU.2", "#3f5cfc");
        namedColors.put("BLU.3", "#0329fc");
        namedColors.put("BLU.4", "#0019a1");
        namedColors.put("BLU.5", "#01126e");

        // GREEN
        namedColors.put("GRN.1", "#a7fc8b");
        namedColors.put("GRN.2", "#74fc47");
        namedColors.put("GRN.3", "#41ff03");
        namedColors.put("GRN.4", "#32c702");
        namedColors.put("GRN.5", "#1b6b01");

        // AQUA
        namedColors.put("AQ.1", "#98fafa");
        namedColors.put("AQ.2", "#05ffff");
        namedColors.put("AQ.3", "#03f2ff");
        namedColors.put("AQ.4", "#00f2d2");
        namedColors.put("AQ.5", "#029c87");

        // RED
        namedColors.put("R.1", "#ff6161");
        namedColors.put("R.2", "#db3030");
        namedColors.put("R.3", "#ff0000");
        namedColors.put("R.4", "#cf0a0a");
        namedColors.put("R.5", "#990202");

        // PURPLE
        namedColors.put("PR.1", "#efbdfc");
        namedColors.put("PR.2", "#df75fa");
        namedColors.put("PR.3", "#cc05ff");
        namedColors.put("PR.4", "#961db5");
        namedColors.put("PR.5", "#680182");

        // YELLOW
        namedColors.put("YW.1", "#feffa6");
        namedColors.put("YW.2", "#f8fa52");
        namedColors.put("YW.3", "#fcff00");
        namedColors.put("YW.4", "#b5b804");
        namedColors.put("YW.5", "#7e8014");

        // PINK
        namedColors.put("PK.1", "#ffb3f1");
        namedColors.put("PK.2", "#fc5bdf");
        namedColors.put("PK.3", "#ff03d2");
        namedColors.put("PK.4", "#b80497");
        namedColors.put("PK.5", "#7d1069");

        // ORANGE
        namedColors.put("OR.1", "#fcb479");
        namedColors.put("OR.2", "#fc8f35");
        namedColors.put("OR.3", "#ff7403");
        namedColors.put("OR.4", "#bd5602");
        namedColors.put("OR.5", "#7a2900");

        // SHADES (Grayscale)
        namedColors.put("SH.1", "#fcfcfc");
        namedColors.put("SH.2", "#b3b1b1");
        namedColors.put("SH.3", "#7a7979");
        namedColors.put("SH.4", "#424242");
        namedColors.put("SH.5", "#080808");

        // GOLD
        namedColors.put("GLD.1", "#fff3b0");
        namedColors.put("GLD.2", "#ffd966");
        namedColors.put("GLD.3", "#f8c44f");
        namedColors.put("GLD.4", "#d4a000");
        namedColors.put("GLD.5", "#a67800");
    }

    public static SBPaletteManager getInstance() {
        return INSTANCE;
    }

    /**
     * Resolves a color key with multiple supported formats.
     * @param key The input key (e.g., "BLU.1", "blu1", "BLU 1")
     * @return The hex color or null if not found
     */
    public String resolve(String key) {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }

        String normalized = key.trim().toUpperCase().replace(" ", ".");

        // Check exact match first
        if (namedColors.containsKey(normalized)) {
            return namedColors.get(normalized);
        }

        // ✅ Use lambda parameter 'k' directly to avoid warning
        return legacyCache.computeIfAbsent(normalized, k -> {
            String legacyKey = k.replace(".", "");
            return namedColors.getOrDefault(legacyKey, null);
        });
    }


    /**
     * Gets all shades of a color group in order from lightest (1) to darkest (5).
     * @param group The color group prefix (e.g., "BLU", "GRN")
     * @return Unmodifiable list of hex colors
     * @throws IllegalArgumentException if group is invalid
     */
    public List<String> getGroupGradient(String group) {
        if (group == null || group.trim().isEmpty()) {
            throw new IllegalArgumentException("Color group cannot be null or empty");
        }

        String base = group.trim().toUpperCase();
        List<String> gradient = new ArrayList<>(5);

        for (int i = 1; i <= 5; i++) {
            String color = resolve(base + "." + i);
            if (color == null) {
                throw new IllegalArgumentException("Invalid color group: " + group);
            }
            gradient.add(color);
        }

        return Collections.unmodifiableList(gradient);
    }

    /**
     * Gets a random color from a specific group.
     * @param group The color group (e.g., "BLU", "GRN")
     * @return A random hex color from the group
     * @throws IllegalArgumentException if group is invalid
     */
    public String getRandomFromGroup(String group) {
        List<String> gradient = getGroupGradient(group);
        return gradient.get(new Random().nextInt(gradient.size()));
    }

    /**
     * Gets all registered color keys in format "GROUP.NUMBER".
     * @return Unmodifiable set of color keys
     */
    public Set<String> getAvailableKeys() {
        return Collections.unmodifiableSet(namedColors.keySet());
    }

    /**
     * Gets all color group prefixes available.
     * @return Unmodifiable set of group prefixes (e.g., "BLU", "GRN")
     */
    public Set<String> getAvailableGroups() {
        Set<String> groups = new HashSet<>();
        for (String key : namedColors.keySet()) {
            groups.add(key.split("\\.")[0]);
        }
        return Collections.unmodifiableSet(groups);
    }

    /**
     * Validates if a string is a valid hex color code.
     * @param hex The color string to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidHexColor(String hex) {
        return hex != null && hex.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$");
    }

    /**
     * Gets the total number of color variants available.
     * @return Count of all color variants
     */
    public int getTotalColors() {
        return namedColors.size();
    }

    /**
     * Gets a color group name from a key.
     * @param key The color key (e.g., "BLU.1")
     * @return The group name or null if invalid
     */
    public String getGroupFromKey(String key) {
        if (key == null) return null;
        String resolved = resolve(key);
        if (resolved == null) return null;
        return key.split("\\.")[0].toUpperCase();
    }
}