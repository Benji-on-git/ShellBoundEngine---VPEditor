package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.net.InetSocketAddress;
import java.util.UUID;

public interface SBConnection {
    UUID getPlayerId();
    InetSocketAddress getAddress();
    int getProtocolVersion();
    void setProtocolVersion(int protocolVersion); // ✅ Newly added
    SBProtocolState getState();
    void setState(SBProtocolState newState);
    Object readIncomingPacket(byte[] raw); // Returns JavaPacket or BedrockPacket
}
