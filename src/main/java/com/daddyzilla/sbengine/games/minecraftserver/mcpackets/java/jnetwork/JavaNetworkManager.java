package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork;

import java.io.DataInputStream;
import java.io.IOException;
import java.util.UUID;
import java.util.function.BiConsumer;

import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

public interface JavaNetworkManager {

    /**
     * Sends a raw packet to the player.
     *
     * @param playerId UUID of the player
     * @param packetData Raw packet bytes to send
     */
    void sendPacket(UUID playerId, byte[] packetData);

    /**
     * Reads a packet from a Java client.
     *
     * @param conn The JavaClientConnection
     * @param in The DataInputStream of the client
     */
    void readPacket(JavaClientConnection conn, DataInputStream in) throws IOException;

    /**
     * Sets the external packet handler.
     *
     * @param handler A BiConsumer to process UUID and raw packet bytes
     */
    void setPacketHandler(BiConsumer<UUID, byte[]> handler);

    /**
     * Sets the current protocol state for the player.
     *
     * @param uuid Player UUID
     * @param state The protocol state (HANDSHAKE, STATUS, LOGIN, PLAY)
     */
    void setProtocolState(UUID uuid, SBProtocolState state);

    /**
     * Gets the current protocol state for the player.
     *
     * @param uuid Player UUID
     * @return The protocol state or DISCONNECTED if none
     */
    SBProtocolState getProtocolState(UUID uuid);

    /**
     * Removes the protocol state for the player.
     *
     * @param uuid Player UUID
     */
    void removeProtocolState(UUID uuid);
}
