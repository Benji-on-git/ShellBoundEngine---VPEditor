package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.keepalive;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for server → client keep-alive ID transmission.
 */
public class CommonServerKeepAlivePacket implements JavaPacket {

    private long id;

    public CommonServerKeepAlivePacket() {}

    public CommonServerKeepAlivePacket(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
