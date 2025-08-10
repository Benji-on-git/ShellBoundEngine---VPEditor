package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRPlayerCommandAdpt implements BedrockPacketAdapter<BRPlayerCommandAdpt> {

    private int entityId;
    private int commandId; // 0 = start sneak, 1 = stop sneak, etc.

    public BRPlayerCommandAdpt() {}

    public BRPlayerCommandAdpt(int entityId, int commandId) {
        this.entityId = entityId;
        this.commandId = commandId;
    }

    public int getEntityId() {
        return entityId;
    }
    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public int getCommandId() {
        return commandId;
    }
    public void setCommandId(int commandId) {
        this.commandId = commandId;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        entityId = readVarInt(in);
        commandId = in.readByte();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, entityId);
        out.writeByte(commandId);
    }

    public int getPacketId() {
        return 0x04;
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
            byte temp = (byte)(value & 0x7F);
            value >>>= 7;
            if (value != 0) temp |= 0x80;
            out.writeByte(temp);
        } while (value != 0);
    }

    @Override
    public void handle(UUID playerId) {
        // Optional: Implement logic on packet received
    }

    @Override
    public BRPlayerCommandAdpt getPacket() {
        return this;
    }
}
