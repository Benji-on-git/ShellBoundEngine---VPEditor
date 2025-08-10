package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasniffregistry;

import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasnifftypes.JavaSniffedPacketVersion;

public class JavaSniffedVersionRegistry {

    private final Map<Integer, JavaSniffedPacketVersion> versions = new HashMap<>();

    public void register(JavaSniffedPacketVersion version) {
        versions.put(version.getProtocolId(), version);
    }

    public JavaSniffedPacketVersion getByProtocolId(int id) {
        return versions.get(id);
    }
}
