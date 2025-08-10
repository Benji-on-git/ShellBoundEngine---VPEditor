package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Core data class for Bedrock Login Start packet.
 * Carries client protocol version and player name (simplified for sniffing).
 */
public class BedrockLoginStartPacket {

    private String username;
    private int protocolVersion;

    public void read(DataInputStream in) throws IOException {
        // Read protocol version (VarInt, simplified as int for now)
        protocolVersion = in.readInt();

        // Read username (assumes UTF-8 string prefixed by short)
        int length = in.readUnsignedShort();
        byte[] strBytes = new byte[length];
        in.readFully(strBytes);
        username = new String(strBytes, "UTF-8");
    }

    public void write(DataOutputStream out) throws IOException {
        out.writeInt(protocolVersion);
        byte[] strBytes = username.getBytes("UTF-8");
        out.writeShort(strBytes.length);
        out.write(strBytes);
    }

    public String getUsername() {
        return username;
    }

    public int getProtocolVersion() {
        return protocolVersion;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setProtocolVersion(int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }
}
