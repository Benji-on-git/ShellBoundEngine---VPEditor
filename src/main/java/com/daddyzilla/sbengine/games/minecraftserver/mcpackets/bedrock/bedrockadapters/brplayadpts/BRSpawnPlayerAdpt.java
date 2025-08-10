package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRSpawnPlayerAdpt implements BedrockPacketAdapter<BRSpawnPlayerAdpt> {

    private int entityId;
    private UUID playerId;
    private double x, y, z;
    private float yaw, pitch;

    public BRSpawnPlayerAdpt() {}

    public BRSpawnPlayerAdpt(int entityId, UUID playerId, double x, double y, double z, float yaw, float pitch) {
        this.entityId = entityId;
        this.playerId = playerId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Not used server-side for this packet
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeVarInt(out, entityId);
        out.writeLong(playerId.getMostSignificantBits());
        out.writeLong(playerId.getLeastSignificantBits());
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeByte((int)(yaw * 256 / 360));
        out.writeByte((int)(pitch * 256 / 360));
    }

    public int getPacketId() {
        return 0x05;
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

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte temp = (byte)(value & 0x7F);
            value >>>= 7;
            if(value != 0) temp |= 0x80;
            out.writeByte(temp);
        } while(value != 0);
    }

    // Getters and setters

    public int getEntityId() { return entityId; }
    public void setEntityId(int entityId) { this.entityId = entityId; }

    public UUID getPlayerId() { return playerId; }
    public void setPlayerId(UUID playerId) { this.playerId = playerId; }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    public float getYaw() { return yaw; }
    public void setYaw(float yaw) { this.yaw = yaw; }

    public float getPitch() { return pitch; }
    public void setPitch(float pitch) { this.pitch = pitch; }

    @Override
    public void handle(UUID playerId) {
        // Optional: logic for when the packet is handled
    }

    @Override
    public BRSpawnPlayerAdpt getPacket() {
        return this;
    }
}
