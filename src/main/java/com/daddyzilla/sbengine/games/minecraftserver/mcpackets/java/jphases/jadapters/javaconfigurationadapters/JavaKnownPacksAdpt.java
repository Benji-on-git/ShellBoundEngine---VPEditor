package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaconfigurationadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration.KnownPacksPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaKnownPacksAdpt extends JavaPacketAdapter<KnownPacksPacket> {

    public JavaKnownPacksAdpt() {
        super(new KnownPacksPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int count = readVarInt(in);
        core.getSelectedPacks().clear();
        for (int i = 0; i < count; i++) {
            core.getSelectedPacks().add(readString(in));
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, core.getSelectedPacks().size());
        for (String pack : core.getSelectedPacks()) {
            writeString(out, pack);
        }
    }

    @Override
    public void handle(UUID sessionId) {
        System.out.println("JavaKnownPacksAdpt received from session: " + sessionId);
        // Add any server-side logic if needed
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

    private String readString(DataInputStream in) throws IOException {
        int length = readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
