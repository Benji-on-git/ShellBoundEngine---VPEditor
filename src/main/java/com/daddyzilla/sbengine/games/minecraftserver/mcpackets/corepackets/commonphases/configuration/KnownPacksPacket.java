package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet representing known resource/data packs selected by the client.
 */
public class KnownPacksPacket implements JavaPacket {

    private final List<String> selectedPacks = new ArrayList<>();

    public List<String> getSelectedPacks() {
        return selectedPacks;
    }

    public void addPack(String name) {
        selectedPacks.add(name);
    }
}
