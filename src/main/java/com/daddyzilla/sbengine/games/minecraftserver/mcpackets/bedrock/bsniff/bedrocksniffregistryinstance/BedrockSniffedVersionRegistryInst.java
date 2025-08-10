package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistryinstance;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class BedrockSniffedVersionRegistryInst {

    private final Map<Integer, Object> versions = new HashMap<>();

    /**
     * Register a protocol version with associated version data.
     * @param version Protocol version number, e.g. 1, 2, 389, etc.
     * @param versionData Any data representing this version (could be a class, phase registry, etc.)
     */
    public void registerVersion(int version, Object versionData) {
        if (versionData == null) {
            throw new IllegalArgumentException("Version data cannot be null");
        }
        versions.put(version, versionData);
    }

    /**
     * Retrieve version data by version number.
     * @param version Protocol version number
     * @return The registered data for this version or null if none found
     */
    public Object getVersion(int version) {
        return versions.get(version);
    }

    /**
     * Checks if a version is registered.
     * @param version Protocol version number
     * @return true if registered, false otherwise
     */
    public boolean containsVersion(int version) {
        return versions.containsKey(version);
    }

    /**
     * Returns an unmodifiable view of all registered versions.
     */
    public Map<Integer, Object> getAllVersions() {
        return Collections.unmodifiableMap(versions);
    }

    /**
     * Clears all registered versions.
     */
    public void clear() {
        versions.clear();
    }
}
