package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration;

import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only class representing registry data mappings.
 */
public class RegistryDataPacket implements JavaPacket {

    private final Map<String, Map<String, Integer>> registryData = new HashMap<>();

    public Map<String, Map<String, Integer>> getRegistryData() {
        return registryData;
    }

    public void addRegistry(String name, Map<String, Integer> entries) {
        registryData.put(name, entries);
    }
}
