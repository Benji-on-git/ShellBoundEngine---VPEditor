package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brstatusadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRPlayStatusPacket;

public class BRPlayStatusAdpt implements BedrockPacketAdapter<BRPlayStatusPacket> {

    private final BRPlayStatusPacket packet;

    public BRPlayStatusAdpt() {
        this.packet = new BRPlayStatusPacket();
    }

    public BRPlayStatusAdpt(BRPlayStatusPacket packet) {
        this.packet = packet;
    }

    public BRPlayStatusAdpt(BRPlayStatusPacket.Status status) {
        this.packet = new BRPlayStatusPacket(status);
    }

    public BRPlayStatusAdpt(int statusCode) {
        this.packet = new BRPlayStatusPacket(BRPlayStatusPacket.Status.fromCode(statusCode));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int code = in.readInt();
        packet.setStatus(BRPlayStatusPacket.Status.fromCode(code));
    }

    @Override
    public void handle(UUID playerId) {
        System.out.println("[PlayStatus] Sent to player " + playerId + " -> " + packet.getStatus());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId()); // Packet ID for PlayStatus
        out.writeInt(packet.getStatus().getCode());
    }

    @Override
    public byte[] toBytes() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream out = new DataOutputStream(baos)) {
            write(out);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize BRPlayStatusAdpt", e);
        }
    }

    @Override
    public BRPlayStatusPacket getPacket() {
        return packet;
    }

    @Override
    public int getPacketId() {
        int protocolVersion = getCurrentProtocolVersion();
        String phase = getCurrentPhase();

        return BedrockSniffedPacketRegistry.getInstance()
            .getPacketIdFor(BRPlayStatusPacket.class, protocolVersion, phase);
    }

    // These methods should NOT be private since getPacketId() calls them
    int getCurrentProtocolVersion() {
        return 1;  // default or replace with actual logic
    }

    String getCurrentPhase() {
        return "login";  // default or replace with actual logic
    }
}
