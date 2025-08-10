package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistryinstance;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class BedrockSniffedPhaseRegistryInst {

    private final Map<String, Object> phases = new HashMap<>();

    public BedrockSniffedPhaseRegistryInst() {
        // Optionally initialize default phases here
    }

    /**
     * Register a phase with a name and its associated data object.
     * @param phaseName Phase name, e.g. "login", "play"
     * @param phaseData Any object representing phase info (could be a class or custom type)
     */
    public void registerPhase(String phaseName, Object phaseData) {
        if (phaseName == null || phaseName.isEmpty()) {
            throw new IllegalArgumentException("Phase name cannot be null or empty");
        }
        if (phaseData == null) {
            throw new IllegalArgumentException("Phase data cannot be null");
        }
        phases.put(phaseName.toLowerCase(), phaseData);
    }

    /**
     * Retrieve phase data by name.
     * @param phaseName Phase name (case-insensitive)
     * @return The registered phase data or null if none found
     */
    public Object getPhase(String phaseName) {
        if (phaseName == null) return null;
        return phases.get(phaseName.toLowerCase());
    }

    /**
     * Checks if a phase is registered.
     * @param phaseName Phase name
     * @return true if registered, false otherwise
     */
    public boolean containsPhase(String phaseName) {
        if (phaseName == null) return false;
        return phases.containsKey(phaseName.toLowerCase());
    }

    /**
     * Returns an unmodifiable view of all registered phases.
     */
    public Map<String, Object> getAllPhases() {
        return Collections.unmodifiableMap(phases);
    }

    /**
     * Clears all registered phases.
     */
    public void clear() {
        phases.clear();
    }
}
