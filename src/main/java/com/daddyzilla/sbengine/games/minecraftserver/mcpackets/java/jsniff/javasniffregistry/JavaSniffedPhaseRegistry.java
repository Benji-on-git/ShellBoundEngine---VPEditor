package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasniffregistry;

import java.util.HashMap;
import java.util.Map;

public class JavaSniffedPhaseRegistry {

    private final Map<String, Integer> phaseNameToId = new HashMap<>();

    public void register(String phase, int id) {
        phaseNameToId.put(phase, id);
    }

    public Integer getId(String phase) {
        return phaseNameToId.get(phase);
    }
}
