package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonLoginPluginResponsePacket implements JavaPacket {
    private int messageId;
    private boolean accepted;
    private byte[] data;

    public CommonLoginPluginResponsePacket() {
        this.messageId = 0;
        this.accepted = false;
        this.data = new byte[0];
    }

    public CommonLoginPluginResponsePacket(int messageId, boolean accepted, byte[] data) {
        this.messageId = messageId;
        this.accepted = accepted;
        this.data = data;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
