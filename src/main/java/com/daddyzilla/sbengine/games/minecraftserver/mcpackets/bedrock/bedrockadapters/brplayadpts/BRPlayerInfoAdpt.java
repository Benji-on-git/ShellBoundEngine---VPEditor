package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRPlayerInfoAdpt implements BedrockPacketAdapter<BRPlayerInfoAdpt> {

    private UUID uuid;
    private String username;

    public BRPlayerInfoAdpt() {}

    public BRPlayerInfoAdpt(UUID uuid, String username) {
        this.uuid = uuid;
        this.username = username;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Not used — client doesn't send this packet
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, 0); // Action: ADD_PLAYER
        writeVarInt(out, 1); // Number of players

        out.writeLong(uuid.getMostSignificantBits());
        out.writeLong(uuid.getLeastSignificantBits());

        writeVarInt(out, username.length());
        out.writeBytes(username);

        // Properties: 0 (none)
        writeVarInt(out, 0);

        writeVarInt(out, 1);  // Gamemode (1 = Creative)
        writeVarInt(out, 0);  // Ping
        out.writeBoolean(false); // No display name
    }

    public int getPacketId() {
        return 0x34; // Player Info packet ID for 1.20.4
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            writeVarInt(dos, getPacketId());
            write(dos);
            dos.flush();
            return baos.toByteArray();
        }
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
        // Optional: handle packet-specific logic
    }

    @Override
    public BRPlayerInfoAdpt getPacket() {
        return this;
    }
}
