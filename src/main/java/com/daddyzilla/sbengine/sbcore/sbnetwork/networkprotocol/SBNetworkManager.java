package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.io.IOException;
import java.util.UUID;
import java.util.function.BiConsumer;

public interface SBNetworkManager {
    void start() throws IOException;
    void sendPacket(UUID playerId, byte[] packetData);
    void setPacketHandler(BiConsumer<UUID, byte[]> handler);
    void setProtocolState(UUID uuid, SBProtocolState state);
    SBProtocolState getProtocolState(UUID uuid);
    void removeProtocolState(UUID uuid);
}