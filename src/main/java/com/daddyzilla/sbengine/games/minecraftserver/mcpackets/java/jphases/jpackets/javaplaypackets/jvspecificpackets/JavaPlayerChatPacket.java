package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets;

import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaPlayerChatPacket implements JavaPacket {

    private final String message;
    private final long timestamp;
    private final long salt;
    private final byte[] signature;
    private final boolean signedPreview;
    private final List<LastSeenMessage> lastSeenMessages;

    public JavaPlayerChatPacket(String message, long timestamp, long salt, byte[] signature, boolean signedPreview, List<LastSeenMessage> lastSeenMessages) {
        this.message = message;
        this.timestamp = timestamp;
        this.salt = salt;
        this.signature = signature;
        this.signedPreview = signedPreview;
        this.lastSeenMessages = lastSeenMessages;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public long getSalt() {
        return salt;
    }

    public byte[] getSignature() {
        return signature;
    }

    public boolean isSignedPreview() {
        return signedPreview;
    }

    public List<LastSeenMessage> getLastSeenMessages() {
        return lastSeenMessages;
    }

    // Inner class to represent LastSeenMessage
    public static class LastSeenMessage {
        private final int id;
        private final byte[] signature;

        public LastSeenMessage(int id, byte[] signature) {
            this.id = id;
            this.signature = signature;
        }

        public int id() {
            return id;
        }

        public byte[] signature() {
            return signature;
        }
    }
}
