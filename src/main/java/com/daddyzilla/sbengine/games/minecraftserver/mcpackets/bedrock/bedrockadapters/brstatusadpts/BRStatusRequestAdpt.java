package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brstatusadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRStatusRequestAdpt implements BedrockPacketAdapter<BRStatusRequestAdpt> {

    public BRStatusRequestAdpt() {
        // No payload
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // No fields to read
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        // No fields to write
    }

    public int getPacketId() {
        return 0x00;
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {

            dos.writeByte((byte) getPacketId());
; // Write packet ID (or VarInt if required)

            dos.flush();
            return baos.toByteArray();

        }
    }

    @Override
    public void handle(UUID playerId) {
        // Optional: handle status request if needed
    }

    @Override
    public BRStatusRequestAdpt getPacket() {
        return this;
    }
}
