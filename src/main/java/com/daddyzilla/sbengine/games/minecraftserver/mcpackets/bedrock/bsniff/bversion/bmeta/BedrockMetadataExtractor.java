package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bmeta;

import java.io.File;
import java.util.List;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketVersion;

/**
 * Interface for extracting Bedrock protocol metadata from a server JAR.
 * Each implementation should return a complete BedrockSniffedPacketVersion object.
 */
public interface BedrockMetadataExtractor {

    /**
     * Extract metadata from the given JAR file and return a fully parsed protocol version.
     *
     * @param protocolId Protocol version ID (e.g., "589", "594", etc.)
     * @param jarFile    The Bedrock server JAR file to extract from.
     * @return A fully populated BedrockSniffedPacketVersion.
     * @throws Exception if extraction fails.
     */
    BedrockSniffedPacketVersion extract(String protocolId, File jarFile) throws Exception;

    /**
     * Optional: for future enhancements – provides access to extracted phases.
     */
    default Map<String, BedrockSniffedPacketPhase> getExtractedPhases() {
        return Map.of();
    }

    /**
     * Optional: for future enhancements – provides access to all sniffed packets.
     */
    default List<BedrockSniffedPacket> getExtractedPackets() {
        return List.of();
    }
}
