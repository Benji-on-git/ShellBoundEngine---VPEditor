package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class JavaPacketIdReg {

    // Maps protocol version -> (logical packet name -> numeric packet ID)
    private final Map<Integer, Map<String, Integer>> versionToLogicalId = new HashMap<>();

    // Maps protocol version -> (numeric packet ID -> logical packet name)
    private final Map<Integer, Map<Integer, String>> versionToNumericId = new HashMap<>();

    /** Load or replace the packet ID mapping for a protocol version */
    public void loadProtocolMapping(int protocolVersion, Map<String, Integer> logicalToIdMap) {
        versionToLogicalId.put(protocolVersion, logicalToIdMap);

        // Build reverse map for numeric -> logical
        Map<Integer, String> numericToLogical = new HashMap<>();
        for (Map.Entry<String, Integer> entry : logicalToIdMap.entrySet()) {
            numericToLogical.put(entry.getValue(), entry.getKey());
        }
        versionToNumericId.put(protocolVersion, numericToLogical);
    }

    /** Get numeric ID for a logical packet name under given protocol version */
    public int getNumericId(int protocolVersion, String logicalName) {
        Map<String, Integer> map = versionToLogicalId.get(protocolVersion);
        if (map == null) return -1;
        return map.getOrDefault(logicalName, -1);
    }

    /** Get logical packet name for a numeric ID under given protocol version */
    public String getLogicalName(int protocolVersion, int numericId) {
        Map<Integer, String> map = versionToNumericId.get(protocolVersion);
        if (map == null) return null;
        return map.get(numericId);
    }

    /** Get all supported protocol versions */
    public Set<Integer> getSupportedProtocolVersions() {
        return versionToLogicalId.keySet();
    }

    /** Clear all loaded protocol mappings */
    public void clearAll() {
        versionToLogicalId.clear();
        versionToNumericId.clear();
    }
}
