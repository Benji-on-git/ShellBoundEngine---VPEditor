package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRStartGamePacket;

/**
 * Adapter for the StartGame packet (server → client) in Bedrock.
 * Used to initialize the game state after login.
 */
public class BRStartGameAdpt implements BedrockPacketAdapter<BRStartGamePacket> {

    private final BRStartGamePacket packet;

    public BRStartGameAdpt() {
        this.packet = new BRStartGamePacket();
    }

    public BRStartGameAdpt(BRStartGamePacket packet) {
        this.packet = packet;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        throw new UnsupportedOperationException("StartGame is serverbound only and should not be read by server.");
    }

    @Override
    public void handle(UUID playerId) {
        System.out.println("[BRStartGameAdpt] Sent StartGame to player " + playerId + " → " + packet);
        // No-op; this packet is only sent, not received.
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        packet.encode(out);
    }

    @Override
    public byte[] toBytes() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream out = new DataOutputStream(baos)) {

            write(out);
            return baos.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize BRStartGameAdpt", e);
        }
    }

    @Override
    public BRStartGamePacket getPacket() {
        return packet;
    }

    public int getPacketId() {
        return 0x0B; // Update with actual StartGame Bedrock packet ID if required
    }
}
