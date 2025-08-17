package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.sbnetwork.materialidmapper.SBMaterialMapManager;
import com.daddyzilla.sbengine.sbcore.services.sbinventory.SBItem;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

/**
 * Helper class to build Minecraft Java protocol packets.
 * Supports legacy numeric and modern string material IDs,
 * with JSON serialization for modern item format.
 */
public class JavaPacketBuilder {

    private final ByteBuffer buffer;

    // Static factory method for convenience
    public static JavaPacketBuilder create() {
        return new JavaPacketBuilder(512);
    }

    public JavaPacketBuilder(int capacity) {
        buffer = ByteBuffer.allocate(capacity);
    }

    public JavaPacketBuilder writeByte(int value) {
        buffer.put((byte) value);
        return this;
    }

    public JavaPacketBuilder writeShort(int value) {
        buffer.putShort((short) value);
        return this;
    }

    public JavaPacketBuilder writeVarInt(int value) {
        while (true) {
            if ((value & ~0x7F) == 0) {
                buffer.put((byte) value);
                return this;
            }
            buffer.put((byte) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
    }

    public JavaPacketBuilder writeString(String str) {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        writeVarInt(bytes.length);
        buffer.put(bytes);
        return this;
    }

    /**
     * Writes an SBItem to the packet buffer.
     * Supports legacy numeric or modern string IDs.
     * Uses SBJsonElementLogic wrappers for JSON serialization.
     */
    public JavaPacketBuilder writeItem(SBItem item) {
        if (item == null) {
            buffer.putShort((short) -1); // No item indicator
            return this;
        }

        Object materialId = SBMaterialMapManager.getMaterialId(item.getMaterial());

        if (SBMaterialMapManager.isLegacy()) {
            // Legacy numeric ID format
            int numericId = (Integer) materialId;
            writeVarInt(numericId);
            writeByte(item.getAmount());
            // TODO: Write legacy item metadata / NBT if required
        } else {
            // Modern string ID format with JSON serialization
            String stringId = (String) materialId;

            SBJsonObjectLogic json = new SBJsonObjectLogic();
            json.addProperty("id", stringId);
            json.addProperty("Count", (byte) item.getAmount());

            // TODO: Add NBT serialization here if item has metadata or NBT

            String jsonString = json.toJsonString();
            byte[] jsonBytes = jsonString.getBytes(StandardCharsets.UTF_8);

            writeVarInt(jsonBytes.length);
            buffer.put(jsonBytes);
        }

        return this;
    }

    /**
     * Finalizes and returns the byte array of the packet, prefixed with its VarInt length.
     */
    public byte[] build() {
        buffer.flip();
        byte[] packetData = new byte[buffer.limit()];
        buffer.get(packetData);

        // Write packet length as VarInt prefix
        ByteBuffer finalBuffer = ByteBuffer.allocate(packetData.length + 5);
        int length = packetData.length;
        while (true) {
            if ((length & ~0x7F) == 0) {
                finalBuffer.put((byte) length);
                break;
            }
            finalBuffer.put((byte) ((length & 0x7F) | 0x80));
            length >>>= 7;
        }

        finalBuffer.put(packetData);
        finalBuffer.flip();

        byte[] finalBytes = new byte[finalBuffer.limit()];
        finalBuffer.get(finalBytes);
        return finalBytes;
    }

    // Static helpers to build common packets

    public static byte[] buildOpenWindowPacket(byte windowId, String windowType, String windowTitleJson) {
        return JavaPacketBuilder.create()
                .writeVarInt(0x2E) // Open Window packet ID
                .writeByte(windowId)
                .writeString(windowType)
                .writeString(windowTitleJson)
                .build();
    }

    public static byte[] buildWindowItemsPacket(byte windowId, List<SBItem> items) {
        JavaPacketBuilder builder = JavaPacketBuilder.create()
                .writeVarInt(0x30) // Window Items packet ID
                .writeByte(windowId);

        builder.writeVarInt(items.size());
        for (SBItem item : items) {
            builder.writeItem(item);
        }

        return builder.build();
    }

    public static byte[] buildCloseWindowPacket(byte windowId) {
        return JavaPacketBuilder.create()
                .writeVarInt(0x2F) // Close Window packet ID
                .writeByte(windowId)
                .build();
    }
}
