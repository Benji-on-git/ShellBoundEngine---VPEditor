package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

public class JavaPacketStreamBuilder {

    private final JavaPacketRegistry registry;
    private final JavaPacketRegistry.Phase phase;

    /**
     * Constructs a stream builder bound to a specific protocol phase.
     * @param registry The packet registry instance.
     * @param phase The protocol phase (HANDSHAKE, STATUS, LOGIN, PLAY).
     */
    public JavaPacketStreamBuilder(JavaPacketRegistry registry, JavaPacketRegistry.Phase phase) {
        this.registry = registry;
        this.phase = phase;
    }

    /**
     * Reads a packet from the input stream, using the registry and phase context.
     * @param in DataInputStream to read from.
     * @return Deserialized core packet instance.
     * @throws IOException if an unknown packet ID or read error occurs.
     */
    public JavaPacket readPacket(DataInputStream in) throws IOException {
        int packetId = VarIntUtils.readVarInt(in);  // VarInt-based packet ID
        JavaPacketAdapter<?> adapter = registry.createAdapter(phase, packetId, JavaPacketRegistry.Direction.SERVERBOUND);

        if (adapter == null) {
            throw new IOException("Unknown packet ID: " + packetId + " for phase: " + phase);
        }

        adapter.read(in);
        return adapter.getCorePacket();
    }

    /**
     * Writes a packet to the output stream.
     * Note: Reverse adapter lookup to find correct adapter is not implemented yet.
     * @param packet The core packet to serialize.
     * @param out DataOutputStream to write to.
     * @throws IOException On write failure.
     */
    public void writePacket(JavaPacket packet, DataOutputStream out) throws IOException {
        throw new UnsupportedOperationException("Reverse adapter lookup not yet implemented.");
    }

    /**
     * Static helper to read a JavaPacket from a raw byte array using default registry and phase.
     * @param raw The raw byte data of the packet.
     * @return The decoded JavaPacket, or null if reading fails.
     */
    public static JavaPacket read(byte[] raw) {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(raw));
            JavaPacketRegistry registry = JavaPacketRegistry.getInstance();
            JavaPacketRegistry.Phase phase = JavaPacketRegistry.Phase.PLAY; // You can improve this with state tracking

            JavaPacketStreamBuilder builder = new JavaPacketStreamBuilder(registry, phase);
            return builder.readPacket(in);
        } catch (IOException e) {
            System.err.println("[JavaPacketStreamBuilder] Failed to read packet: " + e.getMessage());
            return null;
        }
    }
}
