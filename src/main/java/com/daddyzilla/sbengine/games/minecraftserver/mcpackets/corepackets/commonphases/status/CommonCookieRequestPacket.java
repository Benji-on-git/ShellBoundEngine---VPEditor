package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only representation of the Cookie Request packet (server → client).
 * Contains a JSON string with server information for cookie verification.
 */
public class CommonCookieRequestPacket implements JavaPacket {

    private String json;

    public CommonCookieRequestPacket() {
        this.json = "";
    }

    public CommonCookieRequestPacket(String json) {
        this.json = json;
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }
}
