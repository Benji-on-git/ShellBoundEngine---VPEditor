package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.keepalive;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet for clientbound keep-alive ID exchange.
 */
public class CommonClientKeepAlivePacket implements JavaPacket {

    private long id;

    public CommonClientKeepAlivePacket() {}

    public CommonClientKeepAlivePacket(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
