package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

/**
 * Bedrock client → server adapter for player head rotation (yaw/pitch) and ground state.
 */
public class BRPlayerLookAdpt implements BedrockPacketAdapter<BRPlayerLookAdpt> {

    private float yaw;
    private float pitch;
    private boolean onGround;

    public BRPlayerLookAdpt() {}

    public BRPlayerLookAdpt(float yaw, float pitch, boolean onGround) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        this.yaw = in.readFloat();
        this.pitch = in.readFloat();
        this.onGround = in.readBoolean();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId());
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
        System.out.printf("[BRPlayerLookAdpt] %s looked yaw=%.2f pitch=%.2f (onGround=%s)%n",
                playerId, yaw, pitch, onGround);
    }

    @Override
    public BRPlayerLookAdpt getPacket() {
        return this;
    }

    public int getPacketId() {
        return 0x15; // Bedrock packet ID for Player Look (adjust if needed)
    }

    // Getters and setters
    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }
}
