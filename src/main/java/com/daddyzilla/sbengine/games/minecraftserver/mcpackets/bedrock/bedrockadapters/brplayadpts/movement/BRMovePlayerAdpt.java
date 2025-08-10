package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.MovePlayerPacket;

/**
 * Bedrock adapter for the MovePlayer packet (0x13).
 */
public class BRMovePlayerAdpt implements BedrockPacketAdapter<MovePlayerPacket> {

    private final MovePlayerPacket packet;

    public BRMovePlayerAdpt(UUID playerId, double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.packet = new MovePlayerPacket(playerId, x, y, z, yaw, pitch, onGround);
        this.packet.setMode((byte) 2); // Default to teleport mode
    }

    @Override
    public void read(java.io.DataInputStream in) {
        // Clientbound-only for now
    }

    @Override
    public void write(DataOutputStream out) {
        try {
            out.writeByte(getPacketId());
            out.writeLong(packet.getPlayerId().hashCode()); // Replace with runtime ID when available
            out.writeDouble(packet.getX());
            out.writeDouble(packet.getY());
            out.writeDouble(packet.getZ());
            out.writeFloat(packet.getYaw());
            out.writeFloat(packet.getPitch());
            out.writeByte(packet.getMode());
            out.writeBoolean(packet.isOnGround());
        } catch (IOException e) {
            throw new RuntimeException("Failed to write MovePlayerPacket", e);
        }
    }

    @Override
    public byte[] toBytes() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            write(dos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize MovePlayerPacket", e);
        }
    }

    @Override
    public void handle(UUID playerId) {
        // Server to client only
    }

    @Override
    public MovePlayerPacket getPacket() {
        return packet;
    }

    @Override
    public int getPacketId() {
        return 0x13; // Bedrock MovePlayer packet ID
    }
}
