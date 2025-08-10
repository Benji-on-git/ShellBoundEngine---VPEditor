package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brstatusadpts.BRPlayStatusAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRLoginPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRPlayStatusPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRStartGamePacket;

/**
 * Handles Bedrock login packets.
 */
public class BRLoginAdpt implements BedrockPacketAdapter<BRLoginPacket> {

    private final BRLoginPacket packet = new BRLoginPacket();

    @Override
    public void read(DataInputStream in) throws IOException {
        packet.decode(in); // decode JWT or similar data
    }

    @Override
    public void handle(UUID playerId) {
        System.out.println("[Login] Received JWT from player " + playerId);
        System.out.println("[Login] JWT Token: " + packet.getJwt());

        // ✅ Step 1: Send LOGIN_SUCCESS
        BedrockNetworkManagerImpl.sendTo(playerId,
                new BRPlayStatusAdpt(BRPlayStatusPacket.Status.LOGIN_SUCCESS));

        // ✅ Step 2: Send StartGame
        BRStartGamePacket start = new BRStartGamePacket();
        start.setSpawn(0, 100, 0, 0f, 0f);
        start.setLevelName("Flat World");
        BedrockNetworkManagerImpl.sendTo(playerId, new BRStartGameAdpt(start));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        throw new UnsupportedOperationException("Server does not send BRLoginPacket.");
    }

    @Override
    public byte[] toBytes() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream out = new DataOutputStream(baos)) {
            write(out);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize BRLoginPacket", e);
        }
    }

    @Override
    public BRLoginPacket getPacket() {
        return packet;
    }

    public int getPacketId() {
        return 0x01; // Make sure this matches Bedrock login packet ID
    }
}
