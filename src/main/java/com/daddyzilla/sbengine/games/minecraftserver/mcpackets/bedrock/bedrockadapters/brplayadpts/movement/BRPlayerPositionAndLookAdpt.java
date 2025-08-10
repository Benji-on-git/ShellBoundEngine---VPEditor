package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

/**
 * Bedrock Position and Look packet (Server → Client).
 * Used to teleport or correct player position.
 */
public class BRPlayerPositionAndLookAdpt implements BedrockPacketAdapter<BRPlayerPositionAndLookAdpt> {

    private double x, y, z;
    private float yaw, pitch;
    private final byte flags = 0x00; // Absolute position
    private final int teleportId = 1;

    public BRPlayerPositionAndLookAdpt() {}

    public BRPlayerPositionAndLookAdpt(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void read(DataInputStream in) {
        // No-op: server → client only
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId());
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
        out.writeByte(flags);
        writeVarInt(out, teleportId);
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            write(dos);
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[BRPlayerPositionAndLookAdpt] Teleporting %s to (%.2f, %.2f, %.2f) facing Yaw=%.1f Pitch=%.1f%n",
                playerId, x, y, z, yaw, pitch);
    }

    @Override
    public BRPlayerPositionAndLookAdpt getPacket() {
        return this;
    }

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & 0xFFFFFF80) != 0L) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value & 0x7F);
    }

    public int getPacketId() {
        return 0x39; // Replace if this is not the final Bedrock packet ID
    }

    // Getters and setters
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
}
