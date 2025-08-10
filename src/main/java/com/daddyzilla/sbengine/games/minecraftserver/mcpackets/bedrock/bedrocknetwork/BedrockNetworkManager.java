package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import java.util.UUID;

/**
 * Interface for sending raw Minecraft packets to Bedrock clients.
 */
public interface BedrockNetworkManager {
    void sendPacket(UUID playerId, byte[] packetData);
}
