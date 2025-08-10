package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaEncryptionRequestPacket implements JavaPacket {

    private final String serverId;
    private final byte[] publicKey;
    private final byte[] verifyToken;

    public JavaEncryptionRequestPacket(String serverId, byte[] publicKey, byte[] verifyToken) {
        this.serverId = serverId;
        this.publicKey = publicKey;
        this.verifyToken = verifyToken;
    }

    public String getServerId() {
        return serverId;
    }

    public byte[] getPublicKey() {
        return publicKey;
    }

    public byte[] getVerifyToken() {
        return verifyToken;
    }
}
