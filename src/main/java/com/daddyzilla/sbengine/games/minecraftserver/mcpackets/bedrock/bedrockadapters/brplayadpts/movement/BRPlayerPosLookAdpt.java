package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

/**
 * Bedrock client → server: Player position + look + onGround.
 * Often sent by Bedrock clients as movement updates.
 */
public class BRPlayerPosLookAdpt implements BedrockPacketAdapter<BRPlayerPosLookAdpt> {

    private double x, y, z;
    private float yaw, pitch;
    private boolean onGround;

    public BRPlayerPosLookAdpt() {}

    public BRPlayerPosLookAdpt(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        x = in.readDouble();
        y = in.readDouble();
        z = in.readDouble();
        yaw = in.readFloat();
        pitch = in.readFloat();
        onGround = in.readBoolean();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId());
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
        out.writeBoolean(onGround);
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
        System.out.printf("[BRPlayerPosLookAdpt] Received movement from %s: (%.2f, %.2f, %.2f) Yaw=%.1f Pitch=%.1f OnGround=%s%n",
                playerId, x, y, z, yaw, pitch, onGround);
    }

    @Override
    public BRPlayerPosLookAdpt getPacket() {
        return this;
    }

    public int getPacketId() {
        return 0x16; // Adjust this if necessary for your Bedrock protocol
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

    public boolean isOnGround() { return onGround; }
    public void setOnGround(boolean onGround) { this.onGround = onGround; }
}
