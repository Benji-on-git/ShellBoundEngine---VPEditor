package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaStatusResponsePacket implements JavaPacket {

    private final String json;

    public JavaStatusResponsePacket() {
        this.json = """
        {
          "version": {
            "name": "SBEngine 1.20.1",
            "protocol": 763
          },
          "players": {
            "max": 100,
            "online": 0,
            "sample": []
          },
          "description": {
            "text": "Welcome to SBEngine!"
          }
        }
        """;
    }

    public JavaStatusResponsePacket(String json) {
        this.json = json;
    }

    public String getJson() {
        return json;
    }

    public int getPacketId() {
        return 0x00; // Status Response packet ID for protocol 765
    }
}
