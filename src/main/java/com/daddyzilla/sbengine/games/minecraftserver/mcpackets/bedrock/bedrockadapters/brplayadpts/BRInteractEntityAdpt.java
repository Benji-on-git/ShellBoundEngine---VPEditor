package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRInteractEntityAdpt implements BedrockPacketAdapter<BRInteractEntityAdpt> {

    private int entityId;

    public BRInteractEntityAdpt() {}

    public BRInteractEntityAdpt(int entityId) {
        this.entityId = entityId;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        entityId = readVarInt(in);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, entityId);
    }

    public int getPacketId() {
        return 0x0A;
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            dos.writeByte((byte) getPacketId());
;
            write(dos);
            dos.flush();
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        // Implement packet handling logic here if needed
    }

    @Override
    public BRInteractEntityAdpt getPacket() {
        return this;
    }

    private int readVarInt(DataInputStream in) throws IOException {
        int result = 0, shift = 0;
        byte b;
        do {
            b = in.readByte();
            result |= (b & 0x7F) << shift;
            shift += 7;
        } while ((b & 0x80) != 0);
        return result;
    }

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte b = (byte)(value & 0x7F);
            value >>>= 7;
            if (value != 0) b |= 0x80;
            out.writeByte(b);
        } while (value != 0);
    }
}
