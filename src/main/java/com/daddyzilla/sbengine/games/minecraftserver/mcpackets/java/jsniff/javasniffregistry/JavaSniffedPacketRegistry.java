package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasniffregistry;

import java.util.HashMap;
import java.util.Map;

public class JavaSniffedPacketRegistry {

    private final Map<Integer, String> packetIdToName = new HashMap<>();

    public void register(int id, String name) {
        packetIdToName.put(id, name);
    }

    public String getNameById(int id) {
        return packetIdToName.get(id);
    }
}
