package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;

public class BedrockSniffedPacketRegistry {

    // Singleton instance
    private static final BedrockSniffedPacketRegistry INSTANCE = new BedrockSniffedPacketRegistry();

    // Instance maps (non-static now)
    private final Map<Integer, BedrockSniffedPacket> packetIdToPacket = new HashMap<>();
    private final Map<String, BedrockSniffedPacket> nameToPacket = new HashMap<>();

    // Private constructor to enforce singleton
    private BedrockSniffedPacketRegistry() {}

    // Public static accessor
    public static BedrockSniffedPacketRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Register a packet with its ID, name, and packet info.
     */
    public void register(int packetId, String name, BedrockSniffedPacket packet) {
        if (packet == null) {
            throw new IllegalArgumentException("Cannot register null packet for ID: " + packetId);
        }
        packetIdToPacket.put(packetId, packet);
        nameToPacket.put(name.toLowerCase(), packet); // normalize name for safe lookup
    }

    /**
     * Register a packet with its ID, generating a fallback name.
     */
    public void register(int packetId, BedrockSniffedPacket packet) {
        String fallbackName = "packet_" + packetId;
        register(packetId, fallbackName, packet);
    }

    /**
     * Retrieve a packet by its ID.
     */
    public BedrockSniffedPacket get(int packetId) {
        return packetIdToPacket.get(packetId);
    }

    /**
     * Retrieve a packet by its name (case-insensitive).
     */
    public BedrockSniffedPacket get(String name) {
        if (name == null) return null;
        return nameToPacket.get(name.toLowerCase());
    }

    /**
     * Check if a packet ID is registered.
     */
    public boolean contains(int packetId) {
        return packetIdToPacket.containsKey(packetId);
    }

    /**
     * Check if a packet name is registered.
     */
    public boolean contains(String name) {
        if (name == null) return false;
        return nameToPacket.containsKey(name.toLowerCase());
    }

    /**
     * Returns an unmodifiable map of all packet ID to packet info mappings.
     */
    public Map<Integer, BedrockSniffedPacket> getAll() {
        return Collections.unmodifiableMap(packetIdToPacket);
    }

    /**
     * Clear all registrations.
     */
    public void clear() {
        packetIdToPacket.clear();
        nameToPacket.clear();
    }

    /**
     * Retrieve the packet ID for a given packet class, protocol version, and phase.
     *
     * NOTE: This example assumes BedrockSniffedPacket has methods like getPacketClass(), getProtocolVersion(), getPhase().
     * You must implement these or adjust accordingly.
     *
     * @param packetClass The class of the packet you want the ID for
     * @param protocolVersion The protocol version to match
     * @param phase The phase name to match (e.g., "login", "play")
     * @return The packet ID if found, or -1 if not found
     */
    public int getPacketIdFor(Class<?> packetClass, int protocolVersion, String phase) {
        for (Map.Entry<Integer, BedrockSniffedPacket> entry : packetIdToPacket.entrySet()) {
            BedrockSniffedPacket packet = entry.getValue();
            if (packet.getPacketClass().equals(packetClass)
                    && packet.getProtocolVersion() == protocolVersion
                    && packet.getPhase().equalsIgnoreCase(phase)) {
                return entry.getKey();
            }
        }
        return -1; // Not found
    }
}
