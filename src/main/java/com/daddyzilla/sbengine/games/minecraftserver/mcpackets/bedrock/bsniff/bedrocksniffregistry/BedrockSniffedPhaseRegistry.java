package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;

public class BedrockSniffedPhaseRegistry {

    private static final Map<String, BedrockSniffedPacketPhase> phases = new HashMap<>();

    // Explicit registration with custom name (recommended for control)
    public static void register(String name, BedrockSniffedPacketPhase phase) {
        phases.put(name, phase);
    }

    // Convenience method that uses the phase's own name
    public static void register(BedrockSniffedPacketPhase phase) {
        if (phase == null || phase.getName() == null) return;
        phases.put(phase.getName(), phase);
    }

    public static BedrockSniffedPacketPhase get(String name) {
        return phases.get(name);
    }

    public static boolean contains(String name) {
        return phases.containsKey(name);
    }

    public static Map<String, BedrockSniffedPacketPhase> getAll() {
        return Collections.unmodifiableMap(phases);
    }

    public static void clear() {
        phases.clear();
    }
}
