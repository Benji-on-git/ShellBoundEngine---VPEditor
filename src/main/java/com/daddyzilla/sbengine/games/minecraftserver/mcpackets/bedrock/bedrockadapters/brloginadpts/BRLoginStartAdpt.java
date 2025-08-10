package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffering.BedrockSniffOrLoad;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedVersionRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BedrockLoginStartPacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class BRLoginStartAdpt implements BedrockPacketAdapter<BedrockLoginStartPacket> {

    private final BedrockLoginStartPacket packet = new BedrockLoginStartPacket();

    @Override
    public void read(DataInputStream in) throws IOException {
        packet.read(in);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        packet.write(out);
    }

    @Override
    public byte[] toBytes() throws IOException {
        return new byte[0]; // Not needed for incoming packets
    }

    @Override
    public void handle(UUID playerId) {
        BedrockNetworkManagerImpl net = BedrockNetworkManagerImpl.getInstance();

        // Extract the protocol version from the login packet
        String protocolId = String.valueOf(packet.getProtocolVersion());
        System.out.println("[Bedrock] Client protocol version: " + protocolId);

        // Sniff this version if we haven't seen it before
        if (!BedrockSniffedVersionRegistry.contains(protocolId)) {
            System.out.println("[Bedrock] Unknown protocol detected. Triggering dynamic sniff...");
            BedrockSniffOrLoad.sniffOrLoad(protocolId);
        }

        // Proceed with normal login logic
        System.out.println("[BRLoginStartAdpt] Login start from: " + packet.getUsername());
        System.out.println("[BRLoginStartAdpt] UUID: " + playerId);

        net.setProtocolState(playerId, SBProtocolState.LOGIN);
        net.registerPlayer(playerId, packet.getUsername());

        net.sendPlayStatus(playerId, 0); // LOGIN_SUCCESS
        net.sendResourcePacks(playerId);
        net.sendStartGamePacket(playerId);
    }

    @Override
    public BedrockLoginStartPacket getPacket() {
        return packet;
    }

    public int getPacketId() {
        return 0x01;
    }
}
