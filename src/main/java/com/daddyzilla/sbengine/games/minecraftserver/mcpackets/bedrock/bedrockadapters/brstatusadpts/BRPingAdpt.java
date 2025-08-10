package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brstatusadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRPingAdpt implements BedrockPacketAdapter<BRPingAdpt> {

    private long payload;

    public BRPingAdpt() {
        // Default constructor for reading packets
    }

    public BRPingAdpt(long payload) {
        this.payload = payload;
    }

    public long getPayload() {
        return payload;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        this.payload = in.readLong();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeLong(payload);
    }

    public int getPacketId() {
        return 0x01; // Standard packet ID for Ping in Mojang's login/status
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            dos.writeByte((byte) getPacketId());
;  // Or writeVarInt if needed
            write(dos);
            dos.flush();
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        // Optional: add handling logic if needed
    }

    @Override
    public BRPingAdpt getPacket() {
        return this;
    }
}
