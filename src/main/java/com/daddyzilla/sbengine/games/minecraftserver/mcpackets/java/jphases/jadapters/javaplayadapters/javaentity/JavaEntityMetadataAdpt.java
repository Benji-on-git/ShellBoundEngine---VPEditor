package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaentity;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity.CommonEntityMetadataPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaEntityMetadataAdpt extends JavaPacketAdapter<CommonEntityMetadataPacket> {

    public JavaEntityMetadataAdpt() {
        super(new CommonEntityMetadataPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonEntityMetadataPacket packet = getCorePacket();

        packet.setEntityId(readVarInt(in));

        List<CommonEntityMetadataPacket.MetadataEntry> metadata = new ArrayList<>();

        while (true) {
            int index = in.readUnsignedByte();
            if (index == 0xFF) break; // 0xFF indicates end of metadata

            int typeId = in.readUnsignedByte();

            CommonEntityMetadataPacket.MetadataEntry entry;

            switch (typeId) {
                case 0: // Byte
                    byte b = in.readByte();
                    entry = new CommonEntityMetadataPacket.ByteEntry(index, b);
                    break;
                case 1: // VarInt (Int)
                    int intValue = readVarInt(in);
                    entry = new CommonEntityMetadataPacket.IntEntry(index, intValue);
                    break;
                case 2: // Float
                    float f = in.readFloat();
                    entry = new CommonEntityMetadataPacket.FloatEntry(index, f);
                    break;
                case 3: // String
                    String str = readString(in);
                    entry = new CommonEntityMetadataPacket.StringEntry(index, str);
                    break;
                case 7: // Boolean
                    boolean bool = in.readBoolean();
                    entry = new CommonEntityMetadataPacket.BooleanEntry(index, bool);
                    break;
                // Add cases here for other types like Item, Position, UUID etc.
                default:
                    throw new IOException("Unknown metadata type ID: " + typeId);
            }

            metadata.add(entry);
        }

        packet.setMetadata(metadata);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonEntityMetadataPacket packet = getCorePacket();

        writeVarInt(out, packet.getEntityId());

        for (CommonEntityMetadataPacket.MetadataEntry entry : packet.getMetadata()) {
            out.writeByte(entry.getIndex());

            switch (entry.getType()) {
                case BYTE:
                    out.writeByte((Byte) entry.getValue());
                    break;
                case INT:
                    writeVarInt(out, (Integer) entry.getValue());
                    break;
                case FLOAT:
                    out.writeFloat((Float) entry.getValue());
                    break;
                case STRING:
                    writeString(out, (String) entry.getValue());
                    break;
                case BOOLEAN:
                    out.writeBoolean((Boolean) entry.getValue());
                    break;
                // Add cases here for other types
                default:
                    throw new IOException("Unsupported metadata type: " + entry.getType());
            }
        }

        out.writeByte(0xFF); // End of metadata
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

    private String readString(DataInputStream in) throws IOException {
        int length = readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, "UTF-8");
    }

    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes("UTF-8");
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
