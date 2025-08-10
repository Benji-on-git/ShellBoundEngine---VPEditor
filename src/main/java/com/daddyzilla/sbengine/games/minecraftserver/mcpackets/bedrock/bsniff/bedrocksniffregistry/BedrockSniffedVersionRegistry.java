package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketVersion;

public class BedrockSniffedVersionRegistry {

    private static final Map<String, BedrockSniffedPacketVersion> versions = new HashMap<>();

    public static void register(BedrockSniffedPacketVersion version) {
        if (version == null || version.getProtocolId() == null) {
            throw new IllegalArgumentException("Invalid version or protocol ID.");
        }
        versions.put(version.getProtocolId(), version);
    }

    public static BedrockSniffedPacketVersion get(String protocolId) {
        return versions.get(protocolId);
    }

    public static boolean contains(String protocolId) {
        return versions.containsKey(protocolId);
    }

    public static Map<String, BedrockSniffedPacketVersion> getAll() {
        return Collections.unmodifiableMap(versions);
    }

    public static void clear() {
        versions.clear();
    }
}
