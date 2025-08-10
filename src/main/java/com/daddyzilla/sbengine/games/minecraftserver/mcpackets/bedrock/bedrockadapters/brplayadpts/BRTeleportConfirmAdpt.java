package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

/**
 * Packet sent by the Bedrock client to confirm teleportation.
 */
public class BRTeleportConfirmAdpt implements BedrockPacketAdapter<BRTeleportConfirmAdpt> {

    private int teleportId;

    public BRTeleportConfirmAdpt() {}

    public BRTeleportConfirmAdpt(int teleportId) {
        this.teleportId = teleportId;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        this.teleportId = readVarInt(in);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, teleportId);
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            dos.writeByte((byte) getPacketId());
;
            write(dos);
            dos.flush();
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[BRTeleportConfirmAdpt] Teleport confirmed from %s (teleportId=%d)%n", playerId, teleportId);
    }

    @Override
    public BRTeleportConfirmAdpt getPacket() {
        return this;
    }

    public int getPacketId() {
        return 0x00; // Update if actual ID differs
    }

    public int getTeleportId() {
        return teleportId;
    }

    public void setTeleportId(int teleportId) {
        this.teleportId = teleportId;
    }

    private int readVarInt(DataInputStream in) throws IOException {
        int result = 0;
        int shift = 0;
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
            byte temp = (byte) (value & 0x7F);
            value >>>= 7;
            if (value != 0) temp |= 0x80;
            out.writeByte(temp);
        } while (value != 0);
    }
}
