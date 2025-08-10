package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only representation of the Ping packet (client → server).
 */
public class CommonPingPacket implements JavaPacket {

    private long payload;

    public CommonPingPacket() {}

    public CommonPingPacket(long payload) {
        this.payload = payload;
    }

    public long getPayload() {
        return payload;
    }

    public void setPayload(long payload) {
        this.payload = payload;
    }
}
