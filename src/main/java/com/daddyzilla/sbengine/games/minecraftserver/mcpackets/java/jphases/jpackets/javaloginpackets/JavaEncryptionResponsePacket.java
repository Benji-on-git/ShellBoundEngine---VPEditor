package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaEncryptionResponsePacket implements JavaPacket {
    private final byte[] sharedSecret;
    private final byte[] verifyToken;

    public JavaEncryptionResponsePacket(byte[] sharedSecret, byte[] verifyToken) {
        this.sharedSecret = sharedSecret;
        this.verifyToken = verifyToken;
    }

    public byte[] getSharedSecret() {
        return sharedSecret;
    }

    public byte[] getVerifyToken() {
        return verifyToken;
    }
}