package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only representation of the Pong packet (server → client).
 */
public class CommonPongPacket implements JavaPacket {

    private long pingId;

    public CommonPongPacket() {}

    public CommonPongPacket(long pingId) {
        this.pingId = pingId;
    }

    public long getPingId() {
        return pingId;
    }

    public void setPingId(long pingId) {
        this.pingId = pingId;
    }
}
