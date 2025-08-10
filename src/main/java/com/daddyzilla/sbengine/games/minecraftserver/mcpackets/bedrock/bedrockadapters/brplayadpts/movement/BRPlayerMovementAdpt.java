package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

/**
 * Abstract base for all client movement packets.
 * Includes ground-state tracking and shared metadata.
 */
public abstract class BRPlayerMovementAdpt implements BedrockPacketAdapter<BRPlayerMovementAdpt> {

    protected boolean onGround;

    public BRPlayerMovementAdpt() {}

    public BRPlayerMovementAdpt(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public String describeMovement() {
        return "[Movement] onGround=" + onGround;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        this.onGround = in.readBoolean();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId());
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
        System.out.printf("[BRPlayerMovementAdpt] Movement received from %s: onGround=%s%n", playerId, onGround);
    }

    @Override
    public BRPlayerMovementAdpt getPacket() {
        return this;
    }

    public abstract int getPacketId(); // Subclasses must define their own packet ID
}
