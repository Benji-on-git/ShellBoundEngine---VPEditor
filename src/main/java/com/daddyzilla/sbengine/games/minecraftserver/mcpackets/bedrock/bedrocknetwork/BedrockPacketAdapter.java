package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Adapter interface for handling Bedrock packet logic, decoupled from packet type.
 *
 * @param <T> The type of packet this adapter wraps
 */
public interface BedrockPacketAdapter<T> {

    /**
     * Reads and parses the packet data from the stream.
     *
     * @param in The input stream
     * @throws IOException If reading fails
     */
    void read(DataInputStream in) throws IOException;

    /**
     * Writes the packet data to the output stream, excluding the packet ID.
     *
     * @param out The output stream
     * @throws IOException If writing fails
     */
    void write(DataOutputStream out) throws IOException;

    /**
     * Handles the logic for the received packet for the specified player.
     *
     * @param playerId UUID of the player associated with the packet
     */
    void handle(UUID playerId);

    /**
     * Returns the parsed packet instance.
     *
     * @return The parsed packet
     */
    T getPacket();

    /**
     * Serializes the entire packet including packet ID and payload into a byte array.
     *
     * @return Serialized packet bytes
     * @throws IOException If serialization fails
     */
    byte[] toBytes() throws IOException;

    /**
     * Returns the packet ID associated with this packet.
     *
     * @return Packet ID as an integer
     */
    int getPacketId();
}
