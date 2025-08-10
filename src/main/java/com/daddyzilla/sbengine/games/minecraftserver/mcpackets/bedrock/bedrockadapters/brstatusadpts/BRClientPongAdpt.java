package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brstatusadpts;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class BRClientPongAdpt implements BedrockPacketAdapter<BRClientPongAdpt> {

    private long pingId;

    public BRClientPongAdpt() {}

    @Override
    public void read(DataInputStream in) throws IOException {
        this.pingId = in.readLong();
    }

    @Override
    public void write(DataOutputStream out) {
        // Not used for incoming packets
    }

    @Override
    public byte[] toBytes() {
        return new byte[0]; // Not used for incoming packets
    }

    @Override
    public void handle(UUID playerId) {
        System.out.println("[Client Pong] Received pong from: " + playerId + " | Ping ID: " + pingId);
        BedrockNetworkManagerImpl.getInstance().setProtocolState(playerId, SBProtocolState.LOGIN);
    }

    @Override
    public BRClientPongAdpt getPacket() {
        return this;
    }

    @Override
    public int getPacketId() {
        throw new UnsupportedOperationException("Packet ID is dynamic and resolved via sniffer");
    }
}
