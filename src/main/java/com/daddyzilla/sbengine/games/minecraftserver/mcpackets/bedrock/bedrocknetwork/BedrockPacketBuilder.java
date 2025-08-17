package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.sbnetwork.materialidmapper.SBMaterialMapManager;

/**
 * Helper class to build Minecraft protocol packets for Bedrock edition.
 * Supports both legacy numeric and modern string material IDs via MaterialMapManager,
 * including modern JSON item serialization.
 */
public class BedrockPacketBuilder {

    private ByteBuffer buffer;

    public BedrockPacketBuilder(int capacity) {
        buffer = ByteBuffer.allocate(capacity);
    }

    public BedrockPacketBuilder writeByte(int value) {
        buffer.put((byte) value);
        return this;
    }

    public BedrockPacketBuilder writeShort(int value) {
        buffer.putShort((short) value);
        return this;
    }

    public BedrockPacketBuilder writeVarInt(int value) {
        while (true) {
            if ((value & ~0x7F) == 0) {
                buffer.put((byte) value);
                return this;
            }
            buffer.put((byte) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
    }

    public BedrockPacketBuilder writeString(String str) {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        writeVarInt(bytes.length);
        buffer.put(bytes);
        return this;
    }

    /**
     * Writes an SBItem to the buffer, handling legacy numeric IDs or modern JSON string IDs.
     */
    public BedrockPacketBuilder writeItem(com.daddyzilla.sbengine.sbcore.services.sbinventory.SBItem item) {
        if (item == null) {
            buffer.putShort((short) -1); // no item
            return this;
        }

    Object materialId = SBMaterialMapManager.getMaterialId(item.getMaterial());

    if (SBMaterialMapManager.isLegacy()) {
        // Legacy numeric ID
        int numericId = (Integer) materialId;
        writeVarInt(numericId);
        writeByte(item.getAmount());
        // TODO: Write legacy NBT if applicable
    } else {
        // Modern string ID with JSON serialization
        String stringId = (String) materialId;

        SBJsonObjectData json = new SBJsonObjectData();
        json.add("id", new SBJsonPrimitiveData(stringId));
        json.add("Count", new SBJsonPrimitiveData((byte) item.getAmount()));

        // TODO: Add NBT data as JSON if supported, e.g. json.add("tag", nbtJsonElement);

        String jsonString = new SBJsonObjectLogic(json).toJsonString(); // ✅ Wrapped for logic serialization
        byte[] jsonBytes = jsonString.getBytes(StandardCharsets.UTF_8);

        writeVarInt(jsonBytes.length);
        buffer.put(jsonBytes);
    }

    return this;
    
    }

    public byte[] build() {
        buffer.flip();
        byte[] data = new byte[buffer.limit()];
        buffer.get(data);
        return data;
    }

    // Static convenience methods for common packets

    public static byte[] buildOpenWindowPacket(byte windowId, String windowType, String windowTitleJson) {
        BedrockPacketBuilder builder = new BedrockPacketBuilder(512);
        builder.writeVarInt(0x2E) // OpenWindow packet ID (example)
               .writeByte(windowId)
               .writeString(windowType)
               .writeString(windowTitleJson);
        return builder.build();
    }

    public static byte[] buildWindowItemsPacket(byte windowId, java.util.List<com.daddyzilla.sbengine.sbcore.services.sbinventory.SBItem> items) {
        BedrockPacketBuilder builder = new BedrockPacketBuilder(1024);
        builder.writeVarInt(0x30) // WindowItems packet ID (example)
               .writeByte(windowId);
        builder.writeVarInt(items.size());
        for (com.daddyzilla.sbengine.sbcore.services.sbinventory.SBItem item : items) {
            builder.writeItem(item);
        }
        return builder.build();
    }

    public static byte[] buildCloseWindowPacket(byte windowId) {
        BedrockPacketBuilder builder = new BedrockPacketBuilder(16);
        builder.writeVarInt(0x2F) // CloseWindow packet ID (example)
               .writeByte(windowId);
        return builder.build();
    }
}
