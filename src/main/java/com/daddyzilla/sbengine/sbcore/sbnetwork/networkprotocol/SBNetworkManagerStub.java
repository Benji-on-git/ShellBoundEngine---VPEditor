package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.util.UUID;
import java.util.function.BiConsumer;

/**
 * Stub implementation of SBNetworkManager for testing or disabled environments.
 */
public class SBNetworkManagerStub implements SBNetworkManager {

    @Override
    public void start() {
        System.out.println("[NetworkStub] start() called (no-op)");
    }

    @Override
    public void sendPacket(UUID playerId, byte[] packetData) {
        System.out.println("[NetworkStub] sendPacket() called for " + playerId);
    }

    @Override
    public void setPacketHandler(BiConsumer<UUID, byte[]> handler) {
        System.out.println("[NetworkStub] setPacketHandler() called");
    }

    @Override
    public void setProtocolState(UUID uuid, SBProtocolState state) {
        System.out.println("[NetworkStub] setProtocolState() → " + uuid + " = " + state);
    }

    @Override
    public SBProtocolState getProtocolState(UUID uuid) {
        System.out.println("[NetworkStub] getProtocolState() called for " + uuid);
        return SBProtocolState.DISCONNECTED;
    }

    @Override
    public void removeProtocolState(UUID uuid) {
        System.out.println("[NetworkStub] removeProtocolState() called for " + uuid);
    }
}
