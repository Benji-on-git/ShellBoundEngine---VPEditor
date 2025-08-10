package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Represents a raw or dynamic sniffed Bedrock packet.
 * Can be used both during sniffing and for sending runtime-built packets.
 */
public class BedrockSniffedPacket {

    private int packetId;
    private String name;
    private String phase;  // phase of the protocol, e.g. "login"
    private int protocolVersion;  // protocol version this packet corresponds to
    private Class<?> packetClass; // actual Java class of the packet

    private int length;
    private byte[] raw;

    // Dynamic fields for constructed or replayed packets
    private final Map<String, Object> fields = new HashMap<>();

    public BedrockSniffedPacket() {
        // No-arg constructor for dynamic creation
    }

    public BedrockSniffedPacket(int packetId, String phase, int protocolVersion, Class<?> packetClass, int length, byte[] raw) {
        this.packetId = packetId;
        this.phase = phase;
        this.protocolVersion = protocolVersion;
        this.packetClass = packetClass;
        this.length = length;
        this.raw = raw;
    }

    // Getters and setters
    public int getPacketId() { return packetId; }
    public void setPacketId(int packetId) { this.packetId = packetId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhase() { return phase; }
    public void setPhase(String phase) { this.phase = phase; }

    public int getProtocolVersion() { return protocolVersion; }
    public void setProtocolVersion(int protocolVersion) { this.protocolVersion = protocolVersion; }

    public Class<?> getPacketClass() { return packetClass; }
    public void setPacketClass(Class<?> packetClass) { this.packetClass = packetClass; }

    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }

    public byte[] getRaw() { return raw; }
    public void setRaw(byte[] raw) { this.raw = raw; }

    // Dynamic Field Access
    public void setField(String key, Object value) { fields.put(key, value); }
    public Object getField(String key) { return fields.get(key); }
    public boolean hasField(String key) { return fields.containsKey(key); }
    public Map<String, Object> getAllFields() { return fields; }

    // === Serialization to bytes ===
    public byte[] toBytes() throws IOException {
        if (raw != null && raw.length > 0) {
            return raw;
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {

            dos.writeByte(packetId); // Write packet ID

            // Write all dynamic fields
            for (Map.Entry<String, Object> entry : fields.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();

                dos.writeUTF(key); // Field name

                if (value instanceof Integer i) {
                    dos.writeByte(0x01);
                    dos.writeInt(i);
                } else if (value instanceof String s) {
                    dos.writeByte(0x02);
                    dos.writeUTF(s);
                } else if (value instanceof Float f) {
                    dos.writeByte(0x03);
                    dos.writeFloat(f);
                } else if (value instanceof Double d) {
                    dos.writeByte(0x04);
                    dos.writeDouble(d);
                } else if (value instanceof Boolean b) {
                    dos.writeByte(0x05);
                    dos.writeBoolean(b);
                } else if (value instanceof UUID u) {
                    dos.writeByte(0x06);
                    dos.writeLong(u.getMostSignificantBits());
                    dos.writeLong(u.getLeastSignificantBits());
                } else {
                    dos.writeByte(0x00); // Unknown type
                }
            }

            return baos.toByteArray();
        }
    }

    // === JSON Serialization using SBJson ===
    public SBJsonObjectLogic toJson() {
        SBJsonObjectLogic json = new SBJsonObjectLogic();

        json.addProperty("packetId", packetId);
        json.addProperty("name", name != null ? name : "");
        json.addProperty("phase", phase != null ? phase : "");
        json.addProperty("protocolVersion", protocolVersion);
        json.addProperty("length", length);

        json.addProperty("packetClass", packetClass != null ? packetClass.getName() : "");

        // Serialize dynamic fields as nested JSON object
        SBJsonObjectLogic fieldsJson = new SBJsonObjectLogic();
        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            String key = entry.getKey();
            Object val = entry.getValue();
            if (val == null) {
                fieldsJson.addProperty(key, "null");
            } else if (val instanceof Number || val instanceof Boolean) {
                fieldsJson.addProperty(key, val.toString());
            } else if (val instanceof String) {
                fieldsJson.addProperty(key, (String) val);
            } else {
                // For unsupported types fallback to string
                fieldsJson.addProperty(key, val.toString());
            }
        }
        json.add("fields", fieldsJson);

        return json;
    }

    public static BedrockSniffedPacket fromJson(SBJsonObjectLogic json) {
        BedrockSniffedPacket packet = new BedrockSniffedPacket();

        packet.packetId = json.getAsIntOrDefault("packetId", 0);
        packet.name = json.getAsStringOrDefault("name", "");
        packet.phase = json.getAsStringOrDefault("phase", "");
        packet.protocolVersion = json.getAsIntOrDefault("protocolVersion", 0);
        packet.length = json.getAsIntOrDefault("length", 0);

        String className = json.getAsStringOrDefault("packetClass", "");
        if (!className.isEmpty()) {
            try {
                packet.packetClass = Class.forName(className);
            } catch (ClassNotFoundException e) {
                // You may want to log this exception or handle it accordingly
                e.printStackTrace();
            }
        }

        if (json.has("fields")) {
            SBJsonObjectLogic fieldsJson = json.getAsObject("fields");
            for (Map.Entry<String, SBJsonElementLogic> entry : fieldsJson.toList()) {
                String key = entry.getKey();
                SBJsonElementLogic valLogic = entry.getValue();
                String valStr = valLogic.getAsStringOrDefault("");
                packet.fields.put(key, valStr);
            }
        }

        return packet;
    }
}
