package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.CommonBossBarPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaBossBarAdpt extends JavaPacketAdapter<CommonBossBarPacket> {

    public JavaBossBarAdpt() {
        super(new CommonBossBarPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonBossBarPacket packet = getCorePacket();

        long msb = in.readLong();
        long lsb = in.readLong();
        packet.setBossBarId(new UUID(msb, lsb));

        packet.setAction(in.readByte());

        if (packet.getAction() == 0) { // Add BossBar
            packet.setTitle(readString(in));
            packet.setHealth(in.readFloat());
            packet.setColor(in.readByte());
            packet.setOverlay(in.readByte());
            packet.setFlags(in.readByte());
        } else if (packet.getAction() == 1) { // Remove BossBar
            // No additional data
        } else if (packet.getAction() == 2) { // Update Health
            packet.setHealth(in.readFloat());
        } else if (packet.getAction() == 3) { // Update Title
            packet.setTitle(readString(in));
        } else if (packet.getAction() == 4) { // Update Style
            packet.setColor(in.readByte());
            packet.setOverlay(in.readByte());
        } else if (packet.getAction() == 5) { // Update Flags
            packet.setFlags(in.readByte());
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonBossBarPacket packet = getCorePacket();

        UUID uuid = packet.getBossBarId();
        out.writeLong(uuid.getMostSignificantBits());
        out.writeLong(uuid.getLeastSignificantBits());

        out.writeByte(packet.getAction());

        if (packet.getAction() == 0) { // Add BossBar
            writeString(out, packet.getTitle());
            out.writeFloat(packet.getHealth());
            out.writeByte(packet.getColor());
            out.writeByte(packet.getOverlay());
            out.writeByte(packet.getFlags());
        } else if (packet.getAction() == 1) { // Remove BossBar
            // No additional data
        } else if (packet.getAction() == 2) { // Update Health
            out.writeFloat(packet.getHealth());
        } else if (packet.getAction() == 3) { // Update Title
            writeString(out, packet.getTitle());
        } else if (packet.getAction() == 4) { // Update Style
            out.writeByte(packet.getColor());
            out.writeByte(packet.getOverlay());
        } else if (packet.getAction() == 5) { // Update Flags
            out.writeByte(packet.getFlags());
        }
    }

    private String readString(DataInputStream in) throws IOException {
        int length = readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    private int readVarInt(DataInputStream in) throws IOException {
        int numRead = 0;
        int result = 0;
        byte read;
        do {
            read = in.readByte();
            int value = (read & 0b01111111);
            result |= (value << (7 * numRead));

            numRead++;
            if (numRead > 5) {
                throw new IOException("VarInt is too big");
            }
        } while ((read & 0b10000000) != 0);

        return result;
    }

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte temp = (byte) (value & 0b01111111);
            value >>>= 7;
            if (value != 0) {
                temp |= 0b10000000;
            }
            out.writeByte(temp);
        } while (value != 0);
    }
}
