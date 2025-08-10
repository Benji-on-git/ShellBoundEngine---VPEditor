package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;

/**
 * Handles low-level byte stream extraction of Bedrock packets
 * and wraps them into dynamic sniffed structures for analysis or caching.
 */
public class BedrockPacketStreamBuilder {

    /**
     * Reads a sniffed packet structure from raw bytes.
     *
     * @param raw   The raw byte array of the packet
     * @param phase The current packet phase (LOGIN, PLAY, etc.)
     * @return A BedrockSniffedPacket representing the structure
     */
    public static BedrockSniffedPacket readSniffed(byte[] raw, BedrockSniffedPacketPhase phase) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(raw))) {
            int packetId = in.readUnsignedByte();

            BedrockSniffedPacket sniffed = new BedrockSniffedPacket();
            sniffed.setPacketId(packetId);
            sniffed.setRaw(raw);
            sniffed.setPhase(phase.getName());
            sniffed.setLength(raw.length);
            return sniffed;

        } catch (IOException e) {
            System.err.println("[BedrockPacketStreamBuilder] Failed to read sniffed packet: " + e.getMessage());
            return null;
        }
    }
}
