package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login.CommonLoginSuccessPacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.UUID;

/**
 * Custom adapter for CommonLoginSuccessPacket in Bedrock pipeline.
 * This is not part of the native Bedrock protocol but serves as an internal transition signal.
 */
public class BRLoginSuccessAdpt implements BedrockPacketAdapter<CommonLoginSuccessPacket> {

    private final CommonLoginSuccessPacket packet = new CommonLoginSuccessPacket();

    @Override
    public void read(DataInputStream in) {
        // Optional: you may skip read if this is serverbound-only
    }

    @Override
    public void write(DataOutputStream out) {
        try {
            out.writeByte(getPacketId());
            packet.write(out);
        } catch (Exception e) {
            throw new RuntimeException("Failed to write CommonLoginSuccessPacket", e);
        }
    }

    @Override
    public byte[] toBytes() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        write(dos);
        return baos.toByteArray();
    }

    @Override
    public void handle(UUID playerId) {
        System.out.println("[BRLoginSuccessAdpt] Login success for player: " + playerId);
        BedrockNetworkManagerImpl.getInstance().setProtocolState(playerId, SBProtocolState.PLAY);
    }

    @Override
    public CommonLoginSuccessPacket getPacket() {
        return packet;
    }

    @Override
    public int getPacketId() {
        return 0x06; // Custom internal ID; adjust if needed
    }
}
