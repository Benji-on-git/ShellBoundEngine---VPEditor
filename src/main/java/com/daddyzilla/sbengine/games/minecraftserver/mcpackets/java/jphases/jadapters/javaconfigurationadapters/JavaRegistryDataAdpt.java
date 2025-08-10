package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaconfigurationadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration.RegistryDataPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaRegistryDataAdpt extends JavaPacketAdapter<RegistryDataPacket> {

    public JavaRegistryDataAdpt() {
        super(new RegistryDataPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.getRegistryData().clear();

        int registryCount = readVarInt(in);
        for (int i = 0; i < registryCount; i++) {
            String registryName = readString(in);
            int entryCount = readVarInt(in);

            Map<String, Integer> entries = new HashMap<>();
            for (int j = 0; j < entryCount; j++) {
                String key = readString(in);
                int id = readVarInt(in);
                entries.put(key, id);
            }
            core.addRegistry(registryName, entries);
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        Map<String, Map<String, Integer>> registryData = core.getRegistryData();

        writeVarInt(out, registryData.size());
        for (Map.Entry<String, Map<String, Integer>> regEntry : registryData.entrySet()) {
            writeString(out, regEntry.getKey());
            Map<String, Integer> entries = regEntry.getValue();

            writeVarInt(out, entries.size());
            for (Map.Entry<String, Integer> entry : entries.entrySet()) {
                writeString(out, entry.getKey());
                writeVarInt(out, entry.getValue());
            }
        }
    }

    @Override
    public void handle(UUID sessionId) {
        System.out.println("JavaRegistryDataAdpt sent for session: " + sessionId);
        // No action usually needed — server sends this to inform client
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
