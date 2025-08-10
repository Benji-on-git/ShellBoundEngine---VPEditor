package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bregistry;

import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPhaseRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedVersionRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistryinstance.BedrockSniffedPacketRegistryInst;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketVersion;

/**
 * Builds the in-memory registries after sniffing a version.
 */
public class BedrockSniffedRegistryBuilder {

    /**
     * Registers all packets, phases, and version metadata from the sniffed version into global registries.
     *
     * @param version The fully sniffed protocol version.
     */
    public static void build(BedrockSniffedPacketVersion version) {
        if (version == null) return;

        // Register all phases
        for (Map.Entry<String, BedrockSniffedPacketPhase> entry : version.getPhases().entrySet()) {
            BedrockSniffedPhaseRegistry.register(entry.getKey(), entry.getValue());
        }

        // Register all packets
        for (BedrockSniffedPacket packet : version.getPackets()) {
            BedrockSniffedPacketRegistryInst.getInstance().register(packet.getPacketId(), packet);
        }

        // Register the version itself
        BedrockSniffedVersionRegistry.register(version);
    }
}
