package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaconfigurationadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration.UpdateEnabledFeaturesPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Adapter for sending list of enabled optional features to the client.
 */
public class JavaUpdateEnabledFeaturesAdpt extends JavaPacketAdapter<UpdateEnabledFeaturesPacket> {

    public JavaUpdateEnabledFeaturesAdpt() {
        super(new UpdateEnabledFeaturesPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.getEnabledFeatures().clear();
        int count = readVarInt(in);
        for (int i = 0; i < count; i++) {
            core.getEnabledFeatures().add(readString(in));
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, core.getEnabledFeatures().size());
        for (String feature : core.getEnabledFeatures()) {
            writeString(out, feature);
        }
    }

    @Override
    public void handle(UUID sessionId) {
        System.out.println("JavaUpdateEnabledFeaturesAdpt executed for session: " + sessionId);
    }

    // Utility methods for varint and string
    private int readVarInt(DataInputStream in) throws IOException {
        int numRead = 0;
        int result = 0;
        byte read;
        do {
            read = in.readByte();
            int value = (read & 0b01111111);
            result |= (value << (7 * numRead));
            numRead++;
            if (numRead > 5) throw new IOException("VarInt too big");
        } while ((read & 0b10000000) != 0);
        return result;
    }

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    private String readString(DataInputStream in) throws IOException {
        int len = readVarInt(in);
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
