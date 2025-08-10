package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * Represents a sniffed Bedrock version with associated protocol ID,
 * all known packet phases, and all known packets.
 */
public class BedrockSniffedPacketVersion {

    private final String protocolId;
    private final Map<String, BedrockSniffedPacketPhase> phases = new LinkedHashMap<>();
    private final List<BedrockSniffedPacket> packets = new ArrayList<>();

    public BedrockSniffedPacketVersion(String protocolId) {
        this.protocolId = protocolId;
    }

    public String getProtocolId() {
        return protocolId;
    }

    // ----- Phase Management -----

    public void addPhase(BedrockSniffedPacketPhase phase) {
        if (phase != null && phase.getName() != null) {
            phases.put(phase.getName(), phase);
        }
    }

    public boolean hasPhase(String name) {
        return phases.containsKey(name);
    }

    public BedrockSniffedPacketPhase getPhase(String name) {
        return phases.get(name);
    }

    public Map<String, BedrockSniffedPacketPhase> getPhases() {
        return phases;
    }

    // ----- Packet Management -----

    public void addPacket(BedrockSniffedPacket packet) {
        if (packet != null) {
            packets.add(packet);
        }
    }

    public List<BedrockSniffedPacket> getPackets() {
        return packets;
    }

    public boolean hasPacketWithId(int id) {
        return packets.stream().anyMatch(p -> p.getPacketId() == id);
    }

    @Override
    public String toString() {
        return "BedrockSniffedPacketVersion{" +
                "protocolId='" + protocolId + '\'' +
                ", phases=" + phases.keySet() +
                ", packets=" + packets.size() +
                '}';
    }
}
