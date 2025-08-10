package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPhaseRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBConnection;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

import java.net.InetSocketAddress;
import java.util.UUID;

public class BedrockClientConnection implements SBConnection {

    private final UUID playerId;
    private final InetSocketAddress address;
    private int protocolVersion;
    private SBProtocolState state;
    private BedrockSniffedPacketPhase currentPhase;

    public BedrockClientConnection(UUID playerId, InetSocketAddress address) {
        this.playerId = playerId;
        this.address = address;
        this.state = SBProtocolState.HANDSHAKE;
        this.currentPhase = BedrockSniffedPhaseRegistry.get(state.name());
    }

    @Override
    public UUID getPlayerId() {
        return playerId;
    }

    @Override
    public InetSocketAddress getAddress() {
        return address;
    }

    @Override
    public int getProtocolVersion() {
        return protocolVersion;
    }

    @Override
    public void setProtocolVersion(int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    @Override
    public SBProtocolState getState() {
        return state;
    }

    @Override
    public void setState(SBProtocolState newState) {
        this.state = newState;
        this.currentPhase = BedrockSniffedPhaseRegistry.get(newState.name());
    }

    @Override
    public Object readIncomingPacket(byte[] raw) {
        if (currentPhase == null) {
            throw new IllegalStateException("No packet phase registered for state: " + state.name());
        }
        return BedrockPacketStreamBuilder.readSniffed(raw, currentPhase);
    }
}
