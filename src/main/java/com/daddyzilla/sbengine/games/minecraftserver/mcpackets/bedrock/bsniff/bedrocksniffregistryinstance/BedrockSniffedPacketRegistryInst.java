package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistryinstance;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;

public class BedrockSniffedPacketRegistryInst {

    // Singleton instance
    private static final BedrockSniffedPacketRegistryInst INSTANCE = new BedrockSniffedPacketRegistryInst();

    // Maps packet IDs to packet info
    private final Map<Integer, BedrockSniffedPacket> packetIdToPacket = new HashMap<>();
    // Maps packet names (lowercase) to packet info
    private final Map<String, BedrockSniffedPacket> nameToPacket = new HashMap<>();

    // Private constructor for singleton
    private BedrockSniffedPacketRegistryInst() {
        // Optionally initialize default packets here
    }

    // Singleton accessor
    public static BedrockSniffedPacketRegistryInst getInstance() {
        return INSTANCE;
    }

    public void register(int packetId, String name, BedrockSniffedPacket packet) {
        if (packet == null) {
            throw new IllegalArgumentException("Cannot register null packet for ID: " + packetId);
        }
        packetIdToPacket.put(packetId, packet);
        nameToPacket.put(name.toLowerCase(), packet);
    }

    public void register(int packetId, BedrockSniffedPacket packet) {
        String fallbackName = "packet_" + packetId;
        register(packetId, fallbackName, packet);
    }

    public BedrockSniffedPacket get(int packetId) {
        return packetIdToPacket.get(packetId);
    }

    public BedrockSniffedPacket get(String name) {
        if (name == null) return null;
        return nameToPacket.get(name.toLowerCase());
    }

    public boolean contains(int packetId) {
        return packetIdToPacket.containsKey(packetId);
    }

    public boolean contains(String name) {
        if (name == null) return false;
        return nameToPacket.containsKey(name.toLowerCase());
    }

    public Map<Integer, BedrockSniffedPacket> getAll() {
        return Collections.unmodifiableMap(packetIdToPacket);
    }

    public void clear() {
        packetIdToPacket.clear();
        nameToPacket.clear();
    }

    /**
     * Find packet ID by packet class, protocol version, and phase.
     * 
     * Note: Your BedrockSniffedPacket class must implement these methods:
     *   - Class<?> getPacketClass()
     *   - int getProtocolVersion()
     *   - String getPhase()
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
