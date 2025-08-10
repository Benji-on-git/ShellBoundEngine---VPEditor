package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffering;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class BedrockProtocolExtractor {

    /**
     * Attempts to extract the Bedrock protocol version from a raw login packet.
     * This assumes RakNet header has already been stripped (i.e., you’re inside the actual packet body).
     */
    public static int extractProtocolVersion(byte[] raw) {
        // RakNet packet format starts with a packet ID, which for login is 0x01
        if (raw.length < 6 || raw[0] != 0x01) {
            throw new IllegalArgumentException("Invalid login packet or too short to extract protocol");
        }

        // Protocol version is typically the second byte for Bedrock login packets
        return raw[1] & 0xFF;
    }

    /**
     * Alternative approach in case the protocol version is encoded as a little-endian int (e.g., at offset 24).
     */
    public static int extractProtocolVersionLE(byte[] raw, int offset) {
        if (raw.length < offset + 4) {
            throw new IllegalArgumentException("Packet too short for protocol extraction at offset " + offset);
        }
        ByteBuffer buffer = ByteBuffer.wrap(raw, offset, 4).order(ByteOrder.LITTLE_ENDIAN);
        return buffer.getInt();
    }
}
