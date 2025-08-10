package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRChatMessageAdpt implements BedrockPacketAdapter<BRChatMessageAdpt> {

    private String message;

    public BRChatMessageAdpt() {}

    public BRChatMessageAdpt(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    // Added setter for adapter use
    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int length = readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        message = new String(bytes, "UTF-8");
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        byte[] bytes = message.getBytes("UTF-8");
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    public int getPacketId() {
        return 0x03;
    }

    @Override
    public void handle(UUID playerId) {
        // Handle chat message logic, e.g., broadcast or log
        System.out.println("[BRChatMessageAdpt] Player " + playerId + ": " + message);
    }

    @Override
    public BRChatMessageAdpt getPacket() {
        return this;
    }

    @Override
    public byte[] toBytes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        dos.writeByte((byte) getPacketId());
;
        write(dos);
        dos.flush();
        return baos.toByteArray();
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
}
