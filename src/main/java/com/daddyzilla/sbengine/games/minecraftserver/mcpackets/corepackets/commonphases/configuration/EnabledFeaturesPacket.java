package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data class for enabled features (Java configuration phase).
 */
public class EnabledFeaturesPacket implements JavaPacket {

    private final List<String> enabledFeatures = new ArrayList<>();

    public List<String> getEnabledFeatures() {
        return enabledFeatures;
    }

    public void addFeature(String feature) {
        enabledFeatures.add(feature);
    }
}
